package com.bestid.feature.pet

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.bestid.core.model.DocumentKind
import com.bestid.core.navigation.DocumentEditRoute
import com.bestid.core.navigation.DocumentsRoute
import com.bestid.core.navigation.FoodEditRoute
import com.bestid.core.navigation.FoodRoute
import com.bestid.core.navigation.PetEditRoute
import com.bestid.core.navigation.PetGraph
import com.bestid.core.navigation.PetRoute
import com.bestid.core.navigation.PhotoViewerRoute
import com.bestid.core.navigation.Route
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Pestaña Mascota. */
fun NavGraphBuilder.petGraph(onEditPet: (String) -> Unit, onAddPet: () -> Unit, onNavigate: (Route) -> Unit) {
    navigation<PetGraph>(startDestination = PetRoute) {
        composable<PetRoute> { PetScreen(onEditPet = onEditPet, onAddPet = onAddPet, onNavigate = onNavigate) }
    }
}

/**
 * Flujos de mascota sobre las pestañas (sin barra inferior). Con `thenCapture`, al guardar una
 * mascota nueva se sigue con [onCaptureCard] (primer uso escaneando, O1 → O2). [onHome] vuelve a las pestañas.
 */
fun NavGraphBuilder.petFlows(onClose: () -> Unit, onHome: () -> Unit, onCaptureCard: () -> Unit, onNavigate: (Route) -> Unit) {
    composable<PetEditRoute> { entry ->
        val route = entry.toRoute<PetEditRoute>()
        PetFormScreen(
            petId = route.petId,
            onClose = onClose,
            onSaved = if (route.thenCapture) onCaptureCard else onClose,
        )
    }
    composable<FoodRoute> { FoodScreen(onClose = onClose, onEdit = { onNavigate(FoodEditRoute) }) }
    composable<FoodEditRoute> { FoodFormScreen(onClose = onClose, onRemoved = onHome) }
    composable<DocumentsRoute> {
        DocumentsScreen(
            onClose = onClose,
            onAdd = { onNavigate(DocumentEditRoute(kind = it.name)) },
            onOpen = { onNavigate(DocumentEditRoute(documentId = it)) },
        )
    }
    composable<DocumentEditRoute> { entry ->
        val route = entry.toRoute<DocumentEditRoute>()
        DocumentFormScreen(
            documentId = route.documentId,
            kind = route.kind?.let(DocumentKind::valueOf) ?: DocumentKind.OTHER,
            onClose = onClose,
            onOpenPhoto = { onNavigate(PhotoViewerRoute(it)) },
        )
    }
}

val petModule = module {
    viewModelOf(::PetTabViewModel)
    viewModel { (petId: String?) -> PetFormViewModel(petId, get(), get(), get(), get(), get()) }
    viewModelOf(::FoodViewModel)
    viewModelOf(::FoodFormViewModel)
    viewModelOf(::DocumentsViewModel)
    viewModel { (id: String?, kind: DocumentKind) -> DocumentFormViewModel(id, kind, get(), get(), get(), get(), get(), get()) }
}
