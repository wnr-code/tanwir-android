#!/usr/bin/env bash
#
# Uji tampilan LANSKAP di HP sendiri (Iterasi 69).
#
# Kenapa tidak dijalankan di CI? Pada Iterasi 66 percobaan memutar layar emulator
# headless (lewat UiDevice.setOrientationLeft) membuat system_server macet dan
# tiga uji setelahnya tidak bisa membuka aplikasi. Karena itu pemutaran layar
# sengaja disisakan untuk HP sungguhan — skrip ini melakukannya dengan `adb`.
#
# Pemakaian:
#   1. Pasang aplikasi (debug atau rilis) dan sambungkan HP dengan USB debugging.
#   2. bash tools/uji_lanskap.sh
#   3. Buka berkas PNG yang dihasilkan (folder ./tangkapan-lanskap).
#   4. Skrip mengembalikan HP ke posisi tegak & rotasi otomatis seperti semula.
#
# Yang diperiksa manual dari tangkapan layar:
#   - rel navigasi di samping kanan/kiri (78 dp) tidak menutupi isi kartu;
#   - pilihan navigasi "Bawah" TIDAK memakai kapsul di lanskap (tinggi layar
#     terbatas), melainkan rel samping;
#   - dua panel (daftar di kiri, rincian di kanan) tetap terbaca tanpa menggulir.

set -euo pipefail

PAKET="com.tanwir.studio"
FOLDER="${1:-tangkapan-lanskap}"

if ! command -v adb >/dev/null 2>&1; then
  echo "adb tidak ditemukan. Pasang Android Platform Tools lebih dulu." >&2
  exit 1
fi

if [ -z "$(adb devices | sed -n '2p')" ]; then
  echo "Tidak ada HP terdeteksi. Aktifkan USB debugging lalu setujui dialognya." >&2
  exit 1
fi

mkdir -p "$FOLDER"

sebelum_rotasi="$(adb shell settings get system accelerometer_rotation | tr -d '\r')"
sebelum_user="$(adb shell settings get system user_rotation | tr -d '\r')"

kembalikan() {
  adb shell settings put system user_rotation "$sebelum_user" >/dev/null 2>&1 || true
  adb shell settings put system accelerometer_rotation "$sebelum_rotasi" >/dev/null 2>&1 || true
  echo "Rotasi dikembalikan (accelerometer_rotation=$sebelum_rotasi, user_rotation=$sebelum_user)."
}
trap kembalikan EXIT

ambil() {
  local nama="$1"
  adb exec-out screencap -p > "$FOLDER/$nama.png"
  echo "  tersimpan: $FOLDER/$nama.png"
}

echo "1/5 Membuka $PAKET…"
adb shell monkey -p "$PAKET" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
sleep 3

echo "2/5 Mematikan rotasi otomatis lalu memutar ke lanskap…"
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
sleep 4
ambil "01-lanskap-beranda"

echo "3/5 Beranda dengan panel ringkasan…"
ambil "02-lanskap-ringkasan"

echo "4/5 Studio (dua panel)…"
echo "   Ketuk tab Studio sendiri di HP, lalu tekan Enter."
read -r -p "   Tekan Enter untuk mengambil tangkapan Studio… " _
ambil "03-lanskap-studio"

echo "5/5 Kembali ke tegak…"
adb shell settings put system user_rotation 0
sleep 3
ambil "04-tegak-kembali"

echo "Selesai. Periksa berkas di $FOLDER/."
