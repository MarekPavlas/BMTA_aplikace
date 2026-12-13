package com.example.app

import com.example.app.ui.common.Format
import com.example.app.ui.common.PeriodFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class FormatTest {

    @Test
    fun duration_isFormattedInHoursAndMinutes() {
        assertEquals("45 min", Format.duration(45))
        assertEquals("1 h", Format.duration(60))
        assertEquals("1 h 25 min", Format.duration(85))
    }

    @Test
    fun workoutCount_usesCzechPlural() {
        assertEquals("1 trénink", Format.workoutCount(1))
        assertEquals("3 tréninky", Format.workoutCount(3))
        assertEquals("5 tréninků", Format.workoutCount(5))
        assertEquals("0 tréninků", Format.workoutCount(0))
    }

    @Test
    fun pace_isMinutesPerKilometre() {
        assertEquals("6:00 min/km", Format.pace(30, 5.0))
        assertEquals("5:30 min/km", Format.pace(55, 10.0))
        assertNull(Format.pace(30, 0.0))
    }

    @Test
    fun parseDecimal_acceptsCommaAndDot() {
        assertEquals(5.2, Format.parseDecimal("5,2")!!, 0.0001)
        assertEquals(5.2, Format.parseDecimal(" 5.2 ")!!, 0.0001)
        assertNull(Format.parseDecimal("abc"))
    }

    @Test
    fun weekRange_startsOnMonday() {
        // 6. 12. 2026 je neděle → týden 30. 11. – 6. 12.
        val range = PeriodFilter.WEEK.range(LocalDate.of(2026, 12, 6))
        assertEquals(LocalDate.of(2026, 11, 30).toEpochDay(), range.from)
        assertEquals(LocalDate.of(2026, 12, 6).toEpochDay(), range.to)
    }
}
