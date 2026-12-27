package com.bestid.feature.health

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.bestid.core.model.HealthEventKind
import com.bestid.core.navigation.CareEditRoute
import com.bestid.core.navigation.HealthEventEditRoute
import com.bestid.core.navigation.HealthGraph
import com.bestid.core.navigation.HealthLogRoute
import com.bestid.core.navigation.HealthRoute
import com.bestid.core.navigation.MedicationEditRoute
import com.bestid.core.navigation.MedicationRoute
import com.bestid.core.navigation.PhotoViewerRoute
import com.bestid.core.navigation.Route
import com.bestid.core.navigation.WeightNewRoute
import com.bestid.core.navigation.WeightsRoute
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Pestaña Salud. */
fun NavGraphBuilder.healthGraph(onNavigate: (Route) -> Unit, onAddPet: () -> Unit) {
    navigation<HealthGraph>(startDestination = HealthRoute) {
        composable<HealthRoute> { HealthScreen(onNavigate = onNavigate, onAddPet = onAddPet) }
    }
}

/** Pantallas y formularios de salud sobre las pestañas. [onHome] vuelve a las pestañas. */
fun NavGraphBuilder.healthFlows(
    onClose: () -> Unit,
    onHome: () -> Unit,
    onAskPermission: () -> Unit,
    onAskMedicationPermission: () -> Unit,
    onNavigate: (Route) -> Unit,
) {
    composable<CareEditRoute> { entry ->
        CareFormScreen(careId = entry.toRoute<CareEditRoute>().careId, onClose = onClose, onAskPermission = onAskPermission)
    }
    composable<WeightNewRoute> { WeightFormScreen(onClose = onClose) }
    composable<WeightsRoute> { WeightsScreen(onClose = onClose, onAddWeight = { onNavigate(WeightNewRoute) }) }
    composable<MedicationRoute> { entry ->
        val id = entry.toRoute<MedicationRoute>().medicationId
        MedicationScreen(id, onClose = onClose, onEdit = { onNavigate(MedicationEditRoute(id)) })
    }
    composable<MedicationEditRoute> { entry ->
        // Al eliminarla, su detalle ya no tiene nada que mostrar.
        MedicationFormScreen(entry.toRoute<MedicationEditRoute>().medicationId, onClose = onClose, onDeleted = onHome, onAskPermission = onAskMedicationPermission)
    }
    composable<HealthLogRoute> { entry ->
        HealthLogScreen(
            group = HealthLogGroup.valueOf(entry.toRoute<HealthLogRoute>().group),
            onClose = onClose,
            onAdd = { onNavigate(HealthEventEditRoute(kind = it.name)) },
            onOpen = { onNavigate(HealthEventEditRoute(eventId = it)) },
        )
    }
    composable<HealthEventEditRoute> { entry ->
        val route = entry.toRoute<HealthEventEditRoute>()
        HealthEventFormScreen(
            eventId = route.eventId,
            kind = route.kind?.let(HealthEventKind::valueOf) ?: HealthEventKind.VISIT,
            onClose = onClose,
            onOpenPhoto = { onNavigate(PhotoViewerRoute(it)) },
        )
    }
}

val healthModule = module {
    viewModelOf(::HealthViewModel)
    viewModelOf(::WeightsViewModel)
    viewModel { (careId: String?) -> CareFormViewModel(careId, get(), get(), get(), get(), get()) }
    viewModelOf(::WeightFormViewModel)
    viewModel { (id: String) -> MedicationViewModel(id, get(), get(), get(), get(), get()) }
    viewModel { (id: String?) -> MedicationFormViewModel(id, get(), get(), get(), get(), get(), get()) }
    viewModel { (group: HealthLogGroup) -> HealthLogViewModel(group, get(), get()) }
    viewModel { (id: String?, kind: HealthEventKind) -> HealthEventFormViewModel(id, kind, get(), get(), get(), get(), get(), get(), get()) }
}
