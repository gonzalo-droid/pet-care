package com.bestid.feature.health

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.component.DayProgress
import com.bestid.core.designsystem.component.DoseDay
import com.bestid.core.designsystem.component.DoseGrid
import com.bestid.core.designsystem.component.ErrorState
import com.bestid.core.designsystem.component.FlowScaffold
import com.bestid.core.designsystem.component.InfoCard
import com.bestid.core.designsystem.component.ListRow
import com.bestid.core.designsystem.component.LoadingState
import com.bestid.core.designsystem.component.LocalUndoController
import com.bestid.core.designsystem.component.PlainCard
import com.bestid.core.designsystem.component.SecondaryButton
import com.bestid.core.designsystem.component.palette
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.isLargeFont
import com.bestid.core.domain.schedule.Treatment
import com.bestid.core.domain.usecase.UndoDose
import com.bestid.core.ui.DoseCard
import com.bestid.core.ui.LoadFailedState
import com.bestid.core.ui.SaveFailedCard
import com.bestid.core.ui.avatar
import com.bestid.core.ui.formatHour
import com.bestid.core.ui.formatLong
import com.bestid.core.ui.phoneNumber
import com.bestid.core.ui.rememberCaller
import com.bestid.core.ui.resources.Res as UiRes
import com.bestid.core.ui.resources.action_undo
import com.bestid.core.ui.resources.dose_given_message
import com.bestid.feature.health.resources.Res
import com.bestid.feature.health.resources.health_back
import com.bestid.feature.health.resources.medication_call
import com.bestid.feature.health.resources.medication_day
import com.bestid.feature.health.resources.medication_day_of
import com.bestid.feature.health.resources.medication_dose
import com.bestid.feature.health.resources.medication_doses
import com.bestid.feature.health.resources.medication_doses_of
import com.bestid.feature.health.resources.medication_edit
import com.bestid.feature.health.resources.medication_end
import com.bestid.feature.health.resources.medication_every
import com.bestid.feature.health.resources.medication_finished
import com.bestid.feature.health.resources.medication_frequency
import com.bestid.feature.health.resources.medication_no_advice
import com.bestid.feature.health.resources.medication_no_end
import com.bestid.feature.health.resources.medication_not_found
import com.bestid.feature.health.resources.medication_prescribed
import com.bestid.feature.health.resources.medication_start
import kotlin.time.Duration.Companion.hours
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.parameter.parametersOf

/** Una medicina: la dosis que toca con "Ya se la di", cómo va y lo que indicó la veterinaria. */
@Composable
fun MedicationScreen(
    medicationId: String,
    onClose: () -> Unit,
    onEdit: () -> Unit,
    viewModel: MedicationViewModel = koinViewModel(key = "medication-$medicationId") { parametersOf(medicationId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val giveFailed by viewModel.giveFailed.collectAsStateWithLifecycle()
    val givenDose by viewModel.givenDose.collectAsStateWithLifecycle()
    val undo = LocalUndoController.current
    val undoDose = koinInject<UndoDose>()
    val givenMessage = stringResource(UiRes.string.dose_given_message)
    val undoLabel = stringResource(UiRes.string.action_undo)
    LaunchedEffect(givenDose) {
        givenDose?.let { dose ->
            undo.show(givenMessage, undoLabel) { undoDose(medicationId, dose) }
            viewModel.givenShown()
        }
    }
    val treatment = state.treatment
    val today = state.today
    FlowScaffold(
        title = treatment?.medication?.name,
        onClose = onClose,
        closeIcon = BestIdIcons.ArrowBack,
        closeDescription = stringResource(Res.string.health_back),
        palette = state.pet?.species?.avatar()?.palette(),
        snackbarHostState = undo.hostState,
    ) {
        when {
            state.failed -> LoadFailedState(onRetry = viewModel::retry)
            state.loading -> LoadingState()
            treatment == null || today == null -> ErrorState(stringResource(Res.string.medication_not_found))
            else -> {
                val medication = treatment.medication
                if (treatment.next == null) {
                    InfoCard(icon = BestIdIcons.CheckCircle) {
                        Text(stringResource(Res.string.medication_finished), style = BestIdTheme.typography.bodyStrong)
                    }
                } else {
                    DoseCard(treatment, medication.dose ?: medication.name, today, onGive = viewModel::give)
                }
                if (giveFailed) SaveFailedCard()
                ProgressCard(treatment, today)
                PlainCard {
                    Text(stringResource(Res.string.medication_prescribed), style = BestIdTheme.typography.card, modifier = Modifier.semantics { heading() })
                    medication.dose?.let { ListRow(stringResource(Res.string.medication_dose), it) }
                    ListRow(stringResource(Res.string.medication_frequency), pluralStringResource(Res.plurals.medication_every, medication.everyHours, medication.everyHours))
                    ListRow(stringResource(Res.string.medication_start), medication.start.date.formatLong())
                    ListRow(stringResource(Res.string.medication_end), medication.endDate?.formatLong() ?: stringResource(Res.string.medication_no_end))
                }
                Text(stringResource(Res.string.medication_no_advice), style = BestIdTheme.typography.body, color = BestIdTheme.colors.muted)
                state.vet?.phoneNumber()?.let { number ->
                    val call = rememberCaller()
                    SecondaryButton(stringResource(Res.string.medication_call, state.vet?.name.orEmpty()), onClick = { call(number) }, icon = BestIdIcons.Phone)
                }
                SecondaryButton(stringResource(Res.string.medication_edit), onClick = onEdit, icon = BestIdIcons.Edit)
            }
        }
    }
}

/** "9 de 20 dosis", "Día 5 de 10" y la cuadrícula. */
@Composable
private fun ProgressCard(treatment: Treatment, today: LocalDate) {
    val given = treatment.given.size
    val total = treatment.total
    PlainCard {
        Text(
            if (total != null) stringResource(Res.string.medication_doses_of, given, total) else pluralStringResource(Res.plurals.medication_doses, given, given),
            style = BestIdTheme.typography.subtitle,
        )
        val days = treatment.days
        Text(
            if (days != null) stringResource(Res.string.medication_day_of, treatment.day, days) else stringResource(Res.string.medication_day, treatment.day),
            style = BestIdTheme.typography.body,
            color = BestIdTheme.colors.muted,
        )
        val table = treatment.table(today, if (isLargeFont()) 5 else 10)
        if (table == null) {
            if (days != null) DayProgress(treatment.day, days)
        } else {
            DoseGrid(
                days = table.days.map { DoseDay(it.date.day.toString(), it.marks, isToday = it.date == today) },
                // Con letra grande las horas no entran al lado: ya están en la dosis que toca.
                hours = if (isLargeFont()) emptyList() else table.hours.map { it.formatHour() },
            )
        }
    }
}
