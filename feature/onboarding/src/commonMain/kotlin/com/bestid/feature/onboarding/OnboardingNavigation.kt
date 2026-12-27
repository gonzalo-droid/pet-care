package com.bestid.feature.onboarding

import androidx.navigation.toRoute
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.bestid.core.navigation.NotificationPermissionRoute
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Pantallas del primer uso con ruta propia: el permiso de avisos (O5). La Bienvenida (O1) la muestra la raíz si no hay mascotas. */
fun NavGraphBuilder.onboardingFlows(onDone: () -> Unit) {
    composable<NotificationPermissionRoute> { entry ->
        NotificationPermissionScreen(onDone = onDone, forMedication = entry.toRoute<NotificationPermissionRoute>().forMedication)
    }
}

val onboardingModule = module {
    viewModelOf(::NotificationPermissionViewModel)
}
