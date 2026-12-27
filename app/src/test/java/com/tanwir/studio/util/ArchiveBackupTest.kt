package com.tanwir.studio.util

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test JVM untuk cadangan ZIP (Iterasi 60–62).
 *
 * Dua hal yang dijaga:
 * 1. Pratinjau ZIP membaca isi berkas TANPA menulis ke penyimpanan — inti
 *    fitur "lihat isi sebelum memulihkan".
 * 2. Ekstraksi menolak nama entri berbahaya (zip-slip) seperti `../evil.txt`
 *    atau nama berjalur, sehingga pemulihan tidak bisa menimpa berkas lain.
 */
class ArchiveBackupTest {

    private val folderSementara: MutableList<File> = mutableListOf()

    @After
    fun bersihkan() {
        folderSementara.forEach { runCatching { ArchiveBackup.deleteRecursive(it) } }
    }

    private fun zip(vararg entri: Pair<String, ByteArray>): ByteArray {
        val keluar = ByteArrayOutputStream()
        ZipOutputStream(keluar).use { z ->
            entri.forEach { (nama, isi) ->
                z.putNextEntry(ZipEntry(nama))
                z.write(isi)
                z.closeEntry()
            }
        }
        return keluar.toByteArray()
    }

    private fun folderBaru(): File {
        val f = Files.createTempDirectory("tanwir-uji").toFile()
        folderSementara += f
        return f
    }

    @Test
    fun pratinjau_menghitung_berkas_media_dan_membaca_json() {
        val data = zip(
            "backup.json" to """{"version":1}""".toByteArray(),
            "media/foto.webp" to ByteArray(1000),
            "media/audio.mp3" to ByteArray(2500)
        )
        val pratinjau = ArchiveBackup.previewZip(ByteArrayInputStream(data))
        assertNotNull(pratinjau)
        assertEquals("""{"version":1}""", pratinjau!!.json)
        assertEquals(2, pratinjau.mediaCount)
        assertEquals(3500L, pratinjau.mediaBytes)
        assertEquals(0, pratinjau.ignoredEntries)
    }

    @Test
    fun pratinjau_menolak_zip_tanpa_backup_json() {
        val data = zip("media/foto.webp" to ByteArray(10))
        assertNull(ArchiveBackup.previewZip(ByteArrayInputStream(data)))
    }

    @Test
    fun pratinjau_menghitung_entri_asing_sebagai_diabaikan() {
        val data = zip(
            "backup.json" to """{"version":1}""".toByteArray(),
            "catatan.txt" to ByteArray(5),
            "media/../evil.sh" to ByteArray(5)
        )
        val pratinjau = ArchiveBackup.previewZip(ByteArrayInputStream(data))!!
        assertEquals(0, pratinjau.mediaCount)
        assertEquals(0L, pratinjau.mediaBytes)
        assertEquals(2, pratinjau.ignoredEntries)
    }

    @Test
    fun ekstraksi_menolak_nama_berbahaya_dan_hanya_menyimpan_yang_aman() {
        val data = zip(
            "backup.json" to """{"version":1}""".toByteArray(),
            "media/aman.webp" to ByteArray(20),
            "media/../keluar.txt" to ByteArray(20),
            "media/sub/folder.txt" to ByteArray(20)
        )
        val penampungan = File(folderBaru(), "staging")
        val hasil = ArchiveBackup.importFromZip(ByteArrayInputStream(data), penampungan)
        assertNotNull(hasil)
        assertEquals(1, hasil!!.stagedFiles.size)
        assertEquals("aman.webp", hasil.stagedFiles.first().name)
        assertEquals(20L, hasil.totalBytes)
        assertTrue(File(penampungan, "aman.webp").exists())
        assertTrue(!File(penampungan.parentFile, "keluar.txt").exists())
    }

    @Test
    fun ekspor_lalu_pratinjau_konsisten() {
        val media = folderBaru()
        File(media, "gambar1.webp").writeBytes(ByteArray(300))
        File(media, "gambar2.webp").writeBytes(ByteArray(700))
        val keluar = ByteArrayOutputStream()
        val jumlah = ArchiveBackup.exportToZip("""{"version":7}""", media, keluar)
        assertEquals(2, jumlah)

        val pratinjau = ArchiveBackup.previewZip(ByteArrayInputStream(keluar.toByteArray()))!!
        assertEquals("""{"version":7}""", pratinjau.json)
        assertEquals(2, pratinjau.mediaCount)
        assertEquals(1000L, pratinjau.mediaBytes)
    }

    @Test
    fun restore_staged_memindahkan_berkas_ke_folder_media() {
        val media = folderBaru()
        val staging = folderBaru()
        val berkas = File(staging, "foto.webp").apply { writeBytes(ByteArray(42)) }
        val jumlah = ArchiveBackup.restoreStaged(listOf(berkas), media)
        assertEquals(1, jumlah)
        assertEquals(42, File(media, "foto.webp").length().toInt())
    }

    /**
     * Iterasi 77 (perbaikan): berkas media yang namanya sudah ada TIDAK boleh
     * ditimpa. Bedakan dua kasus: isi sama (duplikat) vs nama sama-sama tetapi
     * ukuran berbeda (berkas lain).
     */
    @Test
    fun restore_tidak_menimpa_berkas_lain_yang_namanya_sama() {
        val staging = folderBaru()
        val media = folderBaru()

        // Berkas lama milik pengguna: nama sama, isi lebih panjang.
        val lama = File(media, "foto_1_123.jpg").apply { writeText("ISI-LAMA-PANJANG") }
        // Berkas dari cadangan dengan nama sama tetapi isi lain (lebih pendek).
        val dari = File(staging, "foto_1_123.jpg").apply { writeText("BARU") }

        val jumlah = ArchiveBackup.restoreStaged(listOf(dari), media)

        assertEquals(1, jumlah)
        assertEquals("berkas lama tertimpa!", "ISI-LAMA-PANJANG", lama.readText())
        val baru = File(media, "foto_1_123_1.jpg")
        assertTrue("berkas hasil pemulihan tidak disimpan dengan akhiran", baru.exists())
        assertEquals("BARU", baru.readText())
        assertTrue("berkas staging tidak dibuang", !dari.exists())
    }

    @Test
    fun restore_membuang_duplikat_yang_isinya_sama() {
        val staging = folderBaru()
        val media = folderBaru()

        File(media, "audio_9_321.mp3").writeText("ISI-SAMA")
        val dari = File(staging, "audio_9_321.mp3").apply { writeText("ISI-SAMA") }

        val jumlah = ArchiveBackup.restoreStaged(listOf(dari), media)

        assertEquals(1, jumlah)
        assertEquals("duplikat seharusnya tidak membuat berkas baru", 1, media.listFiles()!!.size)
        assertEquals("ISI-SAMA", File(media, "audio_9_321.mp3").readText())
        assertTrue("berkas staging tidak dibuang", !dari.exists())
    }
}
