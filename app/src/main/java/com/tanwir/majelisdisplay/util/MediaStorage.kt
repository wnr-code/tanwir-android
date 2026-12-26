package com.tanwir.majelisdisplay.util

import android.content.Context
import android.net.Uri
import android.os.StatFs
import android.provider.OpenableColumns
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream

/**
 * Batas media adaptif (bukan angka tetap): batas impor menyesuaikan ruang
 * penyimpanan perangkat dengan selalu menjaga **ruang cadangan sistem**
 * agar HP tidak pernah kehabisan penyimpanan karena impor Tanwir.
 *
 * - Mode OTOMATIS: satu berkas maksimal setengah dari "ruang bisa dipakai",
 *   dibatasi juga oleh batas maksimum keamanan yang dapat dikonfigurasi.
 * - Mode MANUAL: pengguna menetapkan batas per berkas (tetap tidak boleh
 *   melewati ruang cadangan).
 * - Font: cap khusus karena kebutuhannya jauh lebih kecil.
 */
object StoragePolicy {

    const val MODE_AUTO = "AUTO"
    const val MODE_MANUAL = "MANUAL"

    const val MB: Long = 1024L * 1024L
    const val GB: Long = 1024L * MB

    /** Nilai bawaan (dapat diubah pengguna di Pengaturan). */
    const val DEFAULT_RESERVE_MB = 2048
    const val DEFAULT_HARD_MAX_MB = 4096
    const val DEFAULT_MANUAL_MAX_MB = 1024

    /** Cap font: berkas font tidak pernah perlu berukuran besar. */
    val FONT_MAX_BYTES: Long = 100 * MB

    /** Ambang "hampir penuh": ruang bisa dipakai tersisa di bawah nilai ini. */
    val LOW_SPACE_BYTES: Long = 500 * MB

    data class Policy(
        val mode: String = MODE_AUTO,
        val manualMaxMb: Int = DEFAULT_MANUAL_MAX_MB,
        val reserveMb: Int = DEFAULT_RESERVE_MB,
        val hardMaxMb: Int = DEFAULT_HARD_MAX_MB
    )

    fun fromSettings(
        mediaMode: String,
        mediaReserveMb: Int,
        mediaHardMaxMb: Int,
        mediaManualMaxMb: Int = DEFAULT_MANUAL_MAX_MB
    ) = Policy(
        mode = mediaMode,
        manualMaxMb = mediaManualMaxMb,
        reserveMb = mediaReserveMb,
        hardMaxMb = mediaHardMaxMb
    )

    fun totalBytes(context: Context): Long = runCatching {
        StatFs(context.filesDir.absolutePath).totalBytes
    }.getOrDefault(0L)

    fun freeBytes(context: Context): Long = runCatching {
        StatFs(context.filesDir.absolutePath).availableBytes
    }.getOrDefault(0L)

    fun reserveBytes(policy: Policy): Long = policy.reserveMb * MB

    /** Ruang yang bisa dipakai aplikasi = bebas − cadangan sistem (≥ 0). */
    fun usableBytes(context: Context, policy: Policy): Long =
        (freeBytes(context) - reserveBytes(policy)).coerceAtLeast(0L)

    /**
     * Batas ukuran satu berkas impor:
     * - OTOMATIS: min(batas keamanan, setengah ruang bisa dipakai).
     * - MANUAL: min(batas manual, ruang bisa dipakai).
     */
    fun perFileLimitBytes(context: Context, policy: Policy): Long {
        val usable = usableBytes(context, policy)
        return when (policy.mode) {
            MODE_MANUAL -> minOf(policy.manualMaxMb * MB, usable).coerceAtLeast(0L)
            else -> minOf(policy.hardMaxMb * MB, (usable / 2).coerceAtLeast(0L))
        }
    }

    fun isSpaceLow(context: Context, policy: Policy): Boolean =
        usableBytes(context, policy) < LOW_SPACE_BYTES

    /**
     * Batas ukuran berkas font: tidak mengikuti batas media besar (yang bisa menjadi
     * 0 pada HP dengan ruang hampir penuh) karena font hanya ratusan KB. Tetap aman:
     * paling banyak **setengah dari ruang bebas** dipakai, sisanya untuk sistem.
     */
    fun fontLimitBytes(context: Context): Long =
        minOf(FONT_MAX_BYTES, (freeBytes(context) / 2).coerceAtLeast(0L))

    /** Anggaran ruang untuk impor font (setengah ruang bebas, bukan "ruang bisa dipakai"). */
    fun fontBudgetBytes(context: Context): Long = (freeBytes(context) / 2).coerceAtLeast(0L)

    /** Teks ramah untuk ukuran berkas. */
    fun formatSize(bytes: Long): String = when {
        bytes >= GB -> "%.1f GB".format(bytes / GB.toFloat())
        bytes >= MB -> "%.0f MB".format(bytes / MB.toFloat())
        bytes >= 1024 -> "%.0f KB".format(bytes / 1024f)
        else -> "$bytes B"
    }
}

/**
 * Hasil impor berkas dengan validasi adaptif.
 */
sealed class MediaImport {
    /**
     * @param kind "image" / "video" / "audio" / "font" hasil deteksi.
     * @param mime MIME hasil deteksi (bisa lebih tepat daripada MIME pemilih berkas).
     * @param ekstensi ekstensi berkas yang benar-benar tersimpan.
     * @param namaAsli nama berkas dari aplikasi asal.
     */
    data class Success(
        val path: String,
        val bytes: Long,
        val kind: String = "",
        val mime: String = "",
        val ekstensi: String = "",
        val namaAsli: String = ""
    ) : MediaImport()

    data class Rejected(val reason: String) : MediaImport()
}

/**
 * Menyalin file yang dipilih pengguna (gambar, video, audio, font) ke
 * penyimpanan internal aplikasi agar tetap bisa dipakai 100% offline.
 * Dilengkapi validasi jenis & **batas adaptif** — tidak pernah menghabiskan
 * ruang cadangan sistem.
 */
object MediaStorage {

    /** Jumlah byte yang dibaca untuk mengenali isi berkas (magic bytes). */
    const val KEPALA_BYTES = 64

    /**
     * Jenis media berdasarkan **isi berkas**, MIME, dan nama berkas.
     *
     * Banyak pemilih berkas Android (WhatsApp, Telegram, Drive, folder Unduhan)
     * melaporkan `application/octet-stream` atau MIME kosong — dulu berkas
     * seperti itu ditolak atau tersimpan sebagai `.bin`. Sekarang
     * [MediaDetector] memeriksa isi berkas lebih dulu, lalu MIME, lalu ekstensi
     * nama berkas.
     */
    fun kindOf(
        mime: String?,
        fileName: String? = null,
        kepala: ByteArray = ByteArray(0)
    ): String? = MediaDetector.deteksi(mime, fileName, kepala)?.kind

    /** Deteksi lengkap: jenis, MIME, dan ekstensi tujuan simpan. */
    fun detect(
        mime: String?,
        fileName: String? = null,
        kepala: ByteArray = ByteArray(0)
    ): DeteksiMedia? = MediaDetector.deteksi(mime, fileName, kepala)

    /**
     * Deteksi cepat langsung dari penyedia konten: MIME + nama berkas + 64 byte
     * pertama. Dipakai pemeriksaan pra-impor agar dialog menampilkan jenis yang
     * benar sebelum pengguna menekan "Impor".
     */
    fun deteksiCepat(context: Context, uri: Uri): DeteksiMedia? {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
        val name = queryName(context, uri) ?: uri.lastPathSegment
        val kepala = runCatching {
            context.contentResolver.openInputStream(uri)?.use { mentah ->
                peekKepala(BufferedInputStream(mentah), KEPALA_BYTES)
            }
        }.getOrNull() ?: ByteArray(0)
        return MediaDetector.deteksi(mime, name, kepala)
    }

    /** Membaca [jumlah] byte awal tanpa memindahkan posisi aliran. */
    fun peekKepala(input: BufferedInputStream, jumlah: Int = KEPALA_BYTES): ByteArray =
        runCatching {
            input.mark(jumlah + 1)
            val buf = ByteArray(jumlah)
            var total = 0
            while (total < jumlah) {
                val n = input.read(buf, total, jumlah - total)
                if (n <= 0) break
                total += n
            }
            input.reset()
            if (total <= 0) ByteArray(0) else buf.copyOf(total)
        }.getOrDefault(ByteArray(0))

    /** Deteksi berkas lokal di penyimpanan aplikasi (dipakai merapikan media lama). */
    fun deteksiBerkas(file: File): DeteksiMedia? = runCatching {
        file.inputStream().use { mentah ->
            val input = BufferedInputStream(mentah)
            MediaDetector.deteksi(null, file.name, peekKepala(input, KEPALA_BYTES))
        }
    }.getOrNull()

    /** Nama file simpan: unik walau banyak berkas diimpor pada milidetik sama. */
    fun namaSimpan(kind: String, ekstensi: String): String {
        val detik = System.currentTimeMillis()
        val acak = (100..999).random()
        return "${kind}_${detik}_$acak.$ekstensi"
    }

    /** Sebutan jenis berkas dalam bahasa Indonesia untuk pesan kesalahan. */
    fun jenisTeks(kind: String): String = when (kind) {
        MediaDetector.KIND_IMAGE -> "foto/gambar"
        MediaDetector.KIND_VIDEO -> "video"
        MediaDetector.KIND_AUDIO -> "audio"
        MediaDetector.KIND_FONT -> "font"
        else -> "berkas"
    }

    fun mediaDir(context: Context): File =
        File(context.filesDir, "media").apply { mkdirs() }

    /** Membaca ukuran berkas dari penyedia konten (bila tersedia). */
    fun querySize(context: Context, uri: Uri): Long? = runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (idx >= 0 && cursor.moveToFirst() && !cursor.isNull(idx)) {
                cursor.getLong(idx).takeIf { it > 0 }
            } else {
                null
            }
        }
    }.getOrNull()

    /** Nama berkas dari penyedia konten (bila tersedia). */
    fun queryName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst() && !cursor.isNull(idx)) {
                cursor.getString(idx)
            } else {
                null
            }
        }
    }.getOrNull()

    /**
     * Menyalin berkas dengan validasi adaptif SEBELUM dan SAAT proses berjalan.
     *
     * @param kinds jenis yang diizinkan (mis. setOf("image")); null = semua jenis didukung.
     * @param maxBytes batas ukuran berkas (dari [StoragePolicy.perFileLimitBytes]);
     *        untuk font otomatis dibatasi [StoragePolicy.FONT_MAX_BYTES].
     * @param usableBytes ruang bisa dipakai saat ini (untuk pemeriksaan cadangan sistem).
     */
    fun importUriChecked(
        context: Context,
        uri: Uri,
        kinds: Set<String>? = null,
        maxBytes: Long,
        usableBytes: Long
    ): MediaImport {
        return runCatching {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri)
            val name = queryName(context, uri) ?: uri.lastPathSegment ?: "berkas"
            val mentah = resolver.openInputStream(uri)
                ?: return MediaImport.Rejected("Tidak dapat membuka $name")
            mentah.use { aliran ->
                val input = BufferedInputStream(aliran)
                val deteksi = MediaDetector.deteksi(mime, name, peekKepala(input, KEPALA_BYTES))
                    ?: return MediaImport.Rejected(MediaDetector.pesanTidakDikenal(name, mime))
                val kind = deteksi.kind
                if (kinds != null && kind !in kinds) {
                    return MediaImport.Rejected(
                        "\"$name\" terdeteksi sebagai ${jenisTeks(kind)}, " +
                            "bukan jenis yang diminta di sini"
                    )
                }

                // Font punya jalur batas sendiri: kecil, sering gagal bila mengikuti
                // batas media besar yang bisa menjadi 0 pada HP dengan ruang menipis.
                val isFont = kind == MediaDetector.KIND_FONT
                val limit = if (isFont) {
                    minOf(maxBytes.coerceAtLeast(0L), StoragePolicy.fontLimitBytes(context))
                        .takeIf { it > 0L } ?: StoragePolicy.FONT_MAX_BYTES
                } else {
                    maxBytes
                }
                val budget = if (isFont) StoragePolicy.fontBudgetBytes(context) else usableBytes
                if (limit <= 0) {
                    return MediaImport.Rejected(
                        "Ruang penyimpanan tidak cukup (cadangan sistem dijaga)"
                    )
                }

                val size = querySize(context, uri)
                if (size != null && size > budget) {
                    return MediaImport.Rejected(
                        "$name butuh ${StoragePolicy.formatSize(size)}, ruang bisa dipakai hanya " +
                            StoragePolicy.formatSize(budget)
                    )
                }
                if (size != null && size > limit) {
                    return MediaImport.Rejected(
                        "$name (${StoragePolicy.formatSize(size)}) melebihi batas per berkas " +
                            StoragePolicy.formatSize(limit)
                    )
                }

                val file = File(mediaDir(context), namaSimpan(kind, deteksi.ekstensi))
                file.outputStream().use { output ->
                    if (copyLimited(input, output, limit) == CopyResult.EXCEEDED) {
                        file.delete()
                        return MediaImport.Rejected(
                            "$name melebihi batas per berkas " +
                                "${StoragePolicy.formatSize(limit)} — impor dihentikan"
                        )
                    }
                }
                if (isFont && !FontFile.isValid(file)) {
                    val reason = FontFile.rejectionReason(file)
                    file.delete()
                    return MediaImport.Rejected("$name: $reason")
                }
                MediaImport.Success(
                    path = file.absolutePath,
                    bytes = file.length(),
                    kind = kind,
                    mime = deteksi.mime,
                    ekstensi = deteksi.ekstensi,
                    namaAsli = name
                )
            }
        }.getOrElse { throwable ->
            MediaImport.Rejected("Gagal menyalin berkas: ${throwable.message ?: "galat tak diketahui"}")
        }
    }

    private enum class CopyResult { DONE, EXCEEDED }

    /** Menyalin maksimal [limit] byte; berhenti & menandai bila terlampaui. */
    private fun copyLimited(input: InputStream, output: OutputStream, limit: Long): CopyResult {
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read == -1) return CopyResult.DONE
            total += read
            if (total > limit) return CopyResult.EXCEEDED
            output.write(buffer, 0, read)
        }
    }

    fun isVideo(path: String): Boolean =
        MediaDetector.dariNama(path)?.kind == MediaDetector.KIND_VIDEO

    fun isAudio(path: String): Boolean =
        MediaDetector.dariNama(path)?.kind == MediaDetector.KIND_AUDIO

    fun isFont(path: String): Boolean =
        MediaDetector.dariNama(path)?.kind == MediaDetector.KIND_FONT

    fun isImage(path: String): Boolean =
        !isVideo(path) && !isAudio(path) && !isFont(path)
}
