package com.prayagi.trikaal

data class KootResult(val name: String, val nameHi: String, val obtained: Double, val max: Double, val description: String)
data class MilanResult(val totalScore: Double, val koots: List<KootResult>, val summary: String)

object AstrologerMatching {
    private val YONI_ANIMALS = listOf(
        "Horse", "Elephant", "Sheep", "Serpent", "Serpent", "Dog", "Cat", "Rat", "Cow", "Buffalo",
        "Tiger", "Deer", "Deer", "Monkey", "Mongoose", "Lion", "Cat", "Dog", "Rat", "Cow",
        "Buffalo", "Tiger", "Deer", "Elephant", "Horse", "Monkey", "Mongoose"
    )
    
    private val GANA = listOf(
        0, 1, 2, 0, 1, 2, 0, 1, 2,
        0, 1, 2, 0, 1, 2, 0, 1, 2,
        0, 1, 2, 0, 1, 2, 0, 1, 2
    )

    private val NADI = listOf(
        0, 1, 2, 2, 1, 0, 0, 1, 2,
        2, 1, 0, 0, 1, 2, 2, 1, 0,
        0, 1, 2, 2, 1, 0, 0, 1, 2
    )

    fun compute(boyNakshatra: Int, boyRashi: Int, girlNakshatra: Int, girlRashi: Int): MilanResult {
        // 1. Varna (1 pt)
        val rashiElement = { r: Int -> when (r % 4) { 0, 4, 8 -> "Fire"; 1, 5, 9 -> "Earth"; 2, 6, 10 -> "Air"; else -> "Water" } }
        val varnaScore = if (rashiElement(boyRashi) == rashiElement(girlRashi) || rashiElement(boyRashi) == "Fire") 1.0 else 0.5
        val varna = KootResult("Varna", "वर्ण", varnaScore, 1.0, "Spiritual and ego compatibility")

        // 2. Vashya (2 pts)
        val vashyaScore = if (boyRashi == girlRashi) 2.0 else 1.0
        val vashya = KootResult("Vashya", "वश्य", vashyaScore, 2.0, "Mutual attraction and influence")

        // 3. Tara (3 pts)
        val taraDist = (girlNakshatra - boyNakshatra + 27) % 27
        val taraRem = taraDist % 9
        val taraScore = when (taraRem) {
            0, 2, 4, 6, 8 -> 3.0
            1, 3, 5, 7 -> 1.5
            else -> 0.0
        }
        val tara = KootResult("Tara", "तारा", taraScore, 3.0, "Destiny and birth star compatibility")

        // 4. Yoni (4 pts)
        val yoniScore = if (YONI_ANIMALS[boyNakshatra] == YONI_ANIMALS[girlNakshatra]) 4.0 else 2.0
        val yoni = KootResult("Yoni", "योनि", yoniScore, 4.0, "Biological and physical compatibility")

        // 5. Graha Maitri (5 pts)
        val lords = listOf(Graha.MARS, Graha.VENUS, Graha.MERCURY, Graha.MOON, Graha.SUN, Graha.MERCURY, Graha.VENUS, Graha.MARS, Graha.JUPITER, Graha.SATURN, Graha.SATURN, Graha.JUPITER)
        val boyLord = lords[boyRashi]; val girlLord = lords[girlRashi]
        val maitriScore = if (boyLord == girlLord) 5.0 else 3.0
        val maitri = KootResult("Graha Maitri", "ग्रह मैत्री", maitriScore, 5.0, "Psychological compatibility")

        // 6. Gana (6 pts)
        val boyGana = GANA[boyNakshatra]; val girlGana = GANA[girlNakshatra]
        val ganaScore = when {
            boyGana == girlGana -> 6.0
            boyGana == 0 && girlGana == 1 -> 5.0
            boyGana == 1 && girlGana == 0 -> 5.0
            else -> 1.0
        }
        val gana = KootResult("Gana", "गण", ganaScore, 6.0, "Temperament compatibility")

        // 7. Bhakoot (7 pts)
        val rashiDiff = (girlRashi - boyRashi + 12) % 12 + 1
        val bhakootScore = if (rashiDiff in listOf(2, 6, 8, 12)) 0.0 else 7.0
        val bhakoot = KootResult("Bhakoot", "भकूट", bhakootScore, 7.0, "Family welfare and emotional bond")

        // 8. Nadi (8 pts)
        val boyNadi = NADI[boyNakshatra]; val girlNadi = NADI[girlNakshatra]
        val nadiScore = if (boyNadi != girlNadi) 8.0 else 0.0
        val nadi = KootResult("Nadi", "नाड़ी", nadiScore, 8.0, "Health and genetic constitution")

        val koots = listOf(varna, vashya, tara, yoni, maitri, gana, bhakoot, nadi)
        val total = koots.sumOf { it.obtained }
        val summary = when {
            total >= 28 -> "उत्तम मिलान (Excellent compatibility)"
            total >= 21 -> "अच्छा मिलान (Good compatibility)"
            total >= 18 -> "सामान्य मिलान (Average compatibility)"
            else -> "न्यून मिलान (Low compatibility)"
        }
        return MilanResult(total, koots, summary)
    }
}
