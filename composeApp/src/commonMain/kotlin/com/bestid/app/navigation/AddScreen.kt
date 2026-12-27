package com.bestid.app.navigation

import androidx.compose.runtime.Composable
import com.bestid.app.resources.Res
import com.bestid.app.resources.add_by_hand
import com.bestid.app.resources.add_card_photo
import com.bestid.app.resources.add_care
import com.bestid.app.resources.add_document
import com.bestid.app.resources.add_heat
import com.bestid.app.resources.add_medication
import com.bestid.app.resources.add_symptom
import com.bestid.app.resources.add_title
import com.bestid.app.resources.add_vaccine
import com.bestid.app.resources.add_visit
import com.bestid.app.resources.add_weight
import com.bestid.core.designsystem.component.AddOption
import com.bestid.core.designsystem.component.AddPage
import com.bestid.core.designsystem.component.PrimaryButton
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.model.HealthEventKind
import com.bestid.core.model.Pet
import com.bestid.core.model.Sex
import com.bestid.core.navigation.CardCaptureRoute
import com.bestid.core.navigation.CareEditRoute
import com.bestid.core.navigation.DocumentEditRoute
import com.bestid.core.navigation.HealthEventEditRoute
import com.bestid.core.navigation.MedicationEditRoute
import com.bestid.core.navigation.Route
import com.bestid.core.navigation.VaccineEditRoute
import com.bestid.core.navigation.WeightNewRoute
import com.bestid.core.ui.avatar
import org.jetbrains.compose.resources.stringResource

/** "¿Qué anotamos?", el botón + de la barra: la cartilla en foto o cualquier registro a mano. */
@Composable
fun AddScreen(pet: Pet, onClose: () -> Unit, onOpen: (Route) -> Unit) {
    fun event(kind: HealthEventKind) = { onOpen(HealthEventEditRoute(kind = kind.name)) }
    AddPage(
        title = stringResource(Res.string.add_title, pet.name),
        species = pet.species.avatar(),
        photo = pet.photoPath,
        onClose = onClose,
        optionsTitle = stringResource(Res.string.add_by_hand),
        options = listOfNotNull(
            AddOption(BestIdIcons.Vaccines, stringResource(Res.string.add_vaccine)) { onOpen(VaccineEditRoute()) },
            AddOption(BestIdIcons.Medicine, stringResource(Res.string.add_medication)) { onOpen(MedicationEditRoute()) },
            AddOption(BestIdIcons.Care, stringResource(Res.string.add_care)) { onOpen(CareEditRoute()) },
            AddOption(BestIdIcons.Weight, stringResource(Res.string.add_weight)) { onOpen(WeightNewRoute) },
            AddOption(BestIdIcons.Visit, stringResource(Res.string.add_visit), event(HealthEventKind.VISIT)),
            AddOption(BestIdIcons.Symptom, stringResource(Res.string.add_symptom), event(HealthEventKind.SYMPTOM)),
            if (pet.sex == Sex.MALE) null else AddOption(BestIdIcons.Cycle, stringResource(Res.string.add_heat), event(HealthEventKind.HEAT)),
            AddOption(BestIdIcons.Document, stringResource(Res.string.add_document)) { onOpen(DocumentEditRoute()) },
        ),
    ) {
        PrimaryButton(stringResource(Res.string.add_card_photo), onClick = { onOpen(CardCaptureRoute) }, icon = BestIdIcons.PhotoCamera)
    }
}
