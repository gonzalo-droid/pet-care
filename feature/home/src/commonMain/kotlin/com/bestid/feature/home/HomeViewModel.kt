package com.bestid.feature.home

import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bestid.core.domain.port.AppClock
import com.bestid.core.domain.port.NotificationPermission
import com.bestid.core.domain.reminder.ObserveNotificationPermission
import com.bestid.core.domain.schedule.CareSchedule
import com.bestid.core.domain.schedule.NextDueCalculator
import com.bestid.core.domain.schedule.Treatment
import com.bestid.core.domain.usecase.GiveDose
import com.bestid.core.domain.usecase.MarkCareDone
import com.bestid.core.domain.usecase.ObserveCareTasks
import com.bestid.core.domain.usecase.ObserveSelectedPet
import com.bestid.core.domain.usecase.ObserveTreatments
import com.bestid.core.domain.usecase.ObserveVaccineRecords
import com.bestid.core.domain.usecase.ObserveVaccineTypes
import com.bestid.core.domain.usecase.ObserveWeights
import com.bestid.core.model.CareTask
import com.bestid.core.model.Pet
import com.bestid.core.model.VaccineRecord
import com.bestid.core.model.VaccineType
import com.bestid.core.model.WeightEntry
import com.bestid.core.ui.Retry
import com.bestid.core.ui.attempt
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** Lo próximo en Inicio: una vacuna o un cuidado, el que venga antes. */
sealed interface Upcoming {
    val date: LocalDate
    val daysLeft: Int

    data class Vaccine(val record: VaccineRecord, override val date: LocalDate, override val daysLeft: Int) : Upcoming
    data class Care(val task: CareTask, override val date: LocalDate, override val daysLeft: Int) : Upcoming
}

data class HomeState(
    val loading: Boolean = true,
    /** No se pudieron leer los datos: se muestra el error con "Reintentar". */
    val failed: Boolean = false,
    val pet: Pet? = null,
    val vaccineCount: Int = 0,
    /** Vacunas y cuidados con fecha, por fecha: lo atrasado va primero. */
    val agenda: List<Upcoming> = emptyList(),
    /** Medicinas con una dosis que toca hoy (o quedó sin marcar de antes). */
    val doses: List<Treatment> = emptyList(),
    val today: LocalDate? = null,
    val lastRecord: VaccineRecord? = null,
    val lastWeight: WeightEntry? = null,
    val types: Map<String, VaccineType> = emptyMap(),
    /** Hay algo con aviso pero el sistema lo tiene bloqueado. */
    val remindersBlocked: Boolean = false,
    /** Hay avisos pero nunca se pidió el permiso (por ejemplo, tocó "Ahora no"): se ofrece activarlos. */
    val remindersNotAsked: Boolean = false,
)

/** Inicio (H1): mascota, lo próximo con días restantes, lo que sigue, última vacuna y último peso. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    observeSelectedPet: ObserveSelectedPet,
    observeRecords: ObserveVaccineRecords,
    observeTypes: ObserveVaccineTypes,
    observeCares: ObserveCareTasks,
    observeWeights: ObserveWeights,
    observeTreatments: ObserveTreatments,
    private val observePermission: ObserveNotificationPermission,
    private val markCareDone: MarkCareDone,
    private val giveDose: GiveDose,
    clock: AppClock,
) : ViewModel() {
    private val permission = MutableStateFlow<NotificationPermission?>(null)

    private val retryHomeState = Retry()

    val state: StateFlow<HomeState> = retryHomeState.wrap(HomeState(loading = false, failed = true)) {
        observeSelectedPet()
            .flatMapLatest { pet ->
                if (pet == null) {
                    flowOf(HomeState(loading = false))
                } else {
                    val health = combine(observeCares(pet.id), observeWeights(pet.id), observeTreatments(pet.id), ::Triple)
                    combine(observeRecords(pet.id), observeTypes(), health, permission) { records, types, (cares, weights, treatments), perm ->
                        val today = clock.today()
                        val vaccines = NextDueCalculator.agenda(records, today).map { Upcoming.Vaccine(it.record, it.date, it.daysLeft) }
                        val careDues = CareSchedule.agenda(cares, today).map { Upcoming.Care(it.task, it.date, it.daysLeft) }
                        val hasReminders = vaccines.any { it.record.nextDateConfirmed } || careDues.isNotEmpty() ||
                            treatments.any { it.next != null && it.medication.reminderEnabled }
                        HomeState(
                            loading = false,
                            pet = pet,
                            vaccineCount = records.size,
                            agenda = (vaccines + careDues).sortedBy { it.date },
                            doses = treatments.filter { treatment -> treatment.next?.let { it.at.date <= today } == true },
                            today = today,
                            lastRecord = records.firstOrNull(),
                            lastWeight = weights.lastOrNull(),
                            types = types.associateBy { it.id },
                            remindersBlocked = hasReminders && perm == NotificationPermission.DENIED,
                            remindersNotAsked = hasReminders && perm == NotificationPermission.NOT_DETERMINED,
                        )
                    }
                }
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeState())

    fun retry() = retryHomeState.retry()

    fun refreshPermission() {
        viewModelScope.launch { permission.value = observePermission() }
    }

    private val _actionFailed = MutableStateFlow(false)

    /** Falló marcar el cuidado como hecho: se muestra un aviso y el dato queda como estaba. */
    val actionFailed: StateFlow<Boolean> = _actionFailed.asStateFlow()

    private val _doneCare = MutableStateFlow<CareTask?>(null)

    /** Se marcó un cuidado como hecho hoy: la pantalla ofrece "Deshacer" con el cuidado como estaba. */
    val doneCare: StateFlow<CareTask?> = _doneCare.asStateFlow()

    fun markDone(careId: String) {
        viewModelScope.launch {
            val result = attempt { markCareDone(careId) }
            _actionFailed.value = result.isFailure
            _doneCare.value = result.getOrNull()
        }
    }

    fun doneShown() {
        _doneCare.value = null
    }

    private val _givenDose = MutableStateFlow<Pair<String, Int>?>(null)

    /** Se marcó una dosis (medicina y número): la pantalla ofrece "Deshacer". */
    val givenDose: StateFlow<Pair<String, Int>?> = _givenDose.asStateFlow()

    fun give(medicationId: String, dose: Int) {
        viewModelScope.launch {
            val result = attempt { giveDose(medicationId, dose) }
            _actionFailed.value = result.isFailure
            if (result.isSuccess) _givenDose.value = medicationId to dose
        }
    }

    fun givenShown() {
        _givenDose.value = null
    }
}
