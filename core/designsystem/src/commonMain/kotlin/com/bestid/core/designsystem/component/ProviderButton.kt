package com.bestid.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.preview.PreviewData
import com.bestid.core.designsystem.preview.PreviewSurface
import com.bestid.core.designsystem.theme.BestIdTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Apple y Google fijan los colores y el logo de su botón: no salen de los tokens de la app. */
enum class ProviderBrand(internal val container: Color, internal val content: Color, internal val border: Color) {
    APPLE(container = Color(0xFF000000), content = Color(0xFFFFFFFF), border = Color(0xFF000000)),
    GOOGLE(container = Color(0xFFFFFFFF), content = Color(0xFF1F1F1F), border = Color(0xFF747775)),
}

val ProviderBrand.logo: DrawableResource
    get() = when (this) {
        ProviderBrand.APPLE -> BestIdIcons.LogoApple
        ProviderBrand.GOOGLE -> BestIdIcons.LogoGoogle
    }

/** "Continuar con Apple" o "Continuar con Google". Sin el ojal: es la marca del otro, no la de BestID. */
@Composable
fun ProviderButton(
    brand: ProviderBrand,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val sizes = BestIdTheme.sizes
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        // Cada botón conserva sus colores de marca al esperar; el que no se tocó se apaga.
        modifier = modifier.fillMaxWidth().heightIn(min = sizes.secondaryButton).alpha(if (enabled || loading) 1f else 0.4f),
        shape = BestIdTheme.shapes.button,
        border = BorderStroke(sizes.border, brand.border),
        colors = ButtonDefaults.buttonColors(brand.container, brand.content, brand.container, brand.content),
        contentPadding = PaddingValues(horizontal = BestIdTheme.spacing.lg, vertical = BestIdTheme.spacing.sm),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            if (loading) {
                CircularProgressIndicator(Modifier.size(sizes.icon), color = brand.content, strokeWidth = sizes.border)
            } else {
                Image(painterResource(brand.logo), contentDescription = null, modifier = Modifier.size(sizes.icon))
            }
            Text(text, style = BestIdTheme.typography.bodyStrong, textAlign = TextAlign.Center)
        }
    }
}

@Preview
@Composable
private fun ProviderButtonPreview() = PreviewSurface {
    ProviderButton(ProviderBrand.APPLE, PreviewData.BUTTON, onClick = {})
    ProviderButton(ProviderBrand.GOOGLE, PreviewData.BUTTON, onClick = {})
}

@Preview(fontScale = 2f)
@Composable
private fun ProviderButtonLoadingPreview() = PreviewSurface {
    ProviderButton(ProviderBrand.APPLE, PreviewData.LONG_TEXT, onClick = {}, enabled = false)
    ProviderButton(ProviderBrand.GOOGLE, PreviewData.LONG_TEXT, onClick = {}, loading = true)
}
