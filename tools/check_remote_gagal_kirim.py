#!/usr/bin/env python3
"""Penjaga pelaporan gagal kirim remote (Iterasi 96 — isu #27).

Laporan isu #27 berbunyi:

    perintah terkirim 39 · dijawab 0 · data dari layar 2653 · gagal kirim 39
    ! Kamera HP operator tidak terkirim: sambungan menulis gagal

Tidak ada satu pun petunjuk galat apa yang terjadi, sehingga laporan dari
lapangan tidak bisa ditelusuri. Penyebabnya ada di `RemoteClient.sendInternal`:
menyiapkan teks perintah, menulis ke soket, dan memanggil UI semuanya berada di
dalam satu `runCatching`, lalu galatnya dilaporkan hanya lewat `gagal.message ?:
"sambungan menulis gagal"` — pesan bawaan yang sering kosong.

Penjaga ini memastikan:
  1. teks perintah disiapkan **sebelum** jalur tulis (galat penyiapan tidak
     dilaporkan sebagai galat soket);
  2. alasan gagal selalu memuat nama galat (`namaGalat(...)`);
  3. panggilan UI (`onKirim`) tidak berada di dalam jalur tulis;
  4. setelah tulis gagal, sambungan tidak lagi mengaku siap (`writer = null`);
  5. jejak menghitung penyebab kegagalan per jenis (`sebabRingkas`).
"""

from __future__ import annotations

import pathlib
import re
import sys

AKAR = pathlib.Path(__file__).resolve().parent.parent
DIR_REMOTE = AKAR / "app/src/main/java/com/tanwir/studio/remote"

galat: list[str] = []


def baca(nama: str) -> str:
    jalur = DIR_REMOTE / nama
    if not jalur.exists():
        galat.append(f"{nama}: berkas tidak ditemukan")
        return ""
    return jalur.read_text(encoding="utf-8")


def badan_fungsi(teks: str, nama: str) -> str | None:
    m = re.search(r"\bfun\s+" + re.escape(nama) + r"\s*\(", teks)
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


def blok_setelah(teks: str, pola: str) -> str:
    m = re.search(pola, teks)
    if not m:
        return ""
    i = teks.find("{", m.end())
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


klien = baca("RemoteClient.kt")
jejak = baca("JejakSambungan.kt")

kirim = badan_fungsi(klien, "sendInternal")
if kirim is None:
    galat.append("RemoteClient.sendInternal: fungsi tidak ditemukan")
else:
    pos_siap = kirim.find("RemoteJson.encodeToString(command)")
    pos_tulis = kirim.find("w.write(")
    if pos_siap < 0:
        galat.append("sendInternal: teks perintah wajib disiapkan dengan RemoteJson.encodeToString")
    elif pos_tulis >= 0 and pos_siap > pos_tulis:
        galat.append(
            "sendInternal: penyiapan teks perintah harus SEBELUM penulisan soket, "
            "supaya galat penyiapan tidak dilaporkan sebagai galat soket"
        )
    if "namaGalat(" not in kirim:
        galat.append(
            "sendInternal: alasan gagal wajib memuat nama galat lewat namaGalat(...) — "
            "tanpa itu laporan hanya berbunyi 'sambungan menulis gagal' (isu #27)"
        )
    if "gagal.message" in kirim:
        galat.append(
            "sendInternal: jangan memakai `gagal.message ?: …` (pesan bawaan sering kosong)"
        )
    blok_tulis = blok_setelah(kirim, r"val masalah = runCatching")
    if not blok_tulis:
        galat.append("sendInternal: jalur tulis (`val masalah = runCatching`) tidak ditemukan")
    else:
        if "onKirim" in blok_tulis:
            galat.append(
                "sendInternal: onKirim tidak boleh dipanggil di dalam jalur tulis — "
                "galat UI akan memutus sambungan yang sehat"
            )
        if "w.write(" not in blok_tulis:
            galat.append("sendInternal: jalur tulis wajib memuat w.write(...)")
    if "writer = null" not in kirim:
        galat.append(
            "sendInternal: setelah tulis gagal, `writer` wajib dikosongkan supaya "
            "banner tidak lagi berbunyi 'siap dikirim'"
        )

if badan_fungsi(jejak, "sebabRingkas") is None:
    galat.append("JejakSambungan: fungsi sebabRingkas() tidak ditemukan")
if badan_fungsi(jejak, "sebabDari") is None:
    galat.append("JejakSambungan: fungsi sebabDari() tidak ditemukan")
badan_ringkas = badan_fungsi(jejak, "ringkasan")
if badan_ringkas is None:
    galat.append("JejakSambungan.ringkasan: fungsi tidak ditemukan")
elif "sebabRingkas()" not in badan_ringkas:
    galat.append(
        "JejakSambungan.ringkasan: wajib menyertakan sebab kegagalan (sebabRingkas()) "
        "agar laporan otomatis menyebut jenis galatnya"
    )

if galat:
    print("Pelaporan gagal kirim remote BELUM memadai:")
    for g in galat:
        print(" -", g)
    sys.exit(1)

print("Pelaporan gagal kirim remote OK: nama galat, sebab per jenis, dan status jujur.")
