package com.tanwir.majelisdisplay.data.report

import android.content.Context
import android.os.Build
import com.tanwir.majelisdisplay.data.local.entity.SettingsEntity
import com.tanwir.majelisdisplay.util.CrashLogger
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Badan laporan yang dikirim ke relay (POST JSON).
 * Nama kolom mengikuti kontrak relay: snake_case untuk `app_version`.
 */
@Serializable
data class BugReportPayload(
    val type: String = "bug",
    val title: String,
    val description: String,
    @SerialName("app_version") val appVersion: String,
    val platform: String = "android",
    val metadata: Map<String, String> = emptyMap()
)

/** Balasan relay: `{ "id": "..." }` saat berhasil, `{ "error": "..." }` saat gagal. */
@Serializable
private data class RelayReply(
    val id: String? = null,
    val error: String? = null
)

/**
 * Pengirim laporan bug/kerusakan ke relay `laporan.appwnr.workers.dev`.
 *
 * Prinsip yang dijaga:
 * 1. **Aplikasi tetap bisa dipakai tanpa internet** — semua kegagalan jaringan hanya
 *    menghasilkan pesan galat, tidak pernah melempar ke pemanggil.
 * 2. **Kredensial tidak ditanam di kode** — `x-app-id` / `x-app-key` diisi pengguna di
 *    Pengaturan dan disimpan lokal di perangkat.
 * 3. **Idempoten** — setiap kiriman memakai `idempotency-key` unik (UUID) sehingga
 *    percobaan ulang tidak membuat laporan ganda.
 */
object BugReportRelay {

    const val DEFAULT_ENDPOINT = "https://laporan.appwnr.workers.dev/api/v1/report"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    /** Versi aplikasi dari paket terpasang (fallback bila tidak terbaca). */
    fun appVersion(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: "0.1.0"

    /** Metadata perangkat yang aman dibagikan (tanpa data pribadi pengguna). */
    fun deviceMetadata(context: Context): Map<String, String> = mapOf(
        "device" to (Build.MANUFACTURER + " " + Build.MODEL),
        "android" to Build.VERSION.RELEASE.orEmpty(),
        "sdk" to Build.VERSION.SDK_INT.toString(),
        "app_package" to context.packageName
    )

    /**
     * Mengirim satu laporan. Hasil sukses berisi `id` dari relay (boleh kosong),
     * hasil gagal berisi pesan yang bisa ditampilkan apa adanya ke pengguna.
     */
    suspend fun send(
        context: Context,
        settings: SettingsEntity?,
        title: String,
        description: String,
        metadata: Map<String, String> = emptyMap()
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cfg = settings ?: SettingsEntity()
            if (!cfg.reportEnabled) {
                error("Pengiriman laporan dimatikan di Pengaturan.")
            }
            if (cfg.reportAppId.isBlank() || cfg.reportAppKey.isBlank()) {
                error("App ID / App Key relay belum diisi (Pengaturan → Laporan Bug).")
            }
            if (description.isBlank()) {
                error("Isi laporan masih kosong.")
            }
            val endpoint = cfg.reportEndpoint.trim().ifBlank { DEFAULT_ENDPOINT }
            val payload = BugReportPayload(
                title = title.ifBlank { "Laporan tanpa judul" }.take(160),
                description = description.take(20_000),
                appVersion = appVersion(context),
                metadata = deviceMetadata(context) + metadata
            )
            val body = json.encodeToString(payload).toByteArray(Charsets.UTF_8)
            val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 25_000
                doOutput = true
                setRequestProperty("content-type", "application/json; charset=utf-8")
                setRequestProperty("x-app-id", cfg.reportAppId)
                setRequestProperty("x-app-key", cfg.reportAppKey)
                setRequestProperty("idempotency-key", UUID.randomUUID().toString())
            }
            try {
                connection.outputStream.use { it.write(body) }
                val code = connection.responseCode
                val text = runCatching {
                    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                    stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                }.getOrDefault("")
                if (code !in 200..299) {
                    val serverError = runCatching {
                        json.decodeFromString<RelayReply>(text).error
                    }.getOrNull()
                    error(
                        serverError?.takeIf { it.isNotBlank() }
                            ?: "Relay menjawab HTTP $code"
                    )
                }
                val id = runCatching { json.decodeFromString<RelayReply>(text).id }
                    .getOrNull().orEmpty()
                Result.success(id)
            } finally {
                runCatching { connection.disconnect() }
            }
        } catch (throwable: Throwable) {
            Result.failure(throwable)
        }
    }

    /**
     * Kirim otomatis laporan kerusakan yang belum pernah terkirim, bila pengguna
     * mengaktifkannya. Dipanggil sekali saat aplikasi dibuka. Mengembalikan true
     * bila laporan benar-benar terkirim.
     */
    suspend fun autoSendPendingCrash(context: Context, settings: SettingsEntity?): Boolean {
        val cfg = settings ?: return false
        if (!cfg.reportEnabled || !cfg.reportAutoSend) return false
        if (cfg.reportAppId.isBlank() || cfg.reportAppKey.isBlank()) return false
        if (CrashLogger.reportAlreadySent(context)) return false
        val report = CrashLogger.lastReport(context) ?: return false
        val result = send(
            context = context,
            settings = cfg,
            title = "Aplikasi berhenti mendadak (laporan otomatis)",
            description = report,
            metadata = mapOf("source" to "auto-crash")
        )
        return result.isSuccess.also { ok ->
            if (ok) CrashLogger.markSent(context)
        }
    }
}
