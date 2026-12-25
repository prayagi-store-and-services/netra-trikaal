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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayagi.trikaal.NumerologyEngine
import java.time.LocalDate

/**
 * Numerology calculation module based on date of birth and full name (Life Path and Destiny numbers).
 */
@Composable
fun TrikaalNumerologyScreen() {
    var fullName by remember { mutableStateOf("Deepak Prayagi") }
    var dobStr by remember { mutableStateOf("1990-05-15") }
    var resultLifePath by remember { mutableStateOf<Int?>(null) }
    var resultDestiny by remember { mutableStateOf<Int?>(null) }
    var errorMsg by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("अंक ज्योतिष (Numerology)", Modifier.background(Color(0xFF7C3AED), RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 8.dp),
            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
        Text("मूलांक, भाग्यांक और नाम्यांक", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFF4DC))
        Text("जन्म तिथि और पूरे नाम से अपने जीवन पथ और भाग्य अंकों की गणना करें।", fontSize = 13.sp, color = Color(0xFFD8CFEA))

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("पूरा नाम (Full Name)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = dobStr,
            onValueChange = { dobStr = it },
            label = { Text("जन्म तिथि (YYYY-MM-DD)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = {
            try {
                val dob = LocalDate.parse(dobStr.trim())
                resultLifePath = NumerologyEngine.calculateLifePath(dob)
                resultDestiny = NumerologyEngine.calculateDestiny(fullName.trim())
                errorMsg = ""
            } catch (e: Exception) {
                errorMsg = "अमान्य तिथि प्रारूप। कृपया YYYY-MM-DD format में भरें।"
                resultLifePath = null
                resultDestiny = null
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Text("अंक गणना करें (Calculate Numerology)")
        }

        if (errorMsg.isNotBlank()) {
            Text(errorMsg, color = Color(0xFFE879A6), fontSize = 13.sp)
        }

        if (resultLifePath != null && resultDestiny != null) {
            val lp = resultLifePath!!
            val des = resultDestiny!!

            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Palette.night2, contentColor = Color(0xFFFFF4DC)),
                border = BorderStroke(1.dp, Color(0xFFF2C14E).copy(alpha = 0.5f))) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("अंक ज्योतिष परिणाम", color = Color(0xFFF2C14E), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    
                    Text("जीवन पथ अंक (Life Path Number): $lp", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5BB8F0))
                    Text(NumerologyEngine.lifePathMeaning(lp), fontSize = 14.sp, color = Color(0xFFFFF4DC))

                    androidx.compose.material3.HorizontalDivider(color = Color(0xFFF2C14E).copy(alpha = 0.3f))

                    Text("नाम भाग्य अंक (Destiny Number): $des", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4FD1B5))
                    Text(NumerologyEngine.destinyMeaning(des), fontSize = 14.sp, color = Color(0xFFFFF4DC))
                }
            }
        }
    }
}
