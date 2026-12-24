package com.bestid.feature.share

import com.bestid.core.domain.catalog.VaccineCatalog
import com.bestid.core.ui.resources.language_code
import com.bestid.core.ui.resources.decimal_separator
import com.bestid.core.domain.share.PetSheet
import com.bestid.core.model.CareKind
import com.bestid.core.model.DatePrecision
import com.bestid.core.model.Species
import com.bestid.core.platform.pdf.PdfBlock
import com.bestid.core.platform.pdf.PdfColors
import com.bestid.core.platform.pdf.PdfDocumentSpec
import com.bestid.core.ui.formatKgNumber
import com.bestid.core.ui.formatLongText
import com.bestid.core.ui.label
import com.bestid.core.ui.resources.Res as UiRes
import com.bestid.core.ui.resources.weight_kg
import com.bestid.feature.share.resources.Res
import com.bestid.feature.share.resources.pdf_allergies
import com.bestid.feature.share.resources.pdf_birth
import com.bestid.feature.share.resources.pdf_birth_approx
import com.bestid.feature.share.resources.pdf_brand
import com.bestid.feature.share.resources.pdf_breed
import com.bestid.feature.share.resources.pdf_col_care
import com.bestid.feature.share.resources.pdf_col_date
import com.bestid.feature.share.resources.pdf_col_dose
import com.bestid.feature.share.resources.pdf_col_expiry
import com.bestid.feature.share.resources.pdf_col_frequency
import com.bestid.feature.share.resources.pdf_col_last
import com.bestid.feature.share.resources.pdf_col_medication
import com.bestid.feature.share.resources.pdf_col_next
import com.bestid.feature.share.resources.pdf_col_product
import com.bestid.feature.share.resources.pdf_col_types
import com.bestid.feature.share.resources.pdf_col_until
import com.bestid.feature.share.resources.pdf_col_vet
import com.bestid.feature.share.resources.pdf_col_weight
import com.bestid.feature.share.resources.pdf_conditions
import com.bestid.feature.share.resources.pdf_every_hours
import com.bestid.feature.share.resources.pdf_footer
import com.bestid.feature.share.resources.pdf_lot
import com.bestid.feature.share.resources.pdf_marks
import com.bestid.feature.share.resources.pdf_microchip
import com.bestid.feature.share.resources.pdf_next_line
import com.bestid.feature.share.resources.pdf_next_none
import com.bestid.feature.share.resources.pdf_next_unconfirmed
import com.bestid.feature.share.resources.pdf_no_vaccines
import com.bestid.feature.share.resources.pdf_owner
import com.bestid.feature.share.resources.pdf_page
import com.bestid.feature.share.resources.pdf_section_care
import com.bestid.feature.share.resources.pdf_section_data
import com.bestid.feature.share.resources.pdf_section_medications
import com.bestid.feature.share.resources.pdf_section_next
import com.bestid.feature.share.resources.pdf_section_vaccines
import com.bestid.feature.share.resources.pdf_section_weight
import com.bestid.feature.share.resources.pdf_sex
import com.bestid.feature.share.resources.pdf_species
import com.bestid.feature.share.resources.pdf_vaccine_fallback
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString

/** Con los nombres de las vacunas del catálogo en el idioma de la app. */
internal suspend fun PetSheet.inAppLanguage(): PetSheet {
    val language = getString(UiRes.string.language_code)
    return copy(vaccines = vaccines.map { v -> v.copy(typeLabels = v.typeLabels.map { VaccineCatalog.nameIn(language, it) }) })
}

/**
 * Ficha en PDF (sección 12): encabezado con foto y datos, próxima dosis y, según lo marcado, tablas
 * de vacunas, cuidados y peso, y fotos de la cartilla en páginas siguientes. Nunca la dirección.
 */
internal suspend fun PetSheet.toPdf(colors: PdfColors, photoPath: (String) -> String): PdfDocumentSpec {
    val blocks = mutableListOf<PdfBlock>()
    // En "Otro" la raza es el animal que escribió la persona.
    val species = pet.breed?.takeIf { pet.species == Species.OTHER } ?: getString(pet.species.label(pet.sex))
    val breed = pet.breed?.takeIf { pet.species != Species.OTHER }
    val sex = pet.sex?.let { getString(it.label()) }
    blocks += PdfBlock.Header(
        brand = getString(Res.string.pdf_brand),
        title = pet.name,
        subtitle = listOfNotNull(species, sex, breed).joinToString(" · "),
        photoPath = pet.photoPath?.let(photoPath),
    )

    val birth = pet.birthDate?.formatLongText()?.let { date ->
        if (pet.birthDatePrecision != null && pet.birthDatePrecision != DatePrecision.EXACT) getString(Res.string.pdf_birth_approx, date) else date
    }
    blocks += PdfBlock.Section(getString(Res.string.pdf_section_data))
    blocks += PdfBlock.Fields(
        listOfNotNull(
            getString(Res.string.pdf_species) to species,
            sex?.let { getString(Res.string.pdf_sex) to it },
            breed?.let { getString(Res.string.pdf_breed) to it },
            birth?.let { getString(Res.string.pdf_birth) to it },
            pet.distinguishingMarks?.let { getString(Res.string.pdf_marks) to it },
            pet.microchip?.let { getString(Res.string.pdf_microchip) to it },
            pet.allergies?.let { getString(Res.string.pdf_allergies) to it },
            pet.conditions?.let { getString(Res.string.pdf_conditions) to it },
            pet.ownerName?.let { getString(Res.string.pdf_owner) to it },
        ),
    )

    blocks += PdfBlock.Section(getString(Res.string.pdf_section_next))
    val next = nextDue
    blocks += PdfBlock.Paragraph(
        if (next == null) {
            getString(Res.string.pdf_next_none)
        } else {
            val name = next.record.nextDateLabel
                ?: vaccines.firstOrNull { it.record.id == next.record.id }?.typeLabels?.firstOrNull()
                ?: getString(Res.string.pdf_vaccine_fallback)
            val line = if (next.confirmed) Res.string.pdf_next_line else Res.string.pdf_next_unconfirmed
            getString(line, name, next.date.formatLongText())
        },
    )

    if (vaccines.isNotEmpty()) {
        blocks += PdfBlock.Section(getString(Res.string.pdf_section_vaccines))
        val lotLabel: suspend (String) -> String = { getString(Res.string.pdf_lot, it) }
        blocks += PdfBlock.Table(
            headers = listOf(
                getString(Res.string.pdf_col_date),
                getString(Res.string.pdf_col_types),
                getString(Res.string.pdf_col_product),
                getString(Res.string.pdf_col_expiry),
                getString(Res.string.pdf_col_vet),
            ),
            rows = vaccines.map { v ->
                listOf(
                    v.record.applicationDate.formatLongText(),
                    v.typeLabels.joinToString(", "),
                    v.record.items.mapNotNull { item ->
                        listOfNotNull(item.productName, item.lot?.let { lotLabel(it) }).joinToString(" · ").ifEmpty { null }
                    }.joinToString("\n"),
                    v.record.items.mapNotNull { it.expiryDate?.formatLongText() }.joinToString("\n"),
                    v.vet?.name.orEmpty(),
                )
            },
            weights = listOf(1.1f, 1.6f, 1.8f, 1.1f, 1.4f),
        )
    } else if (vaccinesIncluded && cardPhotos.isEmpty()) {
        blocks += PdfBlock.Paragraph(getString(Res.string.pdf_no_vaccines))
    }

    if (medications.isNotEmpty()) {
        blocks += PdfBlock.Section(getString(Res.string.pdf_section_medications))
        blocks += PdfBlock.Table(
            headers = listOf(getString(Res.string.pdf_col_medication), getString(Res.string.pdf_col_dose), getString(Res.string.pdf_col_frequency), getString(Res.string.pdf_col_until)),
            rows = medications.map {
                listOf(it.name, it.dose.orEmpty(), getPluralString(Res.plurals.pdf_every_hours, it.everyHours, it.everyHours), it.endDate?.formatLongText().orEmpty())
            },
            weights = listOf(1.6f, 1.6f, 1.1f, 1.1f),
        )
    }

    if (care.isNotEmpty()) {
        blocks += PdfBlock.Section(getString(Res.string.pdf_section_care))
        blocks += PdfBlock.Table(
            headers = listOf(getString(Res.string.pdf_col_care), getString(Res.string.pdf_col_last), getString(Res.string.pdf_col_next)),
            rows = care.map { task ->
                listOf(
                    task.title?.takeIf { task.kind == CareKind.OTHER } ?: getString(task.kind.label()),
                    task.lastDate?.formatLongText().orEmpty(),
                    task.nextDate?.formatLongText().orEmpty(),
                )
            },
            weights = listOf(2f, 1f, 1f),
        )
    }

    if (weights.isNotEmpty()) {
        val separator = getString(UiRes.string.decimal_separator)
        blocks += PdfBlock.Section(getString(Res.string.pdf_section_weight))
        blocks += PdfBlock.Table(
            headers = listOf(getString(Res.string.pdf_col_date), getString(Res.string.pdf_col_weight)),
            rows = weights.sortedByDescending { it.date }.map { listOf(it.date.formatLongText(), getString(UiRes.string.weight_kg, formatKgNumber(it.grams, separator))) },
            weights = listOf(1f, 1f),
        )
    }

    if (cardPhotos.isNotEmpty()) {
        blocks += PdfBlock.Images(cardPhotos.mapIndexed { i, photo -> getString(Res.string.pdf_page, i + 1) to photoPath(photo.path) })
    }

    return PdfDocumentSpec(blocks, footer = getString(Res.string.pdf_footer, generatedOn.formatLongText()), colors = colors)
}

/** Nombre de archivo sin tildes ni espacios, para que llegue igual por WhatsApp o correo. */
internal fun safeFileName(name: String, fallback: String): String {
    val plain = name.map { c ->
        when (c) {
            'á', 'à', 'ä', 'â' -> 'a'
            'é', 'è', 'ë', 'ê' -> 'e'
            'í', 'ì', 'ï', 'î' -> 'i'
            'ó', 'ò', 'ö', 'ô' -> 'o'
            'ú', 'ù', 'ü', 'û' -> 'u'
            'ñ' -> 'n'
            'Á', 'À', 'Ä', 'Â' -> 'A'
            'É', 'È', 'Ë', 'Ê' -> 'E'
            'Í', 'Ì', 'Ï', 'Î' -> 'I'
            'Ó', 'Ò', 'Ö', 'Ô' -> 'O'
            'Ú', 'Ù', 'Ü', 'Û' -> 'U'
            'Ñ' -> 'N'
            else -> c
        }
    }.joinToString("")
    return plain.replace(Regex("[^A-Za-z0-9]+"), "-").trim('-').ifEmpty { fallback }.take(40)
}
