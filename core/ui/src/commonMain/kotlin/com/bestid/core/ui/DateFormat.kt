package com.bestid.core.ui

import com.bestid.core.ui.resources.day_tomorrow_inline
import com.bestid.core.ui.resources.day_today_inline
import kotlinx.datetime.daysUntil
import kotlinx.datetime.LocalTime
import kotlinx.datetime.LocalDateTime
import com.bestid.core.ui.resources.time_value
import com.bestid.core.ui.resources.time_pm
import com.bestid.core.ui.resources.time_hour
import com.bestid.core.ui.resources.time_am
import com.bestid.core.ui.resources.day_tomorrow
import com.bestid.core.ui.resources.day_today
import com.bestid.core.ui.resources.day_and_time
import androidx.compose.runtime.Composable
import com.bestid.core.ui.resources.Res
import com.bestid.core.ui.resources.days_count
import com.bestid.core.ui.resources.months_short
import com.bestid.core.ui.resources.list_and
import org.jetbrains.compose.resources.stringResource
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.getStringArray
import org.jetbrains.compose.resources.stringArrayResource

/** "21 dic 2025" (sección 15: fechas legibles en es-PE). */
@Composable
fun LocalDate.formatLong(): String = "$day ${monthShort()} $year"

/** "21 dic 2025" fuera de la composición (por ejemplo, al armar el PDF en un ViewModel). */
suspend fun LocalDate.formatLongText(): String = "$day ${getStringArray(Res.array.months_short)[month.number - 1]} $year"

/** "DIC", para el mosaico de fecha. */
@Composable
fun LocalDate.formatMonthShort(): String = monthShort().uppercase()

/** "dic", bajo el día en el hueco del próximo sticker. */
@Composable
fun LocalDate.formatMonth(): String = monthShort()

/** "31 dic" */
@Composable
fun LocalDate.formatDayMonth(): String = "$day ${monthShort()}"

/** "21/12/2025" (dd/MM/aaaa), para PDF y respaldo. */
fun LocalDate.formatNumeric(): String =
    "${day.toString().padStart(2, '0')}/${month.number.toString().padStart(2, '0')}/$year"

/** "1 día", "2 días" */
@Composable
fun daysText(days: Int): String = pluralStringResource(Res.plurals.days_count, days, days)

@Composable
private fun LocalDate.monthShort(): String = stringArrayResource(Res.array.months_short)[month.number - 1]

/** "raza, nacimiento y señas" */
@Composable
fun List<String>.joinWithAnd(): String =
    if (size < 2) joinToString() else stringResource(Res.string.list_and, dropLast(1).joinToString(", "), last())

/** "9:00 a. m." */
@Composable
fun LocalTime.formatTime(): String = stringResource(Res.string.time_value, hour12(), minute.toString().padStart(2, '0'), period())

/** "9 a. m.", o con minutos si los tiene. Para rótulos angostos. */
@Composable
fun LocalTime.formatHour(): String = if (minute == 0) stringResource(Res.string.time_hour, hour12(), period()) else formatTime()

private fun LocalTime.hour12() = (hour % 12).let { if (it == 0) 12 else it }

@Composable
private fun LocalTime.period() = stringResource(if (hour < 12) Res.string.time_am else Res.string.time_pm)

/** "Hoy, 8:00 p. m.", "Mañana, 8:00 a. m." o "12 dic, 8:00 a. m." */
@Composable
fun LocalDateTime.formatDayAndTime(today: LocalDate, /** Dentro de una frase: "hoy", en minúscula. */ inSentence: Boolean = false): String {
    val day = when (today.daysUntil(date)) {
        0 -> stringResource(if (inSentence) Res.string.day_today_inline else Res.string.day_today)
        1 -> stringResource(if (inSentence) Res.string.day_tomorrow_inline else Res.string.day_tomorrow)
        else -> date.formatDayMonth()
    }
    return stringResource(Res.string.day_and_time, day, time.formatTime())
}
