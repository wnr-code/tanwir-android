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
  6. Halaman layar menyesuaikan diri di HP sempit (BoxWithConstraints + gulir).
  7. Halaman Panduan memakai kartu per bagian, dan Pengaturan memakai FlowRow
     sehingga label chip panjang tidak terpotong (Iterasi 97).
  8. Jarak dock navigasi cukup agar tidak menutupi tombol di bilah bawah.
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
    # Iterasi 97: lewati daftar parameter lebih dulu. Parameter bawaan berupa
    # lambda (`onSlide: () -> Unit = {}`) membuat `teks.find("{")` berhenti di
    # lambda kosong, sehingga badan fungsi terbaca "{}" dan semua pemeriksaan
    # di dalamnya lolos palsu.
    k = m.end() - 1
    kedalaman_param = 0
    while k < len(teks):
        if teks[k] == "(":
            kedalaman_param += 1
        elif teks[k] == ")":
            kedalaman_param -= 1
            if kedalaman_param == 0:
                break
        k += 1
    i = teks.find("{", k)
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
    # Iterasi 97: `wrapContentSize` saja membuat ikon menempel di atas/pinggir
    # karena tidak memenuhi ukuran yang dipatok. Yang benar: `penuhAtauPas`.
    if "penuhAtauPas(" not in badan:
        galat.append(
            f"{nama}: isi wajib memakai penuhAtauPas(Alignment.Center) — mengecil "
            "mengikuti isi, tetapi memenuhi & memusatkan isi bila ukurannya dipatok"
        )
    if "fillMaxSize(" in badan:
        galat.append(
            f"{nama}: isi tidak boleh fillMaxSize() — kapsul akan melebar penuh "
            "dan menekan teks di sebelahnya sampai 0 dp"
        )
    if "wrapContentSize(" in badan:
        galat.append(
            f"{nama}: jangan pakai wrapContentSize() — ikon tombol jadi tidak pas "
            "di tengah (gunakan penuhAtauPas)"
        )

# Ripple Material di atas neumorphism meninggalkan lapisan abu-abu di tombol.
badan_pil = badan_fungsi(neo, "NeoPill")
if badan_pil is not None:
    if "indication = null" not in badan_pil:
        galat.append(
            "NeoPill: clickable wajib memakai indication = null (ripple Material "
            "membuat kapsul tampak abu-abu dan tidak konsisten)"
        )
    if ".clickable(onClick" in badan_pil.replace(" ", "").replace(".clickable(onClick=onClick)", ".clickable(onClick"):
        galat.append("NeoPill: clickable tanpa interactionSource (pakai pola NeoButton)")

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

# ---------------------------------------------------------------- 6. menyesuaikan layar kecil (i97)
# Permintaan: ikon harus pas dan tata letak harus menyesuaikan diri di layar
# kecil. Halaman layar wajib punya cabang sempit DAN boleh digulir, karena di
# HP 360x640 dp empat panel tidak mungkin muat sekaligus.
badan_halaman = badan_fungsi(layar, "HalamanLayar")
if badan_halaman is None:
    galat.append("HalamanLayar: fungsi tidak ditemukan")
else:
    if "BoxWithConstraints" not in badan_halaman:
        galat.append("HalamanLayar: wajib memakai BoxWithConstraints untuk menyesuaikan lebar layar")
    if "maxWidth < 400.dp" not in badan_halaman:
        galat.append("HalamanLayar: wajib punya cabang sempit (maxWidth < 400.dp)")
    if "verticalScroll" not in badan_halaman:
        galat.append("HalamanLayar: cabang sempit wajib bisa digulir (verticalScroll)")
    # Cabang sempit memakai tinggi tetap (bukan weight), karena kolom bergulir
    # tidak punya tinggi terbatas (pelajaran i92/i89).
    if "if (sempit)" in badan_halaman:
        cabang = badan_halaman.split("if (sempit)", 1)[1].split("} else", 1)[0]
        if "Modifier.weight(" in cabang:
            galat.append(
                "HalamanLayar: cabang sempit tidak boleh memakai weight() "
                "(kolom bergulir tanpa tinggi terbatas) — pakai tinggi tetap"
            )
        if cabang.count(".height(") < 3:
            galat.append("HalamanLayar: panel cabang sempit wajib bertinggi tetap")
    else:
        galat.append("HalamanLayar: cabang `if (sempit)` tidak ditemukan")

# Fungsi cepat: enam tombol dalam dua baris, bukan enam kapsul berjajar yang
# memaksa ikon mengecil sampai tak terbaca.
badan_cepat = badan_fungsi(layar, "PanelCepat")
if badan_cepat is None:
    galat.append("PanelCepat: fungsi tidak ditemukan")
else:
    if badan_cepat.count("NeoButton(") < 6:
        galat.append("PanelCepat: wajib enam tombol cepat")
    if len(re.findall(r"\n\s+Row\(", badan_cepat)) < 2:
        galat.append("PanelCepat: tombol wajib dibagi dua baris (3 x 2) agar ikon tidak terpotong")

# ---------------------------------------------------------------- 7. halaman panduan & pengaturan (i97)
DIR_UI = AKAR / "app/src/main/java/com/tanwir/studio/ui"
panduan = (DIR_UI / "guide/GuideScreen.kt").read_text(encoding="utf-8")
pengaturan = (DIR_UI / "settings/SettingsScreen.kt").read_text(encoding="utf-8")

badan_bullet = badan_fungsi(panduan, "Bullet")
if badan_bullet is None:
    galat.append("GuideScreen: fungsi Bullet tidak ditemukan")
elif "weight(1f)" not in badan_bullet:
    galat.append("GuideScreen: teks butir wajib weight(1f) agar tidak meluber keluar kartu")

badan_bagian = badan_fungsi(panduan, "Section")
if badan_bagian is None:
    galat.append("GuideScreen: fungsi Section tidak ditemukan")
elif "Card(" not in badan_bagian:
    galat.append("GuideScreen: setiap bagian wajib dibungkus kartu (Card) agar terpisah rapi")
elif "IlustrasiPanduan(" not in badan_bagian:
    galat.append("GuideScreen: ilustrasi bagian hilang")

if "FlowRow(" not in pengaturan:
    galat.append("SettingsScreen: daftar chip wajib FlowRow agar tidak meluber di layar sempit")
if "chunked(2)" in pengaturan:
    galat.append("SettingsScreen: jangan memaksa dua kolom chip (label panjang terpotong)")
if pengaturan.count("SettingsGroup(\"Bantuan") != 1:
    galat.append("SettingsScreen: laporan kerusakan & laporkan masalah wajib satu kelompok Bantuan")

# Dock navigasi tidak boleh menutupi tombol di bilah bawah layar.
navgraph = (DIR_UI / "nav/NavGraph.kt").read_text(encoding="utf-8")
pos_dock = navgraph.find("val ruangDock")
m_dock = re.search(r"([0-9.]+)\.dp", navgraph[pos_dock: pos_dock + 400]) if pos_dock >= 0 else None
if m_dock is None:
    galat.append("NavGraph: ruangDock tidak ditemukan (jarak dock ke isi layar)")
elif float(m_dock.group(1)) < 78.0:
    galat.append(
        f"NavGraph: ruangDock {m_dock.group(1)} dp terlalu kecil; dock menutupi tombol ⓘ/gear"
    )

if galat:
    print("Tata letak remote BELUM rapi:")
    for g in galat:
        print(" -", g)
    sys.exit(1)

print("Tata letak remote OK: kapsul mengecil, lembar mengikuti isi, keterangan tersembunyi.")
