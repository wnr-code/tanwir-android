#!/usr/bin/env python3
"""Lambang resmi Tanwir Studio — digambar dari nol sebagai geometri (bukan
tempelan gambar), sehingga tajam di ukuran 48 dp maupun 1024 px.

Konsep bentuk
-------------
* Huruf **T** tebal = huruf awal Tanwir, dengan ujung kanan palang atas
  berubah menjadi **panah putar (play)** — "satu studio, semua tampilan".
* **Busur orbit** biru di bawah = layar, kamera, dan remote yang saling
  terhubung; busurnya sengaja terbuka di kanan-atas agar terasa bergerak.
* Gradasi emas (identitas majelis) + biru (teknologi studio) di atas latar
  hitam pekat.

Keluaran (dijalankan dari akar repo):
    python3 tools/gambar_logo.py

  app/src/main/res/drawable-nodpi/logo_mark.webp   lambang transparan 1024 px
  app/src/main/res/mipmap-*/ic_launcher*.png        ikon peluncur semua kerapatan
  brand/logo_baru_1024.png                          dokumentasi lambang (latar hitam)
  brand/ikon-aplikasi-512.png                       pratinjau ikon untuk toko
"""

from __future__ import annotations

import math
import os

import numpy as np
from PIL import Image, ImageChops, ImageDraw

# --------------------------------------------------------------------------- #
# Kanvas kerja: 1024 satuan, digambar 4x lalu diperkecil (anti-alias halus).
# --------------------------------------------------------------------------- #
GRID = 1024
SS = 4
NAMA_HURUF = 1024 // 2

EMAS_TERANG = (255, 242, 196)
EMAS = (255, 194, 75)
EMAS_TUA = (200, 122, 16)
BIRU_TERANG = (86, 232, 245)
BIRU = (34, 120, 240)
HITAM = (0, 0, 0, 255)


def _gradasi(ukuran: int, awal: tuple[int, int, int], akhir: tuple[int, int, int],
             diagonal: bool = True) -> Image.Image:
    """Gradasi linier RGB berukuran persegi [ukuran]."""
    ys, xs = np.mgrid[0:ukuran, 0:ukuran]
    if diagonal:
        t = (xs / ukuran * 0.55 + ys / ukuran * 0.75)
    else:
        t = ys / ukuran
    t = np.clip((t - t.min()) / (t.max() - t.min()), 0, 1)
    data = np.zeros((ukuran, ukuran, 3), dtype=np.uint8)
    for i in range(3):
        data[:, :, i] = (awal[i] + (akhir[i] - awal[i]) * t).astype(np.uint8)
    return Image.fromarray(data, "RGB")


def _mask_utama(ukuran: int) -> Image.Image:
    """Monogram T di dalam bingkai bidik (viewfinder) — inti lambang."""
    s = ukuran
    k = s / GRID
    m = Image.new("L", (s, s), 0)
    d = ImageDraw.Draw(m)
    tebal = 46
    arm = 168
    x0, y0, x1, y1 = 150, 150, 874, 874

    def batang(ax0, ay0, ax1, ay1):
        d.rounded_rectangle(
            [min(ax0, ax1) * k, min(ay0, ay1) * k, max(ax0, ax1) * k, max(ay0, ay1) * k],
            radius=tebal / 2 * k,
            fill=255,
        )

    # Empat siku bingkai: dua batang per sudut + lingkaran kecil di pertemuannya.
    for (cx, cy, dx, dy) in ((x0, y0, 1, 1), (x1, y0, -1, 1), (x0, y1, 1, -1), (x1, y1, -1, -1)):
        batang(cx, cy - tebal / 2, cx + dx * arm, cy + tebal / 2)
        batang(cx - tebal / 2, cy, cx + tebal / 2, cy + dy * arm)
        d.ellipse(
            [(cx - tebal / 2) * k, (cy - tebal / 2) * k,
             (cx + tebal / 2) * k, (cy + tebal / 2) * k],
            fill=255,
        )

    # Huruf T: palang atas + kaki, berpusat di tengah bingkai.
    batang(318, 318, 706, 404)   # palang
    batang(472, 404, 552, 704)   # kaki
    return m


def _mask_titik(ukuran: int) -> Image.Image:
    """Titik rekam biru di sudut kanan-atas dalam bingkai (aksen teknologi)."""
    s = ukuran
    k = s / GRID
    m = Image.new("L", (s, s), 0)
    d = ImageDraw.Draw(m)
    r = 46
    cx, cy = 640, 520
    d.ellipse([(cx - r) * k, (cy - r) * k, (cx + r) * k, (cy + r) * k], fill=255)
    return m


def _pewarnai(ukuran: int, monokrom: bool) -> Image.Image:
    """Lambang berwarna (emas + titik biru) atau satu warna putih."""
    utama = _mask_utama(ukuran)
    titik = _mask_titik(ukuran)

    if monokrom:
        gabung = ImageChops.lighter(utama, titik)
        putih = Image.new("RGB", (ukuran, ukuran), (255, 255, 255))
        putih.putalpha(gabung)
        return putih

    emas = _gradasi(ukuran, EMAS_TERANG, EMAS_TUA).convert("RGBA")
    emas.putalpha(utama)

    biru = _gradasi(ukuran, BIRU_TERANG, BIRU, diagonal=False).convert("RGBA")
    biru.putalpha(titik)

    hasil = Image.alpha_composite(emas, biru)

    # Kilau tipis di bagian atas supaya terasa metalik, bukan datar.
    siluet = ImageChops.lighter(utama, titik)
    kilau = Image.new("L", (ukuran, ukuran), 0)
    ImageDraw.Draw(kilau).ellipse(
        [-ukuran * 0.4, -ukuran * 0.8, ukuran * 1.0, ukuran * 0.32],
        fill=52,
    )
    kilau = ImageChops.multiply(kilau, siluet)
    cahaya = Image.new("RGB", (ukuran, ukuran), (255, 255, 245))
    cahaya.putalpha(kilau)
    return Image.alpha_composite(hasil, cahaya)


def lambang(target: int) -> Image.Image:
    """Lambang transparan berukuran [target] px (geometri digambar 4x lebih besar)."""
    besar = _pewarnai(GRID * SS // 4, monokrom=False)
    return besar.resize((target, target), Image.LANCZOS)


def ikon(
    target: int,
    margin: float = 0.14,
    bulat: bool = False,
    monokrom: bool = False,
    latar: bool = True,
) -> Image.Image:
    """Ikon peluncur: lambang di tengah, margin aman, digambar 2x lalu diperkecil."""
    besar = target * 2
    kanvas = Image.new("RGBA", (besar, besar), HITAM if latar else (0, 0, 0, 0))
    isi = int(round(besar * (1 - 2 * margin)))
    tanda = _pewarnai(GRID, monokrom=monokrom).resize((isi, isi), Image.LANCZOS)
    pos = (besar - isi) // 2
    kanvas.alpha_composite(tanda, (pos, pos))
    kanvas = kanvas.resize((target, target), Image.LANCZOS)
    if bulat:
        topeng = Image.new("L", (besar, besar), 0)
        ImageDraw.Draw(topeng).ellipse([0, 0, besar - 1, besar - 1], fill=255)
        topeng = topeng.resize((target, target), Image.LANCZOS)
        kanvas.putalpha(ImageChops.multiply(kanvas.getchannel("A"), topeng))
    return kanvas


def main() -> None:
    akar = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    res = os.path.join(akar, "app", "src", "main", "res")

    # 1) Lambang transparan untuk Compose & splash Android 12+.
    tanda = lambang(1024)
    simpan = os.path.join(res, "drawable-nodpi", "logo_mark.webp")
    os.makedirs(os.path.dirname(simpan), exist_ok=True)
    tanda.save(simpan, "WEBP", lossless=True, quality=100)
    print("tulis", simpan)

    # 2) Ikon peluncur semua kerapatan (mdpi 48 ... xxxhdpi 192).
    kerapatan = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
    for nama, px in kerapatan.items():
        folder = os.path.join(res, f"mipmap-{nama}")
        os.makedirs(folder, exist_ok=True)
        ikon(px, margin=0.13).save(os.path.join(folder, "ic_launcher.png"))
        ikon(px, margin=0.22, bulat=True, latar=False).save(
            os.path.join(folder, "ic_launcher_round.png")
        )
        # Lapisan adaptif 108 dp (px * 2.25) dengan zona aman 66/108.
        fg = int(round(px * 2.25))
        ikon(fg, margin=0.20, latar=False).save(
            os.path.join(folder, "ic_launcher_foreground.png")
        )
        ikon(fg, margin=0.22, latar=False, monokrom=True).save(
            os.path.join(folder, "ic_launcher_monochrome.png")
        )
        print("ikon", nama)

    # 3) Dokumentasi brand.
    os.makedirs(os.path.join(akar, "brand"), exist_ok=True)
    kanvas = Image.new("RGBA", (1024, 1024), HITAM)
    kanvas.alpha_composite(tanda, (0, 0))
    kanvas.save(os.path.join(akar, "brand", "logo_baru_1024.png"))
    ikon(512, margin=0.13).save(os.path.join(akar, "brand", "ikon-aplikasi-512.png"))
    print("selesai")


if __name__ == "__main__":
    main()
