#!/usr/bin/env python3
"""Perkecil tangkapan layar emulator lalu cetak sebagai anotasi GitHub Actions.

Kenapa begini: log dan artefak sebuah run tidak terbaca dari agen ini, tetapi
ANOTASI terbaca (lewat API check-runs). Dengan menaruh gambar kecil dalam bentuk
base64 pada beberapa anotasi, hasil uji antarmuka bisa dilihat langsung tanpa
mengunduh artefak.

Pemakaian:
  python3 tools/kecilkan_gambar.py layar.png [lebar=420] [mutu=45]

Keluaran: anotasi `::notice title=Layar (bagian i/n)::<base64>`.
"""
from __future__ import annotations

import base64
import io
import sys
from pathlib import Path

BAGIAN = 3_800  # tiap anotasi GitHub dibatasi 4.096 karakter


def main() -> int:
    if len(sys.argv) < 2:
        print("::warning title=Gambar::tidak ada berkas masukan")
        return 0
    sumber = Path(sys.argv[1])
    lebar = int(sys.argv[2]) if len(sys.argv) > 2 else 420
    mutu = int(sys.argv[3]) if len(sys.argv) > 3 else 45
    if not sumber.exists():
        print(f"::warning title=Gambar::berkas {sumber} tidak ada")
        return 0
    try:
        from PIL import Image
    except Exception as galat:  # noqa: BLE001
        print(f"::warning title=Gambar::Pillow tidak tersedia ({galat})")
        return 0

    gambar = Image.open(sumber).convert("RGB")
    skala = lebar / gambar.width
    gambar = gambar.resize((lebar, max(1, int(gambar.height * skala))))
    buffer = io.BytesIO()
    gambar.save(buffer, format="JPEG", quality=mutu, optimize=True)
    # base64 URL-safe: tidak memuat "+"/"/" yang bisa diubah GitHub.
    data = base64.urlsafe_b64encode(buffer.getvalue()).decode()
    jumlah = (len(data) + BAGIAN - 1) // BAGIAN
    for i in range(jumlah):
        potong = data[i * BAGIAN:(i + 1) * BAGIAN]
        print(f"::notice title=Layar {i + 1:02d}/{jumlah:02d}::{potong}")
    print(f"gambar {gambar.width}x{gambar.height}, {len(buffer.getvalue())} bait, {jumlah} anotasi")
    return 0


if __name__ == "__main__":
    sys.exit(main())
