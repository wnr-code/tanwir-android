#!/usr/bin/env python3
"""Penjaga warna tema (Iterasi 78).

Latar belakang: galeri dulu selalu hitam karena `MediaPreview.kt` memakai
`Color.Black`/`Color.White` langsung, bukan token `MaterialTheme.colorScheme`.
Kesalahan seperti itu tidak terlihat oleh kompilator dan tidak menggagalkan uji
fungsi apa pun — hanya terasa oleh pengguna yang memilih tema terang.

Aturan:
- Di `ui/`, warna literal (`Color.Black`, `Color.White`, `Color(0xFF…)`) hanya
  boleh muncul pada berkas yang terdaftar di bawah (kanvas panggung, overlay di
  atas gambar, identitas merek, dan sejenisnya).
- Berkas baru wajib memakai token tema; kalau memang butuh warna literal,
  daftarkan di `BERKAS_IZIN` beserta alasannya — supaya keputusannya tercatat.

Pemakaian:
  python3 tools/check_warna_tema.py
  python3 tools/check_warna_tema.py --self-test
"""
from __future__ import annotations

import os
import re
import sys

AKAR = os.path.join(os.path.dirname(__file__), "..")
UI = os.path.join(AKAR, "app", "src", "main", "java", "com", "tanwir", "studio", "ui")

# berkas -> alasan (dicetak saat --daftar)
BERKAS_IZIN: dict[str, str] = {
    "common/Common.kt": "overlay di atas gambar/slide & perender pratinjau slide",
    "common/BrandLogo.kt": "warna identitas merek (hitam/putih) yang tidak ikut tema",
    "common/SoftTactile.kt": "perhitungan gradasi & bayangan dari warna dasar",
    "common/SplashScreen.kt": "layar pembuka bergaya merek",
    "common/WarnaStatus.kt": "warna status semantik; dibaca lewat TemaKontras.aman",
    "media/MediaLibraryScreen.kt": "label kecil di atas thumbnail foto",
    "media/MediaPreview.kt": "bingkai video (letterbox) + teks di atasnya",
    "common/PemutarStream.kt": "permukaan video siaran (hitam/letterbox) & label di atas gambar video",
    "common/PemutarSematan.kt": "panggung video sematan platform (hitam, seperti PemutarStream) & keterangan di atas gambar",
    "remote/NeoUi.kt": "panggung remote bergaya neon (palet sendiri, terdokumentasi)",
    "remote/RemoteScreen.kt": "panggung remote bergaya neon",
    "remote/RemoteSheets.kt": "panggung remote bergaya neon",
    # (Iterasi 88) `editor/` & `theme/` tidak lagi dikecualikan seluruhnya:
    # pengecualian folder itulah yang menyembunyikan teks hitam di mode gelap
    # (laporan #26). Yang benar-benar butuh warna literal didaftarkan satu per satu.
    "theme/Theme.kt": "definisi skema warna tema (sumber token MaterialTheme)",
    "editor/ObjectSlideEditor.kt": "kanvas objek slide di atas latar gelap panggung",
    # (Iterasi 94) Ornamen latar: warna ornamen diturunkan dari warna aksen slide
    # (param `warna`), bukan dari token tema — hanya nyala lilin lentera yang
    # literal karena memang cahaya, bukan permukaan.
    "common/OrnamenLatar.kt": "penggambar ornamen latar; warna datang dari slide",
}

# Direktori yang memang berisi kanvas/panggung (tidak memakai token tema).
# Sengaja hanya `player/`: seluruh isinya adalah lapisan di atas tayangan
# (HUD, jam, bingkai, kamera, presentasi layar kedua) yang berlatar gambar/video.
DIREKTORI_IZIN = ("player",)

POLA = re.compile(r"\bColor\.(Black|White)\b|Color\(0x")

KODE = re.compile(r"//.*$")


def baris_kode(teks: str) -> str:
    """Buang komentar agar penyebutan warna di dokumentasi tidak dihitung."""
    return KODE.sub("", teks)


def periksa() -> int:
    if not os.path.isdir(UI):
        print(f"GAGAL: folder UI tidak ditemukan: {UI}", file=sys.stderr)
        return 1

    pelanggaran: list[str] = []
    terperiksa = 0
    for akar, _, berkas in os.walk(UI):
        for nama in sorted(berkas):
            if not nama.endswith(".kt"):
                continue
            penuh = os.path.join(akar, nama)
            relatif = os.path.relpath(penuh, UI).replace(os.sep, "/")
            if relatif.split("/")[0] in DIREKTORI_IZIN:
                continue
            terperiksa += 1
            if relatif in BERKAS_IZIN:
                continue
            for nomor, isi in enumerate(open(penuh, encoding="utf-8"), start=1):
                kode = baris_kode(isi)
                if POLA.search(kode):
                    pelanggaran.append(f"{relatif}:{nomor}: {isi.strip()}")

    if pelanggaran:
        for p in pelanggaran:
            print(f"GAGAL: warna literal di layar bertema — {p}", file=sys.stderr)
        print(
            "Gunakan token tema (MaterialTheme.colorScheme.*) atau, bila memang "
            "disengaja, daftarkan berkasnya di BERKAS_IZIN pada tools/check_warna_tema.py.",
            file=sys.stderr,
        )
        return 1

    print(
        f"Warna tema: {terperiksa} berkas layar diperiksa, "
        f"{len(BERKAS_IZIN)} berkas berizin (panggung/overlay/merek) — OK"
    )
    return 0


def self_test() -> int:
    contoh = 'Box(Modifier.background(Color.Black.copy(alpha = 0.9f)))'
    komentar = "// dulu memakai Color.Black (bukan kode)"
    gagal = []
    if not POLA.search(baris_kode(contoh)):
        gagal.append("contoh pelanggaran tidak terdeteksi")
    if POLA.search(baris_kode(komentar)):
        gagal.append("penyebutan warna di komentar ikut terhitung")
    if POLA.search(baris_kode('color = MaterialTheme.colorScheme.onSurface')):
        gagal.append("token tema dianggap pelanggaran")
    for g in gagal:
        print(f"GAGAL self-test: {g}", file=sys.stderr)
    if gagal:
        return 1
    print("Self-test check_warna_tema: OK")
    return 0


def main() -> int:
    if "--self-test" in sys.argv:
        return self_test()
    if "--daftar" in sys.argv:
        for berkas, alasan in sorted(BERKAS_IZIN.items()):
            print(f"{berkas} — {alasan}")
        return 0
    return periksa()


if __name__ == "__main__":
    sys.exit(main())
