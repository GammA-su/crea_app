# Liciel Dossier Generator (Admin + DPE Input)

Script: `backend/liciel_dossier_generator.py`

## Scope
- Maps `administratif` fields from `AuditEntry` into Liciel XML.
- Maps `DPE input` fields into Liciel XML.
- Excludes `sortie` (computed/output) mappings.
- Excludes `audit` scenario mappings for now.
- Applies JSON-only overwrite on mapped XML files (template values are scrubbed first).
- Applies JSON-only overwrite on `LICIEL_Dossiers.Donnees_Dossiers.xml` (root dossier index).
- Scrubs out-of-scope Audit/Sortie XML payload files so template recommendation/result content is not kept.
- If `imageUris` are empty in the entry, copied template photos/images are removed.
- Also strips out-of-scope template artifacts (`*.docx`, `*.pdf`, `Version/*.7z`, plan images, ADEME log payload).

## Input
- `--entry-json`: JSON file containing either:
  - raw `AuditEntry` payload, or
  - wrapper payload with `data` key (as in `audit_entries/*.json`).

## Output
- A copied Liciel package (from template) with mapped XML values.
- A full field status report: `mapping_admin_dpe_report.json`
  - includes every app field from `AuditEntry.kt`
  - status: `mapped` or `not_mapped_yet`
  - mapped target tags/files

## Usage
```bash
cd /home/alpahos/1to/crea_app
python3 backend/liciel_dossier_generator.py \
  --entry-json /home/alpahos/1to/crea_app/audit_entries/20260220T164017Z_83045cf8.json \
  --template-root "/home/alpahos/Downloads/liciel extractv2/Export_068_2025.LDossier" \
  --output-root /tmp/liciel_generated_from_crea_app \
  --overwrite
```

## Current mapped Liciel files
- `Table_Admin_Donnees_Dossiers.xml`
- `Table_General_Bien.xml`
- `Table_Z_DPE_2020_General.xml`
- `Table_Z_DPE_2020_Justificatifs.xml` (general-level properties)
- `Table_Z_DPE_2020_Composants.xml` (Mur/Plafond/Plancher/Porte/Fenêtre/Chauffage/ECS rows)

## Notes
- The generator keeps the template dossier structure and updates mapped values in place.
- Attachments/images and some advanced component metadata are tracked as `not_mapped_yet` in the report.
