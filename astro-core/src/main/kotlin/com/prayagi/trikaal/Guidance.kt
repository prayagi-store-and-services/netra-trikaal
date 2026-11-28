package com.prayagi.trikaal

import java.time.DayOfWeek
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** One guidance section. [textHi] is null when its panchang basis is missing: show [UNAVAILABLE_HI]. */
data class GuidanceItem(val key: String, val titleHi: String, val textHi: String?, val rule: String) {
    val shown: String get() = textHi ?: UNAVAILABLE_HI
}
const val UNAVAILABLE_HI = "उपलब्ध नहीं"

private data class VaraRow(val nameHi: String, val lord: Graha, val colourHi: String, val ank: Int,
    val deityHi: String, val mantra: String, val sevanHi: String)

/**
 * Shubh Rang, Shubh Ank, Aaj ka Mantra, Aaj ka Sevan, Aaj ka Bachav.
 * Every item is a fixed table lookup or a calculation from the day's panchang (vara, tithi, Rahu Kaal) and, when a
 * birth chart exists, the person's own Moon sign and Tarabala. No AI, no random choice: same inputs give the same text.
 * A section whose basis is missing is left as "उपलब्ध नहीं". Nothing here is medical advice; almonds are never suggested.
 */
object Guidance {
    private val HM = DateTimeFormatter.ofPattern("HH:mm")
    private val VARA = mapOf(
        DayOfWeek.SUNDAY to VaraRow("रविवार", Graha.SUN, "लाल या केसरिया", 1, "सूर्य देव", "ॐ घृणि सूर्याय नमः", "गुड़ और गेहूँ की रोटी"),
        DayOfWeek.MONDAY to VaraRow("सोमवार", Graha.MOON, "सफ़ेद", 2, "चंद्र देव और शिव जी", "ॐ सोमाय नमः", "दूध, चावल की खीर"),
        DayOfWeek.TUESDAY to VaraRow("मंगलवार", Graha.MARS, "लाल", 9, "हनुमान जी और मंगल देव", "ॐ अं अंगारकाय नमः", "गुड़ और लाल मसूर की दाल"),
        DayOfWeek.WEDNESDAY to VaraRow("बुधवार", Graha.MERCURY, "हरा", 5, "बुध देव और गणेश जी", "ॐ बुं बुधाय नमः", "हरी मूँग की दाल और हरी सब्ज़ियाँ"),
        DayOfWeek.THURSDAY to VaraRow("गुरुवार", Graha.JUPITER, "पीला", 3, "बृहस्पति देव और विष्णु जी", "ॐ बृं बृहस्पतये नमः", "चने की दाल, केला और हल्दी वाला दूध"),
        DayOfWeek.FRIDAY to VaraRow("शुक्रवार", Graha.VENUS, "सफ़ेद या गुलाबी", 6, "शुक्र देव और माँ लक्ष्मी", "ॐ शुं शुक्राय नमः", "दही और मिश्री"),
        DayOfWeek.SATURDAY to VaraRow("शनिवार", Graha.SATURN, "नीला या काला", 8, "शनि देव", "ॐ शं शनैश्चराय नमः", "तिल और उड़द की दाल"))
    /** Classical planet numbers (Chaldean/Vedic numerology table). */
    private val GRAHA_ANK = mapOf(Graha.SUN to 1, Graha.MOON to 2, Graha.JUPITER to 3, Graha.MERCURY to 5,
        Graha.VENUS to 6, Graha.SATURN to 8, Graha.MARS to 9)
    private fun tithiInPaksha(n: Int) = (n - 1) % 15 + 1
    /** Tara numbers 3 (Vipat), 5 (Pratyari), 7 (Vadha) are the three cautionary taras. */
    fun taraCareful(t: Int) = t in setOf(3, 5, 7)

    fun compute(day: VedicDay?, tithiNumber: Int?, tara: Int?, moonRashi: Int?, zone: ZoneId,
        moonNakshatra: Int? = null, houseFromMoon: Map<Graha, Int>? = null): List<GuidanceItem> {
        val core = computeCore(day, tithiNumber, tara, moonRashi, zone)
        val byKey = core.associateBy { it.key }
        val vara = day?.let { VARA[it.weekday] }
        val extra = extras(day, vara, tithiNumber, moonNakshatra, houseFromMoon, zone)
        return listOf(extra.getValue("lead"), extra.getValue("yog"), extra.getValue("samay"), byKey.getValue("mantra"), byKey.getValue("sevan"),
            byKey.getValue("bachav"), byKey.getValue("rang"), byKey.getValue("ank"), extra.getValue("saraansh"), extra.getValue("upay"))
    }

    private fun computeCore(day: VedicDay?, tithiNumber: Int?, tara: Int?, moonRashi: Int?, zone: ZoneId): List<GuidanceItem> {
        val vara = day?.let { VARA[it.weekday] }
        val tp = tithiNumber?.let { tithiInPaksha(it) }
        val out = ArrayList<GuidanceItem>()

        out += GuidanceItem("rang", "शुभ रंग", vara?.let { "आज ${it.nameHi} है, इसका स्वामी ${grahaHiName(it.lord)} है। आज ${it.colourHi} रंग पहनना या साथ रखना शुभ माना गया है।" },
            "Vara lord colour (classical weekday table)")

        out += GuidanceItem("ank", "शुभ अंक", vara?.let {
            val own = moonRashi?.let { r -> SIGN_LORDS[r] }?.let { g -> GRAHA_ANK[g] }
            "आज का शुभ अंक ${it.ank} है (वार स्वामी ${grahaHiName(it.lord)})।" +
                (own?.let { o -> " आपकी चंद्र राशि के स्वामी का अंक $o है।" } ?: "") },
            "Planet number of the vara lord; Moon-sign lord number when a chart exists")

        val mantraText = vara?.let {
            when (tp) {
                4 -> "आज चतुर्थी है। गणेश जी का मंत्र: ॐ गं गणपतये नमः। श्रद्धा से जप करें, मन शांत रहेगा।"
                11 -> "आज एकादशी है। विष्णु जी का मंत्र: ॐ नमो भगवते वासुदेवाय। श्रद्धा से जप करें, मन शांत रहेगा।"
                else -> "आज ${it.nameHi} है। ${it.deityHi} का मंत्र: ${it.mantra}। श्रद्धा से जप करें, मन शांत रहेगा।"
            }
        }
        out += GuidanceItem("mantra", "आज का मंत्र", mantraText, "Tithi (Chaturthi, Ekadashi) else vara deity mantra")

        val sevanText = vara?.let {
            "आज ${it.nameHi} के अनुसार ${it.sevanHi} का सेवन शुभ माना गया है। हल्का, ताज़ा और घर का बना भोजन लें और पानी पर्याप्त पिएँ।"
        }
        out += GuidanceItem("sevan", "आज का सेवन", sevanText, "Vara-wise traditional food (classical weekday table)")

        val rahu = day?.spans?.firstOrNull { it.name == "Rahu Kaal" }
        val bachavText = rahu?.let {
            val parts = ArrayList<String>()
            parts += "राहुकाल ${HM.format(it.start.atZone(zone))} से ${HM.format(it.end.atZone(zone))} तक नया या शुभ काम शुरू न करें।"
            if (tp == 11) parts += "एकादशी पर चावल से परहेज़ करें।"
            if (tara != null && taraCareful(tara)) parts += "आपकी तारा आज सावधानी वाली है। बड़े फ़ैसले और लेन-देन आराम से, सोच-समझकर करें।"
            parts += "थोड़ी सावधानी काफ़ी है, घबराने की कोई बात नहीं।"
            parts.joinToString(" ")
        }
        out += GuidanceItem("bachav", "आज का बचाव", bachavText, "Rahu Kaal from sunrise; Ekadashi rice rule; Tarabala (3, 5, 7)")
        return out
    }


    private val GRAHA_AREA = mapOf(Graha.SUN to "काम और मान-सम्मान", Graha.MOON to "मन की शांति", Graha.MARS to "ऊर्जा और साहस",
        Graha.MERCURY to "बातचीत और व्यापार", Graha.JUPITER to "समझ और धन", Graha.VENUS to "रिश्ते और सुख", Graha.SATURN to "अनुशासन और मेहनत")
    private val GRAHA_DAAN = mapOf(Graha.SUN to "गुड़ या गेहूँ", Graha.MOON to "दूध या चावल", Graha.MARS to "लाल मसूर की दाल", Graha.MERCURY to "हरी मूँग",
        Graha.JUPITER to "चने की दाल या केला", Graha.VENUS to "दही या मिश्री", Graha.SATURN to "तिल या उड़द की दाल")
    private val GRAHA_SEVA = mapOf(Graha.SUN to "घर के बड़ों की सेवा", Graha.MOON to "माँ या माँ समान महिला की सेवा", Graha.MARS to "भाई-बंधुओं की मदद",
        Graha.MERCURY to "विद्यार्थियों की मदद", Graha.JUPITER to "गुरु या शिक्षक का आदर", Graha.VENUS to "पत्नी या घर की महिलाओं का सम्मान", Graha.SATURN to "सफ़ाई कर्मचारियों और मज़दूरों की मदद")
    private fun nak(vararg n: Int) = n.toSet()
    /** Sarvartha Siddhi: weekday with the Moon's nakshatra (classical table). */
    private val SARVARTHA = mapOf(
        DayOfWeek.SUNDAY to nak(0, 7, 11, 12, 20, 25, 18), DayOfWeek.MONDAY to nak(3, 4, 7, 16, 21),
        DayOfWeek.TUESDAY to nak(0, 2, 8, 25), DayOfWeek.WEDNESDAY to nak(2, 3, 4, 12, 16),
        DayOfWeek.THURSDAY to nak(0, 6, 7, 16, 26), DayOfWeek.FRIDAY to nak(0, 6, 16, 20, 26), DayOfWeek.SATURDAY to nak(3, 14, 21))
    /** Amrit Siddhi: one nakshatra per weekday. */
    private val AMRIT = mapOf(DayOfWeek.SUNDAY to 12, DayOfWeek.MONDAY to 4, DayOfWeek.TUESDAY to 0, DayOfWeek.WEDNESDAY to 16,
        DayOfWeek.THURSDAY to 7, DayOfWeek.FRIDAY to 26, DayOfWeek.SATURDAY to 3)
    private val NAK_HI = listOf("अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा", "पुनर्वसु", "पुष्य", "आश्लेषा", "मघा", "पूर्वाफाल्गुनी", "उत्तराफाल्गुनी", "हस्त", "चित्रा", "स्वाति", "विशाखा", "अनुराधा", "ज्येष्ठा", "मूल", "पूर्वाषाढ़ा", "उत्तराषाढ़ा", "श्रवण", "धनिष्ठा", "शतभिषा", "पूर्वाभाद्रपद", "उत्तराभाद्रपद", "रेवती")
    private val TITHI_HI = listOf("प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी", "षष्ठी", "सप्तमी", "अष्टमी", "नवमी", "दशमी", "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी")
    private fun tithiHi(n: Int) = when (n) { 15 -> "पूर्णिमा"; 30 -> "अमावस्या"; else -> TITHI_HI[(n - 1) % 15] }

    private fun extras(day: VedicDay?, vara: VaraRow?, tithiNumber: Int?, nakshatra: Int?, houses: Map<Graha, Int>?, zone: ZoneId): Map<String, GuidanceItem> {
        val out = LinkedHashMap<String, GuidanceItem>()
        val now = day?.tithis?.firstOrNull { it.number == tithiNumber }
        val leadParts = ArrayList<String>()
        if (vara != null) leadParts += "आज ${vara.nameHi} है"
        if (tithiNumber != null) {
            val paksha = if (tithiNumber <= 15) "शुक्ल" else "कृष्ण"
            leadParts += "तिथि $paksha पक्ष की ${tithiHi(tithiNumber)}" + (now?.let { " (${HM.format(it.end.atZone(zone))} तक)" } ?: "")
        }
        if (nakshatra != null) leadParts += "चंद्र नक्षत्र ${NAK_HI[nakshatra]}"
        out["lead"] = GuidanceItem("lead", "आज का पंचांग", if (vara != null && tithiNumber != null) leadParts.joinToString(", ") + "।" else null,
            "Vara, tithi with end time, Moon nakshatra from the live sky")
        val yogText = if (vara != null && nakshatra != null) {
            val wd = day!!.weekday
            val found = ArrayList<String>()
            if (AMRIT[wd] == nakshatra) found += "अमृत सिद्धि योग"
            if (nakshatra in SARVARTHA.getValue(wd)) found += "सर्वार्थ सिद्धि योग"
            if (wd == DayOfWeek.SUNDAY && nakshatra == 7) found += "रवि पुष्य योग"
            if (wd == DayOfWeek.THURSDAY && nakshatra == 7) found += "गुरु पुष्य योग"
            if (found.isEmpty()) "आज ${vara.nameHi} को ${NAK_HI[nakshatra]} नक्षत्र है। कोई विशेष वार-नक्षत्र योग इस समय नहीं बन रहा, दिन सामान्य है।"
            else "आज ${vara.nameHi} और ${NAK_HI[nakshatra]} नक्षत्र से ${found.joinToString(" और ")} बन रहा है। शुभ कामों के लिए अच्छा माना गया है। (योग चंद्र के अभी के नक्षत्र पर आधारित है।)"
        } else null
        out["yog"] = GuidanceItem("yog", "दिन का ख़ास योग", yogText, "Vara plus Moon nakshatra (Sarvartha, Amrit, Ravi/Guru Pushya tables)")
        val rahu = day?.spans?.firstOrNull { it.name == "Rahu Kaal" }
        val abhijit = day?.spans?.firstOrNull { it.name.startsWith("Abhijit") }
        out["samay"] = GuidanceItem("samay", "शुभ समय", if (rahu != null && abhijit != null)
            "अभिजित मुहूर्त ${HM.format(abhijit.start.atZone(zone))} से ${HM.format(abhijit.end.atZone(zone))} तक शुभ कामों के लिए अच्छा है। राहुकाल ${HM.format(rahu.start.atZone(zone))} से ${HM.format(rahu.end.atZone(zone))} तक नया काम न करें।" else null,
            "Abhijit Muhurat and Rahu Kaal from today's sunrise and sunset")
        var good = 0; var counted = 0
        val goodAreas = ArrayList<String>(); val careAreas = ArrayList<String>()
        if (houses != null) for ((g, hs) in Rashifal.FAVOURABLE_FROM_MOON) {
            val h = houses[g] ?: continue
            counted++
            if (h in hs) { good++; goodAreas += GRAHA_AREA.getValue(g) } else careAreas += GRAHA_AREA.getValue(g)
        }
        out["saraansh"] = GuidanceItem("saraansh", "दिन का सारांश", if (counted == 0) null else
            "आपकी चंद्र राशि से $counted में से $good ग्रह आज अनुकूल हैं। " +
                (if (goodAreas.isNotEmpty()) "अच्छा पक्ष: ${goodAreas.joinToString(", ")} में सहयोग मिलेगा। " else "") +
                (if (careAreas.isNotEmpty()) "ध्यान वाला पक्ष: ${careAreas.joinToString(", ")} में थोड़ा सोच-समझकर चलें, ज़्यादा चिंता की ज़रूरत नहीं।" else "आज किसी पक्ष में खास सावधानी की ज़रूरत नहीं।"),
            "Count of gochara results (favourable houses from natal Moon)")
        val weak = houses?.let { h -> Rashifal.FAVOURABLE_FROM_MOON.entries.firstOrNull { (g, hs) -> h[g] != null && h[g] !in hs }?.key }
        out["upay"] = GuidanceItem("upay", "उपाय", vara?.let {
            "आज ${it.nameHi} को ${grahaHiName(it.lord)} के लिए ${GRAHA_DAAN.getValue(it.lord)} का दान और ${GRAHA_SEVA.getValue(it.lord)} शुभ है।" +
                (if (weak != null && weak != it.lord) " आपके लिए आज ${grahaHiName(weak)} कमज़ोर है, इसलिए ${GRAHA_DAAN.getValue(weak)} का दान और ${GRAHA_SEVA.getValue(weak)} भी करें।" else "") +
                " यह श्रद्धा और सेवा का भाव है, किसी डर के लिए नहीं।" },
            "Vara-lord daan and seva; the first unfavourable gochara planet adds its own daan")
        return out
    }

    private fun grahaHiName(g: Graha) = when (g) {
        Graha.SUN -> "सूर्य"; Graha.MOON -> "चंद्र"; Graha.MARS -> "मंगल"; Graha.MERCURY -> "बुध"; Graha.JUPITER -> "गुरु"
        Graha.VENUS -> "शुक्र"; Graha.SATURN -> "शनि"; Graha.RAHU -> "राहु"; Graha.KETU -> "केतु"
    }
}
