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

### Iterasi 2 — penyempurnaan + Remote & Media (Tahap 5 & 6 inti)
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
4. **Ekspor/Impor acara** — cadangan satu acara (.json berisi acara + agenda + slide +
   pengaturan teks berjalan) melalui SAF; impor menjadi acara draft baru. Path media
   dikosongkan saat ekspor agar berkas portabel antar perangkat.
5. **Pencarian acara** di dashboard (nama/lokasi/penyelenggara).
6. **Pratinjau langsung teks berjalan** di tab Teks Berjalan.
7. **Pengalaman TV & player** — intent LEANBACK_LAUNCHER (APK sama terpasang di Android
   TV), counter "Slide n/total", filmstrip auto-scroll ke slide aktif, indikator alamat
   IP remote di layar operator.

| Grup fitur rancangan | Status | Catatan |
| --- | --- | --- |
| 1. Dashboard & manajemen acara | ✅ | + pencarian, ekspor/impor acara |
| 2. Manajemen susunan acara | ✅ | drag-and-drop, petugas, jam/durasi, status, hitung mundur |
| 3. Studio desain slide | 🚧 | editor terstruktur + gambar dari Media Library; editor objek multi-layer menyusul (Tahap 2 desain lanjutan) |
| 4. Template presentasi | ✅ | 12 bawaan + template pribadi |
| 5. Theme Studio | ✅ | 12 preset, terang/gelap, radius, kedalaman 3D |
| 6. Running text | ✅ | multi-pesan, jadwal, warna, kecepatan, posisi + pratinjau langsung |
| 7. Presentation engine | ✅ (dasar) | fullscreen, transisi, otomatis/manual, jam & Hijriah, agenda, layar hitam, layar darurat |
| 8. Remote control HP | ✅ (dasar) | via Wi-Fi lokal, pratinjau status, kontrol lengkap |
| 9. Dual device control | ✅ (dasar) | multi-operator, sinkron state, reconnect otomatis |
| 10. Media library | 🚧 | gambar (impor/pratinjau/hapus/pakai di slide); video/audio/font menyusul |
| 11. Pustaka konten Islami | 🚧 | 7 konten bawaan siap disisipkan; perluasan menyusul |
| 12. Multi scene & layout | ⏳ | Tahap 7 |
| 13. Countdown & jam | ✅ (dasar) | jam, tanggal, countdown; timer pemateri menyusul |
| 14. Output display | ✅ (dasar) | cast/HDMI USB-C via sistem + **launcher Android TV (leanback)** |
| 15. Pengaturan & keamanan | 🚧 | ekspor/impor acara ✅; backup penuh & izin operator menyusul |
| 16. Mode penggunaan | 🚧 | Basic searah penuh; Advanced/Professional menyusul |
| 17. Fitur tambahan | 🚧 | auto save, pratinjau live ✅; lainnya menyusul |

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
│   ├── local/        (Room: AppDatabase, Entities, Daos)
│   ├── repository/   (Repositori + EventOps + Backup ekspor/impor)
│   └── seed/         (12 template bawaan + pustaka konten Islami)
├── domain/           (PaletteSpec, TemplateApplier)
├── remote/           (RemoteProtocol, RemoteServer, RemoteClient)
├── util/             (waktu, Hijriah, media, jaringan lokal)
└── ui/
    ├── nav/          (Rute & NavHost)
    ├── theme/        (Theme Studio)
    ├── common/       (ReorderableList, Marquee, SlideCanvas, dialog warna, dsb.)
    ├── dashboard/    (dashboard acara + pencarian + impor)
    ├── editor/       (editor acara + editor slide + Media picker)
    ├── detail/       (detail acara: Agenda / Slide / Teks Berjalan + ekspor)
    ├── media/        (Media Library + picker)
    ├── player/       (mesin presentasi fullscreen + server remote)
    └── remote/       (layar Remote Control operator)
```

## Catatan Konten Islami

Pustaka bawaan hanya memuat teks yang sangat umum (Al-Qur'an, hadis sahih, doa harian,
shalawat) beserta sumbernya dan disimpan lokal. Saat menambah materi baru, perhatikan
sumber dan lisensi masing-masing.

## Rencana Iterasi Berikutnya

1. **Tahap 2–3** — Studio desain lanjutan (objek, lapisan, animasi, undo/redo, timeline),
   scene scheduler, dan transisi kaya.
2. **Tahap 4** — Uji menyeluruh di Android TV (D-pad) & output HDMI/wireless display.
3. **Tahap 6 lanjutan** — Media library penuh (video/audio/font, kategori & pencarian),
   perluasan pustaka konten Islami.
4. **Tahap 5 lanjutan** — Pairing kode sementara, izin operator, preview frame asli di remote.
5. **Tahap 8** — Backup/restore penuh, uji performa & rilis APK.
