package com.tanwir.majelisdisplay.data.report

import android.content.Context
import android.os.Build
import com.tanwir.majelisdisplay.data.local.entity.SettingsEntity
import com.tanwir.majelisdisplay.util.CrashLogger
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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

/**
 * Balasan relay dibuat **toleran**: sebagian implementasi membalas `{id}` /
 * `{error}`, sebagian lagi membungkusnya (`{ok:true,data:{id}}`) atau memakai
 * `message`/`detail`. Semua bentuk itu dibaca, sisanya diabaikan.
 */
@Serializable
private data class RelayReply(
    val id: String? = null,
    val ok: Boolean? = null,
    val error: String? = null,
    val message: String? = null,
    val detail: String? = null,
    val data: RelayNested? = null
)

@Serializable
private data class RelayNested(
    val id: String? = null,
    val error: String? = null,
    val message: String? = null
)

/** Hasil satu percobaan kirim (sebelum kebijakan ulang/antrean). */
private data class Attempt(
    val success: Boolean,
    val id: String = "",
    val error: String = "",
    /** Gagal sementara (jaringan/timeout/5xx/429) → layak dicoba ulang & diantrekan. */
    val retryable: Boolean = false,
    /** Salah konfigurasi (fitur mati / kredensial kosong) → jangan diantrekan. */
    val fatal: Boolean = false
)

/**
 * Pengirim laporan bug/kerusakan ke relay `laporan.appwnr.workers.dev`.
 *
 * Prinsip yang dijaga:
 * 1. **Aplikasi tetap bisa dipakai tanpa internet** — kegagalan jaringan hanya menjadi
 *    pesan status; tidak pernah melempar ke UI.
 * 2. **Kredensial tidak ditanam di kode** — `x-app-id` / `x-app-key` diisi pengguna dan
 *    disimpan lokal di perangkat.
 * 3. **Idempoten** — satu `idempotency-key` (UUID) dipakai untuk semua percobaan ulang
 *    laporan yang sama, sehingga relay bisa membuang duplikat.
 * 4. **Tidak ada laporan yang hilang** — kegagalan sementara masuk [PendingReports] dan
 *    dikirim ulang saat aplikasi dibuka lagi / saat tombol "Kirim ulang" ditekan.
 */
object BugReportRelay {

    const val DEFAULT_ENDPOINT = "https://laporan.appwnr.workers.dev/api/v1/report"

    /** Percobaan maksimum per kiriman dalam satu kesempatan. */
    private const val MAX_TRIES = 3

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

    /** Satu percobaan POST; pemanggil yang mengatur pengulangan. */
    private fun attemptPost(
        context: Context,
        cfg: SettingsEntity,
        payload: BugReportPayload,
        idempotencyKey: String
    ): Attempt {
        if (!cfg.reportEnabled) {
            return Attempt(false, error = "Pengiriman laporan dimatikan di Pengaturan.", fatal = true)
        }
        if (cfg.reportAppId.isBlank() || cfg.reportAppKey.isBlank()) {
            return Attempt(
                false,
                error = "App ID / App Key relay belum diisi (Pengaturan → Relay laporan bug).",
                retryable = false,
                fatal = true
            )
        }
        val endpoint = cfg.reportEndpoint.trim().ifBlank { DEFAULT_ENDPOINT }
        return try {
            val body = json.encodeToString(payload).toByteArray(Charsets.UTF_8)
            val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 25_000
                doOutput = true
                setRequestProperty("content-type", "application/json; charset=utf-8")
                setRequestProperty("x-app-id", cfg.reportAppId)
                setRequestProperty("x-app-key", cfg.reportAppKey)
                setRequestProperty("idempotency-key", idempotencyKey)
                setRequestProperty("user-agent", "TanwirMajelisDisplay/" + appVersion(context))
            }
            try {
                connection.outputStream.use { it.write(body) }
                val code = connection.responseCode
                val text = runCatching {
                    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                    stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                }.getOrDefault("")
                val reply = runCatching { json.decodeFromString<RelayReply>(text) }.getOrNull()
                if (code in 200..299) {
                    val id = reply?.id
                        ?: reply?.data?.id
                        ?: ""
                    return Attempt(true, id = id)
                }
                val serverError = reply?.error
                    ?: reply?.data?.error
                    ?: reply?.message
                    ?: reply?.data?.message
                    ?: reply?.detail
                val retryable = code == 408 || code == 425 || code == 429 || code >= 500
                Attempt(
                    false,
                    error = serverError?.takeIf { it.isNotBlank() } ?: "Relay menjawab HTTP $code",
                    retryable = retryable,
                    // 4xx lain = kredensial/validasi salah; mengulang tidak akan menolong.
                    fatal = code in 400..499 && !retryable
                )
            } finally {
                runCatching { connection.disconnect() }
            }
        } catch (throwable: Throwable) {
            Attempt(
                false,
                error = "Tidak dapat menghubungi relay: " + (throwable.message ?: throwable.javaClass.simpleName),
                retryable = true
            )
        }
    }

    private fun payloadOf(
        context: Context,
        title: String,
        description: String,
        metadata: Map<String, String>
    ) = BugReportPayload(
        title = title.ifBlank { "Laporan tanpa judul" }.take(160),
        description = description.take(20_000),
        appVersion = appVersion(context),
        metadata = deviceMetadata(context) + metadata
    )

    /** Percobaan berulang (maksimum [MAX_TRIES]) memakai satu `idempotency-key`. */
    private suspend fun attemptWithRetries(
        context: Context,
        cfg: SettingsEntity,
        payload: BugReportPayload
    ): Attempt = withContext(Dispatchers.IO) {
        val key = UUID.randomUUID().toString()
        var last = Attempt(false, error = "Tidak ada percobaan.")
        var tryIndex = 0
        while (tryIndex < MAX_TRIES) {
            last = attemptPost(context, cfg, payload, key)
            if (last.success || last.fatal || !last.retryable) break
            tryIndex++
            if (tryIndex < MAX_TRIES) delay(1_200L * tryIndex)
        }
        last
    }

    /**
     * Mengirim satu laporan dengan 3 percobaan (jeda 1,2 s lalu 2,4 s) memakai
     * `idempotency-key` yang sama. Hasil sukses berisi `id` dari relay (boleh kosong).
     */
    suspend fun send(
        context: Context,
        settings: SettingsEntity?,
        title: String,
        description: String,
        metadata: Map<String, String> = emptyMap()
    ): Result<String> {
        if (description.isBlank()) {
            return Result.failure(IllegalStateException("Isi laporan masih kosong."))
        }
        val cfg = settings ?: SettingsEntity()
        val payload = payloadOf(context, title, description, metadata)
        val attempt = attemptWithRetries(context, cfg, payload)
        return if (attempt.success) Result.success(attempt.id)
        else Result.failure(IllegalStateException(attempt.error))
    }

    /**
     * Kirim laporan; bila gagal karena masalah sementara (tanpa internet, timeout,
     * 5xx/429) laporan **diantrekan** agar tidak hilang. Mengembalikan pasangan
     * (berhasil, pesan untuk pengguna).
     */
    suspend fun sendOrQueue(
        context: Context,
        settings: SettingsEntity?,
        title: String,
        description: String,
        metadata: Map<String, String> = emptyMap()
    ): Pair<Boolean, String> {
        if (description.isBlank()) return false to "Isi laporan masih kosong."
        val cfg = settings ?: SettingsEntity()
        val attempt = attemptWithRetries(context, cfg, payloadOf(context, title, description, metadata))
        if (attempt.success) {
            return true to if (attempt.id.isBlank()) "Laporan terkirim ke relay."
            else "Laporan terkirim (id ${attempt.id})."
        }
        // Hanya kegagalan sementara yang diantrekan; salah kredensial/validasi tidak.
        val canQueue = attempt.retryable && !attempt.fatal &&
            cfg.reportAppId.isNotBlank() && cfg.reportAppKey.isNotBlank()
        if (canQueue) {
            PendingReports.enqueue(context, title, description, metadata)
            return false to "${attempt.error} — laporan disimpan & akan dikirim ulang otomatis."
        }
        return false to attempt.error
    }

    /**
     * Kirim ulang seluruh laporan tertunda. Berhenti pada kegagalan pertama agar
     * antrean tidak "menghabiskan" jatah waktu saat jaringan mati.
     * Mengembalikan jumlah laporan yang berhasil terkirim.
     */
    suspend fun flushPending(context: Context, settings: SettingsEntity?): Int {
        val cfg = settings ?: return 0
        if (!cfg.reportEnabled || cfg.reportAppId.isBlank() || cfg.reportAppKey.isBlank()) return 0
        var sent = 0
        val items = PendingReports.load(context).sortedBy { it.queuedAt }
        for (item in items) {
            val result = send(
                context = context,
                settings = cfg,
                title = item.title,
                description = item.description,
                metadata = item.metadata + mapOf("source" to "queue", "attempts" to item.attempts.toString())
            )
            if (result.isSuccess) {
                PendingReports.remove(context, item.localId)
                sent++
            } else {
                PendingReports.markAttempt(context, item.localId)
                break
            }
        }
        return sent
    }

    /**
     * Kirim otomatis laporan kerusakan yang belum pernah terkirim, bila pengguna
     * mengaktifkannya. Mengembalikan true bila laporan benar-benar terkirim.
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
