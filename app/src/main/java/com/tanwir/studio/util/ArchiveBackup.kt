package com.tanwir.studio.util

import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Cadangan lengkap dalam satu berkas ZIP: `backup.json` (seluruh basis data)
 * + seluruh berkas media (gambar/video/audio/font). Memungkinkan pemindahan
 * ke perangkat lain tanpa kehilangan media — tetap 100% offline.
 */
object ArchiveBackup {

    const val JSON_ENTRY = "backup.json"
    const val MEDIA_PREFIX = "media/"

    /** Hasil ekstraksi ZIP ke folder penampungan sementara. */
    data class ZipRestore(
        val json: String,
        val stagedFiles: List<File>,
        val totalBytes: Long
    )

    /**
     * Isi sebuah ZIP cadangan hasil pembacaan cepat (Iterasi 62).
     * [json] dipakai untuk menghitung jumlah acara/slide/agenda, [mediaCount]
     * & [mediaBytes] untuk memberi tahu berapa berkas media yang akan disalin.
     */
    data class ZipPreview(
        val json: String,
        val mediaCount: Int,
        val mediaBytes: Long,
        /** Entri yang sengaja diabaikan (jalur berbahaya/berkas asing). */
        val ignoredEntries: Int
    )

    /** Nama entri media aman: tanpa jalur, tanpa `..` (cegah zip-slip). */
    private fun namaAman(name: String): Boolean =
        name.isNotBlank() && !name.contains('/') && !name.contains('\\') && !name.contains("..")

    /** Dilempar saat pengguna menekan "Batalkan" ketika isi ZIP sedang dibaca. */
    class PratinjauDibatalkan : RuntimeException("Pembacaan isi berkas dibatalkan")

    /**
     * Membaca isi ZIP **tanpa menulis apa pun ke penyimpanan**: menghitung
     * berkas media dan mengambil `backup.json` lebih dulu. Dipakai agar pengguna
     * melihat isi berkas sebelum data yang ada diganti (Iterasi 62).
     *
     * [progres] dipanggil sambil berjalan (jumlah byte media yang sudah dibaca)
     * supaya layar bisa menampilkan kemajuan untuk arsip besar, dan
     * [dibatalkan] diperiksa tiap potongan 16 KB — sehingga menekan "Batalkan"
     * berhenti dalam hitungan milidetik, bukan menunggu seluruh arsip selesai.
     *
     * Mengembalikan null bila ZIP tidak berisi `backup.json` — berarti berkas
     * itu bukan cadangan Tanwir Studio. Melempar [PratinjauDibatalkan] bila
     * pengguna membatalkan.
     */
    fun previewZip(
        input: InputStream,
        progres: (sudahDibaca: Long) -> Unit = {},
        dibatalkan: () -> Boolean = { false }
    ): ZipPreview? {
        var json: String? = null
        var berkas = 0
        var bytes = 0L
        var diabaikan = 0
        var terakhirLapor = 0L
        val buffer = ByteArray(16 * 1024)
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                if (dibatalkan()) throw PratinjauDibatalkan()
                val entry = zip.nextEntry ?: break
                when {
                    entry.name == JSON_ENTRY -> {
                        json = zip.readBytes().toString(Charsets.UTF_8)
                    }
                    entry.name.startsWith(MEDIA_PREFIX) && !entry.isDirectory -> {
                        if (namaAman(entry.name.removePrefix(MEDIA_PREFIX))) {
                            while (true) {
                                if (dibatalkan()) throw PratinjauDibatalkan()
                                val n = zip.read(buffer)
                                if (n <= 0) break
                                bytes += n
                                // Lapor tiap 512 KB agar tidak membanjiri UI.
                                if (bytes - terakhirLapor >= 512 * 1024) {
                                    terakhirLapor = bytes
                                    progres(bytes)
                                }
                            }
                            berkas++
                        } else {
                            diabaikan++
                        }
                    }
                    !entry.isDirectory -> diabaikan++
                }
                zip.closeEntry()
            }
        }
        if (dibatalkan()) throw PratinjauDibatalkan()
        progres(bytes)
        return json?.let { ZipPreview(it, berkas, bytes, diabaikan) }
    }

    /**
     * Menulis cadangan ZIP: JSON + semua berkas di [mediaDir].
     * Mengembalikan jumlah berkas media yang disertakan.
     */
    fun exportToZip(json: String, mediaDir: File?, out: OutputStream): Int {
        var count = 0
        ZipOutputStream(out.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(JSON_ENTRY))
            zip.write(json.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            mediaDir?.listFiles()
                ?.filter { it.isFile }
                ?.sortedBy { it.name }
                ?.forEach { file ->
                    zip.putNextEntry(ZipEntry(MEDIA_PREFIX + file.name))
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                    count++
                }
        }
        return count
    }

    /**
     * Membaca ZIP dan mengekstrak berkas media ke [stagingDir] (bukan langsung
     * ke folder media) agar pemeriksaan ruang adaptif bisa dilakukan SEBELUM
     * data diterapkan. Nama berkas berbahaya (jalur/traversal) diabaikan.
     */
    fun importFromZip(input: InputStream, stagingDir: File): ZipRestore? {
        var json: String? = null
        val staged = mutableListOf<File>()
        var bytes = 0L
        stagingDir.mkdirs()
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                when {
                    entry.name == JSON_ENTRY -> {
                        json = zip.readBytes().toString(Charsets.UTF_8)
                    }
                    entry.name.startsWith(MEDIA_PREFIX) && !entry.isDirectory -> {
                        val name = entry.name.removePrefix(MEDIA_PREFIX)
                        if (namaAman(name)) {
                            val dest = File(stagingDir, name)
                            dest.outputStream().use { out -> bytes += zip.copyTo(out) }
                            staged += dest
                        }
                    }
                }
                zip.closeEntry()
            }
        }
        return json?.let { ZipRestore(it, staged, bytes) }
    }

    /**
     * Memindahkan berkas hasil ekstraksi ke folder media; mengembalikan jumlah.
     *
     * Iterasi 77 (perbaikan): dulu nama yang sudah ada langsung ditimpa
     * (`overwrite = true`). Nama media berbentuk `jenis_waktu_acak.ext`, jadi
     * tabrakan jarang — tetapi bila terjadi, berkas milik pengguna bisa hilang
     * tanpa jejak. Sekarang:
     * - nama sama **dan** ukuran sama → dianggap duplikat isi, berkas staging dibuang;
     * - nama sama tetapi ukuran berbeda → berkas baru disimpan dengan akhiran
     *   `_1`, `_2`, … sehingga tidak ada berkas yang tertimpa.
     */
    fun restoreStaged(staged: List<File>, mediaDir: File): Int {
        var count = 0
        staged.forEach { file ->
            var target = File(mediaDir, file.name)
            if (target.exists() && target.length() == file.length()) {
                file.delete()
                count++
                return@forEach
            }
            var urutan = 1
            while (target.exists()) {
                val dasar = file.nameWithoutExtension
                val ext = file.extension.takeIf { it.isNotBlank() }?.let { ".$it" } ?: ""
                target = File(mediaDir, "${dasar}_$urutan$ext")
                urutan++
            }
            val moved = file.renameTo(target)
            if (!moved) {
                runCatching { file.copyTo(target, overwrite = false) }
                file.delete()
            }
            count++
        }
        return count
    }

    fun deleteRecursive(dir: File) {
        dir.listFiles()?.forEach { if (it.isDirectory) deleteRecursive(it) else it.delete() }
        dir.delete()
    }
}
