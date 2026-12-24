package com.bestid.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.preview.PreviewData
import com.bestid.core.designsystem.preview.PreviewSurface
import com.bestid.core.designsystem.theme.BestIdTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

// Medicinas, historial, peso, comida y documentos.

/** Estado de una dosis en [DoseGrid]. Lo que no se marcó queda vacío, sin decir que se olvidó. */
enum class DoseMark { GIVEN, NEXT, FUTURE, UNMARKED }

@Immutable
data class DoseDay(
    val label: String,
    /** `null`: ese día no hay dosis en esa fila. */
    val marks: List<DoseMark?>,
    val isToday: Boolean = false,
)

/**
 * Las dosis de un tratamiento: una columna por día y una fila por hora. [hours] rotula las filas cuando
 * cada día tiene las mismas horas. Es decorativa: el conteo va en texto al lado.
 */
@Composable
fun DoseGrid(days: List<DoseDay>, modifier: Modifier = Modifier, hours: List<String> = emptyList()) {
    val colors = BestIdTheme.colors
    val sizes = BestIdTheme.sizes
    val gap = Arrangement.spacedBy(BestIdTheme.spacing.xxs)
    Row(modifier.fillMaxWidth().clearAndSetSemantics {}, horizontalArrangement = gap) {
        if (hours.isNotEmpty()) {
            Column(verticalArrangement = gap) {
                Box(Modifier.height(sizes.doseMark))
                hours.forEach {
                    Box(Modifier.height(sizes.doseMark), contentAlignment = Alignment.CenterStart) {
                        Text(it, style = BestIdTheme.typography.label, color = colors.muted, maxLines = 1)
                    }
                }
            }
        }
        days.forEach { day ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = gap) {
                Box(if (hours.isEmpty()) Modifier else Modifier.height(sizes.doseMark), contentAlignment = Alignment.Center) {
                    Text(
                        day.label,
                        style = if (day.isToday) BestIdTheme.typography.chip else BestIdTheme.typography.label,
                        color = if (day.isToday) colors.ink else colors.muted,
                        maxLines = 1,
                    )
                }
                day.marks.forEach { Mark(it) }
            }
        }
    }
}

@Composable
private fun Mark(mark: DoseMark?) {
    val colors = BestIdTheme.colors
    val shape = BestIdTheme.shapes.pill
    val look = when (mark) {
        DoseMark.GIVEN -> Modifier.background(colors.primary, shape)
        DoseMark.NEXT -> Modifier.border(BorderStroke(BestIdTheme.sizes.eyeletRing, colors.primary), shape)
        DoseMark.FUTURE -> Modifier.background(colors.primarySoft, shape)
        DoseMark.UNMARKED -> Modifier.border(BorderStroke(BestIdTheme.sizes.border, colors.outline), shape)
        null -> Modifier
    }
    Box(Modifier.size(BestIdTheme.sizes.doseMark).then(look), contentAlignment = Alignment.Center) {
        if (mark == DoseMark.GIVEN) {
            Icon(painterResource(BestIdIcons.Check), contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(BestIdTheme.sizes.iconSmall))
        }
    }
}

/** Avance de un tratamiento, un tramo por día; si son muchos días, una sola barra. Decorativo: el día va en texto. */
@Composable
fun DayProgress(day: Int, days: Int, modifier: Modifier = Modifier) {
    val colors = BestIdTheme.colors
    val height = BestIdTheme.sizes.dayBar
    if (days > 14) {
        LinearProgressIndicator(
            progress = { day / days.toFloat() },
            modifier = modifier.fillMaxWidth().height(height).clearAndSetSemantics {},
            color = colors.primary,
            trackColor = colors.primarySoft,
        )
        return
    }
    Row(modifier.fillMaxWidth().clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xxs)) {
        repeat(days) { index ->
            Box(Modifier.weight(1f).height(height).background(if (index < day) colors.primary else colors.primarySoft, BestIdTheme.shapes.pill))
        }
    }
}

/** La evolución del peso en chico, sin ejes. Decorativa: el valor va en texto al lado. */
@Composable
fun Sparkline(values: List<Int>, modifier: Modifier = Modifier) {
    val color = BestIdTheme.colors.primary
    Canvas(modifier.size(BestIdTheme.sizes.sparkWidth, BestIdTheme.sizes.sparkHeight)) {
        if (values.size < 2) return@Canvas
        val low = values.min()
        val span = (values.max() - low).coerceAtLeast(1)
        val dot = 4.dp.toPx()
        val points = values.mapIndexed { i, v ->
            Offset(dot + (size.width - dot * 2) * i / values.lastIndex, dot + (size.height - dot * 2) * (1 - (v - low) / span.toFloat()))
        }
        val line = Path().apply { points.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) } }
        drawPath(line, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawCircle(color, dot, points.last())
    }
}

/** Algo con fecha en el historial: la medalla del día sobre la correa y, a la derecha, su tarjeta. [last] corta la correa. */
@Composable
fun TimelineItem(
    day: String,
    month: String,
    dateDescription: String,
    strap: Color,
    tint: Color,
    last: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val stitch = BestIdTheme.colors.stitch
    val stroke = BestIdTheme.sizes.border
    val width = BestIdTheme.sizes.strap
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm)) {
        Box(
            Modifier.widthIn(min = BestIdTheme.sizes.dateTile).fillMaxHeight().drawBehind {
                if (last) return@drawBehind
                val x = size.width / 2
                drawLine(strap, Offset(x, 0f), Offset(x, size.height), strokeWidth = width.toPx() * 0.7f)
                drawLine(
                    stitch,
                    Offset(x, 0f),
                    Offset(x, size.height),
                    strokeWidth = stroke.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx())),
                )
            },
        ) { DateTile(day, month, dateDescription, tint = tint) }
        Box(Modifier.weight(1f).padding(bottom = BestIdTheme.spacing.sm)) { content() }
    }
}

/** Una comida del día: cuánto y a qué hora. */
@Composable
fun PortionTile(amount: String?, time: String, modifier: Modifier = Modifier) {
    val colors = BestIdTheme.colors
    Column(
        modifier.background(colors.primarySoft, BestIdTheme.shapes.field).padding(BestIdTheme.spacing.md).semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xxs),
    ) {
        if (amount != null) Text(amount, style = BestIdTheme.typography.subtitle, color = colors.ink)
        Text(time, style = if (amount == null) BestIdTheme.typography.card else BestIdTheme.typography.body, color = colors.ink)
    }
}

/** Un documento: su dibujo del color [tint] con el ícono del tipo, el nombre y si vence. */
@Composable
fun DocumentCard(title: String, detail: String, icon: DrawableResource, tint: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BestIdTheme.colors
    val spacing = BestIdTheme.spacing
    PlainCard(modifier, onClick = onClick) {
        Box(
            Modifier.fillMaxWidth().height(BestIdTheme.sizes.documentArt).clip(BestIdTheme.shapes.field).background(tint).clearAndSetSemantics {},
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                Modifier
                    .padding(top = spacing.lg)
                    .width(BestIdTheme.sizes.thumb)
                    .fillMaxHeight()
                    .background(colors.surface, BestIdTheme.shapes.sheet)
                    .padding(spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Icon(painterResource(icon), contentDescription = null, tint = colors.ink, modifier = Modifier.size(BestIdTheme.sizes.icon))
                listOf(1f, 0.7f).forEach { Box(Modifier.fillMaxWidth(it).height(spacing.xxs).background(colors.line, BestIdTheme.shapes.pill)) }
            }
        }
        Text(title, style = BestIdTheme.typography.bodyStrong, color = colors.ink)
        Text(detail, style = BestIdTheme.typography.support, color = colors.muted)
    }
}

@Preview
@Composable
private fun HealthLogPreview() = PreviewSurface {
    val marks = listOf(DoseMark.GIVEN, DoseMark.UNMARKED, DoseMark.NEXT, DoseMark.FUTURE)
    PlainCard {
        DoseGrid(marks.mapIndexed { i, m -> DoseDay("${i + 3}", listOf(DoseMark.GIVEN, m), isToday = i == 2) }, hours = PreviewData.TABS.take(2))
        DayProgress(3, 10)
        DayProgress(12, 40)
        Sparkline(listOf(3900, 4000, 4000, 4200))
    }
    TimelineItem("3", "dic", PreviewData.DATE_LABEL, BestIdTheme.colors.cat.strap, BestIdTheme.colors.cat.ground, last = false) {
        PlainCard { Text(PreviewData.INFO) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm)) {
        PortionTile("30 g", PreviewData.PET_NAME, Modifier.weight(1f))
        DocumentCard(PreviewData.STAT_LABEL, PreviewData.STAT_VALUE, BestIdIcons.Travel, BestIdTheme.colors.bird.ground, {}, Modifier.weight(1f))
    }
}
