#!/usr/bin/env python3
"""Merangkum hasil uji instrumentasi jadi anotasi GitHub Actions.

Kenapa ada: log mentah & artefak sebuah run tidak terbaca dari agen ini, tetapi
**anotasi** (lewat check-runs API) terbaca. Jadi kegagalan tes harus dilaporkan
sebagai anotasi yang ringkas dan jelas, bukan hanya tersimpan di XML.

Pemakaian:
  python3 tools/lapor_uji.py            # baca app/build/outputs/androidTest-results
  python3 tools/lapor_uji.py --dir PATH # baca folder lain

Keluaran: baris `::error …` / `::notice …` untuk GitHub Actions, dan ringkasan
ke stdout. Selalu keluar dengan kode 0 supaya tidak menutupi kegagalan asli.
"""
from __future__ import annotations

import argparse
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
BAWAAN = ROOT / "app" / "build" / "outputs" / "androidTest-results"


def bersih(teks: str, batas: int = 1200) -> str:
    """Satu baris, tanpa karakter yang merusak perintah workflow."""
    satu = " | ".join(b.strip() for b in teks.splitlines() if b.strip())
    satu = satu.replace("\r", " ").replace("%", " procent ")
    return satu[:batas]


def lapor(level: str, judul: str, pesan: str) -> None:
    print(f"::{level} title={judul}::{pesan}")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dir", default=str(BAWAAN))
    args = parser.parse_args()

    folder = Path(args.dir)
    berkas = sorted(folder.rglob("*.xml")) if folder.exists() else []
    if not berkas:
        lapor("warning", "Hasil uji tidak ditemukan", f"Tidak ada XML di {folder}")
        return 0

    total = gagal = lewat = 0
    for path in berkas:
        try:
            akar = ET.parse(path).getroot()
        except ET.ParseError as galat:
            lapor("warning", "XML hasil uji rusak", f"{path.name}: {galat}")
            continue
        for kasus in akar.iter("testcase"):
            total += 1
            nama = f"{kasus.get('classname', '?').split('.')[-1]}.{kasus.get('name', '?')}"
            masalah = None
            for tag in ("failure", "error"):
                node = kasus.find(tag)
                if node is not None:
                    masalah = node
                    break
            if masalah is None:
                lewat += 1
                continue
            gagal += 1
            isi = (masalah.get("message") or "") + " " + (masalah.text or "")
            lapor("error", f"Tes gagal: {nama}", bersih(isi, 1800))

    ringkas = f"{lewat}/{total} tes lulus, {gagal} gagal"
    if gagal:
        lapor("error", "Ringkasan uji instrumentasi", ringkas)
    else:
        lapor("notice", "Ringkasan uji instrumentasi", ringkas)
    print(ringkas)
    return 0


if __name__ == "__main__":
    sys.exit(main())
