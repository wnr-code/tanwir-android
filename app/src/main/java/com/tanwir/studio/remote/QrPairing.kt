package com.tanwir.studio.remote

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.serialization.Serializable

/**
 * QR pairing: payload berisi IP, port, dan kode pairing sesi berjalan.
 * Memudahkan koneksi HP operator ke TV tanpa mengetik (P1).
 */
object QrPairing {

    fun payload(ip: String, port: Int, code: String): String =
        "tanwir-studio://pair?ip=$ip&port=$port&code=$code"

    /** Skema lama (`majelis-display://`) tetap diterima agar QR dari APK sebelumnya
     * tidak langsung ditolak saat operator memakai versi campuran. */
    private val skema = listOf("tanwir-studio://pair?", "majelis-display://pair?")

    /** Mengurai payload hasil pemindaian QR; null bila bukan format aplikasi ini. */
    fun parse(raw: String): Triple<String, Int, String>? {
        if (skema.none { raw.startsWith(it) }) return null
        val query = raw.substringAfter('?')
        val params = query.split('&').mapNotNull {
            val parts = it.split('=', limit = 2)
            if (parts.size == 2) parts[0] to parts[1] else null
        }.toMap()
        val ip = params["ip"] ?: return null
        val port = params["port"]?.toIntOrNull() ?: return null
        val code = params["code"] ?: ""
        return Triple(ip, port, code)
    }

    /** Membuat citra QR (bitmap hitam-putih) dari payload. */
    fun generate(payload: String, sizePx: Int): Bitmap {
        val matrix = QRCodeWriter().encode(
            payload,
            BarcodeFormat.QR_CODE,
            sizePx,
            sizePx,
            mapOf(EncodeHintType.MARGIN to 1)
        )
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bitmap.setPixel(
                    x, y,
                    if (matrix[x, y]) Color.BLACK else Color.WHITE
                )
            }
        }
        return bitmap
    }
}

@Serializable
data class DiscoveryInfo(
    val app: String = "",
    val name: String = "",
    val ip: String = "",
    val port: Int = 0,
    val at: Long = 0
)

/**
 * QR code sebagai Composable (dipakai di dialog pairing layar operator).
 */
@Composable
fun QrCodeImage(payload: String, size: Dp, modifier: Modifier = Modifier) {
    // Bitmap digambar sesuai ukuran yang diminta (dulu selalu 512 px sehingga
    // bisa melebar keluar lembar pada layar kecil).
    val bitmap = remember(payload, size) {
        val px = 512
        runCatching { QrPairing.generate(payload, px) }.getOrNull()
    }
    Box(
        modifier = modifier.size(size).background(androidx.compose.ui.graphics.Color.White, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "QR pairing",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size - 8.dp).padding(2.dp)
            )
        }
    }
}
