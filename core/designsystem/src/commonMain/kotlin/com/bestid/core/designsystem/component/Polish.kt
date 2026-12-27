package com.bestid.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.preview.PreviewData
import com.bestid.core.designsystem.preview.PreviewSurface
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.isLargeFont
import org.jetbrains.compose.resources.painterResource

/** Fecha en una medalla (día y mes) de color [tint]. [review] la pinta en durazno cuando la fecha es dudosa. */
@Composable
fun DateTile(
    day: String,
    month: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    review: Boolean = false,
    tint: Color = BestIdTheme.colors.primarySoft,
) {
    val description = contentDescription
    val colors = BestIdTheme.colors
    val (container, content) = if (review) colors.alert to colors.alertInk else tint to colors.ink
    Column(
        modifier = modifier
            .widthIn(min = BestIdTheme.sizes.dateTile)
            .background(container, BestIdTheme.shapes.pill)
            .padding(horizontal = BestIdTheme.spacing.xxs, vertical = BestIdTheme.spacing.xs)
            .clearAndSetSemantics { this.contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(day, style = BestIdTheme.typography.subtitle.copy(fontFeatureSettings = "tnum"), color = content)
        Text(month.uppercase(), style = BestIdTheme.typography.eyebrow, color = content)
    }
}

/** Franja de aviso "hay datos por revisar": toda la fila es tocable; la pastilla refuerza la acción. Con letra grande se apila. */
@Composable
fun ReviewStrip(text: String, actionText: String, onAction: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BestIdTheme.colors
    val large = isLargeFont()
    val gap = Arrangement.spacedBy(BestIdTheme.spacing.sm)
    val icon: @Composable () -> Unit = {
        Icon(painterResource(BestIdIcons.Warning), contentDescription = null, tint = colors.alertInk)
    }
    val pill: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .heightIn(min = BestIdTheme.sizes.actionPill)
                .background(colors.surface, BestIdTheme.shapes.pill)
                .padding(horizontal = BestIdTheme.spacing.md),
            contentAlignment = Alignment.Center,
        ) {
            Text(actionText, style = BestIdTheme.typography.chip, color = colors.alertInk, textAlign = TextAlign.Center)
        }
    }
    val strip = modifier
        .fillMaxWidth()
        .clip(BestIdTheme.shapes.field)
        .background(colors.alert, BestIdTheme.shapes.field)
        .heightIn(min = BestIdTheme.sizes.minTouch)
        .clickable(role = Role.Button, onClick = onAction)
        .padding(horizontal = BestIdTheme.spacing.md, vertical = BestIdTheme.spacing.xs)
    if (large) {
        Column(strip, verticalArrangement = gap) {
            Row(horizontalArrangement = gap) {
                icon()
                Text(text, style = BestIdTheme.typography.bodyStrong, color = colors.alertInk, modifier = Modifier.weight(1f))
            }
            pill()
        }
    } else {
        Row(strip, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = gap) {
            icon()
            Text(text, style = BestIdTheme.typography.bodyStrong, color = colors.alertInk, modifier = Modifier.weight(1f))
            pill()
        }
    }
}

/** Fila de progreso ("3 de 5 datos") toda tocable, con la acción como texto. */
@Composable
fun ProgressRow(text: String, progress: Float, actionText: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BestIdTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(BestIdTheme.shapes.field)
            .background(colors.bg)
            .heightIn(min = BestIdTheme.sizes.minTouch)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = BestIdTheme.spacing.sm, vertical = BestIdTheme.spacing.xs),
        verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xxs),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm)) {
            Text(text, style = BestIdTheme.typography.body, color = colors.ink, modifier = Modifier.weight(1f))
            Text(actionText, style = BestIdTheme.typography.bodyStrong, color = colors.primaryInk)
        }
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
            color = colors.primary,
            trackColor = colors.track,
        )
    }
}

@Preview
@Composable
private fun PolishPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.md)) {
        DateTile("21", "dic", "21 de diciembre")
        DateTile("?", "—", "Fecha sin leer", review = true)
    }
    ReviewStrip("2 datos por revisar", "Revisar", {})
    ProgressRow("3 de 5 datos completos", 0.6f, "Completar", {})
}

@Preview
@Composable
private fun PolishProgressPreview() = PreviewSurface {
    ProgressRow("0 de 5", 0f, "Completar", {})
    ProgressRow("5 de 5", 1f, "Ver", {})
}

@Preview(fontScale = 2f)
@Composable
private fun PolishLongTextPreview() = PreviewSurface {
    DateTile("21", "dic", "21 de diciembre", review = true)
    ReviewStrip(PreviewData.LONG_TEXT, "Revisar", {})
    ProgressRow(PreviewData.LONG_TEXT, 0.5f, "Completar", {})
}
