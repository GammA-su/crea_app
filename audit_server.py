from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
import sys
import os
import logging
import threading
from datetime import datetime
from pathlib import Path
from uuid import uuid4

# -- DPE Engine path ------------------------------------------------------------
ENGINE_DIR = os.path.expanduser("~/1to/crea_3cll/dpe-3cl-engine")
if ENGINE_DIR not in sys.path:
    sys.path.insert(0, ENGINE_DIR)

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
log = logging.getLogger("audit-server")

# -- Paths ---------------------------------------------------------------------
BASE_DIR = Path(__file__).resolve().parent
ENTRIES_DIR = BASE_DIR / "audit_entries"


def save_entry_file(data):
    ENTRIES_DIR.mkdir(parents=True, exist_ok=True)
    timestamp = datetime.utcnow().strftime("%Y%m%dT%H%M%SZ")
    file_name = f"{timestamp}_{uuid4().hex[:8]}.json"
    output_file = ENTRIES_DIR / file_name
    payload = {
        "received_at": datetime.utcnow().isoformat() + "Z",
        "data": data,
    }
    output_file.write_text(
        json.dumps(payload, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )
    return output_file


def _parse_visit_date(raw_value):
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


def _build_metadata(entry: dict, json_path: Path) -> DPEMetadata:
    data = entry.get("data", entry)
    meta = DPEMetadata(
        reference_projet=data.get("id", json_path.stem),
        version_logiciel="CREA'DIAG Mobile + DPE-3CL-Engine v1.0",
        version_moteur="3cl-dpe-2021-python-1.0",
    )

    visit_date = _parse_visit_date(data.get("visitDate"))
    if visit_date:
        meta.date_visite = visit_date

    return meta


def generate_xml(json_path: Path) -> Path | None:
    """Generate ADEME XML from a saved JSON entry."""
    try:
        with open(json_path, encoding="utf-8") as f:
            entry = json.load(f)

        meta = _build_metadata(entry, json_path)

        # Preferred path: parse full building then export.
        try:
            result = form_entry_to_adapter_result(entry)
            building = result.building
            xml_string = export_ademe_xml(building, meta)
            mode = "building"
        except Exception as adapter_exc:
            # Fallback path for incomplete entries: direct JSON -> XML mapping.
            log.warning(
                "Adapter path failed for %s (%s). Falling back to direct JSON->XML export.",
                json_path.name,
                adapter_exc,
            )
            xml_string = export_ademe_xml_from_json(entry, meta)
            mode = "raw_json"
            result = None
            building = None

        xml_path = json_path.with_suffix(".xml")
        xml_path.write_text(xml_string, encoding="utf-8")

        if mode == "building" and building is not None:
            log.info("OK XML: %s [mode=%s, %s]", xml_path.name, mode, building.adresse)
            for warning in result.warnings:
                log.warning("  warning: %s", warning)
        else:
            data = entry.get("data", entry)
            log.info(
                "OK XML: %s [mode=%s, %s]",
                xml_path.name,
                mode,
                data.get("address", ""),
            )

        return xml_path

    except Exception as e:
        log.error("FAIL XML generation for %s: %s", json_path.name, e)
        err_path = json_path.with_suffix(".error")
        err_path.write_text(f"{datetime.now().isoformat()}\n{type(e).__name__}: {e}\n")
        return None


class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path == "/health":
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            self.wfile.write(b'{"ok":true}')
            return

        self.send_response(404)
        self.end_headers()
        self.wfile.write(b"Not Found")

    def do_POST(self):
        if self.path != "/audit":
            self.send_response(404)
            self.end_headers()
            self.wfile.write(b"Not Found")
            return

        length = int(self.headers.get("Content-Length", "0"))
        raw = self.rfile.read(length)

        try:
            data = json.loads(raw.decode("utf-8"))

            # 1. Save JSON
            json_file = save_entry_file(data)
            log.info("OK JSON: %s", json_file.name)

            # 2. Generate XML in background so mobile upload never times out
            threading.Thread(
                target=generate_xml,
                args=(json_file,),
                daemon=True,
            ).start()

            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            self.wfile.write(
                json.dumps(
                    {
                        "ok": True,
                        "saved_file": str(json_file),
                        "xml_generation": "queued",
                    }
                ).encode("utf-8")
            )

        except Exception as e:
            self.send_response(400)
            self.end_headers()
            self.wfile.write(f"Bad request: {e}".encode())


log.info("Audit server starting on :5555")
log.info("Entries: %s", ENTRIES_DIR)
log.info("Engine:  %s", ENGINE_DIR)
ThreadingHTTPServer(("0.0.0.0", 5555), Handler).serve_forever()
