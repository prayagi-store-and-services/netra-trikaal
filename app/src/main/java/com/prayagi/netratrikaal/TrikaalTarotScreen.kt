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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prayagi.trikaal.TarotCard
import com.prayagi.trikaal.TarotDeck
import java.time.LocalDate

/**
 * Daily Tarot Card Reading feature with card interpretation and daily insight.
 */
@Composable
fun TrikaalTarotScreen() {
    var card by remember { mutableStateOf(TarotDeck.dailyCard(LocalDate.now())) }
    var shuffled by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("दैनिक टैरो कार्ड (Daily Tarot)", Modifier.background(Color(0xFF7C3AED), RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 8.dp),
            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
        Text("आज का टैरो संदेश", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFF4DC))
        Text("प्रत्येक दिन के लिए एक विशेष टैरो कार्ड और उसकी व्याख्या।", fontSize = 13.sp, color = Color(0xFFD8CFEA))

        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Palette.night2, contentColor = Color(0xFFFFF4DC)),
            border = BorderStroke(1.dp, Color(0xFFF2C14E).copy(alpha = 0.6f))) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("✦ ${card.arcana} ✦", color = Color(0xFFF2C14E), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text(card.nameHi, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFF4DC))
                Text("मुख्य शब्द (Keyword): ${card.keywordHi} (${card.keyword})", fontSize = 15.sp, color = Color(0xFF5BB8F0), fontWeight = FontWeight.SemiBold)

                androidx.compose.material3.HorizontalDivider(color = Color(0xFFF2C14E).copy(alpha = 0.3f))

                Text("आज का संदेश (Insight):", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF4FD1B5))
                Text(card.uprightHi, fontSize = 16.sp, lineHeight = 24.sp)
                Text(card.upright, fontSize = 14.sp, color = Color(0xFFD8CFEA), lineHeight = 20.sp)
            }
        }

        Button(onClick = {
            card = TarotDeck.cards.random()
            shuffled = true
        }, modifier = Modifier.fillMaxWidth()) {
            Text("दूसरा कार्ड निकालें (Draw Another Card)")
        }

        if (shuffled) {
            Text("यह कार्ड आपके वर्तमान प्रश्न या ध्यान के लिए निकाला गया है।", fontSize = 12.sp, color = Color(0xFFD8CFEA))
        }
    }
}
