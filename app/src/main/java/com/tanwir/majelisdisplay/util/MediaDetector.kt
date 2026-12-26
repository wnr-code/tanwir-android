package com.tanwir.majelisdisplay.util

/**
 * Hasil pendeteksian satu berkas media.
 *
 * @param kind "image", "video", "audio", atau "font".
 * @param mime MIME yang dipakai menyimpan/memutar berkas.
 * @param ekstensi ekstensi tujuan (tanpa titik), mis. "jpg".
 * @param sumber dari mana jenis dikenali: "isi berkas", "mime", atau "nama berkas".
 */
data class DeteksiMedia(
    val kind: String,
    val mime: String,
    val ekstensi: String,
    val sumber: String
)

/**
 * Pendeteksi jenis berkas yang **tidak bergantung pada nama berkas saja**.
 *
 * Masalah nyata yang diselesaikan (Iterasi 49): banyak pemilih berkas Android
 * (WhatsApp, Telegram, Google Drive, "Unduhan") melaporkan MIME kosong atau
 * `application/octet-stream`, dan nama berkas kadang tanpa ekstensi. Dulu
 * berkas seperti itu ditolak atau tersimpan sebagai `.bin` sehingga tidak bisa
 * diputar. Sekarang isi berkas dibaca lebih dulu (magic bytes), lalu MIME, lalu
 * ekstensi nama berkas — yang pertama cocok dipakai.
 *
 * Kelas ini murni Kotlin (tanpa Android) supaya bisa diuji unit test JVM.
 */
object MediaDetector {

    const val KIND_IMAGE = "image"
    const val KIND_VIDEO = "video"
    const val KIND_AUDIO = "audio"
    const val KIND_FONT = "font"

    /** MIME umum yang tidak memberi informasi apa pun tentang jenis berkas. */
    private val MIME_NETRAL = setOf(
        "", "*/*", "application/octet-stream", "application/binary",
        "binary/octet-stream", "application/unknown", "unknown/unknown"
    )

    /** Ekstensi yang dikenali aplikasi (dipakai juga saat merapikan media lama). */
    val EKSTENSI_DIKENAL: Set<String> = setOf(
        "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif", "avif",
        "mp4", "m4v", "mov", "mkv", "webm", "3gp",
        "mp3", "m4a", "aac", "ogg", "opus", "wav", "flac", "amr",
        "ttf", "otf", "ttc"
    )

    /**
     * Deteksi berurutan: isi berkas (paling dipercaya) → MIME → nama berkas.
     * [kepala] adalah beberapa byte pertama berkas (disarankan ≥ 64 byte).
     */
    fun deteksi(mime: String?, nama: String?, kepala: ByteArray = ByteArray(0)): DeteksiMedia? =
        dariIsi(kepala) ?: dariMime(mime) ?: dariNama(nama)

    /** Deteksi dari magic bytes. */
    fun dariIsi(kepala: ByteArray): DeteksiMedia? {
        if (kepala.size < 4) return null

        // Gambar
        if (kepala.cocok(0xFF, 0xD8, 0xFF)) return media(KIND_IMAGE, "image/jpeg", "jpg")
        if (kepala.cocok(0x89, 0x50, 0x4E, 0x47)) return media(KIND_IMAGE, "image/png", "png")
        if (kepala.teks(0, 4) == "GIF8") return media(KIND_IMAGE, "image/gif", "gif")
        if (kepala.cocok(0x42, 0x4D)) return media(KIND_IMAGE, "image/bmp", "bmp")

        // RIFF: WEBP (gambar) atau WAVE (suara)
        if (kepala.teks(0, 4) == "RIFF") {
            when (kepala.teks(8, 4)) {
                "WEBP" -> return media(KIND_IMAGE, "image/webp", "webp")
                "WAVE" -> return media(KIND_AUDIO, "audio/wav", "wav")
            }
        }

        // MP4 / MOV / HEIC / M4A — kotak "ftyp" pada offset 4
        if (kepala.teks(4, 4) == "ftyp") {
            val merek = kepala.teks(8, 4).trim()
            return when {
                merek.startsWith("heic") || merek.startsWith("heix") ||
                    merek.startsWith("heif") || merek.startsWith("mif1") ->
                    media(KIND_IMAGE, "image/heic", "heic")
                merek.startsWith("avif") -> media(KIND_IMAGE, "image/avif", "avif")
                merek == "qt" -> media(KIND_VIDEO, "video/quicktime", "mov")
                merek.startsWith("M4A") || merek.startsWith("M4B") ||
                    merek.startsWith("M4P") -> media(KIND_AUDIO, "audio/mp4", "m4a")
                else -> media(KIND_VIDEO, "video/mp4", "mp4")
            }
        }

        // Suara
        if (kepala.teks(0, 4) == "OggS") return media(KIND_AUDIO, "audio/ogg", "ogg")
        if (kepala.teks(0, 4) == "fLaC") return media(KIND_AUDIO, "audio/flac", "flac")
        if (kepala.teks(0, 3) == "ID3") return media(KIND_AUDIO, "audio/mpeg", "mp3")
        if (kepala.teks(0, 5) == "#!AMR") return media(KIND_AUDIO, "audio/amr", "amr")
        if (kepala.cocok(0xFF, 0xF1) || kepala.cocok(0xFF, 0xF9)) {
            return media(KIND_AUDIO, "audio/aac", "aac")
        }
        if (kepala.cocok(0xFF, 0xFB) || kepala.cocok(0xFF, 0xF3) ||
            kepala.cocok(0xFF, 0xF2)
        ) {
            return media(KIND_AUDIO, "audio/mpeg", "mp3")
        }

        // Video Matroska (EBML). Bedakan MKV vs WEBM dari DocType.
        if (kepala.cocok(0x1A, 0x45, 0xDF, 0xA3)) {
            val awal = kepala.teks(0, kepala.size.coerceAtMost(64))
            return if (awal.contains("matroska")) {
                media(KIND_VIDEO, "video/x-matroska", "mkv")
            } else {
                media(KIND_VIDEO, "video/webm", "webm")
            }
        }

        // Font
        if (kepala.teks(0, 4) == "OTTO") return media(KIND_FONT, "font/otf", "otf")
        if (kepala.cocok(0x00, 0x01, 0x00, 0x00)) return media(KIND_FONT, "font/ttf", "ttf")
        if (kepala.teks(0, 4) == "ttcf") return media(KIND_FONT, "font/collection", "ttc")
        if (kepala.teks(0, 4) == "true") return media(KIND_FONT, "font/ttf", "ttf")

        return null
    }

    /** Deteksi dari MIME yang dilaporkan penyedia konten. */
    fun dariMime(mime: String?): DeteksiMedia? =
        dariMimeMurni(mime)?.copy(sumber = "mime")

    private fun dariMimeMurni(mime: String?): DeteksiMedia? {
        val m = mime?.trim()?.lowercase() ?: return null
        if (m in MIME_NETRAL) return null
        return when {
            m == "image/jpeg" || m == "image/jpg" || m == "image/pjpeg" ->
                media(KIND_IMAGE, "image/jpeg", "jpg")
            m == "image/png" -> media(KIND_IMAGE, "image/png", "png")
            m == "image/webp" -> media(KIND_IMAGE, "image/webp", "webp")
            m == "image/gif" -> media(KIND_IMAGE, "image/gif", "gif")
            m == "image/bmp" || m == "image/x-ms-bmp" -> media(KIND_IMAGE, "image/bmp", "bmp")
            m == "image/heic" || m == "image/heif" -> media(KIND_IMAGE, "image/heic", "heic")
            m == "image/avif" -> media(KIND_IMAGE, "image/avif", "avif")
            // SVG bukan gambar bitmap: Coil bawaan tidak bisa merendernya dan
            // menyimpannya sebagai .jpg justru membuat slide rusak.
            m == "image/svg+xml" || m == "image/svg" -> null
            m.startsWith("image/") -> media(KIND_IMAGE, m, "jpg")
            m == "video/mp4" -> media(KIND_VIDEO, "video/mp4", "mp4")
            m == "video/quicktime" -> media(KIND_VIDEO, "video/quicktime", "mov")
            m == "video/x-matroska" -> media(KIND_VIDEO, "video/x-matroska", "mkv")
            m == "video/webm" -> media(KIND_VIDEO, "video/webm", "webm")
            m == "video/3gpp" -> media(KIND_VIDEO, "video/3gpp", "3gp")
            m.startsWith("video/") -> media(KIND_VIDEO, m, "mp4")
            m == "audio/mpeg" || m == "audio/mp3" -> media(KIND_AUDIO, "audio/mpeg", "mp3")
            m == "audio/mp4" || m == "audio/m4a" || m == "audio/x-m4a" ->
                media(KIND_AUDIO, "audio/mp4", "m4a")
            m == "audio/aac" -> media(KIND_AUDIO, "audio/aac", "aac")
            m == "audio/ogg" || m == "application/ogg" -> media(KIND_AUDIO, "audio/ogg", "ogg")
            m == "audio/opus" -> media(KIND_AUDIO, "audio/opus", "opus")
            m == "audio/wav" || m == "audio/x-wav" -> media(KIND_AUDIO, "audio/wav", "wav")
            m == "audio/flac" || m == "audio/x-flac" -> media(KIND_AUDIO, "audio/flac", "flac")
            m == "audio/amr" -> media(KIND_AUDIO, "audio/amr", "amr")
            m.startsWith("audio/") -> media(KIND_AUDIO, m, "mp3")
            m.contains("font") || m.contains("opentype") || m.contains("truetype") ->
                media(KIND_FONT, "font/ttf", "ttf")
            else -> null
        }
    }

    /** Deteksi dari ekstensi nama berkas (cadangan terakhir). */
    fun dariNama(nama: String?): DeteksiMedia? =
        dariNamaMurni(nama)?.copy(sumber = "nama berkas")

    private fun dariNamaMurni(nama: String?): DeteksiMedia? {
        val ext = ekstensiDari(nama) ?: return null
        return when (ext) {
            "jpg", "jpeg" -> media(KIND_IMAGE, "image/jpeg", "jpg")
            "png" -> media(KIND_IMAGE, "image/png", "png")
            "webp" -> media(KIND_IMAGE, "image/webp", "webp")
            "gif" -> media(KIND_IMAGE, "image/gif", "gif")
            "bmp" -> media(KIND_IMAGE, "image/bmp", "bmp")
            "heic", "heif" -> media(KIND_IMAGE, "image/heic", "heic")
            "avif" -> media(KIND_IMAGE, "image/avif", "avif")
            "mp4", "m4v" -> media(KIND_VIDEO, "video/mp4", "mp4")
            "mov" -> media(KIND_VIDEO, "video/quicktime", "mov")
            "mkv" -> media(KIND_VIDEO, "video/x-matroska", "mkv")
            "webm" -> media(KIND_VIDEO, "video/webm", "webm")
            "3gp" -> media(KIND_VIDEO, "video/3gpp", "3gp")
            "mp3" -> media(KIND_AUDIO, "audio/mpeg", "mp3")
            "m4a" -> media(KIND_AUDIO, "audio/mp4", "m4a")
            "aac" -> media(KIND_AUDIO, "audio/aac", "aac")
            "ogg" -> media(KIND_AUDIO, "audio/ogg", "ogg")
            "opus" -> media(KIND_AUDIO, "audio/opus", "opus")
            "wav" -> media(KIND_AUDIO, "audio/wav", "wav")
            "flac" -> media(KIND_AUDIO, "audio/flac", "flac")
            "amr" -> media(KIND_AUDIO, "audio/amr", "amr")
            "ttf" -> media(KIND_FONT, "font/ttf", "ttf")
            "otf" -> media(KIND_FONT, "font/otf", "otf")
            "ttc" -> media(KIND_FONT, "font/collection", "ttc")
            else -> null
        }
    }

    /** Ekstensi huruf kecil dari nama berkas, null bila tidak ada. */
    fun ekstensiDari(nama: String?): String? {
        val bersih = nama?.trim().orEmpty()
        if (bersih.isEmpty() || !bersih.contains('.')) return null
        val ext = bersih.substringAfterLast('.').lowercase()
        if (ext.isEmpty() || ext.length > 5) return null
        if (!ext.all { it.isLetterOrDigit() }) return null
        return ext
    }

    /** Apakah ekstensi berkas sudah dikenali (untuk merapikan media lama). */
    fun ekstensiDikenal(nama: String?): Boolean =
        ekstensiDari(nama)?.let { it in EKSTENSI_DIKENAL } == true

    /** Kategori Media Library dari jenis deteksi (nilainya sama dengan MediaCategory). */
    fun kategoriUntuk(kind: String): String = when (kind) {
        KIND_VIDEO -> "VIDEO"
        KIND_AUDIO -> "AUDIO"
        else -> "FOTO"
    }

    /** Pesan ramah saat jenis berkas tidak dikenali sama sekali. */
    fun pesanTidakDikenal(nama: String, mime: String?): String =
        "\"$nama\" tidak dikenali sebagai foto, video, audio, atau font" +
            (if (mime.isNullOrBlank() || mime == "application/octet-stream") "" else " ($mime)") +
            ". Coba pilih berkas lain, atau ubah nama berkas agar memiliki ekstensi " +
            "(mis. .jpg, .mp4, .mp3, .ttf)."

    private fun media(kind: String, mime: String, ekstensi: String) =
        DeteksiMedia(kind = kind, mime = mime, ekstensi = ekstensi, sumber = "isi berkas")
}

/** Pemeriksaan byte awal berkas. */
private fun ByteArray.cocok(vararg nilai: Int, mulai: Int = 0): Boolean {
    if (size < mulai + nilai.size) return false
    nilai.forEachIndexed { i, v ->
        if (this[mulai + i] != v.toByte()) return false
    }
    return true
}

/** Teks Latin-1 dari byte awal berkas (aman untuk magic bytes). */
private fun ByteArray.teks(mulai: Int, panjang: Int): String {
    if (panjang <= 0 || size < mulai + panjang) return ""
    return String(this, mulai, panjang, Charsets.ISO_8859_1)
}
