#!/usr/bin/env python3
"""Penjaga tata letak remote operator (Iterasi 96).

Latar belakang — isu lapangan "penempatan berantakan":

  * Tombol kapsul (NeoPill/NeoTag) dan tombol ikon memakai `fillMaxSize()` di
    dalam `NeoSurface`. Akibatnya setiap kapsul **melebar memenuhi baris**,
    kolom teks di sebelahnya menyusut jadi 0 dp, dan teks tanpa `maxLines`
    pecah satu huruf per baris -> muncul ruang kosong setinggi ratusan dp.
  * Lembar remote dipatok `fillMaxHeight(0.9f)`, jadi isi pendek menggantung
    dan judul bagian terpaut jauh dari isinya.
  * Keterangan panjang selalu tampil, membanjiri layar.

Skrip ini memastikan perbaikan di atas tidak kembali:
  1. NeoPill / NeoButton / NeoTag mengecil mengikuti isinya (wrapContentSize).
  2. LembarRemote tingginya mengikuti isi, dengan batas atas (heightIn max).
  3. Kapsul tidak pernah dipaksa selebar baris.
  4. Setiap teks di dalam kolom selebar-sisa (weight) punya maxLines.
  5. Keterangan lembar tersembunyi secara bawaan (baru tampil setelah dibuka).
"""

from __future__ import annotations

import pathlib
import re
import sys

AKAR = pathlib.Path(__file__).resolve().parent.parent
DIR_REMOTE = AKAR / "app/src/main/java/com/tanwir/studio/ui/remote"

galat: list[str] = []


def baca(nama: str) -> str:
    jalur = DIR_REMOTE / nama
    if not jalur.exists():
        galat.append(f"{nama}: berkas tidak ditemukan")
        return ""
    return jalur.read_text(encoding="utf-8")


def tanpa_komentar(teks: str) -> str:
    """Buang komentar baris & blok, sisakan kode (indeks kira-kira tetap)."""
    teks = re.sub(r"/\*.*?\*/", lambda m: re.sub(r"[^\n]", " ", m.group(0)), teks, flags=re.S)
    return re.sub(r"//[^\n]*", lambda m: " " * len(m.group(0)), teks)


def badan_fungsi(teks: str, nama: str) -> str | None:
    """Isi kurung kurawal milik `fun nama(` pertama."""
    pola = re.compile(r"\bfun\s+" + re.escape(nama) + r"\s*\(")
    m = pola.search(teks)
    if not m:
        return None
    i = teks.find("{", m.end())
    if i < 0:
        return None
    kedalaman = 0
    for j in range(i, len(teks)):
        if teks[j] == "{":
            kedalaman += 1
        elif teks[j] == "}":
            kedalaman -= 1
            if kedalaman == 0:
                return teks[i : j + 1]
    return None


def badan_blok(teks: str, mulai: int) -> str:
    i = teks.find("{", mulai)
    if i < 0:
        return ""
    kedalaman = 0
    for j in range(i, len(teks)):
        if teks[j] == "{":
            kedalaman += 1
        elif teks[j] == "}":
            kedalaman -= 1
            if kedalaman == 0:
                return teks[i : j + 1]
    return teks[i:]


def argumen_kurung(teks: str, mulai: int) -> str:
    """Isi kurung `(` mulai dari posisi kurung buka."""
    kedalaman = 0
    for j in range(mulai, len(teks)):
        if teks[j] == "(":
            kedalaman += 1
        elif teks[j] == ")":
            kedalaman -= 1
            if kedalaman == 0:
                return teks[mulai : j + 1]
    return teks[mulai:]


neo = tanpa_komentar(baca("NeoUi.kt"))
layar = tanpa_komentar(baca("RemoteScreen.kt"))
lembar = tanpa_komentar(baca("RemoteSheets.kt"))

# ---------------------------------------------------------------- 1. kapsul & tombol
for nama, isi in (("NeoPill", neo), ("NeoButton", neo), ("NeoTag", layar)):
    badan = badan_fungsi(isi, nama)
    if badan is None:
        galat.append(f"{nama}: fungsi tidak ditemukan (penjaga tata letak usang)")
        continue
    if "wrapContentSize(" not in badan:
        galat.append(
            f"{nama}: isi wajib memakai wrapContentSize(Center) supaya kapsul "
            "mengecil mengikuti teksnya"
        )
    if "fillMaxSize(" in badan:
        galat.append(
            f"{nama}: isi tidak boleh fillMaxSize() — kapsul akan melebar penuh "
            "dan menekan teks di sebelahnya sampai 0 dp"
        )

# ---------------------------------------------------------------- 2. lembar remote
badan_lembar = badan_fungsi(lembar, "LembarRemote")
if badan_lembar is None:
    galat.append("LembarRemote: fungsi tidak ditemukan")
else:
    if "heightIn(max =" not in badan_lembar:
        galat.append("LembarRemote: tinggi lembar wajib dibatasi `heightIn(max = …)`")
    if "weight(1f, fill = false)" not in badan_lembar:
        galat.append(
            "LembarRemote: badan lembar wajib memakai weight(1f, fill = false) "
            "supaya lembar mengecil saat isinya pendek"
        )
    if "fillMaxHeight(" in badan_lembar:
        galat.append(
            "LembarRemote: jangan patok tinggi lembar dengan fillMaxHeight(…) — "
            "isi pendek akan menyisakan ruang kosong menggantung"
        )

# ---------------------------------------------------------------- 3. kapsul selebar baris
#
# Di dalam `Row`, kapsul selebar baris menekan teks/kapsul lain sampai 0 dp.
# Di dalam `Column` (daftar pilihan, mis. daftar bingkai) kapsul selebar baris
# memang disengaja: seluruh baris menjadi bidang tekan.
def wadah_pada(teks: str, posisi: int) -> str:
    """Jenis wadah terdekat yang membungkus `posisi` (Row/Column/lain)."""
    tumpukan: list[str] = []
    tertunda = "lain"
    i = 0
    while i < posisi:
        c = teks[i]
        if c == "{":
            tumpukan.append(tertunda)
            tertunda = "lain"
        elif c == "}":
            if tumpukan:
                tumpukan.pop()
        elif teks.startswith("Row(", i):
            tertunda = "Row"
            i += 4
            continue
        elif teks.startswith("Column(", i):
            tertunda = "Column"
            i += 7
            continue
        i += 1
    return tumpukan[-1] if tumpukan else "lain"


for nama_berkas, isi in (("RemoteScreen.kt", layar), ("RemoteSheets.kt", lembar)):
    for nama in ("NeoPill", "NeoTag"):
        for m in re.finditer(r"\b" + nama + r"\(", isi):
            arg = argumen_kurung(isi, m.end() - 1)
            if "fillMaxWidth()" not in arg:
                continue
            if wadah_pada(isi, m.start()) == "Row":
                baris = isi[: m.start()].count("\n") + 1
                galat.append(
                    f"{nama_berkas}:{baris}: {nama} di dalam Row tidak boleh memakai "
                    "Modifier.fillMaxWidth() (pakai weight(1f, fill = false))"
                )

# ---------------------------------------------------------------- 4. teks di kolom bersisa
for nama_berkas, isi in (("RemoteScreen.kt", layar), ("RemoteSheets.kt", lembar)):
    for m in re.finditer(r"Column\(Modifier\.weight\(1f\)\)", isi):
        blok = badan_blok(isi, m.start())
        for t in re.finditer(r"\bText\(", blok):
            arg = argumen_kurung(blok, t.end() - 1)
            if "maxLines" not in arg:
                baris = isi[: m.start()].count("\n") + 1
                cuplik = " ".join(arg.split())[:60]
                galat.append(
                    f"{nama_berkas}:{baris}: teks di dalam kolom bersisa wajib "
                    f"punya maxLines → {cuplik}"
                )

# ---------------------------------------------------------------- 5. keterangan tersembunyi
badan_ket = badan_fungsi(lembar, "BarisKeterangan")
if badan_ket is None:
    galat.append("BarisKeterangan: fungsi tidak ditemukan")
else:
    fungsi_ket = badan_fungsi(lembar, "KeteranganTersembunyi")
    if fungsi_ket is None:
        galat.append("KeteranganTersembunyi: fungsi tidak ditemukan")
    elif "if (buka)" not in fungsi_ket:
        galat.append(
            "KeteranganTersembunyi: isi keterangan wajib berada di dalam `if (buka)` "
            "(tersembunyi secara bawaan)"
        )
    elif "NeoPill(" not in fungsi_ket:
        galat.append("KeteranganTersembunyi: wajib ada tombol Buka/Tutup")

if galat:
    print("Tata letak remote BELUM rapi:")
    for g in galat:
        print(" -", g)
    sys.exit(1)

print("Tata letak remote OK: kapsul mengecil, lembar mengikuti isi, keterangan tersembunyi.")
