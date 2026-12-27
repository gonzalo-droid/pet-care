package com.bestid.core.domain.port

import kotlinx.coroutines.flow.Flow

enum class ThemeChoice { AUTO, LIGHT, DARK }

/** [tag] es `null` para seguir el idioma del teléfono. */
enum class LanguageChoice(val tag: String?) { AUTO(null), SPANISH("es"), ENGLISH("en") }

data class Appearance(val theme: ThemeChoice = ThemeChoice.AUTO, val language: LanguageChoice = LanguageChoice.AUTO)

/** Tema e idioma elegidos en Ajustes (DataStore). */
interface AppearanceStore {
    val appearance: Flow<Appearance>
    suspend fun set(appearance: Appearance)
}
