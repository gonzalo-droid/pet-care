package com.bestid.feature.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.component.ChipChoice
import com.bestid.core.designsystem.component.EmptyState
import com.bestid.core.designsystem.component.FlowScaffold
import com.bestid.core.designsystem.component.InfoCard
import com.bestid.core.designsystem.component.LoadingState
import com.bestid.core.designsystem.component.LocalUndoController
import com.bestid.core.designsystem.component.PlainCard
import com.bestid.core.designsystem.component.PrimaryButton
import com.bestid.core.designsystem.component.SectionTitle
import com.bestid.core.designsystem.component.TimelineItem
import com.bestid.core.designsystem.component.palette
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.model.HealthEvent
import com.bestid.core.model.HealthEventKind
import com.bestid.core.ui.LoadFailedState
import com.bestid.core.ui.avatar
import com.bestid.core.ui.displayTitle
import com.bestid.core.ui.formatLong
import com.bestid.core.ui.formatMonthShort
import com.bestid.core.ui.icon
import com.bestid.core.ui.label
import com.bestid.feature.health.resources.Res
import com.bestid.feature.health.resources.health_back
import com.bestid.feature.health.resources.log_add_cycle
import com.bestid.feature.health.resources.log_add_history
import com.bestid.feature.health.resources.log_add_symptom
import com.bestid.feature.health.resources.log_all
import com.bestid.feature.health.resources.log_cycle
import com.bestid.feature.health.resources.log_cycle_empty
import com.bestid.feature.health.resources.log_empty_filter
import com.bestid.feature.health.resources.log_empty_title
import com.bestid.feature.health.resources.log_history
import com.bestid.feature.health.resources.log_history_empty
import com.bestid.feature.health.resources.log_open
import com.bestid.feature.health.resources.log_photos
import com.bestid.feature.health.resources.log_symptoms
import com.bestid.feature.health.resources.log_symptoms_empty
import com.bestid.feature.health.resources.log_symptoms_info
import com.bestid.feature.health.resources.log_until
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.parameter.parametersOf

/** Historial médico, síntomas o celo y gestación: por año, sobre la correa. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HealthLogScreen(
    group: HealthLogGroup,
    onClose: () -> Unit,
    onAdd: (HealthEventKind) -> Unit,
    onOpen: (String) -> Unit,
    viewModel: HealthLogViewModel = koinViewModel(key = "health-log-$group") { parametersOf(group) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf<HealthEventKind?>(null) }
    val pet = state.pet
    val palette = pet?.species?.avatar()?.palette()
    FlowScaffold(
        title = stringResource(
            when (group) {
                HealthLogGroup.HISTORY -> Res.string.log_history
                HealthLogGroup.SYMPTOMS -> Res.string.log_symptoms
                HealthLogGroup.CYCLE -> Res.string.log_cycle
            },
        ),
        onClose = onClose,
        closeIcon = BestIdIcons.ArrowBack,
        closeDescription = stringResource(Res.string.health_back),
        palette = palette,
        snackbarHostState = LocalUndoController.current.hostState,
        bottomAction = if (pet == null) null else {
            {
                PrimaryButton(
                    stringResource(
                        when (group) {
                            HealthLogGroup.HISTORY -> Res.string.log_add_history
                            HealthLogGroup.SYMPTOMS -> Res.string.log_add_symptom
                            HealthLogGroup.CYCLE -> Res.string.log_add_cycle
                        },
                    ),
                    onClick = { onAdd(filter ?: group.kinds.first()) },
                    icon = BestIdIcons.Add,
                )
            }
        },
    ) {
        if (state.failed || state.loading || pet == null || palette == null) {
            when {
                state.failed -> LoadFailedState(onRetry = viewModel::retry)
                state.loading -> LoadingState()
                else -> NoPetCard()
            }
            return@FlowScaffold
        }
        if (group == HealthLogGroup.SYMPTOMS) {
            InfoCard { Text(stringResource(Res.string.log_symptoms_info), style = BestIdTheme.typography.body) }
        }
        if (state.events.isEmpty()) {
            EmptyState(
                illustration = group.kinds.first().icon,
                title = stringResource(Res.string.log_empty_title),
                body = stringResource(
                    when (group) {
                        HealthLogGroup.HISTORY -> Res.string.log_history_empty
                        HealthLogGroup.SYMPTOMS -> Res.string.log_symptoms_empty
                        HealthLogGroup.CYCLE -> Res.string.log_cycle_empty
                    },
                ),
            )
            return@FlowScaffold
        }
        // Solo los tipos que ya tienen algo, y solo si hay más de uno: un filtro que no cambia nada no ayuda.
        val kinds = group.kinds.filter { kind -> kind == filter || state.events.any { it.kind == kind } }
        if (kinds.size > 1) {
            FlowRow(
                modifier = Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
                verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
            ) {
                ChipChoice(stringResource(Res.string.log_all), filter == null, onSelect = { filter = null })
                kinds.forEach { kind ->
                    ChipChoice(stringResource(kind.label()), filter == kind, onSelect = { filter = kind })
                }
            }
        }
        val shown = state.events.filter { filter == null || it.kind == filter }
        if (shown.isEmpty()) Text(stringResource(Res.string.log_empty_filter), style = BestIdTheme.typography.body, color = BestIdTheme.colors.muted)
        shown.groupBy { it.date.year }.forEach { (year, events) ->
            SectionTitle(year.toString())
            Column {
                events.forEachIndexed { index, event ->
                    TimelineItem(
                        day = event.date.day.toString(),
                        month = event.date.formatMonthShort(),
                        dateDescription = event.date.formatLong(),
                        strap = palette.strap,
                        tint = palette.ground,
                        last = index == events.lastIndex,
                    ) { EventCard(event, onClick = { onOpen(event.id) }) }
                }
            }
        }
    }
}

@Composable
private fun EventCard(event: HealthEvent, onClick: () -> Unit) {
    PlainCard(onClick = onClick, onClickLabel = stringResource(Res.string.log_open), showChevron = true) {
        if (event.title != null) Text(stringResource(event.kind.label()), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)
        Text(event.displayTitle(), style = BestIdTheme.typography.bodyStrong)
        event.endDate?.let { Text(stringResource(Res.string.log_until, it.formatLong()), style = BestIdTheme.typography.body, color = BestIdTheme.colors.muted) }
        event.notes?.let { Text(it, style = BestIdTheme.typography.body, color = BestIdTheme.colors.muted, maxLines = 3, overflow = TextOverflow.Ellipsis) }
        if (event.photoIds.isNotEmpty()) {
            Text(
                pluralStringResource(Res.plurals.log_photos, event.photoIds.size, event.photoIds.size),
                style = BestIdTheme.typography.support,
                color = BestIdTheme.colors.muted,
            )
        }
    }
}
