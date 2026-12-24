package com.bestid.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import com.bestid.core.designsystem.component.IconDisc
import com.bestid.core.designsystem.component.PlainCard
import com.bestid.core.designsystem.component.PrimaryButton
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.domain.schedule.Treatment
import com.bestid.core.ui.resources.Res
import com.bestid.core.ui.resources.dose_give
import com.bestid.core.ui.resources.dose_last
import com.bestid.core.ui.resources.dose_next
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

/**
 * La dosis que toca y "Ya se la di". [title] es la medicina en Inicio y la dosis en su detalle. Si aún
 * falta mucho para la próxima, solo dice cuándo es.
 */
@Composable
fun DoseCard(treatment: Treatment, title: String, today: LocalDate, onGive: (dose: Int) -> Unit, modifier: Modifier = Modifier, subtitle: String? = null, onClick: (() -> Unit)? = null) {
    val next = treatment.next ?: return
    val whenText = next.at.formatDayAndTime(today, inSentence = !treatment.canGive)
    PlainCard(modifier) {
        Row(
            // Solo los datos abren la medicina: el botón de abajo queda aparte.
            (if (onClick == null) Modifier else Modifier.clip(BestIdTheme.shapes.field).clickable(role = Role.Button, onClick = onClick))
                .semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm),
        ) {
            IconDisc(BestIdIcons.Medicine)
            Column(Modifier.weight(1f)) {
                Text(
                    if (treatment.canGive) whenText else stringResource(Res.string.dose_next, whenText),
                    style = BestIdTheme.typography.body,
                    color = BestIdTheme.colors.muted,
                )
                Text(title, style = BestIdTheme.typography.card, color = BestIdTheme.colors.ink)
                if (subtitle != null) Text(subtitle, style = BestIdTheme.typography.body, color = BestIdTheme.colors.muted)
            }
        }
        if (treatment.canGive) PrimaryButton(stringResource(Res.string.dose_give), onClick = { onGive(next.index) }, icon = BestIdIcons.Check)
        treatment.lastGiven?.let { given ->
            val at = given.givenAt.toLocalDateTime(TimeZone.currentSystemDefault())
            Text(
                stringResource(Res.string.dose_last, at.formatDayAndTime(today, inSentence = true)),
                style = BestIdTheme.typography.support,
                color = BestIdTheme.colors.muted,
            )
        }
    }
}
