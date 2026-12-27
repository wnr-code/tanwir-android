package com.tanwir.studio.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tanwir.studio.ui.common.rememberNowMillis
import com.tanwir.studio.util.Format
import com.tanwir.studio.util.HijriDateFormatter
import com.tanwir.studio.util.formatCountdown
import java.time.Instant
import java.time.ZoneId

/** Aksen jam pada layar gelap (di luar tema: tayangan selalu berlatar gelap). */
private val AksenJam = Color(0xFFFFC24B)

/**
 * Kartu jam + tanggal yang menghitung waktunya **sendiri** (Iterasi 80).
 *
 * Sebelumnya jam dibaca di tingkat atas `PlayerScreen`/`ExternalDisplayContent`,
 * sehingga setiap detik seluruh layar presentasi disusun ulang — kanvas slide,
 * dekode video, dan pratinjau kamera ikut terkena, dan itu sumber tersendat saat
 * siaran langsung. Dengan memindahkan ticker ke dalam komposisi sekecil ini,
 * hanya teks jam yang disegarkan.
 */
@Composable
fun JamLayar(
    modifier: Modifier = Modifier,
    ukuranJam: TextUnit = 30.sp,
    ringkas: Boolean = false,
    hitungMundurKe: Long? = null
) {
    val now = rememberNowMillis()
    val localDate = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate()
    val hijri = HijriDateFormatter.format(localDate)

    Column(
        modifier
            .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            Format.timeShort(now),
            color = Color.White,
            fontSize = ukuranJam,
            fontWeight = FontWeight.Bold
        )
        if (ringkas) {
            Text(
                Format.dateShort(now) + " M" + if (hijri.isBlank()) "" else " • $hijri",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
        } else {
            Text(
                Format.dateShort(now) + " M",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp
            )
            if (hijri.isNotBlank()) {
                Text(hijri, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
        }
        if (hitungMundurKe != null && now < hitungMundurKe) {
            Text(
                "Mulai " + formatCountdown(hitungMundurKe - now),
                color = AksenJam,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
