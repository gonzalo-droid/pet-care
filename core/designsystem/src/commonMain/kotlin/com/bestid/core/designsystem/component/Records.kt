package com.bestid.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import org.jetbrains.compose.resources.DrawableResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.preview.PreviewData
import com.bestid.core.designsystem.preview.PreviewSurface
import com.bestid.core.designsystem.resources.Res
import com.bestid.core.designsystem.resources.ds_include
import com.bestid.core.designsystem.resources.ds_review_reason
import com.bestid.core.designsystem.theme.BestIdTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Una vacuna en el álbum: su sticker, algo inclinado ([tilt], en grados), con el nombre y el detalle.
 * [review] muestra un badge cuando falta confirmar la vacuna.
 */
@Composable
fun AlbumSticker(
    art: DrawableResource,
    name: String,
    detail: String,
    onClick: () -> Unit,
    /** Qué abre al tocar ("Ver vacuna del 21 dic 2025"): le da el año al lector de pantalla. */
    onClickLabel: String,
    modifier: Modifier = Modifier,
    tilt: Float = 0f,
    review: String? = null,
) {
    val colors = BestIdTheme.colors
    Column(
        modifier = modifier
            .clip(BestIdTheme.shapes.field)
            .clickable(role = Role.Button, onClickLabel = onClickLabel, onClick = onClick)
            .padding(vertical = BestIdTheme.spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xxs),
    ) {
        Image(painterResource(art), contentDescription = null, modifier = Modifier.size(BestIdTheme.sizes.albumSticker).rotate(tilt))
        Text(name, style = BestIdTheme.typography.bodyStrong, color = colors.ink, textAlign = TextAlign.Center)
        Text(detail, style = BestIdTheme.typography.support, color = colors.muted, textAlign = TextAlign.Center)
        if (review != null) Badge(review, BadgeTone.ALERT)
    }
}

/** El hueco punteado del próximo sticker, con la fecha en que toca. Crece con la letra. */
@Composable
fun StickerSlot(day: String, month: String, contentDescription: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .sizeIn(minWidth = BestIdTheme.sizes.albumSticker, minHeight = BestIdTheme.sizes.albumSticker)
            .dashedCircle(color)
            .padding(BestIdTheme.spacing.md)
            .clearAndSetSemantics { this.contentDescription = contentDescription },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(day, style = BestIdTheme.typography.display, color = BestIdTheme.colors.ink)
        Text(month, style = BestIdTheme.typography.bodyStrong, color = BestIdTheme.colors.ink)
    }
}

/**
 * Dato dudoso de la lectura: fondo durazno, ícono y la palabra "Revisa" con el motivo.
 * El contenido es una pregunta (ChipChoice) o un campo para completar.
 */
@Composable
fun ReviewField(
    reason: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = BestIdTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.alert, BestIdTheme.shapes.field)
            .padding(horizontal = BestIdTheme.spacing.md, vertical = BestIdTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(painterResource(BestIdIcons.Error), contentDescription = null, tint = colors.alertInk)
            Text(
                text = stringResource(Res.string.ds_review_reason, reason),
                style = BestIdTheme.typography.bodyStrong,
                color = colors.alertInk,
                modifier = Modifier.weight(1f),
            )
        }
        content()
    }
}

/**
 * Bloque de un registro detectado en "Revisar lectura" (O4), con el interruptor "Incluir".
 * Los campos van en [content]; los dudosos se envuelven en [ReviewField].
 */
@Composable
fun ReviewRecordBlock(
    title: String,
    included: Boolean,
    onToggleIncluded: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    PlainCard(modifier = modifier) {
        Text(
            title,
            style = BestIdTheme.typography.card,
            color = BestIdTheme.colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        SwitchRow(title = stringResource(Res.string.ds_include), checked = included, onCheckedChange = onToggleIncluded)
        if (included) content()
    }
}

@Preview
@Composable
private fun RecordsPreview() = PreviewSurface {
    Row {
        AlbumSticker(BestIdIcons.VaccineTriple, PreviewData.VACCINE_TYPES[0], PreviewData.RECORD_PRODUCTS, {}, PreviewData.RECORD_DATE, Modifier.weight(1f), tilt = -5f)
        AlbumSticker(BestIdIcons.VaccineRabies, PreviewData.VACCINE_TYPES[1], PreviewData.RECORD_DATE, {}, PreviewData.RECORD_DATE, Modifier.weight(1f), review = PreviewData.BADGE_ALERT)
    }
    StickerSlot("21", "dic", PreviewData.RECORD_DATE, BestIdTheme.colors.cat.strap)
    ReviewRecordBlock(PreviewData.REVIEW_TITLE, included = true, onToggleIncluded = {}) {
        DateField(PreviewData.DATE_LABEL, PreviewData.DATE_VALUE, onClick = {})
        ReviewField(PreviewData.REVIEW_REASON) {
            Text(PreviewData.REVIEW_QUESTION, style = BestIdTheme.typography.body)
            Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
                PreviewData.REVIEW_ANSWERS.forEach { ChipChoice(it, selected = false, onSelect = {}) }
            }
        }
    }
}

@Preview
@Composable
private fun RecordsErrorPreview() = PreviewSurface {
    ReviewRecordBlock(PreviewData.REVIEW_TITLE, included = false, onToggleIncluded = {}) {}
}

@Preview(fontScale = 2f)
@Composable
private fun RecordsLongTextPreview() = PreviewSurface {
    AlbumSticker(BestIdIcons.VaccineOther, PreviewData.LONG_TEXT, PreviewData.LONG_TEXT, {}, PreviewData.LONG_TEXT, review = PreviewData.BADGE_ALERT)
    StickerSlot("21", "dic", PreviewData.RECORD_DATE, BestIdTheme.colors.dog.strap)
    ReviewField(PreviewData.LONG_TEXT) {
        FormField(PreviewData.DATE_LABEL, "", {}, placeholder = PreviewData.DATE_VALUE)
    }
}
