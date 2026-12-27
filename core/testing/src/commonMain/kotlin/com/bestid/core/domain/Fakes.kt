package com.bestid.core.domain

import com.bestid.core.domain.port.Account
import com.bestid.core.domain.port.Accounts
import com.bestid.core.domain.port.AppClock
import com.bestid.core.domain.port.Appearance
import com.bestid.core.domain.port.AppearanceStore
import com.bestid.core.domain.port.IdentitySource
import com.bestid.core.domain.port.IdentityToken
import com.bestid.core.domain.port.SignInProvider
import com.bestid.core.domain.port.IdGenerator
import com.bestid.core.domain.port.HealthEventRepository
import com.bestid.core.domain.port.MedicationRepository
import com.bestid.core.domain.port.PetDocumentRepository
import com.bestid.core.domain.port.PetRepository
import com.bestid.core.domain.port.SelectedPetStore
import com.bestid.core.domain.port.VaccineRecordRepository
import com.bestid.core.domain.port.VaccineTypeRepository
import com.bestid.core.domain.port.VetRepository
import com.bestid.core.model.DoseLog
import com.bestid.core.model.HealthEvent
import com.bestid.core.model.Medication
import com.bestid.core.model.Pet
import com.bestid.core.model.PetDocument
import com.bestid.core.model.VaccineRecord
import com.bestid.core.model.VaccineType
import com.bestid.core.model.Vet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.toInstant
import kotlinx.datetime.TimeZone
import kotlin.time.Instant

class FakeClock(var today: LocalDate = LocalDate(2026, 11, 13), var time: LocalTime = LocalTime(0, 0)) : AppClock {
    override fun now(): Instant = nowLocal().toInstant(TimeZone.UTC)
    override fun today(): LocalDate = today
    override fun nowLocal() = LocalDateTime(today, time)
}

class SequentialIds : IdGenerator {
    private var next = 1
    override fun newId(): String = "id-${next++}"
}

class FakePetRepository : PetRepository {
    val all = MutableStateFlow<List<Pet>>(emptyList())
    override fun observePets(): Flow<List<Pet>> = all.map { list -> list.filter { it.deletedAt == null } }
    override fun observePet(id: String): Flow<Pet?> = all.map { list -> list.firstOrNull { it.id == id && it.deletedAt == null } }
    override suspend fun get(id: String): Pet? = all.value.firstOrNull { it.id == id }
    override suspend fun getAllIncludingDeleted(): List<Pet> = all.value
    override suspend fun upsert(pet: Pet) {
        all.value = all.value.filterNot { it.id == pet.id } + pet
    }
}

class FakeRecordRepository : VaccineRecordRepository {
    val all = MutableStateFlow<List<VaccineRecord>>(emptyList())
    override fun observeAll(): Flow<List<VaccineRecord>> = all.map { list -> list.filter { it.deletedAt == null } }
    override fun observeForPet(petId: String): Flow<List<VaccineRecord>> =
        all.map { list -> list.filter { it.petId == petId && it.deletedAt == null }.sortedByDescending { it.applicationDate } }
    override fun observe(id: String): Flow<VaccineRecord?> = all.map { list -> list.firstOrNull { it.id == id && it.deletedAt == null } }
    override suspend fun get(id: String): VaccineRecord? = all.value.firstOrNull { it.id == id }
    override suspend fun getAllIncludingDeleted(): List<VaccineRecord> = all.value
    override suspend fun upsert(record: VaccineRecord) {
        all.value = all.value.filterNot { it.id == record.id } + record
    }
}

class FakeTypeRepository(seed: List<VaccineType> = emptyList()) : VaccineTypeRepository {
    val all = MutableStateFlow(seed)
    override fun observeAll(): Flow<List<VaccineType>> = all
    override suspend fun getAll(): List<VaccineType> = all.value
    override suspend fun insert(type: VaccineType) {
        all.value = all.value + type
    }
}

class FakeVetRepository : VetRepository {
    val all = MutableStateFlow<List<Vet>>(emptyList())
    override fun observeAll(): Flow<List<Vet>> = all
    override suspend fun get(id: String): Vet? = all.value.firstOrNull { it.id == id }
    override suspend fun upsert(vet: Vet) {
        all.value = all.value.filterNot { it.id == vet.id } + vet
    }
}

class FakeSelectedPetStore : SelectedPetStore {
    val value = MutableStateFlow<String?>(null)
    override val selectedPetId: Flow<String?> = value
    override suspend fun select(petId: String?) {
        value.value = petId
    }
}

class FakeCareRepository : com.bestid.core.domain.port.CareTaskRepository {
    val all = MutableStateFlow<List<com.bestid.core.model.CareTask>>(emptyList())
    override fun observeForPet(petId: String) = all.map { l -> l.filter { it.petId == petId && it.deletedAt == null } }
    override fun observeAll() = all.map { l -> l.filter { it.deletedAt == null } }
    override fun observe(id: String) = all.map { l -> l.firstOrNull { it.id == id && it.deletedAt == null } }
    override suspend fun get(id: String) = all.value.firstOrNull { it.id == id }
    override suspend fun upsert(task: com.bestid.core.model.CareTask) {
        all.value = all.value.filterNot { it.id == task.id } + task
    }
}

class FakeMedicationRepository : MedicationRepository {
    val all = MutableStateFlow<List<Medication>>(emptyList())
    val doses = MutableStateFlow<List<DoseLog>>(emptyList())
    override fun observeForPet(petId: String) = all.map { l -> l.filter { it.petId == petId && it.deletedAt == null } }
    override fun observeAll() = all.map { l -> l.filter { it.deletedAt == null } }
    override fun observe(id: String) = all.map { l -> l.firstOrNull { it.id == id && it.deletedAt == null } }
    override suspend fun get(id: String) = all.value.firstOrNull { it.id == id }
    override suspend fun upsert(medication: Medication) {
        all.value = all.value.filterNot { it.id == medication.id } + medication
    }
    override fun observeDoses() = doses.map { l -> l.filter { it.deletedAt == null } }
    override suspend fun upsertDose(dose: DoseLog) {
        doses.value = doses.value.filterNot { it.id == dose.id } + dose
    }
}

class FakeHealthEventRepository : HealthEventRepository {
    val all = MutableStateFlow<List<HealthEvent>>(emptyList())
    override fun observeForPet(petId: String) = all.map { l -> l.filter { it.petId == petId && it.deletedAt == null }.sortedByDescending { it.date } }
    override suspend fun get(id: String) = all.value.firstOrNull { it.id == id }
    override suspend fun getAllIncludingDeleted() = all.value
    override suspend fun upsert(event: HealthEvent) {
        all.value = all.value.filterNot { it.id == event.id } + event
    }
}

class FakePetDocumentRepository : PetDocumentRepository {
    val all = MutableStateFlow<List<PetDocument>>(emptyList())
    override fun observeForPet(petId: String) = all.map { l -> l.filter { it.petId == petId && it.deletedAt == null } }
    override suspend fun get(id: String) = all.value.firstOrNull { it.id == id }
    override suspend fun getAllIncludingDeleted() = all.value
    override suspend fun upsert(document: PetDocument) {
        all.value = all.value.filterNot { it.id == document.id } + document
    }
}

class FakeWeightRepository : com.bestid.core.domain.port.WeightRepository {
    val all = MutableStateFlow<List<com.bestid.core.model.WeightEntry>>(emptyList())
    override fun observeForPet(petId: String) = all.map { l -> l.filter { it.petId == petId && it.deletedAt == null }.sortedBy { it.date } }
    override suspend fun get(id: String) = all.value.firstOrNull { it.id == id }
    override suspend fun upsert(entry: com.bestid.core.model.WeightEntry) {
        all.value = all.value.filterNot { it.id == entry.id } + entry
    }
}

class FakeSettingsStore : com.bestid.core.domain.port.ReminderSettingsStore {
    val time = MutableStateFlow(kotlinx.datetime.LocalTime(9, 0))
    val shown = MutableStateFlow(false)
    override val reminderTime: Flow<kotlinx.datetime.LocalTime> = time
    override val permissionPromptShown: Flow<Boolean> = shown
    override suspend fun setReminderTime(time: kotlinx.datetime.LocalTime) { this.time.value = time }
    override suspend fun markPermissionPromptShown() { shown.value = true }
    val test = MutableStateFlow<kotlin.time.Instant?>(null)
    override val testReminderAt: Flow<kotlin.time.Instant?> = test
    override suspend fun setTestReminderAt(at: kotlin.time.Instant?) { test.value = at }
}

class FakeAppearanceStore(initial: Appearance = Appearance()) : AppearanceStore {
    override val appearance = MutableStateFlow(initial)
    override suspend fun set(appearance: Appearance) { this.appearance.value = appearance }
}

class FakeScheduledRepository : com.bestid.core.domain.port.ScheduledNotificationRepository {
    val all = MutableStateFlow<List<com.bestid.core.model.ScheduledNotification>>(emptyList())
    override suspend fun getAll() = all.value
    override suspend fun replace(added: List<com.bestid.core.model.ScheduledNotification>, removedIds: List<String>) {
        all.value = all.value.filterNot { it.id in removedIds } + added
    }
    override suspend fun clear() { all.value = emptyList() }
}

class FakeScheduler(var permission: com.bestid.core.domain.port.NotificationPermission = com.bestid.core.domain.port.NotificationPermission.NOT_DETERMINED) :
    com.bestid.core.domain.port.NotificationScheduler {
    val scheduled = mutableMapOf<String, com.bestid.core.domain.reminder.PlannedReminder>()
    val scheduleCalls = mutableListOf<List<String>>()
    val cancelCalls = mutableListOf<List<String>>()
    override suspend fun permission() = permission
    override suspend fun schedule(reminders: List<com.bestid.core.domain.reminder.PlannedReminder>) {
        scheduleCalls += reminders.map { it.id }
        reminders.forEach { scheduled[it.id] = it }
    }
    override suspend fun cancel(ids: List<String>) {
        cancelCalls += ids
        ids.forEach { scheduled.remove(it) }
    }
}

/** "Procesa" devolviendo los mismos bytes; los que empiezan con 0 no son imagen. */
class FakeImageProcessor : com.bestid.core.domain.port.ImageProcessor {
    override suspend fun process(original: ByteArray) =
        if (original.isEmpty() || original[0] == 0.toByte()) null
        else com.bestid.core.domain.port.ProcessedImage(original, width = 2000, height = 1500)
}

class FakePhotoFileStore : com.bestid.core.domain.port.PhotoFileStore {
    val files = mutableMapOf<String, ByteArray>()
    override suspend fun write(relativePath: String, bytes: ByteArray) {
        files[relativePath] = bytes
    }
    override suspend fun delete(relativePath: String) {
        files.remove(relativePath)
    }
    override suspend fun list(): List<String> = files.keys.toList()
    override fun absolutePath(relativePath: String) = "/app/$relativePath"
}

class FakePhotoRepository : com.bestid.core.domain.port.PhotoRepository {
    val all = MutableStateFlow<List<com.bestid.core.model.Photo>>(emptyList())
    override suspend fun insert(photo: com.bestid.core.model.Photo) {
        all.value = all.value + photo
    }
    override suspend fun get(ids: List<String>) = all.value.filter { it.id in ids }
    override suspend fun getAll() = all.value
    override suspend fun delete(ids: List<String>) {
        all.value = all.value.filterNot { it.id in ids }
    }
}

/** Respaldo sobre los repositorios falsos, como haría Room. */
class FakeBackupStore(
    private val pets: FakePetRepository,
    private val vets: FakeVetRepository,
    private val types: FakeTypeRepository,
    private val records: FakeRecordRepository,
    private val cares: FakeCareRepository,
    private val weights: FakeWeightRepository,
    private val photos: FakePhotoRepository,
) : com.bestid.core.domain.port.BackupStore {
    override suspend fun snapshot() = com.bestid.core.domain.backup.BackupData(
        pets.all.value, vets.all.value, types.all.value.filter { it.isCustom }, records.all.value,
        cares.all.value, weights.all.value, photos.all.value,
    )
    override suspend fun apply(changes: com.bestid.core.domain.backup.BackupData) {
        changes.pets.forEach { pets.upsert(it) }
        changes.vets.forEach { vets.upsert(it) }
        changes.vaccineTypes.forEach { types.insert(it) }
        changes.records.forEach { records.upsert(it) }
        changes.cares.forEach { cares.upsert(it) }
        changes.weights.forEach { weights.upsert(it) }
        changes.photos.forEach { photos.insert(it) }
    }
    override suspend fun clearAll() {
        pets.all.value = emptyList(); vets.all.value = emptyList(); records.all.value = emptyList()
        cares.all.value = emptyList(); weights.all.value = emptyList(); photos.all.value = emptyList()
        types.all.value = types.all.value.filterNot { it.isCustom }
    }
}

/** "Zip" en memoria: cada ruta guarda el manifiesto, los datos y los bytes de las fotos. */
class FakeBackupArchive(private val files: FakePhotoFileStore) : com.bestid.core.domain.port.BackupArchive {
    class Zip(val manifest: com.bestid.core.domain.backup.BackupManifest, val data: com.bestid.core.domain.backup.BackupData, val photos: Map<String, ByteArray>)
    val zips = mutableMapOf<String, Zip>()
    override suspend fun write(target: String, manifest: com.bestid.core.domain.backup.BackupManifest, data: com.bestid.core.domain.backup.BackupData) {
        zips[target] = Zip(manifest, data, data.photos.mapNotNull { p -> files.files[p.path]?.let { p.path to it } }.toMap())
    }
    override suspend fun read(source: String) =
        zips[source]?.let { com.bestid.core.domain.port.ArchiveContent.Read(it.manifest, it.data) } ?: com.bestid.core.domain.port.ArchiveContent.Invalid
    override suspend fun readPhoto(source: String, relativePath: String) = zips[source]?.photos?.get(relativePath)
}

class FakeTempFiles : com.bestid.core.domain.port.TempFileStore {
    override fun path(fileName: String) = "/tmp/$fileName"
    override suspend fun delete(path: String) = Unit
}

class FakeBackupSettings : com.bestid.core.domain.port.BackupSettingsStore {
    val last = MutableStateFlow<kotlin.time.Instant?>(null)
    override val lastExportAt: Flow<kotlin.time.Instant?> = last
    override suspend fun setLastExportAt(at: kotlin.time.Instant) { last.value = at }
}

/** Cuenta en memoria. Con [failure], entrar y eliminar fallan con ese error. */
class FakeAccounts(initial: Account? = null) : Accounts {
    var failure: Exception? = null
    override val account = MutableStateFlow(initial)
    override suspend fun signIn(identity: IdentityToken) {
        failure?.let { throw it }
        account.value = Account("uid-1", identity.provider, "Carla Mendoza", "carla@ejemplo.com")
    }
    override suspend fun signOut() { account.value = null }
    override suspend fun delete(identity: IdentityToken) {
        failure?.let { throw it }
        account.value = null
    }
}

/** Hojas de Apple y Google. [accepts] = false es cerrar la hoja sin entrar. */
class FakeIdentitySource(override val providers: List<SignInProvider> = SignInProvider.entries) : IdentitySource {
    var accepts = true
    override suspend fun ask(provider: SignInProvider) = if (accepts) IdentityToken(provider, "token") else null
}
