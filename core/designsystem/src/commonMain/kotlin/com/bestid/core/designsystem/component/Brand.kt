package com.bestid.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.preview.PreviewSurface
import com.bestid.core.designsystem.resources.Res
import com.bestid.core.designsystem.resources.ds_brand_name
import com.bestid.core.designsystem.theme.BestIdTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Marca: la placa mitad gata, mitad perro, y el nombre. De noche la placa va en un círculo blanco. */
@Composable
fun BrandLogo(modifier: Modifier = Modifier, style: TextStyle = BestIdTheme.typography.title) {
    val colors = BestIdTheme.colors
    val name = stringResource(Res.string.ds_brand_name)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = name },
        horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val disc = if (colors.isDark) Modifier.background(colors.onTag, BestIdTheme.shapes.pill).padding(BestIdTheme.spacing.xxs) else Modifier
        Image(painterResource(BestIdIcons.BrandLogo), contentDescription = null, modifier = disc.size(BestIdTheme.sizes.brandLogo))
        Text(name, style = style, color = colors.ink)
    }
}

@Preview
@Composable
private fun BrandLogoPreview() = PreviewSurface { BrandLogo() }
