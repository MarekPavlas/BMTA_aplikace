package com.example.app

import com.example.app.ui.edit.WorkoutForm
import com.example.app.ui.edit.validateWorkoutForm
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WorkoutFormValidationTest {

    private val today = LocalDate.of(2026, 12, 6)
    private val validForm = WorkoutForm(
        sportId = 1L,
        date = today,
        duration = "45",
        distance = "8,5",
        calories = "500",
        note = "Test"
    )

    @Test
    fun validForm_hasNoErrors() {
        assertFalse(validateWorkoutForm(validForm, tracksDistance = true, today = today).hasErrors)
    }

    @Test
    fun missingSport_isError() {
        val errors = validateWorkoutForm(validForm.copy(sportId = null), true, today)
        assertNotNull(errors.sport)
    }

    @Test
    fun invalidDuration_isError() {
        assertNotNull(validateWorkoutForm(validForm.copy(duration = ""), true, today).duration)
        assertNotNull(validateWorkoutForm(validForm.copy(duration = "0"), true, today).duration)
        assertNotNull(validateWorkoutForm(validForm.copy(duration = "abc"), true, today).duration)
        assertNotNull(validateWorkoutForm(validForm.copy(duration = "2000"), true, today).duration)
    }

    @Test
    fun distance_isIgnoredForSportsWithoutDistance() {
        val errors = validateWorkoutForm(validForm.copy(distance = "nesmysl"), tracksDistance = false, today = today)
        assertNull(errors.distance)
    }

    @Test
    fun invalidDistance_isError() {
        val errors = validateWorkoutForm(validForm.copy(distance = "nesmysl"), tracksDistance = true, today = today)
        assertTrue(errors.hasErrors)
        assertNotNull(errors.distance)
    }

    @Test
    fun futureDate_isError() {
        val errors = validateWorkoutForm(validForm.copy(date = today.plusDays(1)), true, today)
        assertNotNull(errors.date)
    }

    @Test
    fun emptyOptionalFields_areValid() {
        val errors = validateWorkoutForm(validForm.copy(distance = "", calories = ""), true, today)
        assertFalse(errors.hasErrors)
    }
}
