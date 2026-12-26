package com.tanwir.majelisdisplay.data.report

import android.content.Context
import android.os.Build
import com.tanwir.majelisdisplay.BuildConfig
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
    /** Kode jawaban kanal laporan (0 = gagal sebelum sampai). */
    val code: Int = 0,
    /** Gagal sementara (jaringan/timeout/5xx/429) → layak dicoba ulang & diantrekan. */
    val retryable: Boolean = false,
    /** Salah konfigurasi (fitur mati / kunci kosong) → jangan diantrekan. */
    val fatal: Boolean = false
)

/**
 * Setelan pengiriman yang sudah dibersihkan (tanpa spasi/baris baru).
 * Kunci diambil dari pengaturan perangkat; bila kosong, dipakai kunci yang
 * ditanam saat build oleh proses rilis otomatis (secret CI).
 */
data class RelayConfig(
    val enabled: Boolean,
    val endpoint: String,
    val appId: String,
    val appKey: String
) {
    val siap: Boolean get() = RelayWire.siap(enabled, appId, appKey)
}

/**
 * Pengirim laporan bug/kerusakan ke relay `laporan.appwnr.workers.dev`.
 *
 * Prinsip yang dijaga:
 * 1. **Aplikasi tetap bisa dipakai tanpa internet** — kegagalan jaringan hanya menjadi
 *    pesan status; tidak pernah melempar ke UI.
 * 2. **Kunci tidak pernah diketik pengguna** — diisi otomatis oleh proses rilis;
 *    UI tidak menampilkan istilah teknis apa pun (lihat [RelayWire]).
 * 3. **Idempoten** — satu `idempotency-key` (UUID) dipakai untuk semua percobaan ulang
 *    laporan yang sama, sehingga relay bisa membuang duplikat.
 * 4. **Tidak ada laporan yang hilang** — kegagalan sementara masuk [PendingReports] dan
 *    dikirim ulang saat aplikasi dibuka lagi / saat tombol "Kirim ulang" ditekan.
 * 5. **Jujur ke pengguna** — bila pengiriman otomatis belum siap, halaman laporan
 *    menyarankan kirim manual, bukan mengklaim "tersimpan" (bug Iterasi 49).
 */
object BugReportRelay {

    const val DEFAULT_ENDPOINT = RelayWire.DEFAULT_ENDPOINT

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

    /** Kunci efektif: isian perangkat lebih dulu, lalu kunci bawaan build rilis. */
    fun kredensialEfektif(settings: SettingsEntity?): Pair<String, String> {
        val appId = RelayWire.kredensial(settings?.reportAppId)
            .ifBlank { RelayWire.kredensial(BuildConfig.REPORT_APP_ID) }
        val appKey = RelayWire.kredensial(settings?.reportAppKey)
            .ifBlank { RelayWire.kredensial(BuildConfig.REPORT_APP_KEY) }
        return appId to appKey
    }

    /** Setelan yang sudah dibersihkan; aman dipakai untuk header HTTP. */
    fun config(settings: SettingsEntity?): RelayConfig {
        val s = settings ?: SettingsEntity()
        val (appId, appKey) = kredensialEfektif(s)
        val endpointBawaan = RelayWire.endpoint(BuildConfig.REPORT_ENDPOINT)
        return RelayConfig(
            enabled = s.reportEnabled,
            endpoint = RelayWire.endpoint(s.reportEndpoint, endpointBawaan),
            appId = appId,
            appKey = appKey
        )
    }

    /** Apakah pengiriman otomatis siap di perangkat ini (untuk tampilan pengaturan). */
    fun siapKirim(settings: SettingsEntity?): Boolean = config(settings).siap

    /** Cara mengirim kunci aplikasi — kontrak utama, lalu cadangan bila ditolak. */
    private enum class AuthMode { X_HEADERS, BEARER }

    /** Satu percobaan POST; pemanggil yang mengatur pengulangan. */
    private fun attemptPost(
        context: Context,
        cfg: RelayConfig,
        payload: BugReportPayload,
        idempotencyKey: String,
        mode: AuthMode = AuthMode.X_HEADERS
    ): Attempt {
        if (!cfg.enabled) {
            return Attempt(false, error = "Pengiriman laporan dimatikan di Pengaturan.", fatal = true)
        }
        if (!cfg.siap) {
            return Attempt(
                false,
                error = "Pelaporan otomatis belum aktif pada versi aplikasi ini.",
                retryable = false,
                fatal = true
            )
        }
        return try {
            val body = json.encodeToString(payload).toByteArray(Charsets.UTF_8)
            val connection = (URL(cfg.endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 25_000
                doOutput = true
                setRequestProperty("content-type", "application/json; charset=utf-8")
                setRequestProperty("accept", "application/json")
                setRequestProperty("x-app-id", cfg.appId)
                if (mode == AuthMode.X_HEADERS) {
                    setRequestProperty("x-app-key", cfg.appKey)
                } else {
                    // Sebagian pemasangan kanal laporan memakai pola Bearer.
                    setRequestProperty("authorization", "Bearer " + cfg.appKey)
                }
                setRequestProperty("idempotency-key", idempotencyKey)
                setRequestProperty("user-agent", "TanwirStudio/" + appVersion(context))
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
                    // Relay bisa menjawab sukses tetapi tidak membuat isu (mis. validasi
                    // internal); `ok=false` diperlakukan sebagai penolakan agar pengguna
                    // diberi jalan lain, bukan pesan "berhasil" yang menyesatkan.
                    if (reply?.ok == false) {
                        return Attempt(
                            false,
                            error = alasanHttp(code),
                            code = code,
                            retryable = false,
                            fatal = true
                        )
                    }
                    val id = reply?.id ?: reply?.data?.id ?: ""
                    return Attempt(true, id = id, code = code)
                }
                val retryable = code == 408 || code == 425 || code == 429 || code >= 500
                Attempt(
                    false,
                    error = alasanHttp(code),
                    code = code,
                    retryable = retryable,
                    // 4xx lain = kunci/validasi salah; mengulang tidak akan menolong.
                    fatal = code in 400..499 && !retryable
                )
            } finally {
                runCatching { connection.disconnect() }
            }
        } catch (throwable: Throwable) {
            Attempt(
                false,
                error = "Tidak dapat menghubungi kanal laporan: " +
                    (throwable.message ?: throwable.javaClass.simpleName),
                retryable = true
            )
        }
    }

    /** Alasan kegagalan dalam bahasa awam — kode HTTP tidak pernah ditampilkan. */
    private fun alasanHttp(code: Int): String = when {
        code == 401 || code == 403 -> "kanal laporan menolak pengiriman dari versi aplikasi ini"
        code == 404 || code == 405 -> "alamat kanal laporan tidak ditemukan"
        code == 408 || code == 425 || code == 429 -> "kanal laporan sedang sibuk"
        code in 400..499 -> "isi laporan tidak diterima kanal laporan"
        code >= 500 -> "kanal laporan sedang bermasalah"
        else -> "kanal laporan menjawab tidak seperti biasa"
    }

    private fun payloadOf(
        context: Context,
        title: String,
        description: String,
        metadata: Map<String, String>
    ) = BugReportPayload(
        title = RelayWire.judul(title),
        description = RelayWire.isi(description),
        appVersion = appVersion(context),
        metadata = deviceMetadata(context) + metadata
    )

    /** Percobaan berulang (maksimum [MAX_TRIES]) memakai satu `idempotency-key`. */
    private suspend fun attemptDenganUlang(
        context: Context,
        cfg: RelayConfig,
        payload: BugReportPayload,
        key: String,
        mode: AuthMode
    ): Attempt {
        var last = Attempt(false, error = "Tidak ada percobaan.")
        var tryIndex = 0
        while (tryIndex < MAX_TRIES) {
            last = attemptPost(context, cfg, payload, key, mode)
            if (last.success || last.fatal || !last.retryable) break
            tryIndex++
            if (tryIndex < MAX_TRIES) delay(1_200L * tryIndex)
        }
        return last
    }

    /**
     * Mencoba jalur utama (`x-app-id` + `x-app-key`). Bila kanal menjawab bahwa
     * kunci tidak diterima (400/401/403), dicoba **sekali** jalur cadangan
     * `Authorization: Bearer` dengan `idempotency-key` yang sama — kontrak relay
     * yang berbeda tidak lagi berarti "laporan tidak pernah masuk ke isu".
     */
    private suspend fun attemptWithRetries(
        context: Context,
        cfg: RelayConfig,
        payload: BugReportPayload
    ): Attempt = withContext(Dispatchers.IO) {
        val key = UUID.randomUUID().toString()
        val utama = attemptDenganUlang(context, cfg, payload, key, AuthMode.X_HEADERS)
        val perluCadangan = !utama.success && utama.code in setOf(400, 401, 403)
        if (!perluCadangan) return@withContext utama
        val cadangan = attemptDenganUlang(context, cfg, payload, key, AuthMode.BEARER)
        if (cadangan.success) cadangan else utama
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
        val cfg = config(settings)
        val payload = payloadOf(context, title, description, metadata)
        val attempt = attemptWithRetries(context, cfg, payload)
        return if (attempt.success) Result.success(attempt.id)
        else Result.failure(IllegalStateException(attempt.error))
    }

    /**
     * Kirim laporan dan kembalikan status yang bisa ditampilkan apa adanya:
     * terkirim / diantrekan / belum siap / ditolak. Kegagalan sementara
     * (tanpa internet, timeout, server sibuk) **diantrekan** agar tidak hilang.
     */
    suspend fun kirim(
        context: Context,
        settings: SettingsEntity?,
        title: String,
        description: String,
        metadata: Map<String, String> = emptyMap()
    ): HasilKirim {
        if (description.isBlank()) {
            return HasilKirim(StatusKirim.KOSONG, RelayWire.pesan(StatusKirim.KOSONG))
        }
        val cfg = config(settings)
        if (!cfg.siap) {
            return HasilKirim(
                StatusKirim.BELUM_SIAP,
                RelayWire.pesan(StatusKirim.BELUM_SIAP),
                sarankanKirimManual = true
            )
        }
        val attempt = attemptWithRetries(context, cfg, payloadOf(context, title, description, metadata))
        if (attempt.success) {
            return HasilKirim(StatusKirim.TERKIRIM, RelayWire.pesan(StatusKirim.TERKIRIM))
        }
        if (attempt.retryable && !attempt.fatal) {
            PendingReports.enqueue(context, title, description, metadata)
            return HasilKirim(
                StatusKirim.DIANTREKAN,
                RelayWire.pesan(StatusKirim.DIANTREKAN),
                sarankanKirimManual = true
            )
        }
        return HasilKirim(
            StatusKirim.DITOLAK,
            RelayWire.pesan(StatusKirim.DITOLAK),
            sarankanKirimManual = true
        )
    }

    /**
     * Kirim ulang seluruh laporan tertunda. Berhenti pada kegagalan pertama agar
     * antrean tidak "menghabiskan" jatah waktu saat jaringan mati.
     * Mengembalikan jumlah laporan yang berhasil terkirim.
     */
    suspend fun flushPending(context: Context, settings: SettingsEntity?): Int {
        val cfg = config(settings)
        if (!cfg.siap) return 0
        var sent = 0
        val items = PendingReports.load(context).sortedBy { it.queuedAt }
        for (item in items) {
            val result = send(
                context = context,
                settings = settings,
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
        val cfg = config(settings)
        if (!cfg.siap) return false
        if (settings?.reportAutoSend == false) return false
        if (CrashLogger.reportAlreadySent(context)) return false
        val report = CrashLogger.lastReport(context) ?: return false
        val result = send(
            context = context,
            settings = settings,
            title = "Aplikasi berhenti mendadak (laporan otomatis)",
            description = report,
            metadata = mapOf("source" to "auto-crash")
        )
        return result.isSuccess.also { ok ->
            if (ok) CrashLogger.arsipSetelahKirim(context)
        }
    }
}
