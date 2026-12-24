package com.bestid.feature.pet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bestid.core.domain.port.AppClock
import com.bestid.core.domain.usecase.DeleteDocument
import com.bestid.core.domain.usecase.DocumentDraft
import com.bestid.core.domain.usecase.GetDocument
import com.bestid.core.domain.usecase.GetPhotos
import com.bestid.core.domain.usecase.ImportPhotos
import com.bestid.core.domain.usecase.ObserveDocuments
import com.bestid.core.domain.usecase.ObserveSelectedPet
import com.bestid.core.domain.usecase.SaveDocument
import com.bestid.core.domain.usecase.SaveDocumentResult
import com.bestid.core.model.DocumentKind
import com.bestid.core.model.Pet
import com.bestid.core.model.PetDocument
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
import kotlinx.datetime.daysUntil

/** Desde cuántos días antes se avisa en la app que un documento vence. */
private const val EXPIRY_NOTICE_DAYS = 30

/** El documento que vence antes, si ya venció o le falta poco. */
internal fun List<PetDocument>.expiringSoon(today: LocalDate): PetDocument? =
    filter { document -> document.expiresOn?.let { today.daysUntil(it) <= EXPIRY_NOTICE_DAYS } == true }.minByOrNull { it.expiresOn!! }

data class DocumentsState(
    val loading: Boolean = true,
    val failed: Boolean = false,
    val pet: Pet? = null,
    val documents: List<PetDocument> = emptyList(),
    val today: LocalDate? = null,
)

/** Documentos de la mascota seleccionada. */
@OptIn(ExperimentalCoroutinesApi::class)
class DocumentsViewModel(observeSelectedPet: ObserveSelectedPet, observeDocuments: ObserveDocuments, clock: AppClock) : ViewModel() {
    private val retry = Retry()
    val state: StateFlow<DocumentsState> = retry.wrap(DocumentsState(loading = false, failed = true)) {
        observeSelectedPet().flatMapLatest { pet ->
            if (pet == null) flowOf(DocumentsState(loading = false)) else observeDocuments(pet.id).map { DocumentsState(false, false, pet, it, clock.today()) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DocumentsState())

    fun retry() = retry.retry()
}

data class DocumentFormState(
    val loaded: Boolean = false,
    val loadFailed: Boolean = false,
    val saveFailed: Boolean = false,
    val notFound: Boolean = false,
    val petId: String? = null,
    val isEdit: Boolean = false,
    val kind: DocumentKind = DocumentKind.TRAVEL,
    val title: String = "",
    val expiresOn: LocalDate? = null,
    val notes: String = "",
    val photos: PhotosState = PhotosState(),
    val titleMissing: Boolean = false,
    val saving: Boolean = false,
    val dirty: Boolean = false,
    val deleteFailed: Boolean = false,
    val done: Boolean = false,
    val deletedId: String? = null,
)

/** Agregar o editar un documento con sus fotos. */
class DocumentFormViewModel(
    private val documentId: String?,
    private val initialKind: DocumentKind,
    private val observeSelectedPet: ObserveSelectedPet,
    private val getDocument: GetDocument,
    private val getPhotos: GetPhotos,
    private val importPhotos: ImportPhotos,
    private val saveDocument: SaveDocument,
    private val deleteDocument: DeleteDocument,
) : ViewModel() {
    private val _state = MutableStateFlow(DocumentFormState(kind = initialKind))
    val state: StateFlow<DocumentFormState> = _state.asStateFlow()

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

    private suspend fun loadState(): DocumentFormState {
        if (documentId == null) return DocumentFormState(loaded = true, petId = observeSelectedPet().first()?.id, kind = initialKind)
        val document = getDocument(documentId) ?: return DocumentFormState(loaded = true, notFound = true)
        return DocumentFormState(
            loaded = true,
            petId = document.petId,
            isEdit = true,
            kind = document.kind,
            title = document.title.orEmpty(),
            expiresOn = document.expiresOn,
            notes = document.notes.orEmpty(),
            photos = PhotosState(getPhotos(document.photoIds)),
        )
    }

    private fun edit(transform: (DocumentFormState) -> DocumentFormState) = _state.update { transform(it).copy(dirty = true) }

    fun onKind(value: DocumentKind) = edit { it.copy(kind = value, titleMissing = false) }
    fun onTitle(value: String) = edit { it.copy(title = value, titleMissing = false) }
    fun onExpires(value: LocalDate?) = edit { it.copy(expiresOn = value) }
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
            val draft = DocumentDraft(documentId, petId, s.kind, s.title, s.expiresOn, s.notes, s.photos.photos.map { it.id })
            val result = attempt { saveDocument(draft) }.getOrElse {
                _state.update { it.copy(saving = false, saveFailed = true) }
                return@launch
            }
            _state.update {
                when (result) {
                    is SaveDocumentResult.Saved -> it.copy(saving = false, done = true)
                    SaveDocumentResult.TitleRequired -> it.copy(saving = false, titleMissing = true)
                }
            }
        }
    }

    fun delete() {
        val id = documentId ?: return
        viewModelScope.launch {
            attempt { deleteDocument(id) }
                .onSuccess { _state.update { it.copy(done = true, deletedId = id, deleteFailed = false) } }
                .onFailure { _state.update { it.copy(deleteFailed = true) } }
        }
    }
}
