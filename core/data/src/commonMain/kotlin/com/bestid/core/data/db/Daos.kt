package com.bestid.core.data.db

import androidx.room.Dao
import androidx.room.Transaction
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PetDao {
    @Query("SELECT * FROM pets WHERE deletedAt IS NULL ORDER BY createdAt")
    fun observeActive(): Flow<List<PetEntity>>

    @Query("SELECT * FROM pets WHERE id = :id AND deletedAt IS NULL")
    fun observe(id: String): Flow<PetEntity?>

    @Query("SELECT * FROM pets WHERE id = :id")
    suspend fun get(id: String): PetEntity?

    @Query("SELECT * FROM pets")
    suspend fun getAll(): List<PetEntity>

    @Upsert
    suspend fun upsert(pet: PetEntity)
}

@Dao
interface VetDao {
    @Query("SELECT * FROM vets WHERE deletedAt IS NULL ORDER BY name")
    fun observeActive(): Flow<List<VetEntity>>

    @Query("SELECT * FROM vets WHERE id = :id")
    suspend fun get(id: String): VetEntity?

    @Upsert
    suspend fun upsert(vet: VetEntity)
}

@Dao
interface VaccineTypeDao {
    @Query("SELECT * FROM vaccine_types ORDER BY isCustom, label")
    fun observeAll(): Flow<List<VaccineTypeEntity>>

    @Query("SELECT * FROM vaccine_types ORDER BY isCustom, label")
    suspend fun getAll(): List<VaccineTypeEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(types: List<VaccineTypeEntity>)
}

@Dao
interface VaccineRecordDao {
    @Query("SELECT * FROM vaccine_records WHERE deletedAt IS NULL")
    fun observeAll(): Flow<List<VaccineRecordEntity>>

    @Query("SELECT * FROM vaccine_records WHERE petId = :petId AND deletedAt IS NULL ORDER BY applicationDate DESC, createdAt DESC")
    fun observeForPet(petId: String): Flow<List<VaccineRecordEntity>>

    @Query("SELECT * FROM vaccine_records WHERE id = :id AND deletedAt IS NULL")
    fun observe(id: String): Flow<VaccineRecordEntity?>

    @Query("SELECT * FROM vaccine_records WHERE id = :id")
    suspend fun get(id: String): VaccineRecordEntity?

    @Query("SELECT * FROM vaccine_records")
    suspend fun getAll(): List<VaccineRecordEntity>

    @Upsert
    suspend fun upsert(record: VaccineRecordEntity)
}

@Dao
interface CareTaskDao {
    @Query("SELECT * FROM care_tasks WHERE petId = :petId AND deletedAt IS NULL ORDER BY nextDate IS NULL, nextDate, createdAt")
    fun observeForPet(petId: String): Flow<List<CareTaskEntity>>

    @Query("SELECT * FROM care_tasks WHERE deletedAt IS NULL")
    fun observeAll(): Flow<List<CareTaskEntity>>

    @Query("SELECT * FROM care_tasks WHERE id = :id AND deletedAt IS NULL")
    fun observe(id: String): Flow<CareTaskEntity?>

    @Query("SELECT * FROM care_tasks WHERE id = :id")
    suspend fun get(id: String): CareTaskEntity?

    @Upsert
    suspend fun upsert(task: CareTaskEntity)
}

@Dao
interface WeightEntryDao {
    @Query("SELECT * FROM weight_entries WHERE petId = :petId AND deletedAt IS NULL ORDER BY date, createdAt")
    fun observeForPet(petId: String): Flow<List<WeightEntryEntity>>

    @Query("SELECT * FROM weight_entries WHERE id = :id")
    suspend fun get(id: String): WeightEntryEntity?

    @Upsert
    suspend fun upsert(entry: WeightEntryEntity)
}

@Dao
interface ScheduledNotificationDao {
    @Query("SELECT * FROM scheduled_notifications")
    suspend fun getAll(): List<ScheduledNotificationEntity>

    @Upsert
    suspend fun upsertAll(items: List<ScheduledNotificationEntity>)

    @Query("DELETE FROM scheduled_notifications WHERE id IN (:ids)")
    suspend fun deleteIds(ids: List<String>)

    @Query("DELETE FROM scheduled_notifications")
    suspend fun clear()

    @Transaction
    suspend fun replace(added: List<ScheduledNotificationEntity>, removedIds: List<String>) {
        if (removedIds.isNotEmpty()) deleteIds(removedIds)
        if (added.isNotEmpty()) upsertAll(added)
    }
}

@Dao
interface PhotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: PhotoEntity)

    @Query("SELECT * FROM photos WHERE id IN (:ids)")
    suspend fun get(ids: List<String>): List<PhotoEntity>

    @Query("SELECT * FROM photos")
    suspend fun getAll(): List<PhotoEntity>

    @Query("DELETE FROM photos WHERE id IN (:ids)")
    suspend fun delete(ids: List<String>)
}

@Dao
interface MedicationDao {
    @Query("SELECT * FROM medications WHERE petId = :petId AND deletedAt IS NULL ORDER BY start")
    fun observeForPet(petId: String): Flow<List<MedicationEntity>>

    @Query("SELECT * FROM medications WHERE deletedAt IS NULL")
    fun observeAll(): Flow<List<MedicationEntity>>

    @Query("SELECT * FROM medications WHERE id = :id AND deletedAt IS NULL")
    fun observe(id: String): Flow<MedicationEntity?>

    @Query("SELECT * FROM medications WHERE id = :id")
    suspend fun get(id: String): MedicationEntity?

    @Upsert
    suspend fun upsert(medication: MedicationEntity)

    @Query("SELECT * FROM dose_logs WHERE deletedAt IS NULL")
    fun observeDoses(): Flow<List<DoseLogEntity>>

    @Upsert
    suspend fun upsertDose(dose: DoseLogEntity)
}

@Dao
interface HealthEventDao {
    @Query("SELECT * FROM health_events WHERE petId = :petId AND deletedAt IS NULL ORDER BY date DESC, createdAt DESC")
    fun observeForPet(petId: String): Flow<List<HealthEventEntity>>

    @Query("SELECT * FROM health_events WHERE id = :id")
    suspend fun get(id: String): HealthEventEntity?

    @Query("SELECT * FROM health_events")
    suspend fun getAll(): List<HealthEventEntity>

    @Upsert
    suspend fun upsert(event: HealthEventEntity)
}

@Dao
interface PetDocumentDao {
    @Query("SELECT * FROM pet_documents WHERE petId = :petId AND deletedAt IS NULL ORDER BY expiresOn IS NULL, expiresOn, createdAt")
    fun observeForPet(petId: String): Flow<List<PetDocumentEntity>>

    @Query("SELECT * FROM pet_documents WHERE id = :id")
    suspend fun get(id: String): PetDocumentEntity?

    @Query("SELECT * FROM pet_documents")
    suspend fun getAll(): List<PetDocumentEntity>

    @Upsert
    suspend fun upsert(document: PetDocumentEntity)
}

/** Respaldo (sección 13): leer todo, aplicar lo importado y borrar todo, cada uno en una transacción. */
@Dao
interface BackupDao {
    @Query("SELECT * FROM pets") suspend fun pets(): List<PetEntity>
    @Query("SELECT * FROM vets") suspend fun vets(): List<VetEntity>
    @Query("SELECT * FROM vaccine_types WHERE isCustom = 1") suspend fun customTypes(): List<VaccineTypeEntity>
    @Query("SELECT * FROM vaccine_records") suspend fun records(): List<VaccineRecordEntity>
    @Query("SELECT * FROM care_tasks") suspend fun cares(): List<CareTaskEntity>
    @Query("SELECT * FROM weight_entries") suspend fun weights(): List<WeightEntryEntity>
    @Query("SELECT * FROM photos") suspend fun photos(): List<PhotoEntity>
    @Query("SELECT * FROM medications") suspend fun medications(): List<MedicationEntity>
    @Query("SELECT * FROM dose_logs") suspend fun doses(): List<DoseLogEntity>
    @Query("SELECT * FROM health_events") suspend fun events(): List<HealthEventEntity>
    @Query("SELECT * FROM pet_documents") suspend fun documents(): List<PetDocumentEntity>

    @Upsert suspend fun upsertPets(items: List<PetEntity>)
    @Upsert suspend fun upsertVets(items: List<VetEntity>)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertTypes(items: List<VaccineTypeEntity>)
    @Upsert suspend fun upsertRecords(items: List<VaccineRecordEntity>)
    @Upsert suspend fun upsertCares(items: List<CareTaskEntity>)
    @Upsert suspend fun upsertWeights(items: List<WeightEntryEntity>)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertPhotos(items: List<PhotoEntity>)
    @Upsert suspend fun upsertMedications(items: List<MedicationEntity>)
    @Upsert suspend fun upsertDoses(items: List<DoseLogEntity>)
    @Upsert suspend fun upsertEvents(items: List<HealthEventEntity>)
    @Upsert suspend fun upsertDocuments(items: List<PetDocumentEntity>)

    @Query("DELETE FROM pets") suspend fun deletePets()
    @Query("DELETE FROM vets") suspend fun deleteVets()
    @Query("DELETE FROM vaccine_types WHERE isCustom = 1") suspend fun deleteCustomTypes()
    @Query("DELETE FROM vaccine_records") suspend fun deleteRecords()
    @Query("DELETE FROM care_tasks") suspend fun deleteCares()
    @Query("DELETE FROM weight_entries") suspend fun deleteWeights()
    @Query("DELETE FROM photos") suspend fun deletePhotos()
    @Query("DELETE FROM medications") suspend fun deleteMedications()
    @Query("DELETE FROM dose_logs") suspend fun deleteDoses()
    @Query("DELETE FROM health_events") suspend fun deleteEvents()
    @Query("DELETE FROM pet_documents") suspend fun deleteDocuments()

    @Transaction
    suspend fun apply(
        pets: List<PetEntity>, vets: List<VetEntity>, types: List<VaccineTypeEntity>, records: List<VaccineRecordEntity>,
        cares: List<CareTaskEntity>, weights: List<WeightEntryEntity>, photos: List<PhotoEntity>,
        medications: List<MedicationEntity>, doses: List<DoseLogEntity>, events: List<HealthEventEntity>, documents: List<PetDocumentEntity>,
    ) {
        insertTypes(types)
        upsertVets(vets)
        upsertPets(pets)
        upsertRecords(records)
        upsertCares(cares)
        upsertWeights(weights)
        insertPhotos(photos)
        upsertMedications(medications)
        upsertDoses(doses)
        upsertEvents(events)
        upsertDocuments(documents)
    }

    /** Los avisos programados no se borran aquí: la sincronización los cancela al no haber datos. */
    @Transaction
    suspend fun clearAll() {
        deleteRecords()
        deleteCares()
        deleteWeights()
        deleteMedications()
        deleteDoses()
        deleteEvents()
        deleteDocuments()
        deletePets()
        deleteVets()
        deleteCustomTypes()
        deletePhotos()
    }
}
