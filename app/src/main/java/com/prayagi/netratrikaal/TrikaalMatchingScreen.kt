package com.prayagi.netratrikaal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayagi.trikaal.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Kundli Matching (Gun Milan) feature screen.
 * Allows entering/selecting Bride and Groom birth details to calculate Ashtakoot compatibility score (out of 36).
 */
@Composable
fun TrikaalMatchingScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var boyProfile by remember { mutableStateOf(TrikaalProfile("Groom (वर)", "1995-06-15", "10:30", "Asia/Kolkata", "28.6139", "77.2090", "Delhi", "+5:30")) }
    var girlProfile by remember { mutableStateOf(TrikaalProfile("Bride (कन्या)", "1997-09-20", "14:15", "Asia/Kolkata", "19.0760", "72.8777", "Mumbai", "+5:30")) }
    
    var milanResult by remember { mutableStateOf<MilanResult?>(null) }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("गुण मिलान (Kundli Matching)", Modifier.background(Color(0xFF7C3AED), RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 8.dp),
            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
        Text("वर और कन्या की कुंडली मिलान (अष्टकूट गुण मिलान)", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFF4DC))
        Text("जन्म विवरण भरकर गुण मिलान करें। गणना आपके फ़ोन पर होती है।", fontSize = 13.sp, color = Color(0xFFD8CFEA))

        // Groom Form
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Palette.night2, contentColor = Color(0xFFFFF4DC)),
            border = BorderStroke(1.dp, Color(0xFF5BB8F0).copy(alpha = 0.5f))) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("वर का विवरण (Groom Details)", color = Color(0xFF5BB8F0), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                TrikaalBirthForm(boyProfile) { boyProfile = it }
            }
        }

        // Bride Form
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Palette.night2, contentColor = Color(0xFFFFF4DC)),
            border = BorderStroke(1.dp, Color(0xFFE879A6).copy(alpha = 0.5f))) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("कन्या का विवरण (Bride Details)", color = Color(0xFFE879A6), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                TrikaalBirthForm(girlProfile) { girlProfile = it }
            }
        }

        Button(enabled = !busy, onClick = {
            scope.launch {
                busy = true
                status = "Calculating Guna Milan..."
                val res = withContext(Dispatchers.Default) {
                    try {
                        val bIn = BirthInput(boyProfile.name, LocalDate.parse(boyProfile.date), LocalTime.parse(boyProfile.time), boyProfile.zone.takeIf { it.isNotBlank() }, boyProfile.latitude.toDoubleOrNull(), boyProfile.longitude.toDoubleOrNull(), boyProfile.place, boyProfile.offset.takeIf { it.isNotBlank() }?.let(ZoneOffset::of))
                        val gIn = BirthInput(girlProfile.name, LocalDate.parse(girlProfile.date), LocalTime.parse(girlProfile.time), girlProfile.zone.takeIf { it.isNotBlank() }, girlProfile.latitude.toDoubleOrNull(), girlProfile.longitude.toDoubleOrNull(), girlProfile.place, girlProfile.offset.takeIf { it.isNotBlank() }?.let(ZoneOffset::of))
                        
                        val bChart = (AstroCore.computeChart(bIn) as? Computation.Available)?.value ?: return@withContext null
                        val gChart = (AstroCore.computeChart(gIn) as? Computation.Available)?.value ?: return@withContext null

                        val bMoon = bChart.positions.single { it.graha == Graha.MOON }
                        val gMoon = gChart.positions.single { it.graha == Graha.MOON }

                        AstrologerMatching.compute(bMoon.nakshatra, bMoon.rashi, gMoon.nakshatra, gMoon.rashi)
                    } catch (e: Exception) {
                        null
                    }
                }
                if (res != null) {
                    milanResult = res
                    status = "मिलान पूर्ण हुआ।"
                } else {
                    status = "गणना में त्रुटि। जन्म तिथि और समय की जाँच करें।"
                }
                busy = false
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text(if (busy) "गणना हो रही है..." else "गुण मिलान करें (Check Compatibility)")
        }

        if (status.isNotBlank() && milanResult == null) {
            Text(status, color = Color(0xFFFFF4DC), fontSize = 13.sp)
        }

        milanResult?.let { mr ->
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Palette.night2, contentColor = Color(0xFFFFF4DC)),
                border = BorderStroke(1.dp, Color(0xFFF2C14E).copy(alpha = 0.5f))) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("अष्टकूट मिलान परिणाम", color = Color(0xFFF2C14E), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("कुल प्राप्तांक: ${String.format(java.util.Locale.ROOT, "%.1f", mr.totalScore)} / 36", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4FD1B5))
                    Text(mr.summary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFFFF4DC))

                    androidx.compose.material3.HorizontalDivider(color = Color(0xFFF2C14E).copy(alpha = 0.3f))

                    mr.koots.forEach { k ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text("${k.nameHi} (${k.name})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(k.description, fontSize = 12.sp, color = Color(0xFFD8CFEA))
                            }
                            Text("${String.format(java.util.Locale.ROOT, "%.1f", k.obtained)} / ${k.max}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFF2C14E))
                        }
                    }
                }
            }
        }
    }
}
