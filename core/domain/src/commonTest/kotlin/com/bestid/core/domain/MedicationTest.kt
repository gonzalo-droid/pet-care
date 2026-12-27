package com.bestid.core.domain

import com.bestid.core.domain.reminder.ReminderEngine
import com.bestid.core.domain.reminder.ReminderInput
import com.bestid.core.domain.reminder.ReminderRefType
import com.bestid.core.domain.schedule.MedicationSchedule
import com.bestid.core.domain.usecase.GiveDose
import com.bestid.core.domain.usecase.MedicationDraft
import com.bestid.core.domain.usecase.MedicationError
import com.bestid.core.domain.usecase.ObserveTreatment
import com.bestid.core.domain.usecase.PetDraft
import com.bestid.core.domain.usecase.SaveMedication
import com.bestid.core.domain.usecase.SaveMedicationResult
import com.bestid.core.domain.usecase.SavePet
import com.bestid.core.domain.usecase.SavePetResult
import com.bestid.core.domain.usecase.UndoDose
import com.bestid.core.model.Medication
import com.bestid.core.model.Species
import com.bestid.core.model.VaccineRecord
import com.bestid.core.model.RecordSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MedicationTest {
    private val clock = FakeClock(LocalDate(2026, 12, 3), LocalTime(7, 0))
    private val ids = SequentialIds()
    private val repo = FakeMedicationRepository()
    private val save = SaveMedication(repo, clock, ids)
    private val give = GiveDose(repo, clock)
    private val observe = ObserveTreatment(repo, clock)

    private val drops = MedicationDraft(
        petId = "lilith", name = "Gotas para el oído", dose = "3 gotas", everyHours = 12,
        startDate = LocalDate(2026, 12, 3), firstTime = LocalTime(8, 0), endDate = LocalDate(2026, 12, 12),
    )

    private suspend fun saved(draft: MedicationDraft = drops): Medication = (save(draft) as SaveMedicationResult.Saved).medication
    private suspend fun treatment(id: String) = assertNotNull(observe(id).first())

    @Test
    fun countsDosesAndDaysOfTheTreatment() = runTest {
        val id = saved().id
        clock.today = LocalDate(2026, 12, 7)
        clock.time = LocalTime(19, 30)
        (0..8).forEach { give(id, it) }

        val t = treatment(id)
        assertEquals(20, t.total)
        assertEquals(9, t.given.size)
        assertEquals(5 to 10, t.day to t.days)
        assertEquals(LocalDateTime(2026, 12, 7, 20, 0), t.next?.at)
        assertTrue(t.canGive)
    }

    @Test
    fun aSecondTapCannotMarkTheNextDose() = runTest {
        val id = saved().id
        clock.time = LocalTime(8, 5)
        assertEquals(0, treatment(id).next?.index)
        give(id, 0)

        val after = treatment(id)
        assertEquals(LocalDateTime(2026, 12, 3, 20, 0), after.next?.at)
        assertFalse(after.canGive)
    }

    @Test
    fun undoLeavesTheDosePending() = runTest {
        val id = saved().id
        clock.time = LocalTime(8, 5)
        give(id, 0)
        UndoDose(repo, clock)(id, 0)
        assertEquals(0, treatment(id).next?.index)
        assertTrue(treatment(id).given.isEmpty())
    }

    @Test
    fun aMissedDoseStaysUntilTheNextOneAndTheTreatmentEnds() = runTest {
        val id = saved().id
        clock.time = LocalTime(19, 59)
        assertEquals(0, treatment(id).next?.index)
        clock.time = LocalTime(20, 0)
        assertEquals(1, treatment(id).next?.index)
        clock.today = LocalDate(2026, 12, 13)
        clock.time = LocalTime(8, 0)
        assertNull(treatment(id).next)
    }

    @Test
    fun withoutEndDateThereIsNoTotal() = runTest {
        val t = treatment(saved(drops.copy(endDate = null)).id)
        assertNull(t.total)
        assertNull(t.days)
        assertEquals(LocalDateTime(2026, 12, 3, 8, 0), t.next?.at)
    }

    @Test
    fun dosesAreGroupedByDayFromTheRequestedOne() = runTest {
        val days = MedicationSchedule.byDay(saved(), LocalDate(2026, 12, 11), days = 7)
        assertEquals(listOf(LocalDate(2026, 12, 11), LocalDate(2026, 12, 12)), days.keys.toList())
        assertEquals(listOf(16, 17), days.getValue(LocalDate(2026, 12, 11)).map { it.index })
    }

    @Test
    fun askForWhatIsMissing() = runTest {
        val result = save(MedicationDraft(petId = "lilith", name = " "))
        assertEquals(
            listOf(MedicationError.NAME_REQUIRED, MedicationError.INTERVAL_REQUIRED, MedicationError.START_REQUIRED, MedicationError.TIME_REQUIRED),
            (result as SaveMedicationResult.Invalid).errors,
        )
        assertEquals(
            listOf(MedicationError.END_BEFORE_START),
            (save(drops.copy(endDate = LocalDate(2026, 12, 1))) as SaveMedicationResult.Invalid).errors,
        )
    }

    @Test
    fun remindsEachPendingDoseWithoutCrowdingOutVaccines() = runTest {
        val pet = (SavePet(FakePetRepository(), FakeSelectedPetStore(), FakeVetRepository(), clock, ids)(PetDraft(name = "Lilith", species = Species.CAT)) as SavePetResult.Saved).pet
        val medication = saved(drops.copy(petId = pet.id, everyHours = 6, endDate = null))
        val vaccine = VaccineRecord(
            id = "v", petId = pet.id, applicationDate = LocalDate(2025, 12, 21), nextDate = LocalDate(2027, 12, 21), nextDateConfirmed = true, nextDateLabel = null,
            typeIds = listOf("rabia"), typeIdsToConfirm = emptyList(), items = emptyList(), vetId = null, source = RecordSource.MANUAL, sourcePhotoIds = emptyList(),
            stickerPhotoId = null, extraction = null, createdAt = clock.now(), updatedAt = clock.now(), deletedAt = null,
        )
        clock.time = LocalTime(8, 5)
        give(medication.id, 1)
        val lima = TimeZone.of("America/Lima")
        val input = ReminderInput(
            pets = listOf(pet), records = listOf(vaccine), cares = emptyList(), types = emptyMap(), reminderTime = LocalTime(9, 0),
            now = clock.nowLocal().toInstant(lima), timeZone = lima, medications = listOf(medication), doses = repo.doses.value,
        )
        val plan = ReminderEngine.plan(input)
        val doses = plan.filter { it.refType == ReminderRefType.MEDICATION }
        assertEquals(ReminderInput.MAX_DOSES, doses.size)
        // La de las 14:00 ya se marcó: la siguiente es la de las 20:00.
        assertEquals(LocalDateTime(2026, 12, 3, 20, 0).toInstant(lima), doses.first().fireAt)
        assertEquals(4, plan.count { it.refType == ReminderRefType.VACCINE })
        assertTrue(ReminderEngine.plan(input.copy(medications = listOf(medication.copy(reminderEnabled = false)))).none { it.refType == ReminderRefType.MEDICATION })
    }
}
