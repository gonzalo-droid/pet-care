package com.bestid.core.ui

import kotlin.test.Test
import kotlin.test.assertEquals

class VaccineStickersTest {
    @Test
    fun combinedVaccinesShareAStickerAndTheRestGetTheirOwn() {
        val stickers = listOf("rabia", "calicivirus", "custom:1", "panleucopenia", "leucemia").toStickers()
        assertEquals(
            listOf(listOf("calicivirus", "panleucopenia"), listOf("rabia"), listOf("custom:1"), listOf("leucemia")),
            stickers.map { it.typeIds },
        )
    }

    @Test
    fun aRecordWithoutTypesHasNoStickers() = assertEquals(emptyList(), emptyList<String>().toStickers())
}
