#!/usr/bin/env python3
"""Penjaga latar & ornamen per kategori (Iterasi 94).

Permintaan pengguna: "Setiap latar template beda-beda, sesuai dengan kategori…
Kategori islami ada ornamen islami, Ramadhan ada lampu dan ketupat, Maulid ada
kaligrafi Muhammad, Isra Miraj begitu juga, pesantren ornamen pesantren. Semua
ornamen beranimasi. Berlaku juga ornamen untuk running text. Buatlah yang banyak."

Berkas ini memastikan janji itu benar-benar ada di kode, bukan hanya di README:

1. setiap kategori di `KategoriAcara.urutan` punya **minimal dua** latar di
   `LatarKatalog.semua` (jadi tiap kategori tidak tampil kembar);
2. setiap nuansa di `NuansaOrnamen` punya cabang gambar di `OrnamenLatar.kt`
   (kalau tidak, ornamen kategori itu akan kosong tanpa ketahuan);
3. katalog cukup banyak (ambang di bawah) dan id latarnya unik;
4. `MarqueeBanner` (teks berjalan) benar-benar memakai ornamen.

Pemakaian:
  python3 tools/check_latar_kategori.py
  python3 tools/check_latar_kategori.py --daftar
"""
from __future__ import annotations

import os
import re
import sys

AKAR = os.path.join(os.path.dirname(__file__), "..")
DOMAIN = os.path.join(AKAR, "app", "src", "main", "java", "com", "tanwir", "studio", "domain")
UI = os.path.join(AKAR, "app", "src", "main", "java", "com", "tanwir", "studio", "ui")

AMBANG_LATAR = 30
AMBANG_PER_KATEGORI = 2


def baca(path: str) -> str:
    with open(path, encoding="utf-8") as berkas:
        return berkas.read()


def main(daftar: bool = False) -> int:
    berkas_kategori = os.path.join(DOMAIN, "KategoriAcara.kt")
    berkas_nuansa = os.path.join(DOMAIN, "NuansaOrnamen.kt")
    berkas_latar = os.path.join(DOMAIN, "LatarKatalog.kt")
    berkas_ornamen = os.path.join(UI, "common", "OrnamenLatar.kt")
    berkas_common = os.path.join(UI, "common", "Common.kt")

    for path in (berkas_kategori, berkas_nuansa, berkas_latar, berkas_ornamen, berkas_common):
        if not os.path.exists(path):
            print(f"GAGAL: berkas tidak ditemukan: {path}", file=sys.stderr)
            return 1

    teks_kategori = baca(berkas_kategori)
    teks_nuansa = baca(berkas_nuansa)
    teks_latar = baca(berkas_latar)
    teks_ornamen = baca(berkas_ornamen)
    teks_common = baca(berkas_common)

    galat: list[str] = []

    # --- kategori ------------------------------------------------------------
    urutan = re.search(r"val urutan: List<String> = listOf\((.*?)\)", teks_kategori, re.S)
    if not urutan:
        print("GAGAL: daftar kategori (urutan) tidak ditemukan", file=sys.stderr)
        return 1
    kategori = re.findall(r"[A-Z_]{3,}", urutan.group(1))
    if len(kategori) < 6:
        galat.append(f"kategori terlalu sedikit: {len(kategori)}")

    # --- nuansa --------------------------------------------------------------
    konstanta_nuansa = re.findall(
        r"const val ([A-Z_]{3,}) = \"", teks_nuansa
    )
    if len(konstanta_nuansa) < 6:
        galat.append(f"nuansa terlalu sedikit: {len(konstanta_nuansa)}")

    cabang = set(re.findall(r"NuansaOrnamen\.([A-Z_]{3,})\s*->", teks_ornamen))
    cabang |= set(re.findall(r"NuansaOrnamen\.([A-Z_]{3,})\s*->", teks_common))
    for nuansa in konstanta_nuansa:
        if nuansa not in cabang:
            galat.append(
                f"nuansa {nuansa} tidak punya cabang gambar di OrnamenLatar.kt — "
                f"ornamen kategori itu akan kosong"
            )

    # --- katalog latar -------------------------------------------------------
    # Tiap butir ditulis dengan pemanggil `l(` → kategori, nuansa, id.
    # Keterangan boleh dirangkai dari beberapa string ("… " + "…"), jadi bagian
    # itu dicocokkan longgar lalu warna latar jadi penambat berikutnya.
    butir = re.findall(
        r'l\(\s*"([a-z0-9\-]+)",\s*"([^"]+)",\s*KategoriAcara\.([A-Z_]+),\s*(.+?),\s*'
        r'"(#[0-9A-Fa-f]{6})",\s*"(#[0-9A-Fa-f]{6})",\s*"(#[0-9A-Fa-f]{6})",\s*'
        r'NuansaOrnamen\.([A-Z_]+)',
        teks_latar,
        re.S
    )
    if len(butir) < AMBANG_LATAR:
        galat.append(
            f"latar baru {len(butir)} buah, minimal {AMBANG_LATAR} "
            f"(pengguna minta 'buatlah yang banyak')"
        )
    id_latar = [b[0] for b in butir]
    if len(id_latar) != len(set(id_latar)):
        galat.append("ada id latar yang dobel")

    per_kategori: dict[str, int] = {k: 0 for k in kategori}
    for _, _, kat, keterangan, bg1, _, aksen, nuansa in butir:
        if '"' not in keterangan and not keterangan.strip():
            galat.append(f"latar tanpa keterangan: {kat}")
        if kat in per_kategori:
            per_kategori[kat] += 1
        else:
            galat.append(f"latar memakai kategori tak dikenal: {kat}")
        if nuansa not in konstanta_nuansa:
            galat.append(f"latar memakai nuansa tak dikenal: {nuansa}")
        if bg1.upper() == aksen.upper():
            galat.append("latar dengan warna latar & aksen sama akan terlihat datar")

    for kat, jumlah in per_kategori.items():
        if jumlah < AMBANG_PER_KATEGORI:
            galat.append(
                f"kategori {kat} hanya punya {jumlah} latar "
                f"(minimal {AMBANG_PER_KATEGORI} agar tidak kembar)"
            )

    # --- ornamen ikut teks berjalan -----------------------------------------
    if "TandaOrnamen(" not in teks_common:
        galat.append("MarqueeBanner (Common.kt) belum memakai TandaOrnamen — ornamen "
                     "belum berlaku untuk teks berjalan")
    if "OrnamenLatar(" not in teks_common:
        galur = "SlideCanvas (Common.kt) belum memakai OrnamenLatar"
        galat.append(galur)
    if "ornamenHidup" not in teks_common:
        galat.append("tidak ada saklar ornamenHidup untuk pratinjau kecil")

    if galat:
        for pesan in galat:
            print(f"GAGAL: {pesan}", file=sys.stderr)
        return 1

    print(
        f"Latar & ornamen: {len(butir)} latar · {len(kategori)} kategori · "
        f"{len(konstanta_nuansa)} nuansa (semua punya gambar) — OK"
    )
    if daftar:
        for kat in kategori:
            milik = [b for b in butir if b[2] == kat]
            print(f"  {kat} ({len(milik)}): " + ", ".join(b[0] for b in milik))
    return 0


if __name__ == "__main__":
    sys.exit(main(daftar="--daftar" in sys.argv))
