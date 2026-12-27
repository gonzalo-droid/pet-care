package com.bestid.core.domain.usecase

import com.bestid.core.domain.port.AppClock
import com.bestid.core.domain.port.IdGenerator
import com.bestid.core.domain.port.MedicationRepository
import com.bestid.core.domain.schedule.MedicationSchedule
import com.bestid.core.domain.schedule.Treatment
import com.bestid.core.model.DoseLog
import com.bestid.core.model.Medication
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

/** Datos del formulario de medicina. `id == null` crea una nueva. */
data class MedicationDraft(
    val id: String? = null,
    val petId: String,
    val name: String,
    val dose: String? = null,
    val everyHours: Int? = null,
    val startDate: LocalDate? = null,
    val firstTime: LocalTime? = null,
    val endDate: LocalDate? = null,
    val reminderEnabled: Boolean = true,
)

enum class MedicationError { NAME_REQUIRED, INTERVAL_REQUIRED, START_REQUIRED, TIME_REQUIRED, END_BEFORE_START }

sealed interface SaveMedicationResult {
    data class Saved(val medication: Medication) : SaveMedicationResult
    data class Invalid(val errors: List<MedicationError>) : SaveMedicationResult
}

/** Tratamientos de una mascota, con la dosis que toca. */
class ObserveTreatments(private val repo: MedicationRepository, private val clock: AppClock) {
    operator fun invoke(petId: String): Flow<List<Treatment>> =
        combine(repo.observeForPet(petId), repo.observeDoses()) { medications, doses ->
            medications.map { MedicationSchedule.treatment(it, doses, clock.nowLocal()) }
        }
}

class ObserveTreatment(private val repo: MedicationRepository, private val clock: AppClock) {
    operator fun invoke(id: String): Flow<Treatment?> =
        combine(repo.observe(id), repo.observeDoses()) { medication, doses ->
            medication?.let { MedicationSchedule.treatment(it, doses, clock.nowLocal()) }
        }
}

class SaveMedication(private val repo: MedicationRepository, private val clock: AppClock, private val ids: IdGenerator) {
    suspend operator fun invoke(draft: MedicationDraft): SaveMedicationResult {
        val name = draft.name.cleaned()
        val hours = draft.everyHours?.takeIf { it in 1..MAX_HOURS }
        val errors = buildList {
            if (name == null) add(MedicationError.NAME_REQUIRED)
            if (hours == null) add(MedicationError.INTERVAL_REQUIRED)
            if (draft.startDate == null) add(MedicationError.START_REQUIRED)
            if (draft.firstTime == null) add(MedicationError.TIME_REQUIRED)
            if (draft.startDate != null && draft.endDate != null && draft.endDate < draft.startDate) add(MedicationError.END_BEFORE_START)
        }
        if (errors.isNotEmpty()) return SaveMedicationResult.Invalid(errors)
        val now = clock.now()
        val existing = draft.id?.let { repo.get(it) }
        val medication = Medication(
            id = existing?.id ?: ids.newId(),
            petId = draft.petId,
            name = requireNotNull(name),
            dose = draft.dose.cleaned(),
            everyHours = requireNotNull(hours),
            start = LocalDateTime(requireNotNull(draft.startDate), requireNotNull(draft.firstTime)),
            endDate = draft.endDate,
            reminderEnabled = draft.reminderEnabled,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
            deletedAt = null,
        )
        repo.upsert(medication)
        return SaveMedicationResult.Saved(medication)
    }

    companion object {
        /** Un año: el tope solo evita cuentas absurdas. */
        const val MAX_HOURS = 24 * 365
    }
}

/** "Ya se la di". */
class GiveDose(private val repo: MedicationRepository, private val clock: AppClock) {
    suspend operator fun invoke(medicationId: String, dose: Int): DoseLog {
        val now = clock.now()
        return DoseLog(medicationId, dose, givenAt = now, updatedAt = now, deletedAt = null).also { repo.upsertDose(it) }
    }
}

/** Deshace "Ya se la di". */
class UndoDose(private val repo: MedicationRepository, private val clock: AppClock) {
    suspend operator fun invoke(medicationId: String, dose: Int) {
        val given = repo.observeDoses().first().firstOrNull { it.medicationId == medicationId && it.dose == dose } ?: return
        val now = clock.now()
        repo.upsertDose(given.copy(updatedAt = now, deletedAt = now))
    }
}

class DeleteMedication(private val repo: MedicationRepository, private val clock: AppClock) {
    suspend operator fun invoke(id: String) {
        val medication = repo.get(id) ?: return
        val now = clock.now()
        repo.upsert(medication.copy(deletedAt = now, updatedAt = now))
    }
}

class RestoreMedication(private val repo: MedicationRepository, private val clock: AppClock) {
    suspend operator fun invoke(id: String) {
        val medication = repo.get(id) ?: return
        repo.upsert(medication.copy(deletedAt = null, updatedAt = clock.now()))
    }
}
