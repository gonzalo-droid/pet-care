package com.bestid.feature.health

import androidx.compose.foundation.layout.size
import com.bestid.core.designsystem.component.DoseMark
import com.bestid.core.domain.schedule.Dose
import com.bestid.core.domain.schedule.MedicationSchedule
import com.bestid.core.domain.schedule.Treatment
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

/** Las dosis de una medicina para dibujarlas: los días que se ven, sus marcas y la hora de cada fila. */
internal data class DoseTable(val days: List<Day>, /** Vacía si las horas cambian de un día a otro. */ val hours: List<LocalTime>) {
    data class Day(val date: LocalDate, val marks: List<DoseMark?>)
}

/** Más dosis por día no entran en la tarjeta. */
private const val MAX_ROWS = 6

/**
 * Hasta [size] días con hoy hacia el centro; el tratamiento entero si entra. `null` si hay demasiadas
 * dosis por día. Una dosis que pasó sin marcar queda como [DoseMark.UNMARKED]: no se sabe si se dio.
 */
internal fun Treatment.table(today: LocalDate, size: Int): DoseTable? {
    val start = medication.start.date
    val total = days ?: Int.MAX_VALUE
    val first = if (total <= size) 0 else (start.daysUntil(today) - size / 2).coerceIn(0, total - size)
    val shown = minOf(size, total)
    val doses = MedicationSchedule.byDay(medication, start.plus(first, DateTimeUnit.DAY), shown)
    val sameHours = 24 % medication.everyHours == 0 || medication.everyHours % 24 == 0
    val hours = if (sameHours) doses.values.flatten().map { it.at.time }.distinct().sorted() else emptyList()
    val rows = if (sameHours) hours.size else doses.values.maxOfOrNull { it.size } ?: 0
    if (rows == 0 || rows > MAX_ROWS) return null
    fun mark(dose: Dose): DoseMark = when {
        dose.index in given -> DoseMark.GIVEN
        dose.index == next?.index -> DoseMark.NEXT
        next != null && dose.index > next!!.index -> DoseMark.FUTURE
        else -> DoseMark.UNMARKED
    }
    return DoseTable(
        days = List(shown) { offset ->
            val date = start.plus(first + offset, DateTimeUnit.DAY)
            val ofDay = doses[date].orEmpty()
            DoseTable.Day(
                date,
                if (sameHours) hours.map { hour -> ofDay.firstOrNull { it.at.time == hour }?.let(::mark) } else List(rows) { ofDay.getOrNull(it)?.let(::mark) },
            )
        },
        hours = hours,
    )
}
