package com.bestid.feature.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bestid.core.domain.port.AppClock
import com.bestid.core.domain.port.NotificationPermission
import com.bestid.core.domain.reminder.ObserveNotificationPermission
import com.bestid.core.domain.reminder.ShouldAskNotificationPermission
import com.bestid.core.domain.schedule.Treatment
import com.bestid.core.domain.usecase.CareDraft
import com.bestid.core.domain.usecase.DeleteCareTask
import com.bestid.core.domain.usecase.DeleteWeight
import com.bestid.core.domain.usecase.MarkCareDone
import com.bestid.core.domain.usecase.ObserveCareTask
import com.bestid.core.domain.usecase.ObserveCareTasks
import com.bestid.core.domain.usecase.ObserveHealthEvents
import com.bestid.core.domain.usecase.ObserveSelectedPet
import com.bestid.core.domain.usecase.ObserveTreatments
import com.bestid.core.domain.usecase.ObserveWeights
import com.bestid.core.domain.usecase.SaveCareResult
import com.bestid.core.domain.usecase.SaveCareTask
import com.bestid.core.domain.usecase.SaveWeight
import com.bestid.core.domain.usecase.SaveWeightResult
import com.bestid.core.domain.validation.CareError
import com.bestid.core.domain.validation.HealthValidation
import com.bestid.core.domain.validation.WeightError
import com.bestid.core.model.CareKind
import com.bestid.core.model.CareTask
import com.bestid.core.model.HealthEvent
import com.bestid.core.model.IntervalUnit
import com.bestid.core.model.Pet
import com.bestid.core.model.WeightEntry
import com.bestid.core.ui.Retry
import com.bestid.core.ui.attempt
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

data class HealthState(
    val loading: Boolean = true,
    /** No se pudieron leer los datos: se muestra el error con "Reintentar". */
    val failed: Boolean = false,
    val pet: Pet? = null,
    val treatments: List<Treatment> = emptyList(),
    val cares: List<CareTask> = emptyList(),
    val weights: List<WeightEntry> = emptyList(),
    /** Del más reciente al más antiguo. */
    val events: List<HealthEvent> = emptyList(),
    val today: LocalDate? = null,
    val permission: NotificationPermission? = null,
)

/** Salud (S1): medicinas, cuidados y el registro de la mascota seleccionada. */
@OptIn(ExperimentalCoroutinesApi::class)
class HealthViewModel(
    observeSelectedPet: ObserveSelectedPet,
    observeTreatments: ObserveTreatments,
    observeCares: ObserveCareTasks,
    observeWeights: ObserveWeights,
    observeEvents: ObserveHealthEvents,
    private val markCareDone: MarkCareDone,
    private val observePermission: ObserveNotificationPermission,
    private val clock: AppClock,
) : ViewModel() {
    private val permission = MutableStateFlow<NotificationPermission?>(null)
    private val _actionFailed = MutableStateFlow(false)

    /** Falló marcar un cuidado: se muestra un aviso y el dato queda como estaba. */
    val actionFailed: StateFlow<Boolean> = _actionFailed.asStateFlow()

    private val _doneCare = MutableStateFlow<CareTask?>(null)

    /** Se marcó un cuidado como hecho hoy: la pantalla ofrece "Deshacer" con el cuidado como estaba. */
    val doneCare: StateFlow<CareTask?> = _doneCare.asStateFlow()

    private val retryHealthState = Retry()

    val state: StateFlow<HealthState> = retryHealthState.wrap(HealthState(loading = false, failed = true)) {
        observeSelectedPet().flatMapLatest { pet ->
            if (pet == null) {
                flowOf(HealthState(loading = false))
            } else {
                combine(
                    observeTreatments(pet.id),
                    observeCares(pet.id),
                    observeWeights(pet.id),
                    observeEvents(pet.id),
                    permission,
                ) { treatments, cares, weights, events, perm ->
                    HealthState(false, false, pet, treatments, cares, weights, events, clock.today(), perm)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HealthState())

    fun retry() = retryHealthState.retry()

    /** Se vuelve a leer al volver a la pantalla (por si se cambió en los ajustes del sistema). */
    fun refreshPermission() {
        viewModelScope.launch { permission.value = observePermission() }
    }

    fun markDone(careId: String) {
        viewModelScope.launch {
            attempt { markCareDone(careId) }
                .onSuccess { previous ->
                    _actionFailed.value = false
                    _doneCare.value = previous
                }
                .onFailure { _actionFailed.value = true }
        }
    }

    fun doneShown() {
        _doneCare.value = null
    }
}

data class WeightsState(
    val loading: Boolean = true,
    val failed: Boolean = false,
    val pet: Pet? = null,
    val weights: List<WeightEntry> = emptyList(),
)

/** Historial de peso de la mascota seleccionada. */
@OptIn(ExperimentalCoroutinesApi::class)
class WeightsViewModel(
    observeSelectedPet: ObserveSelectedPet,
    observeWeights: ObserveWeights,
    private val deleteWeight: DeleteWeight,
) : ViewModel() {
    private val retry = Retry()
    val state: StateFlow<WeightsState> = retry.wrap(WeightsState(loading = false, failed = true)) {
        observeSelectedPet().flatMapLatest { pet ->
            if (pet == null) flowOf(WeightsState(loading = false)) else observeWeights(pet.id).map { WeightsState(false, false, pet, it) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WeightsState())

    private val _deleteFailed = MutableStateFlow(false)
    val deleteFailed: StateFlow<Boolean> = _deleteFailed.asStateFlow()

    private val _deletedId = MutableStateFlow<String?>(null)

    /** Se borró un peso: la pantalla ofrece "Deshacer". */
    val deletedId: StateFlow<String?> = _deletedId.asStateFlow()

    fun retry() = retry.retry()

    fun delete(id: String) {
        viewModelScope.launch {
            val result = attempt { deleteWeight(id) }
            _deleteFailed.value = result.isFailure
            if (result.isSuccess) _deletedId.value = id
        }
    }

    fun undoShown() {
        _deletedId.value = null
    }
}

data class CareFormState(
    /** El guardado falló (por ejemplo, sin espacio): se muestra el aviso y el formulario sigue abierto. */
    val saveFailed: Boolean = false,
    val loaded: Boolean = false,
    val isEdit: Boolean = false,
    val petId: String? = null,
    val kind: CareKind = CareKind.DEWORM_INTERNAL,
    val title: String = "",
    val lastDate: LocalDate? = null,
    val intervalText: String = "",
    val unit: IntervalUnit = IntervalUnit.MONTH,
    val reminderEnabled: Boolean = true,
    val errors: List<CareError> = emptyList(),
    val saving: Boolean = false,
    /** Hay cambios sin guardar: cerrar pregunta antes de descartar. */
    val dirty: Boolean = false,
    val loadFailed: Boolean = false,
    /** Se pidió editar un cuidado que ya no existe (por ejemplo, desde un aviso viejo). */
    val notFound: Boolean = false,
    val deleteFailed: Boolean = false,
    val done: Boolean = false,
    /** Primer logro: mostrar la pantalla de permiso de avisos (O5) al cerrar. */
    val askPermission: Boolean = false,
    val deletedId: String? = null,
)

/** Agregar o editar cuidado (S2). */
class CareFormViewModel(
    private val careId: String?,
    private val observeSelectedPet: ObserveSelectedPet,
    private val observeCare: ObserveCareTask,
    private val saveCare: SaveCareTask,
    private val deleteCare: DeleteCareTask,
    private val shouldAskPermission: ShouldAskNotificationPermission,
) : ViewModel() {
    private val _state = MutableStateFlow(CareFormState())
    val state: StateFlow<CareFormState> = _state.asStateFlow()

    init {
        load()
    }

    fun retryLoad() {
        _state.update { it.copy(loadFailed = false) }
        load()
    }

    private fun edit(transform: (CareFormState) -> CareFormState) = _state.update { transform(it).copy(dirty = true) }

    private fun load() {
        viewModelScope.launch {
            attempt { loadState() }
                .onSuccess { _state.value = it }
                .onFailure { _state.update { it.copy(loadFailed = true) } }
        }
    }

    private suspend fun loadState(): CareFormState {
        val care = careId?.let { observeCare(it).first() }
        if (careId != null && care == null) return CareFormState(loaded = true, notFound = true)
        return if (care == null) {
            CareFormState(loaded = true, petId = observeSelectedPet().first()?.id)
        } else {
            CareFormState(
                loaded = true,
                isEdit = true,
                petId = care.petId,
                kind = care.kind,
                title = care.title.orEmpty(),
                lastDate = care.lastDate,
                intervalText = care.intervalValue?.toString().orEmpty(),
                unit = care.intervalUnit ?: IntervalUnit.MONTH,
                reminderEnabled = care.reminderEnabled,
            )
        }
    }

    fun onKind(kind: CareKind) = edit { it.copy(kind = kind, errors = emptyList()) }
    fun onTitle(value: String) = edit { it.copy(title = value, errors = it.errors - CareError.TITLE_REQUIRED) }
    fun onLastDate(value: LocalDate) = edit { it.copy(lastDate = value, errors = emptyList()) }
    fun onInterval(value: String) = edit { it.copy(intervalText = value.filter(Char::isDigit).take(3), errors = it.errors - CareError.INTERVAL_REQUIRED) }
    fun onUnit(value: IntervalUnit) = edit { it.copy(unit = value) }
    fun onReminder(value: Boolean) = edit { it.copy(reminderEnabled = value, errors = emptyList()) }

    fun save() {
        val s = _state.value
        val petId = s.petId ?: return
        if (s.saving) return
        _state.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            val result = attempt { saveCare(
                CareDraft(
                    id = careId,
                    petId = petId,
                    kind = s.kind,
                    title = s.title,
                    lastDate = s.lastDate,
                    intervalValue = s.intervalText.toIntOrNull(),
                    intervalUnit = s.unit,
                    reminderEnabled = s.reminderEnabled,
                ),
            ) }.getOrElse {
                _state.update { it.copy(saving = false, saveFailed = true) }
                return@launch
            }
            when (result) {
                is SaveCareResult.Saved -> {
                    val ask = result.task.reminderEnabled && result.task.nextDate != null && shouldAskPermission()
                    _state.update { it.copy(saving = false, done = true, askPermission = ask) }
                }
                is SaveCareResult.Invalid -> _state.update { it.copy(saving = false, errors = result.errors) }
            }
        }
    }

    fun delete() {
        val id = careId ?: return
        viewModelScope.launch {
            attempt { deleteCare(id) }
                .onSuccess { _state.update { it.copy(done = true, deletedId = id, deleteFailed = false) } }
                .onFailure { _state.update { it.copy(deleteFailed = true) } }
        }
    }
}

data class WeightFormState(
    /** El guardado falló (por ejemplo, sin espacio): se muestra el aviso y el formulario sigue abierto. */
    val saveFailed: Boolean = false,
    val petId: String? = null,
    val date: LocalDate? = null,
    val kgText: String = "",
    val error: WeightError? = null,
    val saving: Boolean = false,
    /** Ya se buscó la mascota seleccionada (para avisar si no hay ninguna). */
    val loaded: Boolean = false,
    val dirty: Boolean = false,
    val done: Boolean = false,
)

/** Agregar peso (S3): fecha (hoy por defecto) y peso en kg con coma decimal. */
class WeightFormViewModel(
    private val observeSelectedPet: ObserveSelectedPet,
    private val saveWeight: SaveWeight,
    clock: AppClock,
) : ViewModel() {
    private val _state = MutableStateFlow(WeightFormState(date = clock.today()))
    val state: StateFlow<WeightFormState> = _state.asStateFlow()

    init {
        viewModelScope.launch { _state.update { it.copy(petId = observeSelectedPet().first()?.id, loaded = true) } }
    }

    fun onDate(value: LocalDate) = _state.update { it.copy(date = value, error = null, dirty = true) }
    fun onKg(value: String) = _state.update { it.copy(kgText = value.filter { c -> c.isDigit() || c == ',' || c == '.' }.take(7), error = null, dirty = true) }

    fun save() {
        val s = _state.value
        val petId = s.petId ?: return
        val date = s.date ?: return
        if (s.saving) return
        _state.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            val result = attempt { saveWeight(petId, date, HealthValidation.parseKilograms(s.kgText)) }.getOrElse {
                _state.update { it.copy(saving = false, saveFailed = true) }
                return@launch
            }
            when (result) {
                is SaveWeightResult.Saved -> _state.update { it.copy(saving = false, done = true) }
                is SaveWeightResult.Invalid -> _state.update { it.copy(saving = false, error = result.error) }
            }
        }
    }
}
