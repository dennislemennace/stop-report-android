package uk.co.worthingbrightonbus.stopreport.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import uk.co.worthingbrightonbus.stopreport.ui.FindStopText.Distance

class FindStopTextTest {
    @Test
    fun aRoughLocationIsRoundedAndAGoodOneIsNotMentioned() {
        assertNull(FindStopText.roughLocationMetres(null))
        assertNull("50 m is good enough to pick the stop", FindStopText.roughLocationMetres(50f))
        assertEquals(120, FindStopText.roughLocationMetres(123f))
    }

    @Test
    fun distancesReadAsAPersonWouldSayThem() {
        assertEquals(Distance.Metres(10), FindStopText.distance(3))
        assertEquals(Distance.Metres(80), FindStopText.distance(84))
        assertEquals(Distance.Kilometres(1.2), FindStopText.distance(1234))
    }

    @Test
    fun aBusyStopShowsItsFirstRoutesAndHowManyMore() {
        assertEquals("2, 700" to 0, FindStopText.routes(listOf("2", "700")))
        val many = (1..11).map(Int::toString)
        assertEquals("1, 2, 3, 4, 5, 6, 7, 8" to 3, FindStopText.routes(many))
    }

    @Test
    fun everyStopShowsACodeToTellTwinStopsApart() {
        // Two stops in Hollington share name, indicator, street, heading and route.
        assertEquals("hstgpwma", FindStopText.code("hstgpwma", "1400HA10018"))
        assertEquals("1400HA10019", FindStopText.code("", "1400HA10019"))
    }
}
