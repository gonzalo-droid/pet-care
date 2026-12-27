package com.bestid.core.domain.schedule

import com.bestid.core.model.CareTask
import com.bestid.core.model.IntervalUnit
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

/** Próximo cuidado y los días que faltan (negativos si está atrasado). */
data class CareDue(val task: CareTask, val date: LocalDate, val daysLeft: Int)

/**
 * Próxima fecha de un cuidado: última fecha + intervalo en días o en meses de calendario
 * (sección 11). Un mes después del 31 de enero es el último día de febrero.
 */
object CareSchedule {
    fun nextDate(lastDate: LocalDate?, intervalValue: Int?, unit: IntervalUnit?): LocalDate? {
        if (lastDate == null || intervalValue == null || unit == null || intervalValue <= 0) return null
        return when (unit) {
            IntervalUnit.DAY -> lastDate.plus(DatePeriod(days = intervalValue))
            IntervalUnit.MONTH -> lastDate.plus(DatePeriod(months = intervalValue))
        }
    }

    /** Los cuidados con aviso activo, por fecha: primero los atrasados. */
    fun agenda(tasks: List<CareTask>, today: LocalDate): List<CareDue> =
        tasks.filter { it.reminderEnabled }
            .mapNotNull { t -> t.nextDate?.let { CareDue(t, it, today.daysUntil(it)) } }
            .sortedBy { it.date }
}
