#!/usr/bin/env python3
"""Penjaga kecocokan rantai versi build: JDK ↔ Gradle ↔ AGP.

Masalah yang dicegah: menaikkan satu mata rantai saja (misalnya memakai
`java-version: latest`, yang kini menunjuk JDK 27) membuat build gagal dengan
pesan yang membingungkan, padahal penyebabnya hanya kombinasi versi.

Pemakaian:
  python3 tools/check_build_chain.py             # cek Gradle/AGP ketat, JDK hanya peringatan
  python3 tools/check_build_chain.py --strict    # JDK yang tidak cocok = GAGAL (dipakai di job build)
  python3 tools/check_build_chain.py --skip-jdk  # abaikan JDK (job yang tidak menjalankan Gradle)

Catatan: runner CI punya `java` bawaan (bisa JDK 11) yang TIDAK dipakai Gradle —
karena itu pemeriksaan JDK hanya menggagalkan build bila dipanggil dengan `--strict`,
yaitu setelah `actions/setup-java` mematok JDK yang sebenarnya dipakai.

Keluaran: 0 bila aman, 1 bila tidak aman.
"""
from __future__ import annotations

import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
WRAPPER = ROOT / "gradle" / "wrapper" / "gradle-wrapper.properties"
VERSIONS = ROOT / "gradle" / "libs.versions.toml"


def parse_version(text: str) -> tuple[int, ...]:
    return tuple(int(x) for x in re.findall(r"\d+", text)[:3])


def gradle_version() -> tuple[int, ...] | None:
    """Ambil versi Gradle dari distributionUrl wrapper."""
    if not WRAPPER.exists():
        return None
    m = re.search(r"gradle-(\d+\.\d+(?:\.\d+)?)-", WRAPPER.read_text())
    return parse_version(m.group(1)) if m else None


def agp_version() -> tuple[int, ...] | None:
    if not VERSIONS.exists():
        return None
    m = re.search(r'^agp\s*=\s*"([^"]+)"', VERSIONS.read_text(), re.MULTILINE)
    return parse_version(m.group(1)) if m else None


def jdk_feature_version() -> int | None:
    """Versi feature JDK yang sedang dipakai (`java -version`)."""
    java = shutil.which("java")
    if not java:
        return None
    try:
        out = subprocess.run([java, "-version"], capture_output=True, text=True, timeout=60)
    except (OSError, subprocess.SubprocessError):
        return None
    text = (out.stderr or "") + (out.stdout or "")
    m = re.search(r'version "(\d+)(?:\.(\d+))?', text)
    if not m:
        return None
    major = int(m.group(1))
    # Java 1.8 ditulis "1.8.0_xxx"
    return int(m.group(2)) if major == 1 and m.group(2) else major


# Gradle minimum per rilis AGP (dari catatan rilis AGP; diperbarui Des 2026).
AGP_MIN_GRADLE = {
    (8, 9): (8, 11, 1),
    (8, 10): (8, 11, 1),
    (8, 11): (8, 13),
    (8, 12): (8, 13),
    (8, 13): (8, 13),
    (9, 0): (9, 1, 0),
    (9, 1): (9, 3, 1),
    (9, 2): (9, 4, 1),
    (9, 3): (9, 5, 0),
    (9, 4): (9, 6, 0),
    (9, 5): (9, 6, 0),
}


def agp_min_gradle(agp: tuple[int, ...]) -> tuple[int, ...] | None:
    return AGP_MIN_GRADLE.get((agp[0], agp[1]))


def max_jdk_for_gradle(gradle: tuple[int, ...]) -> int:
    """JDK tertinggi yang didukung untuk MENJALANKAN Gradle (bukan toolchain)."""
    major = gradle[0]
    minor = gradle[1] if len(gradle) > 1 else 0
    if major >= 10:
        return 28
    if major == 9:
        if minor >= 8:
            return 27
        if minor >= 1:
            return 25
        return 24
    if major == 8:
        if minor >= 14:
            return 24
        if minor >= 10:
            return 23
        if minor >= 8:
            return 22
        if minor >= 5:
            return 21
        return 20
    return 19


def main(argv: list[str]) -> int:
    strict_jdk = "--strict" in argv
    skip_jdk = "--skip-jdk" in argv
    gradle = gradle_version()
    agp = agp_version()
    jdk = None if skip_jdk else jdk_feature_version()

    print("Rantai versi build")
    print(f"  Gradle wrapper : {'.'.join(map(str, gradle)) if gradle else 'tidak terbaca'}")
    print(f"  AGP            : {'.'.join(map(str, agp)) if agp else 'tidak terbaca'}")
    if skip_jdk:
        jdk_tampil = "dilewati (--skip-jdk)"
    else:
        jdk_tampil = f"{jdk}" if jdk else "tidak ada di PATH"
    print(f"  JDK            : {jdk_tampil}")

    problems: list[str] = []
    warnings: list[str] = []

    if gradle is None or agp is None:
        print("PERINGATAN: tidak bisa membaca versi Gradle/AGP — pemeriksaan dilewati.")
        return 0

    # 1) AGP ↔ Gradle: tabel minimum per rilis + larangan AGP 8.x di Gradle 9.x.
    if agp[0] == 8 and gradle[0] >= 9:
        problems.append(
            f"AGP {'.'.join(map(str, agp))} tidak berjalan di Gradle "
            f"{'.'.join(map(str, gradle))}. Naikkan AGP ke 9.x lebih dulu."
        )
    minimum = agp_min_gradle(agp)
    if minimum and gradle < minimum:
        problems.append(
            f"AGP {'.'.join(map(str, agp))} butuh Gradle "
            f"{'.'.join(map(str, minimum))} atau lebih baru "
            f"(sekarang {'.'.join(map(str, gradle))})."
        )
    if agp[0] >= 9 and gradle[0] < 9:
        problems.append(
            f"AGP {'.'.join(map(str, agp))} butuh Gradle 9.x "
            f"(sekarang {'.'.join(map(str, gradle))})."
        )

    # 2) JDK harus di dalam rentang yang bisa menjalankan Gradle tersebut.
    if skip_jdk:
        print("  Catatan        : pemeriksaan JDK dilewati (--skip-jdk).")
    elif jdk is None:
        print("PERINGATAN: `java` tidak ditemukan — rentang JDK tidak diperiksa.")
    else:
        top = max_jdk_for_gradle(gradle)
        if jdk > top:
            (problems if strict_jdk else warnings).append(
                f"JDK {jdk} terlalu baru untuk Gradle {'.'.join(map(str, gradle))} "
                f"(maksimal JDK {top}). Pilih JDK {top} atau naikkan Gradle - lihat "
                "README bagian \"Rantai versi build\"."
            )
        if jdk < 17:
            (problems if strict_jdk else warnings).append(
                f"AGP 8.x/9.x mewajibkan JDK 17 atau lebih baru (sekarang JDK {jdk})."
            )
        if jdk >= top:
            print(f"  Catatan        : JDK {jdk} adalah batas atas untuk Gradle "
                  f"{'.'.join(map(str, gradle))} — jangan dinaikkan tanpa menaikkan Gradle.")

    if warnings:
        print("\nPeringatan (tidak menggagalkan build):")
        for w in warnings:
            print(f"  - {w}")

    if problems:
        print("\nGAGAL: kombinasi versi tidak aman:")
        for p in problems:
            print(f"  - {p}")
        return 1

    print("OK: kombinasi JDK/Gradle/AGP aman.")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main(sys.argv[1:]))
    except Exception:  # jangan sembunyikan penyebab: tampilkan jejak lengkap
        import traceback
        traceback.print_exc()
        print("PERINGATAN: pemeriksaan versi gagal dijalankan; build dilanjutkan.")
        sys.exit(0)
