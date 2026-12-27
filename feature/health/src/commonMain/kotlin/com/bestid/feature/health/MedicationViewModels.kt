package com.bestid.feature.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bestid.core.domain.port.AppClock
import com.bestid.core.domain.reminder.ShouldAskNotificationPermission
import com.bestid.core.domain.schedule.Treatment
import com.bestid.core.domain.usecase.DeleteMedication
import com.bestid.core.domain.usecase.GiveDose
import com.bestid.core.domain.usecase.MedicationDraft
import com.bestid.core.domain.usecase.MedicationError
import com.bestid.core.domain.usecase.ObservePet
import com.bestid.core.domain.usecase.ObservePetVet
import com.bestid.core.domain.usecase.ObserveSelectedPet
import com.bestid.core.domain.usecase.ObserveTreatment
import com.bestid.core.domain.usecase.SaveMedication
import com.bestid.core.domain.usecase.SaveMedicationResult
import com.bestid.core.model.Pet
import com.bestid.core.model.Vet
import com.bestid.core.ui.Retry
import com.bestid.core.ui.attempt
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class MedicationState(
    val loading: Boolean = true,
    val failed: Boolean = false,
    /** `null` ya cargado = la medicina ya no existe. */
    val treatment: Treatment? = null,
    val pet: Pet? = null,
    val vet: Vet? = null,
    val today: LocalDate? = null,
)

/** Una medicina: qué dosis toca y cómo va el tratamiento. */
@OptIn(ExperimentalCoroutinesApi::class)
class MedicationViewModel(
    private val medicationId: String,
    observeTreatment: ObserveTreatment,
    observePet: ObservePet,
    observePetVet: ObservePetVet,
    private val giveDose: GiveDose,
    clock: AppClock,
) : ViewModel() {
    private val retry = Retry()
    val state: StateFlow<MedicationState> = retry.wrap(MedicationState(loading = false, failed = true)) {
        observeTreatment(medicationId).flatMapLatest { treatment ->
            if (treatment == null) {
                flowOf(MedicationState(loading = false))
            } else {
                observePet(treatment.medication.petId).flatMapLatest { pet ->
                    (pet?.let { observePetVet(it) } ?: flowOf(null)).map { MedicationState(false, false, treatment, pet, it, clock.today()) }
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MedicationState())

    private val _giveFailed = MutableStateFlow(false)
    val giveFailed: StateFlow<Boolean> = _giveFailed.asStateFlow()

    private val _givenDose = MutableStateFlow<Int?>(null)

    /** Se marcó una dosis: la pantalla ofrece "Deshacer". */
    val givenDose: StateFlow<Int?> = _givenDose.asStateFlow()

    fun retry() = retry.retry()

    fun give(dose: Int) {
        viewModelScope.launch {
            val result = attempt { giveDose(medicationId, dose) }
            _giveFailed.value = result.isFailure
            if (result.isSuccess) _givenDose.value = dose
        }
    }

    fun givenShown() {
        _givenDose.value = null
    }
}

data class MedicationFormState(
    val saveFailed: Boolean = false,
    val loaded: Boolean = false,
    val isEdit: Boolean = false,
    val petId: String? = null,
    val name: String = "",
    val dose: String = "",
    val hoursText: String = "",
    val startDate: LocalDate? = null,
    val firstTime: LocalTime? = null,
    val endDate: LocalDate? = null,
    val reminderEnabled: Boolean = true,
    val errors: List<MedicationError> = emptyList(),
    val saving: Boolean = false,
    val dirty: Boolean = false,
    val loadFailed: Boolean = false,
    val notFound: Boolean = false,
    val deleteFailed: Boolean = false,
    val done: Boolean = false,
    val askPermission: Boolean = false,
    val deletedId: String? = null,
)

/** Agregar o editar medicina, con lo que indicó la veterinaria. */
class MedicationFormViewModel(
    private val medicationId: String?,
    private val observeSelectedPet: ObserveSelectedPet,
    private val observeTreatment: ObserveTreatment,
    private val saveMedication: SaveMedication,
    private val deleteMedication: DeleteMedication,
    private val shouldAskPermission: ShouldAskNotificationPermission,
    private val clock: AppClock,
) : ViewModel() {
    private val _state = MutableStateFlow(MedicationFormState())
    val state: StateFlow<MedicationFormState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loadFailed = false) }
        viewModelScope.launch {
            attempt { loadState() }
                .onSuccess { _state.value = it }
                .onFailure { _state.update { it.copy(loadFailed = true) } }
        }
    }

    private suspend fun loadState(): MedicationFormState {
        if (medicationId == null) return MedicationFormState(loaded = true, petId = observeSelectedPet().first()?.id, startDate = clock.today())
        val medication = observeTreatment(medicationId).first()?.medication ?: return MedicationFormState(loaded = true, notFound = true)
        return MedicationFormState(
            loaded = true,
            isEdit = true,
            petId = medication.petId,
            name = medication.name,
            dose = medication.dose.orEmpty(),
            hoursText = medication.everyHours.toString(),
            startDate = medication.start.date,
            firstTime = medication.start.time,
            endDate = medication.endDate,
            reminderEnabled = medication.reminderEnabled,
        )
    }

    /** Aplica un cambio de la persona y quita [clears] de los errores. */
    private fun edit(vararg clears: MedicationError, transform: (MedicationFormState) -> MedicationFormState) =
        _state.update { transform(it).copy(dirty = true, errors = it.errors - clears.toSet()) }

    fun onName(value: String) = edit(MedicationError.NAME_REQUIRED) { it.copy(name = value) }
    fun onDose(value: String) = edit { it.copy(dose = value) }
    fun onHours(value: String) = edit(MedicationError.INTERVAL_REQUIRED) { it.copy(hoursText = value.filter(Char::isDigit).take(4)) }
    fun onStart(value: LocalDate) = edit(MedicationError.START_REQUIRED, MedicationError.END_BEFORE_START) { it.copy(startDate = value) }
    fun onFirstTime(value: LocalTime) = edit(MedicationError.TIME_REQUIRED) { it.copy(firstTime = value) }
    fun onEnd(value: LocalDate?) = edit(MedicationError.END_BEFORE_START) { it.copy(endDate = value) }
    fun onReminder(value: Boolean) = edit { it.copy(reminderEnabled = value) }

    fun save() {
        val s = _state.value
        val petId = s.petId ?: return
        if (s.saving) return
        _state.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            val draft = MedicationDraft(
                medicationId, petId, s.name, s.dose, s.hoursText.toIntOrNull(), s.startDate, s.firstTime, s.endDate, s.reminderEnabled,
            )
            val result = attempt { saveMedication(draft) }.getOrElse {
                _state.update { it.copy(saving = false, saveFailed = true) }
                return@launch
            }
            when (result) {
                is SaveMedicationResult.Saved -> {
                    val ask = result.medication.reminderEnabled && shouldAskPermission()
                    _state.update { it.copy(saving = false, done = true, askPermission = ask) }
                }
                is SaveMedicationResult.Invalid -> _state.update { it.copy(saving = false, errors = result.errors) }
            }
        }
    }

    fun delete() {
        val id = medicationId ?: return
        viewModelScope.launch {
            attempt { deleteMedication(id) }
                .onSuccess { _state.update { it.copy(done = true, deletedId = id, deleteFailed = false) } }
                .onFailure { _state.update { it.copy(deleteFailed = true) } }
        }
    }
}
