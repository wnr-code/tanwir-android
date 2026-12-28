package com.tanwir.studio.domain

import com.tanwir.studio.remote.RemoteCommands

/**
 * Satu baris paritas: tombol di **HP layar** dan padanannya di **remote**.
 *
 * @param panduan nama elemen [PanduanLive] yang dijelaskan baris ini
 *   (kosong = kendali tambahan yang tidak perlu dijelaskan di panduan).
 * @param diLayar nama tombol/aksi di HP layar.
 * @param perintah perintah [RemoteCommands] yang dikirim remote untuk aksi itu.
 * @param remote nama tombol di remote.
 * @param catatan hal yang perlu diketahui operator (mis. batasan perangkat).
 */
data class KontrolRemote(
    val panduan: String,
    val diLayar: String,
    val perintah: String,
    val remote: String,
    val catatan: String = ""
)

/**
 * Peta paritas kendali layar ↔ remote (Iterasi 85).
 *
 * Kenapa ada: keluhan lapangan "remote setengah" — banyak tombol di HP layar
 * (ikuti agenda, mode latihan, putar/jeda video, ganti lensa) yang tidak punya
 * padanan di remote, sehingga operator harus berjalan ke HP layar saat acara
 * berlangsung.
 *
 * Peta ini **mengikat** dua hal:
 *  1. setiap elemen [PanduanLive] harus punya baris di sini (atau tercatat di
 *     [pengecualian] dengan alasan yang bisa dibaca operator);
 *  2. setiap [perintah] harus benar-benar dikenali layar ([RemoteCommands.semua]).
 *
 * Keduanya diuji di JVM (`ParitasKontrolTest`), jadi fitur layar yang baru
 * ditambahkan tanpa tombol remote akan langsung menggagalkan uji — bukan
 * ketahuan setelah acara.
 */
object ParitasKontrol {

    /**
     * Kendali yang **sengaja** tidak bisa dijalankan dari remote, beserta alasan
     * yang ditampilkan kepada operator. Bukan "belum dibuat", tetapi keputusan.
     */
    val pengecualian: Map<String, String> = mapOf(
        "Kode pairing remote" to
            "Mengganti kode pairing dari remote akan mengunci HP operator lain yang " +
            "sedang dipakai. Sengaja hanya dari HP layar; remote menampilkan alasan ini."
    )

    val semua: List<KontrolRemote> = listOf(
        KontrolRemote(
            panduan = "Slide berikutnya / sebelumnya",
            diLayar = "Tombol ← → di bar kontrol",
            perintah = RemoteCommands.NEXT,
            remote = "Tombol ← →"
        ),
        KontrolRemote(
            panduan = "Slide berikutnya / sebelumnya",
            diLayar = "Tombol ← di bar kontrol",
            perintah = RemoteCommands.PREV,
            remote = "Tombol ←"
        ),
        KontrolRemote(
            panduan = "Lompat ke slide tertentu",
            diLayar = "Ketuk nomor slide di filmstrip",
            perintah = RemoteCommands.JUMP,
            remote = "Daftar slide → ketuk nomor"
        ),
        KontrolRemote(
            panduan = "Teks berjalan",
            diLayar = "Tombol Teks berjalan",
            perintah = RemoteCommands.RUNNING,
            remote = "Kontrol Live → pil Teks"
        ),
        KontrolRemote(
            panduan = "Teks sponsor",
            diLayar = "Tombol Sponsor di bar kontrol",
            perintah = RemoteCommands.SPONSOR,
            remote = "Pengaturan layar → Teks sponsor"
        ),
        KontrolRemote(
            panduan = "Jam & tanggal di layar",
            diLayar = "Tombol jam",
            perintah = RemoteCommands.CLOCK,
            remote = "Kontrol Live → pil Jam"
        ),
        KontrolRemote(
            panduan = "Daftar slide (filmstrip)",
            diLayar = "Tombol Daftar slide",
            perintah = RemoteCommands.FILMSTRIP,
            remote = "Kontrol Live → pil Daftar"
        ),
        KontrolRemote(
            panduan = "Logo / Brand Kit",
            diLayar = "Tombol Brand Kit",
            perintah = RemoteCommands.BRAND,
            remote = "Pengaturan layar → pil Logo"
        ),
        KontrolRemote(
            panduan = "Logo / Brand Kit",
            diLayar = "Brand Kit → Sunting nama/tagline/warna",
            perintah = RemoteCommands.BRAND_SET,
            remote = "Setelan layar B → Logo / Brand Kit → Sunting",
            catatan = "Ditambahkan pada Iterasi 86."
        ),
        KontrolRemote(
            panduan = "Kamera penceramah (jendela di layar)",
            diLayar = "Tombol kamera (nyala/mati)",
            perintah = RemoteCommands.CAMERA,
            remote = "Kamera → 5 · Kamera HP layar"
        ),
        KontrolRemote(
            panduan = "Kamera penceramah (jendela di layar)",
            diLayar = "Tombol ganti kamera depan/belakang",
            perintah = RemoteCommands.CAMERA_SWITCH,
            remote = "Kamera → pil Lensa depan/belakang"
        ),
        KontrolRemote(
            panduan = "Bingkai siaran kamera",
            diLayar = "Tombol Bingkai",
            perintah = RemoteCommands.FRAME,
            remote = "Pengaturan layar → pil bingkai"
        ),
        KontrolRemote(
            panduan = "Siaran video dari tautan (nobar)",
            diLayar = "Tombol Siaran di bar kontrol",
            perintah = RemoteCommands.STREAM,
            remote = "Pengaturan layar → Siaran video"
        ),
        KontrolRemote(
            panduan = "Siaran video dari tautan (nobar)",
            diLayar = "Pilihan mode penuh/jendela",
            perintah = RemoteCommands.STREAM_MODE,
            remote = "Pengaturan layar → Mode siaran"
        ),
        KontrolRemote(
            panduan = "Siaran video dari tautan (nobar)",
            diLayar = "Sakelar suara siaran",
            perintah = RemoteCommands.STREAM_MUTE,
            remote = "Pengaturan layar → Suara siaran"
        ),
        KontrolRemote(
            panduan = "Siaran video dari tautan (nobar)",
            diLayar = "Letak & ukuran jendela siaran",
            perintah = RemoteCommands.STREAM_LAYOUT,
            remote = "Pengaturan layar → Jendela siaran"
        ),
        KontrolRemote(
            panduan = "Pemutar video pada slide",
            diLayar = "Ketuk gambar video (jeda/putar)",
            perintah = RemoteCommands.MEDIA_TOGGLE,
            remote = "Kontrol Live → pil Video"
        ),
        KontrolRemote(
            panduan = "Pelat nama penceramah",
            diLayar = "Tombol pelat nama",
            perintah = RemoteCommands.PLATE,
            remote = "Pengaturan layar → Pelat nama"
        ),
        KontrolRemote(
            panduan = "Kamera HP operator (siaran pembicara)",
            diLayar = "—",
            perintah = RemoteCommands.CAMERA_FEED,
            remote = "Kamera → Kirim ▸ Jendela 1/2",
            catatan = "Kamera HP operator hanya ada di remote."
        ),
        KontrolRemote(
            panduan = "Kamera HP operator (siaran pembicara)",
            diLayar = "—",
            perintah = RemoteCommands.CAMERA_LAYOUT,
            remote = "Kamera → 2 · Letak & 3 · Ukuran",
            catatan = "Termasuk ukuran Setengah dan Penuh layar (isu #14)."
        ),
        KontrolRemote(
            panduan = "Kamera HP operator (siaran pembicara)",
            diLayar = "—",
            perintah = RemoteCommands.CAMERA_MIRROR,
            remote = "Kamera → 4 · Cermin"
        ),
        KontrolRemote(
            panduan = "Kartu info / iklan",
            diLayar = "Tombol Info",
            perintah = RemoteCommands.OVERLAY,
            remote = "Panel Info → Tampilkan"
        ),
        KontrolRemote(
            panduan = "Kartu info / iklan",
            diLayar = "Tombol tutup kartu info",
            perintah = RemoteCommands.OVERLAY_HIDE,
            remote = "Panel Info → Sembunyikan"
        ),
        KontrolRemote(
            panduan = "Layar darurat",
            diLayar = "Tombol Mode darurat",
            perintah = RemoteCommands.EMERGENCY,
            remote = "Tombol merah Darurat"
        ),
        KontrolRemote(
            panduan = "Layar hitam",
            diLayar = "Tombol Layar hitam",
            perintah = RemoteCommands.BLACK,
            remote = "Panel Daya → Layar hitam"
        ),
        KontrolRemote(
            panduan = "Volume & bisu",
            diLayar = "Tombol volume HP",
            perintah = RemoteCommands.VOLUME_SET,
            remote = "Kontrol Live → penggeser volume"
        ),
        KontrolRemote(
            panduan = "Volume & bisu",
            diLayar = "Tombol bisu",
            perintah = RemoteCommands.AUDIO_MUTE,
            remote = "Kontrol Live → tombol bisu"
        ),
        KontrolRemote(
            panduan = "Timer pemateri",
            diLayar = "Tombol Mulai/Jeda timer",
            perintah = RemoteCommands.TIMER_TOGGLE,
            remote = "Pengaturan layar → Mulai/Jeda"
        ),
        KontrolRemote(
            panduan = "Timer pemateri",
            diLayar = "Tombol Reset timer",
            perintah = RemoteCommands.TIMER_RESET,
            remote = "Pengaturan layar → Reset"
        ),
        KontrolRemote(
            panduan = "Skor, roda undian, dan voting",
            diLayar = "Tombol papan skor",
            perintah = RemoteCommands.SCORE,
            remote = "Lembar Permainan"
        ),
        KontrolRemote(
            panduan = "Skor, roda undian, dan voting",
            diLayar = "Tombol putar roda",
            perintah = RemoteCommands.WHEEL_SPIN,
            remote = "Lembar Permainan → Putar roda"
        ),
        KontrolRemote(
            panduan = "Skor, roda undian, dan voting",
            diLayar = "Tombol voting",
            perintah = RemoteCommands.VOTE,
            remote = "Lembar Permainan → Voting"
        ),
        KontrolRemote(
            panduan = "Ikuti agenda (tautan slide otomatis)",
            diLayar = "Tombol Ikuti agenda",
            perintah = RemoteCommands.AUTO_FOLLOW,
            remote = "Kontrol Live → pil Agenda",
            catatan = "Ditambahkan pada Iterasi 85 (dulu hanya ada di HP layar)."
        ),
        KontrolRemote(
            panduan = "Mode latihan",
            diLayar = "Tombol Latihan di bar kontrol",
            perintah = RemoteCommands.PRACTICE,
            remote = "Kontrol Live → pil Latihan",
            catatan = "Ditambahkan pada Iterasi 85 (dulu hanya ada di HP layar)."
        ),
        KontrolRemote(
            panduan = "Keluar dari presentasi",
            diLayar = "Tombol Ringkasan acara",
            perintah = RemoteCommands.EXIT,
            remote = "Panel Cepat → Keluar"
        ),
        KontrolRemote(
            panduan = "",
            diLayar = "Tombol Mode otomatis slide",
            perintah = RemoteCommands.AUTO,
            remote = "Kontrol Live → pil Auto"
        ),
        KontrolRemote(
            panduan = "",
            diLayar = "Tombol Bagian berikutnya (scene)",
            perintah = RemoteCommands.SCENE_NEXT,
            remote = "Panel Cepat → Bagian"
        ),
        KontrolRemote(
            panduan = "",
            diLayar = "Tombol Minta data layar",
            perintah = RemoteCommands.GET_STATE,
            remote = "Banner sambungan → Segarkan"
        )
    )

    /** Perintah remote yang dipakai untuk elemen panduan [panduan]. */
    fun perintahUntuk(panduan: String): List<String> =
        semua.filter { it.panduan == panduan && it.perintah.isNotBlank() }.map { it.perintah }

    /** Baris yang belum punya perintah remote — harus selalu kosong. */
    fun tanpaPadanan(): List<KontrolRemote> = semua.filter { it.perintah.isBlank() }

    /** Nama elemen panduan yang sudah punya padanan remote. */
    fun panduanTertutup(): Set<String> =
        semua.map { it.panduan }.filter { it.isNotBlank() }.toSet() + pengecualian.keys

    /** Elemen panduan yang belum punya padanan remote dan belum dikecualikan. */
    fun panduanTertinggal(): List<String> =
        PanduanLive.semua.map { it.elemen }.filterNot { it in panduanTertutup() }
}
