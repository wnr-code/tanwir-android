# Tanwir Studio — تنوير

<p align="center">
  <img src="brand/logo_framed.png" alt="Logo Tanwir Studio" width="280">
</p>

> **Satu Studio, Semua Tampilan.**

| | |
|---|---|
| **Nama brand** | Tanwir Studio |
| **Arab** | تنوير |
| **Arti** | Pencerahan atau penerangan |
| **Kategori** | Presentation & Multimedia Studio |
| **Tagline** | Satu Studio, Semua Tampilan. |
| **Paket Android** | `com.tanwir.studio` (Iterasi 59 — sebelumnya `com.tanwir.majelisdisplay`) |

Aplikasi presentasi digital untuk pengajian, majelis taklim, tabligh akbar, Isra Mikraj,
Maulid Nabi, haul, pernikahan, seminar, dan kegiatan pesantren. Konsep utamanya:
**membuat, mengatur, dan menampilkan materi acara melalui HP ke TV atau proyektor,
dengan pengoperasian sepenuhnya offline.**

Repositori ini adalah implementasi Android (Kotlin + Jetpack Compose) dari rancangan
produk **Tanwir Studio**, dibangun bertahap sesuai prioritas pembangunan.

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

### Iterasi 5 — QR Pairing, Auto-Discovery, External Display, Video/Audio, Grouping & Timeline, Scene Scheduler, Brand Kit
1. **QR Pairing (P1)** — ikon QR di layar presentasi menampilkan kode QR berisi
   `ip + port + kode pairing` sesi berjalan; HP operator cukup **memindai QR** dari layar
   Remote ("Pindai QR") — tanpa mengetik IP maupun kode.
2. **Auto Device Discovery (P1)** — perangkat layar mengumumkan dirinya via **broadcast UDP**
   (port 57824); tombol "Cari Otomatis" di Remote menampilkan daftar perangkat di jaringan
   lokal untuk diketuk. Kode pairing **tidak** ikut disebarkan — kendali tetap aman.
3. **External Display API (P1)** — saat TV HDMI/wireless display dicolok ke HP, presentasi
   otomatis tampil di **layar kedua** (slide, jam, agenda, teks berjalan, brand) sementara
   layar HP menjadi **konsol operator**. TV dicolok/dilepas terdeteksi langsung (DisplayListener).
4. **Android TV D-pad (P1)** — lengkap sejak iterasi 4 (kanan/kiri/tengah/atas/bawah).
5. **Video & Audio Player (P1)** — slide dapat memuat **video** (autoplay, fullscreen, loop
   opsional) dan **audio** (chip indikator) via ExoPlayer/Media3. Impor video/audio lewat
   Media Library ("Impor Media → Video & audio"), picker khusus di editor slide.
6. **Multi-layer: grouping objek (P2)** — mode "Pilih banyak", **Grupkan/Bongkar grup**;
   objek satu grup digeser bersama.
7. **Timeline animasi objek (P2)** — tiap objek punya **animasi masuk** (Lebur / Dari kiri /
   Dari bawah / Zoom) dengan **tunda & durasi** yang bisa diatur; dijalankan saat slide tampil.
8. **Scene Scheduler (P2)** — agenda dapat **ditautkan ke slide**; saat agenda dimulai,
   slide tertaut otomatis tampil (mode "Ikuti agenda" di HUD, bisa dimatikan).
9. **Brand Kit (P2)** — nama, tagline, logo, dan warna aksen organisasi tersimpan di
   Pengaturan; tampil sebagai **chip identitas di layar presentasi** (bisa dimatikan) dan
   **mengisi acara baru secara otomatis** (penyelenggara + logo).
10. **Tahap 1 — Keamanan & keselamatan data**: pairing kode 6 digit + nama operator di TV,
    backup lengkap, dan **restore atomik** (`RoomDatabase.withTransaction` — gagal di tengah
    proses tidak merusak data), migrasi database berlapis (v1→v4).
11. **Tahap 2 — Stabilitas**: pemulihan sesi (posisi slide tersimpan & dipulihkan saat
    aplikasi tertutup/rotasi), layar tetap menyala, reconnect otomatis, status operator.
12. **Tahap 3 — Media profesional**: video/audio/font Arab TTF, **validasi berkas**
    (jenis MIME gambar/video/audio/font, batas 300 MB), kategori & pencarian media.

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
| 8. Remote control HP | ✅ | Wi-Fi lokal + **QR pairing & auto-discovery**, pratinjau status, kontrol lengkap + timer |
| 9. Dual device control | ✅ (dasar) | multi-operator + nama operator di TV, sinkron state, reconnect otomatis, izin via kode |
| 10. Media library | ✅ (dasar) | **gambar + video + audio + font Arab**, kategori & pencarian, validasi berkas |
| 11. Pustaka konten Islami | 🚧 | 14 konten bawaan siap disisipkan; perluasan menyusul |
| 12. Multi scene & layout | 🚧 | **scene scheduler (agenda→slide, ikuti otomatis)** ✅; multi-scene penuh menyusul |
| 13. Countdown & jam | ✅ (dasar) | jam, tanggal, countdown, **timer pemateri** |
| 14. Output display | ✅ (dasar) | cast/HDMI USB-C + launcher Android TV + **navigasi D-pad** |
| 15. Pengaturan & keamanan | ✅ (dasar) | backup/restore penuh + **atomik** (**ZIP JSON+media**), statistik, reset, ekspor/impor acara, **Brand Kit** |
| 16. Mode penggunaan | 🚧 | Basic searah; Advanced/Professional via Studio Objek (**grouping + keyframe visual** ✅) |
| 17. Fitur tambahan | 🚧 | auto save ✅, undo/redo ✅, safe area ✅, live preview ✅, pemulihan sesi ✅, **crash log ✅** |

Legenda: ✅ selesai · 🚧 sebagian · ⏳ belum (menyusul sesuai tahap)

---

## Cara Build

Persyaratan: **Android Studio Rabbit (2026.2.x) atau lebih baru** dengan **JDK 27** (dipakai CI
sejak Iterasi 75) — JDK 17 masih menjadi batas bawah yang diterima AGP. Rincian pasangan versi ada di subbagian
**Rantai versi build** di bawah ini.

```bash
# Buka di Android Studio (File > Open), atau via terminal:
./gradlew assembleDebug
```

Hasil APK: `app/build/outputs/apk/debug/app-debug.apk`.

- `minSdk` 26 (Android 8.0+), `targetSdk`/`compileSdk` 36.
- Wrapper **Gradle 9.9.4** + **AGP 9.5.3** + **built-in Kotlin (KGP 2.2.10)** + **KSP 2.3.4** + Room 2.7.1.
- Plugin `org.jetbrains.kotlin.android` **tidak dipakai lagi** (AGP 9 mengompilasi Kotlin sendiri);
  plugin `kotlin.plugin.compose` dan `kotlin.plugin.serialization` tetap ada dan versinya = KGP.
- Izin `INTERNET` hanya dipakai untuk **Remote Control via Wi-Fi lokal (socket LAN)**;
  tidak ada data aplikasi yang dikirim ke internet. Fitur inti tetap 100% offline.

### Rantai versi build (JDK ↔ Gradle ↔ AGP)

Naikkan JDK **dan** Gradle **dan** AGP bersamaan, atau tidak sama sekali — ketiganya
saling mengunci:

| JDK | Status rilis | Gradle minimal untuk menjalankan | Dipakai proyek ini? |
|---|---|---|---|
| 17 | LTS lama | 7.3 | diterima AGP sebagai batas bawah |
| 21 | LTS | 8.5 | — |
| 23 | non-LTS | 8.10 | — |
| 24 | non-LTS | 9.0 | — |
| 25 | LTS | 9.1 | masih didukung (cadangan bila JDK 27 bermasalah) |
| **27** | non-LTS | 9.8 | **ya — dipakai seluruh CI sejak Iterasi 75 (Gradle 9.9.4)** |

Status proyek (JDK dinaikkan di Iterasi 75): **JDK 27 + Gradle 9.9.4 + AGP 9.5.3 + built-in Kotlin (KGP 2.2.10)
+ KSP 2.3.4**. AGP 9.5.x mewajibkan Gradle **9.6.0+** dan mendukung **API 37** serta JDK 17–25.

**Kenapa CI tidak memakai `java-version: 'latest'`?** Alias itu ada di
`actions/setup-java@v6` dan akan menarik JDK stabil terbaru (kini JDK 27). JDK 27 hanya
bisa menjalankan Gradle 9.9.4, dan sejak Iterasi 75 seluruh CI memang memakai JDK 27 — supaya
tidak ada yang bergeser sendiri di luar kendali, versi JDK **dipatok** (`java-version: "27"`) dan dicetak ke log build
(langkah "Catat versi JDK, Gradle & AGP") agar mudah diaudit.

**Penjaga otomatis**: `tools/check_build_chain.py` membaca wrapper, `libs.versions.toml`, dan
`java -version`, lalu menggagalkan build dengan pesan yang bisa ditindaklanjuti bila kombinasinya
tidak aman — jadi kesalahan seperti "JDK 27 di atas Gradle 8.10" tidak lolos diam-diam.

**Sudah dilakukan (Iterasi 43)**: AGP 8.7.3 → **9.5.3**, Gradle 8.10.2 → **9.6.0**,
JDK 21 → **25**, Kotlin 2.0.21 → **KGP 2.2.10 bawaan AGP**, KSP 2.0.21-1.0.28 → **2.3.4**,
Room 2.6.1 → **2.7.1**, `compileSdk`/`targetSdk` 35 → **36**.

**Catatan versi ke depan**: Gradle di **9.9.4** (Iterasi 73) dan JDK di **27** (Iterasi 75) —
keduanya sudah terbukti membangun APK rilis bertanda tangan di CI. AGP 9.6+ tetap harus
meninjau ulang tabel di atas; `tools/check_build_chain.py` akan menolak kombinasi yang salah.

## Cara Pakai Remote Control (Dual Device)

**HP 1 = perangkat LAYAR** (menempel ke TV/proyektor, membuka acara & menekan *Tayangkan*).
**HP 2 = perangkat OPERATOR** (tidak perlu ke TV, cukup memegang kendali lewat Wi-Fi lokal).
Aturan mudahnya: *yang menempel ke layar = HP 1, yang dipegang panitia = HP 2.*

1. Di perangkat layar (HP disambung TV / Android TV / tablet): buka acara → **Mulai
   Presentasi**. Saat kontrol terlihat, ada baris `Remote: 192.168.x.x port 57823`
   (ikon remote di bar kedua untuk menyalakan/mematikan).
2. Pastikan kedua perangkat berada di **jaringan Wi-Fi yang sama** (atau HP layar
   membuat hotspot).
3. Di HP operator: Dashboard → ikon **Remote Control** → isi IP dari langkah 1 →
   **Sambungkan**. Status berubah "Terhubung" dan pratinjau slide muncul.
4. HP kedua bisa menyambung ke IP yang sama secara bersamaan (operator tambahan).
5. **Info/iklan saat live** (Iterasi 44): di HP 2 buka panel *Info/iklan di layar*, tulis
   pengumuman, tekan **Tampilkan**. Kartu tampil di atas slide TV sementara acara tetap
   berjalan; **Sembunyikan** untuk menghapusnya. Bisa juga dari HP 1 (ikon pengeras suara
   di bilah kendali), plus sunting judul slide yang sedang tampil tanpa menghentikan acara.
6. **Kamera HP 2 ke TV** (Iterasi 45): di HP 2 ketuk ikon **kamera** di kepala remote →
   pilih kamera → **Kirim** — gambar muncul sebagai jendela kecil di TV (Wi-Fi lokal,
   tanpa internet), bisa berdampingan dengan kartu info/iklan.
7. **Multi-layar** (Iterasi 46): ketuk **+** di samping tab layar → isi nama & alamat layar
   (TV lain yang membuka Layar Presentasi). Tab **Semua Layar** menampilkan matriks semua
   layar; ketuk satu kartu untuk mengendalikan layar itu saja.
8. **Multi-kamera** (Iterasi 46): ikon kamera di kepala remote → **Tambah kamera**, pilih
   kamera mana yang dikirim, lalu atur **letak jendela** (4 sudut) dan **ukuran** (S/M/L).

## Unit Test
```bash
./gradlew testDebugUnitTest     # jam/jadwal, voting, roda undian, protokol remote,
                                # deteksi jenis berkas, jalur pengiriman laporan
```
257 tes berjalan murni di JVM (tanpa emulator) dan otomatis dijalankan CI sebelum APK dibangun
(jam/jadwal, deteksi jenis berkas, jalur pengiriman laporan, kegagalan jaringan & alamat lokal,
voting & roda undian, protokol remote, jejak & diagnosa sambungan, ukuran jendela kamera,
paritas kendali layar ↔ remote, jenis tautan siaran & alamat sematannya, kategori
editor slide, serta keadaan QR pairing layar).

## Arsitektur

- **UI**: Jetpack Compose (Material 3), satu `MainActivity`, navigasi compose.
- **Data**: Room (offline-first), auto-save di editor.
- **DI**: wadah dependensi sederhana (`AppContainer`).
- **Remote**: socket TCP sederhana dengan JSON per baris (`remote/RemoteProtocol.kt`),
  server multi-klien di perangkat layar, klien auto-reconnect di HP operator.
- **Renderer slide**: `SlideCanvas` dipakai bersama editor & layar presentasi.

```
app/src/main/java/com/tanwir/studio/
├── MainActivity.kt / TanwirStudioApp.kt
├── di/AppContainer.kt
├── data/
│   ├── local/        (Room: AppDatabase v2 + Migration, Entities, Daos)
│   ├── repository/   (Repositori + EventOps + Backup: acara & aplikasi penuh)
│   └── seed/         (12 template bawaan + pustaka konten Islami)
├── domain/           (PaletteSpec, TemplateApplier, SlideObject/ObjectCodec)
├── remote/           (RemoteProtocol, RemoteServer, RemoteClient, RemoteCameraStreamer)
├── util/             (waktu, Hijriah, media, jaringan lokal)
└── ui/
    ├── nav/          (Rute & NavHost)
    ├── theme/        (Theme Studio)
    ├── common/       (ReorderableList, Marquee, SlideCanvas + ObjectsLayer, dialog warna,
    │                  BrandLogo: lambang & logo lengkap resmi)
    ├── dashboard/    (dashboard acara + pencarian + impor)
    ├── editor/       (editor acara, editor slide, Studio Objek Bebas, Media picker)
    ├── detail/       (detail acara: Agenda / Slide / Teks Berjalan + ekspor)
    ├── media/        (Media Library + picker)
    ├── player/       (mesin presentasi fullscreen + server remote)
    ├── remote/       (layar Remote Control operator)
    └── settings/     (Pengaturan: backup penuh, statistik, reset)
```

Aset brand:

```
brand/logo_framed.png     logo lengkap berbingkai (dokumentasi asli)
brand/logo_black_bg.png   logo lengkap latar hitam (bahan transparansi)
tools/gambar_logo.py         -> lambang baru digambar dari geometri (tanpa raster):
                                drawable-nodpi/logo_mark.webp (1024 px),
                                mipmap-*/ic_launcher[_round|_foreground|_monochrome].png,
                                brand/logo_baru_1024.png, brand/ikon-aplikasi-512.png
```

## Catatan Konten Islami

Pustaka bawaan hanya memuat teks yang sangat umum (Al-Qur'an, hadis sahih, doa harian,
shalawat) beserta sumbernya dan disimpan lokal. Saat menambah materi baru, perhatikan
sumber dan lisensi masing-masing.

### Iterasi 55 — Semua Ikon Memakai Logo Resmi Tanwir Studio (latar hitam)
1. **Ikon aplikasi diganti total** dengan logo resmi yang dilampirkan pemilik proyek —
   **logo lengkap** (emblem "T" + play + TANWIR STUDIO + تنوير + "Satu Studio, Semua
   Tampilan." + pita "Presentation & Multimedia Studio"), bukan lagi emblem saja:
   `ic_launcher`, `ic_launcher_round`, dan lapisan `ic_launcher_foreground` (adaptif)
   semua dimensi (mdpi–xxxhdpi).
2. **Latar ikon hitam** (`#000000`), sama dengan latar asli logo; `colors.xml` ikut
   disesuaikan sehingga ikon adaptif tidak lagi berlatar navy.
3. **Ikon tema Android 13+** ditambahkan (`ic_launcher_monochrome`): siluet emblem, jadi
   saat pengguna memakai "ikon bertema", bentuknya tetap rapi satu warna.
4. **Kartu brand di dalam aplikasi** (Beranda, Panduan, Tentang) kini berlatar hitam dan
   memakai aset logo yang dibangkitkan ulang dari berkas yang sama.
5. **Splash Android 12+** disetel: latar hitam + logo lengkap, agar tidak muncul kotak
   putih di sekeliling logo saat aplikasi dibuka.
6. **Aset siap toko**: `brand/ikon-aplikasi-512.png` (512×512) untuk unggahan Play Store.
7. Semua dibangkitkan ulang oleh `tools/build_brand_assets.py` (bukan ditempel manual),
   sehingga logo bisa diganti lagi dengan satu perintah.
8. **Versi naik ke `0.2.6` (versionCode 8).**

### Iterasi 54b — PENYEBAB UTAMA REMOTE DITEMUKAN (lambda tidak dipanggil)
1. **Remote "tersambung" tetapi tidak pernah menerima data — ini akar masalahnya.**
   Di `RemoteServer`, kondisi tayangan dikirim dengan
   `stateProvider?.let { RemoteJson.encodeToString(it) }`. `let` menerima **lambdanya**,
   bukan hasilnya, sehingga yang diserialisasi adalah objek lambda. Hasilnya:
   `SerializationException: Serializer for subclass '...$$ExternalSyntheticLambda16' is
   not found in the polymorphic scope of 'Function0'`.
2. **Akibatnya berantai:** tepat setelah kode pairing cocok, layar menutup sambungan.
   Operator melihat "tersambung" lalu putus; klien menyambung ulang dan gagal terus, dan
   pada versi 0.2.0 exception soket di thread latar ikut menutup aplikasi — persis isu
   #4–#9 dan keluhan "remote tidak berfungsi".
3. **Perbaikan**: fungsi `kirimKondisi()` memanggil `stateProvider()` (dengan `invoke`),
   dipakai di dua tempat (mode tanpa kode & setelah pairing). Bila penyandian gagal,
   alasannya dicatat lewat `onEvent`, tidak lagi ditelan diam-diam.
4. **Bukti dari emulator**: uji `RemoteLoopbackTest` kini menampilkan jejak lengkap —
   `terima pair` → `pair-ok` → `kirim kondisi` → operator menerima kondisi awal dan
   perintah `next` sampai ke layar beserta nama operator.
5. **Versi naik ke `0.2.5` (versionCode 7).**

### Iterasi 54a — Kerusakan Nyata yang Ditemukan Uji Emulator
1. **Pengaturan (tab "Atur") bisa menutup aplikasi.** Jejak dari emulator:
   `NullPointerException: MutableState.setValue on a null object reference` di
   `SettingsViewModel.refresh`. Sebabnya pola lama: `init { refresh() }` berada **di atas**
   deklarasi `by mutableStateOf`, sedangkan coroutine `Dispatchers.IO` bisa berjalan
   sebelum konstruktor selesai — state-nya masih `null`.
2. **Diperbaiki di sumber, bukan disembunyikan**: seluruh state `SettingsViewModel`
   dideklarasikan sebelum blok `init`.
3. **Pola yang sama dibersihkan di `RemoteViewModel` (3 blok `init`) dan
   `PlayerViewModel` (2 blok)**: semua blok `init` dipindah ke **akhir kelas**, sehingga
   seluruh properti pasti sudah terbentuk (21 + 2 state yang tadinya rawan). Ini juga
   menutup jalur `NullPointerException` yang dulu melaporkan isu #2/#3.
4. **Penjaga baru di linter** (`tools/check_kotlin.py`): menolak `by mutableStateOf`
   yang dideklarasikan setelah `init {` **di kelas yang sama**. Aturannya sudah diuji:
   sebelum perbaikan ia menandai 23 pelanggaran, sesudahnya nol.
5. **Versi naik ke `0.2.4` (versionCode 6).**

### Iterasi 54 — Aplikasi Benar-Benar Dijalankan: Uji di Emulator Android (CI)
1. **Sebelumnya CI hanya membuktikan kode terkompilasi.** Iterasi ini menambah job
   **"Uji jalan di emulator Android"**: emulator Android 13 (x86_64, KVM) dinyalakan di
   runner, APK debug dipasang, lalu tes instrumentasi dijalankan — aplikasi sungguhan
   dibuka, bukan sekadar dibangun.
2. **Uji remote dua arah di perangkat** (`app/src/androidTest/…/RemoteLoopbackTest.kt`):
   `RemoteServer` (layar) + `RemoteClient` (operator) dihubungkan lewat TCP
   `127.0.0.1`, memeriksa kondisi awal terkirim, perintah `next` sampai ke layar lengkap
   dengan nama operator, kode pairing salah dijawab `rejected` tanpa membocorkan data
   tayangan, **layar dimatikan saat operator sedang `readLine`** (= kejadian isu #4–#9)
   tidak mematikan aplikasi, dan operator bisa menyambung ulang.
3. **Penjaga khusus bug isu #4–#9**: setiap tes memasang `UncaughtExceptionHandler` dan
   GAGAL bila ada exception lolos dari thread `remote-*`. Kalau perbaikan Iterasi 52
   bocor lagi, CI merah sebelum pengguna menemukannya.
4. **Uji antarmuka + tangkapan layar** (`AplikasiSmokeTest.kt`): aplikasi dibuka, lima tab
   (Studio, Media, Remote, Atur, Acara) ditekan satu per satu, dan setiap tab disimpan
   sebagai PNG yang diunggah sebagai artefak **`tangkapan-emulator`**. Hasilnya bisa
   dilihat langsung tanpa memasang apa pun.
5. **Cara memakai hasilnya:** buka run CI terakhir → artefak `tangkapan-emulator`
   (layar aplikasi) dan `hasil-uji-emulator` (laporan tes + logcat bila ada masalah).
6. **Catatan wasmdroid:** emulator-Android-di-browser (wasmdroid) butuh tab peramban
   dengan WebGL2 dan interaksi manusia, sedangkan agen ini bekerja tanpa peramban dan
   tanpa KVM. Karena itu verifikasi dijalankan di emulator CI (KVM, bisa dibaca
   log+tangkapan layarnya) — hasilnya juga bisa diperiksa siapa pun dari artefak.
7. **Versi naik ke `0.2.3` (versionCode 5).**

### Iterasi 53 — Isu Duplikat Dihentikan & Verifikasi Isu yang Sudah Masuk
1. **Isu GitHub #4–#9 ternyata satu bug yang sama.** Semuanya memuat jejak
   `SocketException: Socket closed` dari thread `remote-client` (dikirim berulang dari
   dua kejadian nyata). Penyebabnya sudah dibereskan di 0.2.1; seluruh isu ganda ditutup
   dengan penjelasan.
2. **Isu #2 & #3 (versi 0.1.0) adalah kerusakan sungguhan**: `NullPointerException` pada
   `PlayerViewModel.getWheelSpinning` karena blok `init` berjalan sebelum properti roda
   undian dideklarasikan. Perbaikannya (memindahkan `init` ke akhir kelas) sudah ada di
   kode dan masuk sejak 0.2.0 — tercatat juga di komentar kelas `PlayerViewModel`.
3. **Catatan kerusakan diarsipkan setelah terkirim.** Dulu `crash_log.txt` menumpuk dan
   setiap laporan baru membawa **seluruh riwayat lama**, sehingga satu kejadian menjadi
   banyak isu. Sekarang setelah kiriman sukses isinya dipindahkan ke `crash_sent.txt`
   dan berkas aktif dikosongkan — isu baru hanya berisi kerusakan baru.
4. **Pengaturan menampilkan arsip**: "Catatan terakhir sudah dikirim" + tombol
   "Salin catatan terkirim", jadi riwayat tetap bisa dibaca pengguna tanpa dikirim ulang.
5. **Versi naik ke `0.2.2` (versionCode 4).** Nomor versi ikut terkirim pada setiap laporan
   ("Versi: …"), sehingga isu baru bisa dipastikan berasal dari build terbaru.

### Iterasi 52 — Remote Hidup Lagi, Kerusakan Palsu Dihentikan & Panduan Pemasangan
1. **Penyebab utama "remote tidak berfungsi sama sekali" ditemukan.** Laporan isu #4 & #5
   di repo ini memuat jejak `SocketException: Socket closed` dari thread `remote-client`.
   Karena exception itu **tidak tertangkap** di thread latar, Android mematikan seluruh
   proses — jadi setiap kali sambungan remote diputus/disambung ulang, aplikasi tertutup
   sendiri dan remote terasa mati total. `RemoteClient` sekarang membungkus seluruh
   perulangan dengan penanganan kesalahan, selalu memberi status terakhir, lalu menyambung
   ulang otomatis tanpa mematikan aplikasi.
2. **Kerusakan palsu tidak lagi dilaporkan.** `util/GalatJaringan.kt` mengenali kegagalan
   sambungan yang wajar (soket ditutup, pipa putus, tugas dibatalkan). `CrashLogger` tidak
   lagi memperlakukannya sebagai kerusakan: dicatat terpisah di `network_log.txt` dan
   proses **tidak** dimatikan. Isu GitHub hanya berisi kerusakan sungguhan.
3. **Alamat IP yang benar untuk remote.** `NetworkUtils` dulu mengambil alamat site-local
   pertama — sering alamat **data seluler** (`rmnet0`, `10.x.x.x`) sehingga HP operator
   tidak akan pernah bisa menyambung. Sekarang antarmuka Wi-Fi/hotspot
   (`wlan*`, `ap*`, `swlan*`, `eth*`) diprioritaskan; alamat seluler/VPN diabaikan.
4. **Pencarian layar lebih andal.** Pengumuman UDP dikirim ke broadcast jaringan nyata
   (dihitung dari alamat IP aktif) ditambah `255.255.255.255`, dan soket dibuat saat mulai
   (tidak lagi di konstruktor) sehingga kegagalan jaringan tidak memicu kerusakan.
5. **Tombol "Uji sambungan"** pada lembar *Tambah layar*: memeriksa empat langkah dalam
   bahasa awam — alamat terisi, HP terhubung Wi-Fi, layar terjangkau, kode pairing diterima,
   data tayangan diterima. Jadi bila masih gagal, penyebabnya terlihat jelas di HP.
6. **QR pairing diperbaiki.** Gambar QR mengikuti ukuran lembar (dulu selalu 512 px sehingga
   bisa melebar keluar), dan bila HP layar belum punya alamat Wi-Fi, dialog menampilkan
   petunjuk menyambungkan Wi-Fi alih-alih QR yang tidak berguna.
7. **Sambung ulang otomatis.** Membuka halaman Remote kini menyambung ulang semua layar yang
   tersimpan (tidak perlu menekan sambung lagi), dan port tiap layar disimpan bersama
   pengaturan (kompatibel dengan data lama).
8. **Panduan pemasangan APK** ditambahkan di README (rilis ≈4 MB vs debug ≈25 MB, arti pesan
   "Aplikasi tidak terpasang", dan urutan aman: cadangkan → copot → pasang → pulihkan).
9. **Unit test baru `JaringanTest` (9 tes; total 58 tes JVM)** untuk pengenalan kegagalan
   jaringan wajar dan pemilihan alamat/broadcast.
10. **Versi naik ke `0.2.1` (versionCode 3).**

### Memasang APK di HP (agar tidak "susah install")
1. **Pakai artefak rilis** `tanwir-studio-release-apk` (≈4 MB) dari GitHub Actions, bukan
   `tanwir-studio-debug-apk` (≈25 MB, berisi alat debug sehingga pemasangan jauh lebih lama).
2. Bila muncul **"Aplikasi tidak terpasang"**: biasanya karena APK yang lama ditandatangani
   dengan kunci berbeda (mis. pernah memasang APK debug) atau versi terpasang lebih baru.
   Urutan aman: **Pengaturan → Cadangan** (ekspor) → copot aplikasi lama → pasang APK baru →
   **Pulihkan** cadangan.
3. Jangan bergantian memasang APK debug dan rilis di HP yang sama (kunci berbeda).

### Iterasi 51 — Rapikan Beranda: Filter Tidak Terpotong & Kolom Cari Ringkas
1. **Chip filter tidak lagi terpotong.** Beranda memakai `LazyRow` untuk lima filter
   (Semua/Draft/Siap Tayang/Selesai/Arsip), sehingga chip terakhir terpotong di tepi layar
   — pada tangkapan layar perangkat terlihat "Selesai" terbelah dan "Arsip" tidak kelihatan
   sama sekali. Sekarang `FlowRow`: semua chip membungkus ke baris berikutnya bila ruang
   sempit, tetap utuh pada ukuran huruf besar (aksesibilitas) maupun layar kecil.
2. **Kolom pencarian ringkas satu baris.** Placeholder panjang
   ("Cari acara, lokasi, penyelenggara…") membungkus dua baris sehingga kotak pencarian
   tampak tinggi dan berantakan. Placeholder dipendekkan ("Cari acara, lokasi…"),
   `maxLines = 1` + elipsis, dan gaya teks `bodyMedium` agar tinggi kolom konsisten.
   Pencarian tetap menyaring **nama, lokasi, dan penyelenggara**.
3. **Placeholder pencarian lain ikut dijaga** (`Pustaka Konten Islami` dan `Media Library`):
   satu baris + elipsis, sehingga tidak ada kotak isian yang meninggi tiba-tiba.
4. **Label chip juga satu baris** (`maxLines = 1` + elipsis) agar tidak pecah dua baris
   pada layar sempit.

### Iterasi 50 — Halaman "Laporkan" Bisa Mengirim Lagi (Sampai ke Daftar Isu)
1. **Akar masalah: kunci pengiriman tidak ikut ke APK rilis.** Job CI `release-apk`
   membangun APK bertanda tangan **tanpa** variabel `LAPORAN_APP_ID` / `LAPORAN_APP_KEY`
   (hanya job debug yang memilikinya). Akibatnya APK rilis yang dipasang pengguna tidak
   punya kunci, halaman **Laporkan** selalu gagal, dan tidak ada isu yang dibuat. Kedua
   job kini memakai kunci yang sama, dan CI **memverifikasi** `BuildConfig` benar-benar
   memuat kunci (peringatan bila kosong, tanpa mencetak nilainya).
2. **Secret yang membawa baris baru tidak lagi mematikan pengiriman.** Kunci dibersihkan
   dari spasi/baris baru/tanda kutip di dua tempat: saat Gradle menulis `BuildConfig`,
   dan saat runtime (`RelayWire.kredensial`). Sebelumnya nilai seperti `"abc\n"` membuat
   `HttpURLConnection` menolak header sehingga setiap kiriman gagal diam-diam.
3. **Pesan jujur, bukan "tersimpan" palsu.** Dulu kegagalan apa pun dijawab
   "Laporan tersimpan di HP ini… Akan dikirim otomatis". Sekarang hasil kiriman
   dibedakan menjadi **terkirim / diantrekan / belum aktif / ditolak**, masing-masing
   dengan kalimat dan langkah lanjut yang benar.
4. **Selalu ada jalan agar laporan sampai.** Halaman Laporkan menampilkan status
   kesiapan pengiriman (bahasa awam) dan tombol baru **"Kirim lewat aplikasi lain
   (WhatsApp/email)"** memakai lembar berbagi Android — laporan tetap sampai walau kanal
   otomatis sedang bermasalah. Tombol Salin laporan tetap ada.
5. **Cadangan cara kirim (Bearer).** Bila kanal menolak header kunci (400/401/403),
   pengiriman dicoba sekali lagi dengan `Authorization: Bearer` memakai
   `idempotency-key` yang sama, sehingga perbedaan kontrak relay tidak lagi berarti
   "laporan tidak pernah masuk ke isu".
6. **Pengaturan menampilkan status ringkas** "Pelaporan otomatis: aktif / belum aktif"
   tanpa alamat server, kunci, atau kode galat — sesuai aturan tampilan aplikasi.
7. **Unit test baru `RelayWireTest` (13 tes)** untuk pembersihan kunci, pemilihan alamat,
   pembatasan judul/isi, pemetaan status, larangan istilah teknis pada semua pesan, dan
   bentuk data laporan (`app_version`, `platform`).
8. **Versi naik ke `0.2.0` (versionCode 2)** supaya APK baru bisa dipasang sebagai
   pembaruan dan membawa kunci pelaporan.

### Iterasi 49 — Deteksi Jenis Berkas Otomatis & Impor Media Tanpa Membeku
1. **Ekstensi berkas tidak lagi salah (tidak ada `.bin`).** Dulu ekstensi hanya diambil
   dari daftar MIME sempit yang **tidak memuat `image/jpeg`**, sehingga foto JPEG dari
   kamera tersimpan sebagai `image_….bin` dan tidak bisa dipratinjau. Modul baru
   `util/MediaDetector.kt` mengenali jenis dari **urutan prioritas**:
   **isi berkas (magic bytes)** → **MIME** → **ekstensi nama asli**. Dikenali: JPG/JPEG,
   PNG, WEBP, GIF, BMP, HEIC/HEIF, AVIF, MP4, MOV, MKV, WEBM, 3GP, MP3, M4A, AAC, OGG,
   OPUS, WAV, FLAC, AMR, TTF, OTF, TTC.
2. **Berkas dari WhatsApp/Drive/folder Unduhan tidak ditolak lagi.** Banyak aplikasi
   melaporkan `application/octet-stream` atau MIME kosong; dulu berkas seperti itu
   ditolak ("jenis tidak didukung"). Kini isi berkas dibaca 64 byte pertama lalu dipakai
   sebagai bukti — dan bila isi pun tak terbaca, ekstensi nama asli masih menyelamatkan.
   Sebaliknya MIME yang **berbohong** (mis. `video/mp4` padahal isinya PNG) dikoreksi
   oleh isi berkas.
3. **Impor media tidak lagi membekukan layar.** Pemeriksaan pra-impor dan penyalinan
   berkas dulu berjalan di thread utama (video 100 MB = layar berhenti merespons).
   Sekarang seluruh pemeriksaan/penyalinan berjalan di latar belakang lewat
   `AppContainer.mediaImport(...)` + `precheck` berbasis coroutine, dengan penanda kecil
   "Memeriksa & menyalin berkas…" di Media Library.
4. **Pilihan impor bertambah "Semua berkas (otomatis)".** Pemilih `*/*` memakai deteksi
   isi berkas, dan kategori (**Foto/Video/Audio**) ditentukan otomatis dari jenis hasil
   deteksi — tidak lagi bergantung pada pilihan pemilih berkas yang bisa keliru.
5. **Menu Rapikan Jenis Berkas.** Media lama yang terlanjur tersimpan `.bin`/tanpa
   ekstensi bisa dirapikan sekali tekan: isi berkas dibaca, berkas diganti nama dengan
   ekstensi yang benar, dan entri basis data diperbarui.
6. **Perapian hasil audit lain** (`MediaLibraryViewModel`): entri yatim (baris DB yang
   berkasnya sudah hilang) dibuang saat membuka galeri; hapus berkas tidak lagi
   menghapus baris DB bila berkas gagal dihapus; pembersihan media tak terpakai
   melaporkan jumlah yang benar-benar terhapus; ganti nama & duplikat menjaga ekstensi
   yang benar.
7. **Unit test baru `MediaDetectorTest` (18 tes; total 36 tes JVM)**: magic bytes (JPEG, PNG, RIFF/WEBP vs
   WAVE, kotak `ftyp` HEIC/MOV/MP4/M4A, EBML MKV vs WEBM, ID3/FLAC/OggS/AMR, OTTO/TrueType),
   MIME umum diabaikan, SVG ditolak, prioritas isi > MIME > nama, dan penegasan bahwa
   ekstensi tujuan tidak pernah `bin`.

### Iterasi 48 — Dua Kamera Bersamaan, Sisa Istilah Teknis Dibersihkan & Unit Test Pertama
1. **Dua kamera operator tampil bersamaan di layar.** Gambar kamera kini dipisah per
   **slot jendela** (`1`/`2`): di lembar kamera operator memilih *Jendela 1* atau *Jendela 2*.
   Dua HP operator (atau satu HP + kamera layar) dapat mengisi jendela berbeda dan keduanya
   tampil sekaligus — slot 1 di sudut pilihan operator, slot 2 otomatis di sudut seberang
   (`ui/player/CameraPip.kt`). Penjaga 6 detik berlaku per slot; perintah lama tetap jalan
   (`camera_feed` value 1/0).
2. **Sisa istilah teknis relay dibersihkan dari kode Pengaturan**
   (`ui/settings/SettingsViewModel.kt`): fungsi dan pesan berisi *App ID / App Key /
   kredensial relay / endpoint* dihapus seluruhnya — pelaporan hanya lewat halaman
   **Laporkan** yang berbahasa awam.
3. **Unit test JVM pertama — 18 tes** (`app/src/test/java/...`): `TimeTest` (baca jam `HH:mm`,
   `uraiHhMm`, jadwal teks berjalan termasuk yang melewati tengah malam, hitung mundur),
   `GameMathTest` (voting, persentase, roda undian), dan `RemoteProtocolTest` (JSON keadaan
   layar, perintah `camera_layout`, kompatibilitas data versi lama, penolakan kode pairing,
   QR pairing). CI sekarang menjalankan **`./gradlew testDebugUnitTest`** sebelum build APK,
   jadi kesalahan logika inti tertangkap lebih awal.
4. **Bug jam ditemukan oleh tes baru dan langsung diperbaiki**: `parseHhMm` memakai SMART
   resolver sehingga **"24:00" diterima dan diam-diam menjadi 00:00** (juga "07:30:00").
   Sekarang format diperiksa ketat (`^([01]?\d|2[0-3]):([0-5]\d)$`) sebelum diurai, sehingga
   nilai aneh tidak pernah masuk ke jadwal agenda/teks berjalan.
5. **Perapian kecil hasil audit**: helper jam dipindah ke `util/Time.kt` (`uraiHhMm`) supaya
   testable & dipakai bersama; kode mati di ViewModel pengaturan dibuang.

### Iterasi 47 — Audit Remote, Pemilih Jam Tanpa Mengetik & Panduan Vektor Tambahan
1. **Audit fungsi remote & konektor (temuan diperbaiki):**
   - **Kode pairing salah sebelumnya tampak "terhubung"** padahal semua perintah diabaikan.
     Sekarang layar membalas status izin (`auth = "rejected"`) → remote menampilkan
     **KODE SALAH** merah dan tombol ⚙ membuka isian kode yang bisa langsung diperbaiki
     (sebelumnya kode pairing tidak dapat diubah setelah layar ditambahkan).
   - Tab layar yang sudah dihapus tidak lagi menyisakan halaman kosong (pilihan disaring
     saat memuat dan saat menghapus).
   - Kartu layar tanpa alamat/kode tidak lagi "diam" saat ditekan — membuka isian.
   - Volume awal tayangan langsung terbaca (sebelumnya menampilkan "—" sampai diubah).
   - Ikon/pil yang menyesatkan dibereskan: "Kamera HP ›" (pembuka, bukan sakelar),
     "Jam" & "Daftar" pada navigasi, pil info membuka isian bila kartu belum tampil.
   - ID layar dibuat unik, fungsi mati (`setAuto` berparameter, `setLayarHitam`) dibuang.
2. **Pemilih jam tanpa mengetik** (`ui/common/JamPicker.kt`): ketuk kolom jam → kisi tombol
   jam 00–23 dan menit kelipatan 5 + tombol **Sekarang / +15 menit / Kosongkan**.
   Dipakai di **form agenda**, **jadwal teks berjalan**, dan **pemilih waktu acara**
   (menggantikan `TimePicker` kecil dan isian `HH:mm` yang harus diketik).
3. **Durasi agenda tombol cepat** (`DurasiCepat`): 10/15/20/30/45/60/90/120 menit sekali ketuk.
4. **Usul yang langsung dikerjakan:**
   - **Cermin kamera** (mode selfie) untuk jendela kamera HP operator (`camera_mirror`).
   - **Mutu kamera** Hemat Wi-Fi / Normal / Tajam (±360 px/35, 480 px/45, 640 px/60) —
     gambar & laju kirim menyesuaikan kekuatan Wi-Fi.
   - **Darurat bisa dikirim ke semua layar** sekaligus (chip "Kirim ke semua layar").
5. **Panduan vektor bertambah**: kartu **"Banyak kamera dalam satu layar"** dan
   **"Voting penonton dari HP masing-masing"**, plus bagian panduan
   **"Jam & waktu: cukup ketuk, tanpa mengetik"** dengan `HiddenInfo` & contoh.

### Iterasi 46 — Remote Total: Multi-Layar, Multi-Kamera, Neumorphism & Neon Glow
1. **Tampilan remote dibangun ulang dari nol** (`ui/remote/RemoteScreen.kt`, `RemoteSheets.kt`,
   `NeoUi.kt`) mengikuti rancangan operator: kepala *PENGENDALI MULTI LAYAR*, tab layar,
   panel kendali, dan bilah status bawah. **Satu layar HP dipakai penuh** — fungsi utama
   tidak perlu digulir (ukuran otomatis mengecil di HP pendek).
2. **Neumorphism (soft 3D)** nyata: setiap tombol/panel punya bayangan gelap lembut di
   kanan-bawah + pantulan cahaya tipis di kiri-atas, dan "tenggelam" (mengecil + gradasi
   terbalik) saat ditekan. **Neon glow**: garis tepi cyan menyala untuk layar/kendali aktif,
   merah untuk daya padam & status LIVE.
3. **Indikator berwarna beda per fungsi**: cyan = aktif/terhubung, merah = daya padam/LIVE,
   hijau = kamera mengirim gambar, amber = pengaturan/timer, ungu = permainan & voting,
   abu = non-aktif.
4. **Multi-layar sungguhan**: daftar perangkat layar (`LayarSession`) dengan **sambungan
   sendiri per layar** (`remote/RemoteClient` per layar) — satu HP dapat mengendalikan
   Layar 1, Layar 2, Layar 3, dst. Ada tab **Semua Layar** (matriks kartu + status + tombol
   daya/kamera per layar), tab per layar, serta **Sambungkan/Putuskan semua**. Daftar layar
   tersimpan di HP operator.
5. **Kendali per layar**: panel **Daya & Sumber Input** (daya padam, kamera HP layar, kamera
   HP operator, info/iklan, timer), **Navigasi & Menu** (tombol arah + OK putar/jeda + scene),
   **Kontrol Live & Audio** (auto, teks berjalan, jam, daftar slide, darurat, volume 0–100%
   + bisu), dan **Fungsi Cepat** (layar hitam, tutup info, sinkron, slide 1, atur, keluar).
6. **Multi-kamera**: daftar kamera (`KameraSlot`) bisa ditambah/dihapus, masing-masing dengan
   pilihan kamera depan/belakang, tombol Kirim/Stop, serta **atur letak jendela (4 sudut)** dan
   **ukuran (S/M/L)**. Perintah baru: `camera_layout`, `volume_set`, `audio_mute` — jendela
   kamera di TV (`ui/player/CameraPip.kt`) mengikuti sudut & ukuran dari remote.
7. **Status nyata di bilah bawah**: jam, `x/y layar` terhubung, kecepatan kamera (fps hasil
   hitungan frame sungguhan), dan lencana **LIVE** merah saat kamera mengirim gambar.
8. **Keterangan tersembunyi di setiap fungsi**: ikon ⓘ pada setiap panel (daya & sumber,
   navigasi, live & audio, fungsi cepat, matriks, lembar tambah layar, kamera, info, darurat,
   pengaturan, permainan) berisi penjelasan + contoh pemakaian.
9. **Panduan diperbarui**: kartu vektor baru **"Satu remote, banyak layar"** dan bagian
   panduan **"Remote cerdas: banyak layar & banyak kamera"**.

### Iterasi 45 — Halaman "Laporkan" Khusus, Tanpa Istilah Teknis & Kamera HP 2 ke TV
1. **Halaman baru `laporkan`** (`ui/report/ReportScreen.kt` + `ReportViewModel.kt`), mengikuti
   pola halaman laporan publik: pilih **jenis masalah** (Aplikasi bermasalah / Fitur tidak
   berjalan / Tampilan keliru / Usulan), tulis ringkasan + uraian + kontak opsional, lalu
   **Kirim**. Ada juga **Salin laporan** untuk dikirim lewat WhatsApp/email.
2. **Istilah teknis dihapus dari aplikasi.** Pengaturan sekarang hanya berisi kartu
   *"Ada yang tidak berjalan?"* dengan satu tombol **Buka halaman laporan**. Bagian
   **⚙ Pengaturan relay (pengelola)** — alamat server, App ID/App Key, tes kredensial,
   status antrean — **dihapus seluruhnya dari UI**, termasuk dialog bug lama.
   Konfigurasi pengiriman tetap berasal dari proses rilis otomatis (dibangun di CI), dan
   **tidak pernah ditampilkan atau diminta dari pengguna**.
3. **Laporan otomatis saat aplikasi bermasalah** tetap ada, kini dijelaskan sebagai sakelar
   *"Kirim otomatis saat aplikasi bermasalah"* di halaman laporan (bukan istilah relay).
4. **Kamera HP 2 → layar TV (fitur baru, sesuai permintaan):**
   - HP 2 mengambil kamera (CameraX `ImageAnalysis`), mengecilkan ke maks. **480 px**,
     JPEG kualitas 45, maks. **±5 gambar/detik** (`remote/RemoteCameraStreamer.kt`);
   - gambar dikirim lewat sambungan Remote yang sudah ada sebagai perintah
     `camera_frame` (base64) — **tanpa internet, tanpa server tambahan**;
   - HP 1 menampilkannya sebagai jendela kecil di atas slide (`RemoteCameraPipOverlay`);
     otomatis menutup bila gambar berhenti >6 detik (sambungan putus);
   - HP 1 tetap menayangkan slide; kamera lokal HP 1 tetap tersedia terpisah.
5. **Panduan bergambar (vektor) baru**: kartu koneksi **"Kamera HP 2 tampil di TV"** pada
   `ui/guide/ConnectionDiagrams.kt` (digambar langsung di aplikasi — tajam di semua ukuran,
   tanpa berkas gambar) beserta bagian panduan **"Kamera HP 2 tampil di layar TV"**.
6. **`HiddenInfo` di bagian penggunaan baru**: kamera HP 2 (contoh pemakaian + batas 480 px),
   halaman laporan (apa yang ikut terkirim & tidak), serta panduan "Bila ada masalah" kini
   menunjuk halaman Laporkan.
7. **Perbaikan pemeriksa**: aturan `encodeToString` tidak lagi salah menuduh
   `Base64.encodeToString` sebagai pemakaian kotlinx.serialization.

### Iterasi 44 — Pengaturan Ramah Pengguna, Kartu Info Saat Live & Audit Kode
1. **Layar Pengaturan tidak lagi teknis.** Bagian relay laporan bug dirapikan menjadi
   **"Melaporkan masalah"** dengan satu tombol besar *Laporkan masalah* + sakelar kirim
   otomatis. Semua detail teknis (alamat server, App ID/App Key, tes kredensial, status
   antrean) dipindah ke **⚙ Pengaturan relay (pengelola)** yang tertutup — istilah
   `x-app-id`/`x-app-key` dan penjelasan header HTTP **dihapus dari tampilan pengguna**.
2. **BUG NYATA DIPERBAIKI:** dialog *Laporkan bug* sebelumnya berada **di dalam**
   `if (showAutoRestoreConfirm)`, sehingga tombol lapor bug tidak pernah membuka apa pun
   kecuali dialog pemulihan cadangan kebetulan tampil. Dialog dipindah ke level layar.
3. **Fitur baru — kartu info/iklan di atas tayangan saat live** (`ui/player/LiveOverlay.kt`):
   - tampil di atas slide **tanpa menghentikan** presentasi (video/audio, timer, jam, teks
     berjalan tetap jalan), di layar utama **dan** layar eksternal/TV;
   - posisi: bawah, atas, kiri atas, kanan atas; hilang otomatis 10/30 detik atau manual;
   - **empat contoh siap pakai** (infaq, kajian berikutnya, media sosial, kosong);
   - otomatis disembunyikan saat layar hitam/pesan darurat supaya prioritas tetap jelas.
4. **Sunting teks saat live**: dari dialog yang sama, judul & subjudul slide yang sedang
   tampil bisa diubah dan langsung terlihat (data disimpan ke Room, alur `slides` menyegarkan
   layar) — **tanpa** keluar dari presentasi.
5. **Kendali dari HP 2**: perintah remote baru `overlay` dan `overlay_hide`; `RemoteState`
   membawa `overlay` sehingga HP 2 menampilkan isi kartu yang sedang tayang.
6. **Panduan aplikasi** menambah dua bagian: **"HP 1 & HP 2 — siapa memegang apa"** dan
   **"Info/iklan saat acara tetap berjalan"**, masing-masing dengan `HiddenInfo` berisi contoh.
7. **Hasil audit kode** (permintaan pengguna): tidak ada lagi `!!` berisiko, tidak ada
   `GlobalScope`, tidak ada `catch` kosong pada alur utama; peringatan deprecation
   (AutoMirrored, `Locale`, Room fallback) sudah bersih sejak Iterasi 43. Sisa pekerjaan
   kualitas ada di daftar *Rencana Iterasi Berikutnya* (unit test, uji perangkat).
8. **Jendela kamera penceramah (PiP)** — `ui/player/CameraPip.kt` memakai **CameraX 1.4.2**
   (`camera-camera2`, `camera-lifecycle`, `camera-view`) untuk menampilkan gambar kamera
   HP layar sebagai jendela kecil di atas slide, berdampingan dengan kartu info/iklan.
   Izin `CAMERA` sudah ada di manifest (dipakai pemindai QR); permintaan izin dilakukan
   saat tombol kamera ditekan. Semua langkah kamera dibungkus `runCatching` — kamera
   tidak tersedia/ditolak tidak akan menghentikan tayangan. Bisa juga dinyalakan dari HP 2
   (perintah remote `camera`).

### Iterasi 43 — Migrasi Toolchain: AGP 9.5.3, Gradle 9.6, JDK 25 & Built-in Kotlin
Dikerjakan **sebelum** menambah fitur (belum ada pengguna, jadi aman melakukan perubahan besar).

1. **AGP 8.7.3 → 9.5.3** dan **Gradle 8.10.2 → 9.6.0** (Gradle 9.6.0 adalah minimum sekaligus
   default untuk AGP 9.5.x). **JDK 21 → JDK 25 (LTS)** di CI.
2. **Built-in Kotlin AGP 9**: plugin `org.jetbrains.kotlin.android` **dihapus** dari root &
   modul; AGP mengompilasi Kotlin sendiri dengan KGP **2.2.10** bawaan. Plugin
   `kotlin.plugin.compose` dan `kotlin.plugin.serialization` tetap dipakai dengan versi
   yang sama dengan KGP; blok `kotlin { compilerOptions { jvmTarget } }` dihapus karena
   `jvmTarget` kini otomatis mengikuti `compileOptions.targetCompatibility` (Java 17).
3. **KSP 2.0.21-1.0.28 → 2.3.4**: KSP 2.2.x masih mendaftarkan sumber generated lewat
   `kotlin.sourceSets` yang **ditolak built-in Kotlin** (`android.disallowKotlinSourceSets`).
   Jalur 2.3.x sudah lepas dari versi Kotlin sehingga tidak perlu perancah apa pun.
4. **Room 2.6.1 → 2.7.1**: Room versi lama belum mendukung KSP2; versi 2.7.x aman untuk
   `room-compiler` di jalur KSP2. **DB tetap v15**, migrasi tidak berubah.
5. **`compileSdk`/`targetSdk` 35 → 36** (AGP 9.5 memakai SDK Build Tools 36 dan mendukung
   API sampai 37; `minSdk` tetap 26).
6. **Keystore debug stabil**: CI sempat gagal di `:app:packageDebug` karena secret
   `DEBUG_KEYSTORE_BASE64` (dibuat JDK lama) **tidak bisa dibaca JDK 25**. Solusi:
   `debug-keystore.p12` (PKCS12, alias `androiddebugkey`, sandi `android`, RSA 2048,
   SHA-256 — setara keystore debug Android Studio) **disimpan di repo** dan dipakai bila
   secret tidak valid; secret tetap diutamakan bila masih terbaca (`keytool -list`).
   Dibuat/dibuat ulang dengan `python3 tools/make_debug_keystore.py`. APK debug kini punya
   tanda tangan yang sama antar-build, jadi tetap bisa dipasang sebagai pembaruan.
7. **Diagnostik CI diperkuat**: build memakai `--stacktrace`, kegagalan mengirim anotasi
   berupa pola error **plus potongan ekor log** (4 × 3200 karakter), dan bila kegagalan
   berbau keystore ada satu percobaan ulang dengan keystore baru.
8. **Bersih dari deprecation baru**: ikon pindah ke
   `Icons.AutoMirrored.Filled.{MenuBook, List, Notes, BrandingWatermark}`,
   `Locale("id","ID")` → `Locale.forLanguageTag("id-ID")`, dan
   `fallbackToDestructiveMigration(dropAllTables = true)`.
9. **Penjaga versi diperbarui** (`tools/check_build_chain.py`): tabel Gradle minimum per rilis
   AGP (8.9 → 9.5) sehingga kombinasi salah langsung ditolak sebelum kompilasi.

### Iterasi 42 — Rantai Versi Build Diperbarui (JDK 21 LTS + GitHub Actions Modern)
1. **JDK build naik ke 21 (LTS)** dari JDK 17 di kedua job CI: JDK 21 adalah versi LTS
   terbaru yang masih didukung Gradle 8.10.2 (dukungan JDK 17–23) dan AGP 8.7.3, tanpa
   perlu mengganti Gradle/AGP.
2. **`actions/setup-java` v4 → v6** (v1–v4 resmi deprecated oleh GitHub). Versi JDK tetap
   **dipatok** ke `"21"`, bukan `latest`, agar build tidak berubah sendiri saat JDK baru rilis.
3. **Langkah diagnostik baru di CI**: "Catat versi JDK, Gradle & AGP" mencetak
   `java -version`, `JAVA_HOME`, `./gradlew --version`, versi AGP/Kotlin, dan
   `distributionUrl` wrapper ke log — sehingga kegagalan versi langsung terlihat.
4. **Dokumentasi "Rantai versi build"** ditambahkan ke README: tabel JDK ↔ Gradle ↔ AGP,
   alasan menolak `java-version: 'latest'`, dan jalur peningkatan bertahap ke AGP 9 +
   Gradle 9.8 + JDK 25.
5. **Penjaga versi baru `tools/check_build_chain.py`**: membaca versi Gradle dari wrapper,
   AGP dari `libs.versions.toml`, dan JDK dari `java -version`, lalu **menggagalkan CI dengan
   pesan jelas** bila kombinasinya tidak aman (mis. JDK 27 di atas Gradle 8.10, atau AGP 8.x di
   atas Gradle 9.x). Dijalankan di ketiga job, sebelum kompilasi.
6. **Tidak diubah**: Gradle 8.10.2, AGP 8.7.3, Kotlin 2.0.21, `compileSdk` 35,
   `minSdk` 26, dan seluruh kode aplikasi — iterasi ini murni infrastruktur build.

### Iterasi 41 — Logo Resmi & Nama Final "Tanwir Studio"
1. **Logo resmi dipakai di dalam aplikasi**: berkas lampiran pemilik proyek diolah menjadi
   **dua aset transparan** — `drawable-nodpi/logo_mark.webp` (lambang "T" saja) dan
   `drawable-nodpi/logo_lockup.webp` (lambang + nama + tulisan Arab + tagline). Latar hitam
   dijadikan transparan lewat perhitungan kecerahan + pembersihan bintik kompresi.
2. **Ikon APK baru (adaptive icon)**: lapisan depan `ic_launcher_foreground` di semua kerapatan
   berisi lambang di dalam area aman, latar `ic_launcher_background` = navy `#0B1D3A` (senada
   logo). Ikon lama untuk perangkat sebelum Android 8 juga dibuat ulang: `ic_launcher.png`
   (persegi sudut membulat) dan `ic_launcher_round.png` (bulat).
3. **Komponen logo** (`ui/common/BrandLogo.kt`): `BrandMark` (lambang), `BrandHeaderRow`
   (lambang + nama + tagline), `BrandLockupCard` (logo lengkap di atas kartu navy — dipakai bila
   tema terang agar logo tetap terbaca), `BrandMarkBadge` (lambang berbingkai). Logo tidak pernah
   ditempel langsung di atas latar terang karena aset resmi dibuat untuk latar gelap.
4. **Diterapkan**: Beranda (kepala layar), panduan memulai (langkah awal), **Pengaturan → Tentang**
   (kartu logo lengkap), dan **Panduan** (bagian "Tentang Tanwir Studio" + kalimat pembuka).
5. **Nama final "Tanwir Studio"**: `domain/Brand.kt` (`NAME`), `strings.xml`
   (`app_name` = *Tanwir Studio*), seluruh layar, panduan, README; **migrasi DB v15** mengganti
   nilai bawaan lama `Studio Tanwir` → `Tanwir Studio` tanpa menimpa nama yang sudah diubah
   pengguna. Nama paket `com.tanwir.studio` tetap.
6. **Aset dapat dibangun ulang**: berkas sumber disimpan di `brand/` (`logo_framed.png`,
   `logo_black_bg.png`) dan `python3 tools/build_brand_assets.py` menghasilkan seluruh ukuran
   ikon (48/72/96/144/192 px) + lapisan adaptif (108/162/216/324/432 px).
7. **Batas jujur**: logo diolah dari gambar raster (belum ada berkas vektor/SVG), sehingga
   tepi lambang masih menyisakan tipis pendar warna dari citra asli pada pembesaran besar, dan
   belum ada lapisan `monochrome` (ikon tema Material You) karena butuh bentuk vektor bersih.

### Iterasi 40 — Identitas Brand (versi awal)
1. **Satu sumber kebenaran** (`domain/Brand.kt`): nama brand (versi awal *Studio Tanwir*,
   dibakukan menjadi **Tanwir Studio** pada iterasi 41), tulisan Arab
   **تنوير**, arti *Pencerahan atau penerangan*, kategori *Presentation & Multimedia Studio*,
   tagline **Satu Studio, Semua Tampilan.** — dipakai seragam di seluruh aplikasi.
2. **Diterapkan di**: label aplikasi (`app_name` = Studio Tanwir), judul Beranda + tagline,
   Tentang (nama + Arab + arti + kategori + tagline), header panduan memulai, footer Panduan,
   ciri nama perangkat pada Remote, tanda tangan ringkasan yang dibagikan, dan pesan uji relay.
3. **Brand Kit bawaan** = Studio Tanwir / Satu Studio, Semua Tampilan; **migrasi DB v14** mengisi
   kolom brand yang masih kosong pada instalasi lama (tidak menimpa isian pengguna).
4. **Progres panduan diperbaiki**: langkah "Rapikan tampilan & brand" tidak lagi otomatis
   selesai karena nilai bawaan — dihitung selesai bila logo dipasang atau identitas diubah.
5. Nama paket Android **tidak diubah** agar APK baru tetap terpasang sebagai pembaruan.

### Iterasi 39 — Panduan Ramah Pengguna & "Info Tersembunyi" di Setiap Bagian
1. **Panduan bebas konten developer**: seluruh butir teknis (CI, keystore, secret, header relay,
   idempotency-key, kode galat HTTP, job rilis) **dihapus dari Panduan di aplikasi** dan hanya
   tinggal di README ini. Panduan kini berisi 13 bagian berbahasa pengguna: alur kerja, mengenal
   layar utama, cara koneksi bergambar, saat acara berjalan, **pesan darurat**, undian/voting,
   ringkasan & rekap, tampilan & tema, media, cadangan, pemasangan & pembaruan, serta "bila ada
   masalah".
2. **Komponen baru `HiddenInfo`**: satu baris "ℹ Info & contoh" yang dibuka-tutup, berisi
   penjelasan singkat + daftar contoh nyata. Ringkas saat tidak dibuka, lengkap saat dibutuhkan —
   tanpa internet dan tanpa mengganggu layar.
3. **Diterapkan di bagian-bagian utama**:
   - **Pesan darurat** (dialog layar presentasi) — penjelasan + 4 contoh pesan siap pakai;
   - **Media** — batas penyimpanan + contoh format berkas;
   - **Remote** — syarat Wi-Fi + solusi QR tidak terbaca;
   - **Studio** — cara memakai template + contoh kategori;
   - **Pengaturan**: laporan kerusakan, laporan bug, batas media, voting;
   - **Panduan**: alur kerja, koneksi, darurat, permainan, rekap, tema, cadangan, pelaporan.
4. **Prinsip ke depan**: setiap bagian baru wajib menyertakan `HiddenInfo` (apa gunanya + contoh),
   dan konten developer tetap di README — bukan di layar pengguna.

### Iterasi 38 — Perbaikan Crash Relay, Pemisahan Pelaporan, FAB Media & Penjelasan Darurat
1. **CRASH NYATA DIPERBAIKI** (issue relay #2 & #3): `NullPointerException` di
   `PlayerViewModel.getWheelSpinning()` saat layar presentasi dibuka — blok `init` berada
   **sebelum** deklarasi state Compose (`wheelSpinning`), sehingga coroutine `slides.collect`
   membaca field delegasi yang masih `null`. Blok `init` dipindahkan ke **akhir kelas** agar
   seluruh properti terinisialisasi lebih dulu. Efeknya: **layar presentasi tidak lagi menutup
   aplikasi**.
2. **Pelaporan dipisah** di Pengaturan: grup **"Laporan kerusakan (offline)"** (catatan crash
   lokal, salin/hapus) dan grup **"Laporan bug ke relay (internet)"** (App ID/Key, kirim manual,
   tes kredensial, antrean). Tidak lagi tercampur dengan pengaturan tampilan.
3. **FAB impor media diperbaiki**: menu dropdown yang bisa terpotong/keluar layar diganti
   **dialog pilihan** ("Gambar / foto", "Video & audio"), dan **jarak FAB terlalu tinggi**
   diperbaiki — pengangkatan 78 dp dihapus karena NavHost sudah menyisakan ruang.
4. **Ruang navigasi adaptif**: padding bawah NavHost kini = **76 dp + inset navigasi sistem**
   (`WindowInsets.navigationBars`), sehingga FAB tidak tertutup kapsul di perangkat dengan
   tombol navigasi 3 tombol.
5. **Pesan darurat dijelaskan**: dialog kini menerangkan gunanya (pengumuman mendesak menutupi
   slide), contoh pemakaian, dan perilaku (video/audio jeda, timer tetap jalan, tekan lagi untuk
   kembali ke slide).

### Iterasi 37 — Kartu Progres "Panduan Memulai" Berbasis Data Nyata
1. **Progres otomatis** (`ui/onboarding/SetupProgress.kt`): sembilan langkah dihitung dari data
   sebenarnya — jumlah acara, agenda, slide, media, dan nama brand di Brand Kit — ditambah empat
   penanda lokal (pernah menayangkan, pernah membuka remote, pernah memakai undian/voting/skor,
   pernah mengekspor rekap). **Tidak ada centang manual** yang bisa "bohong".
2. **Kartu di Beranda**: "Panduan memulai · n dari 9 langkah selesai", bilah progres, langkah
   berikutnya beserta petunjuknya, tombol **Buka langkah ini** (langsung ke layar yang relevan:
   Acara/Media/Remote/Pengaturan) dan **Lihat semua** untuk daftar lengkap ✓/○.
3. **Sembunyikan** kapan saja (tersimpan lokal) dan otomatis hilang saat 9/9 selesai;
   **Putar ulang panduan** di Pengaturan juga memunculkan kembali kartunya.
4. **Penanda diperbarui otomatis** saat pengguna benar-benar memakai fitur: membuka layar
   presentasi, membuka remote, mencatat aksi permainan (di luar mode latihan), dan mengekspor CSV.
5. Panduan (GuideScreen) dan README diperbarui.

### Iterasi 36 — Panduan Memulai 9 Langkah Saat Pertama Dibuka
1. **Wizard penyambutan** (`ui/onboarding/OnboardingScreen.kt`) tampil **otomatis sekali** pada
   pemasangan pertama, menutup seluruh layar termasuk navigasi melayang:
   - **1** Buat acara · **2** Susun agenda & timer · **3** Pilih & susun slide · **4** Rapikan
     tampilan & brand · **5** Siapkan media · **6** Tayangkan di layar · **7** Kendalikan dari HP
     (remote Wi-Fi) · **8** Undian, voting & skor (termasuk mode latihan) · **9** Tutup acara &
     simpan rekap (bagikan/CSV/cadangan).
2. Setiap langkah berisi **ringkasan**, **tindakan konkret bernomor**, dan **letak menunya**
   ("Menu: Beranda → Acara Baru"), plus bilah kemajuan, tombol **Sebelumnya/Lanjut**,
   **Lewati**, dan **Mulai pakai aplikasi** di langkah terakhir.
3. **Penanda lokal** (`first_run` SharedPreferences) — tidak menambah tabel/migrasi; panduan
   hanya muncul sekali per pemasangan, dan **tidak** muncul pada pembaruan APK biasa.
4. **Putar ulang** kapan saja: Pengaturan → Tentang → "Putar ulang panduan memulai" (muncul lagi
   saat aplikasi dibuka berikutnya). Berguna untuk melatih operator baru.
5. Panduan (GuideScreen) diperbarui dengan ringkasan 9 langkah tersebut.

### Iterasi 35 — Pemasangan APK yang Bisa Diperbarui & Diagnosis Versi
1. **Tanda tangan debug stabil (opsional)**: bila secret **`DEBUG_KEYSTORE_BASE64`** diisi, CI
   memulihkan `~/.android/debug.keystore` yang sama di setiap build sehingga APK baru bisa
   **dipasang sebagai pembaruan** di atas APK lama. Tanpa secret, setiap build memakai keystore
   acak milik runner → pemasangan pembaruan gagal (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`) dan
   pengguna harus menghapus aplikasi lama dulu.
2. **Job `release-apk` (opsional)**: bila secret `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`,
   `KEY_ALIAS`, `KEY_PASSWORD` diisi, CI membangun **APK rilis bertanda tangan** (R8 +
   shrinkResources) yang jauh lebih kecil dan cocok untuk distribusi. Bila belum diisi, job
   tetap **hijau** (langkah dilewati, ada pesan jelas).
3. **Info versi sebenarnya** di Pengaturan → Tentang: `VERSION_NAME`, `VERSION_CODE`, jenis build
   (debug/rilis), dan nama paket — memudahkan memastikan APK mana yang terpasang.
4. **Petunjuk pemasangan** langsung di aplikasi dan panduan: hapus versi lama, izinkan sumber
   tidak dikenal, Play Protect, ruang ≥ 300 MB, ekstrak ZIP artifact, serta waktu pasang
   1–2 menit untuk APK debug ±20 MB.
5. **Panduan membuat kunci debug stabil** (sekali saja):
   ```bash
   keytool -genkeypair -v -keystore debug.keystore -storepass android -keypass android \
     -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
     -dname "CN=Android Debug,O=Android,C=US"
   base64 -w0 debug.keystore   # tempel hasilnya ke secret DEBUG_KEYSTORE_BASE64
   ```

### Iterasi 34 — Kredensial Relay dari GitHub Actions + Tes Kredensial
1. **Kunci dari CI**: `app/build.gradle.kts` membaca `LAPORAN_APP_ID` / `LAPORAN_APP_KEY` dari
   Gradle property **atau environment** dan menuliskannya ke `BuildConfig.REPORT_APP_ID` /
   `BuildConfig.REPORT_APP_KEY` (`buildConfig = true`). Workflow `ci.yml` meneruskan keduanya
   dari `secrets` pada langkah build, tanpa pernah mencetak nilainya ke log.
2. **Isi otomatis, manual tetap menang**: saat aplikasi pertama dibuka, kredensial build dipakai
   **hanya bila** isian pengguna masih kosong — nilai yang pernah diisi manual tidak ditimpa.
3. **Petunjuk di Pengaturan**: menampilkan App ID bawaan build (App Key tidak pernah
   ditampilkan) atau memberi tahu bila build tanpa kredensial.
4. **Tombol "Tes kredensial"**: mengirim satu laporan uji kecil untuk memastikan pasangan kunci
   benar; hasilnya "Kredensial benar — …" atau "Kredensial gagal: …" (401/403 tidak diantrekan).
5. **Build lokal** tetap bisa memakai kunci tanpa menyentuh Git:
   `./gradlew assembleDebug -PLAPORAN_APP_ID=… -PLAPORAN_APP_KEY=…`.
6. Panduan diperbarui: kredensial dari CI, tes kredensial, dan arti galat 401/403.

### Iterasi 33 — Relay Tahan Gagal: Ulang Otomatis, Antrean Offline & Balasan Toleran
1. **Percobaan ulang** (`MAX_TRIES = 3`): kegagalan sementara (tanpa internet, timeout,
   HTTP 408/425/429/5xx) dicoba ulang dengan jeda 1,2 s lalu 2,4 s — memakai
   **`idempotency-key` yang sama** sehingga relay membuang duplikat.
2. **Antrean offline** (`PendingReports`, maks 20 laporan): laporan yang tetap gagal karena
   masalah sementara disimpan di `pending_reports.json`, lalu dikirim ulang **otomatis saat
   aplikasi dibuka** dan lewat tombol **"Kirim ulang"**. Kegagalan konfigurasi (fitur mati,
   App ID/Key kosong, isi kosong) **tidak** diantrekan agar tidak menumpuk sia-sia.
3. **Balasan relay toleran**: `{id}` / `{error}` sederhana maupun terbungkus
   `{ok,data:{id}}`, serta `message`/`detail` sebagai pesan galat — semua dibaca, jadi
   perbedaan kecil pada bentuk respons relay tidak memutus alur.
4. **Indikator antrean** di Pengaturan: "n laporan menunggu dikirim" + tombol kirim ulang,
   serta status hasil ("n laporan tertunda terkirim").
5. **Metadata `user-agent`** disertakan (`TanwirMajelisDisplay/<versi>`) untuk memudahkan
   penyaringan di sisi relay.
6. Panduan diperbarui: perilaku ulang-otomatis, antrean, dan arti jumlah laporan tertunda.

### Iterasi 32 — Laporan Bug & Kerusakan Lewat Relay
1. **Relay laporan** (`data/report/BugReportRelay.kt`): POST JSON ke
   `https://laporan.appwnr.workers.dev/api/v1/report` dengan header **`x-app-id`**,
   **`x-app-key`**, dan **`idempotency-key`** (UUID per kiriman, sehingga percobaan ulang tidak
   membuat laporan ganda). Badan laporan: `type`, `title`, `description`, `app_version`,
   `platform: android`, `metadata` (model perangkat, versi Android, sumber laporan).
2. **Kredensial tidak ditanam di kode**: App ID & App Key diisi pengguna di
   **Pengaturan → Relay laporan bug**, disimpan lokal (DB perangkat). Tanpa kredensial,
   tombol kirim menolak dengan pesan jelas.
3. **Kirim laporan kerusakan** satu ketukan: isi `crash_log.txt` dikirim apa adanya;
   sukses menampilkan `id` dari relay, gagal menampilkan pesan `error` dari server
   (atau `HTTP <kode>`).
4. **Kirim otomatis** (dapat dimatikan): saat aplikasi dibuka lagi setelah berhenti mendadak,
   laporan dikirim **sekali** — penanda `sent_millis` mencegah pengiriman berulang untuk
   laporan yang sama, tetapi laporan baru tetap terkirim.
5. **Laporan bug manual**: dialog "Laporkan bug / fitur tidak berfungsi" (judul + uraian
   langkah/pesan galat) untuk kasus fitur tidak bekerja tanpa crash.
6. **Offline-first dijaga**: seluruh kegagalan jaringan hanya menghasilkan pesan status;
   tidak ada exception yang dilempar ke UI. Privasi: hanya teks laporan + info perangkat,
   **tanpa** data acara, nama jamaah, atau isi media.
7. **DB v13**: kolom `reportEnabled`, `reportEndpoint`, `reportAppId`, `reportAppKey`,
   `reportAutoSend` pada `app_settings` (migrasi 12 → 13).
8. Panduan diperbarui: cara mengisi relay, apa yang dikirim, dan batas privasi.

### Iterasi 31 — Pengerasan Anti-Crash & Pemulihan Setelah Berhenti Mendadak
1. **Deteksi berhenti mendadak**: `CrashLogger` kini mencatat laporan sekaligus menyimpan
   penanda "sudah dilihat". Bila sesi sebelumnya berakhir karena kerusakan, dashboard menampilkan
   kartu pemulihan (merah lembut) berisi penjelasan bahwa data aman, tombol **Lihat laporan**
   (menuju Pengaturan → Laporan Kerusakan) dan **Tutup**.
2. **Pemutar media tahan berkas hilang**: `VideoLayer`/`AudioChip` memeriksa jalur berkas dan
   keberadaan file sebelum membangun ExoPlayer; pembuatan pemutar dibungkus `runCatching`, dan
   `release()` aman. Berkas yang dipindah/dihapus di luar aplikasi tidak lagi menjadi sumber
   crash — slide tetap tampil dengan latar saja.
3. **Indeks slide dijepit**: daftar slide bisa menyusut dari layar lain saat presentasi berjalan.
   `PlayerViewModel` menjepit indeks ke `lastIndex`, sehingga kanvas, remote, dan rekap tidak
   menunjuk slide yang sudah tidak ada.
4. **Tidak ada lagi `!!`**: penyimpan otomatis teks berjalan memakai `snapshotFlow { draft }
   .filterNotNull()`, menggantikan `draft!!`.
5. **Suara tidak sah tidak melempar**: `VoteCodec.addVote` mengabaikan indeks negatif (dulu bisa
   `IndexOutOfBoundsException`).
6. **Bagikan ringkasan aman**: `startActivity` pilihan berbagi dibungkus `runCatching` + Toast
   bila perangkat tidak punya aplikasi tujuan.
7. **Kunci filmstrip remote** memakai `index` (bukan `id`) sehingga data ganda dari JSON tidak
   memicu "key already used".
8. Panduan diperbarui: pemulihan setelah crash & perilaku media yang hilang.

### Iterasi 30 — Navigasi Melayang Modern & Grafik Berentang
1. **Navigasi melayang (floating pill)**: kapsul membulat dengan sudut 30 dp, bayangan lembut,
   dan pil penanda tujuan aktif yang melebar halus. Isinya **Acara · Studio · Media · Remote ·
   Atur**. Muncul dengan animasi naik-memudar, aman terhadap garis gestur
   (`navigationBarsPadding`), dan **hanya tampil di layar tingkat atas** — presentasi, editor,
   dan player tetap bersih tanpa gangguan.
2. **Satu kerangka navigasi**: `NavigationBar` lama di dashboard diganti kapsul bersama
   (`FloatingNavBar.kt`), sehingga perpindahan antar layar utama konsisten dan tidak menumpuk
   tumpukan kembali (`popUpTo(DASHBOARD) { saveState } + restoreState`).
3. **Anti tumpang-tindih**: tombol mengambang dashboard & pustaka media dinaikkan 78 dp agar
   tidak tertutup kapsul; konten NavHost diberi ruang bawah 86 dp saat kapsul tampil.
4. **Lebar aman untuk layar kecil**: ukuran pil & padding diringkas sehingga kelima tujuan tetap
   muat di layar 320 dp tanpa label terpotong.
5. **Grafik berentang**: chip **15 m / 30 m / 60 m** pada grafik "suara per menit" di dialog
   ringkasan player maupun dialog rekap acara.
6. Panduan diperbarui: isi navigasi melayang dan pilihan rentang grafik.

### Iterasi 29 — Grafik Partisipasi, Ringkasan di CSV & Pengingat Ekspor
1. **Grafik batang per menit** (`SparklineBars`, digambar langsung dengan Canvas, tanpa file
   gambar): memperlihatkan irama 30 menit terakhir di dialog ringkasan player maupun dialog
   rekap acara — langsung terlihat kapan penonton paling aktif memindai QR.
2. **Blok RINGKASAN di CSV**: setelah tabel utama, file berisi total suara, porsi suara dari
   HP penonton (`N (x%)`), suara panggung & remote, putaran roda, reset suara, perubahan skor,
   dan menit aktivitas — panitia tidak perlu menghitung manual.
3. **Pengingat ekspor**: bila rekap sesi belum diekspor, dialog ringkasan menampilkan
   peringatan dan tombol keluar berubah menjadi **"Keluar tanpa ekspor"** (tetap bisa ditekan,
   tanpa memaksa).
4. Data grafik & ringkasan memakai sumber yang sama (`GameRecap.votesPerMinute` & `stats`),
   jadi angka di layar dan di CSV konsisten.
5. Panduan diperbarui: arti grafik, isi blok RINGKASAN, dan pengingat ekspor.

### Iterasi 28 — Selesai Latihan, Statistik Partisipasi & Rekap per Rentang Waktu
1. **"Selesai latihan" satu ketukan**: lencana MODE LATIHAN kini bisa diketuk → dialog
   konfirmasi. Selesai latihan membuang seluruh nilai latihan (skor/roda/suara), mengembalikan
   layar ke slide 1, dan mengaktifkan penyimpanan normal lagi. Data acara tetap tidak tersentuh.
2. **Statistik partisipasi** di dialog ringkasan (player) dan dialog rekap (halaman acara):
   - jumlah suara masuk dengan pembagian **penonton web / panggung / remote operator**,
   - jumlah putaran roda, reset suara, dan perubahan skor,
   - menit aktivitas permainan serta **porsi suara dari HP penonton (%)**.
3. **Rekap per rentang waktu**: chip **Semua waktu / 10 / 30 / 60 menit** menyaring jejak aksi;
   baris hasil (undian & papan skor) tetap tampil karena mencerminkan keadaan terakhir.
4. Logika penyaring & statistik dipisah di `domain/GameRecap.kt` (`RecapRange`, `GameStats`,
   `filterRange`, `stats`) sehingga angka di dialog dan CSV selalu sejalan.
5. Panduan diperbarui: cara menutup latihan, arti statistik, dan penyaring waktu.

### Iterasi 27 — Mode Latihan, Rekap Berpenyaring & Jejak Aksi Ikut Dicadangkan
1. **Mode latihan (gladi bersih)**: ikon topi di bar kontrol presentasi. Saat aktif, semua
   hasil permainan (skor, roda, suara) hanya hidup di memori — **tidak disimpan**, tidak masuk
   jejak aksi, dan data acara asli tidak berubah. Lencana oranye **MODE LATIHAN · hasil tidak
   disimpan** tampil di layar, dan remote operator menampilkan penanda **Latihan**.
2. **Rekap berpenyaring**: dialog rekap (halaman acara maupun ringkasan di player) kini punya
   chip **Semua / Hasil / Jejak aksi / Undian / Voting / Papan skor**; ekspor CSV tetap memuat
   seluruh baris agar laporan tidak terpotong oleh penyaring tampilan.
3. **Jejak aksi ikut dicadangkan**: `game_actions` masuk `EventBackup` (JSON per acara) dan
   `FullBackup` (cadangan seluruh aplikasi, JSON & ZIP) — riwayat operator ikut berpindah saat
   acara dipulihkan ke perangkat lain.
4. **Tampilan latihan konsisten**: kanvas slide, panel operator, dan state remote memakai nilai
   latihan (`displaySlide`), sehingga apa yang dilihat panitia sama dengan yang tampil di TV.
5. Panduan diperbarui: mode latihan, penyaring rekap, dan cadangan jejak aksi.

### Iterasi 26 — Jejak Aksi Operator & Ringkasan Siap Dibagikan
1. **Jejak aksi permainan** (tabel `game_actions`, migrasi DB **v11 → v12**): setiap putaran
   roda, ulangan undian, tambahan suara (layar, remote, halaman penonton), reset suara, dan
   perubahan skor dicatat lengkap dengan **pelaku & waktu** (maks 300 aksi terbaru per acara).
2. **Nama operator remote ikut tercatat**: server remote menempelkan nama operator (dari
   pairing) ke setiap perintah, sehingga rekap menunjukkan siapa yang menekan tombol.
3. **CSV bertambah kolom**: *Waktu* (HH:mm aksi) dan *Operator/Pelaku*, plus baris bertipe
   **Aksi** di bagian bawah rekap — panitia bisa menelusuri urutan kejadian di panggung.
4. **Ringkasan acara siap dibagikan**: ikon grafik di layar presentasi kini punya tombol
   **Bagikan ringkasan** (teks ke WhatsApp/catatan) berisi durasi tayang, jumlah slide,
   agenda, dan hasil/jejak aksi.
5. **Keluar dari presentasi lewat ringkasan**: tombol keluar menampilkan ringkasan lebih dulu
   dengan pilihan **Keluar**, **Bagikan**, **Ekspor CSV**, atau **Tetap tayang** — tidak ada
   lagi keluar tidak sengaja.
6. **Remote operator** mendapat tombol **Ulangi** pada panel roda undian (perintah
   `wheel_reset`), sepadan dengan tombol di layar.
7. Jejak aksi ikut terhapus bersama acara (dan saat seluruh data dikosongkan), jadi tidak
   ada data menggantung.

### Iterasi 25 — Ringkasan Sesi, Port Voting, CSV Bertanggal
1. **Ringkasan acara di layar presentasi**: ikon grafik di bar kontrol membuka durasi tayang,
   posisi slide, jumlah butir agenda, serta hasil permainan (undian/voting/papan skor) —
   tanpa perlu keluar ke halaman acara. Tombol **Ekspor CSV** tersedia langsung dari dialog.
2. **Port & sakelar halaman voting** di Pengaturan → *Jaringan & voting*: halaman penonton
   bisa dimatikan, dan port bisa diganti (1024–65535) bila bentrok dengan aplikasi lain.
   Player otomatis menjalankan ulang server saat pengaturan berubah; alamat baru langsung
   ditampilkan pada kartu pengaturan.
3. **Migrasi DB v10 → v11**: kolom `app_settings.voteServerEnabled` dan `votePort`
   (default aktif & 8081) — data lama aman.
4. **CSV bertanggal**: kolom **Waktu Ekspor** (`yyyy-MM-dd HH:mm`) di setiap rekap agar
   laporan panitia punya jejak waktu.
5. Format CSV tetap BOM UTF-8 + sel dikutip aman (rapi di Excel/Sheets).

Catatan: rekap **belum** mencatat nama operator (data operator hanya ada di sesi presentasi,
tidak disimpan permanen) — ini kandidat iterasi berikutnya bila dibutuhkan.

### Iterasi 24 — Rekap Hasil, Ekspor CSV & Pengaturan Berkelompok
1. **Rekap hasil permainan** (menu ⋮ di halaman acara → "Rekap hasil permainan…"):
   pemenang undian, jumlah peserta, suara tiap pilihan voting beserta persentase, dan skor
   akhir papan skor — semua dihitung lokal dari slide acara.
2. **Ekspor CSV** lewat pemilih berkas Android (`rekap-<nama-acara>.csv`): berisi BOM UTF-8
   dan sel yang dikutip aman, jadi langsung rapi saat dibuka di Excel/Google Sheets.
3. **Tombol "Ulangi" pada roda undian** di panel operator: mengosongkan pemenang lama lalu
   memutar roda lagi dalam satu ketukan (tidak perlu menyunting slide).
4. **Halaman Pengaturan dikelompokkan**: *Tampilan & identitas* (tema, Brand Kit),
   *Data & penyimpanan* (batas media, backup/restore, cadangan otomatis, laporan kerusakan,
   reset), dan *Tentang aplikasi* — tidak lagi terasa seperti satu daftar panjang.
5. **Panduan** menambahkan langkah rekap + ekspor CSV dan penjelasan tombol Ulangi.
6. Logika rekap dipisah di `domain/GameRecap.kt` (murni, tanpa UI) sehingga format CSV dan
   hitungan persentase konsisten dengan yang tampil di layar.

### Iterasi 23 — Perbaikan Bug Permainan & Voting
1. **Roda undian kini selalu menunjuk pemenang yang benar.** Sudut roda diselaraskan dengan
   nama pemenang tersimpan (`WheelMath.angleFor`) setiap slide roda dibuka, setelah aplikasi
   dibuka ulang, dan setelah roda berhenti — dulu penunjuk bisa menempel di segmen lain
   sementara teks pemenang sudah tersimpan.
2. **Nama pemenang lama tidak lagi tampil saat roda berputar** — diganti teks "Memutar
   roda…" agar tidak terlihat seperti hasil baru.
3. **Total & persentase suara hanya menghitung pilihan yang tampil** (`VoteCodec.totalFor`),
   sehingga angka tidak "bocor" dari daftar pilihan lama yang pernah dihapus.
4. **Suara tidak hilang saat bersamaan**: ketukan di layar, remote operator, dan halaman web
   penonton yang datang hampir bersamaan kini dilindungi kunci (`synchronized`).
5. **Halaman voting tidak membuka server di thread UI** (Android melarang operasi jaringan di
   main thread). Port dibuka di thread latar dengan laporan hasil; tombol QR mencoba
   membuka ulang bila port sempat dipakai aplikasi lain.
6. **Penonton bisa memilih lagi setelah Reset**: status "sudah memilih" kini mengikuti server,
   bukan tersangkut di memori browser.
7. **Alamat voting kosong bila Wi-Fi belum tersambung** — dialog menjelaskan bedanya
   "server gagal dibuka" vs "Wi-Fi belum tersambung", bukan menampilkan `127.0.0.1`.
8. **Panel operator roda** menonaktifkan tombol Putar dan memberi petunjuk bila slide belum
   berisi nama peserta.
9. **Chip Brand Kit** tidak lagi tertimpa panel operator/filmstrip.

### Iterasi 22 — Voting Penonton dari HP Masing-Masing (Lokal)
Penonton kini bisa memilih sendiri, bukan hanya operator yang menekan tombol.
1. **Halaman voting di jaringan lokal**: saat Layar Presentasi dibuka, perangkat layar
   menjalankan server HTTP kecil di **port 8081** (tanpa dependensi baru, tanpa internet).
   Penonton membuka `http://<ip-hp-presentasi>:8081` di browser HP — tidak perlu memasang
   aplikasi.
2. **QR di layar**: tombol **QR penonton** di panel operator menampilkan QR + alamat; alamat
   yang sama juga tercetak kecil di slide voting agar terbaca dari kursi penonton.
3. **Satu perangkat satu suara**: token acak disimpan di browser penonton (`localStorage`);
   server menolak suara kedua dengan pesan "Suara Anda sudah tercatat". **Reset suara**
   mengosongkan hitungan sekaligus izin memilih.
4. **Hasil langsung**: halaman menampilkan bilah persen + jumlah suara, memperbarui tiap
   2 detik; layar TV ikut berubah seketika karena suara masuk lewat jalur yang sama dengan
   tombol operator.
5. **Remote operator** menampilkan alamat voting + tombol **QR penonton**, sehingga panitia
   bisa membagikan QR dari HP operator tanpa menyentuh layar utama.
6. **Panduan** mendapat seksi "Voting publik dari HP penonton" termasuk pemecahan masalah
   (Wi-Fi berbeda, AP isolation, port terpakai).

Batas yang tetap dijaga: halaman ini **hanya untuk Wi-Fi lokal** (bukan voting internet),
**tanpa** autentikasi penonton, dan Tanwir tetap **belum** menyiarkan langsung ke
YouTube/Facebook (RTMP).

### Iterasi 21 — Tata Letak Dijernihkan (Anti-Bingung)
Fokus: satu hal di satu tempat, tidak ada tombol ganda, dan panel operator tidak
mengacaukan tampilan yang ditonton jamaah.
1. **Panel permainan pindah ke bar bawah layar presentasi** — skor, roda, dan voting kini
   satu kartu ringkas bertanda **OPERATOR** di bawah (di atas filmstrip), bukan lagi
   bertumpuk dengan jam, agenda, dan timer di kiri atas. Panel ini **hanya muncul saat
   kontrol ditampilkan**, jadi tampilan TV/proyektor tetap bersih saat presentasi berjalan.
2. **Remote Control diberi strip status** di bawah judul: *Terhubung · Slide 3/12 ·
   Roda undian · Layar hitam* — operator tahu posisi kendali tanpa menggulir.
3. **Remote Control dikelompokkan** dengan label pemisah: **Layar TV** (pratinjau),
   **Pindah slide**, **Permainan di layar** (papan skor / roda / voting — otomatis sesuai
   slide aktif), **Kendali siaran**, dan **Bila perlu** (layar darurat).
4. **Dasbor tanpa tombol ganda**: bilah atas hanya berisi **Panduan** + menu
   (Remote Control, Theme Studio, Impor acara) karena Studio, Media, dan Pengaturan sudah
   ada di navigasi bawah. Daftar acara kini berjudul **"Acara saya"** dengan jumlah acara.
5. **Editor slide**: pilihan tata letak dipisah menjadi **"Tata letak dasar"** dan
   **"Permainan & live (bisa dijalankan dari remote)"**, sehingga roda undian dan voting
   tidak tercampur dengan pilihan Judul/Teks/Arab.
6. **Panduan** mendapat **"Alur kerja 5 langkah"** (buat → susun → sambungkan → jalankan →
   kendalikan) dan seksi **"Permainan di panggung"**; jumlah template bawaan tidak lagi
   disebut angka lama yang menyesatkan.

### Iterasi 20 — Roda Undian (Lucky Wheel) & Voting Penonton
Dua fitur permainan yang sebelumnya kosong kini berjalan penuh, **offline** dan bisa
dikendalikan dari HP presentasi maupun remote operator.
1. **Roda undian (layout `WHEEL`)**: roda 8 warna berpenunjuk tetap di atas, daftar peserta
   diambil dari isi slide (satu nama per baris). Ketuk **Putar** — roda berputar 4–6 putaran
   dengan perlambatan halus (±2,6 detik), lalu nama pemenang otomatis muncul besar di layar,
   terkirim ke TV, dan **tersimpan di slide** (`source`), jadi tahan aplikasi ditutup.
2. **Voting penonton (layout `VOTE`)**: pertanyaan + hingga 6 pilihan (A, B, C, …). Setiap
   ketukan menambah satu suara; bilah hasil, persentase, dan jumlah suara tampil langsung di
   TV. Hitungan disimpan offline di slide (kolom `voteCounts`), dengan tombol **Reset suara**
   untuk memulai sesi baru.
3. **Kendali dari remote operator**: panel **Roda undian** (tombol putar + status "Roda
   berputar…" + nama pemenang) dan panel **Voting penonton** (tombol +1 per pilihan, bilah
   hasil, reset) muncul otomatis saat slide aktif berlayout roda/voting. Perintah protokol
   baru: `wheel_spin`, `vote`, `vote_reset`.
4. **Editor slide**: chip tata letak **Roda undian** & **Voting**, bidang peserta/pilihan,
   bidang pemenang, serta info hitungan suara + reset — semua penyuntingan tanpa koneksi.
5. **Migrasi DB v9 → v10**: kolom `slides.voteCounts` (CSV) ditambahkan, aman untuk data lama
   (default kosong). Cadangan acara ikut menyimpan hasil undian & suara.
6. **Template bawaan baru**: *Undian Berhadiah* dan *Voting Penonton* (kategori baru
   "Undian & Voting" di Tanwir Live Studio) — panitia bisa langsung pakai tanpa menyusun slide.
7. Matematika roda & pengodean suara diuji terpisah di `domain/GameMath.kt`
   (`WheelMath`, `VoteCodec`) sehingga hasil putaran dan hitungan suara konsisten.

### Iterasi 19 — Penyempurnaan Interaksi & Konsistensi
1. **Umpan balik haptic** pada tombol timbul, kartu yang bisa diketuk, dan tombol ikon
   (getaran ringan `TextHandleMove`; tanpa izin tambahan) — aksi terasa seperti tombol fisik.
2. **Target sentuh 48 dp** untuk seluruh tombol (SoftButton & SoftIconButton) sesuai panduan
   aksesibilitas Android — nyaman ditekan di HP.
3. **Animasi transisi**:
   - antar layar: masuk dari kanan + memudar, kembali dengan arah sebaliknya (180–220 ms);
   - antar tab Agenda/Slide/Teks Berjalan: fade + geser halus;
   - daftar acara: item muncul/hilang beranimasi (`animateItem`).
4. **Mode gelap dipoles**: gradasi permukaan tombol/kartu menyesuaikan kecerahan
   (highlight 8% pada gelap, 16% pada terang) agar tidak pudar atau berkabut.
5. **Bilah sistem mengikuti tema aplikasi**: warna ikon status bar & navigation bar
   dihitung dari tema Tanwir (bukan tema sistem), termasuk saat mode gelap dipaksa.
6. **Panduan** mendapat bagian "Tampilan & tema (Soft Tactile 3D)".
7. **Kendali skor dari remote**: HP operator kini bisa menambah/mengurangi skor papan skor
   (protokol `score` + angka skor terkirim ke remote), jadi game show bisa dijalankan
   tanpa menyentuh HP presentasi.
8. **Pengaman hapus**: dialog hapus acara menawarkan **Arsipkan** (data tersimpan,
   bisa dikembalikan) selain hapus permanen.
9. **Pratinjau tema langsung** di Theme Studio: setiap kartu tema menampilkan permukaan,
   contoh teks, dan tombol timbul dengan palet tersebut, plus penanda "Tema resmi".

### Iterasi 18 — Tema Resmi "Soft Tactile 3D" + Panduan Koneksi Bergambar
1. **Soft Tactile 3D menjadi tema default resmi Tanwir** (preset pertama, aktif saat
   aplikasi dibuka). Palet: Soft White `#F7F8F4`, Ivory Sage `#E7EDE3`, Emerald
   `#1E7A57`, Deep Forest `#16241C`, aksen emas dari Brand Kit. Radius 22 dp, kedalaman 9 dp.
   Instalasi lama yang masih memakai tema default lama (emerald) ikut dipindahkan lewat
   **migrasi DB v8 → v9** — tema pilihan pengguna sendiri tidak pernah ditimpa.
2. **Komponen tombol timbul 3D** (`SoftButton`, `SoftCard`, `SoftIconButton`, `SoftBadge`):
   permukaan bergradasi + bayangan lembut, dan **turun saat ditekan** (pressed state) seperti
   tombol fisik. `PrimaryButton`/`SecondaryButton`/`SectionCard` di seluruh aplikasi otomatis
   memakai gaya ini, sehingga Dashboard, Studio Objek, Player, Remote, Media Library,
   Pengaturan, dan Live Studio konsisten.
3. **Tata letak dirapikan**: jarak ganda di daftar acara dibuang (padding hanya dari daftar),
   kartu acara & kartu "lanjutkan acara terakhir" memakai `SoftCard` dengan klik penuh.
4. **Panduan koneksi bergambar** (dibuat vektor di aplikasi, tajam di semua layar & offline):
   - **HP → TV lewat HDMI** (adaptor USB-C)
   - **Layar eksternal** (TV berisi slide, HP jadi konsol)
   - **Nirkabel Cast / Miracast**
   - **Remote operator lewat QR + kode 6 digit**
   - **Overlay siaran ke OBS** (window/virtual camera)
   - **Android TV / TV Box dengan D-pad**
   Setiap gambar menampilkan perangkat asal → penghubung → perangkat tujuan dengan animasi
   aliran, langkah bernomor, dan info tersembunyi.
5. Ditambahkan bagian **"Catatan penting soal siaran langsung"** di panduan: Tanwir menyiapkan
   tampilan siaran, pengiriman ke platform dilakukan OBS/platform.

### Iterasi 17 — Tanwir Live Studio (Live Kajian, Webinar, Game, Overlay)
1. **Hub "Tanwir Live Studio"** (ikon TV di dashboard + item menu): kategori
   **Live Kajian, Webinar, Game & Quiz, Game Show, Broadcast Overlay** dengan pratinjau
   hidup 16:9 (slide berganti otomatis, bisa dijeda) dan tombol *Buat acara dengan template ini*
   → template langsung terpilih di form acara.
2. **4 layout live/game baru** (skema DB **v8**, migrasi 7→8):
   - **QR** — tautan siaran/grup/formulir menjadi QR besar di layar (dibuat offline).
   - **Hitung Mundur** — sisa hari/jam/menit/detik menuju waktu target, real-time.
   - **Papan Skor** — dua tim + skor besar; operator bisa menambah/mengurangi skor
     **langsung dari layar player** saat acara berlangsung.
   - **Kuis** — pertanyaan + 4 pilihan (A–D) dengan kunci jawaban yang disorot.
3. **Template baru (21 → 33)**: Islamic Live, YouTube Live, Facebook Live,
   Webinar Panel (Zoom/Meet), Quiz Islami, Tebak Ayat, Cerdas Cermat,
   Game Show Scoreboard, Countdown & Aturan Lomba, Broadcast Overlay (OBS),
   Lower Third Pro, QR & Info Sosial.
4. **Fitur live yang sudah berjalan** dan kini terdokumentasi di layar: lower third,
   running text, timer pemateri, agenda live, QR display, brand kit, multi scene,
   papan skor, hitung mundur, kuis.
5. **Posisi jujur soal streaming** (ditampilkan di Studio + README): Tanwir membuat
   **tampilan siaran** yang dapat ditangkap OBS (Virtual Camera / window capture) atau
   dipasang ke TV lewat **layar eksternal**. Pengiriman video ke YouTube/Facebook
   dilakukan OBS/platform — Tanwir **belum** menyiarkan langsung sendiri.
   Rencana lanjutan: integrasi streaming langsung (RTMP) sebagai tahap terpisah.

### Iterasi 16 — Perbaikan "Tambah Font Gagal" + 3 Font Baru
Penyebab nyata ditemukan dan diperbaiki semua:
1. **Batas font ikut batas media besar** — pada HP yang ruang bebasnya lebih kecil dari
   cadangan sistem (2 GB), batas per-berkas menjadi **0**, sehingga *semua* impor font
   ditolak ("Ruang penyimpanan tidak cukup"). Kini font punya jalur batas sendiri
   (`fontLimitBytes` = min(100 MB, ½ ruang bebas)) — tetap tidak menghabiskan cadangan sistem.
2. **MIME tidak dikenali** — banyak pemilih dokumen Android melaporkan `.ttf/.otf` sebagai
   `application/octet-stream`/`application/vnd.ms-opentype`. Deteksi kini memakai MIME **dan**
   nama berkas (`FontFile.looksLikeFontName`), dengan daftar MIME font yang jauh lebih lengkap.
3. **Berkas tersimpan dengan ekstensi salah** (`.bin`) sehingga tidak dikenali sebagai font.
   Ekstensi kini diambil dari nama aslinya.
4. **Validasi isi berkas** (magic bytes `0x00010000`/`OTTO`/`true`/`ttcf`) — berkas rusak atau
   halaman galat HTML tidak lagi tersimpan sebagai "font"; WOFF/WOFF2 ditolak dengan pesan jelas.
5. **Unduhan font memakai 3 cermin** (jsDelivr → GitHub raw → cermin jsDelivr kedua) dengan
   pindah otomatis bila satu diblokir/lambat — relevan untuk jaringan yang memblokir GitHub raw.
6. **Panel font lebih informatif**: progres %, status gagal + tombol **Coba lagi** tanpa menutup
   panel, tombol **Unduh semua**, serta pemilih berkas `.ttf/.otf` dari HP yang menerima semua
   jenis berkas (`*/*`) lalu divalidasi isinya.
7. **3 font Arab baru**: Katibeh, Aref Ruqaa, Harmattan → total **11 font unduhan** + 6 bawaan.

### Iterasi 15 — Galeri Template + Pratinjau Hidup, Bottom Sheet, Font Unduhan
1. **21 template acara** (naik dari 13): gaya tampilan (Emerald, Luxury Gold, Modern
   Minimal, Classic Islamic, Modern Neon, Elegant, Pesantren, Seminar, Live Broadcast),
   momen keislaman (Ramadan, Isra Mikraj, Maulid), **Haul Akbar, Tabligh Akbar,
   Walimah & Resepsi, Aqiqah & Syukuran, Khataman Al-Qur'an, Haflah & Wisuda Santri,
   Milad Majelis, Tahlil & Doa Bersama**. Template baru otomatis muncul di instalasi lama
   (seed bertahap per-id; template kustom pengguna tidak pernah ditimpa).
2. **Galeri template dengan pratinjau hidup** (bottom sheet): kartu template, filter
   kategori, pratinjau besar 16:9 yang **berganti slide otomatis** memakai mesin render
   yang sama dengan layar presentasi, bisa dijeda, plus jumlah slide & agenda.
3. **Bottom sheet di seluruh alur penting**: pemilih tata letak slide (kartu ikon 2 kolom),
   galeri template, dan pemilih font — menggantikan dialog sempit yang berdesakan.
4. **Info tersembunyi per fungsi**: setiap kontrol penting punya tombol "Info" mungil (ⓘ)
   yang membuka 1–2 kalimat penjelasan, sehingga layar tetap bersih.
5. **Tata letak dirapikan**: komponen `FormGroup` (panel lembut + judul + info) dengan
   jarak konsisten 18/10 dp dipakai di form acara; header bagian seragam (`SectionHeader`).
6. **Font: 6 pilihan bawaan** (Ikut Tema, Sans, Serif/Naskh, Monospace, Cursive, Condensed)
   + **8 font unduhan dalam aplikasi** dari Google Fonts (Amiri, Scheherazade New, Lateef,
   Noto Naskh, Reem Kufi, Noto Kufi, El Messiri, Cairo) dengan progres unduh, status
   terpasang, hapus font, dan opsi TTF/OTF dari HP. Setelah diunduh → 100% offline, dan
   font ikut terpakai di semua layout (judul, teks, Arab, kutipan, lower third siaran).

### Iterasi 14 — Paket Siaran Live ala TV Berita
1. **Layout "Siaran (Lower Third)"** — slide baru ala berita TV: bar aksen + kicker
   "LIVE • …" + judul topik + nama pembicara di **kiri-bawah layar**, latar panel
   semi-transparan — pas untuk menampilkan identitas pemateri saat acara berjalan.
2. **Template "Live Broadcast (Lower Third)"** — template acara khusus siaran langsung:
   slide judul, lower-third topik/pemateri, lower-third sesi tanya-jawab, dan doa penutup.
3. **Layar darurat bergaya breaking news** — overlay darurat kini punya **bar merah
   "SIARAN DARURAT"** di bawah layar dengan pesan **berjalan (marquee)**, tetap tampil
   penuh di layar utama & layar eksternal.
4. Pratinjau remote merender lower-third; label layout konsisten di daftar slide & remote.
5. Pengingat: **running text** multi-pesan (arah/kecepatan/ukuran/warna/posisi/opasitas/
   penjadwalan) sudah tersedia sejak awal — kombinasi ticker + lower third menghasilkan
   tampilan siaran berita pada acara langsung.

### Iterasi 13 — CI GitHub Actions (kompilasi nyata + APK artefak)
1. **Workflow CI** (`.github/workflows/ci.yml`) berjalan pada setiap push & pull request:
   - **Job 1 — pemeriksaan statis**: `tools/check_kotlin.py` (struktur + linter semantik).
   - **Job 2 — build nyata**: JDK 17 (Temurin), validasi wrapper Gradle, cache
     dependensi, lalu **`./gradlew assembleDebug`** dengan Android SDK di runner.
2. **APK debug diunggah sebagai artefak** setiap build (retensi 14 hari) — bisa diunduh
   langsung dari tab Actions untuk dicoba di HP tanpa perlu build lokal.
3. **Status: HIJAU** ✅ — kompilasi nyata berhasil (`tanwir-studio-debug-apk`,
   ±21,8 MB). Error Gradle otomatis dilaporkan sebagai anotasi check-run.
4. **~18 bug laten ditangkap & diperbaiki** oleh kompilasi nyata (semua tersisa dari
   iterasi sebelumnya): paket `Lifecycle`/`SavedStateRegistry`/`Shapes` yang salah,
   `setViewTree*Owner` (API extension, bukan objek), benturan setter JVM
   (`setX` vs `var x private set`), snapshot undo/redo `List<Any>`, signature
   `PropertySlider`, dan ±12 import hilang.

### Iterasi 12 — Perburuan Bug (linter diperluas + audit logika)
1. **Linter diperluas** — sekarang juga memverifikasi unit (`dp`/`sp`), `roundToInt`,
   `ContentScale`, `File`, `StatFs`, `Uri`, gestur (`detectTapGestures`,
   `detectHorizontalDragGestures`), `onSizeChanged`, `CircleShape`, `graphicsLayer`,
   `clip`, `AsyncImage` (Coil), dan `LinearProgressIndicator`.
2. **Bug nyata ditemukan & diperbaiki**:
   - `AsyncImage` di Studio Objek dipakai **tanpa import Coil** (render gambar objek
     tidak akan terkompilasi).
   - **Seretan keyframe bisa melompat**: base waktu dibaca dari closure usang saat
     drag berulang — kini dibaca dari holder state yang selalu segar.
   - **`Animatable(0)` bertipe Int** di jalur keyframe player — overload satu argumen
     untuk Int tidak dijamin; diamankan ke Float + `roundToInt` (import ditambahkan).
3. **Audit yang bersih**: wrapper objek terkunci `key(id+slideKey)` → animasi & keyframe
   replay per slide; call-site `QrPairing.payload`, `ComposablePresentation`,
   `SlidePreviewBox(playMedia)`, `vm.delete(item){}` semuanya cocok dengan definisi;
   `rememberNowMillis` terdefinisi & ter-import; `SettingsRepository.observe()` dan
   `getSnapshot()` valid; entity/migrasi v7 selaras.

### Iterasi 11 — Audit Menyeluruh & Linter Statis (kualitas kode)
1. **Linter semantik `tools/check_kotlin.py`** — pemeriksa statis buatan sendiri yang
   kini menjadi **gerbang wajib sebelum commit**: keseimbangan kurung, import ganda,
   simbol/extension dipakai tanpa import, ikon Compose tanpa import, dan pola runtime
   umum (collectAsStateWithLifecycle, getValue/setValue, Toast, tween, dll.).
2. **8 cacat laten ditemukan & diperbaiki** sebelum sempat gagal kompilasi:
   `evaluateAt` (Common), `AutoBackup` (SettingsViewModel), `Icons.Filled.Image`
   (Common), `collectAsStateWithLifecycle` (RunningTextTab), `decodeFromString`
   (SlideObjects), **`EventTemplateEntity`** (Repositories — cacat lintas-iterasi),
   dan lainnya.
3. **Risiko lama tertutup**: dependency `material-icons-extended` terverifikasi ada
   di `libs.versions.toml` + `app/build.gradle.kts` (dipakai ikon-ikon pustaka besar).
4. **Dokumentasi pengembang** (bagian bawah README): cara build debug/release,
   struktur paket, port & protokol remote, dan riwayat migrasi basis data.

### Iterasi 10 — Penyempurnaan Akhir: Scene di Remote/TV, Animasi Grup, Statistik
1. **Kendali scene dari remote (Tahap 7)** — kartu timer di Remote kini menampilkan
   **scene aktif** dan tombol **"Scene berikutnya"** (perintah `scene_next`): lompat
   langsung ke slide dengan label scene berbeda — pergantian bagian acara satu ketukan.
2. **Scene tampil di TV** — layar eksternal menampilkan chip "Scene: …" di bawah kartu
   agenda aktif, konsisten dengan remote.
3. **Animasi grup (Tahap 4)** — tombol **"Salin animasi & keyframe ke grup"**: seluruh
   anggota grup ikut animasi masuk dan keyframe pemimpinnya, **posisi relatif dijaga**
   (keyframe digeser sesuai selisih posisi anggota).
4. **Statistik lengkap** — Pengaturan kini juga menampilkan jumlah **pustaka Islami**
   dan **template tersimpan**.

### Iterasi 9 — Cadangan Otomatis Harian, Kategori Kustom, Pencarian Pustaka, Transisi Scene, Panduan
1. **Cadangan otomatis harian (Tahap 1)** — sakelar di Pengaturan: saat aplikasi dibuka,
   salinan lengkap disimpan ke penyimpanan internal (maks 3 terbaru, interval 24 jam).
   Tersedia tombol **Pulihkan Cadangan Terakhir** (dengan konfirmasi) — keselamatan data
   tanpa internet.
2. **Kategori media kustom (Tahap 6)** — chip **"Lainnya…"** di Media Library membuat
   kategori sendiri (mis. "Alat Panggung"); kategori kustom yang sudah ada ikut tampil
   sebagai chip filter.
3. **Pencarian Pustaka Islami (Tahap 6)** — dialog pustaka kini punya kotak pencarian
   (judul, kategori, latin, terjemah) dengan pesan "tidak ada yang cocok".
4. **Transisi antar-scene (Tahap 7/4)** — saat slide berikutnya punya **label scene
   berbeda**, pemutar memakai transisi khusus pergantian scene (lebur + zoom halus),
   mengesampingkan transisi per slide — penanda visual antar bagian acara.
5. **Panduan penggunaan offline** — layar **Panduan** (ikon buku di dasbor & menu):
   mulai cepat, tayang ke TV, pairing remote, batas media adaptif, cadangan, dan
   kendali saat acara berjalan — operator baru bisa belajar tanpa internet.

### Iterasi 8 — Cadangan ZIP (media lengkap), Crash Log, Keyframe Visual, R8
1. **Cadangan ZIP lengkap** — satu berkas ZIP berisi `backup.json` (seluruh basis data,
   kini termasuk metadata media) **+ seluruh berkas media** (gambar/video/audio/font) —
   pindah perangkat tanpa kehilangan media, tetap 100% offline.
2. **Restore ZIP aman & adaptif** — berkas diekstrak dulu ke penampungan sementara,
   **ruang diperiksa dengan batas adaptif** (cadangan sistem dijaga) SEBELUM diterapkan,
   basis data dipulihkan **atomik**, baru berkas dipindahkan ke folder media. Metadata
   media digabung tanpa menggandakan berkas yang sudah ada.
3. **Garis waktu keyframe visual** — panel keyframe kini punya **rel dengan titik yang
   bisa diseret** untuk mengubah waktu keyframe; ketuk rel untuk melompat ke waktu
   pratinjau; penanda garis menunjukkan posisi pratinjau; urutan dirapikan otomatis
   setelah seretan selesai (masuk undo).
4. **Laporan Kerusakan (crash log) offline** — uncaught exception dicatat ke berkas
   internal (maks ~200 KB); di Pengaturan ada kartu "Laporan Kerusakan" dengan tombol
   **Salin** (bagikan ke pengembang) dan **Hapus** — tanpa layanan cloud apa pun.
5. **Build release diperkuat (Tahap 8)** — **R8 minify + shrink resources** diaktifkan
   dengan aturan proguard untuk kotlinx.serialization/zxing (protokol remote, backup,
   dan objek slide tetap aman saat diobfusksi).

### Iterasi 7 — Adaptive Media Limit (batas mengikuti ruang HP, bukan angka tetap)
1. **Batas impor adaptif** — per berkas dihitung dari ruang HP: **ruang bisa dipakai =
   ruang bebas − cadangan sistem**. Mode **Otomatis**: satu berkas maksimal ½ ruang bisa
   dipakai, dibatasi batas keamanan yang dapat dikonfigurasi (bawaan 4 GB — video bisa GB
   di HP besar). Mode **Manual**: pengguna menetapkan sendiri batas per berkas.
2. **Ruang cadangan sistem selalu dijaga** — impor tidak akan pernah menghabiskan cadangan;
   pemeriksaan dilakukan **sebelum** impor (ukuran berkas via penyedia konten) **dan saat**
   penyalinan (berkas yang melewati batas dihentikan di tengah jalan & dihapus, tidak
   meninggalkan sampah).
3. **Pemeriksaan pra-impor dengan peringatan** — sebelum proses dimulai, setiap berkas
   diperiksa (jenis, ukuran, batas). Berkas yang tidak lolos ditampilkan dengan alasannya;
   pengguna bisa **"Impor yang Lolos"** atau batal.
4. **Font Arab** — validasi format (MIME font) + cap ukuran khusus 100 MB.
5. **Indikator & peringatan** — bilah penggunaan penyimpanan + angka (kapasitas, bebas,
   cadangan, bisa dipakai, media, batas per berkas) di Pengaturan; peringatan **"⚠ Hampir
   penuh"** di Media Library & Pengaturan bila ruang bisa dipakai < 500 MB.
6. **Hapus media tidak terpakai** — mendeteksi berkas yang **tidak** dirujuk slide (gambar,
   objek, video, audio, font), logo acara, atau Brand Kit, lalu menghapusnya dengan
   konfirmasi (jumlah + ukuran dibebaskan).
7. **Proteksi media terpakai** — penghapusan satu berkas **ditolak dengan alasan** bila
   masih dipakai slide/acara/brand.
8. **Pengaturan batas** di layar Pengaturan: mode, batas manual, batas maksimum keamanan,
   dan besar cadangan sistem (MB) — semuanya tersimpan & langsung berlaku.

### Iterasi 6 — Keyframe, Scene Manager, Pratinjau Remote Realistis, Manajemen Media, Rilis
1. **Keyframe animasi (Tahap 4/P2)** — tiap objek punya **garis waktu keyframe** (0–15 s):
   geser slider waktu, atur posisi/rotasi/opasitas, tambahkan keyframe; di layar presentasi
   objek **bergerak mengikuti interpolasi** antar keyframe (menggantikan animIn).
2. **Scene manager dasar (Tahap 7/P2)** — tiap slide bisa diberi **label scene**
   ("Opening", "Tausiyah", "Doa"); label tampil di daftar slide dan di remote.
   Gabungan scene + tautan agenda = pergantian tampilan otomatis.
3. **Grup lanjutan** — tombol **"Terapkan gaya teks ke seluruh grup"** (warna, ukuran,
   tebal/miring, perataan ikut disamakan).
4. **Pratinjau remote realistis (Tahap 2)** — RemoteSlide kini membawa warna & isi
   ringkas slide asli; pratinjau di HP operator dirender sebagai **mini-slide 16:9**
   sesuai warna latar/aksen/teks dan tata letak slide berjalan + label scene.
5. **Manajemen media (Tahap 3)** — **Ganti Nama** dan **Duplikat** berkas langsung dari
   dialog pratinjau Media Library.
6. **Pratinjau video/audio di editor (Tahap 3)** — tombol **"Mainkan media"** di editor
   slide memutar video/audio langsung pada pratinjau.
7. **Pustaka Islami diperluas** — +5 konten (doa sebelum/sesudah makan, doa naik kendaraan,
   QS Hud:112, doa keluarga sakinah QS Al-Furqan:74) — total 19 konten bersumber.
8. **Tahap 8 — rilis** — konfigurasi **signing release**: buat `keystore.properties`
   (di luar Git) → `./gradlew assembleRelease` menghasilkan APK bertanda tangan.
   `keystore.properties`, `*.jks`, `*.keystore` dikecualikan dari Git.

## Untuk Pengembang

**Build** — butuh Android Studio Rabbit (AGP 9.5.3, Gradle 9.9.4, built-in Kotlin/KGP 2.2.10, JDK 27):
- Debug: `./gradlew assembleDebug`
- Release: buat `keystore.properties` di akar repo (di luar Git):
  `storeFile=…`, `storePassword=…`, `keyAlias=…`, `keyPassword=…`, lalu
  `./gradlew assembleRelease` (R8 + shrink resources aktif).
- Pemeriksaan statis (dipakai sebelum setiap commit): `python3 tools/check_kotlin.py`
- Uji tampilan lanskap di HP sendiri (opsional, butuh `adb`):
  `bash tools/uji_lanskap.sh --posisi kiri --tersembunyi` (opsi `--posisi`, `--folder`)
- Pemeriksaan rantai versi JDK/Gradle/AGP (dijalankan juga oleh CI):
  `python3 tools/check_build_chain.py`
- Pemeriksaan rantai migrasi Room (dijalankan juga oleh CI):
  `python3 tools/check_migrasi.py`
- Pemeriksaan warna tema — menolak warna literal di layar bertema (dijalankan juga oleh CI):
  `python3 tools/check_warna_tema.py` (opsi `--daftar`, `--self-test`)
- Pemeriksaan paritas perintah remote — setiap perintah wajib ditangani layar dan terdaftar
  (dijalankan juga oleh CI): `python3 tools/check_paritas_remote.py`
- Keystore debug stabil ada di `debug-keystore.p12` (PKCS12, alias `androiddebugkey`,
  sandi `android` — sama seperti keystore debug bawaan Android Studio). Dibuat ulang dengan
  `python3 tools/make_debug_keystore.py`. Keystore **rilis** tetap tidak boleh masuk Git.

**Struktur paket** (`app/src/main/java/com/tanwir/studio/`):
- `data/local` — Entities, Daos, AppDatabase (**v17**, migrasi berlapis v1→v17,
  dijaga `tools/check_migrasi.py`)
- `data/repository` — 9 repositori + EventOps + BackupManager
- `data/seed` — 12 template bawaan + 19 konten Islami
- `domain` — SlideObjects (objek bebas + keyframe), palet/template, util warna
- `remote` — QrPairing (payload `tanwir-studio://pair`), Discovery (UDP),
  RemoteProtocol (JSON TCP), RemoteServer/RemoteClient
- `ui` — dashboard, detail (agenda/slide/teks berjalan), editor (slide & studio objek),
  player (presentasi + layar eksternal), remote, settings, media, theme, guide, nav, common
- `util` — MediaStorage & StoragePolicy (batas adaptif), ArchiveBackup, AutoBackup,
  CrashLogger, NetworkUtils, Format, HijriDateFormatter
- `di` — AppContainer (graph dependensi manual)

**Port & protokol**:
- **57823/TCP** — server remote di perangkat layar; perintah JSON
  (`{"cmd":"next","code":"123456","who":"Operator"}`), PAIR gate per klien.
- **57824/UDP** — broadcast discovery tiap 2 detik (tanpa kode pairing).
- QR pairing membawa `tanwir-studio://pair?ip=<ip>&port=<port>&code=<kode6digit>`.

**Konvensi penting**: posisi/ukuran objek dinormalisasi 0..1 terhadap kanvas;
auto-save = `LaunchedEffect` + `snapshotFlow` + debounce; undo/redo via tumpukan
snapshot per gesture; semua protokol/backup memakai kotlinx.serialization;
batas media dihitung dari ruang HP (cadangan sistem dijaga, lihat `StoragePolicy`).

## Rencana Iterasi Berikutnya

1. **Tahap 8 — uji rilis** — build `assembleRelease` bertanda tangan dengan R8 aktif,
   uji kebocoran memori (ExoPlayer di slide video), dan distribusi APK.
2. **Tahap 2 — uji lapangan** — HDMI, rotasi, screen-off, koneksi putus, dan performa
   di perangkat kelas bawah.
3. **Tahap 4 — penyempurnaan keyframe** — keyframe opacity/rotasi langsung dari garis
   waktu, keyframe grup, dan transisi antar-scene khusus.
4. **Tahap 6 — media lanjutan** — kategori kustom, pencarian konten Islami, dan mode
   gelap penuh untuk TV.
5. **Penyempurnaan kamera** — pilih kamera depan/belakang dari HP 2, ukuran/posisi jendela,
   mode cermin, dan peningkatan kualitas saat Wi-Fi lega.
6. **Unit test JVM pertama** — uji migrasi Room, `StoragePolicy`, `HijriDateFormatter`,
   dan codec slide agar CI punya job test nyata.

### Iterasi 56 — Wajah baru: logo tajam, ikon modern, splash premium, panduan berilustrasi
1. **Logo digambar ulang, tidak lagi "ditempel" sebagai raster besar.** Ikon aplikasi
   kembali ke **emblem saja** (emblem + play) di latar hitam — pada 48 dp tulisan
   "TANWIR STUDIO" memang tidak terbaca, jadi nama brand kini **tipografi** di dalam
   aplikasi (`TanwirWordmark`): TANWIR tebal + garis aksen + STUDIO + Arab تنوير +
   tagline, bukan gambar. `logo_lockup.webp` dihapus supaya tidak ada aset buram sisa.
2. **Ikon aplikasi semua ukuran** (mdpi–xxxhdpi, bulat, adaptif, monokrom) dibangkitkan
   ulang dari `image/logo.png` dengan margin aman 10–20 % sehingga tidak terpotong
   masker peluncur maupun ikon bertema.
3. **Splash screen premium** (`ui/common/SplashScreen.kt`): pendar emas+biru, dua busur
   orbit berputar, lambang masuk dengan pegas, kilau melintas, wordmark bertingkat,
   titik memuat; selesai sendiri 1,9 detik atau diketuk. Seluruhnya Canvas + teks
   (tanpa animasi GIF/video), jadi ringan dan tajam di semua kerapatan layar.
4. **Navigasi bawah modern** (`FloatingNavBar.kt`): pil aktif bergradasi, ikon `Outlined`
   → `Rounded` saat aktif, ikon membesar dengan pegas, label melebar, haptik. Tinggi
   bar menyesuaikan orientasi (58 dp lanskap / 76 dp tegak) agar layar mendatar tidak
   kehabisan ruang.
5. **Bug gulir saat auto-rotasi diperbaiki**: `MainActivity` memakai `configChanges`
   (orientasi, ukuran layar, uiMode, fontScale, keyboard) + `adjustResize`, sehingga
   rotasi tidak lagi membuat ulang seluruh layar dan posisi gulir tidak "terkunci".
6. **Panduan berilustrasi vektor** (`ui/guide/IlustrasiPanduan.kt`): 12 animasi Canvas
   (acara, agenda, slide, media, remote, timer, undian, skor, laporan, kamera, running
   text, cadangan) dipasang di halaman Panduan **dan** di 9 langkah panduan awal,
   sehingga tiap langkah memperlihatkan hasilnya di layar, bukan hanya teks.
7. **Bagian baru "Tampil tanpa proyektor — cukup 3 HP"**: susunan HP 1 layar, HP 2
   remote, HP 3 kamera, semuanya lewat Wi-Fi lokal tanpa internet.
8. **Running text didesain ulang** (`MarqueeBanner`): kapsul bersudut membulat dengan
   gradasi latar pilihan pengguna, garis tepi aksen, chip "INFO", tepi kiri/kanan
   memudar, teks SemiBold berjarak huruf halus, dan jeda antar pesan tetap dihormati.
9. Versi naik ke **0.2.7 (versionCode 9)**.

### Iterasi 57 — Remote yang benar-benar terkendali (jawaban atas isu #10, #11, #12)
1. **Bukti terima perintah.** Setiap tombol remote kini membawa nomor urut
   (`RemoteCommand.seq`); layar mengembalikan nomor itu (`RemoteState.seq`) setelah
   perintahnya dijalankan. Banner di bawah tab layar menampilkan hasilnya:
   `Slide berikutnya ✓ diterima layar · 24 ms`, atau
   `Perintah terakhir belum dijawab layar` bila 2,5 detik tanpa jawaban.
   Jadi tombol tidak pernah lagi terasa "data palsu".
2. **Saklar yang dulu tidak menyiarkan keadaan diperbaiki.** `toggleFilmstrip()`
   (saklar "Daftar"), `toggleAutoFollow()`, dan `toggleBrand()` tidak memanggil
   `notifyState()`, sehingga layar mengikuti tetapi HP operator tidak pernah tahu —
   inilah "saklar on/off tidak berpungsi" pada laporan. Kini semuanya menyiarkan.
3. **Status sambungan jujur.** Dulu `terhubung` bernilai benar begitu soket tersambung,
   walau layar belum pernah menjawab (panel penuh angka bawaan). Sekarang ada
   `siap` = data pertama sudah diterima, dan banner menjelaskan keadaan sebenarnya
   (belum tersambung / menyambung / menunggu data / siap).
4. **Tombol saat belum tersambung tidak diam.** `sendKe()` mencatat alasan
   ("alamat layar belum diisi", "kode pairing salah", dst.) sehingga terlihat di
   banner, bukan hilang tanpa jejak.
5. **Layar presentasi memberi umpan balik visual.** Setiap perintah remote memunculkan
   pemberitahuan singkat di atas layar (mis. `Budi: Slide berikutnya`, 2,5 detik),
   plus jumlah operator yang tersambung di HUD.
6. **Lembar Diagnosa kendali** (tombol ⓘ di banner): keadaan, alamat, port, perintah
   terakhir, waktu jawaban, isi slide, dan 12 jejak sambungan terakhir — dengan tombol
   **Salin diagnosa** dan **Uji koneksi**.
7. **Bagian kamera dirapikan** (keluhan "bagian dalam layar/kamera tidak rapih"):
   jendela kamera operator dihitung dari lebar layar (34 %/46 %/62 %, batas 48 % bila
   dua jendela), rasio tinggi 16:10, jarak tepi 14 dp, dan label
   "Kamera 1"/"Kamera 2". Padding lama 250 dp di atas **dan** bawah dihapus karena
   memampatkan jendela keluar layar di mode mendatar.
8. **Pintasan papan tunjuk** untuk keyboard eksternal / DeX / Chromebook:
   ←/→ ganti slide, spasi maju, **B** layar hitam, **T** timer, **F** daftar slide,
   **C** jam, **M** bisukan suara, **Esc** sembunyikan panel.
9. **Tombol M / pembisuan** kini benar-benar mengatur volume media perangkat
   (`toggleMute()`), bukan hanya mengubah penanda di layar.
10. **Uji baru**: `RemoteAckTest` (7 unit test JVM untuk nomor urut, bukti terima, dan
    batas waktu) serta satu uji loopback perangkat yang memastikan layar menjawab
    perintah dengan nomor urut yang sama.
11. Versi naik ke **0.2.8 (versionCode 10)**.

### Iterasi 58 — Lambang baru, galeri yang bisa memutar, dan pemilih yang aman saat rotasi
1. **Lambang baru digambar dari nol** (`tools/gambar_logo.py`): bingkai bidik (viewfinder)
   emas dengan monogram **T** di tengah dan satu titik biru yang mengisi sudut dalam huruf
   T. Empat siku bingkai = empat peran studio (layar, remote, kamera, rekap); huruf T =
   Tanwir. Logo lama dari berkas unggahan **tidak dipakai lagi** — termasuk berkas
   `logo_black_bg.png`/`logo_framed.png` (hanya tersimpan sebagai arsip, tidak dirujuk kode).
2. **Satu geometri, dua wujud.** `BrandLogo.kt` menggambar lambang yang sama sebagai
   **vektor Compose** (bisa sebesar apa pun tanpa pecah), sedangkan skrip Python membuat
   berkas untuk ikon peluncur & splash Android 12+. Karena keduanya memakai koordinat yang
   sama, ikon di launcher dan lambang di dalam aplikasi selalu identik.
3. **Semua tempat ikut berubah**: ikon peluncur (mdpi–xxxhdpi, bulat, adaptif, monokrom),
   splash Compose (`SplashScreen.kt`), splash sistem (`values-v31/themes.xml`), kartu brand
   di Beranda/Panduan/Pengaturan/Tentang, dan panduan awal.
4. **Pratinjau media benar-benar memutar** (`ui/media/MediaPreview.kt`): video dengan
   ExoPlayer (putar/jeda, geser waktu, ulangi), audio dengan panggung khusus + gelombang
   bergerak, gambar tampil penuh. Berlaku di **galeri** dan di **semua pemilih media**
   (dialog pilih gambar, pilih video/audio) — jadi hasil impor bisa dites sebelum dipakai.
5. **Media Library dirapikan & responsif**: kartu bersudut membulat bergradasi, lencana
   jenis berkas (GAMBAR/VIDEO/AUDIO), jumlah kolom mengikuti lebar layar (2 kolom di HP
   kecil, lebih banyak di tablet/lanskap). Manajemen (ganti nama, duplikat, hapus) pindah ke
   dalam jendela pratinjau.
6. **Dialog pilihan aman saat HP diputar** (`ui/common/DialogLembar.kt`): `AlertDialog`
   menyusutkan isinya di mode mendatar sehingga daftar terpotong di bagian atas dan tidak
   bisa digulir. Dialog baru menghitung tinggi dari ruang tersedia, daftarnya memakai
   `weight` (selalu bisa digulir), lebar dibatasi 640 dp untuk tablet. Dipakai oleh pemilih
   media; dialog Ringkasan acara & pemilih jam juga dibuat adaptif terhadap tinggi layar.
7. **Gaya cepat running text** (`GayaRunningText`): lima padanan siap pakai — Emas–Hitam,
   Kajian (biru), Darurat (merah), Info (hijau), Bersih (putih) — satu ketukan menyetel
   warna, opasitas, kecepatan, dan ukuran huruf.
8. **Ikon Beranda memakai set Rounded** (16 ikon) agar konsisten dengan navigasi bawah.
9. Versi naik ke **0.2.9 (versionCode 11)**.

### Iterasi 59 — Identitas paket baru: `com.tanwir.studio`
1. **Nama paket Kotlin & applicationId diganti** dari `com.tanwir.majelisdisplay`
   menjadi **`com.tanwir.studio`**. Semua sumber dipindah ke
   `app/src/main/java/com/tanwir/studio/` (main, test, androidTest) dan seluruh
   `import`, `namespace`, `applicationId`, aturan R8 (`proguard-rules.pro`), serta
   pemeriksa statis (`tools/check_kotlin.py`) ikut disesuaikan.
2. **Kelas aplikasi berganti nama**: `MajelisDisplayApp` → **`TanwirStudioApp`**
   (termasuk rujukan di `AndroidManifest.xml`).
3. **Identitas lain disamakan**: nama proyek Gradle `Tanwir Studio`, nama alur CI
   `CI Tanwir Studio`, nama artefak `tanwir-studio-release-apk` /
   `tanwir-studio-debug-apk`, dan skema QR pairing `tanwir-studio://pair`.
   Skema lama `majelis-display://pair` **tetap diterima** di `QrPairing.parse()`
   supaya QR dari APK sebelumnya tidak langsung ditolak.
4. **Nama basis data** menjadi `tanwir_studio.db` (sebelumnya `majelis_display.db`).
5. **Konsekuensi yang harus diketahui**: karena `applicationId` berubah, Android
   menganggap ini **aplikasi baru**. Pemasangan tidak menimpa aplikasi lama dan
   **data lama tidak terbawa otomatis** (acara, media, pengaturan). Aplikasi versi
   lama tetap bisa dibuka untuk mengekspor rekap/CSV lalu diimpor ulang.
   Setelah yakin, aplikasi lama boleh dihapus — keduanya bisa hidup berdampingan
   karena identitasnya berbeda.
6. Versi naik ke **0.3.0 (versionCode 12)** — nomor minor dinaikkan karena
   identitas paket berubah (bukan sekadar perbaikan).

### Iterasi 60 — Penyempurnaan kecil yang terasa
1. **Dialog "Terapkan template" pindah ke `DialogLembar`**: daftar template memakai
   `weight` sehingga tetap bisa digulir saat HP diputar mendatar (sebelumnya batas
   360 dp membuat daftar terpotong dan tidak bisa digulir — persis keluhan rotasi).
2. **Ikon set Rounded diperluas** ke Media Library, pemilih media, Studio, Pengaturan,
   dan tab Slide (Total ±13 ikon baru; Beranda sudah lebih dulu di Iterasi 58), supaya
   tampilan sejalan dengan navigasi bawah.
3. **Panduan ditambah bagian "Pindah HP atau setelah pasang versi baru"** berilustrasi:
   langkah ekspor ZIP (media lengkap) → pulihkan di perangkat/versi baru, termasuk
   penjelasan skenario dua aplikasi berdampingan setelah identitas paket berganti.
4. Versi naik ke **0.3.1 (versionCode 13)**.

Catatan: alat pindah data (ekspor JSON, ekspor ZIP berisi media, dan pemulihan) sudah
tersedia sejak iterasi sebelumnya di Pengaturan → Cadangan; Iterasi 60 hanya menutup
celah dokumentasi & tampilan.

### Iterasi 61 — Sebelum memulihkan, lihat dulu isinya
1. **Ringkasan isi berkas cadangan** (`SettingsViewModel.periksaCadangan`): saat memilih
   berkas JSON untuk dipulihkan, aplikasi membaca berkasnya dulu **tanpa** mengubah data,
   lalu menampilkan mis. `Isi berkas: 3 acara · 24 slide · 12 agenda · 8 media`.
   Jadi tidak ada lagi pemulihan "gelap" yang menimpa data tanpa tahu isinya.
2. **Ikon Rounded diperluas** ke layar tayang (Player), detail acara, tab agenda, dan
   editor slide (±17 ikon) — menyambung sapuan Iterasi 58 & 60.
3. **Catatan linter**: state `ringkasPulihkan` sengaja diletakkan sebelum blok `init`
   (pemeriksa statis menolak state Compose yang dideklarasikan setelah `init` karena
   memicu `NullPointerException` saat aplikasi dibuka).
4. Versi naik ke **0.3.2 (versionCode 14)**.

### Iterasi 62 — Empat penyempurnaan sekaligus
1. **Isi ZIP dibaca sebelum dipulihkan** (`ArchiveBackup.previewZip` +
   `SettingsViewModel.periksaCadangan(uri, isZip)`): berkas ZIP dipindai tanpa
   mengekstrak apa pun, lalu dialog pemulihan menampilkan
   `Isi berkas: 3 acara · 24 slide · 12 agenda · 8 media · 8 berkas media (42,3 MB)`.
   Bila isinya bukan cadangan Tanwir Studio, tertulis terus terang "Isi berkas tidak
   terbaca…" — pengguna bisa membatalkan sebelum data lama terganti. Penyusun teks
   ringkasan dipisah ke `util/RingkasanCadangan.kt` (bebas Android) agar bisa diuji JVM.
2. **Tata letak dua panel saat HP dimiringkan** (`ui/common/DuaPanel.kt`):
   * tab **Agenda** — daftar susunan di kiri, rincian agenda terpilih di kanan
     (petugas, jam, durasi, slide tertaut, tombol Mulai/Selesai/Lewati/Edit);
   * **Remote** — panel tombol arah selalu di kiri, kartu Daya / Live & Audio /
     Fungsi Cepat di kanan dalam deretan yang bisa digeser; "Semua Layar" jadi tiga kolom;
   * syarat: lanskap **dan** lebar ≥ 640 dp (Remote 720 dp), sehingga HP tegak atau
     layar sempit tetap satu kolom seperti sebelumnya.
3. **Seluruh ikon pindah ke set Rounded** — sapuan terakhir: 155 pemakaian
   `Icons.Filled.*` di 20+ berkas menjadi `Icons.Rounded.*` /
   `Icons.AutoMirrored.Rounded.*`, import `filled` yang mati dibersihkan. Tidak ada lagi
   ikon Filled di aplikasi, jadi gaya ikon seragam dengan navigasi bawah.
4. **Gaya teks berjalan favorit per acara** (basis data **v16**):
   tabel `running_text_presets` + `Migrasi15Ke16` (tanpa kehilangan data lama),
   `RunningTextPresetEntity`, DAO/repositori, `EventDetailViewModel.simpanGayaFavorit`
   (nama sama = memperbarui, maksimal 12 gaya/acara), dan UI chip di tab Teks Berjalan
   (ketuk = pakai, × = hapus dengan konfirmasi). Bagian ini ikut di ekspor/impor
   `FullBackup` maupun `EventBackup`.
5. **Nama berkas cadangan berlabel tanggal** (`tanwir-cadangan-2026-12-25-1930.zip`)
   saat mengekspor, supaya cadangan lama & baru mudah dibedakan.
6. **Panduan ditambah dua bagian**: "HP dimiringkan: daftar & kendali berdampingan" dan
   "Gaya teks berjalan favorit per acara".
7. **Uji JVM baru**: `ArchiveBackupTest` (pratinjau ZIP, penolakan zip-slip, ekspor →
   pratinjau konsisten) dan `RingkasanCadanganTest` (format ringkasan & ukuran).
8. Versi naik ke **0.3.3 (versionCode 15)**.

### Iterasi 97 — QR pairing hidup lagi, tombol remote pas di layar kecil, panduan & pengaturan ditata

**Laporan (tiga tangkapan layar):** "Qr rusak, dan cek isu" — dialog *QR Pairing HP Operator* hanya
menampilkan `Port 57823` dan tulisan "QR belum bisa dibuat", sehingga HP operator tidak bisa
dipasangkan sama sekali. Dua tangkapan berikutnya: ikon tombol remote terpotong/berbentuk elips di
kapsul sempit, dan halaman Panduan Pengguna serta Pengaturan terasa berantakan. Permintaan terakhir:
"audit semua fungsi, perbaiki kesalahannya, tambahkan fungsi remote yang belum ada — teliti agar tidak
merusak yang lain".

1. **Akar masalah QR (isu #28)** — alamat layar selama ini hanya dibaca dari `NetworkInterface`.
   Sebagian HP (Xiaomi Android 13 seperti pada laporan) menyembunyikan `wlan0`/hotspot pintar di sana,
   jadi aplikasi menyimpulkan "belum tersambung" padahal jaringannya sehat. Berkas baru
   `util/AlamatLayar.kt` membaca **tiga** sumber: `NetworkInterface`, `ConnectivityManager`
   (`LinkProperties`) dan `WifiManager.connectionInfo`, semuanya disaring `NetworkUtils.alamatLokalSah`.
   Fungsi murni baru `NetworkUtils.pilihAlamatDariSumber(utama, cadangan)` + `ipv4DariInt(nilai)`
   (dipakai juga oleh uji JVM), dua izin normal di manifes (`ACCESS_NETWORK_STATE`,
   `ACCESS_WIFI_STATE` — tanpa dialog izin).
2. **Dialog QR tidak lagi jalan buntu** — alamat diperiksa ulang tiap 2,5 detik **selama dialog
   terbuka** (QR muncul sendiri begitu Wi-Fi/hotspot hidup), ada tombol pintas **Wi-Fi** dan
   **Hotspot** ke setelan sistem, dan teks penjelasan dipangkas (pola `KeteranganTersembunyi`, bukan
   paragraf panjang). Langkah perbaikan di `PairingLayar` menyebut kedua tombol itu, dan kode pairing
   tetap bisa diketik manual bila QR tak terbaca.
3. **Ikon tombol remote pas** — `Modifier.penuhAtauPas()` baru di `NeoUi.kt` menggantikan
   `wrapContentSize` pada `NeoButton`/`NeoPill`/`NeoTag`: isi diukur dulu, lalu dipusatkan pada ruang
   yang tersedia, sehingga ikon tidak pernah terpotong/berbentuk elips. `NeoPill` juga kehilangan
   riak (ripple) kotak yang dulu menutupi bayangan kapsul; gantinya skala tekan 0.96.
4. **Menyesuaikan layar kecil** — `ringkas` kini juga aktif bila lebar < 372 dp; Fungsi Cepat disusun
   3 × 2; kapsul Beranda/Jam/Daftar memakai `weight(1f, fill = false)`; dan `HalamanLayar` memakai
   `BoxWithConstraints`: di bawah 400 dp keempat panel ditumpuk dalam kolom bergulir (tinggi tetap,
   bukan `weight`, karena kolom bergulir tak bertinggi batas), di atasnya tata letak dua panel lama
   dipertahankan.
5. **Dock tidak lagi menutupi tombol** — `ruangDock` 60 → 84 dp; rel samping (78 dp) dulu melingkupi
   18 dp konten sehingga tombol ⓘ/gear, chip "1 Judul Acara", dan bilah slide tertutup.
6. **Fungsi remote baru** — lembar **Pindah slide** (`LembarSlide`) memakai perintah `jump` yang sudah
   didukung layar: tombol "Slide" di Fungsi Cepat (dulu hanya "kembali ke slide 1") kini membuka daftar
   slide untuk melompat langsung ke nomor mana pun, plus pintasan "Pembuka"/"Slide terakhir".
   Protokol tidak berubah.
7. **Audit paritas dua arah** — `check_paritas_remote.py` kini juga menolak perintah yang didukung
   layar tetapi **tidak dipakai** UI remote: dulu sebuah fungsi bisa hilang tanpa jejak. Audit i97:
   45 perintah, 45 punya tombol, 0 yatim.
8. **Panduan Pengguna** — tiap bagian dibungkus kartu beraksen (dulu semua teks mengalir tanpa
   pemisah), teks butir memakai `weight(1f)` sehingga kalimat panjang tidak meluber keluar kartu, dan
   ilustrasi mengecil di lanskap (104 dp) agar isi lebih cepat terbaca.
9. **Pengaturan** — chip posisi navigasi & chip panel memakai `FlowRow` (dulu dipaksa dua kolom sampai
   label "Kamera & jendela ✓" keluar kartu); "Laporan kerusakan di HP ini" dan "Laporkan masalah ke
   pengembang" kini satu kelompok **Bantuan & laporan** (dulu kartu pertama menggantung di kelompok
   sebelumnya).
10. **Penjaga baru** — `tools/check_pairing_qr.py` (tiga sumber alamat, penyaringan, jalan pintas
    Wi-Fi/hotspot, izin, pemeriksaan ulang) dan perluasan `check_remote_tata_letak.py` (cabang layar
    sempit, Fungsi Cepat 3 × 2, kartu panduan, `FlowRow` pengaturan, jarak dock). Uji JVM baru:
    `pilihAlamatDariSumber` (cadangan menang saat antarmuka kosong, utama tetap menang, loopback/
    link-local ditolak) dan `ipv4DariInt(0x0143A8C0) = "192.168.43.1"`.
11. Versi naik ke **0.12.3 (versionCode 50)**.

Versi **0.12.3 (versionCode 50)**.

### Iterasi 96 — Penempatan remote ditata ulang, keterangan dibuat tersembunyi (plus penelusuran isu #27)
**Laporan (enam tangkapan layar):** "UI/UX penempatan perbaiki, harus tertata dengan baik dan
keterangan tersembunyi… Dan juga cek isu." Yang tampak: tombol **Tampil ▸** berdiri sendiri di
puncak lembar Setelan, label **Pilih/Atur/Tulis** mengambang tanpa keterangan, judul bagian
"C · Kamera HP layar" terpaut jauh dari isinya, ruang kosong ratusan dp, kepala remote berdesakan
tiga baris, dan lencana SIAGA menimpa tulisan "Kamera mati".

**Akar masalahnya satu, bukan sepuluh.** `NeoPill`, `NeoButton`, dan `NeoTag` memakai
`Box(Modifier.fillMaxSize())` di dalam `NeoSurface`. Karena `NeoSurface` mengukur isinya "selebar
yang tersedia", setiap kapsul **melebar memenuhi baris**; kolom teks di sebelahnya
(`Modifier.weight(1f)`) menyusut menjadi **0 dp**, lalu teks yang tidak punya `maxLines` pecah
**satu huruf per baris** — itulah ruang kosong setinggi ratusan dp pada tangkapan layar. Dari akar
yang sama lahir judul panel terpotong ("Daya & S…"), kepala remote tiga baris, dan lencana yang
menimpa tulisan.

**Perbaikan:**
1. Kapsul & tombol ikon memakai `wrapContentSize(Alignment.Center)`: mengecil mengikuti isinya,
   tetapi tetap memusatkan label bila ukurannya dipatok `weight`/`size`.
2. `LembarRemote` tidak lagi dipatok `fillMaxHeight(0.9f)`. Tingginya mengikuti isi dengan batas
   `heightIn(max = 92% layar)`, dan badan lembar memakai `weight(1f, fill = false)`: lembar pendek
   mengecil (tidak ada ruang menggantung), lembar panjang tetap bisa digulir.
3. Keterangan dibuat **tersembunyi**: satu baris ⓘ + judul + tombol **Buka/Tutup**
   (`KeteranganTersembunyi`). Enam paragraf panjang di lembar setelan, kamera, dan siaran
   dipindahkan ke pola ini — tidak hilang, tetapi tidak lagi membanjiri layar.
4. Judul bagian (A–G) diberi garis pemisah tipis sehingga jelas menempel pada isinya.
5. Baris dengan banyak tombol dipecah (aksi kamera layar dan timer mendapat barisnya sendiri), dan
   kapsul panel "Daya & Sumber Input" tidak lagi dipaksa selebar panel — label "Kamera I…" hilang.
6. Sebelas `Text` di dalam kolom bersisa kini punya `maxLines`, jadi pola "satu huruf per baris"
   tidak bisa terulang walau tata letak lain berubah.
7. **Penjaga baru `tools/check_remote_tata_letak.py`** (ikut CI): kapsul wajib `wrapContentSize`,
   `LembarRemote` wajib `heightIn(max = …)` + `weight(1f, fill = false)`, kapsul di dalam `Row`
   tidak boleh `fillMaxWidth()`, teks di kolom `weight` wajib `maxLines`, dan keterangan wajib
   tersembunyi secara bawaan.

**Isu #27 ([BUG] [Remote] TES 1 · siap dikendalikan) — hasil pemeriksaan kode.**
Laporan lapangan: `perintah terkirim 39 · dijawab 0 · data dari layar 2653 · gagal kirim 39 ·
denyut gagal 15`, ditutup "! Kamera HP operator tidak terkirim: sambungan menulis gagal". Dua hal
yang pasti dari kode: (a) semua galat di jalur kirim dilaporkan dengan **kalimat yang sama** tanpa
jenis galatnya, sehingga laporan tidak bisa ditelusuri; (b) `sendInternal` memanggil `onKirim`
(pembaruan UI) **di dalam** `runCatching` jalur tulis dan menutup soket pada galat apa pun — galat
UI bisa memutus sambungan yang sehat, dan setelah gagal `writer` tetap terisi sehingga banner masih
berbunyi "siap kirim" walau tidak ada perintah yang bisa lewat.

Perbaikan i96:
1. Tahap menyiapkan teks, menulis ke soket, dan memberi tahu UI **dipisah**.
2. Alasan gagal memuat jenis galat (`namaGalat`: `JenisGalat: pesan`) — tidak lagi "sambungan
   menulis gagal" tanpa keterangan.
3. Setelah gagal tulis, `writer` dikosongkan agar status tidak mengaku siap.
4. `JejakSambungan` menghitung kegagalan **per jenis**; ringkasannya ikut masuk laporan otomatis
   (`… · sebab SocketException: broken pipe ×12`).
5. **Penjaga baru `tools/check_remote_gagal_kirim.py`** (ikut CI) + tiga uji JVM baru:
   `sebab_kegagalan_dihitung_per_jenis`, `sebab_tanpa_kurung_tetap_tercatat`,
   `sebab_kosong_saat_tidak_ada_kegagalan`.

Isu #27 **tetap dibuka**: penyebab pastinya baru bisa dipastikan dari satu laporan baru versi ini,
yang kini menyebut jenis galatnya.

Versi **0.12.2 (versionCode 49)** — digantikan Iterasi 97.

### Iterasi 95 — Teks berjalan panjang tidak lagi terpotong (bug tata letak, bukan bug animasi)
**Laporan (tangkapan layar):** banner teks berjalan di layar presentasi menampilkan
"perlengkapan acara dipersembat…" lalu berhenti di tengah kata. Permintaan: "Text berjalan
terpotong, perbaiki dengan benar.. jangan sampai text panjang terpotong."

**Sebabnya nyata dan halus.** Iterasi 86 sudah menyamakan jarak tempuh animasi
(`lebar layar + lebar teks penuh`), tetapi **`Text`-nya sendiri ditata selebar kotak** sehingga
Compose memotong teks pada batas tata letaknya. Jarak tempuh animasi benar, tetapi bagian teks
yang terpotong oleh tata letak itu tidak pernah ada — jadi sejauh apa pun animasinya, ujung teks
tetap tidak muncul. Pada tangkapan layar terlihat sebagai teks yang berhenti di tengah kata
(geseran kecil, lalu terpotong di tepi kotak).

**Perbaikan:**
1. `Text` di `MarqueeBanner` kini ditata **selebar isinya** dengan
   `Modifier.wrapContentWidth(align = Alignment.Start, unbounded = true)` — teks sepanjang apa pun
   ditata utuh, tidak dipotong oleh tata letaknya sendiri; yang memotong hanya kotak pandang
   (memang seharusnya begitu, karena teksnya bergerak).
2. Lebar teks **dibaca dari hasil tata letak** (`onTextLayout → size.width`), bukan dari perkiraan
   terpisah. Bila hasil tata letak berbeda dari perkiraan, animasi memakai angka yang benar
   (`LaunchedEffect` memakai `lebarTeksPx` sebagai kunci sehingga hitungan langsung disesuaikan).
3. `perlu berjalan/tidak` dihitung dari ruang efektif (kotak dikurangi padding 10 dp kiri-kanan),
   jadi teks yang hanya lewat sedikit pun tetap digulir, bukan dipotong.
4. **Uji invarian baru** `setiap_bagian_teks_pernah_masuk_jendela`: untuk teks 5.000 px di layar
   1.000 px, setiap titik di dalam teks pernah berada di dalam jendela tampil — bukan hanya
   ujung-ujungnya.
5. **Penjaga baru `tools/check_teks_berjalan.py`** (ikut CI): menolak `MarqueeBanner` yang tidak
   memakai `wrapContentWidth(unbounded = true)`, tidak mengukur lebar dari `onTextLayout`, tidak
   memakai `TeksBerjalanGerak.perluJalan`, kehilangan `clipToBounds()`, atau yang pesannya
   dipotong `.take(…)` sebelum sempat tampil — di keenam tempat banner dipakai.

Versi **0.12.1 (versionCode 48)**.

### Iterasi 94 — Setiap latar template berbeda sesuai kategori, semua ornamen beranimasi
**Permintaan:** "Setiap latar template beda-beda sesuai dengan kategori. Kategori islami ada
ornamen islami, Ramadhan ada lampu dan ketupat, Maulid ada kaligrafi Muhammad dan ornamen islami,
begitu juga Isra Miraj, kategori pesantren ornamen pesantren. **Semua ornamen beranimasi.** Berlaku
juga ornamen untuk teks berjalan. Buatlah yang banyak, berlaku untuk semua kategori." Ditambah
contoh konkret: *Kajian Rutin setiap Malam Jum'at ke-4, 19:30, KH. Apip Muplih Muhajir, Masjid Cut
Nyak Dhien, Ciamis–Cisaray–Margaluyu, Ikhwan Cigatas, #TongEurunNgaji.*

**A. Sepuluh kategori, delapan nuansa ornamen**

| Kategori | Ornamen (beranimasi) |
|---|---|
| Kajian & majelis taklim | bintang delapan berputar + arabesque sudut |
| Islami umum | arabesque emas berdenyut |
| **Ramadhan** | **lentera bergoyang + ketupat + bulan sabit + bintang berkelip** |
| **Maulid Nabi** | **kaligrafi "محمد" bercahaya + ornamen islami sudut** |
| **Isra Mikraj** | **kubah & menara + bintang + berkas cahaya naik** |
| **Pesantren** | **kubah, tumpukan kitab, pagar bambu** |
| Walimah & keluarga | lengkung pelaminan + kelopak melayang |
| Seminar & pelatihan | garis geometri bergerak + kurung sudut |
| Siaran live | geometri ringan (tidak menutupi tayangan) |
| Umum | lingkaran cahaya (bokeh) |

**B. 43 latar siap pakai — banyak, dan tidak ada yang kembar**
`domain/LatarKatalog.kt` memuat **43 latar** tersebar di 10 kategori (Kajian 7, Ramadhan 5,
Maulid 4, Isra Mikraj 4, Pesantren 4, Islami 3, Walimah 4, Seminar 4, Siaran 4, Umum 4). Tiap latar
membawa dua warna latar, satu aksen, satu nuansa ornamen, dan satu nomor variasi gambar — jadi dua
template dalam kategori yang sama pun tetap berbeda tampilannya.

**C. Cara memasangnya tanpa menambah kolom basis data**
Latar dipilih dari **warna slide** (`LatarKatalog.cocok(bg, aksen)`): setiap template bawaan punya
palet unik, sehingga template otomatis mendapat latarnya sendiri — termasuk di layar presentasi,
pratinjau editor, daftar slide, dan galeri template. Kalau pengguna mengganti warna, latar ikut
menyesuaikan ke warna terdekat (tidak jatuh ke satu latar yang sama untuk semua orang). Tidak ada
migrasi Room, jadi tidak ada risiko data pengguna.

**D. Ornamen juga di teks berjalan**
`MarqueeBanner` kini menggambar `TandaOrnamen` di ujung kanan (bulan sabit/lentera/kubah/bintang
sesuai kategori) dengan denyut halus; nuansa ditebak dari warna banner, jadi semua pemanggil
(pemutar, pratinjau, layar kedua) langsung ikut tanpa perubahan. Tab **Pesan berjalan** kini
menyebut ornamen mana yang sedang dipakai dan alasannya.

**E. Pemilih latar di editor slide**
Tab **Tampilan → "Latar & ornamen"** menampilkan latar aktif (nama, kategori, nuansa, alasan),
daftar kategori, dan pilihan latar lain. Memilih latar ikut menyetel warna latar, aksen, dan warna
teks (kontras dijaga `TemaKontras`), jadi tulisan tidak pernah jadi tak terbaca.

**F. Contoh Kajian Rutin (permintaan pengguna)**
`domain/ContohKajian.kt` + template bawaan **"Kajian Rutin Malam Jum'at"** (id
`kajian-rutin-jumat`, latar *Tong Eurun Ngaji*) berisi persis data yang diminta: judul *Kajian Rutin
Malam Jum'at ke-4*, pukul **19:30**, penceramah **KH. Apip Muplih Muhajir**, **Masjid Cut Nyak
Dhien**, alamat **Ciamis – Cisaray – Margaluyu**, penyelenggara **Ikhwan Cigatas**, slogan
**#TongEurunNgaji** — lengkap dengan susunan acara dan 5 slide. Template ditanam dengan aturan
"tambahkan yang belum ada", jadi pengguna lama mendapatkannya saat membuka aplikasi lagi.

**G. Ringan saat live**
Semua ornamen digambar sebagai vektor Compose (tanpa berkas gambar, tanpa internet), alfa rendah
(0,05–0,22) dan dijauhkan dari bagian tengah agar tulisan tetap jelas. Animasinya **satu**
`rememberInfiniteTransition` 12 detik yang dipakai bersama semua bentuk — bukan satu animasi per
ornamen. Pratinjau kecil (daftar slide/galeri) memakai `ornamenHidup = false` agar daftar tetap
mulus. Tidak ada jendela tunggu: semuanya digambar pada bingkai yang sama.

**H. Penjaga baru `tools/check_latar_kategori.py`** (ikut CI): setiap kategori wajib punya ≥ 2
latar, setiap nuansa wajib punya cabang gambar di `OrnamenLatar.kt` (kalau tidak, kategori itu akan
kosong tanpa ketahuan), id latar unik, warna latar ≠ warna aksen, dan `MarqueeBanner` wajib memakai
ornamen. Ditambah **10 uji JVM** (`LatarKategoriTest`) yang memeriksa katalog, pencocokan warna,
keterkaitan kategori↔nuansa, penebakan kategori dari teks template, serta isi contoh kajian.

Versi **0.12.0 (versionCode 47)**.

### Iterasi 93 — Lembar & dialog bisa digulir di lanskap, dan tata letak menyesuaikan diri
**Laporan (tangkapan layar):** lembar **"Tambah Slide"** menampilkan kartu yang terpotong di bawah
dan **tidak bisa digulir**; "Dan di editor slide.. tidak bisa di gulir.. kalo orientasi otomatis..
Apakah harus dua panel? Jadi harus bisa menyesuaikan diri aplikasinya."

**Jawaban singkat atas pertanyaan pengguna:** tidak, dua panel bukan keharusan. Dua panel hanya
dipakai kalau layar benar-benar cukup lebar (lanskap dan lebar ≥ 640 dp) — di luar itu aplikasi
memakai satu kolom yang bisa digulir. Yang wajib: **isi apa pun harus bisa dijangkau, di orientasi
apa pun.**

**A. Kenapa lembar tidak bisa digulir (sebabnya nyata)**
`ModalBottomSheet` di Compose mengukur isinya **tanpa batas tinggi**. Akibatnya `Column` biasa di
dalamnya tidak pernah memakai gulir: lembar tumbuh melebihi layar, dan di lanskap (tinggi layar
±330 dp) kartu-kartu paling bawah — termasuk tombol Tutup — terdorong keluar layar tanpa cara
mencapainya. Diperbaiki dengan `IsiLembarGulir { … }` (`ui/common/DialogLembar.kt`): tinggi isi
dibatasi 90 % tinggi layar, lalu diberi `verticalScroll` dan padding bawah.

**B. Semua lembar & dialog panjang disamakan**
- Lembar "Tambah Slide" (`ui/detail/SlidesTab.kt`) **ditulis ulang** memakai daftar tata letak dari
  basis data (`TataLetakSlide.kelompok`) — sebelumnya hanya 8 dari 13 tata letak yang bisa dibuat
  dari lembar ini (Roda putar & Voting malah tidak ada). Sekarang 13 tata letak, dikelompokkan
  per kategori dengan alasan singkat di tiap kelompok.
- `FontPickerSheet` dan `TemplateGallerySheet` memakai `IsiLembarGulir`.
- **18 dialog panjang** (Pengaturan, Media Library, Remote, Agenda, Pesan berjalan, Player, Detail
  acara) dibungkus `IsiDialogGulir` sehingga isinya bisa digulir dan tombol Simpan/Batal selalu
  terjangkau.

**C. Editor slide menyesuaikan diri (bukan dipaksa dua panel)**
- Lanskap: lebar panel mengikuti layar (`0.44 / 0.56`), bukan lagi **320 dp paku** yang membuat
  isian sempit di HP miring; kedua panel tetap bisa digulir sendiri-sendiri.
- Tegak: satu kolom yang bisa digulir, pratinjau & tab kategori ada di atas.
- Lambang `kepala`/`isi` yang tertinggal dari susunan lama (tidak terpakai) dihapus agar tidak ada
  dua jalur tata letak yang bisa saling bertentangan.

**D. Sebab kedua "tidak bisa digulir": papan ketik**
Aplikasi memakai `enableEdgeToEdge()` + `adjustResize`. Di Android 11+ jendela **tidak** menyusut
saat papan ketik muncul, sehingga isian paling bawah tertutup papan ketik dan halaman terasa
"tidak bisa digulir" walau sudah bergulir. Sekarang `AppRoot` memakai `imePadding()` (dan ketiga
editor juga), jadi isi aplikasi menyusut setinggi papan ketik.

**E. Penjaga baru `tools/check_lembar_gulir.py`** (ikut CI): setiap `ModalBottomSheet` wajib
memakai `IsiLembarGulir`/`LazyColumn`, dan setiap `AlertDialog` yang isinya lebih dari 14 baris
wajib memakai `IsiDialogGulir`. Penjaga ini sadar string & komentar, jadi `"${… ?: "x"}"` tidak
membuat hitungan kurawal meleset.

Versi **0.11.9 (versionCode 46)**.

### Iterasi 92 — QR pairing muncul, dan semua layar ditata dua panel
**Laporan (tangkapan layar):** dialog "QR Pairing HP Operator" hanya menampilkan tulisan merah
"HP ini belum terhubung ke Wi-Fi/hotspot", `IP - • Port 57823`, dan kode pairing — **tanpa QR**.
Pertanyaan pengguna: "Apakah ini normal? QR-nya tidak muncul?" Ditambah permintaan
"cek semua fitur yang belum 2 panel".

**A. Kenapa QR tidak muncul — dua sebab nyata, keduanya diperbaiki**
1. **Alamat lokal yang sah ikut ditolak.** `NetworkUtils` dulu hanya menerima alamat
   *site-local* (`10/8`, `172.16/12`, `192.168/16`). Padahal hotspot beberapa merek memakai
   `192.0.0.x` dan jaringan operator memakai `100.64/10` (CGNAT) — keduanya **bisa** dihubungi
   HP operator, tetapi dianggap "tidak ada Wi-Fi". Sekarang `alamatLokalSah()` menerima semua
   IPv4 yang layak dipakai antar-HP (menolak hanya `0.x`, `127.x`, `169.254.x`, dan `224+`).
2. **Alamat hanya diperiksa sekali.** QR dibuat saat dialog dibuka; kalau Wi-Fi baru tersambung
   sesudahnya, QR tidak pernah muncul sampai dialog ditutup-buka. Sekarang dialog memeriksa
   jaringan **berulang tiap 2,5 detik** dan QR muncul sendiri.
3. **Antarmuka yang cocok tidak boleh saling menutupi.** `wlan0` yang sedang menyambung (belum
   punya alamat) kini tidak lagi menyembunyikan hotspot `ap0`/`swlan0` yang sudah siap.
4. **Tampilan jujur, bukan "IP -".** Alamat kosong ditampilkan sebagai `Port 57823` saja; kode
   pairing ditampilkan **besar** (`230 729`) agar mudah diketik; ada penjelasan sebab, langkah
   perbaikan, tombol **Periksa ulang**, dan **keterangan tersembunyi** berisi antarmuka jaringan
   yang dilihat aplikasi (`wlan0 192.168.43.1` / "tidak ada jaringan lokal terdeteksi").
   Logikanya murni di `domain/PairingLayar.kt` dan diuji JVM (5 uji) + 2 uji `NetworkUtils`.

**B. Audit & penerapan dua panel (lanskap)**
Dulu hanya 5 layar yang punya tata letak dua panel. Sekarang **12 layar**:

| Layar | Panel kiri | Panel kanan |
|---|---|---|
| Dasbor | daftar acara | ringkasan acara |
| Agenda & Slide (tab acara) | daftar | penyunting / pratinjau |
| Editor Slide | pratinjau + kategori | isian kategori |
| **Pesan berjalan** (baru) | pengaturan teks | pratinjau + daftar pesan |
| **Pengaturan** (baru) | identitas & cadangan | bantuan, data, jaringan, tentang |
| **Laporkan masalah** (baru) | formulir | tombol kirim + bantuan otomatis |
| **Editor acara** (baru) | isian acara | template + tombol simpan |
| **Studio objek bebas** (baru) | kanvas | alat & properti objek |
| **Theme Studio** (baru) | pilihan tema | penyesuaian + pratinjau |
| Media Library | kisi berkas | rincian berkas |
| Remote operator | kendali | pratinjau layar |
| Studio template | pratinjau | daftar template (bisa ditutup) |

Sengaja tetap satu kolom: splash, onboarding, layar presentasi (panel akan memakan tayangan),
dan kerangka detail acara (tab di dalamnya yang dua panel). **Masih tersisa satu:** Panduan
pengguna — perlu penanda bab agar daftar isi di kiri bisa melompat ke bab yang tepat.

5. **Penjaga baru `tools/check_dua_panel.py`** (ikut CI, ada `--daftar`): semua berkas layar
   wajib terdaftar dengan status (dua panel / panel bisa ditutup / satu kolom disengaja /
   belum), dan klaim "dua panel" diverifikasi dari kodenya (`duaPanelAktif(`). Jadi daftar audit
   ini tidak bisa basi, dan layar baru tidak bisa lolos tanpa keputusan.
6. Versi **0.11.8 (versionCode 45)**.

### Iterasi 91 — Editor slide dirapikan: empat kategori, bukan satu gulungan panjang
**Permintaan:** "Bagian editor slide dirapikan, jangan dicampur-adukkan… biar tidak pusing.
Apakah baiknya per-kategori sesuai data slide… aku ingin rapi dan terstruktur."

Sebelumnya editor satu kolom gulir sepanjang ±1000 baris: pilihan tata letak, isian teks, warna,
ukuran huruf, media, tautan siaran, scene, dan isian live **bercampur** menurut urutan kode.
Pembagian barunya mengikuti **jenis data**, bukan urutan teknis:

| Tab | Isinya | Kenapa di situ |
|---|---|---|
| **Isi** | tulisan/angka yang dibaca penonton untuk tata letak ini + kendali tata letak live | isi layar, bukan desain |
| **Tampilan** | tata letak, warna, huruf, ukuran, animasi masuk | keputusan desain slide |
| **Media** | gambar, video/audio, tautan siaran | berkas & tautan |
| **Tayang** | kelengkapan, ringkasan, durasi, scene | perilaku saat live |

1. **Empat kategori + alasan satu baris.** Pratinjau dan baris tab **tidak ikut tergulir**, jadi
   pengguna selalu tahu sedang mengedit slide apa dan di kategori mana. Pratinjau dibatasi 200 dp
   (aman di layar miring) dan tombol "Mainkan media" menempel di pojok pratinjau, bukan memakan
   baris sendiri.
2. **Semua 13 tata letak akhirnya bisa dipilih dari editor.** Dulu hanya 6 (Judul, Teks, Arab,
   Kutipan, Gambar, Roda, Voting) — slide QR, hitung mundur, papan skor, kuis, siaran (lower third),
   dan objek bebas **tidak bisa dipilih kembali**. Sekarang dikelompokkan tiga: *Teks & kutipan*,
   *Gambar & siaran*, *Interaktif saat live*, masing-masing dengan alasan singkat dan bisa digeser
   mendatar.
3. **Isian mengikuti tata letak, bukan sebaliknya.** Tab Isi hanya menampilkan kolom milik tata letak
   itu; isian live (QR, hitung mundur, papan skor, kuis, undian, voting) punya kartu sendiri.
   Tata letak **Siaran (lower third)** kini punya isian (topik, pembicara, keterangan) yang dulu tidak
   ada sama sekali; **objek bebas** menjelaskan bahwa teks/gambarnya diatur di editor objek.
4. **Media dipisah tegas.** Gambar (hanya untuk tata letak Gambar — bila bukan, ada tombol
   "Pakai tata letak Gambar" alih-alih kolom kosong), video/audio dengan status + loop, dan tautan
   siaran dengan status "Terpasang", tombol **Lepas**, serta pesan galat **di tempat** (dulu hanya
   toast yang cepat hilang).
5. **Tab Tayang menjawab "apakah slide ini siap?".** Daftar kelengkapan menyebut hal yang kurang
   **beserta tab tempat memperbaikinya** (mis. "Slide gambar belum punya gambar — pilih di tab
   Media"), ringkasan tabel (tata letak, isi utama, gambar, materi, animasi, durasi, ukuran huruf,
   scene), pengatur durasi, dan nama scene.
6. **Warna tombol "Ubah" mengikuti tema.** Dulu hijau paku `#54D9A0` — nyaris tak terbaca di tema
   terang. Sekarang memakai `colorScheme.primary`, dan `editor/SlideEditorScreen.kt` **dikeluarkan**
   dari daftar izin warna literal (14 berkas berizin, turun dari 15).
7. **Penjaga baru `tools/check_editor_kategori.py`** (ikut CI, punya `--self-test`): setiap
   `SlideLayout` di basis data wajib terdaftar di kelompok editor, punya label **dan** penjelasan,
   tanpa duplikat/typo — supaya kejadian "tata letak hilang dari editor" tidak terulang.
8. **Uji JVM baru `EditorSlideTest` (7 uji)** → **250 uji JVM**: kelengkapan 13 tata letak, kelompok
   tanpa tumpang tindih, penanda interaktif/gambar/objek, urutan kategori, isi ringkasan, dan daftar
   "belum lengkap" yang harus menunjuk tab yang benar.
9. Versi **0.11.7 (versionCode 44)**.

### Iterasi 90 — Multi fungsi streaming: YouTube, Vidio, dan media sosial lain benar-benar berputar
**Permintaan:** "Tautan Vidio juga harus bisa berfungsi, URL dari media sosial seperti YouTube, Vidio
dan media sosial lainnya… multi fungsi streaming."

Sebelumnya fitur siaran (Iterasi 82) hanya menerima HLS/DASH/berkas dan **menolak** YouTube. Penolakan itu
jujur tetapi tidak memenuhi permintaan. Sekarang jalurnya dibelah dua, sesuai aturan masing-masing layanan:

1. **14 jenis tautan dikenali** (`JenisStream`): HLS, DASH, berkas video, YouTube, Facebook, Instagram,
   TikTok, Vimeo, Dailymotion, Twitch, Vidio, RTSP, media sosial tanpa sematan, dan "belum dikenali".
   Pemetaan memakai **nama host**, jadi semua bentuk tautan yang biasa dibagikan orang ikut dikenali:
   `youtube.com/watch`, `/shorts/`, `/live/`, `youtu.be`, `fb.watch`, `instagram.com/reel|p|tv`,
   `tiktok.com/@akun/video/…`, `vimeo.com/…`, `dailymotion.com/video/…`, `dai.ly/…`, `twitch.tv/kanal`,
   `vidio.com/watch/…`.
2. **Alamat sematan resmi per platform** (`SumberStream.embedUrl`) — YouTube `/embed/…`, Facebook
   `plugins/video.php?href=…`, Instagram `/{reel|p|tv}/{kode}/embed/`, TikTok `embed/v2/{id}`,
   Vimeo `player.vimeo.com/video/{id}`, Dailymotion `embed/video/{id}`, Twitch `player.twitch.tv/?channel=`,
   Vidio `vidio.com/embed/{id}`. Ini **cara resmi** layanan tersebut; aplikasi tidak menambal/menambang
   aliran video mentah (melanggar aturan layanan dan cepat rusak).
3. **ID diekstrak tanpa mengubah huruf besar-kecil.** ID YouTube/Vimeo/Instagram peka huruf. Pencarian
   penanda dilakukan tanpa peka huruf, tetapi potongan yang diambil dari alamat **asli** — kalau tidak
   `aqz-KE-bpKQ` menjadi `aqz-ke-bpkq` dan videonya "tidak ditemukan".
4. **Pemutar sematan baru** (`ui/common/PemutarSematan.kt`): `WebView` dengan JavaScript + DOM storage,
   autoplay (`mediaPlaybackRequiresUserGesture = false` + `autoplay=1`), bisu diteruskan sebagai **perintah**
   (postMessage ke YouTube/Vimeo, `video.muted` untuk halaman lain) **tanpa memuat ulang** sehingga siaran
   tidak terhenti, putar/jeda dari remote tetap bekerja, halaman gagal dimuat → alasan berbahasa manusia +
   "Coba lagi", dan keterangan "Ketuk layar bila video belum berjalan" (sebagian platform menuntut satu
   ketukan — lebih baik dijelaskan daripada layar hitam). User-agent `; wv` dibuang karena sebagian
   platform menolak WebView.
5. **Pemilihan pemutar otomatis** ada di `PemutarStream`, jadi **satu** tempat berubah dan tiga pemakaian
   ikut: overlay siaran penuh layar (nobar), jendela kecil di sudut, dan slide bertipe STREAM
   (termasuk pratinjau di editor). Tidak ada jalur kode yang perlu memilih pemutar sendiri.
6. **Tautan yang bukan video ditolak dengan jalan keluar**, bukan gagal tanpa sebab: tautan profil
   YouTube/Instagram/Facebook ("pakai tautan video/kanal langsung"), kamera RTSP/RTMP (minta HLS `.m3u8`),
   serta Zoom/Meet yang tidak menyediakan sematan (rekam dulu, atau pakai "Tayangkan layar").
7. **Semua teks UI & panduan diselaraskan** supaya tidak lagi berbohong bahwa YouTube tidak bisa:
   dialog siaran (pengenalan jenis + catatan jujur per platform + kolom contoh baru), remote operator
   (label "Tautan siaran (YouTube / Vidio / m3u8 / mp4)", tombol contoh YouTube & Facebook, pengenalan
   jenis langsung saat mengetik), `PanduanLive`, panduan pengguna, dan editor slide.
8. **Contoh siap tempel** menjadi empat: HLS, MP4, YouTube, dan Facebook — semuanya nyata dan lolos
   pemeriksaan (tidak ada contoh palsu).
9. **Uji diperluas 5 → 11** (`StreamingTest`): 14 tautan media sosial harus diterima **dan** menghasilkan
   alamat sematan per platform yang tepat; tautan profil ditolak dengan alasan; mode bisu ikut ke alamat
   sematan; keterangan platform berbahasa manusia; nama tampil menyebut platform + kode video.
10. Versi **0.11.6 (versionCode 43)**.

### Iterasi 89 — Tayangan & dialog menyesuaikan kondisi layar HP
**Laporan (dengan tangkapan layar):** "text panjang terpotong", "mode layar dimiringkan pilihan tidak bisa
di-scroll", "harusnya semua fitur bisa menyesuaikan dengan kondisi layar HP", dan tampak tombol kotak putih
polos di bar kontrol, teks bertumpuk, serta dialog terpotong.

1. **Teks berjalan panjang akhirnya benar-benar utuh.** `translationX` memakai `size.width` di dalam
   `graphicsLayer` — itu lebar **teks** (karena `softWrap = false`), bukan lebar kotak. Akibatnya teks hanya
   bergeser sejauh dirinya sendiri: ujung kalimat tidak pernah masuk layar. Sekarang jarak tempuh memakai
   lebar kotak (`containerWidthPx`). Teks yang **muat** tidak digeser sama sekali (dulu ikut meluncur
   walau pendek) dan pesan berganti otomatis supaya semua pesan terbaca.
2. **Teks tidak lagi menimpa chip penanda.** Kotak teks diberi `clipToBounds()`; dulu teks yang bergeser
   ke kiri menimpa chip "SPONSOR"/"INFO" di sampingnya — terlihat seperti teks bertumpuk.
3. **Tombol kotak putih tanpa ikon (tema terang).** `SoftIconButton` memilih latar lewat
   `tint == Color.White`, padahal pemanggil mengirim `Color.White.copy(alpha = …)` sehingga perbandingan
   itu tidak pernah benar dan latarnya jatuh ke `surface` (putih di tema terang) dengan ikon putih.
   Sekarang tombol panggung menerima `background` eksplisit (hitam transparan / aksen).
4. **Bar kontrol bisa digeser menyamping.** ±10 tombol dalam satu baris dulu terpotong di HP tegak/miring
   tanpa cara menjangkaunya. Kedua baris kini `horizontalScroll`; nama acara dibatasi + elipsis (bukan
   `weight` yang tidak sah di baris yang bisa digeser).
5. **Lapisan tidak lagi bertumpuk dengan bar kontrol.** Tinggi bar kontrol **diukur** (`onSizeChanged`)
   dan dipakai jam, kartu timer/agenda, teks berjalan atas, dan lencana latihan. Dulu memakai angka tebakan
   (108–124 dp) sehingga di layar miring semuanya bertabrakan.
6. **Susunan bawah: banner dulu, panel operator kemudian.** Panel permainan + filmstrip + teks berjalan
   dulu menumpuk melebihi tinggi layar miring (banner terdorong keluar). Kini tumpukan dibatasi 55 % tinggi
   layar, bisa digulir, dan banner diletakkan paling atas agar selalu terlihat.
7. **Semua lembar dialog bisa digulir.** `DialogLembar` dulu menumpuk isi tanpa gulir → di layar miring
   tombol "Putar", daftar paket bingkai, dan tombol simpan terpotong. Kepala dialog tetap, isi digulir.
   Ditambah helper `IsiDialogGulir` (`ui/common`) yang dipakai dialog formulir: QR pairing, pesan darurat,
   QR voting penonton, info/iklan di atas tayangan, agenda, pesan teks berjalan, dan simpan gaya.
8. **`$vm.pairCode` hanya menyisipkan objek.** Di layar tampil
   `kode pairing com.tanwir.studio.ui.player.PlayerViewModel@be2b323.pairCode`. Diperbaiki menjadi
   `${vm.pairCode}` (2 tempat) dan **linter menolak pola ini** mulai sekarang (`check_kotlin.py`), kecuali
   ekstensi nama berkas yang memang disengaja (`"rekap-$nama.csv"`).
9. Versi **0.11.5 (versionCode 42)**.

### Iterasi 88 — Audit menyeluruh: temuan & perbaikan
**Permintaan:** "audit semua, perbaiki bug-nya". Audit dijalankan dengan membaca 129 berkas Kotlin
main + 240 uji, lalu menambal **kelas bug** yang bisa muncul lagi (bukan hanya gejalanya).
Setiap temuan punya bukti di kode dan perbaikannya ikut diuji/dijaga penjaga otomatis.

**A. Risiko aplikasi tertutup (crash)**
1. **`JejakSambungan` ditulis dua thread.** Tombol operator mengirim dari thread utama, sementara
   pembaca sambungan mencatat jawaban/data dari thread latar. `mutableListOf` tanpa kunci bisa
   melempar `ConcurrentModificationException` — aplikasi tertutup **tepat saat operator melaporkan
   masalah**. Semua metode kini `@Synchronized`.
2. **`watchdogKamera` peta bersama.** Perintah remote diproses di thread pembaca sambungan, penjaga
   jendela diubah dari coroutine Main. Diganti `ConcurrentHashMap`.
3. **`sambungTersimpan()` menyambung ulang saat status `connecting`.** Membuka kembali tab Remote di
   tengah proses menyambung memicu `connect()` baru (yang lebih dulu `stop()`), sehingga operator
   melihat "menyambung ulang" terus. Sekarang status `connecting` juga dilewati.

**B. Risiko tayangan melambat / membeku (keluhan "live delay")**
4. **Dekode gambar kamera operator tidak dibatasi.** Gambar datang ±5×/detik; bila dekode lebih
   lambat, tugas menumpuk di `Dispatchers.Default` dan tayangan makin berat. Kini satu dekode per
   slot pada satu waktu (`kameraSibuk`), frame berikutnya otomatis menggantikan.
5. **Bingkai siaran didekode di thread utama.** `BitmapFactory.decodeFile()` dipanggil di dalam
   composition, jadi tayangan membeku setiap bingkai unggahan dipasang/pratinjau — dan bitmap
   4000 px memakan ±64 MB. Sekarang dimuat di `Dispatchers.IO` dan diperkecil lebih dulu
   (`util/GambarBingkai.kt`, `inSampleSize` pangkat dua, sisi terpanjang ≤ 1280 px).

**C. Kesalahan perilaku**
6. **Timer sesi bisa melompat/mundur.** Timer memakai `System.currentTimeMillis()` (jam dinding):
   begitu HP menyelaraskan jam dengan jaringan di tengah acara, durasi yang tampil bisa melompat
   bahkan negatif. Diganti `SystemClock.elapsedRealtime()` (monotonik) untuk timer **dan** durasi sesi.
7. **Pengaturan bisa saling menimpa.** `SettingsRepository.update {}` adalah baca-ubah-tulis tanpa
   kunci: menyunting Brand Kit dari remote sambil mengganti tema di Theme Studio bisa menghilangkan
   salah satu perubahan tanpa pesan. Kini dilindungi `Mutex`.
8. **Alamat layar mDNS ditolak.** "Uji sambungan" hanya menerima IPv4 bertitik empat, sehingga
   `tv-majelis.local` dinyatakan "belum benar" padahal bisa disambungi. Aturan baru di
   `NetworkUtils.alamatLayarSah()`: IPv4 sah **atau** nama host bertitik (tetap menolak salah ketik).
9. **Kamera operator terus merekam setelah pindah halaman.** Sejak sambungan dibuat bertahan antar
   tab, siaran kamera ikut hidup di latar belakang (lampu kamera menyala, kuota Wi-Fi terbakar).
   Sekarang siaran kamera berhenti saat halaman Remote ditinggalkan — **sambungan tetap hidup**.
10. **Hapus media menyesatkan & tanpa konfirmasi.** Dialog menjanjikan "slide akan kosong", padahal
    penghapusan justru ditolak bila berkas masih dipakai; dan tombol Hapus di panel pratinjau
    menghapus langsung tanpa konfirmasi. Teks dialog diperbaiki, tombol pratinjau lewat konfirmasi.

**D. Penjaga baru supaya tidak kambuh**
11. **`tools/check_paritas_remote.py`** (dijalankan di CI): setiap konstanta `RemoteCommands` wajib
    punya cabang di `handleCommand` **dan** terdaftar di `RemoteCommands.semua`. Inilah kelas bug
    "remote setengah" (tombol ada, layar tidak menangani) — 45 perintah diperiksa, `PAIR`
    dikecualikan karena dilayani server. Sekaligus membuang `RUNNING` yang tertulis dua kali.
12. **`tools/check_warna_tema.py` diperketat**: folder `editor/` dan `theme/` tidak lagi dikecualikan
    borongan (pengecualian itulah yang menyembunyikan teks hitam mode gelap pada #26). Berkas yang
    benar-benar butuh warna literal didaftarkan satu per satu — berkas layar yang diperiksa naik
    dari 42 menjadi 52.
13. **Uji baru:** `GambarBingkaiTest` (4) dan `NetworkUtilsTest` (4) → **238 uji JVM**.
    Versi **0.11.4 (versionCode 41)**.

**Temuan yang sengaja BELUM diubah (dicatat supaya tidak "hilang")**
- `fallbackToDestructiveMigration(dropAllTables = true)` masih aktif: bila suatu saat ada versi DB
  tanpa migrasi, data pengguna dihapus diam-diam. Rantai migrasi v1→v17 dijaga
  `tools/check_migrasi.py`, jadi risiko ini hanya muncul kalau rantai itu diputus tanpa sengaja.
- `EventOps.deleteCascade()` menjalankan beberapa perintah hapus tanpa satu transaksi; gangguan di
  tengah proses bisa menyisakan baris anak. Belum diubah karena `EventOps` tidak memegang `db`.
- `ComposablePresentation` memakai pemilik siklus hidup ringan; layar kedua yang dilepas-pasang
  berulang tetap dibuat ulang dari nol (bukan bug teramati, hanya belum optimal).

### Iterasi 87 — Mode gelap akhirnya benar-benar gelap (laporan #26)
**Laporan yang dikerjakan:** "di Tema 3D mode gelap sebagian teks berwarna hitam jadi tidak terlihat",
"pilihan tema tidak berfungsi dengan baik".

1. **Akar masalah:** `SkemaTema.gelap()` memakai `bg1`/`bg2` palet apa adanya. Preset **Soft Tactile 3D**
   (latar `#F7F8F4`, teks `#16241C`) punya palet terang, jadi memilih "Gelap" menghasilkan latar
   terang-hampir-putih dengan teks gelap — lalu teks itu jatuh di atas lapisan gelap (HUD presentasi,
   panel overlay) dan **hilang**. Yang terlihat: "mode gelap tidak berefek".
2. **Perbaikan:** palet terang digelapkan lebih dulu (`gelapkan()`), baru warna teks dihitung dengan
   `TemaKontras.teksTerbaca`. Semua 13 preset kini punya mode gelap dengan luminans latar ≤ 0,03 dan
   kontras teks ≥ 4,5:1 (diuji otomatis).
3. **Pratinjau kartu tema mengikuti mode aktif.** Dulu kartu selalu memperlihatkan palet terang, sehingga
   memilih "Gelap" tampak tidak mengubah apa pun. Sekarang kartu memakai skema yang benar-benar dipakai,
   plus label "Tampil gelap"/"Tampil terang".
4. **Huruf pilihan jawaban tidak lagi hitam paku.** Di slide kuis, huruf A/B/C/D di atas aksen gelap dulu
   selalu hitam (nyaris tak terbaca); sekarang warnanya dipilih dari keterbacaan aksen.
5. **Perintah yang gagal ditulis kini dicoba lagi tiap denyut (4 detik).** Dulu antrean
   `AntreanTertunda` hanya dikuras saat sambungan dibuat ulang, sehingga bila sambungan tetap
   hidup tetapi satu penulisan gagal, perintahnya menganggur sampai 20 detik — tombol terasa
   "tidak jalan". Inilah pola laporan #22–#25: `perintah terkirim N · gagal kirim N`.
6. **Uji baru:** 2 uji (`mode_gelap_selalu_benar_benar_gelap_untuk_semua_tema`,
   `tema_tiga_dimensi_mode_gelap_tidak_menyisakan_teks_hitam`) → **230 uji JVM**.
   Versi **0.11.3 (versionCode 40)**.

### Iterasi 86 — Teks panjang tidak terpotong, kontrol remote benar-benar bereaksi, timer berdetak, dan setelan layar lengkap di satu halaman
**Laporan yang dikerjakan:** "teks panjang terpotong"; "kontrol tidak berfungsi sebagian — jam tidak bisa
dihilangkan dari remote, Brand Kit tidak bisa hilang/edit, timer mentok di 00:00"; "remote harus tetap
terkoneksi meskipun pindah tab, dan semua setelan layar ada di remote dengan teratur".

1. **Teks berjalan panjang akhirnya utuh.** `MarqueeBanner` dulu membaca lebar teks dari hasil *layout*
   yang sudah dibatasi selebar layar, jadi jarak tempuh animasi hanya sepanjang layar dan sisa teks tidak
   pernah masuk. Sekarang lebar teks diukur penuh (`rememberTextMeasurer`), jarak tempuh = lebar layar +
   lebar teks, dan durasi dihitung sebanding jarak (`domain/TeksBerjalanGerak.kt`) supaya kecepatan baca
   tetap sama untuk teks pendek maupun panjang.
2. **Kenapa jam/logo/daftar slide tidak bisa dimatikan dari remote.** Tombol remote tanpa nilai (pil
   "Jam", "Logo", "Daftar") dulu diperlakukan layar sebagai "nilai 1", sehingga keadaan yang sudah nyala
   tidak pernah bisa dimatikan. Aturan baru ada di `domain/SaklarLayar.kt`: tanpa nilai = **balikkan**,
   dengan nilai = **setel**. Berlaku untuk jam, tanggal, daftar slide, teks berjalan, layar hitam, logo,
   kamera layar, dan tampil/sembunyi timer. Tombol di remote kini juga menyebut akibatnya
   ("Sembunyi ▸" / "Tampil ▸") dan mengirim nilai eksplisit.
3. **Brand Kit bisa disembunyikan *dan* disunting dari remote.** Perintah baru `brand_set`
   (text = `nama|tagline|#warna`) menyimpan identitas merek ke pengaturan layar lewat
   `SettingsRepository`, jadi chip merek langsung berubah tanpa membuka Studio. Warna divalidasi
   (`domain/WarnaHex.kt`: `#RRGGBB`, tahan salah ketik) dan ada enam pilihan cepat.
4. **Timer pemateri berdetak.** Layar dulu memanggil `timerElapsed()` saat menggambar tanpa sumber
   recomposisi, sehingga angka membeku di 00:00. Sekarang `PlayerViewModel.timerNow` diperbarui 2×/detik
   (keadaan tetap disiarkan 1×/detik agar Wi-Fi tidak sesak), dan remote menerima angka yang sama.
5. **Bukti terima tidak lagi "menunggu" padahal perintah jalan.** Layar memantulkan nomor urut operator apa
   adanya; sebelumnya hanya bila lebih besar dari penghitung layar, sehingga setelah layar melayani banyak
   perintah semua jawaban dianggap tidak cocok (jejak lapangan: `dijawab 0` sementara slide sudah pindah).
6. **Sambungan remote bertahan saat pindah tab.** `RemoteViewModel` dipindahkan ke level `NavHost`
   (`MajelisNavHost`), bukan lagi per-halaman; membuka agenda atau menu lain tidak lagi memutus sambungan
   ke layar, dan daftar layar tetap terhubung saat kembali ke halaman remote.
7. **Siaran keadaan tidak lagi menahan pembacaan perintah.** `RemoteServer` mengirim keadaan lewat antrean
   per klien (2 slot, buang yang basi) di thread terpisah, sehingga HP operator yang lambat tidak
   menghentikan layar membaca perintah berikutnya — sumber laporan `perintah terkirim 52 · gagal kirim 52`
   pada 0.11.0.
8. **Satu halaman "Setelan layar" yang lengkap & berurutan.** `LembarPengaturan` disusun menjadi
   **A · Sambungan** (nama/IP/kode, sambung/putus), **B · Lapisan di layar** (jam, daftar slide, teks
   berjalan, sponsor, Brand Kit + sunting, bingkai, pelat nama, kartu info + posisi), **C · Kamera HP
   layar**, **D · Siaran video**, **E · Suara**, **F · Timer**, **G · Acara & sesi** (ikuti agenda, mode
   latihan, tutup presentasi, hapus layar). Setiap baris menyebut keadaan sekarang + akibat tombolnya.
9. **Uji baru:** `SaklarLayarTest` (4), `TeksBerjalanGerakTest` (7), `WarnaHexTest` (3),
   `ContohWarnaMerekTest` (1) → **228 uji JVM**. Versi **0.11.1 (versionCode 38)** (dilanjutkan 0.11.2 pada Iterasi 87).
10. **Jujur soal batasan.** Sandbox ini tanpa HP fisik: perilaku animasi teks dan detak timer mengikuti
    aturan yang diuji di JVM, tetapi kehalusan di perangkat tetap perlu dicek. Yang perlu dicoba: teks
    berjalan > 200 karakter (harus lewat utuh), matikan jam dari remote, sunting Brand Kit lalu
    sembunyikan, jalankan timer lalu lihat angka naik di TV, dan pindah tab remote lalu kembali.

### Iterasi 85 — Tiga isu lapangan: layar tidak mati saat kamera live, kamera bisa digeser/diukuran, dan remote tidak lagi "setengah"
**Laporan yang dikerjakan (issue #13, #14, #15):**
- **#15** (OPPO CPH1945 / Android 10, app 0.10.1): *"saat kamera remote on/live, HP jangan sampai
  mati sendiri"*; *"kamera multi-sumber: tiap tombol harus ada keterangan, jarak tombol terlalu
  jauh"*.
- **#14**: *"ukuran gambar kamera bisa disesuaikan dengan layar, posisinya bisa dipindah-pindah,
  full screen, setengah layar, dan satu layar bisa 2 gambar"*.
- **#13**: *"Remote Control yang lain tidak berfungsi"* — diagnosa 0.10.1 penuh `kirim camera_frame`
  dan `terima: {…}`, sedangkan "jawaban layar: menunggu".

1. **Layar HP operator tidak lagi mati saat kamera live (#15).** `RemoteScreen` menyalakan
   `FLAG_KEEP_SCREEN_ON` **selama** ada kamera yang mengirim gambar, dan mematikannya lagi begitu
   kamera berhenti. Dulu layar tidur setelah beberapa menit → kamera berhenti → jendela kamera di TV
   membeku, tepat seperti laporan. (Layar presentasi sudah menyala terus sejak Iterasi 60.)
2. **Satu layar, dua gambar (#14).** Pengirim kamera tidak lagi tunggal: `RemoteViewModel` menyimpan
   `cameraStreamers` per **jendela** (1 dan 2) sehingga satu HP dapat mengisi dua jendela (mis. lensa
   belakang → Jendela 1, lensa depan → Jendela 2) dan HP operator lain tetap bisa mengisi jendela
   seberang. `RemoteCameraStreamer` kini hanya melepas *use case* miliknya sendiri — dulu `unbindAll()`
   membuat jendela kamera kedua mematikan yang pertama. Kiriman gambar juga **menyesuaikan diri**:
   bila satu kiriman memakan lebih dari 120 ms (Wi-Fi mulai sesak), jarak antar gambar diperbesar
   sampai 420 ms supaya perintah ganti slide/darurat tidak mengantre di belakang gambar kamera —
   inilah salah satu sebab tombol remote terasa "tidak berfungsi" pada isu #13.
3. **Ukuran & posisi kamera benar-benar bisa diatur (#14).** `domain/KameraJendela.kt` (baru, murni &
   teruji) menetapkan lima ukuran: **Kecil, Sedang, Besar, Setengah layar, Penuh layar**. Setengah
   layar memenuhi separuh atas/bawah sesuai sudut yang dipilih; Penuh layar memenuhi seluruh tayangan.
   Kode ukuran tidak lagi dipotong satu huruf (`text.take(1)`), jadi "SETENGAH"/"PENUH" benar-benar
   sampai ke layar. Bila operator memilih dua jendela pada ukuran Setengah/Penuh, remote menuliskan
   alasannya — bukan membiarkan gambar bertumpuk.
4. **UI kamera multi-sumber dirapikan (#15).** `LembarKamera` disusun bernomor **1 · Sumber kamera**,
   **2 · Letak jendela**, **3 · Ukuran jendela**, **4 · Gambar & mutu**, **5 · Kamera HP layar**.
   Setiap tombol punya kata kerja + sasaran (*Kirim ▸ Jendela 1*, *Stop jendela*, *Lensa: Depan*,
   *Mati ▸ Kamera*) dalam baris rapat 6 dp — tidak ada lagi tombol ikon 30 dp tanpa keterangan yang
   berjarak jauh. Label status menyebut jendela mana diisi kamera mana, plus fps.
5. **Remote tidak lagi "setengah" (permintaan langsung).** Tiga kendali yang dulu hanya ada di HP
   layar kini punya perintah remote: `auto_follow` (Ikuti agenda), `practice` (Mode latihan), dan
   `media_toggle` (putar/jeda video slide — berlaku juga di TV lewat `PresentationDisplay`).
   `camera_switch` menambahkan ganti lensa depan/belakang kamera HP layar. `RemoteState` membawa
   `autoFollow`, `cameraDepan`, dan ukuran baru sehingga label tombol menyesuaikan keadaan nyata.
6. **Setiap tombol remote jelas arahnya (permintaan langsung).** Baris **legenda arah** di atas panel
   kendali: `▸ tombol ke <nama layar> · ✓ jawaban layar · ← data dari layar`. Panel Live menyebut
   aturan itu di keterangannya, jejak memakai kalimat Indonesia untuk perintah baru
   (`RemoteLabels`), dan penggantian kode pairing tetap hanya dari HP layar — alasannya kini
   **ditulis di remote**, bukan tombol yang dihilangkan diam-diam.
7. **Paritas sebagai aturan yang bisa gagal.** `domain/ParitasKontrol.kt` memetakan setiap elemen
   `PanduanLive` ke tombol layar + perintah remote, beserta `pengecualian` yang beralasan.
   `ParitasKontrolTest` gagal bila: ada elemen panduan tanpa padanan, ada perintah paritas yang tidak
   dikenal layar, ada baris tanpa perintah, atau label jejak masih berupa kode mentah.
   `PanduanLive` sendiri bertambah bab **Mode latihan** dan dua elemen (ikuti agenda, pemutar video
   slide) naik status menjadi *wajib bisa dari remote*.
8. **Sambungan tidak lagi menelan perintah saat Wi-Fi tersedot (tindak lanjut laporan lapangan
   0.10.2).** Tiga perbaikan di jalur soket: (a) layar kini membaca perintah dengan
   `PembacaBaris` — `BufferedReader.readLine()` di atas soket ber-`soTimeout` membuang potongan
   baris, sehingga frame kamera besar memotong JSON dan perintah di belakangnya hilang;
   (b) layar tidak lagi melepas operator karena **satu** kegagalan tulis (baru setelah dua
   berturut-turut); (c) remote menyimpan perintah yang gagal terkirim (`AntreanTertunda`, maks 10,
   umur 20 detik) dan mengirimnya **sekali** setelah sambungan pulih — gambar kamera/denyut/pairing
   tidak diulang.
9. **Uji baru:** `KameraJendelaTest` (7), `ParitasKontrolTest` (7), `AntreanTertundaTest` (6)
   → **213 uji JVM**. Versi **0.11.0 (versionCode 37)**.
10. **Jujur soal batasan.** Sandbox ini tidak punya HP fisik. Dua jendela kamera bergantung pada
   dukungan *concurrent camera* perangkat: bila HP menolak, remote menampilkan kalimat
   *"HP ini tidak bisa memakai dua kamera sekaligus…"* (bukan "Kamera tidak bisa dibuka"), dan satu
   jendela tetap berjalan. Uji lapangan yang disarankan: nyalakan kamera 15 menit tanpa menyentuh HP
   (layar harus tetap menyala), lalu pindahkan jendela ke keempat sudut dan coba kelima ukuran.

### Iterasi 84 — Arah data ditunjukkan, perintah dijawab langsung, laporan remote satu ketukan, video benar-benar autoplay
**Laporan yang dikerjakan:** "jangan kebalik — layar malah mengirim data ke remote; di slide video tidak
autoplay, diklik pun tidak bisa diputar; manfaatkan lapor otomatis ke GitHub untuk bagian remote"
(diagnosa: operator AEP → layar AEP, "perintah terakhir: Putar otomatis", "jawaban layar: menunggu",
jejak berisi 39 baris `terima: {...}` dan satu `kirim get_state`).
1. **Akar kesan "kebalik".** Protokolnya memang dua arah, tetapi **jejak diagnosa lama mencatat baris
   JSON mentah setiap kali layar bicara** (setiap ±3 detik). Empat puluh baris terakhir jadi penuh
   `terima: {...}`, sementara `→ Putar otomatis` tenggelam. Operator menyimpulkan tombolnya tidak
   pernah mengirim apa pun. Sekarang `remote/JejakSambungan.kt` (murni, teruji) mencatat **arah**:
   `→` perintah HP operator ke layar, `←` data layar ke HP operator, `✓` bukti terima, `!` kegagalan;
   baris yang berulang diringkas `(×12)`; denyut tidak memenuhi jejak; dan selalu ada hitungan
   *"perintah terkirim N · dijawab M · data dari layar K"*.
2. **Bukti terima tidak lagi bergantung siaran umum.** Setelah menjalankan perintah, server kini
   mengirim keadaan **langsung ke pengirim** (`kirimKondisi(client)`), di samping siaran biasa. Jadi
   `Jawaban layar: menunggu` hanya muncul kalau perintahnya memang tidak sampai — bukan karena
   siarannya kebetulan diringkas.
3. **Siaran kembar dibuang, denyut tetap.** `RemoteServer.broadcast` melewati keadaan yang **sama
   persis** (dulu bisa membanjiri HP operator), sedangkan denyut 3 detik memakai `paksa = true`
   supaya bukti "layar masih hidup" tetap mengalir.
4. **Satu port, satu server.** `RemoteServer.start()` menghentikan server lama yang masih memegang
   port 57823. Sebelumnya, aplikasi layar yang dibuka ulang bisa meninggalkan server "hantu" yang
   tetap melayani operator: sambungan hidup, data mengalir, tetapi tombol tidak menyentuh layar yang
   terlihat. `RemoteState` juga membawa penanda `sesi`; bila berganti, diagnosa menulis
   *"sesi layar berganti — aplikasi layar dibuka ulang"*.
5. **Laporan remote satu ketukan (permintaan langsung).** Lembar *Diagnosa kendali* kini punya tombol
   **Kirim laporan** yang memakai jalur lapor yang sudah ada (`BugReportRelay` → relay → GitHub issue),
   lengkap dengan antrean bila tidak ada internet, plus tombol **Salin** yang menghasilkan teks
   **identik** (`remote/DiagnosaRemote.kt`: identitas, keadaan, sesi layar, arah data, jejak) dan
   kalimat **saran langkah berikutnya** — bukan istilah teknis.
6. **Video slide akhirnya bisa diputar & dijelaskan.** `VideoLayer` di `ui/common/Common.kt` sekarang:
   autoplay ditegaskan lagi saat pemutar `READY` (sebagian perangkat mengabaikan `playWhenReady`),
   **ketuk gambar = jeda/putar**, kegagalan ditampilkan sebagai kalimat + tombol **Coba lagi**
   (`domain/PesanVideo.kt` menerjemahkan kode galat Media3: format tidak didukung → ubah ke MP4/H.264,
   berkas hilang → pilih ulang, jaringan/tautan → periksa jaringan), dan berkas yang hilang disebut
   namanya. Tidak ada lagi layar hitam tanpa penjelasan.
7. **Panduan & keterangan.** Dua bab baru: *"Video slide: autoplay, ketuk untuk jeda, dan alasan bila
   gagal"* dan *"Satu ketukan: laporan remote langsung ke pengembang"*. `PanduanLive` diperbarui
   (pemutar video: autoplay + ketuk untuk jeda + alasan bila format tidak didukung).
8. **Uji baru:** `JejakSambunganTest` (9), `DiagnosaRemoteTest` (6), `PesanVideoTest` (5), plus dua
   uji aturan (tanpaJawaban & urutan pesan jaringan) → **193 uji JVM**. Versi **0.10.2 (versionCode 36)**.
9. **Jujur soal batasan.** Sandbox ini tidak punya HP fisik, jadi arah sambungan di jaringan rumah
   tetap harus dibuktikan di perangkat. Karena itu jejak baru sengaja dibuat sebagai **bukti**, bukan
   klaim: bila tombol masih tidak bekerja, laporan satu ketukan dari HP operator akan memuat baris
   `→` (terkirim), `✓` (dijawab), `←` (data diterima), `!` (gagal), dan sesi layar — cukup untuk
   menunjuk persis di mana sambungannya putus.

### Iterasi 83 — Remote benar-benar bekerja: kode pairing tetap, sambungan tahan putus, status tidak menipu
**Laporan yang dikerjakan:** "sambungan sering menyambung ulang dan layar berulang kali minta data
layar; di HP operator Xiaomi semua tombol remote tidak bereaksi, padahal banner menulis *siap
dikendalikan · layar menjawab*; kamera HP kedua harus tampil di layar." (Uji 3 HP: Realme = layar,
Oppo = remote + kamera, Xiaomi = remote.)
1. **Kenapa tombol remote bisa mati padahal banner hijau.** `RemoteClient` memakai satu bendera
   `running`/`writer` bersama untuk semua percobaan sambung. Thread sambungan lama bisa bangun lagi,
   lalu **dua thread berebut satu `writer`**: sebagian perintah hilang tanpa pesan. Karena
   `send()` dulu tidak mengembalikan apa pun, lapisan UI tidak pernah tahu kegagalan itu — banner
   tetap hijau. Sekarang setiap sambungan punya **nomor generasi** (`AtomicInteger`): thread generasi
   lama berhenti sendiri dan tidak boleh menulis, dan `send()` mengembalikan **true/false** sehingga
   kegagalan muncul di layar operator.
2. **Kenapa sambungan "sering menyambung ulang".** Tiga penyebab sekaligus:
   - `BufferedReader.readLine()` di atas soket ber-`soTimeout` **membuang potongan baris** saat
     timeout, sehingga JSON keadaan rusak dan data berikutnya ikut kacau → diganti pembaca byte
     `PembacaBaris` yang menyimpan potongan;
   - layar hanya mengirim keadaan bila ada perubahan, jadi operator yang menganggur tidak menerima
     apa pun dan menyimpulkan "layar diam" → server kini punya **denyut 3 detik** (`RemoteServer.denyutLoop`),
     dan HP operator meminta data tiap **4 detik** (`RemoteClient.denyut`);
   - kode pairing dulu **acak setiap aplikasi dibuka**, sehingga remote yang sudah dipasangkan
     ditolak setelah layar ditutup. Kode sekarang **disimpan per perangkat**
     (`player_session/pair_code`) dan hanya berganti lewat tombol **Kode baru** di dialog QR.
3. **Kenapa notifikasi "minta data layar" muncul terus di HP layar.** Denyut operator dulu dihitung
   sebagai perintah biasa, jadi setiap permintaan data menampilkan pemberitahuan di tayangan.
   Sekarang ada daftar `RemoteCommands.tanpaNotice` (denyut, pairing, gambar kamera) yang tidak
   diumumkan dan tidak diberi nomor bukti terima.
4. **Status tidak boleh menipu (permintaan tetap pengguna).** Seluruh kalimat banner dipindah ke
   `remote/PapanSambungan.kt` yang murni & teruji: hijau **hanya** bila tersambung + berwenang +
   data segar (< 8 detik) + perintah terakhir dijawab. Data basi, kode salah, atau perintah gagal
   terkirim selalu tampil sebagai merah/kuning **beserta alasannya**. Pemeriksaan kesegaran berjalan
   untuk **semua** layar di daftar (dulu hanya layar aktif), tiap 400 ms.
5. **Penolakan tidak lagi senyap.** Perintah dari klien yang belum/tidak dipasangkan kini dijawab
   `{"auth":"rejected"}` (dulu dibuang tanpa jawaban — inilah yang membuat remote tampak "siap"
   tetapi mati). Layar menampilkan peringatan **"Kode pairing salah / Belum dipasangkan — tekan
   Kode baru lalu pindai QR lagi"** (dibatasi satu peringatan per 15 detik), dan HP operator
   berhenti mencoba berulang agar tidak terjadi lingkaran sambung-putus.
6. **Kamera HP operator ke layar** memakai jalur yang sama, jadi ikut sembuh: `camera_frame`
   dikirim dari thread kamera (bukan thread UI), tidak diberi nomor bukti terima, dan tetap
   terkirim walau operator sedang menganggur karena sambungan kini dijaga denyut dua arah.
   Sambungan "hantu" juga dibersihkan: `keepAlive`, `tcpNoDelay`, dan batas diam 30 detik di layar.
7. **Panduan & keterangan.** Bab baru di panduan: *Remote putus-nyambung & kode pairing*
   (kode tersimpan, denyut 3/4 detik, arti warna banner, tombol Kode baru, syarat jaringan &
   port 57823). `PanduanLive` mendapat elemen *Kode pairing remote* dengan keterangan tersembunyi.
8. **Uji baru:** `PapanSambunganTest` (12 uji: urutan prioritas status, data basi tidak boleh hijau,
   alasan tombol tidak terkirim selalu terisi, batas kesegaran, daftar `tanpaNotice`) dan
   `PembacaBarisTest` (7 uji: baris utuh, CRLF, **timeout di tengah baris tidak membuang potongan**,
   EOF, baris 80 KB). Total **171 uji JVM**. Versi **0.10.1 (versionCode 35)**.

### Iterasi 82 — Video slide bisa diputar, kamera akhirnya tampil, siaran dari tautan (nobar) menggantikan Anicase
**Laporan yang dikerjakan:** "media video tidak bisa diputar di template, kamera tidak berfungsi —
kamera dari HP tidak mengirim objek yang disorot; tambahkan streaming video dengan menempelkan URL,
autoplay, multi fungsi, bisa menggantikan Anicase, bisa buat nobar; penempatan jangan tercampur aduk."
1. **Kenapa video slide tidak jalan — dan perbaikannya.** `VideoLayer` di `ui/common/Common.kt`
   hanya memanggil `prepare()` tanpa `play()`/`playWhenReady`, jadi berkas sudah terbaca tetapi
   gambar tidak pernah berjalan (layar tampak beku/hitam). Sekarang pemutar langsung **autoplay**,
   dibangun ulang saat pindah slide (`DisposableEffect` dikunci `slide.id` + path), dan menerima
   **berkas lokal maupun tautan** (`uriMedia`/`berkasMediaAda`).
2. **Kenapa kamera "tidak mengirim objek yang disorot".** Komponen `CameraPipOverlay` (kamera HP
   layar) dan `RemoteCameraPipOverlay` (gambar kiriman HP operator) **sudah ada tetapi tidak pernah
   dipanggil** di pohon Compose mana pun — jalur data remote kamera (`camera_frame` → JPEG base64 →
   `remoteCameraFrames`) berjalan, tetapi tidak ada yang menggambarnya. Sekarang ketiga lapisan
   gambar dirender di **layar presentasi** dan **layar eksternal (TV)**, dengan urutan: siaran →
   kamera HP operator → kamera HP layar, dan tidak muncul saat layar hitam/mode darurat.
3. **Fitur baru: siaran video dari tautan (menggantikan Anicase).** `domain/Streaming.kt` +
   `ui/common/PemutarStream.kt` + `ui/player/StreamLayer.kt`:
   - **tempel URL → autoplay** (HLS `.m3u8`, DASH `.mpd`, MP4/WebM). Modul `media3-exoplayer-hls`
     dan `media3-exoplayer-dash` ditambahkan supaya siaran HLS benar-benar didukung;
   - **dua mode**: *Penuh layar* untuk **nobar**, *Jendela kecil* agar siaran mengintip di sudut
     sementara penceramah/slide tetap tampil;
   - **multi fungsi**: bisa dipakai sebagai overlay live di slide apa pun, atau sebagai materi slide
     (`mediaType = STREAM`) yang tersimpan di acara — tanpa migrasi basis data karena memakai kolom
     `mediaPath`/`mediaType` yang sudah ada;
   - kontrol: bisukan suara siaran, putar ulang, ganti sudut/ukuran jendela, hentikan — semua bisa
     dari **remote** (`stream`, `stream_mode`, `stream_mute`, `stream_layout`).
4. **Jujur soal batasan.** YouTube, Facebook, dan Zoom **tidak** bisa diputar langsung (layanan itu
   menolak pemutaran pihak ketiga). Tautannya ditolak dengan penjelasan + jalan keluar (minta
   tautan `.m3u8`/`.mp4`), bukan dibiarkan gagal tanpa sebab. Jaringan putus pun memunculkan
   alasan + tombol **Coba lagi**, bukan layar hitam bisu.
5. **Penempatan dirapikan (keluhan "jangan tercampur aduk").** `domain/TataLetakLive.kt` mengatur
   pembagian sudut: jendela siaran, kamera HP operator (slot 1 & 2), dan kamera HP layar **memesan
   sudut** lewat `sudutBebas` sehingga tidak ada dua jendela di satu sudut. Kartu info di bawah
   tetap memakai ruang aman 28 % tinggi agar jendela tidak menutupinya.
6. **UI baru yang tidak membingungkan.** Bar kontrol layar mendapat tombol **Siaran** (dialog
   berurutan: tautan → contoh → mode + penjelasan → suara/ulang → Putar/Hentikan → catatan jujur).
   Remote mendapat bagian **Siaran video** di Pengaturan layar (tempel tautan, mode, bisukan,
   hentikan, plus pesan galat dari layar). Editor slide mendapat kolom **URL streaming**.
7. **Panduan & keterangan.** Bab baru "Nobar & siaran dari tautan (menggantikan Anicase)" dan dua
   elemen baru di `PanduanLive`: *Siaran video dari tautan (nobar)* dan *Pemutar video pada slide*.
8. **Uji baru:** `StreamingTest` (6 uji: perapian tautan, jenis, penerimaan, penolakan berpenjelasan,
   nama tampil, mode) dan `TataLetakLiveTest` (6 uji: pembagian sudut, tiga jendela tidak bertumpuk,
   ukuran & ruang aman) → **152 uji JVM**. Versi **0.10.0 (versionCode 34)**.

### Iterasi 81 — Bingkai siaran: 10 paket per template, bisa dibuat & diunggah sendiri, remote ikut tema
**Permintaan yang dikerjakan:** "banyakan pilihan paket bingkai siaran per template; pengguna bisa
membuat sendiri dan mengunggah bingkai; sertakan panduan; selaras dengan tema aplikasi kita" —
dituntaskan bersama empat kandidat Iterasi 81 sekaligus.
1. **10 paket bingkai bawaan** (`domain/BingkaiSiaran.kt`): Emas Klasik, Zamrud Majelis, Minimal
   Putih, Neon Malam, Ramadan Kareem, Pesantren, Wedding, Seminar, Kaca Gelap, Merah Siaran.
   Tiap paket membawa warna aksen, latar pelat, **gaya tepi** (garis penuh / sudut penjuru / garis
   ganda / pita atas), **gaya pelat nama** (kapsul / pita miring / palang penuh), sudut, ketebalan,
   dan penanda sudut — jadi terasa berbeda di proyektor, bukan sekadar beda nama.
2. **Selaras tema aplikasi** (`KatalogBingkai.untukTema`): Luxury Gold → Emas Klasik, Islamic
   Emerald/Soft Tactile/Classic → Zamrud Majelis, Modern Minimal → Minimal Putih, Neon → Neon Malam,
   Ramadan/Maulid/Isra/Pesantren/Seminar/Wedding masing-masing punya padanan. Bingkai aktif tidak
   pernah kosong: id asing atau data rusak jatuh ke paket bawaan.
3. **Pengguna bisa membuat sendiri** (`ui/player/BingkaiDialog.kt`): formulir nama (maks. 24 huruf),
   warna aksen dari palet tema atau kode hex sendiri, gaya tepi & gaya pelat, geser sudut (0–40) dan
   ketebalan (1–6), serta penanda sudut (LIVE/KAJIAN/kosong). Pratinjau besar di atas formulir
   memakai renderer yang **sama** dengan tayangan, jadi yang terlihat = yang tampil di TV.
4. **Pengguna bisa mengunggah gambar bingkai**: PNG/JPG/JPEG/WEBP ≤ **3 MB**, maksimal **12**
   bingkai buatan per perangkat. Gambar disalin ke penyimpanan aplikasi (`filesDir/bingkai`) supaya
   tidak hilang saat berkas asli dipindah; nama berkas dijadikan aman. Pesan galat berbahasa manusia
   ("Ukuran berkas 4,2 MB — maksimal 3 MB agar tetap ringan saat live."), dan bingkai tersimpan tetap
   ada setelah aplikasi ditutup (`data/repository/BingkaiStore.kt`, SharedPreferences JSON).
5. **Bisa diganti saat live dari dua tempat.** Layar: tombol **Bingkai** di bar kontrol presentasi
   (pemilih 10 paket + "Bingkai saya" + formulir/unggah). Remote: **Pengaturan layar → Bingkai**
   (empat paket tercepat = Emas, Zamrud, Minimal, Neon) dan **baris Pelat nama** untuk mengetik nama
   & keterangan penceramah — protokol baru `frame` dan `plate` (`"nama\njabatan"`, kosong = kembali
   ke data agenda). Perubahan sampai ke layar tanpa menghentikan kamera, slide, video, atau suara.
6. **Remote operator mengikuti tema.** `Neo` (palet neumorphism remote) tidak lagi dipaku gelap:
   `NadaRemote` diatur sekali dari `MajelisTheme`, jadi tema terang menghasilkan remote terang
   (teks gelap, aksen lebih pekat) dan tema gelap tetap seperti dulu — remote tidak lagi "hitam paku"
   saat aplikasi bertema terang.
7. **Panduan & keterangan.** Bab baru di Panduan: "Bingkai siaran: banyak paket, bisa dibuat &
   diunggah sendiri" (langkah membuat, syarat unggahan, batas 12, cara mengganti dari remote).
   `PanduanLive` bertambah dua elemen (**Bingkai siaran kamera**, **Pelat nama penceramah**) sehingga
   tombol "?" di layar dan tabel panduan ikut menyebut jalurnya.
8. **Uji beban live berangka di CI.** `BebanLiveTest` mengukur jalur data saat acara — perintah remote
   (JSON bolak-balik), laporan keadaan layar, ganti bingkai, pengetikan pelat nama, dan validasi
   unggahan — lalu mencetak `p50/p95/maks` + perkiraan operasi/detik ke `app/build/laporan-beban.txt`.
   Langkah CI **"Angka uji beban live"** menampilkan angka itu sebagai anotasi dan di ringkasan run;
   anggaran p95 ≤ 2 ms per jalur ditegakkan sebagai uji, bukan sekadar catatan.
9. **Uji baru**: `BingkaiTest` (7 uji: katalog, pencarian, padanan tema, validasi, batas & unggahan,
   nama berkas, pelat nama bolak-balik) + `BebanLiveTest`. Versi **0.9.6 (versionCode 33)**.

### Iterasi 80 — Siaran "dibingkai grafis", semua lapisan bisa diubah saat live, panduan & bantuan tersembunyi
**Pertanyaan yang dijawab:** "apakah semua template sudah overlay? apakah ada kontrol saat live untuk
semua elemen? beri keterangan tersembunyi dan panduan; jangan ada delay saat live."
1. **Sorotan penceramah bergaya siaran.** Jendela kamera penceramah kini punya **pelat nama (lower
   third)** otomatis: penanda `LIVE`, nama penceramah dari butir agenda yang sedang berjalan
   (cadangan: judul sesi), dan nama acara — semuanya dari data acara, bukan diketik saat tayang.
   Jadi proyektor menampilkan penceramah yang sudah "dibingkai" grafis, tanpa OBS. Bingkai kamera,
   logo, jam, dan teks berjalan tetap lapisan terpisah yang bisa dimatikan satu per satu.
2. **Dua lapisan yang sebelumnya tidak bisa dikendalikan dari remote sekarang bisa:**
   - `brand` → **Logo / Brand Kit** (nyala/mati dari HP operator),
   - `sponsor` → **Teks sponsor berjalan**: pilih contoh siap pakai atau tulis sendiri, tampil
     dengan gaya *Sponsor Emas* (label SPONSOR) dan **menimpa** pesan berjalan selama aktif tanpa
     mengubah daftar pesan acara; "Hentikan" mengembalikan seperti semula.
   Tiga pembungkus yang dulu ada tetapi tak terpakai (`setTeksBerjalan`, `setJam`, `setDaftarSlide`)
   kini benar-benar tampil sebagai pil di **Remote → Pengaturan layar → Tampilan di layar**
   (Jam, Daftar slide, Teks jalan, **Logo**), ditambah blok **Teks sponsor**.
3. **Audit "semua elemen" dijadikan data + uji.** `domain/PanduanLive.kt` mendaftar 18 elemen
   panggung beserta jalur kendalinya (HP layar / Remote) dan keterangannya. `PanduanLiveTest`
   (6 uji JVM) **gagal** bila ada elemen wajib yang hanya bisa diubah dari HP penyorot — jadi
   klaim "semua bisa dikontrol saat live" punya bukti, bukan sekadar janji.
4. **Keterangan tersembunyi.** Tombol **"?"** di bar kontrol layar presentasi membuka daftar
   lapisan + tips (baru terlihat saat diketuk, jadi tidak mengotori tayangan). Lembar remote
   memakai pola yang sama (`BarisKeterangan`) untuk Lapisan layar dan Teks sponsor.
5. **Panduan pengguna bertambah bab "Siaran langsung: semua lapisan bisa diubah tanpa berhenti"**,
   isinya dibangun dari `PanduanLive` yang sama — dokumentasi tidak bisa tertinggal dari kode.
6. **Tanpa delay saat live (prioritas pengguna).** Layar presentasi dulu membaca jam **tiap detik**
   di tingkat atas komposisi: seluruh pohon layar (kanvas slide, video, kamera) disusun ulang 60×
   per menit. Sekarang:
   - `JamLayar` punya ticker sendiri, jadi hanya teks jam yang disegarkan;
   - penyaring jadwal pesan memakai `rememberMenitMillis()` — bangun **sekali per menit**, tepat
     setelah menit berganti (dulu 60× lebih sering).
7. Uji: **132 JVM** (+6 `PanduanLiveTest`) dan **23 instrumentasi**. Versi **0.9.5 (versionCode 32)**.

**Jawaban ringkas "apakah semua template sudah overlay":** template acara menentukan palet dan isi
slide; *overlay* (kamera + pelat nama, logo, jam, teks berjalan/sponsor, kartu info, layar darurat,
timer, filmstrip, voting/skor) adalah lapisan di atasnya dan sekarang **semua bisa diubah saat
live** dari HP layar maupun Remote. Sejak Iterasi 81, "gaya bingkai siaran" per template juga
sudah ada: 10 paket bawaan + bingkai buatan/unggahan pengguna (lihat bagian Iterasi 81).

### Iterasi 79 — Teks berjalan: arah dipilih pengguna, 10 gaya panggung termasuk sponsor
**Permintaan yang dikerjakan:** "teks berjalan harus ada aturan jalan dari kiri ke kanan atau kanan
ke kiri, bisa dipilih pengguna; desain templatenya harus banyak pilihan dengan gaya berbeda, sediakan
juga untuk sponsor acara & beranimasi; susunan harus rapi, jangan bikin bingung."
1. **Arah gerak kini pilihan pengguna** (`domain/TextBerjalan.kt` → `ArahTextBerjalan`). Dulu arah
   dipaku di kode. Sekarang `KANAN_KE_KIRI` (bawaan, seperti papan informasi) atau `KIRI_KE_KANAN`,
   dipakai **di layar presentasi dan di pratinjau** karena keduanya memakai renderer yang sama
   (`MarqueeBanner`). Nilai asing/rusak pada data lama otomatis jatuh ke bawaan — banner tidak
   pernah diam gara-gara salah data.
2. **10 gaya panggung beranimasi**, masing-masing menyetel warna, label chip, kecepatan, ukuran, dan
   animasi sekaligus: Info Hijau, Emas–Hitam (kilau bergerak), Kajian Biru, Darurat Merah (LIVE,
   titik berkedip), Bersih Putih, Neon Malam (nyala berdenyut), Ucapan Lembut, dan **tiga gaya
   khusus sponsor** — Sponsor Emas, Sponsor Neon, Sponsor Anggun — yang labelnya **SPONSOR**,
   bukan INFO, supaya penonton tidak tertukar dengan informasi acara.
3. **Teks sponsor siap pakai**: empat contoh (ucapan terima kasih, sponsor utama, ajakan menjadi
   sponsor, konsumsi & perlengkapan) bisa ditambahkan satu ketukan, lalu tinggal mengganti bagian
   `[Nama Sponsor]`.
4. **Susunan dilapikan, bukan ditumpuk.** Kartu pengaturan kini berurutan: sakelar tampil →
   **ringkasan satu baris** ("Bawah · Kanan ke kiri → · Sponsor Emas") → **Arah jalan** (dua kartu
   pilihan dengan panah + penjelasan kapan dipakai, kini di atas Posisi karena paling sering
   diubah) → Posisi → **Gaya panggung** (dua baris berlabel "Umum" dan "Sponsor") →
   kecepatan/ukuran/transparansi/jeda/warna → gaya favorit acara. Setiap tombol arah juga punya
   keterangan untuk pembaca layar ("Arah Kiri ke kanan").
   Daftar "Gaya cepat" yang lama (hanya warna, kembar dengan gaya baru) **dihapus** supaya tidak ada
   dua tempat mengatur hal yang sama.
5. **Gaya favorit menyimpan arah & gaya** juga, jadi "Kajian Jumat" kembali utuh termasuk arah
   geraknya. Perbandingan "gaya ini sedang dipakai" ikut memeriksa arah & gaya.
6. **Basis data naik ke v17** dengan `Migrasi16Ke17` (empat kolom baru: `direction` & `styleId` pada
   `running_text_config` dan `running_text_presets`) bernilai bawaan, sehingga acara lama tidak
   berubah tampilannya sampai pengguna memilih sendiri. Penjaga `check_migrasi.py` kini memastikan
   **16 langkah** migrasi utuh 1→17.
7. **Uji**: `TextBerjalanTest` (8 uji JVM) memeriksa arah yang sah, id gaya unik, **kontras setiap
   gaya ≥ 4,5:1**, label kapital, batas kecepatan/ukuran/opasitas, keberadaan gaya sponsor, contoh
   teks sponsor, dan ringkasan satu baris. `TextBerjalanUiTest` di emulator membuka tab Teks
   Berjalan, memilih arah Kiri ke kanan, memilih gaya Sponsor Emas, lalu memastikan arah & gaya
   benar-benar tersimpan (bukti layar `20-teks-berjalan.png`). Uji ini sempat gagal tiga kali
   karena menggulir dengan sapuan besar sehingga Compose terlempar melewati bagian yang dicari —
   sekarang memakai langkah kecil (15% tinggi layar) dan mencari tombol lewat keterangannya.
8. Total uji: **126 JVM** dan **23 instrumentasi**. Versi naik ke **0.9.4 (versionCode 31)**.

### Iterasi 78 — Galeri tidak lagi hitam paksa, tema terang benar-benar bertema, warna diaudit
**Keluhan yang diperbaiki:** "tema di galeri masih mode hitam, harusnya mengikuti tema pilihan pengguna".
1. **Dialog pratinjau media (`ui/media/MediaPreview.kt`) tidak lagi memakai warna literal.** Dulu
   latarnya `Color.Black` 94% dengan teks putih, skema pemutar audio `#10202F→#0A121B`, dan kotak
   gambar `#11151C` — jadi galeri tampak gelap walau pengguna memilih tema terang. Sekarang seluruh
   permukaan memakai token `MaterialTheme.colorScheme` (`background`, `onBackground`, `surface`,
   `surfaceVariant`, `onSurfaceVariant`, `primary`). Hanya **bingkai video** yang tetap hitam
   (letterbox: gambar tidak boleh tertutup warna tema) dan ditandai eksplisit.
2. **Mode terang tidak lagi menyamakan semua tema.** `lightScheme()` dulu memaku latar `#F6F8F7`
   untuk semua tema, sehingga "Modern Minimal", "Wedding", dan "Soft Tactile" tampil sama.
   Sekarang skema disusun `domain/SkemaTema.kt` dari palet masing-masing (`bg1`, `bg2`, `onBg`,
   `muted`) untuk terang **dan** gelap.
3. **Kontras teks dijamin, bukan diandaikan.** `domain/TemaKontras.kt` menghitung luminans relatif
   dan rasio WCAG murni Kotlin. Setiap warna teks diperiksa: bila palet menghasilkan kontras < 4,5:1,
   warnanya diganti hitam/putih yang paling terbaca. `SkemaTemaTest` menyapu **13 preset × 2 mode**
   = 26 skema dan gagal bila ada satu pasangan di bawah ambang.
4. **Warna status tidak lagi tenggelam.** Hijau `#54D9A0` (agenda berlangsung) hanya punya kontras
   ~1,9:1 di atas kartu putih. Kini lewat `warnaStatusAman()` → `TemaKontras.aman()`: warna tetap
   hijau/oranye (maknanya tidak hilang) tetapi didekatkan ke gelap/terang sampai lolos ambang.
   Dipakai di Dasbor, Detail Acara, dan tab Agenda.
5. **Penjaga baru `tools/check_warna_tema.py`** (dijalankan di CI): menolak `Color.Black`,
   `Color.White`, dan `Color(0xFF…)` di layar bertema, kecuali berkas yang terdaftar beserta
   alasannya (panggung pemutar, kanvas editor, overlay di atas gambar, identitas merek, remote
   bergaya neon). Ada `--self-test`; diuji dengan mencabut izin `MediaPreview.kt` → penjaga langsung
   menunjuk baris 288 (`Color.Black`) dan 304 (`Color.White`).
6. **Uji piksel di emulator** (`PratinjauTemaTest`): menyemai satu berkas media, membuka pratinjau,
   lalu membaca piksel layar — tema terang wajib **luminans > 0,5**, mode gelap **< 0,35**. Bukti
   visual: `18-pratinjau-tema-terang.png` dan `18b-pratinjau-tema-gelap.png`.
7. Uji: **118 JVM** (+4 `SkemaTemaTest`) dan **22 instrumentasi** (+3 `PratinjauTemaTest`).
   Versi naik ke **0.9.3 (versionCode 30)**.

**Catatan audit yang sengaja belum diubah:** layar **Remote** memakai palet neon gelap sendiri
(`ui/remote/NeoUi.kt`, 15 warna, dipakai 193 tempat). Ini bukan kelalaian melainkan panggung
kontrol bergaya konsol; menyamakannya dengan tema butuh perancangan ulang token dan menjadi
kandidat Iterasi 79. Galeri, Pengaturan, Dasbor, dan tab lain sudah mengikuti tema.

### Iterasi 77 — Media tidak pernah tertimpa, sebab gagal ekspor, pembersih media teruji
1. **Bug: berkas media bisa tertimpa saat memulihkan ZIP.** `ArchiveBackup.restoreStaged()`
   menyalin berkas ke folder media dengan `overwrite = true`, jadi nama yang kebetulan sama
   (format `jenis_waktu_acak.ext`) dapat menghapus berkas pengguna tanpa jejak. Sekarang:
   nama sama **dan** ukuran sama → dianggap duplikat dan berkas staging dibuang; nama sama
   dengan ukuran berbeda → disimpan sebagai `…_1.ext`, `…_2.ext` sehingga tidak ada yang hilang.
   Diuji dua kasus di `ArchiveBackupTest`.
2. **Sebab kegagalan ekspor tidak lagi ditelan**: `galatEkspor` di `SettingsViewModel`
   membuat Toast berbunyi `Gagal membuat cadangan: gagal membuka berkas keluaran`
   (dulu selalu "Gagal membuat cadangan" tanpa penjelasan apa pun).
3. **Pembersih media dipisah & diuji**: keputusan "berkas ini masih dipakai atau tidak"
   pindah ke `domain/MediaUsage.kt` (fungsi murni) dan dipakai `MediaLibraryViewModel`.
   `MediaUsageTest` (4 uji) menjaga tiga aturan berisiko: path yang dipakai acara/slide/brand
   selalu dilindungi, path kosong tidak pernah menjadi kandidat, dan urutan hasil stabil.
   Fitur ini menghapus berkas dari HP pengguna — kesalahan di sini berarti media slide hilang.
4. **Nomor tangkapan layar dirapikan** (lubang 17–18 akibat uji yang dibatalkan pada Iterasi 74)
   menjadi berurutan `…15-chip-panel-tutup`, `16-chip-panel-buka`, `17-chip-hasil-pulih`;
   daftar cadangan pengambilan di CI ikut diperbarui.
5. **Uji JVM bertambah 6** (2 `ArchiveBackupTest`, 4 `MediaUsageTest`) → total **114 unit test**;
   instrumentasi **19**.
6. Versi naik ke **0.9.2 (versionCode 29)**.

### Iterasi 76 — Penjaga rantai migrasi, impor ZIP yang lebih aman, I/O keluar dari komposisi
1. **Penjaga baru `tools/check_migrasi.py`** (dijalankan di job pemeriksaan statis): membaca
   `AppDatabase.kt` dan memastikan rantai `MIGRATIONS` utuh 1→16 tanpa lompatan, duplikat, atau
   kelas yang lupa didaftarkan. Kesalahan seperti ini **tidak** menggagalkan kompilasi — Room baru
   menolaknya saat HP pengguna lama membuka aplikasi, dan `fallbackToDestructiveMigration` bisa
   menghapus data. Diuji dengan sengaja menghapus `Migrasi14Ke15` dari daftar: penjaga langsung
   melaporkan "versi tanpa migrasi: [15]" dan keluar dengan kode 1.
2. **Impor ZIP dibalik urutannya (perbaikan)**: berkas media dipindahkan **dulu**, baru basis data
   diganti. Bila penyalinan media gagal, data acara tetap utuh (tidak ada slide yang menunjuk
   berkas hilang); bila impor basis data gagal setelah media tersalin, sisanya hanya "media tidak
   terpakai" yang bisa dibersihkan dari Media Library — bukan data rusak.
3. **Pesan kegagalan pemulihan tidak lagi ditelan**: `SettingsViewModel.galatPulihkan` menyimpan
   sebab sebenarnya (mis. "Ruang tidak cukup untuk berkas media (3,2 GB > 1,4 GB bisa dipakai)"),
   dan Toast berbunyi `Pemulihan gagal: <sebab>` alih-alih "berkas tidak valid" untuk semua kasus.
4. **Pembacaan preferensi keluar dari komposisi**: `MainActivity.onCreate` memuat
   `NavDockPrefs` & `PanelPrefs` **sebelum** `setContent`, jadi bingkai pertama tidak lagi
   melakukan pembacaan berkas dari dalam composable.
5. **Dokumen usang diperbaiki**: README menyebut `AppDatabase` **v7** padahal sudah **v16**.
6. **Uji instrumentasi baru**: `chipPanelMenampilkanHasilPemulihanCadangan` menulis preferensi
   seperti hasil `importAll` (Studio & Remote tertutup), membuka Pengaturan, lalu memastikan chip
   berbunyi `Studio ✕`, `Remote ✕`, dan `Beranda ✓` (tangkapan `19`). Instrumentasi **19** uji;
   JVM tetap **108**.
7. Versi naik ke **0.9.1 (versionCode 28)**.

### Iterasi 75 — JDK 27 di seluruh CI, preferensi tampilan ditulis setelah transaksi, satu formatter panel
1. **Seluruh CI naik ke JDK 27** (static-check, build+unit test, rilis, androidTest, emulator).
   Job rilis sudah membuktikannya pada Iterasi 74 (APK rilis bertanda tangan terbangun di JDK 27),
   jadi sekarang dipakai seragam; tabel "Rantai versi build" menandai **JDK 27 + Gradle 9.9.4**
   sebagai pasangan resmi dan JDK 25 sebagai cadangan.
2. **Bug: preferensi tampilan ditulis di dalam transaksi Room.** `BackupManager.importAll`
   memanggil `navPrefs.pulihkan()` di dalam `db.withTransaction { … }`. Bila transaksi gagal
   setelah titik itu, posisi navigasi & panel sudah terlanjur berubah sementara data acara batal
   dipulihkan — pengguna melihat tata letak "berubah setengah". Sekarang penulisan preferensi
   dilakukan setelah transaksi benar-benar sukses.
3. **Satu formatter panel** (`RingkasanPanel.tersembunyi` / `ekorTersembunyi` / `jumlahTerbuka`)
   dipakai bersama oleh baris Pengaturan **dan** pratinjau cadangan, sehingga keduanya tidak bisa
   lagi menuliskan daftar panel dengan gaya berbeda.
4. **Uji ujung-ke-ujung berkas ZIP nyata** (`CadanganZipTest`): tampilan diatur (navigasi kiri,
   dock tersembunyi, panel Media ditutup) + tema diubah, lalu
   `exportAll → JSON → ArchiveBackup.exportToZip` ke berkas, dibaca ulang dengan `previewZip`
   (jalur yang sama dengan dialog pratinjau), dan ringkasan yang disusun dari hasil baca harus
   memuat `Tampilan: Navigasi kiri • dock tersembunyi … (Media ✕)` dan `Tema: Luxury Gold · mode gelap`.
   Tema & panel dikembalikan di `@After` agar uji lain tidak terpengaruh.
5. **Uji JVM bertambah 1** (`daftar_tersembunyi_dan_akhirannya_dipakai_bersama`) → total
   **108 unit test**; instrumentasi **17**.
6. Versi naik ke **0.9.0 (versionCode 27)** karena rantai build resmi berpindah ke JDK 27.

### Iterasi 74 — Audit bug: pemulihan panel sebagian, ringkasan menyesatkan, tema di pratinjau
1. **Bug: pemulihan panel sebagian menghasilkan keadaan campuran.** `NavPrefsStore.pulihkan()`
   dulu hanya menulis kunci panel yang ADA di berkas. Berkas yang hanya menyebut
   `media_detail` membuat tiga panel lain mempertahankan nilai lama HP — berbeda dari
   ringkasan `3/4 panel terbuka (Media ✕)` yang dibaca pengguna sebelum menekan Pulihkan.
   Sekarang keempat kunci selalu ditulis; kunci yang tidak ada kembali ke bawaan (terbuka).
2. **Bug: peta panel kosong dilaporkan "0/4 panel terbuka".** `NavigasiBackup.ringkas()`
   menghitung `panelSah().count { it.value }`, sehingga berkas yang tidak menyebut panel
   sama sekali tampak seperti "semua panel tertutup" — bertentangan dengan perilaku
   aplikasi (`PanelPrefs.terbuka` dan `RingkasanPanel` menganggap kunci yang tidak ada = terbuka).
   Kini dihitung `PANEL_DIKENAL.count { panelSah()[it] != false }`.
3. **Bug tampilan: kalimat ganda di dialog pemulihan.** Teks dialog diawali `"Isi berkas: "`
   padahal ringkasannya sudah berupa kalimat penuh — hasilnya
   "Isi berkas: Berkas cadangan ini tidak berisi data". Awalan itu dihapus.
4. **Pratinjau kini menyebut tema & mode gelap**: berkas cadangan juga memuat
   `SettingsEntity`, jadi baris ketiga berbunyi `Tema: Islamic Emerald · mode gelap`
   (`domain/RingkasanTema.kt`, bebas Compose agar bisa diuji JVM). Uji instrumentasi
   `RingkasanTemaInstrumentasiTest` memastikan daftar nama itu tidak melenceng dari
   `AppThemes.presets` (13 tema) — tanpa itu, menambah tema baru akan menampilkan id mentah.
5. **Uji instrumentasi baru untuk pemulihan panel sebagian**:
   `berkas_dengan_panel_sebagian_dipulihkan_menyeluruh` (di `CadanganTampilanTest`)
   memulihkan berkas yang hanya menyebut `media_detail`, memastikan tiga panel lain kembali
   terbuka, lalu mengembalikan data acara seperti semula (karena `importAll` mengosongkan
   basis data). Catatan: percobaan pertama memakai uji "pil Detail berkas muncul setelah
   panel ditutup" — **dibatalkan** karena pil itu hanya ada pada tata letak dua panel
   (lanskap), sedangkan memutar emulator CI sengaja dihindari sejak Iterasi 66; jalur itu
   diverifikasi lewat `tools/uji_lanskap.sh` di HP sungguhan.
   CI juga diperbaiki: kegagalan di tahap **konfigurasi** Gradle (bukan uji) kini
   dilaporkan lewat anotasi "Penyebab build gagal" berisi blok *What went wrong* —
   sebelumnya hanya tampil sebagai "BUILD FAILED in 18s" tanpa sebab.
6. **`tools/uji_lanskap.sh --panel buka|tutup`**: memotret lanskap dengan keempat panel
   pendamping tertutup (`tanwir_panel.xml` ditulis lewat `adb push` + `run-as`).
7. **JDK 27 terbukti jalan**: job rilis dijalankan dengan JDK 27 dan **berhasil**
   (`Set up JDK 27 (uji coba rantai versi)` → APK rilis bertanda tangan terbangun). Gradle 9.9.4
   memang sudah memenuhi syarat JDK 27 dan `check_build_chain.py --strict` menerimanya; job
   utama tetap di JDK 25 sampai keputusan menaikkan seluruh rantai diambil.
8. **Uji JVM bertambah 5** (4 `RingkasanTemaTest` + 1 baris tema di `RingkasanCadanganTest`)
   dan 3 uji panel lama disesuaikan → total **107 unit test**; instrumentasi **16**.
9. Versi naik ke **0.8.5 (versionCode 26)**.

### Iterasi 73 — Panel bisa diatur dari Pengaturan, pratinjau lebih jelas, Gradle 9.9.4
1. **Chip panel yang bisa diketuk**: baris keadaan panel (Iterasi 72) kini berupa empat
   `FilterChip` — `Beranda ✓`, `Studio ✓`, `Media ✕`, `Remote ✓` — yang langsung
   menampilkan/menyembunyikan panel terkait tanpa harus mencari tombol sembunyikan di tiap
   layar. Di bawahnya tetap ada ringkasan satu baris `Saat ini: …` dan tombol
   "Kembalikan tampilan bawaan".
2. **Pratinjau menyebut panel mana yang tersembunyi**: `NavigasiBackup.panelTersembunyi()`
   membuat dialog pemulihan menampilkan `2/4 panel terbuka (Media, Remote ✕)` — bukan hanya
   angka — sehingga pengguna tahu persis apa yang akan berubah di HP-nya.
3. **Gradle 9.6.0 → 9.9.4**: anotasi CI (`Gradle 9.6.0 is out of date`) ditindaklanjuti
   dengan versi stabil terbaru (9.9.4, rilis 10 Des 2026), masih dalam batas JDK 25 menurut
   `tools/check_build_chain.py` (Gradle 9.8+ mendukung JDK 27, jadi JDK 27 kini hanya perlu
   diuji). Tabel rantai versi di README ikut diperbarui.
4. **Uji instrumentasi chip panel**: `chipPanelDiPengaturanMenyembunyikanDanMenampilkan`
   membuka tab Atur, mengetuk chip `Media ✓` → preferensi `media_detail` menjadi `false` dan
   label berubah `Media ✕` → mengetuk lagi mengembalikannya. Tangkapan `15-chip-panel-tutup`
   dan `16-chip-panel-buka` ikut diunggah. Uji tombol "Kembalikan tampilan bawaan" kini
   menggulir sampai tiga layar karena kartu Pengaturan bertambah panjang.
5. **Uji JVM bertambah 2** (`panel_tersembunyi_disebut_urut_dan_lengkap`,
   `tanpa_panel_tersembunyi_tidak_ada_kurung`) + 1 asersi baru pada uji ringkasan →
   total **102 unit test**; instrumentasi **14**.
6. Versi naik ke **0.8.4 (versionCode 25)**.

### Iterasi 72 — Keadaan panel terlihat, berkas lama dijelaskan, CI dipensiunkan dari Node 20
1. **Pengaturan menyebut keadaan panel**: di bawah pilihan posisi navigasi kini ada baris
   `Panel pendamping: Beranda ✓ · Studio ✓ · Media ✕ · Remote ✓` (Iterasi 72,
   `domain/RingkasanPanel.kt`). Sebelumnya pengguna hanya melihat posisi navigasi, padahal
   panel yang disembunyikan juga ikut tercadang — sumber kebingungan "kok panel saya hilang
   di HP baru". Baris ini dibaca dari peta state bersama, jadi langsung berubah saat panel
   di-hide atau dipulihkan dari cadangan.
2. **Berkas cadangan lama dijelaskan, bukan dibiarkan kosong**: `NavigasiBackup.ringkasAtauLama()`
   membuat pratinjau berkas sebelum 0.7.0 menampilkan
   `Tampilan: tidak tercatat (berkas lama)` — pengguna tahu pengaturan tampilan memang tidak
   ada di berkas itu, bukan rusak.
3. **Uji posisi dock yang sesungguhnya**: instrumentasi
   `posisiNavigasiMenentukanSisiDock` mengubah posisi ke `KIRI` lalu `KANAN` dan memeriksa
   `visibleBounds` tombol ✕ — di paruh kiri, lalu di paruh kanan layar. Tangkapan
   `13-dock-kiri` & `14-dock-kanan` ikut diunggah.
4. **Uji ujung-ke-ujung diperluas**: `CadanganTampilanTest` kini juga memeriksa baris
   `PanelPrefs.ringkas()` setelah pemulihan (`Media ✕`, `Studio ✕`, `Beranda ✓`).
5. **CI naik versi aksi**: `actions/checkout@v7`, `actions/setup-python@v7`,
   `actions/upload-artifact@v7`, `gradle/actions/*@v6` (sebelumnya v4/v5 yang berjalan di
   Node 20 — setiap job mencetak peringatan pensiun). `actions/setup-java@v6` tetap.
6. **Uji JVM bertambah 4** (`RingkasanPanelTest` 3 uji + `ringkasAtauLama` di
   `NavigasiBackupTest`) → total **100 unit test**; instrumentasi **13**.
7. Versi naik ke **0.8.3 (versionCode 24)**.

### Iterasi 71 — Bukti uji lebih terlihat, cadangan diuji ujung-ke-ujung
1. **Anotasi gambar diperluas**: CI sekarang mengecilkan `08-navigasi-tersembunyi`,
   `11-digeser-terbuka`, dan `12-tampilan-bawaan` (selain Beranda & Remote), sehingga
   hasil uji navigasi bisa dilihat langsung dari halaman PR tanpa mengunduh artefak.
2. **Uji instrumentasi ujung-ke-ujung `CadanganTampilanTest`** — rantai yang dipakai
   pengguna saat pindah HP diuji di perangkat sungguhan: atur posisi `KIRI` + dock
   tersembunyi + dua panel ditutup → `BackupManager.exportAll()` → ubah ke `BAWAH` +
   dock terbuka + panel dibuka → `importAll(berkas)` → `muatUlang()` → **tampilan lama
   kembali tanpa menutup aplikasi**, jumlah acara tidak berubah, dan pratinjau berkas
   memuat baris "Tampilan: …" dengan "Navigasi kiri" serta "2/4 panel terbuka".
   (Kode i67–i69 sebelumnya hanya diuji satuannya; sekarang diuji juga sebagai sistem.)
3. **Uji ketahanan panel**: `panel_tersembunyi_bertahan_setelah_dibaca_ulang_dari_penyimpanan`
   menyembunyikan panel Remote lalu membuang seluruh peta state dan membacanya ulang dari
   `SharedPreferences` — meniru aplikasi ditutup lalu dibuka. Diperiksa juga bahwa berkas
   preferensi hanya berisi empat kunci panel yang dikenal.
4. **`tools/uji_lanskap.sh` kini punya opsi**: `--posisi kanan|kiri|bawah`, `--tersembunyi`,
   dan `--folder <dir>`. Preferensi navigasi ditulis lewat `adb push` + `run-as`
   (pemaksaan berhenti aplikasi lebih dulu agar tidak ditimpa), lalu aplikasi dibuka dan
   keenam tangkapan diambil; rotasi tetap dikembalikan lewat `trap … EXIT`. Pada build
   rilis (tidak debuggable) skrip memberi tahu bahwa preferensi dilewati, bukan gagal.
5. **Uji instrumentasi bertambah 2 → total 12**; uji JVM tetap **96**.
6. Versi naik ke **0.8.2 (versionCode 23)**.

### Iterasi 70 — Akar masalah artefak tangkapan layar CI yang selalu kosong
1. **Penyebab ditemukan, bukan sekadar ditambal.** Artefak `tangkapan-emulator` selama ini
   hanya ±1 KB. Anotasi baru di CI menunjukkan jawabannya: `run-as: unknown package:
   com.tanwir.studio` — AGP **menghapus** aplikasi setelah `connectedDebugAndroidTest`,
   jadi folder `files/tangkapan` sudah tidak ada saat CI mencoba mengambilnya.
2. **Perbaikan**: uji dijalankan dengan
   `-Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true` (cara yang sama dipakai
   nowinandroid & fdroidclient), sehingga aplikasi tetap terpasang sesudah uji.
3. **Pengambilan dibuat tahan berubah**: seluruh folder diambil sebagai satu aliran
   `tar` (`adb exec-out run-as com.tanwir.studio tar -cf - files/tangkapan`), bukan daftar
   nama tetap — dua belas tangkapan (termasuk `08`…`12` dari Iterasi 67–69) ikut otomatis.
4. **Tidak lagi gagal senyap**: CI melaporkan anotasi "Isi folder tangkapan" dan
   "Jumlah tangkapan: N berkas". Bila folder tetap kosong, CI memasang APK dan memotret
   layar aplikasi yang berjalan (`01-layar-hidup.png`) sebagai bukti minimal.
5. Versi tetap **0.8.1 (versionCode 22)** — perubahan hanya pada alur CI.

### Iterasi 69 — Aksesibilitas navigasi, uji geser nyata, dan skrip lanskap
1. **Pegangan navigasi kini ramah pembaca layar.** `PeganganNav` dan
   `PeganganNavBawah` punya `contentDescription` ("Buka navigasi"), `stateDescription`
   "Navigasi tersembunyi", dan `onClickLabel` — TalkBack membacakan keadaan serta aksi
   yang tersedia, tidak lagi "tombol tanpa nama". Tujuan pada dock dan kapsul bawah
   memakai `onClickLabel = "Buka <tab>"` + `selected` sehingga tab aktif ikut disebut.
2. **Areal sentuh pegangan samping dilebarkan** dari 16×64 dp menjadi 28×88 dp (bentuk
   yang terlihat tetap 16×64 dp). Tombol ✕ pada kapsul bawah 40 dp.
3. **Geseran tepi tidak lagi ditelan gestur sistem.** Pegangan memakai
   `Modifier.systemGestureExclusion()`, jadi geseran dari tepi kanan/kiri sampai ke
   Compose alih-alih memicu "kembali".
4. **Uji instrumentasi nyata untuk perilaku baru** (bukan hanya kompilasi):
   `peganganNavigasiBisaDigeserUntukMembuka` menyembunyikan dock lalu **menggeser**
   pegangan dengan `UiDevice.swipe` dan memastikan dock terbuka;
   `tombolKembalikanTampilanBawaanMemulihkanTataLetak` menyetel keadaan "berantakan"
   (kapsul bawah + dock tersembunyi), menekan tombol di Pengaturan, lalu memeriksa
   posisi kembali `KANAN`, dock terbuka, dan keempat panel kembali `true`.
   Total **10 uji instrumentasi** (sebelumnya 8).
5. **Ringkasan cadangan dua baris**: pengaturan tampilan dipisah ke baris kedua
   ("Isi berkas: 3 acara · 24 slide" / "Tampilan: Navigasi kanan • dock terbuka •
   4/4 panel terbuka") agar tidak terpotong di layar 360 dp.
6. **Skrip lanskap untuk HP sendiri**: `tools/uji_lanskap.sh` memutar layar lewat
   `adb shell settings put system user_rotation`, mengambil tangkapan Beranda, ringkasan,
   dan Studio, lalu mengembalikan rotasi semula (trap `EXIT`). Pemutaran layar emulator
   CI **tetap tidak dilakukan** — pada Iterasi 66 cara itu memacetkan `system_server`,
   sehingga verifikasi lanskap dijalankan di perangkat nyata.
7. **Uji JVM bertambah 1** (`berkas_kosong_namun_bertampilan_tetap_menyebut_tampilan`)
   dan 2 uji ringkasan tampilan disesuaikan ke format dua baris → total **96 unit test**.
8. Versi naik ke **0.8.1 (versionCode 22)**.

### Iterasi 68 — Audit lanjutan: panel langsung berlaku, pegangan bisa digeser
1. **Perbaikan bug: panel tidak berubah setelah memulihkan cadangan.** Dulu keadaan panel
   dibaca sekali per layar lewat `remember(kunci)`, jadi nilai dari berkas cadangan baru
   terpakai setelah aplikasi ditutup. Kini `ui/common/DuaPanel.kt` menyimpan satu peta
   state bersama (`PanelPrefs` + `SaklarPanel`), dan `SettingsViewModel.segarkanNavigasi()`
   memanggil `PanelPrefs.muatUlang()` pada ketiga jalur pemulihan (cadangan otomatis,
   berkas JSON, berkas ZIP). Keempat layar (Beranda, Studio, Media, Remote) memakai API
   baru `saklar.terbuka` / `saklar.ubah(nilai)`, tanpa `MutableState` mentah.
2. **Pratinjau sebelum memulihkan kini menyebut pengaturan tampilan.** `RingkasanCadangan.Isi`
   punya bidang `tampilan`, sehingga dialog isi berkas menampilkan mis.
   "3 acara · 24 slide · Navigasi kanan • dock tersembunyi • 2/4 panel terbuka" —
   pengguna tahu tata letaknya ikut berubah sebelum menekan Pulihkan.
3. **Pegangan navigasi bisa digeser, bukan hanya diketuk.** `PeganganNav` (tepi kiri/kanan)
   dan `PeganganNavBawah` sekarang menerima geseran ke dalam layar dengan ambang 24 dp plus
   getar halus; ketukan tetap bekerja seperti sebelumnya. Area sentuh pegangan dilebarkan
   (88×36 dp untuk pegangan bawah) agar mudah dijangkau ibu jari tanpa memperbesar bentuknya.
4. **Bug tata letak bar bawah diperbaiki.** Lima tujuan berlebar tetap 62 dp + tombol ✕
   34 dp meluap di layar 360 dp; sekarang tiap tujuan memakai `weight(1f)` (lebar adaptif)
   dan tombol ✕ berukuran 40 dp dengan sasaran sentuh lebih lega.
5. **Tombol "Kembalikan tampilan bawaan"** di Pengaturan → Posisi navigasi: sekaligus
   mengembalikan dock ke kanan, menampilkan dock, dan membuka keempat panel pendamping.
6. **Audit cakupan tema & radius:** keduanya sudah ikut tercadang sejak dulu karena
   `FullBackup.settings` memuat `SettingsEntity` (tema, mode gelap, radius, depth, Brand Kit) —
   tidak ada pekerjaan tambahan yang diperlukan; kesimpulan ini dicatat agar tidak
   dikerjakan dua kali.
7. **Uji JVM bertambah 4** (2 di `RingkasanCadanganTest`: tampilan ikut tampil & nilai kosong
   tidak menyisakan kata menggantung; 2 di `NavigasiBackupTest`: peta panel kosong dihitung
   0/4 dan kunci liar tidak menambah hitungan) → total **95 unit test** + 8 instrumentasi.
8. Versi naik ke **0.8.0 (versionCode 21)**.

### Iterasi 67 — Pengaturan tampilan ikut tercadang & kapsul bawah bisa di-hide
1. **Cadangan kini membawa pengaturan tampilan** (`domain/NavigasiBackup.kt`,
   `data/repository/NavPrefsStore.kt`): posisi navigasi (Kanan/Kiri/Bawah), keadaan dock
   terbuka/tersembunyi, dan panel mana saja yang disembunyikan (Beranda, Studio, Media,
   Remote). Bagian `"navigasi"` pada `backup.json` bersifat **opsional** — berkas lama tanpa
   bagian ini tetap bisa dipulihkan, dan aplikasi versi lama mengabaikan bagian ini
   (`ignoreUnknownKeys`). Setelah dipulihkan, `NavDockPrefs.muatUlang()` membuat posisi baru
   langsung berlaku tanpa menutup aplikasi.
2. **Nilai asing dibersihkan** sebelum ditulis: `NavigasiBackup.posisiSah()` memetakan nilai
   tak dikenal ke `KANAN`, `panelSah()` hanya meloloskan empat kunci panel yang dikenal —
   berkas kiriman orang lain tidak bisa menyuntikkan kunci preferensi liar.
3. **Kapsul bawah juga bisa di-hide** (pilihan navigasi "Bawah"): tombol ✕ menyisakan
   pegangan kecil di tengah bawah; konten otomatis memakai tinggi penuh.
4. **Beranda menandai kartu yang diringkas** — garis aksen di kiri kartu yang sedang
   tampil di panel ringkasan, sehingga hubungan dua panel terlihat jelas di lanskap.
5. **Uji JVM baru** `NavigasiBackupTest` (7 uji): berkas lama tanpa `navigasi` tetap
   terbaca, posisi asing jatuh ke `KANAN`, kunci panel liar dibuang, ringkasan teks benar,
   serialisasi bolak-balik, dan `FullBackup` lama/baru dapat dibaca.
6. Versi naik ke **0.7.0 (versionCode 20)**.

### Iterasi 66 — Penyempurnaan navigasi & ingatan panel
Tindak lanjut Iterasi 65: semua pilihan navigasi kini bisa diatur dari Pengaturan, rel lanskap
juga bisa disembunyikan, dan keadaan panel diingat antar sesi.
1. **Posisi navigasi dapat dipilih** di **Pengaturan → Navigasi → Posisi navigasi**:
   **Kanan** (bawaan), **Kiri**, atau **Bawah** (kapsul ringkas 56 dp). Pilihan disimpan
   sebagai state global + `SharedPreferences`, jadi berlaku seketika tanpa menutup aplikasi
   dan tetap diingat setelah aplikasi ditutup. Di lanskap navigasi selalu di samping
   (pilihan Bawah memakai sisi kanan) agar tinggi layar tidak termakan kapsul.
2. **Rel lanskap bisa disembunyikan**: tombol ✕ di ujung rel menyisakan pegangan tipis di
   tepi; ketuk pegangan untuk memunculkannya lagi. Isi layar otomatis melebar penuh.
3. **Keadaan panel diingat** (`ui/common/DuaPanel.kt` → `ingatPanelTerbuka`): panel yang
   Anda sembunyikan di Beranda, Studio, Media, atau Remote tetap tersembunyi saat aplikasi
   dibuka lagi — sampai ditekan pil "Tampilkan".
4. **Ringkasan Beranda mengikuti acara terakhir dibuka** (`sorotId`), bukan selalu acara
   teratas daftar.
5. **Uji emulator navigasi**: `AplikasiSmokeTest.navigasiBisaDisembunyikanDanDibuka`
   menekan ✕ pada dock, memastikan pegangan "Buka navigasi" muncul, lalu membukanya lagi
   (tangkapan `08-navigasi-tersembunyi`, `09-navigasi-terbuka`).
   Catatan jujur: percobaan menguji dengan **memutar perangkat** ke lanskap dibatalkan —
   di emulator headless CI rotasi membuat `system_server` macet sehingga tiga uji
   berikutnya tidak bisa membuka aplikasi. Uji lanskap sungguhan masih dilakukan manual.
6. Versi naik ke **0.6.0 (versionCode 19)**.

### Iterasi 65 — Navigasi dock samping & dua panel yang bisa di-hide
Permintaan pengguna: semua HP harus bisa menyesuaikan diri; di lanskap dua panel dengan
fitur **hide**; di tegak navigasi **melayang di tepi** seperti panel tepi Android terbaru,
bisa disembunyikan dan dipindah ke kiri/kanan — untuk Beranda, Studio, Media, dan Remote.
1. **Dock navigasi tegak** (`ui/nav/DockNav.kt`): kapsul tegak 54 dp di tepi kanan (bawaan)
   berisi lima tujuan, dua tombol kecil — **pindah sisi** (kiri ⇄ kanan) dan **sembunyikan**.
   Saat disembunyikan hanya tersisa pegangan 16×64 dp di tepi; sekali ketuk dock terbuka lagi.
   Posisi (kiri/kanan) dan keadaan terbuka/sembunyi **diingat** lewat `SharedPreferences`
   (`tanwir_nav_dock`), tanpa migrasi basis data.
2. **Konten tidak tertutup**: selama dock terbuka, `NavHost` diberi ruang 60 dp di sisi itu;
   saat dock ditutup, konten kembali selebar layar. Kapsul navigasi bawah 76 dp dihapus —
   tinggi layar sepenuhnya untuk isi.
3. **Rel lanskap mengikuti sisi pilihan**: `NavRailSamping` (`NavRailLanskap` lama) dipasang
   di kiri **atau** kanan sesuai pilihan pengguna, jadi satu pengaturan berlaku di dua
   orientasi.
4. **Dua panel + hide di Beranda**: di lanskap lebar Beranda dibagi menjadi daftar acara
   (60%) dan **ringkasan acara** (40%) berisi nama, waktu, lokasi, status, serta tombol
   **Buka acara / Edit / Tayangkan**. Panel ringkasan bisa disembunyikan (tombol ✕) dan
   dimunculkan lagi lewat pil "Ringkasan acara" di pojok.
5. **Dua panel + hide di Studio**: panel daftar template bisa ditutup sehingga pratinjau
   hidup memakai seluruh lebar; pil "Daftar template" mengembalikannya.
6. **Dua panel + hide di Media Library**: panel detail berkas bisa ditutup sehingga kisi
   berkas melebar penuh; pil "Detail berkas" membukanya kembali.
7. **Dua panel + hide di Remote**: panel "Kendali lain" (daya, live & audio, fungsi cepat)
   bisa ditutup sehingga panel navigasi memakai seluruh lebar — berguna saat acara
   berlangsung dan operator hanya butuh tombol arah.
8. Versi naik ke **0.5.0 (versionCode 18)**.

### Iterasi 64 — Lanskap HP benar-benar bisa dipakai
Laporan pengguna (disertai tangkapan layar): saat HP dimiringkan, hampir semua layar tidak
bisa dipakai — FAB menutupi kotak pencarian, kartu acara memakan seluruh tinggi, panel
remote bertumpuk, dan bilah navigasi bawah tetap menghabiskan 58 dp tinggi.
1. **Navigasi pindah posisi otomatis**: di lanskap, kapsul bawah diganti **rel kiri**
   (`NavRailLanskap`, lebar 78 dp, tinggi penuh) dengan ikon + label 9 sp. `NavHost` tidak
   lagi menyisakan ruang bawah di lanskap, sehingga ±58 dp tinggi kembali ke konten.
   Di tegak kapsul bawah tetap seperti sebelumnya.
2. **Header diringkas, fungsi dipindah**: `ui/common/RingkasLanskap.kt` menambahkan
   `lanskapSekarang()`, `TopBarRingkas` (bar judul 44 dp) dan `TabRingkas` (bilah tab
   38 dp). Sembilan layar memakainya di lanskap: Beranda, Detail acara, Studio, Media
   Library, Panduan, Laporan, Pengaturan, Theme Studio, dan Editor acara. Aksi yang dulu
   ada di header (menu ⋮, Panduan, Theme Studio, impor JSON) tetap ada — dipanggil dari
   bar ringkas lewat lambda bersama.
3. **Beranda**: tombol **Acara Baru** pindah ke bar judul (ikon +) di lanskap sehingga
   tidak lagi menutupi pencarian; kartu "Panduan memulai" & judul "Acara saya"
   disembunyikan; daftar acara memakai `weight(1f)` + kotak pencarian 50 dp supaya
   benar-benar tergulir; `EmptyState` dapat sisa tinggi + gulir.
4. **Detail acara**: `EventHeaderRingkas` satu baris ±56 dp (logo 38 dp, nama, tanggal ·
   pukul · lokasi, chip status, tombol ▶ Mulai presentasi) menggantikan kartu header
   ±210 dp; tab memakai `TabRingkas` sehingga daftar agenda/slide/teks berjalan akhirnya
   terlihat di layar 335 dp.
5. **Studio dua panel**: di lanskap pratinjau hidup di panel kiri (52%) dan kategori +
   daftar template di panel kanan (48%); potongan tampilan diekstrak menjadi lambda
   `pratinjauStudio`/`pemilihKategori`/`daftarTemplate`/`tombolBuat` agar tegak tetap
   satu kolom.
6. **Remote**: kepala remote versi ringkas (subjudul & lencana disembunyikan), bilah
   status bawah dihilangkan, spanduk "siap dikendalikan" yang hijau normal tidak
   ditampilkan (pesan masalah tetap muncul), dan jarak vertikal dipersempit — panel
   navigasi/kamera/live kini punya ±220 dp, bukan nyaris nol.
7. **Media Library**: tombol impor pindah ke bar judul, teks penjelasan & kartu
   penyimpanan diringkas (satu baris "Media: … • Ruang bisa dipakai: …"), progres bar
   dan tombol pembersihan hanya di tegak, kotak pencarian 50 dp.
8. Versi naik ke **0.4.0 (versionCode 17)**.

### Iterasi 63 — Keempat kandidat dikerjakan sekaligus
1. **Pratinjau ZIP bertahap & bisa dibatalkan**: `ArchiveBackup.previewZip` kini menerima
   callback kemajuan dan pemeriksa pembatalan (diperiksa tiap 16 KB), lalu
   `SettingsViewModel.periksaCadangan` menampilkan indikator kemajuan
   ("Membaca isi berkas… 42 MB terbaca") dengan tombol **Batalkan**. Tombol
   **Pulihkan** baru aktif setelah isi berkas benar-benar terbaca
   (`ringkasSiapPulihkan`), jadi tidak mungkin menimpa data dengan berkas yang
   belum/setengah diperiksa. Menutup dialog ikut menghentikan pembacaan.
2. **Perbaikan pemeriksa statis yang menyembunyikan kesalahan**: `strip_code` dulu
   menghapus komentar blok **sebelum** komentar baris, sehingga komentar berisi pola
   mime (`video/*`) memasangkan `/*` dengan `*/` ratusan baris di bawahnya — akibatnya
   pemeriksaan kurung memberi hasil palsu. Sekarang memakai `_peta_kode` (satu jalan,
   paham string & kedua bentuk komentar); diuji ulang dengan berkas contoh untuk
   memastikan pemeriksaan ikon tetap menangkap kesalahan nyata.
3. **Dua panel untuk tab Slide**: daftar slide di kiri, panel pratinjau di kanan yang
   menggambar mini slide dengan warna aslinya (`bgColor`/`textColor`/`accentColor`)
   plus tombol Edit / Duplikat / Hapus, dan keterangan objek bebas serta media.
4. **Dua panel untuk Media Library**: kisi adaptif di kiri (berkas terpilih ditandai),
   keterangan berkas + pratinjau besar + "Pratinjau & kelola" + "Hapus berkas"
   (dengan konfirmasi) di kanan; pilihan awal otomatis berkas pertama.
5. **Gaya favorit: salin antar acara** — dialog "Salin gaya dari acara lain"
   (`gayaAcaraLain` digabung dari seluruh acara) menampilkan nama acara asal + warna.
6. **Gaya favorit: berbagi berkas .json** — `BerkasGaya` (beberapa KB) diekspor lewat
   "Bagikan gaya" dan digabungkan lewat "Impor gaya". Aturan penggabungan dipisah ke
   `domain/GayaFavoritMerger.kt`: nama sama memperbarui (bukan duplikat), batas 12 gaya
   per acara dihormati, nama kosong dilewati, dan nilai dari berkas luar dibersihkan
   (warna `#RRGGBB`, posisi, opasitas 30–100, kecepatan 1–5, ukuran 12–40, jeda 0–10).
   Diuji `GayaFavoritMergerTest` (8 kasus).
7. **Uji JVM bertambah**: `GayaFavoritMergerTest`; total **84 unit test** + 7 instrumentasi.
8. Versi naik ke **0.3.4 (versionCode 16)**.
