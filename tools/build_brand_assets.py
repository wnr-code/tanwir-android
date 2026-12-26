#!/usr/bin/env python3
"""Bangun aset logo Tanwir Studio dari berkas sumber di folder `brand/`.

Berkas sumber (dilampirkan pemilik proyek, jangan diubah):
  brand/logo_framed.png   -> logo lengkap berbingkai biru gelap (dokumentasi)
  brand/logo_black_bg.png -> logo lengkap dengan latar hitam (bahan transparansi)

Keluaran:
  app/src/main/res/drawable-nodpi/logo_mark.webp    emblem "T" transparan
  app/src/main/res/drawable-nodpi/logo_lockup.webp  logo lengkap transparan
  app/src/main/res/mipmap-*/ic_launcher.png         ikon aplikasi (logo LENGKAP, persegi membulat)
  app/src/main/res/mipmap-*/ic_launcher_round.png   ikon bulat (logo lengkap)
  app/src/main/res/mipmap-*/ic_launcher_foreground.png  lapisan ikon adaptif (logo lengkap)
  app/src/main/res/mipmap-*/ic_launcher_monochrome.png  ikon tema (siluet emblem, Android 13+)
  brand/ikon-aplikasi-512.png                       ikon siap unggah ke toko aplikasi

Jalankan: python3 tools/build_brand_assets.py
Butuh: pillow, numpy.
"""
from __future__ import annotations

import os
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app" / "src" / "main" / "res"
SOURCE = ROOT / "brand" / "logo_black_bg.png"

# Latar ikon = HITAM, sama dengan latar logo resmi (harus sama dengan colors.xml).
# Iterasi 55: seluruh ikon aplikasi memakai logo LENGKAP (emblem + TANWIR STUDIO +
# tulisan Arab + tagline + pita) di atas hitam, bukan lagi emblem saja di atas navy.
HITAM = (0, 0, 0, 255)
# Ruang kosong pada ikon (rasio sisi). Logo lengkap sudah punya margin sendiri,
# jadi cukup kecil agar tulisan tetap terbaca.
MARGIN_IKON = 0.06
MARGIN_BULAT = 0.12
MARGIN_ADAPTIF = 0.14
# Crop emblem: hanya lambang "T" + titik-titik, tanpa teks di bawahnya
EMBLEM_CROP = (150, 0, 1240, 700)


def alpha_from_black(img: Image.Image, low: int = 14, high: int = 80) -> Image.Image:
    """Ubah latar hitam menjadi transparan, pertahankan warna asli."""
    arr = np.asarray(img.convert("RGB")).astype(np.float32)
    luma = arr.max(axis=2)
    alpha = np.clip((luma - low) / (high - low), 0.0, 1.0) * 255.0
    out = np.dstack([arr, alpha]).astype(np.uint8)
    return Image.fromarray(out, "RGBA")


def drop_specks(img: Image.Image, min_px: int = 60, alpha_floor: int = 40) -> Image.Image:
    """Hapus bintik noise kecil (sisa kompresi) dari kanal alpha."""
    arr = np.asarray(img).copy()
    alpha = arr[:, :, 3]
    mask = alpha > alpha_floor
    h, w = mask.shape
    seen = np.zeros_like(mask)
    stack: list[tuple[int, int]] = []
    for y in range(h):
        row = mask[y]
        if not row.any():
            continue
        for x in np.nonzero(row)[0]:
            if seen[y, x]:
                continue
            comp = []
            stack.append((y, int(x)))
            seen[y, x] = True
            while stack:
                cy, cx = stack.pop()
                comp.append((cy, cx))
                for dy in (-1, 0, 1):
                    ny = cy + dy
                    if ny < 0 or ny >= h:
                        continue
                    for dx in (-1, 0, 1):
                        nx = cx + dx
                        if nx < 0 or nx >= w:
                            continue
                        if mask[ny, nx] and not seen[ny, nx]:
                            seen[ny, nx] = True
                            stack.append((ny, nx))
            if len(comp) < min_px:
                for cy, cx in comp:
                    arr[cy, cx, 3] = 0
    return Image.fromarray(arr, "RGBA")


def trim(img: Image.Image, pad: int = 6) -> Image.Image:
    bbox = img.getbbox()
    if not bbox:
        return img
    x0, y0, x1, y1 = bbox
    box = (max(0, x0 - pad), max(0, y0 - pad),
           min(img.width, x1 + pad), min(img.height, y1 + pad))
    return img.crop(box)


def on_square(img: Image.Image, size: int, margin_ratio: float = 0.10,
              bg: tuple[int, int, int, int] | None = None) -> Image.Image:
    canvas = Image.new("RGBA", (size, size), bg if bg else (0, 0, 0, 0))
    inner = size * (1 - 2 * margin_ratio)
    ratio = min(inner / img.width, inner / img.height)
    resized = img.resize((max(1, int(img.width * ratio)),
                          max(1, int(img.height * ratio))), Image.LANCZOS)
    canvas.alpha_composite(resized, ((size - resized.width) // 2,
                                     (size - resized.height) // 2))
    return canvas


def round_mask(size: int, radius_ratio: float) -> Image.Image:
    big = size * 4
    mask = Image.new("L", (big, big), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        [0, 0, big - 1, big - 1], radius=int(big * radius_ratio), fill=255)
    return mask.resize((size, size), Image.LANCZOS)


def circle_mask(size: int) -> Image.Image:
    big = size * 4
    mask = Image.new("L", (big, big), 0)
    ImageDraw.Draw(mask).ellipse([0, 0, big - 1, big - 1], fill=255)
    return mask.resize((size, size), Image.LANCZOS)


def save(img: Image.Image, path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    if path.suffix == ".webp":
        # WebP lossless: kualitas tetap, ukuran APK lebih kecil dari PNG
        img.save(path, "WEBP", lossless=True, quality=100, method=6)
    else:
        img.save(path, optimize=True)
    print(f"  {path.relative_to(ROOT)}  {img.width}x{img.height}  "
          f"{os.path.getsize(path) / 1024:.0f} KB")


def main() -> None:
    if not SOURCE.exists():
        raise SystemExit(f"Berkas sumber tidak ada: {SOURCE}")
    src = Image.open(SOURCE)
    print("Membangun aset logo Tanwir Studio")

    emblem = drop_specks(trim(alpha_from_black(src.crop(EMBLEM_CROP))))
    lockup = drop_specks(trim(alpha_from_black(src)), min_px=80)

    print("Logo transparan:")
    save(on_square(emblem, 512, 0.04), RES / "drawable-nodpi" / "logo_mark.webp")
    save(on_square(lockup, 700, 0.02), RES / "drawable-nodpi" / "logo_lockup.webp")

    print("Ikon adaptif (kanvas 108dp, logo lengkap di area aman):")
    adaptive = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}
    for density, size in adaptive.items():
        save(on_square(lockup, size, MARGIN_ADAPTIF),
             RES / f"mipmap-{density}" / "ic_launcher_foreground.png")

    print("Ikon tema (siluet emblem untuk Android 13+, satu warna):")
    siluet = Image.new("RGBA", emblem.size, (255, 255, 255, 0))
    siluet.putalpha(emblem.getchannel("A"))
    for density, size in adaptive.items():
        save(on_square(siluet, size, 0.20),
             RES / f"mipmap-{density}" / "ic_launcher_monochrome.png")

    print("Ikon aplikasi (logo lengkap, persegi membulat & bulat):")
    legacy = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
    for density, size in legacy.items():
        base = Image.new("RGBA", (size, size), HITAM)
        base.alpha_composite(on_square(lockup, size, MARGIN_IKON))
        square = Image.new("RGBA", (size, size), (0, 0, 0, 0))
        square.paste(base, (0, 0), round_mask(size, 0.22))
        save(square, RES / f"mipmap-{density}" / "ic_launcher.png")

        circle = Image.new("RGBA", (size, size), HITAM)
        circle.alpha_composite(on_square(lockup, size, MARGIN_BULAT))
        round_out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
        round_out.paste(circle, (0, 0), circle_mask(size))
        save(round_out, RES / f"mipmap-{density}" / "ic_launcher_round.png")

    print("Ikon siap toko (512x512, latar hitam penuh):")
    toko = Image.new("RGBA", (512, 512), HITAM)
    toko.alpha_composite(on_square(lockup, 512, 0.08))
    save(toko, ROOT / "brand" / "ikon-aplikasi-512.png")

    print("Selesai.")


if __name__ == "__main__":
    main()
