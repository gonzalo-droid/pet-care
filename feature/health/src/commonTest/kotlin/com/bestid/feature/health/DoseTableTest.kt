package com.bestid.feature.health

import com.bestid.core.designsystem.component.DoseMark.FUTURE
import com.bestid.core.designsystem.component.DoseMark.GIVEN
import com.bestid.core.designsystem.component.DoseMark.NEXT
import com.bestid.core.designsystem.component.DoseMark.UNMARKED
import com.bestid.core.domain.schedule.MedicationSchedule
import com.bestid.core.model.DoseLog
import com.bestid.core.model.Medication
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant

class DoseTableTest {
    private val today = LocalDate(2026, 11, 13)
    private val at = Instant.fromEpochSeconds(0)

    private fun table(everyHours: Int, start: LocalDateTime, end: LocalDate?, given: List<Int> = emptyList(), size: Int = 10) =
        MedicationSchedule.treatment(
            Medication("m", "p", "Gotas", null, everyHours, start, end, true, at, at, null),
            given.map { DoseLog("m", it, at, at, null) },
            LocalDateTime(today, LocalTime(9, 0)),
        ).table(today, size)

    @Test
    fun marksGivenSkippedNextAndFutureDoses() {
        val table = assertNotNull(table(12, LocalDateTime(2026, 11, 12, 8, 0), LocalDate(2026, 11, 14), given = listOf(0, 2)))
        assertEquals(listOf(LocalTime(8, 0), LocalTime(20, 0)), table.hours)
        assertEquals(listOf(listOf(GIVEN, UNMARKED), listOf(GIVEN, NEXT), listOf(FUTURE, FUTURE)), table.days.map { it.marks })
    }

    /** Empieza de noche: el primer día no tiene la dosis de la mañana. */
    @Test
    fun aDayWithoutThatDoseLeavesABlank() {
        val table = assertNotNull(table(12, LocalDateTime(2026, 11, 13, 20, 0), LocalDate(2026, 11, 14)))
        assertEquals(listOf(null, NEXT), table.days.first().marks)
    }

    /** Sin fecha de fin, los días que se ven tienen a hoy en el medio y nunca empiezan antes del tratamiento. */
    @Test
    fun longTreatmentsShowAWindowAroundToday() {
        val long = assertNotNull(table(24, LocalDateTime(2026, 1, 1, 8, 0), end = null))
        assertEquals(LocalDate(2026, 11, 8), long.days.first().date)
        assertEquals(10, long.days.size)
        val recent = assertNotNull(table(24, LocalDateTime(2026, 11, 12, 8, 0), end = null))
        assertEquals(LocalDate(2026, 11, 12), recent.days.first().date)
    }

    /** Cada 10 horas la hora cambia de un día a otro: se ven las marcas, sin rótulo de hora. */
    @Test
    fun hoursThatChangeEveryDayHaveNoLabels() {
        val table = assertNotNull(table(10, LocalDateTime(2026, 11, 12, 8, 0), LocalDate(2026, 11, 14)))
        assertEquals(emptyList(), table.hours)
        assertEquals(1, table.days.map { it.marks.size }.distinct().size)
    }

    @Test
    fun tooManyDosesPerDayHaveNoTable() = assertNull(table(1, LocalDateTime(2026, 11, 12, 8, 0), end = null))
}
