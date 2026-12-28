#!/usr/bin/env python3
"""Penjaga & daftar audit **dua panel** (Iterasi 92).

Permintaan pengguna: "cek semua fitur yang belum 2 panel".

Supaya jawabannya tidak berupa kesan atau ingatan, seluruh berkas layar
didaftarkan di sini dengan statusnya. Penjaga ini:

1. memastikan setiap berkas layar (`*Screen.kt` / `*Tab.kt` di `ui/`) terdaftar —
   layar baru tidak bisa "menyelinap" tanpa diputuskan mau satu atau dua panel;
2. memastikan klaim "dua panel" benar-benar ada di kodenya (`duaPanelAktif(`
   atau `ingatPanelTerbuka(`), jadi daftar ini tidak bisa basi diam-diam;
3. mencetak sisa layar yang **belum** dua panel supaya pekerjaan berikutnya
   terlihat, bukan terlupakan.

Pemakaian:
  python3 tools/check_dua_panel.py
  python3 tools/check_dua_panel.py --daftar
"""
from __future__ import annotations

import os
import sys

AKAR = os.path.join(os.path.dirname(__file__), "..")
UI = os.path.join(AKAR, "app", "src", "main", "java", "com", "tanwir", "studio", "ui")

# berkas -> alasan (dipakai --daftar)
DUA_PANEL: dict[str, str] = {
    "dashboard/DashboardScreen.kt": "daftar acara di kiri, ringkasan di kanan",
    "detail/AgendaTab.kt": "daftar agenda di kiri, penyunting di kanan",
    "detail/SlidesTab.kt": "daftar slide di kiri, pratinjau di kanan",
    "media/MediaLibraryScreen.kt": "kisi berkas di kiri, rincian di kanan",
    "remote/RemoteScreen.kt": "kendali di kiri, pratinjau layar di kanan",
    "editor/SlideEditorScreen.kt": "pratinjau & kategori di kiri, isian di kanan",
    "theme/ThemeStudioScreen.kt": "pilihan tema di kiri, penyesuaian di kanan",
    "detail/RunningTextTab.kt": "pengaturan di kiri, pratinjau & daftar pesan di kanan",
    "settings/SettingsScreen.kt": "identitas & cadangan di kiri, bantuan/data/jaringan di kanan",
    "report/ReportScreen.kt": "formulir laporan di kiri, tombol kirim & bantuan di kanan",
    "editor/EventEditorScreen.kt": "isian acara di kiri, template & tombol simpan di kanan",
    "editor/ObjectSlideEditor.kt": "kanvas di kiri, alat & properti objek di kanan",
}

# dua panel dengan panel yang bisa disembunyikan (Iterasi 65)
PANEL_BISA_DISEMBUNYIKAN: dict[str, str] = {
    "studio/StudioScreen.kt": "pratinjau template + daftar yang bisa ditutup",
}

# Layar yang memang **satu kolom** karena isinya bukan daftar-rincian.
SATU_KOLOM_DISENGAJA: dict[str, str] = {
    "common/SplashScreen.kt": "layar pembuka, hanya logo & animasi",
    "onboarding/OnboardingScreen.kt": "panduan awal berurutan, satu alur",
    "player/PlayerScreen.kt": "panggung tayang penuh layar; panel akan memakan tayangan",
    "detail/EventDetailScreen.kt": "kerangkanya tab; Agenda & Slide di dalamnya yang dua panel",
}

# Belum dua panel — dicetak setiap kali penjaga dijalankan (bukan kegagalan).
BELUM_DUA_PANEL: dict[str, str] = {
    "guide/GuideScreen.kt": "daftar bab di kiri, isi panduan di kanan (butuh penanda bab)",
}

POLA_DUA = "duaPanelAktif("
POLA_PANEL = "ingatPanelTerbuka("


def baca(path: str) -> str:
    with open(path, encoding="utf-8") as berkas:
        return berkas.read()


def berkas_layar() -> list[str]:
    hasil: list[str] = []
    for akar, _, berkas in os.walk(UI):
        for nama in berkas:
            if not nama.endswith(".kt"):
                continue
            if not (nama.endswith("Screen.kt") or nama.endswith("Tab.kt")):
                continue
            relatif = os.path.relpath(os.path.join(akar, nama), UI).replace(os.sep, "/")
            hasil.append(relatif)
    return sorted(hasil)


def periksa() -> int:
    if not os.path.isdir(UI):
        print(f"GAGAL: folder UI tidak ditemukan: {UI}", file=sys.stderr)
        return 1

    galat: list[str] = []
    semua = set(berkas_layar())
    terdaftar = set(DUA_PANEL) | set(PANEL_BISA_DISEMBUNYIKAN) | set(SATU_KOLOM_DISENGAJA) \
        | set(BELUM_DUA_PANEL)

    for relatif in sorted(semua - terdaftar):
        galat.append(
            f"layar baru belum diputuskan: ui/{relatif} — daftarkan di DUA_PANEL, "
            f"SATU_KOLOM_DISENGAJA, atau BELUM_DUA_PANEL"
        )
    # Berkas "belum" boleh bernama lain (mis. ObjectSlideEditor.kt) — yang
    # penting berkasnya masih ada, bukan namanya berakhiran Screen/Tab.
    for relatif in sorted(terdaftar):
        if not os.path.isfile(os.path.join(UI, relatif)):
            galat.append(f"daftar menyebut ui/{relatif} yang tidak ada (sudah dihapus/dipindah?)")

    for relatif in sorted(DUA_PANEL):
        if POLA_DUA not in baca(os.path.join(UI, relatif)):
            galat.append(
                f"ui/{relatif} didaftarkan dua panel tetapi tidak memanggil {POLA_DUA}"
            )

    for relatif in sorted(PANEL_BISA_DISEMBUNYIKAN):
        if POLA_PANEL not in baca(os.path.join(UI, relatif)):
            galat.append(
                f"ui/{relatif} didaftarkan panel-bisa-disembunyikan tanpa {POLA_PANEL}"
            )

    if galat:
        for pesan in galat:
            print(f"GAGAL: {pesan}", file=sys.stderr)
        return 1

    print(
        f"Dua panel: {len(DUA_PANEL)} layar · panel bisa ditutup: "
        f"{len(PANEL_BISA_DISEMBUNYIKAN)} · satu kolom disengaja: "
        f"{len(SATU_KOLOM_DISENGAJA)} · belum: {len(BELUM_DUA_PANEL)}"
    )
    for relatif, alasan in BELUM_DUA_PANEL.items():
        print(f"  belum — ui/{relatif}: rencana {alasan}")
    return 0


def daftar() -> int:
    print("Dua panel:")
    for relatif, alasan in DUA_PANEL.items():
        print(f"  ui/{relatif} — {alasan}")
    print("Panel bisa disembunyikan:")
    for relatif, alasan in PANEL_BISA_DISEMBUNYIKAN.items():
        print(f"  ui/{relatif} — {alasan}")
    print("Satu kolom disengaja:")
    for relatif, alasan in SATU_KOLOM_DISENGAJA.items():
        print(f"  ui/{relatif} — {alasan}")
    print("Belum dua panel:")
    for relatif, alasan in BELUM_DUA_PANEL.items():
        print(f"  ui/{relatif} — rencana {alasan}")
    return 0


if __name__ == "__main__":
    sys.exit(daftar() if "--daftar" in sys.argv else periksa())
