package com.bestid.core.domain.schedule

import com.bestid.core.model.VaccineRecord
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/** Próxima dosis de una mascota y los días que faltan (negativos si está atrasada). */
data class NextDue(
    val record: VaccineRecord,
    val date: LocalDate,
    val daysLeft: Int,
    val confirmed: Boolean,
)

/**
 * Elige las próximas dosis entre los registros con próxima fecha. El motor de avisos (M2) reutiliza
 * esta regla.
 */
object NextDueCalculator {
    /**
     * Las fechas de hoy en adelante, de la más cercana a la más lejana; si no hay ninguna, solo la
     * atrasada más reciente (las anteriores ya se repusieron), salvo que la misma vacuna se haya puesto después.
     */
    fun agenda(records: List<VaccineRecord>, today: LocalDate): List<NextDue> {
        val dated = records.mapNotNull { r -> r.nextDate?.let { NextDue(r, it, today.daysUntil(it), r.nextDateConfirmed) } }
        return dated.filter { it.daysLeft >= 0 }.sortedBy { it.date }.ifEmpty {
            listOfNotNull(dated.maxByOrNull { it.date }?.takeUnless { it.record.wasRepeatedIn(records) })
        }
    }

    /** Con un nombre propio para la próxima dosis no se sabe qué vacuna es: se sigue mostrando atrasada. */
    private fun VaccineRecord.wasRepeatedIn(records: List<VaccineRecord>): Boolean =
        nextDateLabel == null && records.any { it.applicationDate > applicationDate && it.typeIds.any(typeIds::contains) }

    fun nextDue(records: List<VaccineRecord>, today: LocalDate): NextDue? = agenda(records, today).firstOrNull()
}
