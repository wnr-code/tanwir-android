#!/usr/bin/env python3
"""Penjaga lembar & dialog yang bisa digulir (Iterasi 93).

Laporan pengguna: lembar "Tambah Slide" **tidak bisa digulir** saat HP dimiringkan
(orientasi otomatis) — kartu paling bawah, termasuk tombol Tutup, keluar layar.

Sebabnya: `ModalBottomSheet` mengukur isinya tanpa batas tinggi, sehingga `Column`
biasa di dalamnya tidak pernah memakai gulir. Di lanskap (tinggi ±330 dp) isinya
terpotong dan tidak bisa dijangkau.

Aturan:
1. setiap `ModalBottomSheet(...)` wajib memakai `IsiLembarGulir { ... }`
   (atau, bila memang daftar, `LazyColumn`/`verticalScroll`);
2. dialog `AlertDialog` yang isinya panjang (>14 baris kode) wajib memakai
   `IsiDialogGulir { … }` — di lanskap isi sepanjang itu terpotong dan tombol
   Simpan/Batal tidak bisa dijangkau (isi pendek tidak butuh gulir).

Pemakaian:
  python3 tools/check_lembar_gulir.py
  python3 tools/check_lembar_gulir.py --daftar
"""
from __future__ import annotations

import os
import re
import sys

AKAR = os.path.join(os.path.dirname(__file__), "..")
UI = os.path.join(AKAR, "app", "src", "main", "java", "com", "tanwir", "studio", "ui")

POLA_GULIR = ("IsiLembarGulir", "IsiDialogGulir", "verticalScroll(", "LazyColumn(", "LazyRow(")
AMBANG_DIALOG = 14


def baca(path: str) -> str:
    with open(path, encoding="utf-8") as berkas:
        return berkas.read()


def lewati_string(teks: str, i: int) -> int:
    """Maju melewati string berkutip ganda (termasuk escape) mulai dari kutip."""
    i += 1
    while i < len(teks):
        if teks[i] == "\\":
            i += 2
            continue
        if teks[i] == '"':
            return i + 1
        i += 1
    return i


def akhir_argumen(teks: str, posisi: int) -> int:
    """Indeks ')' yang menutup daftar argumen yang dibuka pada [posisi]."""
    kedalaman = 0
    i = posisi
    while i < len(teks):
        c = teks[i]
        if c == '"':
            i = lewati_string(teks, i)
            continue
        if c == "(":
            kedalaman += 1
        elif c == ")":
            kedalaman -= 1
            if kedalaman == 0:
                return i
        i += 1
    return len(teks)


def blok(teks: str, posisi: int) -> tuple[str, int]:
    """Isi blok kurawal yang dimulai pada/berikutnya dari [posisi].

    Sadar string & komentar: tanpa itu `"${'$'}{a ?: "x"}"` membuat hitungan
    kurawal meleset dan blok terpotong terlalu awal.
    """
    i = teks.find("{", posisi)
    if i < 0:
        return "", len(teks)
    kedalaman = 0
    j = i
    while j < len(teks):
        c = teks[j]
        if c == '"':
            j = lewati_string(teks, j)
            continue
        if c == "/" and teks.startswith("//", j):
            j = teks.find("\n", j)
            if j < 0:
                break
            continue
        if c == "{":
            kedalaman += 1
        elif c == "}":
            kedalaman -= 1
            if kedalaman == 0:
                return teks[i:j + 1], j
        j += 1
    return teks[i:], len(teks)


def berkas_ui() -> list[str]:
    hasil: list[str] = []
    for akar, _, berkas in os.walk(UI):
        for nama in berkas:
            if nama.endswith(".kt"):
                hasil.append(os.path.join(akar, nama))
    return sorted(hasil)


def periksa(daftar: bool = False) -> int:
    if not os.path.isdir(UI):
        print(f"GAGAL: folder UI tidak ditemukan: {UI}", file=sys.stderr)
        return 1

    galat: list[str] = []
    peringatan: list[tuple[int, str, int]] = []
    jumlah_lembar = 0
    jumlah_dialog = 0

    for path in berkas_ui():
        teks = baca(path)
        relatif = os.path.relpath(path, UI).replace(os.sep, "/")

        for cocok in re.finditer(r"ModalBottomSheet\(", teks):
            jumlah_lembar += 1
            tutup = akhir_argumen(teks, cocok.end() - 1)
            isi, _ = blok(teks, tutup)
            if not any(pola in isi for pola in POLA_GULIR):
                baris = teks[:cocok.start()].count("\n") + 1
                galat.append(
                    f"ui/{relatif}:{baris} ModalBottomSheet tanpa gulir — pakai "
                    f"IsiLembarGulir {{ … }} (di lanskap isinya terpotong)"
                )

        for cocok in re.finditer(r"AlertDialog\(", teks):
            t = teks.find("text = {", cocok.end())
            if t < 0 or t - cocok.end() > 400:
                continue
            isi, _ = blok(teks, t + len("text = "))
            if isi.count("\n") <= AMBANG_DIALOG:
                continue
            jumlah_dialog += 1
            if any(pola in isi for pola in POLA_GULIR):
                continue
            baris = teks[:cocok.start()].count("\n") + 1
            peringatan.append((isi.count("\n"), relatif, baris))

    for jumlah, relatif, baris in sorted(peringatan, reverse=True):
        galat.append(
            f"ui/{relatif}:{baris} AlertDialog berisi {jumlah} baris tanpa gulir — "
            f"bungkus isinya dengan IsiDialogGulir {{ … }}"
        )

    if galat:
        for pesan in galat:
            print(f"GAGAL: {pesan}", file=sys.stderr)
        return 1

    print(f"Lembar gulir: {jumlah_lembar} ModalBottomSheet + "
          f"{jumlah_dialog} AlertDialog panjang diperiksa — OK")
    if daftar:
        print("  semua lembar & dialog panjang sudah bisa digulir.")
    return 0


if __name__ == "__main__":
    sys.exit(periksa(daftar="--daftar" in sys.argv))
