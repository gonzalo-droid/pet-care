package com.bestid.feature.cartilla

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.bestid.core.designsystem.component.AlbumSticker
import com.bestid.core.designsystem.component.EmptyState
import com.bestid.core.designsystem.component.Eyebrow
import com.bestid.core.designsystem.component.PlainCard
import com.bestid.core.designsystem.component.StickerSlot
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.isLargeFont
import com.bestid.core.model.CareTask
import com.bestid.core.ui.daysText
import com.bestid.core.ui.displayName
import com.bestid.core.ui.displayTitle
import com.bestid.core.ui.formatDayMonth
import com.bestid.core.ui.formatLong
import com.bestid.core.ui.formatMonth
import com.bestid.feature.cartilla.resources.Res
import com.bestid.feature.cartilla.resources.cartilla_care_empty_body
import com.bestid.feature.cartilla.resources.cartilla_care_empty_title
import com.bestid.feature.cartilla.resources.cartilla_in_days
import com.bestid.feature.cartilla.resources.cartilla_next
import com.bestid.feature.cartilla.resources.cartilla_open_care
import com.bestid.feature.cartilla.resources.cartilla_open_next_care
import com.bestid.feature.cartilla.resources.cartilla_overdue_care
import com.bestid.feature.cartilla.resources.cartilla_stickers_count
import com.bestid.feature.cartilla.resources.cartilla_today
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** El álbum de quien no lleva vacunas: su próximo cuidado, y cada cuidado hecho o visita como sticker. */
@Composable
internal fun CareAlbumContent(
    album: CareAlbum,
    petName: String,
    today: LocalDate,
    strap: Color,
    onOpenCare: (String) -> Unit,
    onOpenEvent: (String) -> Unit,
) {
    if (album.next == null && album.done.isEmpty()) {
        EmptyState(
            illustration = BestIdIcons.Album,
            title = stringResource(Res.string.cartilla_care_empty_title),
            body = stringResource(Res.string.cartilla_care_empty_body, petName),
        )
        return
    }
    album.next?.let { care -> NextCareCard(care, today, strap, onClick = { onOpenCare(care.id) }) }
    album.done.groupBy { it.date.year }.forEach { (year, done) ->
        val columns = if (isLargeFont()) 1 else 2
        PlainCard {
            Row(Modifier.semantics(mergeDescendants = true) { heading() }, verticalAlignment = Alignment.CenterVertically) {
                Text(year.toString(), style = BestIdTheme.typography.subtitle, modifier = Modifier.weight(1f))
                Text(
                    pluralStringResource(Res.plurals.cartilla_stickers_count, done.size, done.size),
                    style = BestIdTheme.typography.support,
                    color = BestIdTheme.colors.muted,
                )
            }
            done.withIndex().chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
                    row.forEach { (index, item) ->
                        AlbumSticker(
                            art = if (item is CareAlbum.Done.Visit) BestIdIcons.StickerVisit else BestIdIcons.StickerCare,
                            name = when (item) {
                                is CareAlbum.Done.Care -> item.task.displayName()
                                is CareAlbum.Done.Visit -> item.event.displayTitle()
                            },
                            detail = item.date.formatDayMonth(),
                            onClick = {
                                when (item) {
                                    is CareAlbum.Done.Care -> onOpenCare(item.task.id)
                                    is CareAlbum.Done.Visit -> onOpenEvent(item.event.id)
                                }
                            },
                            onClickLabel = stringResource(Res.string.cartilla_open_care, item.date.formatLong()),
                            modifier = Modifier.weight(1f),
                            tilt = tilts[index % tilts.size],
                        )
                    }
                    if (row.size < columns) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun NextCareCard(care: CareTask, today: LocalDate, strap: Color, onClick: () -> Unit) {
    val date = care.nextDate ?: return
    val days = today.daysUntil(date)
    PlainCard(onClick = onClick, onClickLabel = stringResource(Res.string.cartilla_open_next_care), showChevron = true) {
        val slot: @Composable () -> Unit = { StickerSlot(date.day.toString(), date.formatMonth(), date.formatLong(), strap) }
        val details: @Composable (Modifier) -> Unit = { m ->
            Column(m, verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xxs)) {
                Eyebrow(stringResource(Res.string.cartilla_next), color = if (days <= 7) BestIdTheme.colors.alertInk else BestIdTheme.colors.primaryInk)
                Text(care.displayName(), style = BestIdTheme.typography.card, color = BestIdTheme.colors.ink)
                Text(
                    when {
                        days == 0 -> stringResource(Res.string.cartilla_today)
                        days > 0 -> stringResource(Res.string.cartilla_in_days, daysText(days))
                        else -> stringResource(Res.string.cartilla_overdue_care, daysText(-days))
                    },
                    style = BestIdTheme.typography.body,
                    color = if (days < 0) BestIdTheme.colors.error else BestIdTheme.colors.muted,
                )
            }
        }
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
