#!/usr/bin/env python3
"""Penjaga teks berjalan tidak terpotong (Iterasi 95).

Keluhan yang berulang: "teks berjalan terpotong". Iterasi 86 membetulkan **jarak
tempuh** animasi, tetapi bug sebenarnya ada di tata letak: `Text` ditata selebar
kotak, sehingga Compose memotong teks pada batas tata letaknya sendiri. Bagian
yang dipotong itu tidak pernah ada — sejauh apa pun animasinya, ujung teks tidak
akan muncul.

Penjaga ini memastikan `MarqueeBanner` tetap memakai susunan yang benar:

1. teks ditata selebar isinya (`wrapContentWidth(... unbounded = true)`) sehingga
   tidak dipotong oleh tata letaknya sendiri;
2. lebar teks dibaca dari hasil tata letak (`onTextLayout`), bukan perkiraan
   terpisah yang bisa meleset;
3. keputusan "perlu berjalan" memakai `TeksBerjalanGerak.perluJalan`;
4. kotak teks tetap `clipToBounds()` supaya teks tidak menimpa chip penanda
   (INFO/SPONSOR) di sampingnya.

Pemakaian:
  python3 tools/check_teks_berjalan.py
  python3 tools/check_teks_berjalan.py --daftar
"""
from __future__ import annotations

import os
import re
import sys

AKAR = os.path.join(os.path.dirname(__file__), "..")
UI = os.path.join(AKAR, "app", "src", "main", "java", "com", "tanwir", "studio", "ui")
BERKAS = os.path.join(UI, "common", "Common.kt")


def main(daftar: bool = False) -> int:
    if not os.path.exists(BERKAS):
        print(f"GAGAL: berkas tidak ditemukan: {BERKAS}", file=sys.stderr)
        return 1

    teks = open(BERKAS, encoding="utf-8").read()

    awal = teks.find("fun MarqueeBanner(")
    if awal < 0:
        print("GAGAL: fun MarqueeBanner tidak ditemukan di Common.kt", file=sys.stderr)
        return 1
    # Badan fungsi: sampai deklarasi top-level berikutnya.
    akhir = teks.find("\n@Composable", awal + 10)
    if akhir < 0:
        akhir = len(teks)
    badan = teks[awal:akhir]

    galat: list[str] = []

    if "wrapContentWidth(" not in badan:
        galat.append(
            "teks MarqueeBanner tidak memakai wrapContentWidth(unbounded = true) — "
            "Text akan ditata selebar kotak lalu memotong dirinya sendiri"
        )
    elif not re.search(r"wrapContentWidth\([^)]*unbounded\s*=\s*true", badan, re.S):
        galat.append("wrapContentWidth dipakai tanpa unbounded = true (teks tetap terpotong)")

    if "onTextLayout" not in badan:
        galat.append(
            "lebar teks tidak dibaca dari onTextLayout — animasi bisa memakai angka "
            "yang tidak sesuai dengan teks yang benar-benar ditata"
        )
    if "TeksBerjalanGerak.perluJalan(" not in badan:
        galat.append("keputusan berjalan/diam tidak memakai TeksBerjalanGerak.perluJalan")
    if "clipToBounds()" not in badan:
        galat.append("kotak teks tidak clipToBounds() — teks bisa menimpa chip penanda")

    # Semua pemanggil di seluruh UI: pesan tidak boleh dipotong dengan take(...)
    # sebelum sempat tampil (itu pemotongan yang tidak terlihat di kode banner).
    jumlah_pemanggil = 0
    for akar, _, berkas in os.walk(UI):
        for nama in sorted(berkas):
            if not nama.endswith(".kt"):
                continue
            isi = open(os.path.join(akar, nama), encoding="utf-8").read()
            for sumber in re.findall(
                r"MarqueeBanner\(\s*messages\s*=\s*([^,\n]+)", isi
            ):
                jumlah_pemanggil += 1
                if ".take(" in sumber:
                    relatif = os.path.relpath(os.path.join(akar, nama), UI)
                    galat.append(
                        f"ui/{relatif}: pesan teks berjalan dipotong sebelum tampil "
                        f"({sumber.strip()})"
                    )

    if galat:
        for pesan in galat:
            print(f"GAGAL: {pesan}", file=sys.stderr)
        return 1

    print(
        f"Teks berjalan: tata letak tak terpotong (unbounded), lebar dari onTextLayout, "
        f"{jumlah_pemanggil} pemanggil di layar — OK"
    )
    if daftar:
        print("  aturan: tempuh = lebar layar + lebar teks penuh (lihat TeksBerjalanGerakTest)")
    return 0


if __name__ == "__main__":
    sys.exit(main(daftar="--daftar" in sys.argv))
