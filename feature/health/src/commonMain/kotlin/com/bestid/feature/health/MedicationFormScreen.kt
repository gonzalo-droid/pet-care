package com.bestid.feature.health

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.component.ConfirmSheet
import com.bestid.core.designsystem.component.DateField
import com.bestid.core.designsystem.component.ErrorState
import com.bestid.core.designsystem.component.FieldKind
import com.bestid.core.designsystem.component.FlowScaffold
import com.bestid.core.designsystem.component.FormField
import com.bestid.core.designsystem.component.InfoCard
import com.bestid.core.designsystem.component.LoadingState
import com.bestid.core.designsystem.component.LocalUndoController
import com.bestid.core.designsystem.component.PrimaryButton
import com.bestid.core.designsystem.component.SwitchRow
import com.bestid.core.designsystem.component.TextAction
import com.bestid.core.designsystem.component.TimeDialog
import com.bestid.core.designsystem.component.TimeField
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.domain.usecase.MedicationError
import com.bestid.core.domain.usecase.RestoreMedication
import com.bestid.core.platform.date.rememberDatePickerLauncher
import com.bestid.core.ui.DeleteFailedCard
import com.bestid.core.ui.LoadFailedState
import com.bestid.core.ui.SaveFailedCard
import com.bestid.core.ui.formatLong
import com.bestid.core.ui.formatTime
import com.bestid.core.ui.resources.Res as UiRes
import com.bestid.core.ui.resources.action_undo
import com.bestid.feature.health.resources.Res
import com.bestid.feature.health.resources.care_form_reminder
import com.bestid.feature.health.resources.health_delete
import com.bestid.feature.health.resources.medication_clear_end
import com.bestid.feature.health.resources.medication_delete
import com.bestid.feature.health.resources.medication_delete_body
import com.bestid.feature.health.resources.medication_delete_title
import com.bestid.feature.health.resources.medication_deleted
import com.bestid.feature.health.resources.medication_dose
import com.bestid.feature.health.resources.medication_dose_placeholder
import com.bestid.feature.health.resources.medication_edit
import com.bestid.feature.health.resources.medication_end
import com.bestid.feature.health.resources.medication_error_end
import com.bestid.feature.health.resources.medication_error_hours
import com.bestid.feature.health.resources.medication_error_name
import com.bestid.feature.health.resources.medication_error_start
import com.bestid.feature.health.resources.medication_error_time
import com.bestid.feature.health.resources.medication_first_time
import com.bestid.feature.health.resources.medication_form_hint
import com.bestid.feature.health.resources.medication_hours
import com.bestid.feature.health.resources.medication_hours_help
import com.bestid.feature.health.resources.medication_hours_placeholder
import com.bestid.feature.health.resources.medication_name
import com.bestid.feature.health.resources.medication_name_placeholder
import com.bestid.feature.health.resources.medication_new
import com.bestid.feature.health.resources.medication_not_found
import com.bestid.feature.health.resources.medication_reminder_help
import com.bestid.feature.health.resources.medication_save
import com.bestid.feature.health.resources.medication_start
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.parameter.parametersOf

/** Agregar o editar medicina: todo lo escribe la persona, tal como se lo indicaron. */
@Composable
fun MedicationFormScreen(
    medicationId: String?,
    onClose: () -> Unit,
    onDeleted: () -> Unit,
    onAskPermission: () -> Unit,
    viewModel: MedicationFormViewModel = koinViewModel(key = "medication-form-$medicationId") { parametersOf(medicationId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val undo = LocalUndoController.current
    val restore = koinInject<RestoreMedication>()
    val deletedMessage = stringResource(Res.string.medication_deleted)
    val undoLabel = stringResource(UiRes.string.action_undo)
    var confirmDelete by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    val picker = rememberDatePickerLauncher { if (pickingEnd) viewModel.onEnd(it) else viewModel.onStart(it) }

    LaunchedEffect(state.done) {
        if (!state.done) return@LaunchedEffect
        val deleted = state.deletedId
        when {
            deleted != null -> {
                undo.show(deletedMessage, undoLabel) { restore(deleted) }
                onDeleted()
            }
            state.askPermission -> onAskPermission()
            else -> onClose()
        }
    }

    FlowScaffold(
        title = stringResource(if (state.isEdit) Res.string.medication_edit else Res.string.medication_new),
        onClose = onClose,
        confirmDiscard = state.dirty && !state.done,
        bottomAction = {
            if (state.saveFailed) SaveFailedCard()
            PrimaryButton(
                stringResource(Res.string.medication_save),
                onClick = viewModel::save,
                loading = state.saving,
                enabled = state.loaded && state.petId != null,
            )
        },
    ) {
        when {
            state.loadFailed -> LoadFailedState(onRetry = viewModel::load)
            state.notFound -> ErrorState(stringResource(Res.string.medication_not_found))
            !state.loaded -> LoadingState()
            state.petId == null -> NoPetCard()
        }
        if (state.loadFailed || state.notFound || !state.loaded || state.petId == null) return@FlowScaffold
        InfoCard { Text(stringResource(Res.string.medication_form_hint), style = BestIdTheme.typography.body) }
        FormField(
            label = stringResource(Res.string.medication_name),
            value = state.name,
            onValueChange = viewModel::onName,
            placeholder = stringResource(Res.string.medication_name_placeholder),
            error = if (MedicationError.NAME_REQUIRED in state.errors) stringResource(Res.string.medication_error_name) else null,
        )
        FormField(
            label = stringResource(Res.string.medication_dose),
            value = state.dose,
            onValueChange = viewModel::onDose,
            placeholder = stringResource(Res.string.medication_dose_placeholder),
            optional = true,
        )
        FormField(
            label = stringResource(Res.string.medication_hours),
            value = state.hoursText,
            onValueChange = viewModel::onHours,
            placeholder = stringResource(Res.string.medication_hours_placeholder),
            helper = stringResource(Res.string.medication_hours_help),
            error = if (MedicationError.INTERVAL_REQUIRED in state.errors) stringResource(Res.string.medication_error_hours) else null,
            kind = FieldKind.NUMBER,
        )
        DateField(
            label = stringResource(Res.string.medication_start),
            value = state.startDate?.formatLong(),
            onClick = {
                pickingEnd = false
                picker.launch(state.startDate, max = null)
            },
            error = if (MedicationError.START_REQUIRED in state.errors) stringResource(Res.string.medication_error_start) else null,
        )
        TimeField(
            label = stringResource(Res.string.medication_first_time),
            value = state.firstTime?.formatTime(),
            onClick = { pickTime = true },
            error = if (MedicationError.TIME_REQUIRED in state.errors) stringResource(Res.string.medication_error_time) else null,
        )
        DateField(
            label = stringResource(Res.string.medication_end),
            value = state.endDate?.formatLong(),
            onClick = {
                pickingEnd = true
                picker.launch(state.endDate ?: state.startDate, max = null)
            },
            optional = true,
            error = if (MedicationError.END_BEFORE_START in state.errors) stringResource(Res.string.medication_error_end) else null,
        )
        if (state.endDate != null) TextAction(stringResource(Res.string.medication_clear_end), onClick = { viewModel.onEnd(null) }, icon = BestIdIcons.Close)
        SwitchRow(
            title = stringResource(Res.string.care_form_reminder),
            subtitle = stringResource(Res.string.medication_reminder_help),
            checked = state.reminderEnabled,
            onCheckedChange = viewModel::onReminder,
        )
        if (state.deleteFailed) DeleteFailedCard()
        if (state.isEdit) {
            TextAction(stringResource(Res.string.medication_delete), onClick = { confirmDelete = true }, icon = BestIdIcons.Delete, destructive = true)
        }
    }

    if (pickTime) {
        val initial = state.firstTime ?: LocalTime(8, 0)
        TimeDialog(
            title = stringResource(Res.string.medication_first_time),
            initialHour = initial.hour,
            initialMinute = initial.minute,
            onConfirm = { hour, minute ->
                pickTime = false
                viewModel.onFirstTime(LocalTime(hour, minute))
            },
            onDismiss = { pickTime = false },
        )
    }
    if (confirmDelete) {
        ConfirmSheet(
            title = stringResource(Res.string.medication_delete_title),
            body = stringResource(Res.string.medication_delete_body),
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
