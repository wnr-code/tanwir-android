package com.tanwir.majelisdisplay.data.report

import android.content.Context
import java.io.File
import java.util.UUID
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Satu laporan yang gagal terkirim dan disimpan untuk dicoba lagi nanti.
 * Disimpan sebagai JSON kecil di penyimpanan internal aplikasi (maks 20 laporan).
 */
@Serializable
data class PendingReport(
    val localId: String,
    val title: String,
    val description: String,
    val metadata: Map<String, String> = emptyMap(),
    val queuedAt: Long = System.currentTimeMillis(),
    val attempts: Int = 0
)

/**
 * Antrean laporan offline. Semua operasi aman-dipanggil dari thread IO dan tidak
 * pernah melempar: bila berkas rusak/penuh, antrean dikosongkan diam-diam agar
 * aplikasi tetap berjalan.
 */
object PendingReports {

    private const val FILE_NAME = "pending_reports.json"

    /** Batas aman agar tidak memakan penyimpanan. */
    const val MAX_ITEMS = 20

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    private fun file(context: Context) = File(context.filesDir, FILE_NAME)

    fun load(context: Context): MutableList<PendingReport> {
        val raw = runCatching { file(context).readText() }.getOrNull() ?: return mutableListOf()
        if (raw.isBlank()) return mutableListOf()
        return runCatching {
            json.decodeFromString<List<PendingReport>>(raw).toMutableList()
        }.getOrDefault(mutableListOf())
    }

    private fun save(context: Context, items: List<PendingReport>) {
        runCatching { file(context).writeText(json.encodeToString(items.takeLast(MAX_ITEMS))) }
    }

    /** Menambah laporan ke antrean (yang tertua dibuang bila melebihi batas). */
    fun enqueue(
        context: Context,
        title: String,
        description: String,
        metadata: Map<String, String>
    ): PendingReport {
        val item = PendingReport(
            localId = UUID.randomUUID().toString(),
            title = title,
            description = description,
            metadata = metadata
        )
        val items = load(context)
        items.add(item)
        save(context, items)
        return item
    }

    fun remove(context: Context, localId: String) {
        val items = load(context).filterNot { it.localId == localId }
        save(context, items)
    }

    fun markAttempt(context: Context, localId: String) {
        val items = load(context).map {
            if (it.localId == localId) it.copy(attempts = it.attempts + 1) else it
        }
        save(context, items)
    }

    fun count(context: Context): Int = load(context).size

    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }
}
