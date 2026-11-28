package com.prayagi.trikaal
import java.time.*
import org.junit.Assert.*
import org.junit.Test
class GuidanceTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private fun day(at: String) = (Panchang.day(Instant.parse(at), PRAYAGRAJ) as Computation.Available).value
    @Test fun fiveSectionsFromPanchang() {
        val d = day("2026-11-28T03:00:00Z") // Saturday
        val g = Guidance.compute(d, 18, 4, 3, zone)
        assertEquals(listOf("lead", "yog", "samay", "mantra", "sevan", "bachav", "rang", "ank", "saraansh", "upay"), g.map { it.key })
        assertEquals(listOf("lead", "yog", "samay", "mantra", "sevan", "bachav", "rang", "ank", "saraansh", "upay"), Guidance.compute(d, 18, 4, 3, zone, 3, mapOf(Graha.SUN to 3, Graha.SATURN to 1)).map { it.key }); assertTrue(Guidance.compute(d, 18, 4, 3, zone, 3, mapOf(Graha.SUN to 3, Graha.SATURN to 1)).all { it.textHi != null })
        assertTrue(g[6].textHi!!.contains("नीला"))
        assertTrue(g[7].textHi!!.contains("8"))
        assertTrue(g[3].textHi!!.contains("ॐ शं शनैश्चराय नमः"))
        assertTrue(g[5].textHi!!.contains("राहुकाल"))
    }
    @Test fun missingBasisShowsUnavailable() {
        val g = Guidance.compute(null, null, null, null, zone)
        assertTrue(g.all { it.textHi == null && it.shown == UNAVAILABLE_HI })
    }
    @Test fun ekadashiAndCarefulTara() {
        val g = Guidance.compute(day("2026-11-28T03:00:00Z"), 11, 3, null, zone)
        assertTrue(g[3].textHi!!.contains("वासुदेवाय"))
        assertTrue(g[5].textHi!!.contains("चावल"))
        assertTrue(g[5].textHi!!.contains("तारा"))
    }
    @Test fun deterministicNoAlmondNoFear() {
        val d = day("2026-11-25T03:00:00Z")
        val a = Guidance.compute(d, 5, 2, 7, zone)
        assertEquals(a, Guidance.compute(d, 5, 2, 7, zone))
        val all = a.joinToString { it.shown } + a.joinToString { it.rule }
        assertFalse(all.contains("बादाम")); assertFalse(all.lowercase().contains("almond"))
    }
    @Test fun rashiLordNumberIsPersonal() {
        val d = day("2026-11-28T03:00:00Z")
        assertNotEquals(Guidance.compute(d, 5, 2, 0, zone)[7].textHi, Guidance.compute(d, 5, 2, 1, zone)[7].textHi)
    }
    @Test fun yogAndSaraanshAndUpay() {
        val d = day("2026-11-28T03:00:00Z") // Saturday
        val g = Guidance.compute(d, 18, 4, 3, zone, 3, mapOf(Graha.SUN to 1, Graha.SATURN to 3, Graha.MOON to 1))
        assertTrue(g[1].textHi!!.contains("सर्वार्थ सिद्धि")) // Saturday + Rohini
        assertTrue(g[1].textHi!!.contains("अमृत सिद्धि"))
        assertTrue(g[8].textHi!!.contains("ग्रह"))
        assertTrue(g[9].textHi!!.contains("तिल"))
        assertTrue(g[9].textHi!!.contains("सूर्य")) // Sun in house 1 is unfavourable
        val none = Guidance.compute(d, 18, 4, 3, zone)
        assertNull(none[8].textHi) // no gochara: unavailable
        assertNull(none[1].textHi)
    }
}
