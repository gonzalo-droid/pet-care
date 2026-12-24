package com.bestid.core.ui

import com.bestid.core.ui.resources.event_visit
import com.bestid.core.ui.resources.event_symptom
import com.bestid.core.ui.resources.event_surgery
import com.bestid.core.ui.resources.event_sterilization
import com.bestid.core.ui.resources.event_pregnancy
import com.bestid.core.ui.resources.event_note
import com.bestid.core.ui.resources.event_heat
import com.bestid.core.ui.resources.event_diagnosis
import com.bestid.core.ui.resources.document_travel
import com.bestid.core.ui.resources.document_pedigree
import com.bestid.core.ui.resources.document_other
import com.bestid.core.ui.resources.document_microchip
import com.bestid.core.ui.resources.document_insurance
import com.bestid.core.ui.resources.Res
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.model.DocumentKind
import com.bestid.core.model.HealthEvent
import com.bestid.core.model.HealthEventKind
import com.bestid.core.model.PetDocument
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

fun HealthEventKind.label(): StringResource = when (this) {
    HealthEventKind.VISIT -> Res.string.event_visit
    HealthEventKind.DIAGNOSIS -> Res.string.event_diagnosis
    HealthEventKind.SURGERY -> Res.string.event_surgery
    HealthEventKind.STERILIZATION -> Res.string.event_sterilization
    HealthEventKind.NOTE -> Res.string.event_note
    HealthEventKind.SYMPTOM -> Res.string.event_symptom
    HealthEventKind.HEAT -> Res.string.event_heat
    HealthEventKind.PREGNANCY -> Res.string.event_pregnancy
}

val HealthEventKind.icon: DrawableResource
    get() = when (this) {
        HealthEventKind.VISIT, HealthEventKind.DIAGNOSIS -> BestIdIcons.Visit
        HealthEventKind.SURGERY, HealthEventKind.STERILIZATION -> BestIdIcons.Surgery
        HealthEventKind.NOTE -> BestIdIcons.Edit
        HealthEventKind.SYMPTOM -> BestIdIcons.Symptom
        HealthEventKind.HEAT, HealthEventKind.PREGNANCY -> BestIdIcons.Cycle
    }

/** Lo que escribió la persona o, si no hace falta un título (celo, esterilización), el tipo. */
@Composable
fun HealthEvent.displayTitle(): String = title ?: stringResource(kind.label())

fun DocumentKind.label(): StringResource = when (this) {
    DocumentKind.TRAVEL -> Res.string.document_travel
    DocumentKind.INSURANCE -> Res.string.document_insurance
    DocumentKind.MICROCHIP -> Res.string.document_microchip
    DocumentKind.PEDIGREE -> Res.string.document_pedigree
    DocumentKind.OTHER -> Res.string.document_other
}

val DocumentKind.icon: DrawableResource
    get() = when (this) {
        DocumentKind.TRAVEL -> BestIdIcons.Travel
        DocumentKind.INSURANCE -> BestIdIcons.Care
        DocumentKind.MICROCHIP -> BestIdIcons.Tag
        DocumentKind.PEDIGREE -> BestIdIcons.Star
        DocumentKind.OTHER -> BestIdIcons.Document
    }

/** Color de fondo de cada tipo de documento. */
@Composable
fun DocumentKind.tint(): Color = with(BestIdTheme.colors) {
    when (this@tint) {
        DocumentKind.TRAVEL -> bird
        DocumentKind.INSURANCE -> turtle
        DocumentKind.MICROCHIP -> dog
        DocumentKind.PEDIGREE -> reptile
        DocumentKind.OTHER -> brand
    }.ground
}

@Composable
fun PetDocument.displayTitle(): String = title ?: stringResource(kind.label())
