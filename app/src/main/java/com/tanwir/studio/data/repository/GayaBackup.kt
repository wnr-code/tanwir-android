package com.tanwir.studio.data.repository

import com.tanwir.studio.data.local.entity.RunningTextPresetEntity
import kotlinx.serialization.Serializable

/**
 * Berkas kecil untuk **berbagi gaya teks berjalan** antar panitia (Iterasi 63).
 *
 * Ukurannya hanya beberapa KB (bukan cadangan penuh), jadi mudah dikirim lewat
 * WhatsApp atau Drive. Isinya sengaja tanpa id/eventId supaya bisa dipakai di
 * perangkat mana pun; penggabungan ke acara tujuan diatur `GayaFavoritMerger`.
 *
 * `version` disiapkan agar format lama tetap bisa dibaca bila nanti berubah.
 */
@Serializable
data class BerkasGaya(
    val version: Int = 1,
    /** Nama acara asal — hanya keterangan, tidak memengaruhi pemakaian. */
    val acara: String = "",
    val gaya: List<RunningTextPresetEntity> = emptyList()
)
