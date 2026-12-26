package com.tanwir.majelisdisplay.domain

/**
 * Identitas brand aplikasi — satu sumber kebenaran agar tidak berbeda-beda
 * antar layar (Beranda, Tentang, panduan, ringkasan yang dibagikan, laporan).
 */
object Brand {

    /** Nama brand yang tampil di aplikasi (urutan kata resmi). */
    const val NAME = "Tanwir Studio"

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

    // Hanya lambang (emblem) yang disimpan sebagai gambar: res/drawable-nodpi/logo_mark.webp.
    // Nama brand, tulisan Arab, tagline, dan chip kategori digambar sebagai teks/vektor di
    // ui/common/BrandLogo.kt supaya selalu tajam (tidak pecah di ukuran kecil). Aset lambang
    // dibangkitkan ulang oleh tools/build_brand_assets.py dari berkas sumber di folder brand/.

    /** Baris lengkap untuk bagian Tentang. */
    const val ABOUT_LINE = "$NAME ($NAME_ARABIC) — $MEANING"
}
