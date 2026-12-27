package com.bestid.core.platform.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.bestid.core.domain.port.IdentitySource

/** Reemplazo de las hojas de Apple y Google, solo para pruebas de UI (son del sistema). */
val LocalIdentitySourceOverride = staticCompositionLocalOf<IdentitySource?> { null }

/** Las hojas de ingreso de este teléfono: Apple y Google en iPhone, Google en Android. */
@Composable
fun rememberIdentitySource(): IdentitySource = LocalIdentitySourceOverride.current ?: rememberPlatformIdentitySource()

@Composable
internal expect fun rememberPlatformIdentitySource(): IdentitySource
