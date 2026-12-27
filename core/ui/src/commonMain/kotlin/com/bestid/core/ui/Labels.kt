package com.bestid.core.ui

import com.bestid.core.ui.resources.age_months
import com.bestid.core.ui.resources.age_years
import org.jetbrains.compose.resources.pluralStringResource
import kotlinx.datetime.monthsUntil
import kotlinx.datetime.LocalDate
import androidx.compose.runtime.Composable
import com.bestid.core.designsystem.component.AvatarSpecies
import com.bestid.core.designsystem.component.PetSelectorItem
import com.bestid.core.model.Pet
import com.bestid.core.model.Sex
import com.bestid.core.model.Species
import com.bestid.core.ui.resources.Res
import com.bestid.core.ui.resources.separator_dot
import com.bestid.core.ui.resources.sex_female
import com.bestid.core.ui.resources.sex_male
import com.bestid.core.ui.resources.species_bird
import com.bestid.core.ui.resources.species_cat
import com.bestid.core.ui.resources.species_cat_female
import com.bestid.core.ui.resources.species_dog
import com.bestid.core.ui.resources.species_fish
import com.bestid.core.ui.resources.species_rabbit
import com.bestid.core.ui.resources.species_turtle
import com.bestid.core.ui.resources.species_dog_female
import com.bestid.core.ui.resources.species_other
import com.bestid.core.ui.resources.species_reptile
import com.bestid.core.ui.resources.species_small_mammal
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Nombre de la especie; para perros y gatos concuerda con el sexo ("Gata"). */
fun Species.label(sex: Sex? = null): StringResource = when (this) {
    Species.DOG -> if (sex == Sex.FEMALE) Res.string.species_dog_female else Res.string.species_dog
    Species.CAT -> if (sex == Sex.FEMALE) Res.string.species_cat_female else Res.string.species_cat
    Species.REPTILE -> Res.string.species_reptile
    Species.BIRD -> Res.string.species_bird
    Species.SMALL_MAMMAL -> Res.string.species_small_mammal
    Species.RABBIT -> Res.string.species_rabbit
    Species.FISH -> Res.string.species_fish
    Species.TURTLE -> Res.string.species_turtle
    Species.OTHER -> Res.string.species_other
}

fun Sex.label(): StringResource = when (this) {
    Sex.FEMALE -> Res.string.sex_female
    Sex.MALE -> Res.string.sex_male
}

/** "Gata · Hembra" o solo la especie si no hay sexo. En "Otro", el animal que escribió la persona. */
@Composable
fun Pet.speciesAndSex(): String {
    val species = breed?.takeIf { species == Species.OTHER && it.isNotBlank() } ?: stringResource(species.label(sex))
    return sex?.let { stringResource(Res.string.separator_dot, species, stringResource(it.label())) } ?: species
}

/** "3 años" o "8 meses"; `null` sin fecha de nacimiento o con menos de un mes. */
@Composable
fun Pet.age(today: LocalDate): String? {
    val months = birthDate?.monthsUntil(today)?.takeIf { it > 0 } ?: return null
    val years = months / 12
    return if (years > 0) pluralStringResource(Res.plurals.age_years, years, years) else pluralStringResource(Res.plurals.age_months, months, months)
}

fun Species.avatar(): AvatarSpecies = when (this) {
    Species.CAT -> AvatarSpecies.CAT
    Species.DOG -> AvatarSpecies.DOG
    Species.REPTILE -> AvatarSpecies.REPTILE
    Species.BIRD -> AvatarSpecies.BIRD
    Species.SMALL_MAMMAL -> AvatarSpecies.SMALL_MAMMAL
    Species.RABBIT -> AvatarSpecies.RABBIT
    Species.FISH -> AvatarSpecies.FISH
    Species.TURTLE -> AvatarSpecies.TURTLE
    Species.OTHER -> AvatarSpecies.OTHER
}

fun Pet.toSelectorItem() = PetSelectorItem(id = id, name = name, photo = photoPath, species = species.avatar())
