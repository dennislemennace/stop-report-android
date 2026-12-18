package uk.co.worthingbrightonbus.stopreport.domain

import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The shared cases WBB curates (test_vectors.json), which the web version passes too. */
class RouterTest {
    @Serializable private data class Case(
        val id: String, val area: String, val stop: Stop, val problems: List<Problem>,
        val expected: List<Email>, val uncovered: List<String> = emptyList(),
    )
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
            val result = router.route(case.area, case.stop, case.problems)
            assertEquals(case.id, case.expected, result.emails)
            assertEquals(case.id, case.uncovered, result.uncovered)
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
    fun aBlankAddressIsNoAddress() {
        // A blank email beside a web form chose the form in Python and an empty address here.
        val blank = Contact(id = "x", name = "X", type = "district", topic = "t", email = " ",
            webForm = "https://example.org/form", sourceUrl = "https://example.org", checkedOn = "2026-12-18", verified = true)
        val area = Area("Test", listOf(Rule("pole", "county", contact = "x")))
        val r = Router(mapOf("x" to blank), mapOf("Test" to area), mapOf("pole" to Fault("pole", "The pole", "")), "{problem_summary}")
        assertEquals(Method.WEB_FORM, r.route("Test", vectors.cases.first().stop, listOf(Problem("pole"))).emails.single().method)
    }

    @Test
    fun theSubjectNamesThePartsNeverTheReportersWords() {
        assertEquals("shelter", Router.partsSummary(listOf("shelter")))
        assertEquals("shelter and seat", Router.partsSummary(listOf("shelter", "seat")))
        assertEquals("pole, sign and timetable", Router.partsSummary(listOf("pole", "sign", "timetable")))
        assertEquals("4 problems", Router.partsSummary(listOf("a", "b", "c", "d")))
    }
}
