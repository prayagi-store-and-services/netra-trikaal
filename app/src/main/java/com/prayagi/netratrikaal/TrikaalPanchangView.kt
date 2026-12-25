package com.prayagi.netratrikaal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayagi.trikaal.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val PanchangHm = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

/**
 * Dedicated Panchang view displaying daily auspicious timings, Tithi, Nakshatra, Yoga, and Vedic date.
 * Calculated entirely on the device from Swiss Ephemeris.
 */
@Composable
fun TrikaalPanchangView(place: PanchangPlace) {
    var day by remember { mutableStateOf<Computation<VedicDay>?>(null) }
    var moon by remember { mutableStateOf<Computation<List<Position>>?>(null) }
    LaunchedEffect(place) {
        day = null
        val now = Instant.now()
        day = withContext(Dispatchers.Default) { Panchang.day(now, place) }
        moon = withContext(Dispatchers.Default) { AstroCore.currentPositions(now) }
    }
    val now = Instant.now()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("आज का पंचांग", Modifier.background(Color(0xFF7C3AED), RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 8.dp),
            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
        Text("पंचांग एवं शुभ मुहूर्त · ${place.label}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFF4DC))

        when (val d = day) {
            null -> Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Palette.night2)) {
                Text("आपके फ़ोन पर गणना हो रही है...", Modifier.padding(16.dp), color = Color(0xFFFFF4DC))
            }
            is Computation.Unavailable -> Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Palette.night2)) {
                Text("पंचांग गणना उपलब्ध नहीं है: ${d.reason}", Modifier.padding(16.dp), color = Color(0xFFFFF4DC))
            }
            is Computation.Available -> {
                val v = d.value
                val tithi = v.tithis.firstOrNull { it.contains(now) }
                val m = (moon as? Computation.Available)?.value?.firstOrNull { it.graha == Graha.MOON }
                val (ghati, pal) = Panchang.ghatiPal(now, v.sunrise)

                // Vikram Samvat & Vedic Date Card
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Palette.night2, contentColor = Color(0xFFFFF4DC)),
                    border = BorderStroke(1.dp, Color(0xFFF2C14E).copy(alpha = 0.5f))) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("विक्रम संवत एवं मास", color = Color(0xFFF2C14E), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("विक्रम संवत: ${v.date.samvat} · ${v.date.month} मास (${v.date.paksha} पक्ष)", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text("वार: ${v.weekday.name} · सूर्योदय: ${PanchangHm.format(v.sunrise.atZone(place.zone))} · सूर्यास्त: ${PanchangHm.format(v.sunset.atZone(place.zone))}", fontSize = 14.sp, color = Color(0xFFD8CFEA))
                        Text("सूर्योदय से समय (घटी-पल): $ghati घटी $pal पल", fontSize = 13.sp, color = Color(0xFFD8CFEA))
                    }
                }

                // Core Panchang Limbs Card (Tithi, Nakshatra, Yoga)
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Palette.night2, contentColor = Color(0xFFFFF4DC)),
                    border = BorderStroke(1.dp, Color(0xFF5BB8F0).copy(alpha = 0.5f))) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("पंचांग के मुख्य अंग", color = Color(0xFF5BB8F0), fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 1.sp)
                        
                        // Tithi
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("तिथि", fontSize = 12.sp, color = Color(0xFFD8CFEA))
                            Text(tithi?.let { "${it.name} (${it.paksha} पक्ष)" } ?: "अज्ञात", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            tithi?.let {
                                Text("समाप्ति: ${PanchangHm.format(it.end.atZone(place.zone))}", fontSize = 13.sp, color = Color(0xFFD8CFEA))
                            }
                        }
                        
                        // Nakshatra
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("नक्षत्र (चंद्रमा)", fontSize = 12.sp, color = Color(0xFFD8CFEA))
                            Text(m?.let { "${NAKSHATRA_NAMES[it.nakshatra]} (पाद ${it.pada})" } ?: "अज्ञात", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }

                        // Yoga
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("योग", fontSize = 12.sp, color = Color(0xFFD8CFEA))
                            Text("${yogaNameHi(v.yogaNumber)} (${yogaName(v.yogaNumber)})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Auspicious & Inauspicious Timings Card
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Palette.night2, contentColor = Color(0xFFFFF4DC)),
                    border = BorderStroke(1.dp, Color(0xFF4FD1B5).copy(alpha = 0.5f))) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("शुभ एवं अशुभ मुहूर्त", color = Color(0xFF4FD1B5), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        
                        v.spans.forEach { s ->
                            val timingStr = "${PanchangHm.format(s.start.atZone(place.zone))} से ${PanchangHm.format(s.end.atZone(place.zone))}"
                            val toneColor = when (s.tone) {
                                Tone.GREEN -> Color(0xFF4FD1B5)
                                Tone.RED -> Color(0xFFE879A6)
                                Tone.BLUE -> Color(0xFFFFF4DC)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(s.name, fontWeight = FontWeight.Medium, fontSize = 15.sp, color = toneColor)
                                Text(timingStr, fontSize = 14.sp, color = Color(0xFFFFF4DC))
                            }
                        }
                    }
                }

                Text("यह पंचांग गणनाSwiss Ephemeris एवं वैदिक गणित पर आपके फ़ोन में स्थानीय रूप से की गई है।", fontSize = 12.sp, color = Color(0xFFD8CFEA))
            }
        }
    }
}
