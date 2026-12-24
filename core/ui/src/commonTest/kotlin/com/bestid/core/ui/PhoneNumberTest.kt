package com.bestid.core.ui

import com.bestid.core.model.Vet
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class PhoneNumberTest {
    private val t0 = Instant.fromEpochMilliseconds(0)
    private fun number(contact: String?) = Vet("v", "Dra. Rojas", contact, t0, t0, null).phoneNumber()

    @Test
    fun takesTheFirstNumberOfTheContact() {
        assertEquals("999888777", number("999 888 777"))
        assertEquals("+51999888777", number("WhatsApp: +51 999-888-777"))
        assertEquals("012345678", number("01 234 5678 / 999 888 777"))
    }

    @Test
    fun withoutANumberThereIsNothingToCall() {
        assertNull(number(null))
        assertNull(number("consultorio@ejemplo.pe"))
        assertNull(number("piso 12"))
    }
}
