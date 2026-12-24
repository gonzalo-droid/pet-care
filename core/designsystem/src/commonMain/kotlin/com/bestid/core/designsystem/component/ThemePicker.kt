package com.bestid.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.preview.PreviewData
import com.bestid.core.designsystem.preview.PreviewSurface
import com.bestid.core.designsystem.theme.BestIdColors
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.DarkBestIdColors
import com.bestid.core.designsystem.theme.LightBestIdColors
import org.jetbrains.compose.resources.painterResource

/** Tema de la app: automático, claro u oscuro ([labels], en ese orden), cada uno con su miniatura. */
@Composable
fun ThemePicker(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = BestIdTheme.colors
    Row(modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm)) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Column(
                Modifier.weight(1f).clip(BestIdTheme.shapes.field).selectable(selected, role = Role.RadioButton) { onSelect(index) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xxs),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(BestIdTheme.shapes.field)
                        .border(BorderStroke(BestIdTheme.sizes.eyeletRing, if (selected) colors.primary else colors.surface), BestIdTheme.shapes.field)
                        .padding(BestIdTheme.sizes.eyeletRing)
                        .clip(BestIdTheme.shapes.field),
                ) {
                    if (index != 2) Miniature(LightBestIdColors)
                    if (index != 1) Miniature(DarkBestIdColors, if (index == 0) Modifier.clip(LowerHalf) else Modifier)
                }
                Text(
                    label,
                    style = if (selected) BestIdTheme.typography.bodyStrong else BestIdTheme.typography.body,
                    color = if (selected) colors.primaryInk else colors.ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .background(if (selected) colors.primarySoft else colors.surface, BestIdTheme.shapes.pill)
                        .padding(horizontal = BestIdTheme.spacing.xs, vertical = BestIdTheme.spacing.xxs),
                )
            }
        }
    }
}

/** Un Inicio en miniatura con los colores de ese tema: la gata, la hoja y dos barras. */
@Composable
private fun Miniature(theme: BestIdColors, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(theme.cat.ground)) {
        Image(
            painterResource(BestIdIcons.PetCat),
            contentDescription = null,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = BestIdTheme.spacing.xs).fillMaxHeight(0.8f),
        )
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.42f).background(theme.cat.soft).padding(BestIdTheme.spacing.xs),
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            listOf(theme.surface, theme.primary).forEach {
                Box(Modifier.fillMaxWidth().height(BestIdTheme.spacing.xs).background(it, BestIdTheme.shapes.pill))
            }
        }
    }
}

private val LowerHalf = GenericShape { size, _ ->
    moveTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

@Preview
@Composable
private fun ThemePickerPreview() = PreviewSurface { ThemePicker(PreviewData.TABS.take(3), selectedIndex = 1, onSelect = {}) }
