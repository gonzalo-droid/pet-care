package com.bestid.app

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Color
import android.os.Build
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.bestid.core.domain.port.ThemeChoice
import java.util.Locale

@Composable
internal actual fun FollowTheme(theme: ThemeChoice, dark: Boolean) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    LaunchedEffect(theme, dark) {
        activity.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
        )
        // El sistema lo guarda: la próxima vez la app ya abre con esos colores.
        // shortcut: antes de Android 12, el primer instante al abrir sigue el tema del teléfono.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            activity.getSystemService(UiModeManager::class.java).setApplicationNightMode(
                when (theme) {
                    ThemeChoice.AUTO -> UiModeManager.MODE_NIGHT_AUTO
                    ThemeChoice.LIGHT -> UiModeManager.MODE_NIGHT_NO
                    ThemeChoice.DARK -> UiModeManager.MODE_NIGHT_YES
                },
            )
        }
    }
}

@Composable
internal actual fun WithLanguage(tag: String?, content: @Composable () -> Unit) {
    val base = LocalConfiguration.current
    val context = LocalContext.current
    val localized = remember(base, tag) { context.useLanguage(tag, base) }
    CompositionLocalProvider(LocalConfiguration provides localized, content = content)
}

/**
 * Desde aquí los textos de la app salen en ese idioma, también los que se leen sin pantalla (los
 * avisos) y los que escribe Android en este contexto.
 */
fun Context.useLanguage(tag: String?, base: Configuration = resources.configuration): Configuration {
    val phone = Resources.getSystem().configuration.locales
    // La región del teléfono se queda: decide, por ejemplo, el reloj de 12 o 24 horas.
    val locales = if (tag == null) phone else LocaleList(Locale.Builder().setLanguage(tag).setRegion(phone[0].country).build())
    LocaleList.setDefault(locales)
    return Configuration(base).apply { setLocales(locales) }.also {
        @Suppress("DEPRECATION")
        resources.updateConfiguration(it, resources.displayMetrics)
    }
}
