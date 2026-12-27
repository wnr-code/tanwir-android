#!/usr/bin/env python3
"""Cetak isi layar (dari dump UiAutomator) sebagai anotasi GitHub Actions.

Dipakai saat uji antarmuka gagal: anotasi inilah satu-satunya cara membaca apa
yang sebenarnya tampil di emulator (log dan artefak run tidak terbaca agen).

Pemakaian: python3 tools/isi_layar.py [ui.xml]
"""
from __future__ import annotations

import re
import sys
from pathlib import Path


def main() -> int:
    path = Path(sys.argv[1] if len(sys.argv) > 1 else "ui.xml")
    if not path.exists():
        print("::warning title=Isi layar::ui.xml tidak ada (dump UiAutomator gagal)")
        return 0
    isi = path.read_text(errors="ignore")
    teks = [t.strip() for t in re.findall(r'text="([^"]*)"', isi)]
    teks = [t for t in teks if t][:40]
    if not teks:
        teks = [t.strip() for t in re.findall(r'content-desc="([^"]*)"', isi) if t.strip()][:40]
    print("::error title=Isi layar saat uji gagal::" + (" | ".join(teks)[:3000] or "(kosong)"))
    return 0


if __name__ == "__main__":
    sys.exit(main())
