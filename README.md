# Majelis Display — Offline Event Presentation Studio

Aplikasi presentasi digital untuk pengajian, majelis taklim, tabligh akbar, Isra Mikraj,
Maulid Nabi, haul, pernikahan, seminar, dan kegiatan pesantren. Konsep utamanya:
**membuat, mengatur, dan menampilkan materi acara melalui HP ke TV atau proyektor,
dengan pengoperasian sepenuhnya offline.**

Repositori ini adalah implementasi Android (Kotlin + Jetpack Compose) dari rancangan
produk "Majelis Display", dibangun bertahap sesuai prioritas pembangunan.

---

## Status Implementasi

### Iterasi 1 — Tahap 1 + inti tayang
Dashboard & manajemen acara, susunan acara (drag-and-drop), 12 template bawaan +
template pribadi, Theme Studio (12 preset), running text lengkap, presentation engine
(fullscreen, jam Hijriah/Masehi, agenda aktif, layar hitam, layar darurat), editor
slide terstruktur, pustaka konten Islami.

### Iterasi 2 — Remote & Media (Tahap 5 & 6 inti)
1. **Remote Control HP (Tahap 5)** — HP operator mengendalikan presentasi lewat Wi-Fi
   lokal/hotspot: next/prev, pilih slide, mode otomatis (play/pause), teks berjalan
   tampil/sembunyi, layar hitam, layar darurat, slide pembuka, volume media perangkat
   layar, keluar presentasi — semuanya dengan **pratinjau status TV** dan **status koneksi**.
2. **Dual Device Control (Tahap 5)** — server kendali berjalan di perangkat presentasi
   (port 57823); **beberapa HP operator dapat terhubung bersamaan**, status slide
   tersinkron ke semua operator, klien **reconnect otomatis**, dan perintah lama tidak
   menimpa kondisi terbaru (state selalu dikirim ulang dari sumber).
3. **Media Library (Tahap 6)** — impor gambar/logo dari penyimpanan HP (multi-pilih),
   pratinjau, hapus, dan pilih langsung ke slide dari editor ("Dari Media Library").
4. **Ekspor/Impor acara** — cadangan satu acara (.json) melalui SAF; impor menjadi
   acara draft baru. Path media dikosongkan saat ekspor agar berkas portabel.
5. **Pencarian acara** di dashboard (nama/lokasi/penyelenggara).
6. **Pratinjau langsung teks berjalan** di tab Teks Berjalan.
7. **Pengalaman TV & player** — intent LEANBACK_LAUNCHER (APK sama terpasang di Android
   TV), counter "Slide n/total", filmstrip auto-scroll ke slide aktif, indikator alamat
   IP remote di layar operator.

### Iterasi 3 — Studio Objek Bebas + Pengaturan & Keamanan (Tahap 2 + 15)
1. **Studio Objek Bebas (Tahap 2)** — tata letak slide baru `Objek Bebas`: teks & gambar
   sebagai objek yang bisa **digeser langsung di kanvas**, dipilih, diatur posisi/lebar/
   tinggi/**rotasi/opasitas/ukuran font/warna/perataan**, **lapisan (z-index)** naik-turun,
   **kunci objek**, duplikat, hapus, **undo/redo penuh** (protokol gestur: satu langkah
   per seretan/slider), **panduan Safe Area** agar teks tidak terpotong TV, auto-save.
   Posisi & ukuran **dinormalisasi 0..1** sehingga konsisten di HD/Full HD/4K.
   Renderer `SlideCanvas` merender objek untuk editor maupun layar presentasi.
2. **Pengaturan & Keamanan (Tahap 15)** — layar Pengaturan: **backup & restore seluruh
   aplikasi** (semua acara + template pribadi + pengaturan, satu berkas JSON via SAF),
   mode terang/gelap, pintasan Theme Studio, **statistik penyimpanan** (jumlah acara/
   slide/agenda/media & ukuran), reset tema, dan kartu Tentang.
3. **Migrasi basis data aman** — kolom `objectsJson` ditambah lewat `Migration(1,2)`
   (data pengguna tidak hilang saat pembaruan).
4. **Pustaka konten Islami diperluas** — +7 konten bawaan (doa ilmu bermanfaat, doa
   orang tua, shalawat umum, QS Al-Hujurat 10, QS Al-Baqarah 152, hadis menuntut ilmu,
   hadis jalan ilmu menuju surga) dengan sumber; penanaman cerdas (hanya konten baru).
5. **Dashboard** — menu atas dirapikan: ikon Theme/Media/Remote + menu titik tiga
   (Impor acara, Pengaturan).

### Iterasi 4 — Keamanan remote, Timer, D-pad TV, Transisi, Media Library penuh
1. **Keamanan Remote (pairing kode sementara)** — perangkat layar menampilkan **kode
   pairing 6 digit** yang diacak setiap sesi di HUD operator. HP operator wajib memasukkan
   kode tersebut; **perintah dari klien tanpa kode yang cocok diabaikan server** (state juga
   tidak dikirim). Kode dikirim ulang otomatis setiap kali klien reconnect — operator tidak
   perlu memasang ulang saat Wi-Fi kredup.
2. **Timer pemateri / sesi (Tahap 13)** — overlay besar `mm:ss` di layar TV (ikon timer di
   HUD), mulai/jeda/reset, dan kendali penuh dari remote (Mulai/Jeda, Reset, Tampil/Sembunyi).
3. **Dukungan D-pad Android TV (Tahap 4)** — di layar presentasi: **kanan = slide berikutnya,
   kiri = sebelumnya, tengah/enter = tampil/sembunyikan kontrol, atas/bawah = filmstrip**.
4. **Transisi antar-slide** — tiap slide dapat memilih transisi **Lebur (fade) / Geser /
   Zoom / Tanpa animasi** di editor slide; dijalankan oleh presentation engine.
5. **Media Library penuh (Tahap 6)** — metadata media dipindah ke basis data (migrasi v2→v3):
   **kategori** (Foto/Logo/Background/Ornamen — dipilih saat impor, tebakan otomatis dari
   nama berkas), **pencarian nama**, filter chip, dan pemindahan otomatis berkas lama ke
   kategori yang sesuai. Picker di editor slide & studio objek ikut mendapat pencarian.

| Grup fitur rancangan | Status | Catatan |
| --- | --- | --- |
| 1. Dashboard & manajemen acara | ✅ | + pencarian, ekspor/impor acara |
| 2. Manajemen susunan acara | ✅ | drag-and-drop, petugas, jam/durasi, status, hitung mundur |
| 3. Studio desain slide | ✅ (dasar) | editor terstruktur + **studio objek bebas (geser/rotasi/lapisan/undo-redo/safe area)** |
| 4. Template presentasi | ✅ | 12 bawaan + template pribadi |
| 5. Theme Studio | ✅ | 12 preset, terang/gelap, radius, kedalaman 3D |
| 6. Running text | ✅ | multi-pesan, jadwal, warna, kecepatan, posisi + pratinjau langsung |
| 7. Presentation engine | ✅ (dasar) | fullscreen, **transisi per slide**, otomatis/manual, jam & Hijriah, agenda, layar hitam, layar darurat |
| 8. Remote control HP | ✅ | Wi-Fi lokal + **pairing kode 6 digit**, pratinjau status, kontrol lengkap + timer |
| 9. Dual device control | ✅ (dasar) | multi-operator, sinkron state, reconnect otomatis, izin via kode |
| 10. Media library | ✅ (dasar) | gambar dengan **kategori & pencarian**, impor/pratinjau/hapus/pakai; video/audio/font menyusul |
| 11. Pustaka konten Islami | 🚧 | 14 konten bawaan siap disisipkan; perluasan menyusul |
| 12. Multi scene & layout | ⏳ | Tahap 7 |
| 13. Countdown & jam | ✅ (dasar) | jam, tanggal, countdown, **timer pemateri** |
| 14. Output display | ✅ (dasar) | cast/HDMI USB-C + launcher Android TV + **navigasi D-pad** |
| 15. Pengaturan & keamanan | ✅ (dasar) | backup/restore penuh, statistik, reset, ekspor/impor acara |
| 16. Mode penggunaan | 🚧 | Basic searah; Advanced (warna/font/posisi objek) hadir via Studio Objek; Professional menyusul |
| 17. Fitur tambahan | 🚧 | auto save ✅, undo/redo ✅, safe area ✅, live preview ✅; lainnya menyusul |

Legenda: ✅ selesai · 🚧 sebagian · ⏳ belum (menyusul sesuai tahap)

---

## Cara Build

Persyaratan: **Android Studio Ladybug (atau lebih baru)** dengan **JDK 17** (bundled JBR).

```bash
# Buka di Android Studio (File > Open), atau via terminal:
./gradlew assembleDebug
```

Hasil APK: `app/build/outputs/apk/debug/app-debug.apk`.

- `minSdk` 26 (Android 8.0+), `targetSdk`/`compileSdk` 35.
- Wrapper Gradle 8.10.2 + AGP 8.7.3 + Kotlin 2.0.21 (KSP untuk Room).
- Izin `INTERNET` hanya dipakai untuk **Remote Control via Wi-Fi lokal (socket LAN)**;
  tidak ada data aplikasi yang dikirim ke internet. Fitur inti tetap 100% offline.

## Cara Pakai Remote Control (Dual Device)

1. Di perangkat layar (HP disambung TV / Android TV / tablet): buka acara → **Mulai
   Presentasi**. Saat kontrol terlihat, ada baris `Remote: 192.168.x.x port 57823`
   (ikon remote di bar kedua untuk menyalakan/mematikan).
2. Pastikan kedua perangkat berada di **jaringan Wi-Fi yang sama** (atau HP layar
   membuat hotspot).
3. Di HP operator: Dashboard → ikon **Remote Control** → isi IP dari langkah 1 →
   **Sambungkan**. Status berubah "Terhubung" dan pratinjau slide muncul.
4. HP kedua bisa menyambung ke IP yang sama secara bersamaan (operator tambahan).

## Arsitektur

- **UI**: Jetpack Compose (Material 3), satu `MainActivity`, navigasi compose.
- **Data**: Room (offline-first), auto-save di editor.
- **DI**: wadah dependensi sederhana (`AppContainer`).
- **Remote**: socket TCP sederhana dengan JSON per baris (`remote/RemoteProtocol.kt`),
  server multi-klien di perangkat layar, klien auto-reconnect di HP operator.
- **Renderer slide**: `SlideCanvas` dipakai bersama editor & layar presentasi.

```
app/src/main/java/com/tanwir/majelisdisplay/
├── MainActivity.kt / MajelisDisplayApp.kt
├── di/AppContainer.kt
├── data/
│   ├── local/        (Room: AppDatabase v2 + Migration, Entities, Daos)
│   ├── repository/   (Repositori + EventOps + Backup: acara & aplikasi penuh)
│   └── seed/         (12 template bawaan + pustaka konten Islami)
├── domain/           (PaletteSpec, TemplateApplier, SlideObject/ObjectCodec)
├── remote/           (RemoteProtocol, RemoteServer, RemoteClient)
├── util/             (waktu, Hijriah, media, jaringan lokal)
└── ui/
    ├── nav/          (Rute & NavHost)
    ├── theme/        (Theme Studio)
    ├── common/       (ReorderableList, Marquee, SlideCanvas + ObjectsLayer, dialog warna)
    ├── dashboard/    (dashboard acara + pencarian + impor)
    ├── editor/       (editor acara, editor slide, Studio Objek Bebas, Media picker)
    ├── detail/       (detail acara: Agenda / Slide / Teks Berjalan + ekspor)
    ├── media/        (Media Library + picker)
    ├── player/       (mesin presentasi fullscreen + server remote)
    ├── remote/       (layar Remote Control operator)
    └── settings/     (Pengaturan: backup penuh, statistik, reset)
```

## Catatan Konten Islami

Pustaka bawaan hanya memuat teks yang sangat umum (Al-Qur'an, hadis sahih, doa harian,
shalawat) beserta sumbernya dan disimpan lokal. Saat menambah materi baru, perhatikan
sumber dan lisensi masing-masing.

## Rencana Iterasi Berikutnya

1. **Tahap 2–3 lanjutan** — Timeline animasi objek, pengelompokan objek, scene scheduler,
   dan transisi antar scene yang kaya.
2. **Tahap 4** — Uji menyeluruh di Android TV (navigasi D-pad) & output HDMI/wireless display.
3. **Tahap 6 lanjutan** — Media library penuh (video/audio/font, kategori & pencarian),
   perluasan pustaka konten Islami.
4. **Tahap 5 lanjutan** — Pairing kode sementara, izin operator, preview frame asli di remote.
5. **Tahap 8** — Uji performa & rilis APK (signing release).
