package com.bestid.core.domain.reminder

import com.bestid.core.domain.port.AppClock
import com.bestid.core.domain.port.AppearanceStore
import com.bestid.core.domain.port.LanguageChoice
import com.bestid.core.domain.port.CareTaskRepository
import com.bestid.core.domain.port.NotificationPermission
import com.bestid.core.domain.port.NotificationScheduler
import com.bestid.core.domain.port.MedicationRepository
import com.bestid.core.domain.port.PetRepository
import com.bestid.core.domain.port.ReminderSettingsStore
import com.bestid.core.domain.port.ScheduledNotificationRepository
import com.bestid.core.domain.port.VaccineRecordRepository
import com.bestid.core.domain.port.VaccineTypeRepository
import com.bestid.core.model.ScheduledNotification
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * Calcula los avisos deseados y aplica en el sistema solo la diferencia con lo programado
 * (sección 11). Con [force] reprograma todo (tras reiniciar el teléfono en Android).
 */
class SyncReminders(
    private val pets: PetRepository,
    private val records: VaccineRecordRepository,
    private val cares: CareTaskRepository,
    private val medications: MedicationRepository,
    private val types: VaccineTypeRepository,
    private val settings: ReminderSettingsStore,
    private val scheduled: ScheduledNotificationRepository,
    private val scheduler: NotificationScheduler,
    private val clock: AppClock,
    private val timeZone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) {
    private val mutex = Mutex()

    suspend operator fun invoke(force: Boolean = false) = mutex.withLock {
        val activePets = pets.observePets().first()
        val desired = ReminderEngine.plan(
            ReminderInput(
                pets = activePets,
                records = records.observeAll().first(),
                cares = cares.observeAll().first(),
                types = types.getAll().associateBy { it.id },
                reminderTime = settings.reminderTime.first(),
                now = clock.now(),
                timeZone = timeZone(),
                medications = medications.observeAll().first(),
                doses = medications.observeDoses().first(),
            ),
        ) + listOfNotNull(testReminder(activePets.firstOrNull()?.name))
        val current = scheduled.getAll()
        if (force) {
            scheduler.cancel(current.map { it.id })
            scheduled.clear()
        }
        val diff = ReminderDiff.between(desired, if (force) emptySet() else current.map { it.id }.toSet())
        if (diff.toCancel.isNotEmpty()) scheduler.cancel(diff.toCancel)
        if (diff.toSchedule.isNotEmpty()) scheduler.schedule(diff.toSchedule)
        scheduled.replace(
            added = diff.toSchedule.map { ScheduledNotification(it.id, it.refType.name, it.refId, it.fireAt) },
            removedIds = diff.toCancel,
        )
    }

    /** El aviso de prueba de Ajustes pasa por el mismo camino que los reales (y se reprograma al reiniciar). */
    private suspend fun testReminder(petName: String?): PlannedReminder? {
        val at = settings.testReminderAt.first()?.takeIf { it > clock.now() } ?: return null
        return PlannedReminder(
            id = "test:${at.toEpochMilliseconds()}",
            refType = ReminderRefType.VACCINE,
            refId = "",
            petId = "",
            petName = petName ?: TEST_PET_NAME,
            subject = ReminderSubject.Vaccine(null),
            kind = ReminderKind.SAME_DAY,
            dueDate = clock.today(),
            fireAt = at,
        )
    }

    private companion object {
        const val TEST_PET_NAME = "BestID"
    }
}

/**
 * Mantiene los avisos al día mientras la app está abierta: vuelve a sincronizar cuando cambian
 * mascotas, vacunas, cuidados, medicinas, la hora preferida o el idioma (y una vez al empezar, que cubre "al abrir la app").
 * La primera sincronización de cada arranque reprograma todo: si la base vino de un respaldo del
 * sistema (Android Auto Backup o restaurar el iPhone), la tabla de avisos programados dice que ya
 * existen, pero el sistema operativo del teléfono nuevo no los tiene (D35).
 */
class ReminderCoordinator(
    private val pets: PetRepository,
    private val records: VaccineRecordRepository,
    private val cares: CareTaskRepository,
    private val medications: MedicationRepository,
    private val settings: ReminderSettingsStore,
    private val appearance: AppearanceStore,
    private val sync: SyncReminders,
) {
    @OptIn(FlowPreview::class)
    suspend fun run() {
        // El texto de un aviso se escribe al programarlo: con otro idioma, todos se escriben de nuevo.
        var written: LanguageChoice? = null
        val treatments = combine(medications.observeAll(), medications.observeDoses(), ::Pair)
        val data = combine(pets.observePets(), records.observeAll(), cares.observeAll(), treatments) { _, _, _, _ -> }
        combine(data, settings.reminderTime, appearance.appearance) { _, _, look -> look.language }
            .debounce(DEBOUNCE)
            .collect { language ->
                sync(force = language != written)
                written = language
            }
    }

    private companion object {
        val DEBOUNCE = 500.milliseconds
    }
}

/**
 * La pantalla de permiso (O5) se muestra una sola vez, después del primer logro (guardar algo con
 * aviso) y solo si el sistema todavía no preguntó.
 */
class ShouldAskNotificationPermission(
    private val settings: ReminderSettingsStore,
    private val scheduler: NotificationScheduler,
) {
    suspend operator fun invoke(): Boolean =
        !settings.permissionPromptShown.first() && scheduler.permission() == NotificationPermission.NOT_DETERMINED
}

class MarkNotificationPromptShown(private val settings: ReminderSettingsStore) {
    suspend operator fun invoke() = settings.markPermissionPromptShown()
}

class ObserveNotificationPermission(private val scheduler: NotificationScheduler) {
    suspend operator fun invoke(): NotificationPermission = scheduler.permission()
}

/**
 * Herramienta de desarrollo (D26): programa un aviso de prueba dentro de [delay] para comprobar que
 * llega con la app cerrada y tras reiniciar. Se guarda y se sincroniza como los avisos reales.
 */
class ScheduleTestReminder(
    private val settings: ReminderSettingsStore,
    private val sync: SyncReminders,
    private val clock: AppClock,
) {
    suspend operator fun invoke(delay: Duration = 60.seconds) {
        settings.setTestReminderAt(clock.now() + delay)
        sync()
    }
}

/** Hora por defecto de los avisos (sección 11). */
val DEFAULT_REMINDER_TIME = LocalTime(9, 0)
