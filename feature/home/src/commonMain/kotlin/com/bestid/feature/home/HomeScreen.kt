package com.bestid.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.component.AdaptivePair
import com.bestid.core.designsystem.component.CollarTag
import com.bestid.core.designsystem.component.DateTile
import com.bestid.core.designsystem.component.EmptyCollarTag
import com.bestid.core.designsystem.component.EmptyState
import com.bestid.core.designsystem.component.ErrorState
import com.bestid.core.designsystem.component.LoadingState
import com.bestid.core.designsystem.component.LocalUndoController
import com.bestid.core.designsystem.component.PermissionCard
import com.bestid.core.designsystem.component.PetHero
import com.bestid.core.designsystem.component.PlainCard
import com.bestid.core.designsystem.component.PrimaryButton
import com.bestid.core.designsystem.component.ReviewStrip
import com.bestid.core.designsystem.component.SecondaryButton
import com.bestid.core.designsystem.component.SectionTitle
import com.bestid.core.designsystem.component.StatCard
import com.bestid.core.designsystem.component.TextAction
import com.bestid.core.designsystem.component.centeredMaxWidth
import com.bestid.core.designsystem.component.palette
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.domain.usecase.UndoCareDone
import com.bestid.core.domain.usecase.UndoDose
import com.bestid.core.model.VaccineType
import com.bestid.core.platform.notification.rememberNotificationPermissionRequester
import com.bestid.core.ui.DoseCard
import com.bestid.core.ui.SaveFailedCard
import com.bestid.core.ui.avatar
import com.bestid.core.ui.daysText
import com.bestid.core.ui.displayName
import com.bestid.core.ui.formatLong
import com.bestid.core.ui.formatMonthShort
import com.bestid.core.ui.formatWeight
import com.bestid.core.ui.resources.Res as UiRes
import com.bestid.core.ui.resources.action_undo
import com.bestid.core.ui.resources.care_done_message
import com.bestid.core.ui.resources.care_done_today
import com.bestid.core.ui.resources.dose_given_message
import com.bestid.core.ui.resources.state_load_error
import com.bestid.core.ui.vaccineNames
import com.bestid.feature.home.resources.Res
import com.bestid.feature.home.resources.home_add_pet
import com.bestid.feature.home.resources.home_add_vaccine
import com.bestid.feature.home.resources.home_add_weight
import com.bestid.feature.home.resources.home_confirm
import com.bestid.feature.home.resources.home_days_late
import com.bestid.feature.home.resources.home_days_overdue_unit
import com.bestid.feature.home.resources.home_days_unit
import com.bestid.feature.home.resources.home_due_lead
import com.bestid.feature.home.resources.home_due_today_lead
import com.bestid.feature.home.resources.home_empty_body
import com.bestid.feature.home.resources.home_empty_title
import com.bestid.feature.home.resources.home_in_days
import com.bestid.feature.home.resources.home_last_vaccine
import com.bestid.feature.home.resources.home_later
import com.bestid.feature.home.resources.home_next_a11y
import com.bestid.feature.home.resources.home_next_a11y_overdue
import com.bestid.feature.home.resources.home_next_a11y_today
import com.bestid.feature.home.resources.home_next_a11y_unconfirmed
import com.bestid.feature.home.resources.home_no_date
import com.bestid.feature.home.resources.home_no_next
import com.bestid.feature.home.resources.home_no_next_body
import com.bestid.feature.home.resources.home_none
import com.bestid.feature.home.resources.home_open_detail
import com.bestid.feature.home.resources.home_open_vaccine
import com.bestid.feature.home.resources.home_overdue_date
import com.bestid.feature.home.resources.home_overdue_lead
import com.bestid.feature.home.resources.home_permission_ask_body
import com.bestid.feature.home.resources.home_permission_body
import com.bestid.feature.home.resources.home_permission_enable
import com.bestid.feature.home.resources.home_permission_title
import com.bestid.feature.home.resources.home_register_vaccine
import com.bestid.feature.home.resources.home_start
import com.bestid.feature.home.resources.home_today
import com.bestid.feature.home.resources.home_vaccine_fallback
import com.bestid.feature.home.resources.home_weight
import com.bestid.feature.home.resources.home_year_to_confirm
import com.bestid.feature.home.resources.home_year_unreadable
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel

/** Inicio (H1): la mascota con su placa, qué le toca, lo que sigue, su última vacuna y su peso. */
@Composable
fun HomeScreen(
    onOpenRecord: (String) -> Unit,
    onEditRecord: (String) -> Unit,
    onAddRecord: () -> Unit,
    onAddPet: () -> Unit,
    onOpenCare: (String) -> Unit,
    onOpenMedication: (String) -> Unit,
    onAddWeight: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val actionFailed by viewModel.actionFailed.collectAsStateWithLifecycle()
    val requester = rememberNotificationPermissionRequester { viewModel.refreshPermission() }
    LifecycleResumeEffect(Unit) {
        viewModel.refreshPermission()
        onPauseOrDispose { }
    }
    val undo = LocalUndoController.current
    val undoCareDone = koinInject<UndoCareDone>()
    val doneCare by viewModel.doneCare.collectAsStateWithLifecycle()
    val doneMessage = stringResource(UiRes.string.care_done_message)
    val undoLabel = stringResource(UiRes.string.action_undo)
    LaunchedEffect(doneCare) {
        doneCare?.let { previous ->
            undo.show(doneMessage, undoLabel) { undoCareDone(previous) }
            viewModel.doneShown()
        }
    }
    val undoDose = koinInject<UndoDose>()
    val givenDose by viewModel.givenDose.collectAsStateWithLifecycle()
    val givenMessage = stringResource(UiRes.string.dose_given_message)
    LaunchedEffect(givenDose) {
        givenDose?.let { (medicationId, dose) ->
            undo.show(givenMessage, undoLabel) { undoDose(medicationId, dose) }
            viewModel.givenShown()
        }
    }
    val pet = state.pet
    when {
        state.loading -> LoadingState(modifier = modifier.fillMaxSize())
        state.failed -> ErrorState(stringResource(UiRes.string.state_load_error), modifier = modifier.fillMaxSize(), onRetry = viewModel::retry)
        pet == null -> Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            EmptyState(
                illustration = BestIdIcons.Pets,
                title = stringResource(Res.string.home_empty_title),
                body = stringResource(Res.string.home_empty_body),
                actionText = stringResource(Res.string.home_add_pet),
                onAction = onAddPet,
            )
        }
        else -> Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            val next = state.agenda.firstOrNull()
            val isDue = next != null && next.daysLeft <= 0
            val open: (Upcoming) -> Unit = {
                when (it) {
                    is Upcoming.Vaccine -> onOpenRecord(it.record.id)
                    is Upcoming.Care -> onOpenCare(it.task.id)
                }
            }
            PetHero(pet.species.avatar(), pet.photoPath) {
                if (next == null) EmptyCollarTag(stringResource(Res.string.home_no_date)) else DueTag(next.daysLeft)
            }
            Column(
                modifier = Modifier
                    .centeredMaxWidth()
                    .padding(horizontal = BestIdTheme.spacing.screen, vertical = BestIdTheme.spacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm),
            ) {
                if (next == null) {
                    Text(
                        if (state.vaccineCount == 0) stringResource(Res.string.home_start, pet.name) else stringResource(Res.string.home_no_next),
                        style = BestIdTheme.typography.title,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        stringResource(Res.string.home_no_next_body),
                        style = BestIdTheme.typography.body,
                        color = BestIdTheme.colors.muted,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    NextHeadline(next, pet.name, state.types)
                    if (next is Upcoming.Vaccine && !next.record.nextDateConfirmed) {
                        ReviewStrip(
                            text = stringResource(Res.string.home_year_unreadable),
                            actionText = stringResource(Res.string.home_confirm),
                            onAction = { onEditRecord(next.record.id) },
                        )
                    }
                }
                when {
                    next == null -> PrimaryButton(stringResource(Res.string.home_add_vaccine), onClick = onAddRecord, icon = BestIdIcons.Add)
                    isDue && next is Upcoming.Care ->
                        PrimaryButton(stringResource(UiRes.string.care_done_today), onClick = { viewModel.markDone(next.task.id) }, icon = BestIdIcons.Check)
                    isDue -> PrimaryButton(stringResource(Res.string.home_register_vaccine), onClick = onAddRecord, icon = BestIdIcons.Vaccines)
                }
                if (actionFailed) SaveFailedCard()
                if (next != null) TextAction(stringResource(Res.string.home_open_detail), onClick = { open(next) })

                state.today?.let { today ->
                    state.doses.forEach { treatment ->
                        val medication = treatment.medication
                        DoseCard(
                            treatment,
                            title = medication.name,
                            subtitle = medication.dose,
                            today = today,
                            onGive = { viewModel.give(medication.id, it) },
                            onClick = { onOpenMedication(medication.id) },
                        )
                    }
                }

                if (state.remindersBlocked) {
                    PermissionCard(
                        title = stringResource(Res.string.home_permission_title),
                        body = stringResource(Res.string.home_permission_body),
                        onOpenSettings = requester::openSettings,
                    )
                } else if (state.remindersNotAsked) {
                    PermissionCard(
                        title = stringResource(Res.string.home_permission_title),
                        body = stringResource(Res.string.home_permission_ask_body),
                        onOpenSettings = requester::request,
                        actionText = stringResource(Res.string.home_permission_enable),
                    )
                }

                val later = state.agenda.drop(1).take(LATER_ROWS)
                if (later.isNotEmpty()) {
                    SectionTitle(stringResource(Res.string.home_later), Modifier.fillMaxWidth())
                    val tint = pet.species.avatar().palette().ground
                    PlainCard { later.forEach { LaterRow(it, state.types, tint, onClick = { open(it) }) } }
                }

                val last = state.lastRecord
                val weight = state.lastWeight
                AdaptivePair(
                    first = { cardModifier ->
                        StatCard(
                            icon = BestIdIcons.Vaccines,
                            label = stringResource(Res.string.home_last_vaccine),
                            value = last?.applicationDate?.formatLong() ?: stringResource(Res.string.home_none),
                            detail = last?.typeIds?.vaccineNames(state.types),
                            onClick = last?.let { { onOpenRecord(it.id) } },
                            onClickLabel = stringResource(Res.string.home_open_vaccine),
                            actionText = if (last == null) stringResource(Res.string.home_add_vaccine) else null,
                            onAction = if (last == null) onAddRecord else null,
                            modifier = cardModifier,
                        )
                    },
                    second = { cardModifier ->
                        StatCard(
                            icon = BestIdIcons.Weight,
                            label = stringResource(Res.string.home_weight),
                            value = weight?.let { formatWeight(it.grams) } ?: stringResource(Res.string.home_none),
                            detail = weight?.date?.formatLong(),
                            actionText = if (weight == null) stringResource(Res.string.home_add_weight) else null,
                            onAction = if (weight == null) onAddWeight else null,
                            modifier = cardModifier,
                        )
                    },
                )
                // Con la vacuna atrasada o sin fecha, el botón de arriba ya abre el mismo formulario.
                when {
                    next == null || (isDue && next is Upcoming.Vaccine) -> Unit
                    isDue -> SecondaryButton(stringResource(Res.string.home_add_vaccine), onClick = onAddRecord, icon = BestIdIcons.Add)
                    else -> PrimaryButton(stringResource(Res.string.home_add_vaccine), onClick = onAddRecord, icon = BestIdIcons.Add)
                }
            }
        }
    }
}

/** Filas de "Lo que sigue": el resto está en Cartilla y en Salud. */
private const val LATER_ROWS = 3

/** La placa del collar con los días que faltan, "Hoy" o los días de atraso en rojo. */
@Composable
private fun DueTag(daysLeft: Int) = when {
    daysLeft == 0 -> CollarTag(stringResource(Res.string.home_today), "")
    daysLeft > 0 -> CollarTag(daysLeft.toString(), pluralStringResource(Res.plurals.home_days_unit, daysLeft))
    else -> CollarTag((-daysLeft).toString(), pluralStringResource(Res.plurals.home_days_overdue_unit, -daysLeft), overdue = true)
}

@Composable
private fun Upcoming.label(types: Map<String, VaccineType>): String = when (this) {
    is Upcoming.Vaccine -> record.nextDateLabel
        ?: record.typeIds.vaccineNames(types).ifEmpty { stringResource(Res.string.home_vaccine_fallback) }
    is Upcoming.Care -> task.displayName()
}

/** "A Lilith le toca / Triple felina / 21 dic 2026". Se lee como una sola frase, con los días de la placa. */
@Composable
private fun NextHeadline(next: Upcoming, petName: String, types: Map<String, VaccineType>) {
    val name = next.label(types)
    val date = next.date.formatLong()
    val lead = when {
        next.daysLeft < 0 -> Res.string.home_overdue_lead
        next.daysLeft == 0 -> Res.string.home_due_today_lead
        else -> Res.string.home_due_lead
    }
    val spoken = when {
        next.daysLeft == 0 -> stringResource(Res.string.home_next_a11y_today, name, date)
        next.daysLeft < 0 -> stringResource(Res.string.home_next_a11y_overdue, name, date, daysText(-next.daysLeft))
        else -> stringResource(Res.string.home_next_a11y, name, date, daysText(next.daysLeft))
    }
    val unconfirmed = next is Upcoming.Vaccine && !next.record.nextDateConfirmed
    val a11y = if (unconfirmed) stringResource(Res.string.home_next_a11y_unconfirmed, spoken) else spoken
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {
            heading()
            contentDescription = a11y
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(lead, petName), style = BestIdTheme.typography.bodyStrong, color = BestIdTheme.colors.muted, textAlign = TextAlign.Center)
        Text(name, style = BestIdTheme.typography.title, textAlign = TextAlign.Center)
        Text(
            if (next.daysLeft < 0) stringResource(Res.string.home_overdue_date, date) else date,
            style = BestIdTheme.typography.body,
            color = BestIdTheme.colors.muted,
            textAlign = TextAlign.Center,
        )
    }
}

/** Fila de "Lo que sigue": la fecha en una medalla, qué es y cuánto falta. */
@Composable
private fun LaterRow(due: Upcoming, types: Map<String, VaccineType>, tint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BestIdTheme.shapes.field)
            .clickable(role = Role.Button, onClickLabel = stringResource(Res.string.home_open_detail), onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm),
    ) {
        val unconfirmed = due is Upcoming.Vaccine && !due.record.nextDateConfirmed
        DateTile(due.date.day.toString(), due.date.formatMonthShort(), due.date.formatLong(), review = unconfirmed, tint = tint)
        Column(Modifier.weight(1f)) {
            Text(due.label(types), style = BestIdTheme.typography.bodyStrong)
            val whenText = when {
                due.daysLeft == 0 -> stringResource(Res.string.home_today)
                due.daysLeft < 0 -> stringResource(Res.string.home_days_late, daysText(-due.daysLeft))
                else -> stringResource(Res.string.home_in_days, daysText(due.daysLeft))
            }
            Text(
                if (unconfirmed) stringResource(Res.string.home_year_to_confirm, whenText) else whenText,
                style = BestIdTheme.typography.support,
                color = if (due.daysLeft < 0) BestIdTheme.colors.error else BestIdTheme.colors.muted,
            )
        }
        Icon(painterResource(BestIdIcons.ChevronRight), contentDescription = null, tint = BestIdTheme.colors.muted)
    }
}
