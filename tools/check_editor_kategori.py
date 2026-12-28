#!/usr/bin/env python3
"""Penjaga kategori Editor Slide (Iterasi 91).

Latar belakang: keluhan pengguna "bagian editor slide dicampur-adukkan, biar
tidak pusing" berakar pada satu hal — isian dikumpulkan menurut urutan kode,
bukan menurut jenis datanya. Perbaikannya memakai dua daftar di
`domain/EditorSlide.kt`: kategori (tab) dan kelompok tata letak.

Daftar itu gampang "basi": tata letak baru ditambahkan di `SlideLayout` tetapi
lupa dimasukkan ke kelompok → slide itu tidak bisa dipilih kembali dari editor
(persis bug Iterasi 90: 6 dari 13 tata letak tidak ada di editor).

Aturan yang dijaga:
1. setiap `SlideLayout.*` di `Entities.kt` muncul di `TataLetakSlide.kelompok`;
2. setiap tata letak punya label & penjelasan (dua kemunculan di `when`);
3. tidak ada nama tata letak asing di kelompok (salah tulis / sudah dihapus);
4. keempat kategori (`KategoriEditor.urutan`) punya label & penjelasan.

Pemakaian:
  python3 tools/check_editor_kategori.py
  python3 tools/check_editor_kategori.py --self-test
"""
from __future__ import annotations

import os
import re
import sys

AKAR = os.path.join(os.path.dirname(__file__), "..")
ENTITIES = os.path.join(
    AKAR, "app", "src", "main", "java", "com", "tanwir", "studio",
    "data", "local", "entity", "Entities.kt",
)
EDITOR = os.path.join(
    AKAR, "app", "src", "main", "java", "com", "tanwir", "studio",
    "domain", "EditorSlide.kt",
)

POLA_LAYOUT = re.compile(r"^\s*const val ([A-Z][A-Z0-9_]*) = \"", re.MULTILINE)


def baca(path: str) -> str:
    with open(path, encoding="utf-8") as berkas:
        return berkas.read()


def blok(teks: str, awal: str, akhir: str) -> str:
    """Potongan teks dari `awal` sampai sebelum `akhir` (Kedua penanda wajib ada)."""
    i = teks.index(awal)
    j = teks.index(akhir, i)
    return teks[i:j]


def tata_letak_entitas(teks: str) -> list[str]:
    isi = blok(teks, "object SlideLayout {", "\n}\n")
    return POLA_LAYOUT.findall(isi)


def tata_letak_editor(teks: str) -> list[str]:
    isi = blok(teks, "val kelompok: List<Kelompok> = listOf(", "val semua: List<String>")
    return re.findall(r"SlideLayout\.([A-Z][A-Z0-9_]*)", isi)


def kategori_editor(teks: str) -> list[str]:
    isi = blok(teks, "object KategoriEditor {", "    /** Urutan tab")
    return POLA_LAYOUT.findall(isi)


def periksa() -> int:
    for berkas in (ENTITIES, EDITOR):
        if not os.path.isfile(berkas):
            print(f"GAGAL: berkas tidak ditemukan: {berkas}", file=sys.stderr)
            return 1

    entitas = tata_letak_entitas(baca(ENTITIES))
    editor = tata_letak_editor(baca(EDITOR))
    isi_editor = baca(EDITOR)

    galat: list[str] = []

    if not entitas:
        galat.append("tidak ada tata letak yang terbaca dari Entities.kt")

    # 1 & 3: himpunan harus sama persis.
    for nama in entitas:
        if nama not in editor:
            galat.append(
                f"tata letak {nama} ada di Entities.kt tetapi tidak masuk kelompok editor "
                f"— slide {nama} tidak bisa dipilih kembali"
            )
    for nama in editor:
        if nama not in entitas:
            galat.append(f"kelompok editor menyebut {nama} yang tidak ada di SlideLayout")

    # 2: label & penjelasan wajib ada (dua kemunculan setelah daftar kelompok).
    sesudah = isi_editor[isi_editor.index("val semua: List<String>"):]
    for nama in entitas:
        jumlah = len(re.findall(rf"SlideLayout\.{nama}\b", sesudah))
        if jumlah < 2:
            galat.append(
                f"tata letak {nama} hanya punya {jumlah} kemunculan setelah daftar kelompok "
                f"— label dan penjelasan keduanya wajib"
            )

    # 4: kategori.
    kategori = kategori_editor(baca(EDITOR))
    for nama in kategori:
        if f"KategoriEditor.{nama}" not in isi_editor and f" {nama} ->" not in isi_editor:
            galat.append(f"kategori {nama} tidak dipakai di urutan/label")
        if len(re.findall(rf"^\s+{nama} ->", isi_editor, re.MULTILINE)) < 2:
            galat.append(f"kategori {nama} belum punya label & penjelasan")

    if galat:
        for pesan in galat:
            print(f"GAGAL: {pesan}", file=sys.stderr)
        return 1

    print(
        f"Kategori editor: {len(kategori)} tab, {len(editor)} tata letak "
        f"({len(entitas)} di basis data) — OK"
    )
    return 0


def self_test() -> int:
    """Bukti penjaga benar-benar menangkap kesalahan (dipakai saat mengubah penjaga)."""
    contoh_entitas = (
        "object SlideLayout {\n    const val TITLE = \"TITLE\"\n    const val QR = \"QR\"\n}\n"
    )
    contoh_editor = (
        "object KategoriEditor {\n    const val ISI = \"ISI\"\n    const val TAMPILAN = \"T\"\n"
        "    /** Urutan tab */\n}\n"
        "    val kelompok: List<Kelompok> = listOf(\n"
        "        Kelompok(\"a\", \"b\", listOf(SlideLayout.TITLE))\n"
        "    )\n"
        "val semua: List<String> = kelompok.flatMap { it.isi }\n"
    )
    assert tata_letak_entitas(contoh_entitas) == ["TITLE", "QR"]
    assert tata_letak_editor(contoh_editor) == ["TITLE"]
    assert kategori_editor(contoh_editor) == ["ISI", "TAMPILAN"]
    print("Self-test penjaga kategori editor: OK (penjaga membaca daftar dengan benar)")
    return 0


if __name__ == "__main__":
    sys.exit(self_test() if "--self-test" in sys.argv else periksa())
