package com.bestid.core.ui

import com.bestid.core.ui.resources.language_code
import com.bestid.core.domain.catalog.VaccineCatalog
import androidx.compose.runtime.Composable
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.model.VaccineType
import com.bestid.core.ui.resources.Res
import com.bestid.core.ui.resources.vaccine_and_more
import com.bestid.core.ui.resources.vaccine_cat_triple
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource

private val catTriple = setOf("calicivirus", "rinotraqueitis", "panleucopenia")
private val combined = catTriple + setOf("parvovirus", "distemper", "hepatitis", "leptospirosis", "parainfluenza", "coronavirus")

/** Un sticker del álbum: las vacunas de un registro que se muestran juntas. */
data class VaccineSticker(val typeIds: List<String>) {
    val art: DrawableResource
        get() = when (typeIds.first()) {
            "rabia" -> BestIdIcons.VaccineRabies
            "leucemia" -> BestIdIcons.VaccineLeukemia
            in combined -> BestIdIcons.VaccineTriple
            else -> BestIdIcons.VaccineOther
        }
}

/** Los tipos que suelen ir en una vacuna combinada comparten sticker; los demás llevan uno cada uno. */
fun List<String>.toStickers(): List<VaccineSticker> {
    val (together, apart) = partition { it in combined }
    return (listOf(together).filter { it.isNotEmpty() } + apart.map(::listOf)).map(::VaccineSticker)
}

/** "Rabia", o "Rabies" con la app en inglés. */
@Composable
fun VaccineType.displayName(): String = VaccineCatalog.nameIn(stringResource(Res.string.language_code), label)

/** "Triple felina", "Rabia", "Parvovirus, Distemper" o "Parvovirus y 4 más". */
@Composable
fun VaccineSticker.label(types: Map<String, VaccineType>): String {
    if (typeIds.toSet() == catTriple) return stringResource(Res.string.vaccine_cat_triple)
    val labels = typeIds.mapNotNull { types[it]?.displayName() }
    return if (labels.size > 2) stringResource(Res.string.vaccine_and_more, labels.first(), labels.size - 1) else labels.joinToString()
}

/** Las vacunas de un registro en una línea: "Triple felina, Rabia". */
@Composable
fun List<String>.vaccineNames(types: Map<String, VaccineType>): String =
    toStickers().map { it.label(types) }.filter { it.isNotEmpty() }.joinToString()
