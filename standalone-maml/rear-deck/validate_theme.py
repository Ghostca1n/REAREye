#!/usr/bin/env python3
"""Validate and optionally package the REAREye Rear Deck MAML theme."""
from __future__ import annotations

import argparse
import pathlib
import zipfile
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent
MANIFEST = ROOT / "manifest.xml"
OUTPUT = ROOT / "rear-deck.zip"


def validate() -> None:
    root = ET.parse(MANIFEST).getroot()
    if root.tag != "Screen" or root.get("rearActivityPicker") != "true":
        raise SystemExit("Invalid MAML Screen root or missing rearActivityPicker flag")

    binders = root.find("VariableBinders")
    if binders is None:
        raise SystemExit("VariableBinders is missing")
    for tag in (
        "RearDisplayBinder",
        "RearSystemStatsBinder",
        "RearActivityAppsBinder",
        "RearActivitiesBinder",
    ):
        if binders.find(tag) is None:
            raise SystemExit(f"Required binder missing: {tag}")

    host = root.find(".//ActivityHost")
    if host is None or host.get("componentExp") != "@ra_component":
        raise SystemExit("Secure REAREye ActivityHost integration is missing")

    expressions = [node.get("textExp", "") for node in root.findall(".//Text")]
    if not any("#stats.batteryPercent" in value and "#stats.ramPercent" in value
               for value in expressions):
        raise SystemExit("Live battery/RAM status expression is missing")

    print("PASS: MAML XML, REAREye app/activity binders, ActivityHost and system stats.")


def package() -> None:
    info = zipfile.ZipInfo("manifest.xml", date_time=(2020, 1, 1, 0, 0, 0))
    info.compress_type = zipfile.ZIP_DEFLATED
    info.external_attr = 0o100644 << 16
    with zipfile.ZipFile(OUTPUT, "w") as archive:
        archive.writestr(info, MANIFEST.read_bytes())
    with zipfile.ZipFile(OUTPUT) as archive:
        if archive.namelist() != ["manifest.xml"]:
            raise SystemExit("Unexpected ZIP layout")
        archive.testzip() and (_ for _ in ()).throw(SystemExit("ZIP CRC check failed"))
    print(f"Created {OUTPUT}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--package", action="store_true", help="create rear-deck.zip")
    args = parser.parse_args()
    validate()
    if args.package:
        package()
