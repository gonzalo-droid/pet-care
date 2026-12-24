package com.bestid.feature.pet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.component.AlertCard
import com.bestid.core.designsystem.component.Badge
import com.bestid.core.designsystem.component.BadgeTone
import com.bestid.core.designsystem.component.DashedButton
import com.bestid.core.designsystem.component.EmptyState
import com.bestid.core.designsystem.component.FieldKind
import com.bestid.core.designsystem.component.FieldLabelText
import com.bestid.core.designsystem.component.FlowScaffold
import com.bestid.core.designsystem.component.FormField
import com.bestid.core.designsystem.component.IconAction
import com.bestid.core.designsystem.component.LoadingState
import com.bestid.core.designsystem.component.NavRow
import com.bestid.core.designsystem.component.PlainCard
import com.bestid.core.designsystem.component.PortionTile
import com.bestid.core.designsystem.component.PrimaryButton
import com.bestid.core.designsystem.component.SecondaryButton
import com.bestid.core.designsystem.component.TextAction
import com.bestid.core.designsystem.component.TimeDialog
import com.bestid.core.designsystem.component.palette
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.isLargeFont
import com.bestid.core.model.Food
import com.bestid.core.ui.LoadFailedState
import com.bestid.core.ui.SaveFailedCard
import com.bestid.core.ui.avatar
import com.bestid.core.ui.formatTime
import com.bestid.feature.pet.resources.Res
import com.bestid.feature.pet.resources.food_add
import com.bestid.feature.pet.resources.food_add_time
import com.bestid.feature.pet.resources.food_amount
import com.bestid.feature.pet.resources.food_amount_placeholder
import com.bestid.feature.pet.resources.food_avoid
import com.bestid.feature.pet.resources.food_avoid_helper
import com.bestid.feature.pet.resources.food_avoid_placeholder
import com.bestid.feature.pet.resources.food_detail
import com.bestid.feature.pet.resources.food_detail_placeholder
import com.bestid.feature.pet.resources.food_edit
import com.bestid.feature.pet.resources.food_empty_body
import com.bestid.feature.pet.resources.food_empty_title
import com.bestid.feature.pet.resources.food_error_name
import com.bestid.feature.pet.resources.food_meals
import com.bestid.feature.pet.resources.food_meals_day
import com.bestid.feature.pet.resources.food_name
import com.bestid.feature.pet.resources.food_name_placeholder
import com.bestid.feature.pet.resources.food_no_advice
import com.bestid.feature.pet.resources.food_notes
import com.bestid.feature.pet.resources.food_per_day
import com.bestid.feature.pet.resources.food_remove
import com.bestid.feature.pet.resources.food_remove_time
import com.bestid.feature.pet.resources.food_save
import com.bestid.feature.pet.resources.food_times
import com.bestid.feature.pet.resources.food_title
import com.bestid.feature.pet.resources.pet_back
import com.bestid.feature.pet.resources.pet_empty_title
import kotlin.time.Clock
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel

/** Comida: qué come, cuánto y a qué hora, y lo que le cae mal. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoodScreen(onClose: () -> Unit, onEdit: () -> Unit, viewModel: FoodViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val food = state.pet?.food
    FlowScaffold(
        title = stringResource(Res.string.food_title),
        onClose = onClose,
        closeIcon = BestIdIcons.ArrowBack,
        closeDescription = stringResource(Res.string.pet_back),
        palette = state.pet?.species?.avatar()?.palette(),
        bottomAction = if (state.pet == null) null else {
            { SecondaryButton(stringResource(if (food == null) Res.string.food_add else Res.string.food_edit), onClick = onEdit, icon = BestIdIcons.Edit) }
        },
    ) {
        when {
            state.failed -> LoadFailedState(onRetry = viewModel::retry)
            state.loading -> LoadingState()
            food == null -> EmptyState(BestIdIcons.Food, stringResource(Res.string.food_empty_title), stringResource(Res.string.food_empty_body))
            else -> {
                PlainCard {
                    Text(food.name, style = BestIdTheme.typography.card, modifier = Modifier.semantics { heading() })
                    food.detail?.let { Text(it, style = BestIdTheme.typography.body, color = BestIdTheme.colors.muted) }
                    food.times.chunked(if (isLargeFont()) 1 else 2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm)) {
                            row.forEach { PortionTile(food.amount, it.formatTime(), Modifier.weight(1f)) }
                        }
                    }
                    val meals = pluralStringResource(Res.plurals.food_meals, food.times.size, food.times.size)
                    val perDay = food.perDay()
                    when {
                        food.times.isEmpty() -> food.amount?.let { Text(it, style = BestIdTheme.typography.bodyStrong) }
                        perDay != null -> Text(stringResource(Res.string.food_per_day, perDay, meals), style = BestIdTheme.typography.body, color = BestIdTheme.colors.muted)
                        else -> Text(stringResource(Res.string.food_meals_day, meals), style = BestIdTheme.typography.body, color = BestIdTheme.colors.muted)
                    }
                }
                val avoid = food.avoid?.split(',')?.map(String::trim)?.filter(String::isNotEmpty).orEmpty()
                if (avoid.isNotEmpty()) {
                    AlertCard {
                        Text(stringResource(Res.string.food_avoid), style = BestIdTheme.typography.bodyStrong)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs), verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
                            avoid.forEach { Badge(it, BadgeTone.NEUTRAL) }
                        }
                    }
                }
                food.notes?.let {
                    PlainCard {
                        Text(stringResource(Res.string.food_notes), style = BestIdTheme.typography.bodyStrong)
                        Text(it, style = BestIdTheme.typography.body)
                    }
                }
                Text(stringResource(Res.string.food_no_advice), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)
            }
        }
    }
}

/** Agregar o editar la ficha de comida. */
@Composable
fun FoodFormScreen(onClose: () -> Unit, onRemoved: () -> Unit, viewModel: FoodFormViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var pickTime by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf(false) }
    LaunchedEffect(state.done) { if (state.done) if (removing) onRemoved() else onClose() }
    FlowScaffold(
        title = stringResource(if (state.isEdit) Res.string.food_edit else Res.string.food_add),
        onClose = onClose,
        confirmDiscard = state.dirty && !state.done,
        bottomAction = {
            if (state.saveFailed) SaveFailedCard()
            PrimaryButton(
                stringResource(Res.string.food_save),
                onClick = {
                    removing = false
                    viewModel.save()
                },
                loading = state.saving,
                enabled = state.petId != null,
            )
        },
    ) {
        when {
            state.loadFailed -> LoadFailedState(onRetry = viewModel::load)
            !state.loaded -> LoadingState()
            state.petId == null -> AlertCard { Text(stringResource(Res.string.pet_empty_title), style = BestIdTheme.typography.body) }
        }
        if (state.petId == null) return@FlowScaffold
        FormField(
            label = stringResource(Res.string.food_name),
            value = state.name,
            onValueChange = viewModel::onName,
            placeholder = stringResource(Res.string.food_name_placeholder),
            error = if (state.nameMissing) stringResource(Res.string.food_error_name) else null,
        )
        FormField(
            label = stringResource(Res.string.food_detail),
            value = state.detail,
            onValueChange = viewModel::onDetail,
            placeholder = stringResource(Res.string.food_detail_placeholder),
            optional = true,
        )
        FormField(
            label = stringResource(Res.string.food_amount),
            value = state.amount,
            onValueChange = viewModel::onAmount,
            placeholder = stringResource(Res.string.food_amount_placeholder),
            helper = stringResource(Res.string.food_no_advice),
            optional = true,
        )
        Column(verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
            FieldLabelText(stringResource(Res.string.food_times), optional = true)
            state.times.forEach { time ->
                val text = time.formatTime()
                NavRow(
                    title = text,
                    icon = BestIdIcons.Clock,
                    trailing = { IconAction(BestIdIcons.Delete, stringResource(Res.string.food_remove_time, text), onClick = { viewModel.removeTime(time) }) },
                )
            }
            DashedButton(stringResource(Res.string.food_add_time), onClick = { pickTime = true })
        }
        FormField(
            label = stringResource(Res.string.food_avoid),
            value = state.avoid,
            onValueChange = viewModel::onAvoid,
            placeholder = stringResource(Res.string.food_avoid_placeholder),
            helper = stringResource(Res.string.food_avoid_helper),
            optional = true,
        )
        FormField(
            label = stringResource(Res.string.food_notes),
            value = state.notes,
            onValueChange = viewModel::onNotes,
            optional = true,
            kind = FieldKind.MULTILINE,
        )
        if (state.isEdit) {
            TextAction(
                stringResource(Res.string.food_remove),
                onClick = {
                    removing = true
                    viewModel.remove()
                },
                icon = BestIdIcons.Delete,
                destructive = true,
            )
        }
    }
    if (pickTime) {
        TimeDialog(
            title = stringResource(Res.string.food_add_time),
            initialHour = 7,
            initialMinute = 0,
            onConfirm = { hour, minute ->
                pickTime = false
                viewModel.addTime(LocalTime(hour, minute))
            },
            onDismiss = { pickTime = false },
        )
    }
}
