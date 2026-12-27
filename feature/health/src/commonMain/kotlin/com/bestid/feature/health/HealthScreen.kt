package com.bestid.feature.health

import com.bestid.core.designsystem.theme.isTightRow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.component.DateTile
import com.bestid.core.designsystem.component.DayProgress
import com.bestid.core.designsystem.component.EmptyState
import com.bestid.core.designsystem.component.ErrorState
import com.bestid.core.designsystem.component.IconDisc
import com.bestid.core.designsystem.component.InfoCard
import com.bestid.core.designsystem.component.LoadingState
import com.bestid.core.designsystem.component.LocalUndoController
import com.bestid.core.designsystem.component.NavRow
import com.bestid.core.designsystem.component.PermissionCard
import com.bestid.core.designsystem.component.PlainCard
import com.bestid.core.designsystem.component.RowsCard
import com.bestid.core.designsystem.component.SectionTitle
import com.bestid.core.designsystem.component.SmallButton
import com.bestid.core.designsystem.component.Sparkline
import com.bestid.core.designsystem.component.TabHeader
import com.bestid.core.designsystem.component.TextAction
import com.bestid.core.designsystem.component.centeredMaxWidth
import com.bestid.core.designsystem.component.palette
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.isLargeFont
import com.bestid.core.domain.port.NotificationPermission
import com.bestid.core.domain.schedule.Treatment
import com.bestid.core.domain.usecase.UndoCareDone
import com.bestid.core.model.CareTask
import com.bestid.core.model.Sex
import com.bestid.core.navigation.CareEditRoute
import com.bestid.core.navigation.HealthLogRoute
import com.bestid.core.navigation.MedicationEditRoute
import com.bestid.core.navigation.MedicationRoute
import com.bestid.core.navigation.Route
import com.bestid.core.navigation.WeightsRoute
import com.bestid.core.platform.notification.rememberNotificationPermissionRequester
import com.bestid.core.ui.SaveFailedCard
import com.bestid.core.ui.avatar
import com.bestid.core.ui.daysText
import com.bestid.core.ui.displayName
import com.bestid.core.ui.displayTitle
import com.bestid.core.ui.formatDayAndTime
import com.bestid.core.ui.formatLong
import com.bestid.core.ui.formatMonthShort
import com.bestid.core.ui.formatWeight
import com.bestid.core.ui.resources.Res as UiRes
import com.bestid.core.ui.resources.action_undo
import com.bestid.core.ui.resources.care_done_message
import com.bestid.core.ui.resources.care_done_today
import com.bestid.core.ui.resources.day_today
import com.bestid.core.ui.resources.dose_next
import com.bestid.core.ui.resources.state_load_error
import com.bestid.feature.health.resources.Res
import com.bestid.feature.health.resources.health_add_care
import com.bestid.feature.health.resources.health_add_pet
import com.bestid.feature.health.resources.health_care_edit
import com.bestid.feature.health.resources.health_care_empty_body
import com.bestid.feature.health.resources.health_care_empty_title
import com.bestid.feature.health.resources.health_care_in_days
import com.bestid.feature.health.resources.health_care_last
import com.bestid.feature.health.resources.health_care_no_date
import com.bestid.feature.health.resources.health_care_overdue
import com.bestid.feature.health.resources.health_finished
import com.bestid.feature.health.resources.health_finished_on
import com.bestid.feature.health.resources.health_last_event
import com.bestid.feature.health.resources.health_no_pet_body
import com.bestid.feature.health.resources.health_no_pet_title
import com.bestid.feature.health.resources.health_offline_note
import com.bestid.feature.health.resources.health_permission_ask_body
import com.bestid.feature.health.resources.health_permission_body
import com.bestid.feature.health.resources.health_permission_enable
import com.bestid.feature.health.resources.health_permission_title
import com.bestid.feature.health.resources.health_record
import com.bestid.feature.health.resources.health_tab_care
import com.bestid.feature.health.resources.health_tab_weight
import com.bestid.feature.health.resources.health_title
import com.bestid.feature.health.resources.health_treatment
import com.bestid.feature.health.resources.health_treatment_none
import com.bestid.feature.health.resources.health_weight_none
import com.bestid.feature.health.resources.log_cycle
import com.bestid.feature.health.resources.log_cycle_hint
import com.bestid.feature.health.resources.log_history
import com.bestid.feature.health.resources.log_history_hint
import com.bestid.feature.health.resources.log_symptoms
import com.bestid.feature.health.resources.log_symptoms_hint
import com.bestid.feature.health.resources.medication_add
import com.bestid.feature.health.resources.medication_day_of
import com.bestid.feature.health.resources.medication_open
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel

/** Salud (S1): en tratamiento, cuidados y su registro (peso, historial, síntomas y celo). */
@Composable
fun HealthScreen(
    onNavigate: (Route) -> Unit,
    onAddPet: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HealthViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val actionFailed by viewModel.actionFailed.collectAsStateWithLifecycle()
    val undo = LocalUndoController.current
    val undoCareDone = koinInject<UndoCareDone>()
    val doneCare by viewModel.doneCare.collectAsStateWithLifecycle()
    val doneMessage = stringResource(UiRes.string.care_done_message)
    val undoLabel = stringResource(UiRes.string.action_undo)

    LifecycleResumeEffect(Unit) {
        viewModel.refreshPermission()
        onPauseOrDispose { }
    }
    LaunchedEffect(doneCare) {
        doneCare?.let { previous ->
            undo.show(doneMessage, undoLabel) { undoCareDone(previous) }
            viewModel.doneShown()
        }
    }

    val pet = state.pet
    val today = state.today
    when {
        state.loading -> LoadingState(modifier = modifier.fillMaxSize())
        state.failed -> ErrorState(stringResource(UiRes.string.state_load_error), modifier = modifier.fillMaxSize(), onRetry = viewModel::retry)
        pet == null || today == null -> Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            EmptyState(
                illustration = BestIdIcons.Health,
                title = stringResource(Res.string.health_no_pet_title),
                body = stringResource(Res.string.health_no_pet_body),
                actionText = stringResource(Res.string.health_add_pet),
                onAction = onAddPet,
            )
        }
        else -> Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            val palette = pet.species.avatar().palette()
            TabHeader(stringResource(Res.string.health_title), palette)
            Column(
                modifier = Modifier.centeredMaxWidth().padding(horizontal = BestIdTheme.spacing.screen, vertical = BestIdTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm),
            ) {
                if (actionFailed) SaveFailedCard()
                RemindersCard(state, viewModel::refreshPermission)
                val (active, finished) = state.treatments.partition { it.next != null }
                SectionHeader(stringResource(Res.string.health_treatment), stringResource(Res.string.medication_add)) { onNavigate(MedicationEditRoute()) }
                if (active.isEmpty()) {
                    Text(stringResource(Res.string.health_treatment_none), style = BestIdTheme.typography.body, color = BestIdTheme.colors.muted)
                }
                active.forEach { TreatmentCard(it, today, onClick = { onNavigate(MedicationRoute(it.medication.id)) }) }

                SectionHeader(stringResource(Res.string.health_tab_care), stringResource(Res.string.health_add_care)) { onNavigate(CareEditRoute()) }
                if (state.cares.isEmpty()) {
                    PlainCard {
                        Text(stringResource(Res.string.health_care_empty_title), style = BestIdTheme.typography.bodyStrong)
                        Text(stringResource(Res.string.health_care_empty_body), style = BestIdTheme.typography.body, color = BestIdTheme.colors.muted)
                    }
                } else {
                    RowsCard(
                        *state.cares.map<CareTask, @Composable () -> Unit> { care ->
                            { CareRow(care, today, palette.ground, onOpen = { onNavigate(CareEditRoute(care.id)) }, onDone = { viewModel.markDone(care.id) }) }
                        }.toTypedArray(),
                    )
                }

                SectionTitle(stringResource(Res.string.health_record, pet.name))
                RecordRows(state, onNavigate)
                if (finished.isNotEmpty()) {
                    SectionTitle(stringResource(Res.string.health_finished))
                    RowsCard(
                        *finished.map<Treatment, @Composable () -> Unit> { treatment ->
                            {
                                NavRow(
                                    title = treatment.medication.name,
                                    subtitle = treatment.medication.endDate?.let { stringResource(Res.string.health_finished_on, it.formatLong()) },
                                    icon = BestIdIcons.Medicine,
                                    onClick = { onNavigate(MedicationRoute(treatment.medication.id)) },
                                )
                            }
                        }.toTypedArray(),
                    )
                }
                if (state.hasReminders) {
                    InfoCard(icon = BestIdIcons.Notifications) {
                        Text(stringResource(Res.string.health_offline_note), style = BestIdTheme.typography.body)
                    }
                }
            }
        }
    }
}

private val HealthState.hasReminders: Boolean
    get() = cares.any { it.reminderEnabled } || treatments.any { it.next != null && it.medication.reminderEnabled }

/** Hay algo con aviso y el sistema no deja avisar: se ofrece activarlo. */
@Composable
private fun RemindersCard(state: HealthState, onResult: () -> Unit) {
    val requester = rememberNotificationPermissionRequester { onResult() }
    if (!state.hasReminders) return
    if (state.permission == NotificationPermission.DENIED) {
        PermissionCard(
            title = stringResource(Res.string.health_permission_title),
            body = stringResource(Res.string.health_permission_body),
            onOpenSettings = requester::openSettings,
        )
    } else if (state.permission == NotificationPermission.NOT_DETERMINED) {
        PermissionCard(
            title = stringResource(Res.string.health_permission_title),
            body = stringResource(Res.string.health_permission_ask_body),
            onOpenSettings = requester::request,
            actionText = stringResource(Res.string.health_permission_enable),
        )
    }
}

/** Título de sección con su "Agregar…" al lado; debajo, con letra grande. */
@Composable
private fun SectionHeader(title: String, action: String, onAction: () -> Unit) {
    if (isLargeFont()) {
        Column {
            SectionTitle(title)
            TextAction(action, onClick = onAction, icon = BestIdIcons.Add)
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(title, Modifier.weight(1f))
            TextAction(action, onClick = onAction, icon = BestIdIcons.Add)
        }
    }
}

@Composable
private fun TreatmentCard(treatment: Treatment, today: LocalDate, onClick: () -> Unit) {
    val days = treatment.days
    PlainCard(onClick = onClick, onClickLabel = stringResource(Res.string.medication_open), showChevron = true) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm)) {
            IconDisc(BestIdIcons.Medicine)
            Column(Modifier.weight(1f)) {
                Text(treatment.medication.name, style = BestIdTheme.typography.card)
                treatment.next?.let {
                    Text(
                        stringResource(UiRes.string.dose_next, it.at.formatDayAndTime(today, inSentence = true)),
                        style = BestIdTheme.typography.body,
                        color = BestIdTheme.colors.muted,
                    )
                }
            }
        }
        if (days != null) {
            DayProgress(treatment.day, days)
            Text(stringResource(Res.string.medication_day_of, treatment.day, days), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)
        }
    }
}

@Composable
private fun CareRow(care: CareTask, today: LocalDate, tint: Color, onOpen: () -> Unit, onDone: () -> Unit) {
    val next = care.nextDate
    val days = next?.let { today.daysUntil(it) }
    // Solo la parte de la izquierda abre el cuidado: "Hecho hoy" queda aparte, sin toques cruzados.
    val open: @Composable (Modifier) -> Unit = { m ->
        Row(
            modifier = m
                .clip(BestIdTheme.shapes.field)
                .clickable(onClickLabel = stringResource(Res.string.health_care_edit), role = Role.Button, onClick = onOpen)
                .semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm),
        ) {
            if (next == null) {
                IconDisc(BestIdIcons.Care)
            } else {
                DateTile(next.day.toString(), next.formatMonthShort(), next.formatLong(), tint = tint)
            }
            Column(Modifier.weight(1f)) {
                Text(care.displayName(), style = BestIdTheme.typography.bodyStrong)
                Text(
                    when {
                        days == null -> care.lastDate?.let { stringResource(Res.string.health_care_last, it.formatLong()) }
                            ?: stringResource(Res.string.health_care_no_date)
                        days == 0 -> stringResource(UiRes.string.day_today)
                        days > 0 -> stringResource(Res.string.health_care_in_days, daysText(days))
                        else -> stringResource(Res.string.health_care_overdue, daysText(-days))
                    },
                    style = BestIdTheme.typography.support,
                    color = if (days != null && days < 0) BestIdTheme.colors.error else BestIdTheme.colors.muted,
                )
            }
        }
    }
    val done: @Composable () -> Unit = {
        if (care.lastDate != today) SmallButton(stringResource(UiRes.string.care_done_today), onClick = onDone, tinted = true)
    }
    if (isTightRow()) {
        Column(verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
            open(Modifier.fillMaxWidth())
            done()
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
            open(Modifier.weight(1f))
            done()
        }
    }
}

/** Peso, historial, síntomas y celo: cada fila dice lo último que se anotó. */
@Composable
private fun RecordRows(state: HealthState, onNavigate: (Route) -> Unit) {
    @Composable
    fun last(group: HealthLogGroup, empty: String): String =
        state.events.firstOrNull { it.kind in group.kinds }?.let { stringResource(Res.string.health_last_event, it.displayTitle(), it.date.formatLong()) } ?: empty
    RowsCard(
        {
            val weight = state.weights.lastOrNull()
            NavRow(
                title = stringResource(Res.string.health_tab_weight),
                subtitle = weight?.let { formatWeight(it.grams) } ?: stringResource(Res.string.health_weight_none),
                icon = BestIdIcons.Weight,
                onClick = { onNavigate(WeightsRoute) },
                trailing = if (state.weights.size < 2) null else {
                    { Sparkline(state.weights.takeLast(12).map { it.grams }) }
                },
            )
        },
        {
            NavRow(
                title = stringResource(Res.string.log_history),
                subtitle = last(HealthLogGroup.HISTORY, stringResource(Res.string.log_history_hint)),
                icon = BestIdIcons.Visit,
                onClick = { onNavigate(HealthLogRoute(HealthLogGroup.HISTORY.name)) },
            )
        },
        {
            NavRow(
                title = stringResource(Res.string.log_symptoms),
                subtitle = last(HealthLogGroup.SYMPTOMS, stringResource(Res.string.log_symptoms_hint)),
                icon = BestIdIcons.Symptom,
                onClick = { onNavigate(HealthLogRoute(HealthLogGroup.SYMPTOMS.name)) },
            )
        },
        if (state.pet?.sex == Sex.MALE) null else {
            {
                NavRow(
                    title = stringResource(Res.string.log_cycle),
                    subtitle = last(HealthLogGroup.CYCLE, stringResource(Res.string.log_cycle_hint)),
                    icon = BestIdIcons.Cycle,
                    onClick = { onNavigate(HealthLogRoute(HealthLogGroup.CYCLE.name)) },
                )
            }
        },
    )
}
