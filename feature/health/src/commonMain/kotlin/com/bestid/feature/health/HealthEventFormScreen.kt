package com.bestid.feature.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.component.ChipChoice
import com.bestid.core.designsystem.component.ConfirmSheet
import com.bestid.core.designsystem.component.DateField
import com.bestid.core.designsystem.component.ErrorState
import com.bestid.core.designsystem.component.FieldKind
import com.bestid.core.designsystem.component.FieldLabelText
import com.bestid.core.designsystem.component.FlowScaffold
import com.bestid.core.designsystem.component.FormField
import com.bestid.core.designsystem.component.LoadingState
import com.bestid.core.designsystem.component.LocalUndoController
import com.bestid.core.designsystem.component.PrimaryButton
import com.bestid.core.designsystem.component.TextAction
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.domain.usecase.HealthEventError
import com.bestid.core.domain.usecase.RestoreHealthEvent
import com.bestid.core.domain.usecase.hasEnd
import com.bestid.core.domain.usecase.needsTitle
import com.bestid.core.model.HealthEventKind
import com.bestid.core.platform.date.rememberDatePickerLauncher
import com.bestid.core.ui.DeleteFailedCard
import com.bestid.core.ui.LoadFailedState
import com.bestid.core.ui.PhotosField
import com.bestid.core.ui.SaveFailedCard
import com.bestid.core.ui.formatLong
import com.bestid.core.ui.label
import com.bestid.core.ui.resources.Res as UiRes
import com.bestid.core.ui.resources.action_undo
import com.bestid.core.ui.resources.event_diagnosis
import com.bestid.core.ui.resources.event_surgery
import com.bestid.feature.health.resources.Res
import com.bestid.feature.health.resources.care_error_future
import com.bestid.feature.health.resources.care_form_kind
import com.bestid.feature.health.resources.event_delete
import com.bestid.feature.health.resources.event_delete_body
import com.bestid.feature.health.resources.event_delete_title
import com.bestid.feature.health.resources.event_deleted
import com.bestid.feature.health.resources.event_edit
import com.bestid.feature.health.resources.event_error_date
import com.bestid.feature.health.resources.event_error_title
import com.bestid.feature.health.resources.event_hint_diagnosis
import com.bestid.feature.health.resources.event_hint_note
import com.bestid.feature.health.resources.event_hint_surgery
import com.bestid.feature.health.resources.event_hint_symptom
import com.bestid.feature.health.resources.event_hint_visit
import com.bestid.feature.health.resources.event_not_found
import com.bestid.feature.health.resources.event_notes
import com.bestid.feature.health.resources.event_save
import com.bestid.feature.health.resources.event_title_note
import com.bestid.feature.health.resources.event_title_symptom
import com.bestid.feature.health.resources.event_title_visit
import com.bestid.feature.health.resources.health_delete
import com.bestid.feature.health.resources.log_add_cycle
import com.bestid.feature.health.resources.log_add_history
import com.bestid.feature.health.resources.log_add_symptom
import com.bestid.feature.health.resources.medication_clear_end
import com.bestid.feature.health.resources.medication_end
import com.bestid.feature.health.resources.medication_error_end
import com.bestid.feature.health.resources.medication_start
import com.bestid.feature.health.resources.weight_form_date
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.parameter.parametersOf

/** Agregar o editar una visita, un síntoma, un celo… Con fotos (recetas, resultados, lo que se ve). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HealthEventFormScreen(
    eventId: String?,
    kind: HealthEventKind,
    onClose: () -> Unit,
    onOpenPhoto: (String) -> Unit,
    viewModel: HealthEventFormViewModel = koinViewModel(key = "health-event-$eventId-$kind") { parametersOf(eventId, kind) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val undo = LocalUndoController.current
    val restore = koinInject<RestoreHealthEvent>()
    val deletedMessage = stringResource(Res.string.event_deleted)
    val undoLabel = stringResource(UiRes.string.action_undo)
    var confirmDelete by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    val picker = rememberDatePickerLauncher { if (pickingEnd) viewModel.onEndDate(it) else viewModel.onDate(it) }

    LaunchedEffect(state.done) {
        if (!state.done) return@LaunchedEffect
        state.deletedId?.let { id -> undo.show(deletedMessage, undoLabel) { restore(id) } }
        onClose()
    }

    val group = HealthLogGroup.of(state.kind)
    FlowScaffold(
        title = stringResource(
            when {
                state.isEdit -> Res.string.event_edit
                group == HealthLogGroup.HISTORY -> Res.string.log_add_history
                group == HealthLogGroup.SYMPTOMS -> Res.string.log_add_symptom
                else -> Res.string.log_add_cycle
            },
        ),
        onClose = onClose,
        confirmDiscard = state.dirty && !state.done,
        bottomAction = {
            if (state.saveFailed) SaveFailedCard()
            PrimaryButton(
                stringResource(Res.string.event_save),
                onClick = viewModel::save,
                loading = state.saving || state.photos.importing,
                enabled = state.loaded && state.petId != null,
            )
        },
    ) {
        when {
            state.loadFailed -> LoadFailedState(onRetry = viewModel::load)
            state.notFound -> ErrorState(stringResource(Res.string.event_not_found))
            !state.loaded -> LoadingState()
            state.petId == null -> NoPetCard()
        }
        if (state.loadFailed || state.notFound || !state.loaded || state.petId == null) return@FlowScaffold
        if (group.kinds.size > 1) {
            Column(verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
                FieldLabelText(stringResource(Res.string.care_form_kind))
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
                ) {
                    group.kinds.forEach { ChipChoice(stringResource(it.label()), state.kind == it, onSelect = { viewModel.onKind(it) }) }
                }
            }
        }
        if (state.kind.needsTitle) {
            FormField(
                label = stringResource(state.kind.titleLabel()),
                value = state.title,
                onValueChange = viewModel::onTitle,
                placeholder = stringResource(state.kind.titlePlaceholder()),
                error = if (HealthEventError.TITLE_REQUIRED in state.errors) stringResource(Res.string.event_error_title) else null,
            )
        }
        DateField(
            label = stringResource(if (state.kind.hasEnd) Res.string.medication_start else Res.string.weight_form_date),
            value = state.date?.formatLong(),
            onClick = {
                pickingEnd = false
                picker.launch(state.date)
            },
            error = when {
                HealthEventError.DATE_REQUIRED in state.errors -> stringResource(Res.string.event_error_date)
                HealthEventError.DATE_IN_FUTURE in state.errors -> stringResource(Res.string.care_error_future)
                else -> null
            },
        )
        if (state.kind.hasEnd) {
            DateField(
                label = stringResource(Res.string.medication_end),
                value = state.endDate?.formatLong(),
                onClick = {
                    pickingEnd = true
                    picker.launch(state.endDate ?: state.date, max = null)
                },
                optional = true,
                error = if (HealthEventError.END_BEFORE_START in state.errors) stringResource(Res.string.medication_error_end) else null,
            )
            if (state.endDate != null) TextAction(stringResource(Res.string.medication_clear_end), onClick = { viewModel.onEndDate(null) }, icon = BestIdIcons.Close)
        }
        FormField(
            label = stringResource(Res.string.event_notes),
            value = state.notes,
            onValueChange = viewModel::onNotes,
            optional = true,
            kind = FieldKind.MULTILINE,
        )
        PhotosField(state.photos, onPicked = viewModel::onPhotosPicked, onRemove = viewModel::removePhoto, onOpen = onOpenPhoto)
        if (state.deleteFailed) DeleteFailedCard()
        if (state.isEdit) {
            TextAction(stringResource(Res.string.event_delete), onClick = { confirmDelete = true }, icon = BestIdIcons.Delete, destructive = true)
        }
    }

    if (confirmDelete) {
        ConfirmSheet(
            title = stringResource(Res.string.event_delete_title),
            body = stringResource(Res.string.event_delete_body),
            confirmText = stringResource(Res.string.health_delete),
            destructive = true,
            onConfirm = {
                confirmDelete = false
                viewModel.delete()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

private fun HealthEventKind.titleLabel(): StringResource = when (this) {
    HealthEventKind.VISIT -> Res.string.event_title_visit
    HealthEventKind.DIAGNOSIS -> UiRes.string.event_diagnosis
    HealthEventKind.SURGERY -> UiRes.string.event_surgery
    HealthEventKind.SYMPTOM -> Res.string.event_title_symptom
    else -> Res.string.event_title_note
}

private fun HealthEventKind.titlePlaceholder(): StringResource = when (this) {
    HealthEventKind.VISIT -> Res.string.event_hint_visit
    HealthEventKind.DIAGNOSIS -> Res.string.event_hint_diagnosis
    HealthEventKind.SURGERY -> Res.string.event_hint_surgery
    HealthEventKind.SYMPTOM -> Res.string.event_hint_symptom
    else -> Res.string.event_hint_note
}
