package com.prayagi.netratrikaal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
 * Gemstone recommendation module based on the user's birth chart (Lagna lord, 5th and 9th lords).
 */
@Composable
fun TrikaalGemstoneScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var recommendations by remember { mutableStateOf<List<GemstoneRecommendation>?>(null) }
    var lagnaName by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("जन्म कुंडली के आधार पर रत्न सुझाव देखने के लिए गणना करें।") }
    var busy by remember { mutableStateOf(false) }

    fun loadRecommendations(profile: TrikaalProfile) {
        scope.launch {
            busy = true
            status = "Calculating chart & gemstone recommendations..."
            val result = withContext(Dispatchers.Default) {
                try {
                    val b = BirthInput(profile.name, LocalDate.parse(profile.date), profile.time.takeIf { it.isNotBlank() }?.let(LocalTime::parse), profile.zone.takeIf { it.isNotBlank() }, profile.latitude.toDoubleOrNull(), profile.longitude.toDoubleOrNull(), profile.place, profile.offset.takeIf { it.isNotBlank() }?.let(ZoneOffset::of))
                    val chart = (AstroCore.computeChart(b) as? Computation.Available)?.value ?: return@withContext null
                    lagnaName = SIGN_NAMES[chart.lagnaRashi]
                    GemstoneEngine.recommend(chart)
                } catch (e: Exception) {
                    null
                }
            }
            if (result != null) {
                recommendations = result
                status = "सफल गणना।"
            } else {
                status = "कुंडली विवरण अधूरा या अमान्य है। कुंडली टैब में सही विवरण भरें।"
            }
            busy = false
        }
    }

    LaunchedEffect(Unit) {
        TrikaalProfiles.defaultProfile(context)?.let { p ->
            loadRecommendations(p)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("रत्न सुझाव (Gemstone Recommendations)", Modifier.background(Color(0xFF7C3AED), RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 8.dp),
            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
        Text("आपकी कुंडली के अनुसार अनुकूल रत्न", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFF4DC))
        Text("लगन और शुभ ग्रहों (लग्न, पंचम और नवमेश) के आधार पर रत्न।", fontSize = 13.sp, color = Color(0xFFD8CFEA))

        Button(enabled = !busy, onClick = {
            scope.launch {
                val p = TrikaalProfiles.defaultProfile(context)
                if (p != null) {
                    loadRecommendations(p)
                } else {
                    status = "कोई डिफ़ॉल्ट प्रोफ़ाइल नहीं मिली। कृपया कुंडली टैब में प्रोफ़ाइल सेव करें।"
                }
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text(if (busy) "गणना हो रही है..." else "डिफ़ॉल्ट प्रोफ़ाइल से रत्न सुझाव देखें")
        }

        if (recommendations == null) {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Palette.night2)) {
                Text(status, Modifier.padding(16.dp), color = Color(0xFFFFF4DC), fontSize = 14.sp)
            }
        } else {
            if (lagnaName.isNotBlank()) {
                Text("आपका लग्न (Lagna): $lagnaName", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFF2C14E))
            }
            recommendations?.forEach { rec ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Palette.night2, contentColor = Color(0xFFFFF4DC)),
                    border = BorderStroke(1.dp, Color(0xFFF2C14E).copy(alpha = 0.5f))) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${rec.gemstoneName} (${rec.graha.label})", color = Color(0xFFF2C14E), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("धातु (Metal): ${rec.metal}", fontSize = 14.sp)
                        Text("धारण करने की उंगली (Finger): ${rec.finger}", fontSize = 14.sp)
                        Text(rec.reason, fontSize = 13.sp, color = Color(0xFFD8CFEA))
                    }
                }
            }
            Text("नोट: रत्न धारण करने से पहले योग्य ज्योतिषीय परामर्श अवश्य लें। यह गणना वैदिक सिद्धांतों पर आधारित है।", fontSize = 12.sp, color = Color(0xFFD8CFEA))
        }
    }
}
