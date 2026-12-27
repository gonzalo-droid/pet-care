package com.bestid.feature.pet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.component.EmptyState
import com.bestid.core.designsystem.component.ErrorState
import com.bestid.core.designsystem.component.IconAction
import com.bestid.core.designsystem.component.LoadingState
import com.bestid.core.designsystem.component.NavRow
import com.bestid.core.designsystem.component.PetIdCard
import com.bestid.core.designsystem.component.PrimaryButton
import com.bestid.core.designsystem.component.ProgressRow
import com.bestid.core.designsystem.component.RowsCard
import com.bestid.core.designsystem.component.TabHeader
import com.bestid.core.designsystem.component.TextAction
import com.bestid.core.designsystem.component.centeredMaxWidth
import com.bestid.core.designsystem.component.palette
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.domain.usecase.PetField
import com.bestid.core.domain.usecase.missingFields
import com.bestid.core.model.DatePrecision
import com.bestid.core.model.Food
import com.bestid.core.model.Pet
import com.bestid.core.model.Species
import com.bestid.core.navigation.DocumentsRoute
import com.bestid.core.navigation.FoodEditRoute
import com.bestid.core.navigation.FoodRoute
import com.bestid.core.navigation.Route
import com.bestid.core.navigation.ShareRoute
import com.bestid.core.ui.age
import com.bestid.core.ui.avatar
import com.bestid.core.ui.formatLong
import com.bestid.core.ui.joinWithAnd
import com.bestid.core.ui.phoneNumber
import com.bestid.core.ui.rememberCaller
import com.bestid.core.ui.resources.Res as UiRes
import com.bestid.core.ui.resources.state_load_error
import com.bestid.core.ui.speciesAndSex
import com.bestid.feature.pet.resources.Res
import com.bestid.feature.pet.resources.documents_count
import com.bestid.feature.pet.resources.documents_row_empty
import com.bestid.feature.pet.resources.documents_title
import com.bestid.feature.pet.resources.food_row_empty
import com.bestid.feature.pet.resources.food_title
import com.bestid.feature.pet.resources.pet_add
import com.bestid.feature.pet.resources.pet_add_another
import com.bestid.feature.pet.resources.pet_allergies
import com.bestid.feature.pet.resources.pet_card_title
import com.bestid.feature.pet.resources.pet_complete
import com.bestid.feature.pet.resources.pet_edit
import com.bestid.feature.pet.resources.pet_empty_body
import com.bestid.feature.pet.resources.pet_empty_title
import com.bestid.feature.pet.resources.pet_missing
import com.bestid.feature.pet.resources.pet_missing_birth
import com.bestid.feature.pet.resources.pet_missing_breed
import com.bestid.feature.pet.resources.pet_missing_marks
import com.bestid.feature.pet.resources.pet_missing_owner
import com.bestid.feature.pet.resources.pet_row_birth
import com.bestid.feature.pet.resources.pet_row_birth_approx
import com.bestid.feature.pet.resources.pet_row_breed
import com.bestid.feature.pet.resources.pet_row_marks
import com.bestid.feature.pet.resources.pet_row_microchip
import com.bestid.feature.pet.resources.pet_row_owner
import com.bestid.feature.pet.resources.pet_share
import com.bestid.feature.pet.resources.pet_vet
import com.bestid.feature.pet.resources.pet_vet_call
import com.bestid.feature.pet.resources.pet_vet_empty
import com.bestid.feature.pet.resources.pet_vet_no_phone
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.dsl.viewModel

/** Pestaña Mascota (M1): su carnet, comida, documentos y veterinaria. */
@Composable
fun PetScreen(
    onEditPet: (String) -> Unit,
    onAddPet: () -> Unit,
    onNavigate: (Route) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PetTabViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pet = state.pet
    val today = state.today
    when {
        state.loading -> LoadingState(modifier = modifier.fillMaxSize())
        state.failed -> ErrorState(stringResource(UiRes.string.state_load_error), modifier = modifier.fillMaxSize(), onRetry = viewModel::retry)
        pet == null || today == null -> Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            EmptyState(
                illustration = BestIdIcons.PetsFilled,
                title = stringResource(Res.string.pet_empty_title),
                body = stringResource(Res.string.pet_empty_body),
                actionText = stringResource(Res.string.pet_add),
                onAction = onAddPet,
            )
        }
        else -> Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            TabHeader(stringResource(Res.string.pet_card_title), pet.species.avatar().palette())
            Column(
                modifier = Modifier.centeredMaxWidth().padding(horizontal = BestIdTheme.spacing.screen, vertical = BestIdTheme.spacing.sm),
                verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm),
            ) {
                IdCard(pet, today, onEdit = { onEditPet(pet.id) })
                Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    PrimaryButton(stringResource(Res.string.pet_share), onClick = { onNavigate(ShareRoute) }, icon = BestIdIcons.Share, modifier = Modifier.weight(1f))
                    IconAction(BestIdIcons.Edit, stringResource(Res.string.pet_edit), onClick = { onEditPet(pet.id) })
                }
                PetRows(state, pet, today, onEditPet, onNavigate)
                TextAction(
                    text = stringResource(Res.string.pet_add_another),
                    onClick = onAddPet,
                    icon = BestIdIcons.Add,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}

@Composable
private fun IdCard(pet: Pet, today: LocalDate, onEdit: () -> Unit) {
    val birth = pet.birthDate?.formatLong()?.let { date ->
        if (pet.birthDatePrecision != null && pet.birthDatePrecision != DatePrecision.EXACT) stringResource(Res.string.pet_row_birth_approx, date) else date
    }
    val missing = pet.missingFields()
    val missingText = missing.map { stringResource(it.missingLabel()) }.joinWithAnd()
    PetIdCard(
        name = pet.name,
        photo = pet.photoPath,
        species = pet.species.avatar(),
        subtitle = listOfNotNull(pet.speciesAndSex(), pet.age(today)).joinToString(" · "),
        alerts = listOfNotNull(pet.allergies?.let { stringResource(Res.string.pet_allergies, it) }, pet.conditions),
        details = listOfNotNull(
            // En "Otro" la raza es el animal, que ya va en el subtítulo.
            pet.breed?.takeIf { it.isNotBlank() && pet.species != Species.OTHER }?.let { stringResource(Res.string.pet_row_breed) to it },
            birth?.let { stringResource(Res.string.pet_row_birth) to it },
            pet.distinguishingMarks?.takeIf(String::isNotBlank)?.let { stringResource(Res.string.pet_row_marks) to it },
            pet.microchip?.takeIf(String::isNotBlank)?.let { stringResource(Res.string.pet_row_microchip) to it },
            pet.ownerName?.takeIf(String::isNotBlank)?.let { stringResource(Res.string.pet_row_owner) to it },
        ),
        completion = if (missing.isEmpty()) null else {
            {
                ProgressRow(
                    text = pluralStringResource(Res.plurals.pet_missing, missing.size, missingText),
                    progress = (PetField.entries.size - missing.size) / PetField.entries.size.toFloat(),
                    actionText = stringResource(Res.string.pet_complete),
                    onClick = onEdit,
                )
            }
        },
    )
}

/** Comida, documentos y su veterinaria con el botón para llamar. */
@Composable
private fun PetRows(state: PetTabState, pet: Pet, today: LocalDate, onEditPet: (String) -> Unit, onNavigate: (Route) -> Unit) {
    val food = pet.food
    val vet = state.vet
    val number = vet?.phoneNumber()
    val call = rememberCaller()
    RowsCard(
        {
            NavRow(
                title = stringResource(Res.string.food_title),
                subtitle = food?.name ?: stringResource(Res.string.food_row_empty),
                icon = BestIdIcons.Food,
                onClick = { onNavigate(if (food == null) FoodEditRoute else FoodRoute) },
            )
        },
        {
            val expiring = state.documents.expiringSoon(today)
            NavRow(
                title = stringResource(Res.string.documents_title),
                subtitle = when {
                    expiring != null -> expiryText(expiring, today)
                    state.documents.isEmpty() -> stringResource(Res.string.documents_row_empty)
                    else -> pluralStringResource(Res.plurals.documents_count, state.documents.size, state.documents.size)
                },
                icon = BestIdIcons.Document,
                onClick = { onNavigate(DocumentsRoute) },
            )
        },
        {
            NavRow(
                title = vet?.name ?: stringResource(Res.string.pet_vet),
                subtitle = when {
                    vet == null -> stringResource(Res.string.pet_vet_empty)
                    number == null -> stringResource(Res.string.pet_vet_no_phone)
                    else -> vet.contact
                },
                icon = BestIdIcons.Visit,
                onClick = { onEditPet(pet.id) },
                trailing = number?.let {
                    { IconAction(BestIdIcons.Phone, stringResource(Res.string.pet_vet_call, vet.name), onClick = { call(it) }) }
                },
            )
        },
    )
}

private fun PetField.missingLabel(): StringResource = when (this) {
    PetField.BREED -> Res.string.pet_missing_breed
    PetField.BIRTH_DATE -> Res.string.pet_missing_birth
    PetField.MARKS -> Res.string.pet_missing_marks
    PetField.OWNER -> Res.string.pet_missing_owner
}
