#!/usr/bin/env python3
"""
Generate a Liciel dossier package from a crea_app AuditEntry JSON payload.

Scope for this generator:
- Maps ADMINISTRATIF fields
- Maps DPE input fields (no sortie/result outputs)
- Does not map Audit-specific scenario outputs yet
"""

from __future__ import annotations

import argparse
import json
import re
import shutil
from dataclasses import dataclass, field
from datetime import datetime, timezone
from pathlib import Path
from typing import Any, Dict, List, Optional, Tuple


# All fields from AuditEntry.kt represented as normalized dotted paths.
ALL_APP_FIELDS: List[str] = [
    "id",
    "createdAt",
    "visitDate",
    "rendezVousDate",
    "contractDate",
    "contractFileName",
    "contractFileUri",
    "contractDataUrl",
    "contractMimeType",
    "fullName",
    "phone",
    "address",
    "email",
    "associatedClientName",
    "invoiceAmount",
    "invoiceFileName",
    "invoiceFileUri",
    "invoiceDataUrl",
    "invoiceMimeType",
    "ecsType",
    "ecsYear",
    "ecsVolume",
    "householdFiscalResources",
    "householdPeopleCount",
    "constructionYear",
    "propertyStatus",
    "habitableSurface",
    "heatedSurface",
    "levelsCount",
    "imageUris[]",
    "buildingComponents.mur.surface",
    "buildingComponents.mur.donneSur",
    "buildingComponents.mur.sext",
    "buildingComponents.mur.sextIsolee",
    "buildingComponents.mur.sch",
    "buildingComponents.mur.schIsolee",
    "buildingComponents.mur.isolationParoiDefautInconnu",
    "buildingComponents.mur.orientationPrincipale.nord",
    "buildingComponents.mur.orientationPrincipale.sud",
    "buildingComponents.mur.orientationPrincipale.ouest",
    "buildingComponents.mur.orientationPrincipale.est",
    "buildingComponents.mur.typeMur",
    "buildingComponents.mur.epaisseur",
    "buildingComponents.mur.ancienAvecEnduitIsolant",
    "buildingComponents.mur.doublageActive",
    "buildingComponents.mur.doublageType",
    "buildingComponents.mur.isolationAjoutee.status",
    "buildingComponents.mur.isolationAjoutee.interieur",
    "buildingComponents.mur.isolationAjoutee.exterieur",
    "buildingComponents.mur.isolationAjoutee.repartie",
    "buildingComponents.mur.isolationAjoutee.rupturePontsThermiques",
    "buildingComponents.mur.isolationAjoutee.rIsolantValue",
    "buildingComponents.mur.isolationAjoutee.epaisseurIsolantCm",
    "buildingComponents.mur.isolationAjoutee.anneeIsolation",
    "buildingComponents.mur.inertie",
    "buildingComponents.mur.uConnu",
    "buildingComponents.mur.uValue",
    "buildingComponents.mur.imageUris[]",
    "buildingComponents.murs[].surface",
    "buildingComponents.murs[].donneSur",
    "buildingComponents.murs[].sext",
    "buildingComponents.murs[].sextIsolee",
    "buildingComponents.murs[].sch",
    "buildingComponents.murs[].schIsolee",
    "buildingComponents.murs[].isolationParoiDefautInconnu",
    "buildingComponents.murs[].orientationPrincipale.nord",
    "buildingComponents.murs[].orientationPrincipale.sud",
    "buildingComponents.murs[].orientationPrincipale.ouest",
    "buildingComponents.murs[].orientationPrincipale.est",
    "buildingComponents.murs[].typeMur",
    "buildingComponents.murs[].epaisseur",
    "buildingComponents.murs[].ancienAvecEnduitIsolant",
    "buildingComponents.murs[].doublageActive",
    "buildingComponents.murs[].doublageType",
    "buildingComponents.murs[].isolationAjoutee.status",
    "buildingComponents.murs[].isolationAjoutee.interieur",
    "buildingComponents.murs[].isolationAjoutee.exterieur",
    "buildingComponents.murs[].isolationAjoutee.repartie",
    "buildingComponents.murs[].isolationAjoutee.rupturePontsThermiques",
    "buildingComponents.murs[].isolationAjoutee.rIsolantValue",
    "buildingComponents.murs[].isolationAjoutee.epaisseurIsolantCm",
    "buildingComponents.murs[].isolationAjoutee.anneeIsolation",
    "buildingComponents.murs[].inertie",
    "buildingComponents.murs[].uConnu",
    "buildingComponents.murs[].uValue",
    "buildingComponents.murs[].imageUris[]",
    "buildingComponents.plafond.donneSur",
    "buildingComponents.plafond.typePlafond",
    "buildingComponents.plafond.sext",
    "buildingComponents.plafond.isolationAjoutee.status",
    "buildingComponents.plafond.isolationAjoutee.interieur",
    "buildingComponents.plafond.isolationAjoutee.exterieur",
    "buildingComponents.plafond.isolationAjoutee.repartie",
    "buildingComponents.plafond.isolationAjoutee.rupturePontsThermiques",
    "buildingComponents.plafond.isolationAjoutee.rIsolantValue",
    "buildingComponents.plafond.isolationAjoutee.epaisseurIsolantCm",
    "buildingComponents.plafond.isolationAjoutee.anneeIsolation",
    "buildingComponents.plafond.inertie",
    "buildingComponents.plafond.uConnu",
    "buildingComponents.plafond.uValue",
    "buildingComponents.plafond.imageUris[]",
    "buildingComponents.plancher.donneSur",
    "buildingComponents.plancher.typePlancher",
    "buildingComponents.plancher.spb",
    "buildingComponents.plancher.spbIsolee",
    "buildingComponents.plancher.perimetrePlancherExt",
    "buildingComponents.plancher.isolationAjoutee.status",
    "buildingComponents.plancher.isolationAjoutee.interieur",
    "buildingComponents.plancher.isolationAjoutee.exterieur",
    "buildingComponents.plancher.isolationAjoutee.repartie",
    "buildingComponents.plancher.isolationAjoutee.rupturePontsThermiques",
    "buildingComponents.plancher.isolationAjoutee.rIsolantValue",
    "buildingComponents.plancher.isolationAjoutee.epaisseurIsolantCm",
    "buildingComponents.plancher.isolationAjoutee.anneeIsolation",
    "buildingComponents.plancher.inertie",
    "buildingComponents.plancher.uConnu",
    "buildingComponents.plancher.uValue",
    "buildingComponents.plancher.imageUris[]",
    "buildingComponents.porte.implantation",
    "buildingComponents.porte.retourIsolant",
    "buildingComponents.porte.nature",
    "buildingComponents.porte.paroiSelectionnee",
    "buildingComponents.porte.soustraireSurfaceParoi",
    "buildingComponents.porte.pasEnContactParoiOpaque",
    "buildingComponents.porte.imageUris[]",
    "buildingComponents.portes[].implantation",
    "buildingComponents.portes[].retourIsolant",
    "buildingComponents.portes[].nature",
    "buildingComponents.portes[].paroiSelectionnee",
    "buildingComponents.portes[].soustraireSurfaceParoi",
    "buildingComponents.portes[].pasEnContactParoiOpaque",
    "buildingComponents.portes[].imageUris[]",
    "buildingComponents.fenetres.typeMenuiserie",
    "buildingComponents.fenetres.typePose",
    "buildingComponents.fenetres.materiau",
    "buildingComponents.fenetres.fermetures",
    "buildingComponents.fenetres.paroiSelectionnee",
    "buildingComponents.fenetres.soustraireSurfaceParoi",
    "buildingComponents.fenetres.verandaOuPasContactOpaque",
    "buildingComponents.fenetres.inclinaison",
    "buildingComponents.fenetres.orientation",
    "buildingComponents.fenetres.imageUris[]",
    "buildingComponents.fenetresList[].typeMenuiserie",
    "buildingComponents.fenetresList[].typePose",
    "buildingComponents.fenetresList[].materiau",
    "buildingComponents.fenetresList[].fermetures",
    "buildingComponents.fenetresList[].paroiSelectionnee",
    "buildingComponents.fenetresList[].soustraireSurfaceParoi",
    "buildingComponents.fenetresList[].verandaOuPasContactOpaque",
    "buildingComponents.fenetresList[].inclinaison",
    "buildingComponents.fenetresList[].orientation",
    "buildingComponents.fenetresList[].imageUris[]",
    "buildingComponents.chauffage.natureInstallation",
    "buildingComponents.chauffage.filtreGenerateur",
    "buildingComponents.chauffage.generateur",
    "buildingComponents.chauffage.autreGenerateur",
    "buildingComponents.chauffage.anneeInstallation",
    "buildingComponents.chauffage.anneeEstimee",
    "buildingComponents.chauffage.emetteurs",
    "buildingComponents.chauffage.rendements",
    "buildingComponents.chauffage.commentaires",
    "buildingComponents.chauffage.recommandations",
    "buildingComponents.chauffage.justificatifs",
    "buildingComponents.chauffage.imageUris[]",
    "buildingComponents.ecs.description",
    "buildingComponents.ecs.type",
    "buildingComponents.ecs.generateur",
    "buildingComponents.ecs.energie",
    "buildingComponents.ecs.anneeInstallation",
    "buildingComponents.ecs.contenanceBallon",
    "buildingComponents.ecs.imageUris[]",
]


@dataclass
class FieldMapStatus:
    targets: List[str] = field(default_factory=list)

    def add(self, target: str) -> None:
        if target and target not in self.targets:
            self.targets.append(target)


class MappingTracker:
    def __init__(self) -> None:
        self.by_field: Dict[str, FieldMapStatus] = {k: FieldMapStatus() for k in ALL_APP_FIELDS}

    def mark(self, source_field: str, target: str) -> None:
        if source_field not in self.by_field:
            self.by_field[source_field] = FieldMapStatus()
        self.by_field[source_field].add(target)

    def build_report(self) -> List[Dict[str, Any]]:
        rows: List[Dict[str, Any]] = []
        for field_name in ALL_APP_FIELDS:
            targets = self.by_field.get(field_name, FieldMapStatus()).targets
            status = "mapped" if targets else "not_mapped_yet"
            reason = ""
            if not targets:
                if "audit" in field_name.lower():
                    reason = "audit_scope_excluded"
                elif "imageUris" in field_name or "File" in field_name or "Uri" in field_name or "DataUrl" in field_name:
                    reason = "asset_or_attachment_not_mapped"
                elif field_name.startswith("householdFiscalResources"):
                    reason = "not_present_in_admin_dpe_input_tables"
                else:
                    reason = "mapping_pending"
            rows.append(
                {
                    "field": field_name,
                    "status": status,
                    "targets": targets,
                    "reason": reason,
                }
            )
        return rows


def has_meaningful_data(value: Any) -> bool:
    if value is None:
        return False
    if isinstance(value, bool):
        return value
    if isinstance(value, (int, float)):
        return True
    if isinstance(value, str):
        return value.strip() != ""
    if isinstance(value, list):
        return any(has_meaningful_data(v) for v in value)
    if isinstance(value, dict):
        return any(has_meaningful_data(v) for v in value.values())
    return False


def get_entry_payload(path: Path) -> Dict[str, Any]:
    data = json.loads(path.read_text(encoding="utf-8"))
    if isinstance(data, dict) and isinstance(data.get("data"), dict):
        return data["data"]
    if isinstance(data, dict):
        return data
    raise ValueError("Unsupported JSON structure for entry payload")


def detect_encoding(raw: bytes) -> str:
    try:
        raw.decode("utf-8")
        return "utf-8"
    except UnicodeDecodeError:
        return "latin1"


def read_text_with_encoding(path: Path) -> Tuple[str, str]:
    raw = path.read_bytes()
    enc = detect_encoding(raw)
    return raw.decode(enc), enc


def write_text_with_encoding(path: Path, text: str, encoding: str) -> None:
    path.write_bytes(text.encode(encoding, errors="replace"))


def sanitize_text(value: Any) -> str:
    # Keep semantic symbols readable in Latin-1 outputs.
    return str(value).replace("≤", "<=").replace("≥", ">=")


def clear_text_nodes(xml_text: str) -> str:
    # Clear all text values while preserving the XML tag skeleton.
    return re.sub(r">[^<]*<", "><", xml_text)


def replace_tag(text: str, tag: str, value: str, replace_all: bool = False) -> str:
    if value is None:
        return text
    value = sanitize_text(value)
    pattern = re.compile(rf"(<{re.escape(tag)}>)(.*?)(</{re.escape(tag)}>)", re.S)
    count = 0 if replace_all else 1
    return pattern.sub(lambda m: f"{m.group(1)}{value}{m.group(3)}", text, count=count)


def extract_first_tag_value(text: str, tag: str) -> str:
    m = re.search(rf"<{re.escape(tag)}>(.*?)</{re.escape(tag)}>", text, re.S)
    if not m:
        return ""
    return m.group(1)


def replace_inside_container(fragment: str, container_tag: str, updates: Dict[str, str]) -> str:
    m = re.search(rf"(<{re.escape(container_tag)}>)(.*?)(</{re.escape(container_tag)}>)", fragment, re.S)
    if not m:
        return fragment
    inner = m.group(2)
    for tag, value in updates.items():
        if value is None:
            continue
        inner = replace_tag(inner, tag, value, replace_all=False)
    return f"{fragment[:m.start()]}{m.group(1)}{inner}{m.group(3)}{fragment[m.end():]}"


def parse_name(full_name: str) -> Tuple[str, str]:
    full_name = (full_name or "").strip()
    if not full_name:
        return "", ""
    parts = full_name.split()
    if len(parts) == 1:
        return parts[0], ""
    return parts[0], " ".join(parts[1:])


def infer_title(full_name: str) -> str:
    n = (full_name or "").lower()
    if any(x in n for x in ["mme", "madame", "mlle"]):
        return "Mme"
    return "M."


def normalize_status_label(property_status: str) -> str:
    v = (property_status or "").strip().lower()
    if v in {"occupant", "occupe", "occupé"}:
        return "Occupé"
    if v in {"owner", "proprietaire", "propriétaire"}:
        return "Propriétaire"
    if v in {"tenant", "locataire"}:
        return "Locataire"
    return property_status or "Autres"


def to_ddmmyyyy(iso_date: str) -> str:
    if not iso_date:
        return ""
    iso_date = iso_date.strip()
    for fmt in ["%Y-%m-%d", "%Y/%m/%d", "%d/%m/%Y"]:
        try:
            d = datetime.strptime(iso_date, fmt)
            return d.strftime("%d/%m/%Y")
        except ValueError:
            pass
    return iso_date


def epoch_ms_to_local_datetime_text(ms: Any) -> str:
    try:
        i = int(ms)
    except (TypeError, ValueError):
        return ""
    d = datetime.fromtimestamp(i / 1000)
    return d.strftime("%d/%m/%Y %H:%M:%S")


def format_float_for_liciel(value: Any, decimals: Optional[int] = None) -> str:
    if value is None:
        return ""
    try:
        f = float(value)
    except (TypeError, ValueError):
        return str(value)
    if decimals is None:
        s = f"{f:.8f}".rstrip("0").rstrip(".")
    else:
        s = f"{f:.{decimals}f}".rstrip("0").rstrip(".")
    return s.replace(".", ",")


def format_float_dot(value: Any, decimals: Optional[int] = None) -> str:
    if value is None:
        return ""
    try:
        f = float(value)
    except (TypeError, ValueError):
        return str(value)
    if decimals is None:
        return f"{f:.8f}".rstrip("0").rstrip(".")
    return f"{f:.{decimals}f}".rstrip("0").rstrip(".")


def parse_address(address: str) -> Dict[str, str]:
    out = {"street": (address or "").strip(), "cp": "", "city": ""}
    a = (address or "").strip()
    if not a:
        return out

    m = re.search(r"\b(\d{5})\b\s+(.+)$", a)
    if m:
        out["cp"] = m.group(1).strip()
        city_raw = m.group(2).strip(" ,")
        out["city"] = f"{city_raw}#France" if city_raw else ""
        out["street"] = a[: m.start()].strip(" ,") or a
    return out


def collect_entry_image_uris(entry: Dict[str, Any]) -> List[str]:
    uris: List[str] = []

    def walk(node: Any) -> None:
        if isinstance(node, dict):
            for key, value in node.items():
                if key == "imageUris" and isinstance(value, list):
                    for item in value:
                        if isinstance(item, str) and item.strip():
                            uris.append(item.strip())
                else:
                    walk(value)
        elif isinstance(node, list):
            for item in node:
                walk(item)

    walk(entry)
    return uris


def infer_construction_period_label(year_text: str) -> str:
    try:
        y = int(str(year_text).strip())
    except ValueError:
        return ""
    if y < 1948:
        return "Avant 1948"
    if y <= 1974:
        return "1948 - 1974"
    if y <= 1982:
        return "1975 - 1982"
    if y <= 1989:
        return "1983 - 1989"
    if y <= 2000:
        return "1990 - 2000"
    if y <= 2005:
        return "2001 - 2005"
    if y <= 2012:
        return "2006 - 2012"
    if y <= 2020:
        return "2013 - 2020"
    return "Après 2020"


def orientation_from_flags(flags: Dict[str, Any]) -> str:
    if not isinstance(flags, dict):
        return ""
    values = []
    if flags.get("nord"):
        values.append("Nord")
    if flags.get("sud"):
        values.append("Sud")
    if flags.get("est"):
        values.append("Est")
    if flags.get("ouest"):
        values.append("Ouest")
    return "/".join(values)


def isolation_label(iso: Dict[str, Any]) -> str:
    if not isinstance(iso, dict):
        return ""
    status = (iso.get("status") or "").strip().lower()
    interieur = bool(iso.get("interieur"))
    exterieur = bool(iso.get("exterieur"))
    repartie = bool(iso.get("repartie"))

    if status == "aucune":
        return "non"
    if exterieur and interieur:
        return "oui [ITE+ITI]"
    if exterieur:
        return "oui [ITE]"
    if interieur:
        return "oui [ITI]"
    if repartie:
        return "oui [répartie]"
    if status:
        return status
    return ""


def combine_non_empty(*values: Any, sep: str = " - ") -> str:
    parts = [str(v).strip() for v in values if str(v or "").strip()]
    return sep.join(parts)


def update_simple_file(path: Path, updates: Dict[str, str]) -> None:
    text, enc = read_text_with_encoding(path)
    for tag, value in updates.items():
        if value is None:
            continue
        text = replace_tag(text, tag, value)
    write_text_with_encoding(path, text, enc)


def update_justificatifs_general(path: Path, values_by_property: Dict[str, str]) -> None:
    text, enc = read_text_with_encoding(path)
    item_pat = re.compile(
        r"(<LiItem_table_Z_DPE_2020_Justificatifs>.*?</LiItem_table_Z_DPE_2020_Justificatifs>)", re.S
    )
    items = item_pat.findall(text)
    if not items:
        return
    out_items: List[str] = []
    for item in items:
        m_prop = re.search(r"<LiColonne_nom_propriete>(.*?)</LiColonne_nom_propriete>", item, re.S)
        if not m_prop:
            out_items.append(item)
            continue
        prop = m_prop.group(1).strip()
        if prop in values_by_property and values_by_property[prop] is not None:
            item = replace_tag(item, "LiColonne_valeur", values_by_property[prop])
        out_items.append(item)

    text = item_pat.sub(lambda _: out_items.pop(0), text)
    write_text_with_encoding(path, text, enc)


def clear_justificatifs_values(path: Path) -> None:
    text, enc = read_text_with_encoding(path)
    text = replace_tag(text, "LiColonne_valeur", "", replace_all=True)
    text = replace_tag(text, "LiColonne_valeur_si_par_defaut", "", replace_all=True)
    write_text_with_encoding(path, text, enc)


def get_component_lists(entry: Dict[str, Any]) -> Dict[str, List[Dict[str, Any]]]:
    bc = entry.get("buildingComponents") or {}

    murs = bc.get("murs") or []
    mur_one = bc.get("mur") or {}
    if not murs and has_meaningful_data(mur_one):
        murs = [mur_one]

    portes = bc.get("portes") or []
    porte_one = bc.get("porte") or {}
    if not portes and has_meaningful_data(porte_one):
        portes = [porte_one]

    fenetres = bc.get("fenetresList") or []
    fenetre_one = bc.get("fenetres") or {}
    if not fenetres and has_meaningful_data(fenetre_one):
        fenetres = [fenetre_one]

    plafond = [bc.get("plafond") or {}] if has_meaningful_data(bc.get("plafond") or {}) else []
    plancher = [bc.get("plancher") or {}] if has_meaningful_data(bc.get("plancher") or {}) else []
    chauffage = [bc.get("chauffage") or {}] if has_meaningful_data(bc.get("chauffage") or {}) else []
    ecs = [bc.get("ecs") or {}] if has_meaningful_data(bc.get("ecs") or {}) else []

    return {
        "Mur": murs,
        "Plafond": plafond,
        "Plancher": plancher,
        "Porte": portes,
        "Fenêtre": fenetres,
        "Chauffage": chauffage,
        "ECSanitaires": ecs,
    }


def map_component_row(
    row: str,
    element_type: str,
    data: Dict[str, Any],
    idx: int,
    tracker: MappingTracker,
    entry: Dict[str, Any],
) -> str:
    if element_type == "Mur":
        surf = data.get("surface")
        orientation = orientation_from_flags(data.get("orientationPrincipale") or {})
        iso = data.get("isolationAjoutee") or {}
        desc = combine_non_empty(data.get("typeMur"), data.get("epaisseur"), data.get("donneSur"), sep=" | ")

        if surf is not None:
            surf_csv = format_float_for_liciel(surf)
            row = replace_tag(row, "LiColonne_Surface_Actuel", surf_csv)
            row = replace_tag(row, "LiColonne_Surface_RecoERE1", surf_csv)
            row = replace_tag(row, "LiColonne_Surface_RecoERE2", surf_csv)
            row = replace_tag(row, "LiColonne_Surface_RecoERE3", surf_csv)
            tracker.mark("buildingComponents.murs[].surface", "Table_Z_DPE_2020_Composants.xml#LiColonne_Surface_Actuel")

        if desc:
            row = replace_tag(row, "LiColonne_Descriptions", desc)
            tracker.mark("buildingComponents.murs[].typeMur", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.murs[].epaisseur", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.murs[].donneSur", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")

        row = replace_inside_container(
            row,
            "LiColonne_XML_Actuel",
            {
                "TxtSurface": format_float_dot(surf),
                "SurfaceFinaleComposant": format_float_for_liciel(surf),
                "Text_donnant_sur_Sext": format_float_for_liciel(data.get("sext")),
                "Text_donnant_sur_Sch": format_float_for_liciel(data.get("sch")),
                "ComboBox_donnant_sur_nom_donnee": str(data.get("donneSur") or ""),
                "Cmb_Composant_Txt": str(data.get("typeMur") or ""),
                "Cmb_Epaisseur_Txt": str(data.get("epaisseur") or ""),
                "Cmb_libelle_composant": desc,
                "Orientation": orientation,
                "type_isolation_justif": isolation_label(iso),
                "Cmb_inertie_lourd": str(data.get("inertie") or ""),
                "U_calcule": format_float_for_liciel(data.get("uValue")) if data.get("uConnu") else "",
                "u_composant": format_float_for_liciel(data.get("uValue")) if data.get("uConnu") else "",
                "u_structure": format_float_for_liciel(data.get("uValue")) if data.get("uConnu") else "",
                "Check_donnant_sur_isole": "1" if data.get("sextIsolee") else "0",
                "Check_donnant_sur_Sch_isole": "1" if data.get("schIsolee") else "0",
                "Check_donnant_sur_Etat_isolation_inconnue": "1" if data.get("isolationParoiDefautInconnu") else "0",
            },
        )

        tracker.mark("buildingComponents.murs[].orientationPrincipale.nord", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Orientation")
        tracker.mark("buildingComponents.murs[].orientationPrincipale.sud", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Orientation")
        tracker.mark("buildingComponents.murs[].orientationPrincipale.est", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Orientation")
        tracker.mark("buildingComponents.murs[].orientationPrincipale.ouest", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Orientation")
        tracker.mark("buildingComponents.murs[].isolationAjoutee.status", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/type_isolation_justif")
        tracker.mark("buildingComponents.murs[].isolationAjoutee.interieur", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/type_isolation_justif")
        tracker.mark("buildingComponents.murs[].isolationAjoutee.exterieur", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/type_isolation_justif")
        tracker.mark("buildingComponents.murs[].isolationAjoutee.repartie", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/type_isolation_justif")
        tracker.mark("buildingComponents.murs[].uConnu", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/U_calcule")
        tracker.mark("buildingComponents.murs[].uValue", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/U_calcule")
        tracker.mark("buildingComponents.murs[].inertie", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Cmb_inertie_lourd")

    elif element_type == "Plafond":
        surf = data.get("sext")
        iso = data.get("isolationAjoutee") or {}
        desc = combine_non_empty(data.get("typePlafond"), data.get("donneSur"), sep=" | ")
        if surf is not None:
            surf_csv = format_float_for_liciel(surf)
            row = replace_tag(row, "LiColonne_Surface_Actuel", surf_csv)
            row = replace_tag(row, "LiColonne_Surface_RecoERE1", surf_csv)
            row = replace_tag(row, "LiColonne_Surface_RecoERE2", surf_csv)
            row = replace_tag(row, "LiColonne_Surface_RecoERE3", surf_csv)
            tracker.mark("buildingComponents.plafond.sext", "Table_Z_DPE_2020_Composants.xml#LiColonne_Surface_Actuel")
        if desc:
            row = replace_tag(row, "LiColonne_Descriptions", desc)
            tracker.mark("buildingComponents.plafond.typePlafond", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.plafond.donneSur", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")

        row = replace_inside_container(
            row,
            "LiColonne_XML_Actuel",
            {
                "TxtSurface": format_float_dot(surf),
                "Text_donnant_sur_Sext": format_float_for_liciel(surf),
                "ComboBox_donnant_sur_nom_donnee": str(data.get("donneSur") or ""),
                "Cmb_Composant_Txt": str(data.get("typePlafond") or ""),
                "Cmb_libelle_composant": desc,
                "type_isolation_justif": isolation_label(iso),
                "Cmb_inertie_lourd": str(data.get("inertie") or ""),
                "U_calcule": format_float_for_liciel(data.get("uValue")) if data.get("uConnu") else "",
                "u_composant": format_float_for_liciel(data.get("uValue")) if data.get("uConnu") else "",
            },
        )
        tracker.mark("buildingComponents.plafond.isolationAjoutee.status", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/type_isolation_justif")
        tracker.mark("buildingComponents.plafond.uConnu", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/U_calcule")
        tracker.mark("buildingComponents.plafond.uValue", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/U_calcule")

    elif element_type == "Plancher":
        surf = data.get("spb")
        iso = data.get("isolationAjoutee") or {}
        desc = combine_non_empty(data.get("typePlancher"), data.get("donneSur"), sep=" | ")
        if surf is not None:
            surf_csv = format_float_for_liciel(surf)
            row = replace_tag(row, "LiColonne_Surface_Actuel", surf_csv)
            row = replace_tag(row, "LiColonne_Surface_RecoERE1", surf_csv)
            row = replace_tag(row, "LiColonne_Surface_RecoERE2", surf_csv)
            row = replace_tag(row, "LiColonne_Surface_RecoERE3", surf_csv)
            tracker.mark("buildingComponents.plancher.spb", "Table_Z_DPE_2020_Composants.xml#LiColonne_Surface_Actuel")
        if desc:
            row = replace_tag(row, "LiColonne_Descriptions", desc)
            tracker.mark("buildingComponents.plancher.typePlancher", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.plancher.donneSur", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")

        row = replace_inside_container(
            row,
            "LiColonne_XML_Actuel",
            {
                "TxtSurface": format_float_dot(surf),
                "SurfaceFinaleComposant": format_float_for_liciel(surf),
                "Text_donnant_sur_SPb": format_float_for_liciel(surf),
                "Text_perimetre_sur_Sext": format_float_for_liciel(data.get("perimetrePlancherExt")),
                "ComboBox_donnant_sur_nom_donnee": str(data.get("donneSur") or ""),
                "Cmb_Composant_Txt": str(data.get("typePlancher") or ""),
                "Cmb_libelle_composant": desc,
                "type_isolation_justif": isolation_label(iso),
                "Cmb_inertie_lourd": str(data.get("inertie") or ""),
                "U_calcule": format_float_for_liciel(data.get("uValue")) if data.get("uConnu") else "",
                "u_composant": format_float_for_liciel(data.get("uValue")) if data.get("uConnu") else "",
                "Check_donnant_sur_isole": "1" if data.get("spbIsolee") else "0",
            },
        )
        tracker.mark("buildingComponents.plancher.perimetrePlancherExt", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Text_perimetre_sur_Sext")
        tracker.mark("buildingComponents.plancher.spbIsolee", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Check_donnant_sur_isole")
        tracker.mark("buildingComponents.plancher.uConnu", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/U_calcule")
        tracker.mark("buildingComponents.plancher.uValue", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/U_calcule")

    elif element_type == "Porte":
        desc = combine_non_empty(data.get("nature"), data.get("implantation"), data.get("paroiSelectionnee"), sep=" | ")
        if desc:
            row = replace_tag(row, "LiColonne_Descriptions", desc)
            tracker.mark("buildingComponents.portes[].nature", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.portes[].implantation", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.portes[].paroiSelectionnee", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
        row = replace_inside_container(
            row,
            "LiColonne_XML_Actuel",
            {
                "Cmb_implantation": str(data.get("implantation") or ""),
                "Nature_text": str(data.get("nature") or ""),
                "Cmb_composition_text": str(data.get("nature") or ""),
                "ComboBox_donnant_sur_nom_donnee": str(data.get("paroiSelectionnee") or ""),
                "Cmb_libelle_composant": desc,
                "Chk_soustraire_surface": "1" if data.get("soustraireSurfaceParoi") else "0",
            },
        )
        tracker.mark("buildingComponents.portes[].soustraireSurfaceParoi", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Chk_soustraire_surface")

    elif element_type == "Fenêtre":
        desc = combine_non_empty(
            data.get("typeMenuiserie"),
            data.get("materiau"),
            data.get("fermetures"),
            data.get("orientation"),
            sep=" | ",
        )
        if desc:
            row = replace_tag(row, "LiColonne_Descriptions", desc)
            tracker.mark("buildingComponents.fenetresList[].typeMenuiserie", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.fenetresList[].materiau", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.fenetresList[].fermetures", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.fenetresList[].orientation", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
        row = replace_inside_container(
            row,
            "LiColonne_XML_Actuel",
            {
                "Cmb_Fenetre_menuiseries_types": str(data.get("typeMenuiserie") or ""),
                "Cmb_Fenetre_Configuration": str(data.get("typePose") or ""),
                "Cmb_Fenetre_menuiseries_materiaux": str(data.get("materiau") or ""),
                "Cmb_Fenetre_Protection_solaire": str(data.get("fermetures") or ""),
                "ComboBox_donnant_sur_nom_donnee": str(data.get("paroiSelectionnee") or ""),
                "Option_inclinaison": str(data.get("inclinaison") or ""),
                "Option_orientation": str(data.get("orientation") or ""),
                "Orientation": str(data.get("orientation") or ""),
                "Chk_soustraire_surface": "1" if data.get("soustraireSurfaceParoi") else "0",
            },
        )
        tracker.mark("buildingComponents.fenetresList[].typePose", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Cmb_Fenetre_Configuration")
        tracker.mark("buildingComponents.fenetresList[].paroiSelectionnee", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/ComboBox_donnant_sur_nom_donnee")
        tracker.mark("buildingComponents.fenetresList[].inclinaison", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Option_inclinaison")

    elif element_type == "Chauffage":
        desc = combine_non_empty(data.get("natureInstallation"), data.get("generateur"), sep=" | ")
        if desc:
            row = replace_tag(row, "LiColonne_Descriptions", desc)
            tracker.mark("buildingComponents.chauffage.natureInstallation", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.chauffage.generateur", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
        row = replace_inside_container(
            row,
            "LiColonne_XML_Actuel",
            {
                "type_generateur_nom": str(data.get("generateur") or data.get("autreGenerateur") or ""),
                "annee_installation": str(data.get("anneeInstallation") or ""),
                "Annee_Installation_estimee": "1" if data.get("anneeEstimee") else "0",
                "data_fiche_technique": combine_non_empty(
                    data.get("emetteurs"),
                    data.get("rendements"),
                    data.get("commentaires"),
                    data.get("recommandations"),
                    data.get("justificatifs"),
                    sep=" | ",
                ),
            },
        )
        tracker.mark("buildingComponents.chauffage.autreGenerateur", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/type_generateur_nom")
        tracker.mark("buildingComponents.chauffage.anneeInstallation", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/annee_installation")
        tracker.mark("buildingComponents.chauffage.anneeEstimee", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Annee_Installation_estimee")
        tracker.mark("buildingComponents.chauffage.emetteurs", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/data_fiche_technique")
        tracker.mark("buildingComponents.chauffage.rendements", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/data_fiche_technique")
        tracker.mark("buildingComponents.chauffage.commentaires", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/data_fiche_technique")
        tracker.mark("buildingComponents.chauffage.recommandations", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/data_fiche_technique")
        tracker.mark("buildingComponents.chauffage.justificatifs", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/data_fiche_technique")

    elif element_type == "ECSanitaires":
        bc = entry.get("buildingComponents") or {}
        top_ecs_type = entry.get("ecsType") or ""
        top_ecs_year = entry.get("ecsYear") or ""
        top_ecs_volume = entry.get("ecsVolume") or ""
        desc = combine_non_empty(data.get("description"), data.get("type"), data.get("generateur"), top_ecs_type, sep=" | ")
        if desc:
            row = replace_tag(row, "LiColonne_Descriptions", desc)
            tracker.mark("buildingComponents.ecs.description", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.ecs.type", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("buildingComponents.ecs.generateur", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
            tracker.mark("ecsType", "Table_Z_DPE_2020_Composants.xml#LiColonne_Descriptions")
        row = replace_inside_container(
            row,
            "LiColonne_XML_Actuel",
            {
                "Cmb_Type_Chauffage_nom_donnee": str(data.get("type") or top_ecs_type),
                "type_generateur_nom": str(data.get("generateur") or top_ecs_type),
                "energie_nom": str(data.get("energie") or ""),
                "annee_installation": str(data.get("anneeInstallation") or top_ecs_year),
                "Cmb_Vs_Ballon": str(data.get("contenanceBallon") or top_ecs_volume),
                "Txt_nb_niveaux": format_float_for_liciel(entry.get("levelsCount")),
            },
        )
        tracker.mark("buildingComponents.ecs.energie", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/energie_nom")
        tracker.mark("buildingComponents.ecs.anneeInstallation", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/annee_installation")
        tracker.mark("buildingComponents.ecs.contenanceBallon", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Cmb_Vs_Ballon")
        tracker.mark("ecsYear", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/annee_installation")
        tracker.mark("ecsVolume", "Table_Z_DPE_2020_Composants.xml#LiColonne_XML_Actuel/Cmb_Vs_Ballon")

    # Unused idx kept for future detailed matching by row number and justificatifs keys.
    _ = idx
    return row


def update_composants_file(path: Path, entry: Dict[str, Any], tracker: MappingTracker) -> None:
    text, enc = read_text_with_encoding(path)
    items_pat = re.compile(r"(<LiItem_table_Z_DPE_2020_Composants>.*?</LiItem_table_Z_DPE_2020_Composants>)", re.S)
    items = items_pat.findall(text)
    if not items:
        return

    comp_lists = get_component_lists(entry)
    idx_by_type: Dict[str, int] = {}
    updated_items: List[str] = []

    for row in items:
        m_type = re.search(r"<LiColonne_Elements>(.*?)</LiColonne_Elements>", row, re.S)
        if not m_type:
            updated_items.append(row)
            continue
        element_type = m_type.group(1).strip()
        m_key = re.search(r"<LiColonne_Clef>(.*?)</LiColonne_Clef>", row, re.S)
        key = m_key.group(1).strip() if m_key else ""
        idx = idx_by_type.get(element_type, 0)
        idx_by_type[element_type] = idx + 1

        # Remove template values while preserving full row skeleton (incl. nested XML blocks).
        row = clear_text_nodes(row)
        row = replace_tag(row, "LiColonne_Elements", element_type)
        if key:
            row = replace_tag(row, "LiColonne_Clef", key)

        values = comp_lists.get(element_type, [])
        if idx < len(values):
            row = replace_tag(row, "LiColonne_Elements_nom", f"{element_type} {idx + 1}")
            row = map_component_row(row, element_type, values[idx], idx, tracker, entry)
        updated_items.append(row)

    text = items_pat.sub(lambda _: updated_items.pop(0), text)
    write_text_with_encoding(path, text, enc)


def apply_admin_mapping(xml_dir: Path, entry: Dict[str, Any], tracker: MappingTracker) -> None:
    full_name = str(entry.get("fullName") or "").strip()
    first_name, last_name = parse_name(full_name)
    title = infer_title(full_name)

    associated = str(entry.get("associatedClientName") or "").strip()
    donor_name = associated or full_name

    addr = parse_address(str(entry.get("address") or ""))
    cp = addr["cp"]
    city = addr["city"]
    street = addr["street"]

    phone = str(entry.get("phone") or "")
    email = str(entry.get("email") or "")

    status_label = normalize_status_label(str(entry.get("propertyStatus") or ""))

    rdv_date = to_ddmmyyyy(str(entry.get("rendezVousDate") or entry.get("visitDate") or ""))
    visit_date = to_ddmmyyyy(str(entry.get("visitDate") or ""))
    contract_date = to_ddmmyyyy(str(entry.get("contractDate") or ""))
    created_at = epoch_ms_to_local_datetime_text(entry.get("createdAt"))

    admin_file = xml_dir / "Table_Admin_Donnees_Dossiers.xml"
    general_bien_file = xml_dir / "Table_General_Bien.xml"

    # JSON-only behavior: wipe template payload values first.
    admin_text, admin_enc = read_text_with_encoding(admin_file)
    write_text_with_encoding(admin_file, clear_text_nodes(admin_text), admin_enc)
    gb_text, gb_enc = read_text_with_encoding(general_bien_file)
    write_text_with_encoding(general_bien_file, clear_text_nodes(gb_text), gb_enc)

    admin_updates = {
        "LiColonne_dordre_Entete": title,
        "LiColonne_dordre_nom": donor_name,
        "LiColonne_dordre_adresse": street,
        "LiColonne_dordre_cp": cp,
        "LiColonne_dordre_ville": city,
        "LiColonne_dordre_tel": phone,
        "LiColonne_dordre_mail": email,
        "LiColonne_proprietaire_Entete": title,
        "LiColonne_proprietaire_nom": full_name,
        "LiColonne_proprietaire_adresse": street,
        "LiColonne_proprietaire_cp": cp,
        "LiColonne_proprietaire_ville": city,
        "LiColonne_proprietaire_tel": phone,
        "LiColonne_proprietaire_mail": email,
        "LiColonne_bien_adresse": street,
        "LiColonne_bien_cp": cp,
        "LiColonne_bien_ville": city,
        "LiColonne_rdv_date": rdv_date,
        "LiColonne_rdv_contact_nom_tel": combine_non_empty(full_name, phone, sep=" "),
        "LiColonne_notaire_Entete": title,
        "LiColonne_notaire_nom": full_name,
        "LiColonne_notaire_adresse": street,
        "LiColonne_notaire_cp": cp,
        "LiColonne_notaire_ville": city,
        "LiColonne_notaire_tel": phone,
        "LiColonne_notaire_mail": email,
        "LiColonne_Donnee4": status_label,
        "LiColonne_Donnee7": created_at,
        "LiColonne_Donnee12": title,
        "LiColonne_Donnee13": full_name,
        "LiColonne_Donnee14": street,
        "LiColonne_Donnee15": cp,
        "LiColonne_Donnee16": city,
        "LiColonne_Commerciaux": donor_name,
        "LiColonne_Date_commande": contract_date,
        "LiColonne_facturation_restante": format_float_for_liciel(entry.get("invoiceAmount")),
    }
    update_simple_file(admin_file, admin_updates)

    tracker.mark("fullName", "Table_Admin_Donnees_Dossiers.xml#LiColonne_proprietaire_nom")
    tracker.mark("associatedClientName", "Table_Admin_Donnees_Dossiers.xml#LiColonne_dordre_nom")
    tracker.mark("address", "Table_Admin_Donnees_Dossiers.xml#LiColonne_bien_adresse")
    tracker.mark("phone", "Table_Admin_Donnees_Dossiers.xml#LiColonne_dordre_tel")
    tracker.mark("email", "Table_Admin_Donnees_Dossiers.xml#LiColonne_dordre_mail")
    tracker.mark("rendezVousDate", "Table_Admin_Donnees_Dossiers.xml#LiColonne_rdv_date")
    tracker.mark("visitDate", "Table_Admin_Donnees_Dossiers.xml#LiColonne_rdv_date")
    tracker.mark("contractDate", "Table_Admin_Donnees_Dossiers.xml#LiColonne_Date_commande")
    tracker.mark("createdAt", "Table_Admin_Donnees_Dossiers.xml#LiColonne_Donnee7")
    tracker.mark("propertyStatus", "Table_Admin_Donnees_Dossiers.xml#LiColonne_Donnee4")
    tracker.mark("invoiceAmount", "Table_Admin_Donnees_Dossiers.xml#LiColonne_facturation_restante")

    general_updates = {
        "LiColonne_DOrdre_Entete": title,
        "LiColonne_DOrdre_Nom": donor_name,
        "LiColonne_DOrdre_Adresse1": street,
        "LiColonne_DOrdre_Departement": cp,
        "LiColonne_DOrdre_Commune": city,
        "LiColonne_DOrdre_Tel": phone,
        "LiColonne_DOrdre_Mail": email,
        "LiColonne_Prop_Entete": title,
        "LiColonne_Prop_Nom": full_name,
        "LiColonne_Prop_Adresse1": street,
        "LiColonne_Prop_Departement": cp,
        "LiColonne_Prop_Commune": city,
        "LiColonne_Prop_Tel": phone,
        "LiColonne_Prop_Mail": email,
        "LiColonne_LOC_Entete": title,
        "LiColonne_LOC_Nom": full_name,
        "LiColonne_LOC_Adresse1": street,
        "LiColonne_LOC_Departement": cp,
        "LiColonne_LOC_Commune": city,
        "LiColonne_Loc_Tel": phone,
        "LiColonne_Loc_Mail": email,
        "LiColonne_Immeuble_Adresse1": street,
        "LiColonne_Immeuble_Departement": cp,
        "LiColonne_Immeuble_Commune": city,
        "LiColonne_Immeuble_Accompagnateur": f"{title} {full_name}".strip(),
        "LiColonne_Immeuble_Occupe_vide": status_label,
        "LiColonne_DOrdre_Type": status_label,
        "LiColonne_Mission_Date_Visite": visit_date,
    }
    update_simple_file(general_bien_file, general_updates)

    tracker.mark("propertyStatus", "Table_General_Bien.xml#LiColonne_Immeuble_Occupe_vide")
    tracker.mark("visitDate", "Table_General_Bien.xml#LiColonne_Mission_Date_Visite")

    # Helpful split for systems that need separate names later.
    if first_name or last_name:
        tracker.mark("fullName", "Table_General_Bien.xml#LiColonne_Gen_Nom_operateur_UniquementNomFamille (reserved for future operator mapping)")


def apply_dpe_mapping(xml_dir: Path, entry: Dict[str, Any], tracker: MappingTracker) -> None:
    dpe_general_file = xml_dir / "Table_Z_DPE_2020_General.xml"
    justifs_file = xml_dir / "Table_Z_DPE_2020_Justificatifs.xml"
    composants_file = xml_dir / "Table_Z_DPE_2020_Composants.xml"

    # JSON-only behavior: wipe template payload values first.
    dpe_text, dpe_enc = read_text_with_encoding(dpe_general_file)
    write_text_with_encoding(dpe_general_file, clear_text_nodes(dpe_text), dpe_enc)
    clear_justificatifs_values(justifs_file)

    construction_year = str(entry.get("constructionYear") or "")
    construction_period = infer_construction_period_label(construction_year)

    dpe_general_updates = {
        "LiColonne_TxtSurfaceHabitable": format_float_for_liciel(entry.get("habitableSurface")),
        "LiColonne_Txt_surface_chauffee_logement": format_float_for_liciel(entry.get("heatedSurface")),
        "LiColonne_Cmb_Nb_niveau": format_float_for_liciel(entry.get("levelsCount")),
        "LiColonne_TXT_annee_construction": construction_year,
        "LiColonne_Cmb_annee_construction_nom_donnee": construction_period,
        "LiColonne_Cmb_Nb_occupant": str(entry.get("householdPeopleCount") or ""),
        "LiColonne_Cmb_equipement_ecs": str(entry.get("ecsType") or ""),
        "LiColonne_Txt_Cmb_ECS_dpe_plus": str(entry.get("ecsType") or ""),
    }
    update_simple_file(dpe_general_file, dpe_general_updates)

    tracker.mark("habitableSurface", "Table_Z_DPE_2020_General.xml#LiColonne_TxtSurfaceHabitable")
    tracker.mark("heatedSurface", "Table_Z_DPE_2020_General.xml#LiColonne_Txt_surface_chauffee_logement")
    tracker.mark("levelsCount", "Table_Z_DPE_2020_General.xml#LiColonne_Cmb_Nb_niveau")
    tracker.mark("constructionYear", "Table_Z_DPE_2020_General.xml#LiColonne_TXT_annee_construction")
    tracker.mark("householdPeopleCount", "Table_Z_DPE_2020_General.xml#LiColonne_Cmb_Nb_occupant")
    tracker.mark("ecsType", "Table_Z_DPE_2020_General.xml#LiColonne_Cmb_equipement_ecs")

    justif_updates = {
        "Txt_Cmb_annee_construction_Texte": construction_year,
        "Surface_habitable": format_float_for_liciel(entry.get("habitableSurface")),
        "Txt_Cmb_Nb_niveau": format_float_for_liciel(entry.get("levelsCount")),
        "Txt_Cmb_Nb_occupant": str(entry.get("householdPeopleCount") or ""),
        "Txt_surface_chauffee_logement": format_float_for_liciel(entry.get("heatedSurface")),
        "Txt_Cmb_ECS_dpe_plus": str(entry.get("ecsType") or ""),
    }
    update_justificatifs_general(justifs_file, justif_updates)

    tracker.mark("constructionYear", "Table_Z_DPE_2020_Justificatifs.xml#Txt_Cmb_annee_construction_Texte")
    tracker.mark("habitableSurface", "Table_Z_DPE_2020_Justificatifs.xml#Surface_habitable")
    tracker.mark("levelsCount", "Table_Z_DPE_2020_Justificatifs.xml#Txt_Cmb_Nb_niveau")
    tracker.mark("householdPeopleCount", "Table_Z_DPE_2020_Justificatifs.xml#Txt_Cmb_Nb_occupant")
    tracker.mark("heatedSurface", "Table_Z_DPE_2020_Justificatifs.xml#Txt_surface_chauffee_logement")
    tracker.mark("ecsType", "Table_Z_DPE_2020_Justificatifs.xml#Txt_Cmb_ECS_dpe_plus")

    update_composants_file(composants_file, entry, tracker)


def apply_root_dossier_mapping(package_root: Path, entry: Dict[str, Any], tracker: MappingTracker) -> None:
    root_file = package_root / "LICIEL_Dossiers.Donnees_Dossiers.xml"
    if not root_file.exists():
        return

    full_name = str(entry.get("fullName") or "").strip()
    title = infer_title(full_name)
    associated = str(entry.get("associatedClientName") or "").strip()
    donor_name = associated or full_name

    addr = parse_address(str(entry.get("address") or ""))
    cp = addr["cp"]
    city = addr["city"]
    street = addr["street"]
    phone = str(entry.get("phone") or "")
    email = str(entry.get("email") or "")
    status_label = normalize_status_label(str(entry.get("propertyStatus") or ""))
    rdv_date = to_ddmmyyyy(str(entry.get("rendezVousDate") or entry.get("visitDate") or ""))
    contract_date = to_ddmmyyyy(str(entry.get("contractDate") or ""))
    created_at = epoch_ms_to_local_datetime_text(entry.get("createdAt"))

    text, enc = read_text_with_encoding(root_file)
    keep_tags = [
        "id",
        "Num_devis_numero",
        "Num_dossier",
        "Num_dossier_lie",
        "dossier_Acces",
        "dossier_Nom",
        "dossier_Acces_relatif",
        "dossier_Archive",
        "dossier_clot",
        "dossier_etat_rapport",
        "rapport_type",
        "bien_description_cases",
        "type_diagnostics",
        "Date_paiement_codee",
    ]
    kept: Dict[str, str] = {t: extract_first_tag_value(text, t) for t in keep_tags}

    text = clear_text_nodes(text)
    for tag, value in kept.items():
        text = replace_tag(text, tag, value)

    updates = {
        "dordre_Entete": title,
        "dordre_nom": donor_name,
        "dordre_adresse": street,
        "dordre_cp": cp,
        "dordre_ville": city,
        "dordre_tel": phone,
        "dordre_mail": email,
        "proprietaire_Entete": title,
        "proprietaire_nom": full_name,
        "proprietaire_adresse": street,
        "proprietaire_cp": cp,
        "proprietaire_ville": city,
        "proprietaire_tel": phone,
        "proprietaire_mail": email,
        "bien_adresse": street,
        "bien_cp": cp,
        "bien_ville": city,
        "rdv_date": rdv_date,
        "rdv_contact_nom_tel": combine_non_empty(f"{title}", full_name, phone, sep=" ").strip(),
        "notaire_Entete": title,
        "notaire_nom": full_name,
        "notaire_adresse": street,
        "notaire_cp": cp,
        "notaire_ville": city,
        "notaire_tel": phone,
        "notaire_mail": email,
        "Donnee4": status_label,
        "Donnee7": created_at,
        "Donnee12": title,
        "Donnee13": full_name,
        "Donnee14": street,
        "Donnee15": cp,
        "Donnee16": city,
        "Commerciaux": donor_name,
        "Date_commande": contract_date,
        "facturation_restante": format_float_for_liciel(entry.get("invoiceAmount")),
        "type_de_dossier": "DPE",
        "conclusion": "",
        "rapport_destinataires": "",
        "rapport_destinataires_mail": "",
        "operateur_reperage": "",
    }
    for tag, value in updates.items():
        text = replace_tag(text, tag, value)

    write_text_with_encoding(root_file, text, enc)

    tracker.mark("fullName", "LICIEL_Dossiers.Donnees_Dossiers.xml#proprietaire_nom")
    tracker.mark("associatedClientName", "LICIEL_Dossiers.Donnees_Dossiers.xml#dordre_nom")
    tracker.mark("address", "LICIEL_Dossiers.Donnees_Dossiers.xml#bien_adresse")
    tracker.mark("phone", "LICIEL_Dossiers.Donnees_Dossiers.xml#dordre_tel")
    tracker.mark("email", "LICIEL_Dossiers.Donnees_Dossiers.xml#dordre_mail")
    tracker.mark("rendezVousDate", "LICIEL_Dossiers.Donnees_Dossiers.xml#rdv_date")
    tracker.mark("visitDate", "LICIEL_Dossiers.Donnees_Dossiers.xml#rdv_date")
    tracker.mark("contractDate", "LICIEL_Dossiers.Donnees_Dossiers.xml#Date_commande")
    tracker.mark("createdAt", "LICIEL_Dossiers.Donnees_Dossiers.xml#Donnee7")
    tracker.mark("propertyStatus", "LICIEL_Dossiers.Donnees_Dossiers.xml#Donnee4")
    tracker.mark("invoiceAmount", "LICIEL_Dossiers.Donnees_Dossiers.xml#facturation_restante")


def find_single_dossier_xml_dir(package_root: Path) -> Path:
    candidates = sorted(package_root.glob("Dossiers_*/*/XML"))
    if not candidates:
        raise FileNotFoundError(f"Could not find dossier XML directory inside {package_root}")
    if len(candidates) > 1:
        # Keep deterministic first for now.
        return candidates[0]
    return candidates[0]


def clone_template(template_root: Path, output_root: Path, overwrite: bool) -> None:
    if output_root.exists():
        if not overwrite:
            raise FileExistsError(f"Output exists: {output_root}. Use --overwrite to replace it.")
        shutil.rmtree(output_root)
    shutil.copytree(template_root, output_root)


def scrub_unmapped_xml_payloads(xml_dir: Path) -> None:
    # Remove template-calculated/signed/audit payloads that are outside the
    # current mapping scope (admin + DPE inputs only).
    scrub_globs = [
        "Dossier_ADEME_AUDIT*.xml",
        "Table_Admin_Donnees_GeoCodageBan.xml",
        "Table_General_Bien_conclusions.xml",
        "Table_General_Desciption_*.xml",
        "Table_General_Operateurs_General.xml",
        "Table_General_Plan_General.xml",
        "Table_Z_Conclusions*.xml",
        "Table_Z_DPE_2020_Composants_SR*.xml",
        "Table_Z_DPE_2020_Details_Calcul*.xml",
        "Table_Z_DPE_2020_Details_simulations*.xml",
        "Table_Z_DPE_2020_Ecart_Reperage.xml",
        "Table_Z_DPE_2020_Gestion_Entretien.xml",
        "Table_Z_DPE_2020_Resultats_Calcul*.xml",
        "Table_Z_DPE_2020_Senario_Details*.xml",
        "Table_Z_DPE_ERE.xml",
    ]
    for pattern in scrub_globs:
        for p in xml_dir.glob(pattern):
            if not p.is_file():
                continue
            text, enc = read_text_with_encoding(p)
            write_text_with_encoding(p, clear_text_nodes(text), enc)


def scrub_out_of_scope_dossier_artifacts(package_root: Path) -> None:
    for dossier_dir in package_root.glob("Dossiers_*/*"):
        if not dossier_dir.is_dir():
            continue

        # Remove exported report artifacts from the template package.
        for p in dossier_dir.glob("*.docx"):
            if p.is_file():
                p.unlink()
        for p in dossier_dir.glob("*.pdf"):
            if p.is_file():
                p.unlink()

        # Remove historical snapshot archives from template history.
        version_dir = dossier_dir / "Version"
        if version_dir.exists():
            for p in version_dir.rglob("*"):
                if p.is_file():
                    p.unlink()

        # Keep ADEME audit XML skeleton but wipe payload values.
        for p in dossier_dir.glob("*Dossier_ADEME_AUDIT*.xml"):
            if p.is_file():
                text, enc = read_text_with_encoding(p)
                write_text_with_encoding(p, clear_text_nodes(text), enc)

        # Non-XML ADEME log with old template values.
        ade_log = dossier_dir / "XML" / "Dossier_ADEME_AUDIT_Log.ini"
        if ade_log.exists():
            ade_log.write_text("", encoding="utf-8")


def strip_template_picture_data_if_none(package_root: Path, xml_dir: Path, entry: Dict[str, Any]) -> None:
    image_uris = collect_entry_image_uris(entry)
    if image_uris:
        return

    # Remove XML payload values for photo tables.
    for name in ["Table_General_Photo.xml", "Table_General_Photo_General.xml"]:
        p = xml_dir / name
        if p.exists():
            text, enc = read_text_with_encoding(p)
            write_text_with_encoding(p, clear_text_nodes(text), enc)

    # Remove copied photo/image assets from template.
    for dossier_dir in package_root.glob("Dossiers_*/*"):
        for folder_name in ["photos", "images", "plan"]:
            folder = dossier_dir / folder_name
            if not folder.exists():
                continue
            for child in folder.rglob("*"):
                if child.is_file():
                    child.unlink()
        for scen_dir in dossier_dir.glob("plan_scenario*"):
            if not scen_dir.exists():
                continue
            for child in scen_dir.rglob("*"):
                if child.is_file():
                    child.unlink()


def write_mapping_report(path: Path, report_rows: List[Dict[str, Any]]) -> None:
    payload = {
        "generated_at": datetime.now(timezone.utc).isoformat(),
        "scope": "administratif + dpe_input (audit/sortie excluded)",
        "fields_total": len(report_rows),
        "mapped_count": sum(1 for r in report_rows if r["status"] == "mapped"),
        "not_mapped_count": sum(1 for r in report_rows if r["status"] != "mapped"),
        "fields": report_rows,
    }
    path.write_text(json.dumps(payload, indent=2, ensure_ascii=False), encoding="utf-8")


def parse_args() -> argparse.Namespace:
    p = argparse.ArgumentParser(description="Generate Liciel dossier from crea_app entry JSON")
    p.add_argument("--entry-json", required=True, type=Path, help="Path to entry JSON (raw AuditEntry or wrapper with data)")
    p.add_argument("--template-root", required=True, type=Path, help="Path to Liciel template dossier package root")
    p.add_argument("--output-root", required=True, type=Path, help="Path to generated dossier package root")
    p.add_argument("--overwrite", action="store_true", help="Overwrite output-root if it exists")
    return p.parse_args()


def main() -> int:
    args = parse_args()
    entry = get_entry_payload(args.entry_json)

    tracker = MappingTracker()

    clone_template(args.template_root, args.output_root, overwrite=args.overwrite)
    xml_dir = find_single_dossier_xml_dir(args.output_root)
    scrub_unmapped_xml_payloads(xml_dir)
    scrub_out_of_scope_dossier_artifacts(args.output_root)
    strip_template_picture_data_if_none(args.output_root, xml_dir, entry)

    apply_root_dossier_mapping(args.output_root, entry, tracker)
    apply_admin_mapping(xml_dir, entry, tracker)
    apply_dpe_mapping(xml_dir, entry, tracker)

    report_path = args.output_root / "mapping_admin_dpe_report.json"
    report_rows = tracker.build_report()
    write_mapping_report(report_path, report_rows)

    mapped_count = sum(1 for r in report_rows if r["status"] == "mapped")
    print(f"Generated dossier: {args.output_root}")
    print(f"Mapped fields: {mapped_count}/{len(report_rows)}")
    print(f"Mapping report: {report_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
