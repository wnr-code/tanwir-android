#!/usr/bin/env python3
"""Penjaga QR pairing layar presentasi (Iterasi 97 — isu #28).

Laporan lapangan (Xiaomi, Android 13, versi 0.12.2): *"Qr Tidak Muncul Rusak"*.
Di layar presentasi, dialog "QR Pairing HP Operator" hanya berbunyi "QR belum
bisa dibuat" — tidak ada QR yang bisa dipindai, sehingga operator tidak punya
cara memasangkan HP-nya.

Penyebab yang mungkin: alamat lokal hanya dibaca dari `NetworkInterface`.
Sebagian produsen menyembunyikan antarmuka Wi-Fi/hotspot di sana (Wi-Fi ganda,
hotspot pintar, Wi-Fi assist), sehingga aplikasi menyimpulkan "belum tersambung"
padahal jaringannya sehat.

Penjaga ini memastikan:
  1. alamat dibaca dari **beberapa** sumber (ConnectivityManager + WifiManager),
     bukan hanya NetworkInterface;
  2. semua alamat tetap disaring `NetworkUtils.alamatLokalSah`;
  3. dialog QR memberi jalan pintas Wi-Fi & hotspot dan memeriksa ulang selama
     dialog terbuka (QR muncul sendiri begitu alamat terbaca);
  4. izin `ACCESS_NETWORK_STATE` + `ACCESS_WIFI_STATE` ada di manifes;
  5. penjelasan tetap jujur ("bukan karena aplikasi rusak") + langkah perbaikan.
"""

from __future__ import annotations

import pathlib
import re
import sys

AKAR = pathlib.Path(__file__).resolve().parent.parent
UTIL = AKAR / "app/src/main/java/com/tanwir/studio/util"
DOMAIN = AKAR / "app/src/main/java/com/tanwir/studio/domain"
TAMPILAN = AKAR / "app/src/main/java/com/tanwir/studio/ui/player"
MANIFES = AKAR / "app/src/main/AndroidManifest.xml"

galat: list[str] = []


def baca(jalur: pathlib.Path) -> str:
    if not jalur.exists():
        galat.append(f"{jalur.name}: berkas tidak ditemukan")
        return ""
    return jalur.read_text(encoding="utf-8")


alamat = baca(UTIL / "AlamatLayar.kt")
jaringan = baca(UTIL / "NetworkUtils.kt")
pairing = baca(DOMAIN / "PairingLayar.kt")
layar = baca(TAMPILAN / "PlayerScreen.kt")
manifes = baca(MANIFES)

# ------------------------------------------------------------------ 1. sumber alamat
if not alamat:
    galat.append("AlamatLayar.kt belum ada: alamat layar hanya dibaca dari NetworkInterface")
else:
    if "ConnectivityManager" not in alamat:
        galat.append("AlamatLayar: wajib membaca ConnectivityManager (LinkProperties)")
    if "WifiManager" not in alamat:
        galat.append("AlamatLayar: wajib membaca WifiManager.connectionInfo sebagai cadangan")
    if "alamatLokalSah" not in alamat:
        galat.append("AlamatLayar: semua alamat wajib disaring NetworkUtils.alamatLokalSah")
    if "pilihAlamatDariSumber" not in alamat:
        galat.append("AlamatLayar: pemilihan alamat wajib lewat NetworkUtils.pilihAlamatDariSumber")

if "fun pilihAlamatDariSumber(" not in jaringan:
    galat.append("NetworkUtils: fungsi pilihAlamatDariSumber(utama, cadangan) tidak ditemukan")
if "fun ipv4DariInt(" not in jaringan:
    galat.append("NetworkUtils: fungsi ipv4DariInt(nilai) tidak ditemukan (untuk WifiManager)")

# ------------------------------------------------------------------ 2. dialog QR
if "AlamatLayar.terbaik(" not in layar:
    galat.append(
        "PlayerScreen: dialog QR wajib memakai AlamatLayar.terbaik(context), bukan hanya "
        "NetworkUtils (isi isu #28: QR tidak muncul)"
    )
if "ACTION_WIFI_SETTINGS" not in layar and "ACTION_WIFI_SETTINGS" not in (layar + alamat):
    galat.append("PlayerScreen: wajib ada jalan pintas ke setelan Wi-Fi dari dialog QR")
if "TETHER_SETTINGS" not in layar:
    galat.append("PlayerScreen: wajib ada jalan pintas ke setelan hotspot dari dialog QR")
if "delay(2_500)" not in layar:
    galat.append("PlayerScreen: alamat wajib diperiksa ulang berkala selama dialog terbuka")

# ------------------------------------------------------------------ 3. izin
for izin in ("ACCESS_NETWORK_STATE", "ACCESS_WIFI_STATE"):
    if izin not in manifes:
        galat.append(f"AndroidManifest: izin {izin} belum dideklarasikan")

# ------------------------------------------------------------------ 4. penjelasan jujur
if "bukan karena aplikasi rusak" not in pairing:
    galat.append("PairingLayar: penjelasan wajib menegaskan 'bukan karena aplikasi rusak'")
if "QR belum bisa dibuat" not in pairing:
    galat.append("PairingLayar: judul status BELUM_JARINGAN berubah tanpa alasan")
for kata in ("Wi-Fi", "Hotspot"):
    if kata not in pairing:
        galat.append(f"PairingLayar: langkah perbaikan wajib menyebut {kata}")

if galat:
    print("QR pairing BELUM beres:")
    for g in galat:
        print(" -", g)
    sys.exit(1)

print("QR pairing OK: tiga sumber alamat, jalan pintas Wi-Fi/hotspot, QR muncul sendiri.")
