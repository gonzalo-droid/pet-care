package com.bestid.feature.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bestid.core.domain.port.AppClock
import com.bestid.core.domain.usecase.DeleteHealthEvent
import com.bestid.core.domain.usecase.GetHealthEvent
import com.bestid.core.domain.usecase.GetPhotos
import com.bestid.core.domain.usecase.HealthEventDraft
import com.bestid.core.domain.usecase.HealthEventError
import com.bestid.core.domain.usecase.ImportPhotos
import com.bestid.core.domain.usecase.ObserveHealthEvents
import com.bestid.core.domain.usecase.ObserveSelectedPet
import com.bestid.core.domain.usecase.SaveHealthEvent
import com.bestid.core.domain.usecase.SaveHealthEventResult
import com.bestid.core.domain.usecase.needsTitle
import com.bestid.core.model.HealthEvent
import com.bestid.core.model.HealthEventKind
import com.bestid.core.model.Pet
import com.bestid.core.model.Photo
import com.bestid.core.platform.image.ImagePickerResult
import com.bestid.core.ui.PhotosState
import com.bestid.core.ui.Retry
import com.bestid.core.ui.attempt
import com.bestid.core.ui.into
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** Las tres listas de la salud: comparten pantalla y formulario. */
enum class HealthLogGroup(val kinds: List<HealthEventKind>) {
    HISTORY(listOf(HealthEventKind.VISIT, HealthEventKind.DIAGNOSIS, HealthEventKind.SURGERY, HealthEventKind.STERILIZATION, HealthEventKind.NOTE)),
    SYMPTOMS(listOf(HealthEventKind.SYMPTOM)),
    CYCLE(listOf(HealthEventKind.HEAT, HealthEventKind.PREGNANCY)),
    ;

    companion object {
        fun of(kind: HealthEventKind): HealthLogGroup = entries.first { kind in it.kinds }
    }
}

data class HealthLogState(
    val loading: Boolean = true,
    val failed: Boolean = false,
    val pet: Pet? = null,
    val events: List<HealthEvent> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class HealthLogViewModel(group: HealthLogGroup, observeSelectedPet: ObserveSelectedPet, observeEvents: ObserveHealthEvents) : ViewModel() {
    private val retry = Retry()
    val state: StateFlow<HealthLogState> = retry.wrap(HealthLogState(loading = false, failed = true)) {
        observeSelectedPet().flatMapLatest { pet ->
            if (pet == null) {
                flowOf(HealthLogState(loading = false))
            } else {
                observeEvents(pet.id).map { events -> HealthLogState(false, false, pet, events.filter { it.kind in group.kinds }) }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HealthLogState())

    fun retry() = retry.retry()
}

data class HealthEventFormState(
    val saveFailed: Boolean = false,
    val loaded: Boolean = false,
    val isEdit: Boolean = false,
    val petId: String? = null,
    val kind: HealthEventKind = HealthEventKind.VISIT,
    val title: String = "",
    val date: LocalDate? = null,
    val endDate: LocalDate? = null,
    val notes: String = "",
    val photos: PhotosState = PhotosState(),
    val errors: List<HealthEventError> = emptyList(),
    val saving: Boolean = false,
    val dirty: Boolean = false,
    val loadFailed: Boolean = false,
    val notFound: Boolean = false,
    val deleteFailed: Boolean = false,
    val done: Boolean = false,
    val deletedId: String? = null,
)

/** Agregar o editar una visita, un síntoma, un celo… */
class HealthEventFormViewModel(
    private val eventId: String?,
    private val initialKind: HealthEventKind,
    private val observeSelectedPet: ObserveSelectedPet,
    private val getEvent: GetHealthEvent,
    private val getPhotos: GetPhotos,
    private val importPhotos: ImportPhotos,
    private val saveEvent: SaveHealthEvent,
    private val deleteEvent: DeleteHealthEvent,
    private val clock: AppClock,
) : ViewModel() {
    private val _state = MutableStateFlow(HealthEventFormState(kind = initialKind))
    val state: StateFlow<HealthEventFormState> = _state.asStateFlow()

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

    private suspend fun loadState(): HealthEventFormState {
        if (eventId == null) {
            return HealthEventFormState(loaded = true, petId = observeSelectedPet().first()?.id, kind = initialKind, date = clock.today())
        }
        val event = getEvent(eventId) ?: return HealthEventFormState(loaded = true, notFound = true)
        return HealthEventFormState(
            loaded = true,
            isEdit = true,
            petId = event.petId,
            kind = event.kind,
            title = event.title.orEmpty(),
            date = event.date,
            endDate = event.endDate,
            notes = event.notes.orEmpty(),
            photos = PhotosState(getPhotos(event.photoIds)),
        )
    }

    private fun edit(transform: (HealthEventFormState) -> HealthEventFormState) =
        _state.update { transform(it).copy(dirty = true, errors = emptyList()) }

    fun onKind(value: HealthEventKind) = edit { it.copy(kind = value) }
    fun onTitle(value: String) = edit { it.copy(title = value) }
    fun onDate(value: LocalDate) = edit { it.copy(date = value) }
    fun onEndDate(value: LocalDate?) = edit { it.copy(endDate = value) }
    fun onNotes(value: String) = edit { it.copy(notes = value) }
    fun removePhoto(photo: Photo) = edit { it.copy(photos = it.photos.copy(photos = it.photos.photos - photo)) }

    fun onPhotosPicked(result: ImagePickerResult) {
        viewModelScope.launch {
            importPhotos.into(_state.value.photos, result) { photos ->
                _state.update { it.copy(photos = photos, dirty = it.dirty || photos.photos != it.photos.photos) }
            }
        }
    }

    fun save() {
        val s = _state.value
        val petId = s.petId ?: return
        if (s.saving || s.photos.importing) return
        _state.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            val draft = HealthEventDraft(eventId, petId, s.kind, s.date, s.endDate, s.title.takeIf { s.kind.needsTitle }, s.notes, s.photos.photos.map { it.id })
            val result = attempt { saveEvent(draft) }.getOrElse {
                _state.update { it.copy(saving = false, saveFailed = true) }
                return@launch
            }
            _state.update {
                when (result) {
                    is SaveHealthEventResult.Saved -> it.copy(saving = false, done = true)
                    is SaveHealthEventResult.Invalid -> it.copy(saving = false, errors = result.errors)
                }
            }
        }
    }

    fun delete() {
        val id = eventId ?: return
        viewModelScope.launch {
            attempt { deleteEvent(id) }
                .onSuccess { _state.update { it.copy(done = true, deletedId = id, deleteFailed = false) } }
                .onFailure { _state.update { it.copy(deleteFailed = true) } }
        }
    }
}
