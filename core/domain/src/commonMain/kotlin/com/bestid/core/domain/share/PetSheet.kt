package com.bestid.core.domain.share

import com.bestid.core.domain.port.AppClock
import com.bestid.core.domain.port.CareTaskRepository
import com.bestid.core.domain.port.PetRepository
import com.bestid.core.domain.port.PhotoRepository
import com.bestid.core.domain.port.VaccineRecordRepository
import com.bestid.core.domain.port.VaccineTypeRepository
import com.bestid.core.domain.port.VetRepository
import com.bestid.core.domain.port.WeightRepository
import com.bestid.core.domain.schedule.NextDue
import com.bestid.core.domain.schedule.NextDueCalculator
import com.bestid.core.domain.usecase.ObserveTreatments
import com.bestid.core.model.CareTask
import com.bestid.core.model.Medication
import com.bestid.core.model.Pet
import com.bestid.core.model.Photo
import com.bestid.core.model.VaccineRecord
import com.bestid.core.model.Vet
import com.bestid.core.model.WeightEntry
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate

/**
 * Qué incluir en la ficha (SH1): todo lo de salud marcado (vacunas, cuidados, peso y fotos de la cartilla),
 * nombre del tutor sin marcar (D58). La dirección nunca va en la ficha (D34).
 */
data class SheetOptions(
    /** Alergias y condiciones. */
    val includeAlerts: Boolean = true,
    val includeVaccines: Boolean = true,
    val includeCardPhotos: Boolean = true,
    val includeCare: Boolean = true,
    val includeWeight: Boolean = true,
    val includeOwnerName: Boolean = false,
)

/** Una vacuna lista para la tabla: con los nombres de sus tipos y su veterinaria. */
data class SheetVaccine(val record: VaccineRecord, val typeLabels: List<String>, val vet: Vet?)

/** Datos de la ficha en PDF. Sin textos de interfaz: los pone la pantalla (regla 3). */
data class PetSheet(
    /** Nunca con dirección; con el nombre del tutor solo si se pidió. */
    val pet: Pet,
    /** Si se marcó "Vacunas". Sin marcar, la ficha no puede decir "sin vacunas registradas". */
    val vaccinesIncluded: Boolean,
    /** De la más reciente a la más antigua. Vacía si no se incluyeron o no hay. */
    val vaccines: List<SheetVaccine>,
    val nextDue: NextDue?,
    /** Desparasitaciones y otros cuidados, por próxima fecha. */
    val care: List<CareTask>,
    /** Medicinas del tratamiento en curso. */
    val medications: List<Medication>,
    val weights: List<WeightEntry>,
    /** Páginas de la cartilla, sin repetir, en el orden de las vacunas. */
    val cardPhotos: List<Photo>,
    val generatedOn: LocalDate,
)

/** Arma la ficha de una mascota con lo activo (sin borrados) y según [SheetOptions]. */
class BuildPetSheet(
    private val pets: PetRepository,
    private val records: VaccineRecordRepository,
    private val types: VaccineTypeRepository,
    private val vets: VetRepository,
    private val care: CareTaskRepository,
    private val weights: WeightRepository,
    private val treatments: ObserveTreatments,
    private val photos: PhotoRepository,
    private val clock: AppClock,
) {
    suspend operator fun invoke(petId: String, options: SheetOptions): PetSheet? {
        val pet = pets.observePet(petId).first() ?: return null
        val petRecords = records.observeForPet(petId).first()
        val labels = types.getAll().associate { it.id to it.label }
        val today = clock.today()
        val vaccines = if (!options.includeVaccines) emptyList() else petRecords.map { record ->
            SheetVaccine(record, record.typeIds.mapNotNull { labels[it] }, record.vetId?.let { vets.get(it) })
        }
        val pageIds = if (options.includeCardPhotos) petRecords.flatMap { it.sourcePhotoIds }.distinct() else emptyList()
        val pages = photos.get(pageIds).associateBy { it.id }
        return PetSheet(
            pet = pet.copy(
                ownerName = pet.ownerName.takeIf { options.includeOwnerName },
                ownerAddress = null,
                allergies = pet.allergies.takeIf { options.includeAlerts },
                conditions = pet.conditions.takeIf { options.includeAlerts },
            ),
            vaccinesIncluded = options.includeVaccines,
            vaccines = vaccines,
            nextDue = NextDueCalculator.nextDue(petRecords, today),
            care = if (options.includeCare) care.observeForPet(petId).first() else emptyList(),
            medications = if (options.includeCare) treatments(petId).first().filter { it.next != null }.map { it.medication } else emptyList(),
            weights = if (options.includeWeight) weights.observeForPet(petId).first() else emptyList(),
            cardPhotos = pageIds.mapNotNull { pages[it] },
            generatedOn = today,
        )
    }
}
