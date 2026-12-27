#!/usr/bin/env bash
#
# Uji tampilan LANSKAP di HP sendiri (Iterasi 69–71).
#
# Kenapa tidak dijalankan di CI? Pada Iterasi 66 percobaan memutar layar emulator
# headless (lewat UiDevice.setOrientationLeft) membuat system_server macet dan
# tiga uji setelahnya tidak bisa membuka aplikasi. Karena itu pemutaran layar
# sengaja disisakan untuk HP sungguhan — skrip ini melakukannya dengan `adb`.
#
# Pemakaian:
#   bash tools/uji_lanskap.sh                          # potret apa adanya
#   bash tools/uji_lanskap.sh --posisi kiri            # navigasi kiri
#   bash tools/uji_lanskap.sh --posisi bawah           # kapsul bawah
#   bash tools/uji_lanskap.sh --posisi kanan --tersembunyi
#   bash tools/uji_lanskap.sh --panel tutup --posisi kiri
#   bash tools/uji_lanskap.sh --posisi bawah --folder /tmp/uji
#
# Opsi:
#   --posisi kanan|kiri|bawah   Menulis preferensi navigasi sebelum aplikasi dibuka.
#   --tersembunyi               Menyembunyikan dock (menyisakan pegangan kecil).
#   --panel buka|tutup          Membuka/menutup keempat panel pendamping
#                               (Beranda, Studio, Media, Remote).
#   --folder <dir>              Folder hasil tangkapan (bawaan: ./tangkapan-lanskap).
#
# Penulisan preferensi memakai `run-as`, jadi hanya bekerja pada build **debug**
# (atau build rilis yang ditandai debuggable). Bila gagal, skrip tetap berjalan
# dan hanya memotret tampilan apa adanya.
#
# Yang diperiksa manual dari tangkapan layar:
#   - rel navigasi di samping kanan/kiri (78 dp) tidak menutupi isi kartu;
#   - pilihan navigasi "Bawah" TIDAK memakai kapsul di lanskap (tinggi layar
#     terbatas), melainkan rel samping;
#   - dua panel (daftar di kiri, rincian di kanan) tetap terbaca tanpa menggulir.

set -euo pipefail

PAKET="com.tanwir.studio"
FOLDER="tangkapan-lanskap"
POSISI=""
TERSEMBUNYI=0
PANEL=""

while [ $# -gt 0 ]; do
  case "$1" in
    --posisi)
      POSISI="$(echo "${2:-}" | tr '[:lower:]' '[:upper:]')"
      case "$POSISI" in
        KANAN|KIRI|BAWAH) ;;
        *) echo "--posisi harus kanan, kiri, atau bawah." >&2; exit 2 ;;
      esac
      shift 2
      ;;
    --tersembunyi) TERSEMBUNYI=1; shift ;;
    --panel)
      PANEL="$(echo "${2:-}" | tr '[:upper:]' '[:lower:]')"
      case "$PANEL" in
        buka|tutup) ;;
        *) echo "--panel harus buka atau tutup." >&2; exit 2 ;;
      esac
      shift 2
      ;;
    --folder) FOLDER="${2:-}"; shift 2 ;;
    -h|--help) sed -n '2,40p' "$0"; exit 0 ;;
    *) FOLDER="$1"; shift ;;
  esac
done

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

tulis_prefs_nav() {
  local posisi="$1" terbuka="$2"
  local sementara
  sementara="$(mktemp)"
  {
    echo "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>"
    echo "<map>"
    echo "    <string name=\"posisi\">$posisi</string>"
    echo "    <boolean name=\"terbuka\" value=\"$terbuka\" />"
    echo "</map>"
  } > "$sementara"

  adb shell am force-stop "$PAKET" >/dev/null 2>&1 || true
  adb push "$sementara" /data/local/tmp/tanwir_nav_dock.xml >/dev/null 2>&1 || {
    echo "  ! gagal menyalin preferensi (build rilis?). Dilewati."
    rm -f "$sementara"
    return 0
  }
  if adb shell run-as "$PAKET" sh -c \
      "mkdir -p shared_prefs && cp /data/local/tmp/tanwir_nav_dock.xml shared_prefs/tanwir_nav_dock.xml" \
      >/dev/null 2>&1; then
    echo "  preferensi navigasi ditulis: posisi=$posisi, dock terbuka=$terbuka"
  else
    echo "  ! run-as gagal (build rilis?). Preferensi tidak diubah."
  fi
  adb shell rm -f /data/local/tmp/tanwir_nav_dock.xml >/dev/null 2>&1 || true
  rm -f "$sementara"
}

tulis_prefs_panel() {
  local nilai="$1"
  local sementara
  sementara="$(mktemp)"
  {
    echo "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>"
    echo "<map>"
    for kunci in beranda_ringkas studio_daftar media_detail remote_kanan; do
      echo "    <boolean name=\"$kunci\" value=\"$nilai\" />"
    done
    echo "</map>"
  } > "$sementara"

  adb shell am force-stop "$PAKET" >/dev/null 2>&1 || true
  adb push "$sementara" /data/local/tmp/tanwir_panel.xml >/dev/null 2>&1 || {
    echo "  ! gagal menyalin preferensi panel (build rilis?). Dilewati."
    rm -f "$sementara"
    return 0
  }
  if adb shell run-as "$PAKET" sh -c \
      "mkdir -p shared_prefs && cp /data/local/tmp/tanwir_panel.xml shared_prefs/tanwir_panel.xml" \
      >/dev/null 2>&1; then
    echo "  preferensi panel ditulis: semua panel = $nilai"
  else
    echo "  ! run-as gagal (build rilis?). Preferensi panel tidak diubah."
  fi
  adb shell rm -f /data/local/tmp/tanwir_panel.xml >/dev/null 2>&1 || true
  rm -f "$sementara"
}

bukaLagi() {
  adb shell monkey -p "$PAKET" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1 || true
  sleep 4
}

if [ -n "$POSISI" ]; then
  echo "0/6 Menyiapkan posisi navigasi $POSISI…"
  tulis_prefs_nav "$POSISI" "$([ "$TERSEMBUNYI" -eq 1 ] && echo false || echo true)"
fi

if [ -n "$PANEL" ]; then
  echo "0/6 Menyiapkan panel pendamping ($PANEL)…"
  tulis_prefs_panel "$([ "$PANEL" = "tutup" ] && echo false || echo true)"
fi

echo "1/6 Membuka $PAKET…"
bukaLagi

echo "2/6 Mematikan rotasi otomatis lalu memutar ke lanskap…"
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 1
sleep 4
ambil "01-lanskap-beranda"

echo "3/6 Beranda dengan panel ringkasan…"
ambil "02-lanskap-ringkasan"

echo "4/6 Studio (dua panel)…"
echo "   Ketuk tab Studio sendiri di HP, lalu tekan Enter."
read -r -p "   Tekan Enter untuk mengambil tangkapan Studio… " _
ambil "03-lanskap-studio"

if [ -n "$PANEL" ] && [ "$PANEL" = "tutup" ]; then
  echo "5/6 Lanskap dengan panel pendamping tertutup…"
  ambil "04-lanskap-panel-tertutup"
elif [ -n "$POSISI" ] && [ "$TERSEMBUNYI" -eq 1 ]; then
  echo "5/6 Pegangan navigasi yang tersembunyi di lanskap…"
  ambil "04-lanskap-pegangan"
else
  echo "5/6 Dilewati (tidak memakai --tersembunyi)."
fi

echo "6/6 Kembali ke tegak…"
adb shell settings put system user_rotation 0
sleep 3
ambil "05-tegak-kembali"

echo "Selesai. Periksa berkas di $FOLDER/."
