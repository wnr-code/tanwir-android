package com.tanwir.majelisdisplay.domain

/**
 * Identitas brand aplikasi — satu sumber kebenaran agar tidak berbeda-beda
 * antar layar (Beranda, Tentang, panduan, ringkasan yang dibagikan, laporan).
 */
object Brand {

    /** Nama brand yang tampil di aplikasi. */
    const val NAME = "Studio Tanwir"

    /** Tulisan Arab brand. */
    const val NAME_ARABIC = "تنوير"

    /** Arti nama brand. */
    const val MEANING = "Pencerahan atau penerangan"

    /** Kategori produk (untuk deskripsi toko/aplikasi). */
    const val CATEGORY = "Presentation & Multimedia Studio"

    /** Tagline resmi. */
    const val TAGLINE = "Satu Studio, Semua Tampilan."

    /** Baris penutup pada ringkasan acara yang dibagikan. */
    const val SHARE_SIGNATURE = "Dibuat dengan $NAME (offline)."

    /** Baris lengkap untuk bagian Tentang. */
    const val ABOUT_LINE = "$NAME ($NAME_ARABIC) — $MEANING"
}
