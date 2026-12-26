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

    // Logo resmi ada di res/drawable-nodpi/logo_mark.webp (lambang transparan) dan
    // res/drawable-nodpi/logo_lockup.webp (logo lengkap transparan), dipakai lewat
    // ui/common/BrandLogo.kt. Aset dibangkitkan ulang oleh tools/build_brand_assets.py
    // dari berkas sumber di folder brand/.

    /** Baris lengkap untuk bagian Tentang. */
    const val ABOUT_LINE = "$NAME ($NAME_ARABIC) — $MEANING"
}
