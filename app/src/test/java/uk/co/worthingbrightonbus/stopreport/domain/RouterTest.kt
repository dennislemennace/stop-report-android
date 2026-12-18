package uk.co.worthingbrightonbus.stopreport.domain

import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The shared cases WBB curates (test_vectors.json), which the web version passes too. */
class RouterTest {
    @Serializable private data class Case(val id: String, val area: String, val stop: Stop, val problems: List<Problem>, val expected: List<Email>)
    @Serializable private data class Vectors(val cases: List<Case>)

    private val assets = File("src/main/assets/stop_report")
    private val router = routerFrom(
        File(assets, "contacts.json").readText(),
        File(assets, "responsibility.json").readText(),
        File(assets, "elements.json").readText(),
        File(assets, "templates.json").readText(),
    )
    private val vectors = json.decodeFromString<Vectors>(File("src/test/resources/stop_report/test_vectors.json").readText())

    @Test
    fun everySharedCaseIsRoutedAsWbbExpects() {
        assertTrue(vectors.cases.isNotEmpty())
        for (case in vectors.cases) {
            assertEquals(case.id, case.expected, router.route(case.area, case.stop, case.problems))
        }
    }

    @Test
    fun aDistrictWithNoShelterContactYetIsSaidSoNotGuessed() {
        val crawley = vectors.cases.first().stop.copy(district = "Crawley")
        val error = assertThrows(NotCovered::class.java) {
            router.route("West Sussex", crawley, listOf(Problem("shelter", "Dirty")))
        }
        assertEquals("Stop Report does not cover shelters in Crawley yet", error.message)
    }

    @Test
    fun anAreaNotCuratedYetIsSaidSo() {
        assertThrows(NotCovered::class.java) {
            router.route("East Sussex", vectors.cases.first().stop, listOf(Problem("pole", "Leaning")))
        }
    }

    @Test
    fun theSubjectNamesThePartsNeverTheReportersWords() {
        assertEquals("shelter", Router.partsSummary(listOf("shelter")))
        assertEquals("shelter and seat", Router.partsSummary(listOf("shelter", "seat")))
        assertEquals("pole, sign and timetable", Router.partsSummary(listOf("pole", "sign", "timetable")))
        assertEquals("4 problems", Router.partsSummary(listOf("a", "b", "c", "d")))
    }
}
