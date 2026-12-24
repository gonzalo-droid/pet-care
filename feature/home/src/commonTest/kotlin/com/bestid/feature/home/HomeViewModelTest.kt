package com.bestid.feature.home

import com.bestid.core.domain.FakeMedicationRepository
import com.bestid.core.domain.usecase.MedicationDraft
import com.bestid.core.domain.usecase.SaveMedication
import com.bestid.core.domain.usecase.GiveDose
import com.bestid.core.domain.usecase.ObserveTreatments
import kotlinx.datetime.LocalTime
import app.cash.turbine.test
import com.bestid.core.domain.FakeCareRepository
import com.bestid.core.domain.FakeClock
import com.bestid.core.domain.FakePetRepository
import com.bestid.core.domain.FakeRecordRepository
import com.bestid.core.domain.FakeScheduler
import com.bestid.core.domain.FakeSelectedPetStore
import com.bestid.core.domain.FakeTypeRepository
import com.bestid.core.domain.FakeVetRepository
import com.bestid.core.domain.FakeWeightRepository
import com.bestid.core.domain.SequentialIds
import com.bestid.core.domain.catalog.VaccineCatalog
import com.bestid.core.domain.reminder.ObserveNotificationPermission
import com.bestid.core.domain.usecase.CareDraft
import com.bestid.core.domain.usecase.MarkCareDone
import com.bestid.core.domain.usecase.ObserveCareTasks
import com.bestid.core.domain.usecase.ObserveSelectedPet
import com.bestid.core.domain.usecase.ObserveVaccineRecords
import com.bestid.core.domain.usecase.ObserveVaccineTypes
import com.bestid.core.domain.usecase.ObserveWeights
import com.bestid.core.domain.usecase.PetDraft
import com.bestid.core.domain.usecase.SaveCareTask
import com.bestid.core.domain.usecase.SavePet
import com.bestid.core.domain.usecase.SavePetResult
import com.bestid.core.domain.usecase.SaveVaccineRecord
import com.bestid.core.domain.usecase.VaccineDraft
import com.bestid.core.domain.port.NotificationPermission
import com.bestid.core.model.CareKind
import com.bestid.core.model.IntervalUnit
import com.bestid.core.model.Species
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** TST-05: Inicio (H1) con los casos de uso reales sobre fakes. Hoy es 13/11/2026 (FakeClock). */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val clock = FakeClock()
    private val ids = SequentialIds()
    private val pets = FakePetRepository()
    private val store = FakeSelectedPetStore()
    private val records = FakeRecordRepository()
    private val types = FakeTypeRepository(VaccineCatalog.seed)
    private val cares = FakeCareRepository()
    private val medications = FakeMedicationRepository()
    private val scheduler = FakeScheduler()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = HomeViewModel(
        observeSelectedPet = ObserveSelectedPet(pets, store),
        observeRecords = ObserveVaccineRecords(records),
        observeTypes = ObserveVaccineTypes(types),
        observeCares = ObserveCareTasks(cares),
        observeWeights = ObserveWeights(FakeWeightRepository()),
        observeTreatments = ObserveTreatments(medications, clock),
        observePermission = ObserveNotificationPermission(scheduler),
        markCareDone = MarkCareDone(cares, clock),
        giveDose = GiveDose(medications, clock),
        clock = clock,
    )

    private suspend fun addCatWithVaccineDue(next: LocalDate) {
        val pet = (SavePet(pets, store, FakeVetRepository(), clock, ids)(PetDraft(name = "Lilith", species = Species.CAT)) as SavePetResult.Saved).pet
        SaveVaccineRecord(records, types, FakeVetRepository(), clock, ids)(
            VaccineDraft(
                petId = pet.id,
                petSpecies = Species.CAT,
                applicationDate = LocalDate(2025, 11, 23),
                nextDate = next,
                typeIds = setOf(VaccineCatalog.suggestedFor(types.all.value, Species.CAT).first().id),
            ),
        )
    }

    @Test
    fun withoutPetsThereIsNothingToShow() = runTest {
        viewModel().state.test {
            val state = expectMostRecentItem()
            assertFalse(state.loading)
            assertNull(state.pet)
        }
    }

    @Test
    fun nextVaccineShowsTheDaysLeft() = runTest {
        addCatWithVaccineDue(LocalDate(2026, 11, 23))
        viewModel().state.test {
            val state = expectMostRecentItem()
            assertEquals(1, state.vaccineCount)
            assertEquals(10, assertIs<Upcoming.Vaccine>(state.agenda.single()).daysLeft)
        }
    }

    @Test
    fun anOverdueCareGoesFirstUntilItIsMarkedDone() = runTest {
        addCatWithVaccineDue(LocalDate(2026, 11, 23))
        SaveCareTask(cares, clock, ids)(
            CareDraft(
                petId = pets.all.value.single().id,
                kind = CareKind.DEWORM_INTERNAL,
                title = null,
                lastDate = LocalDate(2026, 8, 9),
                intervalValue = 3,
                intervalUnit = IntervalUnit.MONTH,
                reminderEnabled = true,
            ),
        )
        val vm = viewModel()
        vm.state.test {
            val overdue = assertIs<Upcoming.Care>(expectMostRecentItem().agenda.first())
            assertEquals(-4, overdue.daysLeft)
            vm.markDone(overdue.task.id)
            assertIs<Upcoming.Vaccine>(expectMostRecentItem().agenda.first())
            assertEquals(overdue.task, vm.doneCare.value)
        }
    }

    @Test
    fun todaysDoseShowsUntilItIsGiven() = runTest {
        addCatWithVaccineDue(LocalDate(2026, 11, 23))
        SaveMedication(medications, clock, ids)(
            MedicationDraft(
                petId = pets.all.value.single().id,
                name = "Gotas",
                dose = "3 gotas",
                everyHours = 24,
                startDate = clock.today(),
                firstTime = LocalTime(0, 0),
                endDate = null,
                reminderEnabled = true,
            ),
        )
        val vm = viewModel()
        vm.state.test {
            val treatment = expectMostRecentItem().doses.single()
            vm.give(treatment.medication.id, treatment.next!!.index)
            assertTrue(expectMostRecentItem().doses.isEmpty())
            assertEquals(treatment.medication.id to 0, vm.givenDose.value)
        }
    }

    @Test
    fun blockedNotificationsAreFlaggedWhenSomethingHasAReminder() = runTest {
        addCatWithVaccineDue(LocalDate(2026, 11, 23))
        scheduler.permission = NotificationPermission.DENIED
        val vm = viewModel()
        vm.state.test {
            vm.refreshPermission()
            assertTrue(expectMostRecentItem().remindersBlocked)
        }
    }
}
