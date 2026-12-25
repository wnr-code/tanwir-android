package com.tanwir.majelisdisplay.util

import java.io.File

/**
 * Utilitas berkas font: ekstensi yang didukung + pemeriksaan **isi berkas**
 * (bukan hanya nama/MIME). Banyak aplikasi dokumen di Android melaporkan
 * `application/octet-stream` untuk TTF/OTF, sehingga deteksi harus longgar
 * saat memilih, tetapi tetap ketat saat memakai (magic bytes).
 */
object FontFile {

    val EXTENSIONS = setOf("ttf", "otf", "ttc")

    /** Ekstensi dari nama berkas (huruf kecil), "" bila tidak ada. */
    fun extensionOf(name: String): String =
        name.substringAfterLast('.', "").lowercase().trim()

    fun looksLikeFontName(name: String?): Boolean =
        name != null && extensionOf(name) in EXTENSIONS

    /** Pembungkus WOFF/WOFF2 — bukan format yang bisa dipakai Android. */
    fun isWoff(file: File): Boolean = runCatching {
        val head = ByteArray(4)
        file.inputStream().use { if (it.read(head) < 4) return false }
        head.contentEquals("wOFF".toByteArray()) || head.contentEquals("wOF2".toByteArray())
    }.getOrDefault(false)

    /**
     * Validasi isi berkas font: TrueType (0x00010000), OpenType CFF ("OTTO"),
     * Apple "true"/"typ1", atau koleksi "ttcf".
     */
    fun isValid(file: File): Boolean = runCatching {
        if (!file.exists() || file.length() < 1024) return false
        val head = ByteArray(4)
        file.inputStream().use { if (it.read(head) < 4) return false }
        val tag = String(head, Charsets.ISO_8859_1)
        tag == "OTTO" || tag == "true" || tag == "typ1" || tag == "ttcf" ||
            (head[0] == 0.toByte() && head[1] == 1.toByte() &&
                head[2] == 0.toByte() && head[3] == 0.toByte())
    }.getOrDefault(false)

    /** Pesan ramah untuk berkas yang tidak bisa dipakai. */
    fun rejectionReason(file: File): String = when {
        isWoff(file) -> "Font WOFF/WOFF2 tidak didukung. Pilih berkas .ttf atau .otf."
        else -> "Berkas bukan font TTF/OTF yang valid."
    }
}
