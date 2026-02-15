#!/usr/bin/env python3
"""
Full audit pipeline → JSON scenario report + branded PDF.

Usage:
    .venv/bin/python test_scenario_report.py

Requires Prompt 18a (report_schema.py + report_generator.py) and
Prompt 18b (report_pdf.py) to be implemented first.
"""
import json
import logging
from pathlib import Path

logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(name)s: %(message)s")

# === CONFIG ===
LICIEL_PATH = "test.liciel.json"
ENTRY_PATH = "/home/alpahos/1to/crea_app/audit_entries/20260214T113450Z_8c4465a3.json"
REFERENCE = "26_IMO_0009"
OUT_JSON = f"{REFERENCE}_scenarios.json"
OUT_PDF  = f"{REFERENCE}_rapport_scenarios.pdf"
OUT_XML  = f"{REFERENCE}_audit.xml"

# ══════════════════════════════════════════════════════════
# STEPS 1-9: Existing pipeline (same as before)
# ══════════════════════════════════════════════════════════

# === STEP 1: Load parsed Liciel data ===
from src.audit.pdf_parser import LicielDPEData
with open(LICIEL_PATH, encoding="utf-8") as f:
    liciel = LicielDPEData.model_validate(json.load(f))
print(f"[1] Liciel baseline: {liciel.cep_m2} kWh/m²/an, label {liciel.classe_energie}")

# === STEP 2: Build BuildingInput from CREA'DIAG JSON ===
from src.adapters.mobile_audit import form_entry_to_adapter_result
with open(ENTRY_PATH, encoding="utf-8") as f:
    raw_entry = json.load(f)

adapted = form_entry_to_adapter_result(raw_entry)
building = adapted.building
print(f"[2] BuildingInput built: {building.surface_habitable} m²")

# === STEP 3: Run our engine baseline ===
from src.pipeline import run_dpe
our_result = run_dpe(building)
print(f"[3] Our engine: {our_result.consommations.cep_m2:.1f} kWh/m²/an, label {our_result.label.classe_dpe}")

# === STEP 4: Calibrate ===
from src.audit.calibrator import calibrate
cal = calibrate(liciel, our_result)
print(f"[4] Calibration: ratio_cep={cal.ratio_cep:.3f} (delta {cal.delta_pct_cep:.1f}%)")

# === STEP 5: Load measures catalog ===
from src.audit.measures import get_catalog
catalog = get_catalog()
print(f"[5] Catalog: {len(catalog)} measures loaded")

# === STEP 6: Run LLM advisor ===
from src.audit.llm_advisor import run_audit_advisor
advisor = run_audit_advisor(
    building, our_result, liciel_data=liciel, calibration=cal,
)
print(f"[6] LLM proposed: {len(advisor.proposal.parcours_1.etapes)} + {len(advisor.proposal.parcours_2.etapes)} étapes")

# === STEP 7: Assemble audit report ===
from src.audit.audit_report import assemble_audit
audit = assemble_audit(
    building, our_result, advisor,
    revenu_fiscal=building.ressources_fiscales,
    nb_personnes=building.nombre_personnes_foyer,
    calibration=cal.model_dump(mode="json"),
    liciel_reference=liciel.model_dump(mode="json"),
)
print(f"[7] Audit assembled: {len(audit.parcours)} parcours")
for p in audit.parcours:
    print(f"    Parcours {p.numero}: {p.dpe_final.consommations.cep_m2:.1f} kWh/m² ({p.dpe_final.label.classe_dpe})")

# === STEP 8: OPIQIBI compliance ===
from src.audit.opiqibi import check_opiqibi
score = check_opiqibi(audit)
print(f"[8] OPIQIBI: {score.total}/20 — {'PASS' if score.passing else 'FAIL'}")

# === STEP 9: Generate audit XML (keep for now) ===
from src.audit.audit_xml import generate_audit_xml
xml_str = generate_audit_xml(audit, liciel_data=liciel, opiqibi_score=score)
Path(OUT_XML).write_text(xml_str, encoding="utf-8")
print(f"[9] Audit XML saved → {OUT_XML} ({len(xml_str)} bytes)")

# ══════════════════════════════════════════════════════════
# STEPS 10-11: NEW — Scenario Report JSON + PDF
# ══════════════════════════════════════════════════════════

# === STEP 10: Generate scenario report JSON ===
from src.audit.report_generator import generate_scenario_report

report = generate_scenario_report(audit, liciel_data=liciel, opiqibi_score=score)

# Save JSON
report_json = report.model_dump_json(indent=2)
Path(OUT_JSON).write_text(report_json, encoding="utf-8")
print(f"[10] Scenario JSON saved → {OUT_JSON} ({len(report_json)} bytes)")

# Quick sanity check
print(f"     Building: {report.building.surface_habitable}m², {report.building.classe_dpe_actuel}")
print(f"     Scenarios: {len(report.scenarios)}")
for s in report.scenarios:
    print(f"       {s.nom}: {len(s.etapes)} étapes → {s.classe_dpe_finale} "
          f"({s.cep_m2_final:.0f} kWh/m²), "
          f"coût {s.cout_total_ttc:,.0f}€, retour {s.temps_retour_aide:.1f} ans")
print(f"     Comparison table: {len(report.comparison)} rows")

# === STEP 11: Generate branded PDF ===
from src.audit.report_pdf import generate_scenario_pdf

pdf_bytes = generate_scenario_pdf(report)
Path(OUT_PDF).write_bytes(pdf_bytes)
print(f"[11] Scenario PDF saved → {OUT_PDF} ({len(pdf_bytes)} bytes, ~{len(pdf_bytes)//1024} KB)")

# ══════════════════════════════════════════════════════════
# SUMMARY
# ══════════════════════════════════════════════════════════
print("\n" + "=" * 60)
print("AUDIT COMPLETE — OUTPUT FILES:")
print(f"  XML  : {OUT_XML}")
print(f"  JSON : {OUT_JSON}  ← feed to crea_app")
print(f"  PDF  : {OUT_PDF}   ← send to client email")
print("=" * 60)

print(f"\nBuilding: {liciel.surface_reference}m², {liciel.annee_construction}, dép {liciel.departement}")
print(f"État initial: {liciel.cep_m2} kWh/m²/an ({liciel.classe_energie})")
for s in report.scenarios:
    print(f"  {s.nom}: → {s.classe_dpe_finale} ({s.cep_m2_final:.0f} kWh/m²), "
          f"reste {s.reste_a_charge_total:,.0f}€, économie {s.gain_facture_annuel:,.0f}€/an")