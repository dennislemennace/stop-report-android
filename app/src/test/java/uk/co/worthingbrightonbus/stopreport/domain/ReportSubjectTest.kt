package uk.co.worthingbrightonbus.stopreport.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ReportSubjectTest {
    @Test
    fun subjectNamesTheProblemTheStopItsCodeAndThePlace() {
        assertEquals(
            "Bus stop report: broken shelter glass at High Street (4400AD0204), Shoreham-by-Sea",
            reportSubject("broken shelter glass", "High Street", "4400AD0204", "Shoreham-by-Sea"),
        )
    }
}
