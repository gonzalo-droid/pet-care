package com.bestid.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bestid.core.domain.port.Appearance
import com.bestid.core.domain.port.AppearanceStore
import com.bestid.core.domain.port.LanguageChoice
import com.bestid.core.domain.port.ThemeChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class DataStoreAppearance(private val prefs: DataStore<Preferences>) : AppearanceStore {
    private val themeKey = stringPreferencesKey("theme")
    private val languageKey = stringPreferencesKey("language")

    override val appearance: Flow<Appearance> = prefs.data.map { p ->
        Appearance(
            theme = ThemeChoice.entries.find { it.name == p[themeKey] } ?: ThemeChoice.AUTO,
            language = LanguageChoice.entries.find { it.name == p[languageKey] } ?: LanguageChoice.AUTO,
        )
    }.distinctUntilChanged()

    override suspend fun set(appearance: Appearance) {
        prefs.edit {
            it[themeKey] = appearance.theme.name
            it[languageKey] = appearance.language.name
        }
    }
}
