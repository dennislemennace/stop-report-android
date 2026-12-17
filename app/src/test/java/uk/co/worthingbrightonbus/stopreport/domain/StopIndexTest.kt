package uk.co.worthingbrightonbus.stopreport.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Finding the stop (S2.1) against the stop lists WBB publishes, bundled in assets. */
class StopIndexTest {
    private val index = StopIndex.from(listOf("440", "149", "140").map {
        File("src/main/assets/stop_report/stops/$it.json").readText()
    })

    @Test
    fun everySussexAreaIsLoaded() {
        val byArea = index.records.groupingBy { it.area }.eachCount()
        assertTrue(byArea.toString(), byArea.getValue("West Sussex") > 4000 && byArea.getValue("Brighton & Hove") > 1000 &&
            byArea.getValue("East Sussex") > 2500)
    }

    @Test
    fun theNearestStopsToShorehamHighStreetAreTheTwoHighStreetStops() {
        val near = index.nearest(50.8323, -0.2776, limit = 2)
        assertEquals(setOf("4400AD0203", "4400AD0204"), near.map { it.record.stop.atco }.toSet())
        assertTrue(near.all { it.metres < 50 })
        val east = near.first { it.record.stop.atco == "4400AD0204" }.record
        assertEquals("east", east.stop.bearing)
        assertEquals("Adur", east.stop.district)
        assertTrue("700" in east.routes && "Stagecoach South" in east.operators)
    }

    @Test
    fun nothingNearbyOffTheCoastIsAnEmptyListNotAFarStop() {
        assertTrue(index.nearest(50.5, -0.3).isEmpty())
    }

    @Test
    fun searchMatchesEveryWordInAnyOrderAndTheStopCode() {
        val found = index.search("shoreham high street")
        assertTrue(found.any { it.stop.atco == "4400AD0204" })
        assertEquals("4400AD0204", index.search("wsxadpaj").single().stop.atco)
        assertTrue(index.search("   ").isEmpty())
    }

    @Test
    fun distancesAndBearingsAreRight() {
        assertEquals(111_195.0, StopIndex.metres(50.0, 0.0, 51.0, 0.0).toDouble(), 50.0)
        assertEquals("north-west", bearingWords("nw"))
        assertEquals("", bearingWords(""))
    }
}
