package com.bestid.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.bestid.core.domain.port.ThemeChoice
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIWindow

@Composable
internal actual fun FollowTheme(theme: ThemeChoice, dark: Boolean) {
    LaunchedEffect(theme) {
        val style = when (theme) {
            ThemeChoice.AUTO -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
            ThemeChoice.LIGHT -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
            ThemeChoice.DARK -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
        }
        // En las pruebas no hay UIApplication: la lista llega nula aunque su tipo diga que no.
        val windows: List<*>? = UIApplication.sharedApplication.windows
        windows?.forEach { (it as? UIWindow)?.overrideUserInterfaceStyle = style }
    }
}

private val LocalLanguage = staticCompositionLocalOf<String?> { null }

@Composable
internal actual fun WithLanguage(tag: String?, content: @Composable () -> Unit) {
    remember(tag) { setAppLanguage(tag) }
    // Un local estático vuelve a dibujar todo lo de adentro, ya con los otros textos.
    CompositionLocalProvider(LocalLanguage provides tag, content = content)
}

/** La lista que escribe el propio iOS cuando se cambia el idioma de una app en los ajustes del teléfono. */
private fun setAppLanguage(tag: String?) {
    val defaults = NSUserDefaults.standardUserDefaults
    if (tag != null) {
        defaults.setObject(listOf(tag), "AppleLanguages")
        defaults.setBool(true, CHOSEN_HERE)
    } else if (defaults.boolForKey(CHOSEN_HERE)) {
        // Solo lo elegido aquí: el idioma puesto en los ajustes del teléfono se queda.
        defaults.removeObjectForKey("AppleLanguages")
        defaults.removeObjectForKey(CHOSEN_HERE)
    }
}

private const val CHOSEN_HERE = "language_chosen_in_app"
