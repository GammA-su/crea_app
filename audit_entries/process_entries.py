#!/usr/bin/env python3
"""
DPE XML Auto-Processor

Watches audit_entries/ for JSON files and generates ADEME XML alongside them.

Input:  20260213T170848Z_4d6a358b.json
Output: 20260213T170848Z_4d6a358b.xml

Modes:
  1. Process a single file
  2. Process all unprocessed JSON in a directory (--batch)
  3. Watch directory for new files (--watch)

This script uses a dual-path export strategy:
  - Path A (authoritative): JSON -> export_ademe_xml_from_json(entry)
  - Path B (fallback):      JSON -> BuildingInput -> export_ademe_xml(building)

Path A preserves exact Liciel labels from app payload and avoids silent defaults.
Path B is kept only as compatibility fallback.
"""

from __future__ import annotations

import argparse
import json
import logging
import os
import sys
import time
import traceback
from datetime import datetime
from pathlib import Path
from typing import Any, Optional


# -- Add engine to path ---------------------------------------------------------
ENGINE_DIR = Path(os.path.expanduser(os.environ.get("DPE_ENGINE_DIR", "~/1to/crea_3cll/dpe-3cl-engine")))
if str(ENGINE_DIR) not in sys.path:
    sys.path.insert(0, str(ENGINE_DIR))

from src.adapters import (  # type: ignore
    DPEMetadata,
    export_ademe_xml,
    export_ademe_xml_from_json,
    form_entry_to_adapter_result,
)


# -- Logging -------------------------------------------------------------------
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s",
    datefmt="%Y-%m-%d %H:%M:%S",
)
log = logging.getLogger("dpe-processor")


def _parse_visit_date(raw_value: Any) -> Optional[datetime.date]:
    """Parse visit date from supported formats."""
    if raw_value is None:
        return None

    text = str(raw_value).strip()
    if not text:
        return None

    for fmt in ("%d/%m/%Y", "%Y-%m-%d", "%Y/%m/%d"):
        try:
            return datetime.strptime(text, fmt).date()
        except ValueError:
            continue

    return None


def _build_metadata(entry: dict[str, Any], json_path: Path) -> DPEMetadata:
    """Build DPE metadata from entry payload."""
    data = entry.get("data", entry)

    meta = DPEMetadata(
        reference_projet=str(data.get("id") or json_path.stem),
        version_logiciel="CREA'DIAG Mobile + DPE-3CL-Engine v1.0",
        version_moteur="3cl-dpe-2021-python-1.0",
    )

    visit_date = _parse_visit_date(data.get("visitDate"))
    if visit_date:
        meta.date_visite = visit_date

    return meta


def _write_error_file(json_path: Path, exc: Exception) -> None:
    """Write detailed error file next to JSON for debugging."""
    err_path = json_path.with_suffix(".error")
    details = (
        f"{datetime.now().isoformat()}\n"
        f"{type(exc).__name__}: {exc}\n\n"
        f"{traceback.format_exc()}"
    )
    err_path.write_text(details, encoding="utf-8")


def _generate_xml(entry: dict[str, Any], json_path: Path) -> tuple[str, str, Any, Optional[Exception]]:
    """
    Generate XML via preferred path, fallback to raw-json export if needed.

    Returns:
        (xml_string, mode, adapter_result_or_none, adapter_error_or_none)
    """
    meta = _build_metadata(entry, json_path)

    try:
        xml_string = export_ademe_xml_from_json(entry, meta)
        return xml_string, "raw_json", None, None
    except Exception as raw_exc:
        allow_fallback = os.environ.get("XML_EXPORT_ALLOW_BUILDING_FALLBACK", "").strip().lower() in {
            "1",
            "true",
            "yes",
        }
        if not allow_fallback:
            raise
        log.warning(
            "Raw JSON export failed for %s (%s). Falling back to BuildingInput export because XML_EXPORT_ALLOW_BUILDING_FALLBACK is enabled.",
            json_path.name,
            raw_exc,
        )
        adapter_result = form_entry_to_adapter_result(entry)
        xml_string = export_ademe_xml(adapter_result.building, meta)
        return xml_string, "building", adapter_result, raw_exc


def process_json_to_xml(json_path: str, output_dir: str | None = None, force: bool = False) -> str | None:
    """
    Process a single CREA'DIAG JSON entry -> ADEME XML.

    Args:
        json_path: Path to JSON file.
        output_dir: Optional output directory for XML.
        force: Overwrite XML even if it already exists.

    Returns:
        XML file path, or None on error.
    """
    source_path = Path(json_path)

    if not source_path.exists():
        log.error("File not found: %s", source_path)
        return None

    if source_path.suffix.lower() != ".json":
        log.debug("Skipping non-JSON file: %s", source_path)
        return None

    if output_dir:
        xml_path = Path(output_dir) / source_path.with_suffix(".xml").name
    else:
        xml_path = source_path.with_suffix(".xml")

    if xml_path.exists() and not force:
        log.debug("Already processed: %s", xml_path.name)
        return str(xml_path)

    try:
        with source_path.open(encoding="utf-8") as f:
            entry = json.load(f)

        xml_string, mode, adapter_result, _adapter_err = _generate_xml(entry, source_path)

        xml_path.parent.mkdir(parents=True, exist_ok=True)
        xml_path.write_text(xml_string, encoding="utf-8")

        data = entry.get("data", entry)
        address = data.get("address", "")

        if mode == "building" and adapter_result is not None:
            building = adapter_result.building
            log.info(
                "OK %s -> %s  [mode=%s, %s, %s]",
                source_path.name,
                xml_path.name,
                mode,
                building.adresse,
                building.chauffage.type_generateur,
            )
            if adapter_result.warnings:
                for warning in adapter_result.warnings:
                    log.warning("  warning: %s", warning)
        else:
            log.info(
                "OK %s -> %s  [mode=%s, %s]",
                source_path.name,
                xml_path.name,
                mode,
                address,
            )

        return str(xml_path)

    except Exception as exc:
        log.error("FAIL %s: %s", source_path.name, exc)
        try:
            _write_error_file(source_path, exc)
        except Exception as write_exc:
            log.error("Failed writing .error file for %s: %s", source_path.name, write_exc)
        return None


def batch_process(directory: str, force: bool = False) -> None:
    """Process all JSON files in directory (skips existing XML unless --force)."""
    dirpath = Path(directory)
    json_files = sorted(dirpath.glob("*.json"))

    total = len(json_files)
    processed = 0
    skipped = 0
    errors = 0

    log.info("Batch processing %s JSON files in %s", total, dirpath)

    for json_file in json_files:
        xml_path = json_file.with_suffix(".xml")
        if xml_path.exists() and not force:
            skipped += 1
            continue

        result = process_json_to_xml(str(json_file), force=force)
        if result:
            processed += 1
        else:
            errors += 1

    log.info("Done: %s processed, %s skipped, %s errors", processed, skipped, errors)


def watch_directory(directory: str, poll_interval: float = 1.0, force: bool = False) -> None:
    """Watch directory for new JSON files and process them."""
    dirpath = Path(directory)
    log.info("Watching %s for new JSON files (poll every %.1fs)", dirpath, poll_interval)
    log.info("Press Ctrl+C to stop")

    known = {p.name for p in dirpath.glob("*.json")}
    batch_process(directory, force=force)

    try:
        while True:
            time.sleep(poll_interval)
            current = {p.name for p in dirpath.glob("*.json")}
            new_files = current - known

            for name in sorted(new_files):
                path = dirpath / name
                time.sleep(0.2)
                process_json_to_xml(str(path), force=force)

            known = current

    except KeyboardInterrupt:
        log.info("Stopped watching")


def main() -> None:
    parser = argparse.ArgumentParser(
        description="Process CREA'DIAG JSON -> ADEME XML",
        epilog=(
            "Examples:\n"
            "  %(prog)s entry.json\n"
            "  %(prog)s audit_entries/ --batch\n"
            "  %(prog)s audit_entries/ --watch\n"
            "  %(prog)s audit_entries/ --batch --force\n"
        ),
        formatter_class=argparse.RawDescriptionHelpFormatter,
    )
    parser.add_argument("path", help="JSON file or directory")
    parser.add_argument("--batch", action="store_true", help="Process all JSON in directory")
    parser.add_argument("--watch", action="store_true", help="Watch directory for new files")
    parser.add_argument("--interval", type=float, default=1.0, help="Poll interval in seconds")
    parser.add_argument("-o", "--output-dir", help="Output directory (default: same as input)")
    parser.add_argument("--force", action="store_true", help="Overwrite existing XML files")
    args = parser.parse_args()

    path = Path(args.path)

    if path.is_file():
        result = process_json_to_xml(str(path), args.output_dir, force=args.force)
        raise SystemExit(0 if result else 1)

    if path.is_dir():
        if args.watch:
            watch_directory(str(path), poll_interval=args.interval, force=args.force)
        else:
            batch_process(str(path), force=args.force)
        return

    log.error("Path not found: %s", path)
    raise SystemExit(1)


if __name__ == "__main__":
    main()
