package com.prayagi.trikaal

data class GemstoneRecommendation(val graha: Graha, val gemstoneName: String, val gemstoneNameHi: String, val metal: String, val finger: String, val reason: String)

object GemstoneEngine {
    fun recommend(chart: Chart): List<GemstoneRecommendation> {
        val list = ArrayList<GemstoneRecommendation>()
        val lagnaRashi = chart.lagnaRashi
        val lagnaLord = SIGN_LORDS[lagnaRashi]
        
        val lagnaGraha = lagnaLord
        list += GemstoneRecommendation(
            lagnaGraha,
            gemstoneFor(lagnaGraha).first,
            gemstoneFor(lagnaGraha).second,
            metalFor(lagnaGraha),
            fingerFor(lagnaGraha),
            "As your Lagna lord is ${lagnaGraha.label}, wearing its gemstone strengthens overall vitality, health, and life path."
        )

        val house5Rashi = (lagnaRashi + 4) % 12
        val lord5 = SIGN_LORDS[house5Rashi]
        if (lord5 != lagnaGraha) {
            list += GemstoneRecommendation(
                lord5, gemstoneFor(lord5).first, gemstoneFor(lord5).second, metalFor(lord5), fingerFor(lord5),
                "As 5th house (intelligence, creativity, fortune) lord, ${lord5.label} brings auspiciousness and mental clarity."
            )
        }

        val house9Rashi = (lagnaRashi + 8) % 12
        val lord9 = SIGN_LORDS[house9Rashi]
        if (lord9 != lagnaGraha && lord9 != lord5) {
            list += GemstoneRecommendation(
                lord9, gemstoneFor(lord9).first, gemstoneFor(lord9).second, metalFor(lord9), fingerFor(lord9),
                "As 9th house ( fortune, higher learning) lord, ${lord9.label} enhances fortune and spiritual growth."
            )
        }

        return list
    }

    private fun gemstoneFor(g: Graha): Pair<String, String> = when(g) {
        Graha.SUN -> "Ruby (माणिक्य)" to "माणिक्य"
        Graha.MOON -> "Pearl (मोती)" to "मोती"
        Graha.MARS -> "Red Coral (मूंगा)" to "मूंगा"
        Graha.MERCURY -> "Emerald (पन्ना)" to "पन्ना"
        Graha.JUPITER -> "Yellow Sapphire (पुखराज)" to "पुखराज"
        Graha.VENUS -> "Diamond / White Sapphire (हीरा)" to "हीरा"
        Graha.SATURN -> "Blue Sapphire (नीलम)" to "नीलम"
        Graha.RAHU -> "Hessonite (गोमेद)" to "गोमेद"
        Graha.KETU -> "Cat's Eye (लहसुनिया)" to "लहसुनिया"
    }

    private fun metalFor(g: Graha): String = when(g) {
        Graha.SUN, Graha.JUPITER, Graha.MARS -> "Gold / Copper (स्वर्ण / तांबा)"
        Graha.MOON, Graha.VENUS -> "Silver / Platinum (चांदी / प्लेटिनम)"
        Graha.MERCURY, Graha.SATURN -> "Silver / Panchdhatu (चांदी / पंचधातु)"
        else -> "Silver (चांदी)"
    }

    private fun fingerFor(g: Graha): String = when(g) {
        Graha.SUN -> "Ring finger (अनामिका)"
        Graha.MOON, Graha.JUPITER -> "Index finger (तर्जनी)"
        Graha.MARS -> "Ring finger (अनामिका)"
        Graha.MERCURY -> "Little finger (कनिष्ठिका)"
        Graha.VENUS -> "Middle or Ring finger (मध्यमा या अनामिका)"
        Graha.SATURN -> "Middle finger (मध्यमा)"
        else -> "Middle finger (मध्यमा)"
    }
}
