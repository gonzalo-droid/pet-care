package com.bestid.core.domain.schedule

import com.bestid.core.model.DoseLog
import com.bestid.core.model.Medication
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.hours

/** Una dosis del tratamiento: su número (desde 0) y la hora local en que toca. */
data class Dose(val index: Int, val at: LocalDateTime)

/** Cómo va un tratamiento en este momento. */
data class Treatment(
    val medication: Medication,
    /** La dosis pendiente: la que toca ahora o la siguiente. `null` = tratamiento terminado. */
    val next: Dose?,
    /** Ya se puede marcar [next]: falta menos de medio intervalo (así un toque doble no marca dos). */
    val canGive: Boolean,
    /** Dosis dadas, por número. */
    val given: Map<Int, DoseLog>,
    /** Cuántas dosis son en total; `null` si no tiene fecha de fin. */
    val total: Int?,
    /** "Día 5 de 10": desde 1. [days] es `null` si no tiene fecha de fin. */
    val day: Int,
    val days: Int?,
) {
    val lastGiven: DoseLog? get() = given.values.maxByOrNull { it.dose }
}

/**
 * Horario de una medicina: función pura sobre la hora local. Las dosis salen de la primera y del intervalo
 * que indicó la veterinaria; la app no propone horas ni corrige una dosis que no se marcó.
 */
object MedicationSchedule {
    fun dose(medication: Medication, index: Int): Dose =
        Dose(index, (medication.start.toInstant(TimeZone.UTC) + (medication.everyHours * index).hours).toLocalDateTime(TimeZone.UTC))

    /** Número de la última dosis; `null` si no tiene fecha de fin. */
    private fun lastIndex(medication: Medication): Int? =
        medication.endDate?.let { index(medication, LocalDateTime(it, LocalTime(23, 59))) }

    /** Número de la dosis más reciente a esa hora; negativo si el tratamiento no empezó. */
    private fun index(medication: Medication, at: LocalDateTime): Int =
        (at.toInstant(TimeZone.UTC) - medication.start.toInstant(TimeZone.UTC)).inWholeMinutes.floorDiv(medication.everyHours * 60L).toInt()

    fun treatment(medication: Medication, doses: List<DoseLog>, now: LocalDateTime): Treatment {
        val given = doses.filter { it.medicationId == medication.id }.associateBy { it.dose }
        val last = lastIndex(medication)
        val current = index(medication, now).coerceAtLeast(0)
        val next = generateSequence(current) { it + 1 }
            .takeWhile { last == null || it <= last }
            .firstOrNull { it !in given }
            ?.let { dose(medication, it) }
        val start = medication.start.date
        val days = medication.endDate?.let { start.daysUntil(it) + 1 }
        return Treatment(
            medication = medication,
            next = next,
            canGive = next != null && (next.at.toInstant(TimeZone.UTC) - now.toInstant(TimeZone.UTC)) <= (medication.everyHours.hours / 2),
            given = given,
            total = last?.let { it + 1 },
            day = (start.daysUntil(now.date) + 1).coerceIn(1, days ?: Int.MAX_VALUE),
            days = days,
        )
    }

    /** Próximas dosis sin marcar después de [now], para programar sus avisos. */
    fun upcoming(medication: Medication, given: Set<Int>, now: LocalDateTime): Sequence<Dose> {
        val last = lastIndex(medication)
        return generateSequence((index(medication, now) + 1).coerceAtLeast(0)) { it + 1 }
            .takeWhile { last == null || it <= last }
            .filter { it !in given }
            .map { dose(medication, it) }
    }

    /** Las dosis de [days] días seguidos desde [from], por día. */
    fun byDay(medication: Medication, from: LocalDate, days: Int): Map<LocalDate, List<Dose>> {
        val last = lastIndex(medication)
        return generateSequence((index(medication, LocalDateTime(from, LocalTime(0, 0)))).coerceAtLeast(0)) { it + 1 }
            .takeWhile { last == null || it <= last }
            .map { dose(medication, it) }
            .dropWhile { it.at.date < from }
            .takeWhile { from.daysUntil(it.at.date) < days }
            .groupBy { it.at.date }
    }
}
