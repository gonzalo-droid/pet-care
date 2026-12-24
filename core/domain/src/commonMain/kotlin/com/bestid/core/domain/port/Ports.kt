package com.bestid.core.domain.port

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** Reloj de la app. Se inyecta para poder fijar "hoy" en las pruebas. */
interface AppClock {
    fun now(): Instant
    fun today(): LocalDate

    /** La hora del teléfono, para las dosis: "8:00 p. m." es la de aquí, aunque se viaje. */
    fun nowLocal(): LocalDateTime = now().toLocalDateTime(TimeZone.currentSystemDefault())
}

/** Genera IDs únicos (UUID en texto). */
fun interface IdGenerator {
    fun newId(): String
}
