package app.attendwise.notify

import app.attendwise.domain.attendance.AttendanceCounts
import app.attendwise.domain.attendance.AttendanceMath
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CourseAlertTest {
    @Test
    fun `recovery copy uses the real course fraction and reachable future classes`() {
        val counts = AttendanceCounts(attended = 10, missed = 4, remaining = 2)
        val stats = AttendanceMath.stats(counts, 75)
        val text = Copy.courseAlert("EE 203", stats, "plain")
        assertTrue(text.contains("10/14"))
        assertTrue(text.contains("next 2"))
        val pastOnly = AttendanceMath.stats(counts.copy(unmarkedPast = 2), 75)
        assertFalse(Copy.courseAlert("EE 203", pastOnly, "plain").contains("next 2"))
    }
}
