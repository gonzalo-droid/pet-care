package com.bestid.feature.cartilla

import com.bestid.core.ui.displayName
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bestid.core.domain.port.AppClock
import com.bestid.core.domain.schedule.NextDue
import com.bestid.core.domain.schedule.NextDueCalculator
import com.bestid.core.domain.usecase.DeleteVaccineRecord
import com.bestid.core.domain.usecase.GetPhotos
import com.bestid.core.domain.usecase.GetVet
import com.bestid.core.domain.usecase.ObserveCareTasks
import com.bestid.core.domain.usecase.ObserveHealthEvents
import com.bestid.core.domain.usecase.ObservePet
import com.bestid.core.domain.usecase.ObserveSelectedPet
import com.bestid.core.domain.usecase.ObserveVaccineRecord
import com.bestid.core.domain.usecase.ObserveVaccineRecords
import com.bestid.core.domain.usecase.ObserveVaccineTypes
import com.bestid.core.model.CareTask
import com.bestid.core.model.HealthEvent
import com.bestid.core.model.HealthEventKind
import com.bestid.core.model.Pet
import com.bestid.core.model.Photo
import com.bestid.core.model.VaccineRecord
import com.bestid.core.model.VaccineType
import com.bestid.core.model.Vet
import com.bestid.core.ui.Retry
import com.bestid.core.ui.attempt
import com.bestid.core.ui.label
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** Etiqueta de cada tipo de un registro, con el catálogo cargado. */
@Composable
internal fun List<String>.labels(types: Map<String, VaccineType>): List<String> =
    mapNotNull { id -> types[id]?.displayName() }

data class CartillaState(
    val loading: Boolean = true,
    /** No se pudieron leer los datos: se muestra el error con "Reintentar". */
    val failed: Boolean = false,
    val pet: Pet? = null,
    val records: List<VaccineRecord> = emptyList(),
    val types: Map<String, VaccineType> = emptyMap(),
    val nextDue: NextDue? = null,
    /** Registros con la fecha próxima o algún tipo sin confirmar (igual que Inicio). */
    val toConfirm: Int = 0,
    /**
     * Cuidados y visitas, para las especies sin vacunas en el catálogo y sin ninguna registrada.
     * `null` = se muestra el álbum de vacunas.
     */
    val care: CareAlbum? = null,
    val today: LocalDate? = null,
)

/** El álbum de quien no lleva vacunas: lo que viene y lo ya hecho, del más reciente al más antiguo. */
data class CareAlbum(val next: CareTask?, val done: List<Done>) {
    sealed interface Done {
        val date: LocalDate

        data class Care(val task: CareTask, override val date: LocalDate) : Done
        data class Visit(val event: HealthEvent) : Done {
            override val date: LocalDate get() = event.date
        }
    }

    companion object {
        fun of(cares: List<CareTask>, events: List<HealthEvent>) = CareAlbum(
            next = cares.filter { it.nextDate != null }.minByOrNull { it.nextDate!! },
            done = (cares.mapNotNull { task -> task.lastDate?.let { Done.Care(task, it) } } +
                events.filter { it.kind == HealthEventKind.VISIT }.map { Done.Visit(it) }).sortedByDescending { it.date },
        )
    }
}

/** Cartilla (C1): registros de la mascota seleccionada, del más reciente al más antiguo. */
@OptIn(ExperimentalCoroutinesApi::class)
class CartillaViewModel(
    observeSelectedPet: ObserveSelectedPet,
    observeRecords: ObserveVaccineRecords,
    observeTypes: ObserveVaccineTypes,
    observeCares: ObserveCareTasks,
    observeEvents: ObserveHealthEvents,
    clock: AppClock,
) : ViewModel() {
    private val retryCartillaState = Retry()

    val state: StateFlow<CartillaState> = retryCartillaState.wrap(CartillaState(loading = false, failed = true)) {
        observeSelectedPet()
            .flatMapLatest { pet ->
                if (pet == null) {
                    flowOf(CartillaState(loading = false))
                } else {
                    combine(observeRecords(pet.id), observeTypes(), observeCares(pet.id), observeEvents(pet.id)) { records, types, cares, events ->
                        val hasCatalog = types.any { pet.species in it.species }
                        CartillaState(
                            loading = false,
                            pet = pet,
                            records = records,
                            types = types.associateBy { it.id },
                            nextDue = NextDueCalculator.nextDue(records, clock.today()),
                            toConfirm = records.count { (it.nextDate != null && !it.nextDateConfirmed) || it.typeIdsToConfirm.isNotEmpty() },
                            care = if (hasCatalog || records.isNotEmpty()) null else CareAlbum.of(cares, events),
                            today = clock.today(),
                        )
                    }
                }
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CartillaState())

    fun retry() = retryCartillaState.retry()
}

data class DetailState(
    val loading: Boolean = true,
    /** No se pudieron leer los datos: se muestra el error con "Reintentar". */
    val failed: Boolean = false,
    val record: VaccineRecord? = null,
    val pet: Pet? = null,
    val vet: Vet? = null,
    val types: Map<String, VaccineType> = emptyMap(),
    val daysLeft: Int? = null,
    val pages: List<Photo> = emptyList(),
    val stickerPhoto: Photo? = null,
    /** Se eliminó: la pantalla se cierra y ofrece "Deshacer". */
    val deletedId: String? = null,
)

/** Detalle de vacuna (C2). */
@OptIn(ExperimentalCoroutinesApi::class)
class VaccineDetailViewModel(
    private val recordId: String,
    observeRecord: ObserveVaccineRecord,
    observePet: ObservePet,
    observeTypes: ObserveVaccineTypes,
    getVet: GetVet,
    clock: AppClock,
    private val deleteRecord: DeleteVaccineRecord,
    getPhotos: GetPhotos,
) : ViewModel() {
    private val deleted = MutableStateFlow<String?>(null)
    private val _deleteFailed = MutableStateFlow(false)

    /** No se pudo eliminar: la vacuna sigue y se muestra el aviso. */
    val deleteFailed: StateFlow<Boolean> = _deleteFailed.asStateFlow()

    private val retryDetailState = Retry()

    val state: StateFlow<DetailState> = retryDetailState.wrap(DetailState(loading = false, failed = true)) {
        combine(
            observeRecord(recordId).flatMapLatest { record ->
                if (record == null) {
                    flowOf(DetailParts(null, null, null, emptyList()))
                } else {
                    combine(
                        observePet(record.petId),
                        flow { emit(record.vetId?.let { getVet(it) }) },
                        flow { emit(getPhotos(record.sourcePhotoIds + listOfNotNull(record.stickerPhotoId))) },
                    ) { pet, vet, photos -> DetailParts(record, pet, vet, photos) }
                }
            },
            observeTypes(),
            deleted,
        ) { (record, pet, vet, photos), types, deletedId ->
            DetailState(
                loading = false,
                record = record,
                pet = pet,
                vet = vet,
                pages = photos.filter { it.id != record?.stickerPhotoId },
                stickerPhoto = photos.firstOrNull { it.id == record?.stickerPhotoId },
                types = types.associateBy { it.id },
                daysLeft = record?.nextDate?.let { clock.today().daysUntilDate(it) },
                deletedId = deletedId,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailState())

    fun retry() = retryDetailState.retry()

    fun delete() {
        viewModelScope.launch {
            attempt { deleteRecord(recordId) }
                .onSuccess {
                    _deleteFailed.value = false
                    deleted.update { recordId }
                }
                .onFailure { _deleteFailed.value = true }
        }
    }
}

private data class DetailParts(val record: VaccineRecord?, val pet: Pet?, val vet: Vet?, val photos: List<Photo>)

private fun kotlinx.datetime.LocalDate.daysUntilDate(other: kotlinx.datetime.LocalDate): Int =
    (other.toEpochDays() - toEpochDays()).toInt()
