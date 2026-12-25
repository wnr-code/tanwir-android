# Majelis Display — Offline Event Presentation Studio

Aplikasi presentasi digital untuk pengajian, majelis taklim, tabligh akbar, Isra Mikraj,
Maulid Nabi, haul, pernikahan, seminar, dan kegiatan pesantren. Konsep utamanya:
**membuat, mengatur, dan menampilkan materi acara melalui HP ke TV atau proyektor,
dengan pengoperasian sepenuhnya offline.**

Repositori ini adalah implementasi Android (Kotlin + Jetpack Compose) dari rancangan
produk "Majelis Display", dibangun bertahap sesuai prioritas pembangunan.

---

## Status Implementasi (Iterasi 1 — Tahap 1 + inti tayang)

| Grup fitur rancangan | Status | Catatan |
| --- | --- | --- |
| 1. Dashboard & manajemen acara | ✅ | Buat/edit/hapus/duplikat, draft, arsip, buka acara terakhir, nama/tanggal/lokasi/penyelenggara, logo |
| 2. Manajemen susunan acara | ✅ | Drag-and-drop (tekan lama) + tombol naik/turun, petugas, jam mulai & durasi, status (berlangsung/selesai/dilewati), penanda berikutnya, hitung mundur |
| 3. Studio desain slide | 🚧 | Editor slide terstruktur (judul/teks/arab/lati/terjemahan/kutipan/gambar), warna, ukuran font, pratinjau; editor objek multi-layer menyusul di Tahap 2 |
| 4. Template presentasi | ✅ | 12 template bawaan + template pribadi buatan pengguna (simpan dari acara) |
| 5. Theme Studio | ✅ | 12 preset tema, mode terang/gelap/sistem, radius sudut, kedalaman tombol 3D |
| 6. Running text | ✅ | Multi-pesan, posisi atas/bawah, kecepatan, ukuran, warna, transparansi, jeda, jadwal jam tayang, toggle langsung |
| 7. Presentation engine | ✅ (dasar) | Fullscreen, prev/next, pilih slide (filmstrip), transisi, mode otomatis/manual, durasi per slide, jam digital, tanggal Hijriah & Masehi, hitung mundur, chip agenda aktif, layar hitam, layar darurat |
| 8. Remote control HP | ⏳ | Tahap 5 |
| 9. Dual device control | ⏳ | Tahap 5 |
| 10. Media library | 🚧 | Logo & gambar disimpan internal; perpustakaan penuh menyusul |
| 11. Pustaka konten Islami | 🚧 | 7 konten bawaan (ayat, doa, shalawat, hadis, Asmaul Husna) siap disisipkan sebagai slide |
| 12. Multi scene & layout | ⏳ | Tahap 7 |
| 13. Countdown & jam | ✅ (dasar) | Jam digital, tanggal, countdown acara; timer pemateri/stopwatch menyusul |
| 14. Output display | ✅ (dasar) | Cast/USB-C HDMI via sistem Android & layar fullscreen; APK Android TV khusus di Tahap 4 |
| 15. Pengaturan & keamanan | ⏳ | Backup/restore, ekspor-impor menyusul |
| 16. Mode penggunaan | 🚧 | Basic (template + isi teks) sudah searah; Advanced/Professional menyusul |
| 17. Fitur tambahan | 🚧 | Auto save (editor slide/teks berjalan), pratinjau live; lainnya menyusul |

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
- Tidak ada izin khusus dan tidak ada koneksi internet yang dibutuhkan aplikasi.

## Arsitektur

- **UI**: Jetpack Compose (Material 3), satu `MainActivity`, navigasi compose.
- **Data**: Room (offline-first). Seluruh perubahan tersimpan lokal — auto save.
- **DI**: wadah dependensi sederhana (`AppContainer`) tanpa library eksternal.
- **Tema**: `MajelisTheme` membaca pengaturan (preset, dark mode, radius, depth).
- **Renderer slide**: `SlideCanvas` dipakai bersama oleh editor (pratinjau) dan
  layar presentasi agar tampilan selalu konsisten.

```
app/src/main/java/com/tanwir/majelisdisplay/
├── MainActivity.kt / MajelisDisplayApp.kt
├── di/AppContainer.kt
├── data/
│   ├── local/        (Room: AppDatabase, Entities, Daos)
│   ├── repository/   (Event, Agenda, Slide, RunningText, Template, Settings, EventOps)
│   └── seed/         (12 template bawaan + pustaka konten Islami)
├── domain/           (PaletteSpec, TemplateApplier, konversi warna)
├── util/             (waktu, Hijriah, penyimpanan media)
└── ui/
    ├── nav/          (Rute & NavHost)
    ├── theme/        (Theme Studio, preset, tactile 3D)
    ├── common/       (ReorderableList, Marquee, SlideCanvas, dialog warna, dsb.)
    ├── dashboard/    (dashboard acara)
    ├── editor/       (editor acara + editor slide)
    ├── detail/       (detail acara: tab Agenda / Slide / Teks Berjalan)
    └── player/       (mesin presentasi fullscreen)
```

## Catatan Konten Islami

Pustaka bawaan hanya memuat teks yang sangat umum (Al-Qur'an, hadis sahih, doa harian,
shalawat) beserta sumbernya dan disimpan lokal. Saat menambah materi baru, perhatikan
sumber dan lisensi masing-masing.

## Rencana Iterasi Berikutnya

1. **Tahap 2** — Studio desain lanjutan (objek, lapisan, animasi, undo/redo) dan penajaman Theme Studio.
2. **Tahap 3** — Penyempurnaan engine (scene, scheduler, transisi kaya).
3. **Tahap 4** — Dukungan Android TV (leanback) & uji output HDMI/wireless display.
4. **Tahap 5** — Remote control antar perangkat + dual device (pairing kode sementara).
5. **Tahap 6** — Media library lengkap & perluasan pustaka konten Islami.
6. **Tahap 7–8** — Fitur profesional, backup/restore, uji performa & rilis.
