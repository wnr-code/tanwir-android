#!/usr/bin/env python3
"""Penjaga paritas perintah remote (Iterasi 88).

Latar belakang: keluhan berulang "remote setengah" — tombol ada di HP operator
tetapi layarnya tidak menangani perintah itu, sehingga tombol terasa mati tanpa
penjelasan. Kesalahan seperti ini tidak terlihat oleh kompilator.

Aturan yang diperiksa:
1. Setiap konstanta `RemoteCommands.X` wajib punya cabang `RemoteCommands.X ->`
   di penangan perintah layar (`PlayerViewModel.handleCommand`), kecuali yang
   memang dilayani di tempat lain (lihat `DIKECUALIKAN`).
2. Setiap konstanta wajib terdaftar di `RemoteCommands.semua`, supaya uji
   protokol & dokumentasi paritas (`ParitasKontrol`) otomatis mencakupnya.

Pemakaian:
  python3 tools/check_paritas_remote.py
"""
from __future__ import annotations

import os
import re
import sys

AKAR = os.path.join(os.path.dirname(__file__), "..")
PROTOKOL = os.path.join(
    AKAR, "app", "src", "main", "java", "com", "tanwir", "studio", "remote", "RemoteProtocol.kt"
)
LAYAR = os.path.join(
    AKAR, "app", "src", "main", "java", "com", "tanwir", "studio", "ui", "player", "PlayerViewModel.kt"
)

# Perintah yang bukan dikerjakan `handleCommand` (dilayani server saat pairing).
DIKECUALIKAN = {
    "PAIR": "dilayani RemoteServer saat klien mendaftar, bukan perintah tayangan",
}


def main() -> int:
    for berkas in (PROTOKOL, LAYAR):
        if not os.path.exists(berkas):
            print(f"GAGAL: berkas tidak ditemukan: {berkas}", file=sys.stderr)
            return 1

    protokol = open(PROTOKOL, encoding="utf-8").read()
    layar = open(LAYAR, encoding="utf-8").read()

    konstanta = re.findall(r'const val ([A-Z_]+) = "[a-z_]+"', protokol)
    ditangani = set(re.findall(r"RemoteCommands\.([A-Z_]+)\s*->", layar))

    # Isi `val semua = listOf(...)` (boleh beberapa baris).
    blok = re.search(r"val semua[^=]*=\s*(?:listOf|setOf)\(([\s\S]*?)\n\s*\)", protokol)
    # Isinya boleh `RemoteCommands.X` atau nama konstanta langsung (PAIR, NEXT, …).
    terdaftar = set(re.findall(r"\b([A-Z][A-Z_]{1,})\b", blok.group(1))) if blok else set()

    masalah: list[str] = []
    for nama in konstanta:
        if nama not in ditangani and nama not in DIKECUALIKAN:
            masalah.append(f"{nama}: tidak ada cabang penanganan di handleCommand (tombol akan terasa mati)")
        if nama not in terdaftar:
            masalah.append(f"{nama}: tidak terdaftar di RemoteCommands.semua")

    if masalah:
        print("GAGAL: paritas perintah remote:", file=sys.stderr)
        for baris in masalah:
            print("  -", baris, file=sys.stderr)
        return 1

    print(
        f"Paritas remote: {len(konstanta)} perintah diperiksa, "
        f"{len(DIKECUALIKAN)} dikecualikan ({', '.join(sorted(DIKECUALIKAN))}) — OK"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
