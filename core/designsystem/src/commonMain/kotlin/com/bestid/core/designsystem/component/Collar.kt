package com.bestid.core.designsystem.component

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.preview.PreviewData
import com.bestid.core.designsystem.preview.PreviewSurface
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.PetPalette
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

/** Círculo de borde punteado: un hueco por llenar (una foto, un sticker, el nombre). */
@Composable
fun Modifier.dashedCircle(color: Color): Modifier {
    val stroke = BestIdTheme.sizes.border
    return drawBehind {
        drawCircle(
            color = color,
            style = Stroke(stroke.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))),
            radius = size.minDimension / 2 - stroke.toPx() / 2,
        )
    }
}

/** Correa del collar con su pespunte, de borde a borde. */
@Composable
fun Strap(color: Color, modifier: Modifier = Modifier) {
    val stitch = BestIdTheme.colors.stitch
    val stroke = BestIdTheme.sizes.border
    Box(
        modifier
            .fillMaxWidth()
            .height(BestIdTheme.sizes.strap)
            .background(color)
            .drawBehind {
                drawLine(
                    stitch,
                    Offset(0f, size.height / 2),
                    Offset(size.width, size.height / 2),
                    strokeWidth = stroke.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx())),
                )
            },
    )
}

/** Cuelga [content] de su gancho: el gancho monta el borde de arriba. */
@Composable
internal fun Hanging(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val sizes = BestIdTheme.sizes
    Box(modifier, contentAlignment = Alignment.TopCenter) {
        Box(Modifier.padding(top = sizes.hookHeight / 2)) { content() }
        Box(
            Modifier
                .size(sizes.hookWidth, sizes.hookHeight)
                .border(BorderStroke(sizes.eyeletRing, BestIdTheme.colors.hook), BestIdTheme.shapes.pill),
        )
    }
}

/** Medalla con un ícono, colgada de la [Strap], con su nombre debajo. Es un botón si recibe [onClick]. */
@Composable
fun HangingMedal(icon: DrawableResource, label: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val button = if (onClick == null) Modifier else Modifier.clip(BestIdTheme.shapes.field).clickable(role = Role.Button, onClick = onClick)
    Column(modifier.then(button), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xxs)) {
        Hanging {
            Box(
                Modifier.size(BestIdTheme.sizes.medal).background(BestIdTheme.colors.surface, BestIdTheme.shapes.pill),
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(icon), contentDescription = null, tint = BestIdTheme.colors.ink) }
        }
        Text(label, style = BestIdTheme.typography.support, color = BestIdTheme.colors.ink, textAlign = TextAlign.Center)
    }
}

/** La placa que cuelga del collar y dice cuánto falta: "7" y "días". Roja si está atrasado ([overdue]). Crece con la letra. */
@Composable
fun CollarTag(value: String, unit: String, modifier: Modifier = Modifier, overdue: Boolean = false) {
    val colors = BestIdTheme.colors
    val sizes = BestIdTheme.sizes
    Hanging(modifier) {
        Column(
            modifier = Modifier
                .defaultMinSize(sizes.collarTag, sizes.collarTag)
                .background(colors.onTag, BestIdTheme.shapes.pill)
                .padding(sizes.eyeletRing)
                .background(if (overdue) colors.tagOverdue else colors.tag, BestIdTheme.shapes.pill)
                .padding(BestIdTheme.spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(value, style = BestIdTheme.typography.hero, color = colors.onTag)
            if (unit.isNotEmpty()) Text(unit, style = BestIdTheme.typography.bodyStrong, color = colors.onTag)
        }
    }
}

/** La placa todavía sin grabar: espera el nombre de la mascota. */
@Composable
fun EmptyCollarTag(text: String, modifier: Modifier = Modifier) {
    val colors = BestIdTheme.colors
    val sizes = BestIdTheme.sizes
    Hanging(modifier) {
        Box(
            modifier = Modifier
                .defaultMinSize(sizes.collarTag, sizes.collarTag)
                .background(colors.surface, BestIdTheme.shapes.pill)
                .dashedCircle(colors.primary)
                .padding(BestIdTheme.spacing.md),
            contentAlignment = Alignment.Center,
        ) { Text(text, style = BestIdTheme.typography.subtitle, color = colors.primary, textAlign = TextAlign.Center) }
    }
}

/** La escena de una [HeroPage]: cada pieza se ubica en proporción (0 a 1) a su alto. */
class HeroScope internal constructor(box: BoxScope, private val height: Dp) : BoxScope by box {
    /** Baja la pieza hasta [fraction] del alto de la escena. */
    fun Modifier.top(fraction: Float): Modifier = offset(y = height * fraction)

    /** La hoja clara que sube sobre el fondo desde [from]. */
    @Composable
    fun Sheet(palette: PetPalette, from: Float, shape: Shape = BestIdTheme.shapes.sheet) {
        Box(Modifier.top(from).fillMaxWidth().height(height * (1 - from)).background(palette.soft, shape))
    }

    /** Retrato de alto [size]. [bias] lo corre de izquierda (-1) a derecha (1) y [tilt] lo inclina, en grados. */
    @Composable
    fun Portrait(pet: DrawableResource, top: Float, size: Float, bias: Float = 0f, tilt: Float = 0f) {
        Image(
            painterResource(pet),
            contentDescription = null,
            modifier = Modifier.align(BiasAlignment(bias, -1f)).top(top).height(height * size).rotate(tilt),
        )
    }
}

/**
 * Pantalla del primer uso: arriba la escena con la mascota ([hero], decorativa) sobre el color de su
 * especie, y debajo el texto centrado y los botones al pie. [top] va sobre la escena, bajo la barra de
 * estado. La escena ocupa hasta [heroFraction] de la pantalla y cede lo que necesiten el texto y los
 * botones; si ni así entra (letra grande), todo se desplaza. Se escala entera, como un dibujo: su letra
 * no crece con la del sistema y el lector de pantalla no la lee, así que lo que diga va también en [content].
 */
@Composable
fun HeroPage(
    palette: PetPalette,
    hero: @Composable HeroScope.() -> Unit,
    bottom: @Composable ColumnScope.() -> Unit,
    modifier: Modifier = Modifier,
    heroFraction: Float = 0.56f,
    top: @Composable BoxScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val sizes = BestIdTheme.sizes
    val spacing = BestIdTheme.spacing
    val inset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    BoxWithConstraints(modifier.fillMaxSize().background(palette.soft)) {
        val screen = constraints.maxHeight
        Layout(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            contents = listOf(
                {
                    BoxWithConstraints(Modifier.fillMaxSize().background(palette.ground).padding(top = inset).clipToBounds()) {
                        val density = LocalDensity.current.density * (maxHeight / sizes.heroScene)
                        CompositionLocalProvider(LocalDensity provides Density(density, fontScale = 1f)) {
                            Box(Modifier.fillMaxSize().clearAndSetSemantics {}) { HeroScope(this, sizes.heroScene).hero() }
                        }
                        Box(Modifier.centeredMaxWidth().padding(horizontal = spacing.screen, vertical = spacing.xs), content = top)
                    }
                },
                {
                    Column(
                        modifier = Modifier.centeredMaxWidth().padding(horizontal = spacing.screen, vertical = spacing.sm),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                        content = content,
                    )
                },
                {
                    Column(
                        modifier = Modifier.centeredMaxWidth().navigationBarsPadding().padding(start = spacing.screen, end = spacing.screen, bottom = spacing.md),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                        content = bottom,
                    )
                },
            ),
        ) { (heroSlot, contentSlot, bottomSlot), constraints ->
            val loose = constraints.copy(minHeight = 0)
            val text = contentSlot.first().measure(loose)
            val buttons = bottomSlot.first().measure(loose)
            val least = (sizes.heroMin + inset).roundToPx()
            val most = minOf((screen * heroFraction).roundToInt(), (sizes.heroMax + inset).roundToPx()).coerceAtLeast(least)
            val scene = heroSlot.first().measure(
                Constraints.fixed(constraints.maxWidth, (screen - text.height - buttons.height).coerceIn(least, most)),
            )
            val height = maxOf(screen, scene.height + text.height + buttons.height)
            layout(constraints.maxWidth, height) {
                scene.place(0, 0)
                text.place(0, scene.height)
                buttons.place(0, height - buttons.height)
            }
        }
    }
}

@Preview
@Composable
private fun CollarPreview() = PreviewSurface {
    Column {
        Strap(BestIdTheme.colors.dog.strap)
        Row(Modifier.fillMaxWidth().offset(y = -BestIdTheme.spacing.xs)) {
            HangingMedal(BestIdIcons.Vaccines, PreviewData.PET_NAME, Modifier.weight(1f))
            HangingMedal(BestIdIcons.Weight, PreviewData.PET_NAME_2, Modifier.weight(1f))
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.md)) {
        CollarTag("7", PreviewData.PET_NAME)
        EmptyCollarTag(PreviewData.PET_NAME)
    }
}

@Preview(fontScale = 2f)
@Composable
private fun HeroPageLargeTextPreview() = PreviewSurface {
    Box(Modifier.width(BestIdTheme.sizes.heroMax).height(BestIdTheme.sizes.contentMaxWidth)) {
        HeroPage(
            palette = BestIdTheme.colors.cat,
            hero = {
                Portrait(BestIdIcons.PetCat, top = 0.1f, size = 0.8f)
                Sheet(BestIdTheme.colors.cat, from = 0.8f)
            },
            bottom = { PrimaryButton(PreviewData.BUTTON, onClick = {}) },
        ) { Text(PreviewData.LONG_TEXT, style = BestIdTheme.typography.display, textAlign = TextAlign.Center) }
    }
}
