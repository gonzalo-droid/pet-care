package com.bestid.feature.pet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.component.AlertCard
import com.bestid.core.designsystem.component.ChipChoice
import com.bestid.core.designsystem.component.ConfirmSheet
import com.bestid.core.designsystem.component.DashedButton
import com.bestid.core.designsystem.component.DateField
import com.bestid.core.designsystem.component.DocumentCard
import com.bestid.core.designsystem.component.EmptyState
import com.bestid.core.designsystem.component.ErrorState
import com.bestid.core.designsystem.component.FieldKind
import com.bestid.core.designsystem.component.FieldLabelText
import com.bestid.core.designsystem.component.FlowScaffold
import com.bestid.core.designsystem.component.FormField
import com.bestid.core.designsystem.component.LoadingState
import com.bestid.core.designsystem.component.LocalUndoController
import com.bestid.core.designsystem.component.PrimaryButton
import com.bestid.core.designsystem.component.TextAction
import com.bestid.core.designsystem.component.palette
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.isLargeFont
import com.bestid.core.domain.usecase.RestoreDocument
import com.bestid.core.model.DocumentKind
import com.bestid.core.model.PetDocument
import com.bestid.core.platform.date.rememberDatePickerLauncher
import com.bestid.core.ui.DeleteFailedCard
import com.bestid.core.ui.LoadFailedState
import com.bestid.core.ui.PhotosField
import com.bestid.core.ui.SaveFailedCard
import com.bestid.core.ui.avatar
import com.bestid.core.ui.daysText
import com.bestid.core.ui.displayTitle
import com.bestid.core.ui.formatLong
import com.bestid.core.ui.icon
import com.bestid.core.ui.label
import com.bestid.core.ui.tint
import com.bestid.feature.pet.resources.Res
import com.bestid.feature.pet.resources.document_clear_expiry
import com.bestid.feature.pet.resources.document_delete
import com.bestid.feature.pet.resources.document_delete_body
import com.bestid.feature.pet.resources.document_delete_title
import com.bestid.feature.pet.resources.document_deleted
import com.bestid.feature.pet.resources.document_edit
import com.bestid.feature.pet.resources.document_error_title
import com.bestid.feature.pet.resources.document_expired
import com.bestid.feature.pet.resources.document_expires
import com.bestid.feature.pet.resources.document_expires_helper
import com.bestid.feature.pet.resources.document_expires_in
import com.bestid.feature.pet.resources.document_expires_on
import com.bestid.feature.pet.resources.document_expires_today
import com.bestid.feature.pet.resources.document_kind
import com.bestid.feature.pet.resources.document_new
import com.bestid.feature.pet.resources.document_no_expiry
import com.bestid.feature.pet.resources.document_not_found
import com.bestid.feature.pet.resources.document_notes_placeholder
import com.bestid.feature.pet.resources.document_save
import com.bestid.feature.pet.resources.document_title
import com.bestid.feature.pet.resources.document_title_placeholder
import com.bestid.feature.pet.resources.document_travel_hint
import com.bestid.feature.pet.resources.documents_add
import com.bestid.feature.pet.resources.documents_add_kind
import com.bestid.feature.pet.resources.documents_empty_body
import com.bestid.feature.pet.resources.documents_empty_title
import com.bestid.feature.pet.resources.documents_local
import com.bestid.feature.pet.resources.documents_title
import com.bestid.feature.pet.resources.food_notes
import com.bestid.feature.pet.resources.pet_back
import com.bestid.feature.pet.resources.pet_delete_confirm
import com.bestid.feature.pet.resources.pet_empty_title
import com.bestid.feature.pet.resources.pet_undo
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.parameter.parametersOf

/** "El certificado de viaje vence en 11 días", "vence hoy" o "venció el 3 dic 2026". */
@Composable
internal fun expiryText(document: PetDocument, today: LocalDate): String {
    val date = document.expiresOn ?: return stringResource(Res.string.document_no_expiry)
    val days = today.daysUntil(date)
    val name = document.displayTitle()
    return when {
        days < 0 -> stringResource(Res.string.document_expired, name, date.formatLong())
        days == 0 -> stringResource(Res.string.document_expires_today, name)
        else -> stringResource(Res.string.document_expires_in, name, daysText(days))
    }
}

/** Documentos: certificado de viaje, seguro, pedigrí… en fotos. */
@Composable
fun DocumentsScreen(onClose: () -> Unit, onAdd: (DocumentKind) -> Unit, onOpen: (String) -> Unit, viewModel: DocumentsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pet = state.pet
    val today = state.today
    // Lo primero que falta de lo más común; "Otro" se elige en el formulario.
    val missing = DocumentKind.entries.firstOrNull { kind -> kind != DocumentKind.OTHER && state.documents.none { it.kind == kind } }
    FlowScaffold(
        title = stringResource(Res.string.documents_title),
        onClose = onClose,
        closeIcon = BestIdIcons.ArrowBack,
        closeDescription = stringResource(Res.string.pet_back),
        palette = pet?.species?.avatar()?.palette(),
        snackbarHostState = LocalUndoController.current.hostState,
        bottomAction = if (pet == null) null else {
            { PrimaryButton(stringResource(Res.string.documents_add), onClick = { onAdd(missing ?: DocumentKind.OTHER) }, icon = BestIdIcons.Add) }
        },
    ) {
        when {
            state.failed -> LoadFailedState(onRetry = viewModel::retry)
            state.loading -> LoadingState()
            pet == null || today == null -> AlertCard { Text(stringResource(Res.string.pet_empty_title), style = BestIdTheme.typography.body) }
            state.documents.isEmpty() -> EmptyState(
                illustration = BestIdIcons.Document,
                title = stringResource(Res.string.documents_empty_title),
                body = stringResource(Res.string.documents_empty_body),
            )
            else -> {
                state.documents.expiringSoon(today)?.let { document ->
                    AlertCard(onClick = { onOpen(document.id) }) {
                        Text(expiryText(document, today), style = BestIdTheme.typography.bodyStrong)
                        if (document.kind == DocumentKind.TRAVEL) Text(stringResource(Res.string.document_travel_hint), style = BestIdTheme.typography.body)
                    }
                }
                val columns = if (isLargeFont()) 1 else 2
                state.documents.chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm)) {
                        row.forEach { document ->
                            DocumentCard(
                                title = document.displayTitle(),
                                detail = document.expiresOn?.let { stringResource(Res.string.document_expires_on, it.formatLong()) }
                                    ?: stringResource(Res.string.document_no_expiry),
                                icon = document.kind.icon,
                                tint = document.kind.tint(),
                                onClick = { onOpen(document.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                if (missing != null) {
                    DashedButton(stringResource(Res.string.documents_add_kind, stringResource(missing.label()).lowercase()), onClick = { onAdd(missing) })
                }
                Text(stringResource(Res.string.documents_local), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)
            }
        }
    }
}

/** Agregar o editar un documento. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DocumentFormScreen(
    documentId: String?,
    kind: DocumentKind,
    onClose: () -> Unit,
    onOpenPhoto: (String) -> Unit,
    viewModel: DocumentFormViewModel = koinViewModel(key = "document-$documentId-$kind") { parametersOf(documentId, kind) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val undo = LocalUndoController.current
    val restore = koinInject<RestoreDocument>()
    val deletedMessage = stringResource(Res.string.document_deleted)
    val undoLabel = stringResource(Res.string.pet_undo)
    var confirmDelete by remember { mutableStateOf(false) }
    val picker = rememberDatePickerLauncher(viewModel::onExpires)

    LaunchedEffect(state.done) {
        if (!state.done) return@LaunchedEffect
        state.deletedId?.let { id -> undo.show(deletedMessage, undoLabel) { restore(id) } }
        onClose()
    }

    FlowScaffold(
        title = stringResource(if (state.isEdit) Res.string.document_edit else Res.string.document_new),
        onClose = onClose,
        confirmDiscard = state.dirty && !state.done,
        bottomAction = {
            if (state.saveFailed) SaveFailedCard()
            PrimaryButton(
                stringResource(Res.string.document_save),
                onClick = viewModel::save,
                loading = state.saving || state.photos.importing,
                enabled = state.petId != null,
            )
        },
    ) {
        when {
            state.loadFailed -> LoadFailedState(onRetry = viewModel::load)
            state.notFound -> ErrorState(stringResource(Res.string.document_not_found))
            !state.loaded -> LoadingState()
            state.petId == null -> AlertCard { Text(stringResource(Res.string.pet_empty_title), style = BestIdTheme.typography.body) }
        }
        if (state.petId == null) return@FlowScaffold
        Column(verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
            FieldLabelText(stringResource(Res.string.document_kind))
            FlowRow(
                modifier = Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
                verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
            ) {
                DocumentKind.entries.forEach { ChipChoice(stringResource(it.label()), state.kind == it, onSelect = { viewModel.onKind(it) }) }
            }
        }
        if (state.kind == DocumentKind.OTHER) {
            FormField(
                label = stringResource(Res.string.document_title),
                value = state.title,
                onValueChange = viewModel::onTitle,
                placeholder = stringResource(Res.string.document_title_placeholder),
                error = if (state.titleMissing) stringResource(Res.string.document_error_title) else null,
            )
        }
        PhotosField(state.photos, onPicked = viewModel::onPhotosPicked, onRemove = viewModel::removePhoto, onOpen = onOpenPhoto)
        DateField(
            label = stringResource(Res.string.document_expires),
            value = state.expiresOn?.formatLong(),
            onClick = { picker.launch(state.expiresOn, max = null) },
            helper = stringResource(Res.string.document_expires_helper),
            optional = true,
        )
        if (state.expiresOn != null) TextAction(stringResource(Res.string.document_clear_expiry), onClick = { viewModel.onExpires(null) }, icon = BestIdIcons.Close)
        FormField(
            label = stringResource(Res.string.food_notes),
            value = state.notes,
            onValueChange = viewModel::onNotes,
            placeholder = stringResource(Res.string.document_notes_placeholder),
            optional = true,
            kind = FieldKind.MULTILINE,
        )
        Text(stringResource(Res.string.documents_local), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)
        if (state.deleteFailed) DeleteFailedCard()
        if (state.isEdit) {
            TextAction(stringResource(Res.string.document_delete), onClick = { confirmDelete = true }, icon = BestIdIcons.Delete, destructive = true)
        }
    }

    if (confirmDelete) {
        ConfirmSheet(
            title = stringResource(Res.string.document_delete_title),
            body = stringResource(Res.string.document_delete_body),
            confirmText = stringResource(Res.string.pet_delete_confirm),
            destructive = true,
            onConfirm = {
                confirmDelete = false
                viewModel.delete()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}
