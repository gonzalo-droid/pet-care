package com.bestid.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.theme.AppTheme
import com.bestid.core.domain.port.AppearanceStore
import com.bestid.core.domain.port.ThemeChoice
import org.koin.compose.koinInject

/** Envuelve la app con el tema y el idioma elegidos en Ajustes. */
@Composable
internal fun AppRoot(store: AppearanceStore = koinInject(), content: @Composable () -> Unit) {
    val saved by store.appearance.collectAsStateWithLifecycle(null)
    // Un instante, hasta leer lo elegido: así la app no parpadea en el otro tema.
    val appearance = saved ?: return
    val dark = when (appearance.theme) {
        ThemeChoice.AUTO -> isSystemInDarkTheme()
        ThemeChoice.LIGHT -> false
        ThemeChoice.DARK -> true
    }
    FollowTheme(appearance.theme, dark)
    WithLanguage(appearance.language.tag) { AppTheme(dark, content) }
}

/** Lo que dibuja el teléfono alrededor de la app (barras, teclado, selectores), en el mismo tema. */
@Composable
internal expect fun FollowTheme(theme: ThemeChoice, dark: Boolean)

/** [tag] es `null` para seguir el teléfono. */
@Composable
internal expect fun WithLanguage(tag: String?, content: @Composable () -> Unit)
