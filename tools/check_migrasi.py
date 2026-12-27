#!/usr/bin/env python3
"""Penjaga rantai migrasi Room (Iterasi 76).

Kenapa perlu: `AppDatabase.MIGRATIONS` adalah daftar manual. Kalau satu langkah
lupa didaftarkan (mis. `Migrasi14Ke15` tidak dimasukkan), aplikasi **tidak**
gagal dikompilasi — Room baru menolaknya saat pengguna lama membuka aplikasi,
dan `fallbackToDestructiveMigration` bisa menghapus data mereka. Berkas ini
memeriksa rantainya sebelum CI menyentuh perangkat.

Yang diperiksa:
1. `version = N` pada `@Database` ada dan > 1.
2. Setiap nama `MigrasiXKeY` pada array `MIGRATIONS` benar-benar punya kelasnya.
3. Rantainya utuh: 1→2→3→…→N, tanpa lompatan, tanpa duplikat.

Pemakaian: python3 tools/check_migrasi.py
"""
from __future__ import annotations

import os
import re
import sys

AKAR = os.path.join(os.path.dirname(__file__), "..")
BERKAS = os.path.join(
    AKAR, "app", "src", "main", "java", "com", "tanwir", "studio",
    "data", "local", "AppDatabase.kt"
)


def main() -> int:
    if not os.path.exists(BERKAS):
        print(f"GAGAL: {BERKAS} tidak ditemukan", file=sys.stderr)
        return 1
    teks = open(BERKAS, encoding="utf-8").read()

    versi = re.search(r"version\s*=\s*(\d+)", teks)
    if not versi:
        print("GAGAL: 'version = N' tidak ditemukan pada @Database", file=sys.stderr)
        return 1
    target = int(versi.group(1))
    if target < 2:
        print(f"GAGAL: versi basis data {target} tidak masuk akal (harus ≥ 2)", file=sys.stderr)
        return 1

    # Ditutup oleh ")" pada barisnya sendiri: tiap elemen berbentuk MigrasiXKeY(),
    # jadi pola non-greedy biasa berhenti di tanda kurung elemen pertama.
    daftar = re.search(r"MIGRATIONS\s*=\s*arrayOf<Migration>\((.*?)\n\s*\)", teks, re.S)
    if not daftar:
        print("GAGAL: array MIGRATIONS tidak ditemukan", file=sys.stderr)
        return 1

    langkah = [(int(a), int(b)) for a, b in
               re.findall(r"Migrasi(\d+)Ke(\d+)", daftar.group(1))]
    kelas_ada = set(re.findall(r"class\s+Migrasi(\d+)Ke(\d+)", teks))
    kelas_ada = {(int(a), int(b)) for a, b in kelas_ada}

    galat: list[str] = []

    if len(langkah) != len(set(langkah)):
        galat.append("ada langkah migrasi yang terdaftar dua kali")

    for a, b in langkah:
        if (a, b) not in kelas_ada:
            galat.append(f"Migrasi{a}Ke{b} terdaftar tetapi kelasnya tidak ada")

    if langkah:
        if min(a for a, _ in langkah) != 1:
            galat.append("rantai harus dimulai dari versi 1")
        if max(b for _, b in langkah) != target:
            galat.append(
                f"langkah terakhir tidak mencapai versi {target} "
                f"(terakhir: {max(b for _, b in langkah)})"
            )
    elif target > 1:
        galat.append("tidak ada satu pun langkah migrasi")

    # Rantai harus menutup semua versi 1..target tanpa lubang.
    tercakup = set()
    for a, b in langkah:
        if b != a + 1:
            galat.append(f"Migrasi{a}Ke{b} bukan langkah satu versi (harus {a}→{a + 1})")
        tercakup.add(b)
    hilang = sorted(set(range(2, target + 1)) - tercakup)
    if hilang:
        galat.append(f"versi tanpa migrasi: {hilang}")

    if galat:
        for g in galat:
            print(f"GAGAL: {g}", file=sys.stderr)
        print(
            f"Rantai migrasi TIDAK utuh untuk versi {target}. "
            f"Tambahkan kelas Migrasi… dan daftarkan di AppDatabase.MIGRATIONS.",
            file=sys.stderr,
        )
        return 1

    print(f"Migrasi: {len(langkah)} langkah, versi 1→{target}, rantai utuh — OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
