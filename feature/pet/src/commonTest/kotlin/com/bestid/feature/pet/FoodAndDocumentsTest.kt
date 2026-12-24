package com.bestid.feature.pet

import com.bestid.core.model.DocumentKind
import com.bestid.core.model.Food
import com.bestid.core.model.PetDocument
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class FoodAndDocumentsTest {
    private val twice = listOf(LocalTime(8, 0), LocalTime(19, 0))

    private fun perDay(amount: String?, times: List<LocalTime> = twice) = Food("Croquetas", amount = amount, times = times).perDay()

    @Test
    fun amountPerDayAddsUpTheMeals() {
        assertEquals("60 g", perDay("30 g"))
        assertEquals("3 tazas", perDay("1,5 tazas"))
        assertEquals("0.5 taza", perDay("0.25 taza"))
    }

    /** Solo se suma lo que se entiende: lo demás queda como lo escribió la persona. */
    @Test
    fun amountPerDayIsNotInvented() {
        assertNull(perDay(null))
        assertNull(perDay("media taza"))
        assertNull(perDay("30"))
        assertNull(perDay("30 g", times = emptyList()))
    }

    @Test
    fun theDocumentThatExpiresFirstIsHighlighted() {
        val today = LocalDate(2026, 11, 13)
        val at = Instant.fromEpochSeconds(0)
        fun document(id: String, expires: LocalDate?) = PetDocument(id, "p", DocumentKind.INSURANCE, null, expires, null, emptyList(), at, at, null)
        val far = document("far", LocalDate(2026, 12, 14))
        val soon = document("soon", LocalDate(2026, 12, 13))
        val expired = document("expired", LocalDate(2026, 11, 1))
        assertNull(listOf(document("none", null), far).expiringSoon(today))
        assertEquals("soon", listOf(far, soon).expiringSoon(today)?.id)
        assertEquals("expired", listOf(soon, expired).expiringSoon(today)?.id)
    }
}
