package com.bestid.feature.cartilla

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.component.AlbumSticker
import com.bestid.core.designsystem.component.Badge
import com.bestid.core.designsystem.component.BadgeTone
import com.bestid.core.designsystem.component.EmptyState
import com.bestid.core.designsystem.component.ErrorState
import com.bestid.core.designsystem.component.Eyebrow
import com.bestid.core.designsystem.component.LoadingState
import com.bestid.core.designsystem.component.PlainCard
import com.bestid.core.designsystem.component.PrimaryButton
import com.bestid.core.designsystem.component.SecondaryButton
import com.bestid.core.designsystem.component.StickerSlot
import com.bestid.core.designsystem.component.TabHeader
import com.bestid.core.designsystem.component.centeredMaxWidth
import com.bestid.core.designsystem.component.palette
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.isLargeFont
import com.bestid.core.domain.schedule.NextDue
import com.bestid.core.domain.usecase.groupedByYear
import com.bestid.core.model.VaccineItem
import com.bestid.core.model.VaccineRecord
import com.bestid.core.model.VaccineType
import com.bestid.core.ui.VaccineSticker
import com.bestid.core.ui.avatar
import com.bestid.core.ui.daysText
import com.bestid.core.ui.formatDayMonth
import com.bestid.core.ui.formatLong
import com.bestid.core.ui.formatMonth
import com.bestid.core.ui.label
import com.bestid.core.ui.resources.Res as UiRes
import com.bestid.core.ui.resources.state_load_error
import com.bestid.core.ui.toStickers
import com.bestid.core.ui.vaccineNames
import com.bestid.feature.cartilla.resources.Res
import com.bestid.feature.cartilla.resources.cartilla_add_care
import com.bestid.feature.cartilla.resources.cartilla_add_pet
import com.bestid.feature.cartilla.resources.cartilla_add_vaccine
import com.bestid.feature.cartilla.resources.cartilla_empty_body
import com.bestid.feature.cartilla.resources.cartilla_empty_title
import com.bestid.feature.cartilla.resources.cartilla_in_days
import com.bestid.feature.cartilla.resources.cartilla_next
import com.bestid.feature.cartilla.resources.cartilla_no_pet_body
import com.bestid.feature.cartilla.resources.cartilla_no_pet_title
import com.bestid.feature.cartilla.resources.cartilla_open_record
import com.bestid.feature.cartilla.resources.cartilla_open_vaccine
import com.bestid.feature.cartilla.resources.cartilla_overdue
import com.bestid.feature.cartilla.resources.cartilla_share
import com.bestid.feature.cartilla.resources.cartilla_stickers_count
import com.bestid.feature.cartilla.resources.cartilla_summary
import com.bestid.feature.cartilla.resources.cartilla_title
import com.bestid.feature.cartilla.resources.cartilla_to_confirm
import com.bestid.feature.cartilla.resources.cartilla_to_confirm_count
import com.bestid.feature.cartilla.resources.cartilla_today
import com.bestid.feature.cartilla.resources.cartilla_vaccine_fallback
import com.bestid.feature.cartilla.resources.cartilla_vaccines_count
import com.bestid.feature.cartilla.resources.cartilla_year_to_confirm
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel

/** Cartilla (C1): próxima dosis, historial por año en línea de tiempo y "Agregar vacuna". */
@Composable
fun CartillaScreen(
    onOpenRecord: (String) -> Unit,
    onAddRecord: () -> Unit,
    onAddPet: () -> Unit,
    onShare: () -> Unit,
    onAddCare: () -> Unit,
    onOpenCare: (String) -> Unit,
    onOpenEvent: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CartillaViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pet = state.pet
    when {
        state.loading -> LoadingState(modifier = modifier.fillMaxSize())
        state.failed -> ErrorState(stringResource(UiRes.string.state_load_error), modifier = modifier.fillMaxSize(), onRetry = viewModel::retry)
        pet == null -> Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            EmptyState(
                illustration = BestIdIcons.Vaccines,
                title = stringResource(Res.string.cartilla_no_pet_title),
                body = stringResource(Res.string.cartilla_no_pet_body),
                actionText = stringResource(Res.string.cartilla_add_pet),
                onAction = onAddPet,
            )
        }
        else -> Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            val palette = pet.species.avatar().palette()
            // Sin registros, el contador "0 vacunas" repetía lo que ya dice el estado vacío.
            val detail = if (state.records.isEmpty()) null else {
                val vaccines = pluralStringResource(Res.plurals.cartilla_vaccines_count, state.records.size, state.records.size)
                if (state.toConfirm == 0) vaccines else {
                    stringResource(
                        Res.string.cartilla_summary,
                        vaccines,
                        pluralStringResource(Res.plurals.cartilla_to_confirm_count, state.toConfirm, state.toConfirm),
                    )
                }
            }
            TabHeader(stringResource(Res.string.cartilla_title), palette, detail)
            Column(
                modifier = Modifier
                    .centeredMaxWidth()
                    .padding(horizontal = BestIdTheme.spacing.screen, vertical = BestIdTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm),
            ) {
                val care = state.care
                val today = state.today
                if (care != null && today != null) {
                    CareAlbumContent(care, pet.name, today, palette.strap, onOpenCare, onOpenEvent)
                } else if (state.records.isEmpty()) {
                    EmptyState(
                        illustration = BestIdIcons.Album,
                        title = stringResource(Res.string.cartilla_empty_title),
                        body = stringResource(Res.string.cartilla_empty_body, pet.name),
                    )
                } else {
                    state.nextDue?.let { NextDueCard(it, state.types, palette.strap, onClick = { onOpenRecord(it.record.id) }) }
                    state.records.groupedByYear().forEach { (year, records) -> AlbumPage(year, records, state.types, onOpenRecord) }
                }
                if (care == null) {
                    PrimaryButton(text = stringResource(Res.string.cartilla_add_vaccine), onClick = onAddRecord, icon = BestIdIcons.Add)
                } else {
                    PrimaryButton(text = stringResource(Res.string.cartilla_add_care), onClick = onAddCare, icon = BestIdIcons.Add)
                    // Algunas sí llevan vacunas (conejos, hurones): el álbum cambia al registrar la primera.
                    SecondaryButton(text = stringResource(Res.string.cartilla_add_vaccine), onClick = onAddRecord, icon = BestIdIcons.Vaccines)
                }
                if (state.records.isNotEmpty()) {
                    SecondaryButton(text = stringResource(Res.string.cartilla_share), onClick = onShare, icon = BestIdIcons.Share)
                }
            }
        }
    }
}

/** Inclinación de cada sticker, en grados: pegados a mano, no alineados. */
internal val tilts = listOf(-5f, 4f, -3f, 5f)

/** Lo que ocupa un lugar en el álbum. [sticker] es null si el registro no dice qué vacuna fue. */
private class AlbumEntry(val record: VaccineRecord, val sticker: VaccineSticker?, val toConfirm: Boolean = false)

private fun VaccineRecord.albumEntries(): List<AlbumEntry> =
    (typeIds.toStickers().map { AlbumEntry(this, it) } + typeIdsToConfirm.toStickers().map { AlbumEntry(this, it, toConfirm = true) })
        .ifEmpty { listOf(AlbumEntry(this, null)) }

/** Una hoja del álbum: el año y sus stickers de a dos (de a uno con letra grande). */
@Composable
private fun AlbumPage(year: Int, records: List<VaccineRecord>, types: Map<String, VaccineType>, onOpenRecord: (String) -> Unit) {
    val entries = records.flatMap { it.albumEntries() }
    val columns = if (isLargeFont()) 1 else 2
    PlainCard {
        Row(Modifier.semantics(mergeDescendants = true) { heading() }, verticalAlignment = Alignment.CenterVertically) {
            Text(year.toString(), style = BestIdTheme.typography.subtitle, modifier = Modifier.weight(1f))
            Text(
                pluralStringResource(Res.plurals.cartilla_stickers_count, entries.size, entries.size),
                style = BestIdTheme.typography.support,
                color = BestIdTheme.colors.muted,
            )
        }
        entries.withIndex().chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
                row.forEach { (index, entry) ->
                    val record = entry.record
                    // Con varias vacunas en un registro no se sabe de cuál es cada producto: eso va en el detalle.
                    val product = if (record.albumEntries().size == 1) record.items.productsLine() else null
                    AlbumSticker(
                        art = entry.sticker?.art ?: BestIdIcons.VaccineOther,
                        name = entry.sticker?.label(types)?.ifEmpty { null } ?: stringResource(Res.string.cartilla_vaccine_fallback),
                        detail = listOfNotNull(product, record.applicationDate.formatDayMonth()).joinToString(", "),
                        onClick = { onOpenRecord(record.id) },
                        onClickLabel = stringResource(Res.string.cartilla_open_record, record.applicationDate.formatLong()),
                        modifier = Modifier.weight(1f),
                        tilt = tilts[index % tilts.size],
                        review = if (entry.toConfirm) stringResource(Res.string.cartilla_to_confirm) else null,
                    )
                }
                if (row.size < columns) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** El próximo sticker: un hueco punteado con la fecha, el nombre y cuándo toca. */
@Composable
private fun NextDueCard(due: NextDue, types: Map<String, VaccineType>, strap: Color, onClick: () -> Unit) {
    val name = due.record.nextDateLabel
        ?: due.record.typeIds.vaccineNames(types).ifEmpty { stringResource(Res.string.cartilla_vaccine_fallback) }
    val whenText = when {
        due.daysLeft == 0 -> stringResource(Res.string.cartilla_today)
        due.daysLeft > 0 -> stringResource(Res.string.cartilla_in_days, daysText(due.daysLeft))
        else -> stringResource(Res.string.cartilla_overdue, daysText(-due.daysLeft))
    }
    val slot: @Composable () -> Unit = {
        StickerSlot(due.date.day.toString(), due.date.formatMonth(), due.date.formatLong(), if (due.confirmed) strap else BestIdTheme.colors.alertInk)
    }
    val details: @Composable (Modifier) -> Unit = { m ->
        Column(m, verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xxs)) {
            Eyebrow(stringResource(Res.string.cartilla_next), color = if (due.daysLeft <= 7) BestIdTheme.colors.alertInk else BestIdTheme.colors.primaryInk)
            Text(name, style = BestIdTheme.typography.card, color = BestIdTheme.colors.ink)
            Text(whenText, style = BestIdTheme.typography.body, color = if (due.daysLeft < 0) BestIdTheme.colors.error else BestIdTheme.colors.muted)
            if (!due.confirmed) Badge(stringResource(Res.string.cartilla_year_to_confirm), BadgeTone.ALERT)
        }
    }
    PlainCard(onClick = onClick, onClickLabel = stringResource(Res.string.cartilla_open_vaccine), showChevron = true) {
        if (isLargeFont()) {
            slot()
            details(Modifier)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.md)) {
                slot()
                details(Modifier.weight(1f))
            }
        }
    }
}

internal fun List<VaccineItem>.productsLine(): String? =
    mapNotNull { it.productName?.takeIf(String::isNotBlank) }.takeIf { it.isNotEmpty() }?.joinToString(" · ")
