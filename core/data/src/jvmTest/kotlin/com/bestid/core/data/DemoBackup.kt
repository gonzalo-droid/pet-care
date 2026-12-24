package com.bestid.core.data

import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.hours
import kotlinx.datetime.toInstant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import com.bestid.core.model.DocumentKind
import com.bestid.core.model.PetDocument
import com.bestid.core.model.HealthEventKind
import com.bestid.core.model.HealthEvent
import com.bestid.core.model.DoseLog
import com.bestid.core.model.Medication
import com.bestid.core.model.Food
import com.bestid.core.data.backup.OkioBackupArchive
import com.bestid.core.data.repository.OkioPhotoFileStore
import com.bestid.core.domain.backup.BACKUP_FORMAT_VERSION
import com.bestid.core.domain.backup.BackupData
import com.bestid.core.domain.backup.BackupManifest
import com.bestid.core.model.CareKind
import com.bestid.core.model.CareTask
import com.bestid.core.model.DatePrecision
import com.bestid.core.model.IntervalUnit
import com.bestid.core.model.Pet
import com.bestid.core.model.RecordSource
import com.bestid.core.model.Sex
import com.bestid.core.model.Species
import com.bestid.core.model.VaccineItem
import com.bestid.core.model.VaccineRecord
import com.bestid.core.model.Vet
import com.bestid.core.model.WeightEntry
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import okio.FileSystem
import java.nio.file.Files
import kotlin.test.Test
import kotlin.time.Instant

/**
 * Respaldo con datos de ejemplo para las capturas de tienda y del README (docs/store/CAPTURAS.md).
 * Solo escribe el archivo con `DEMO_BACKUP_OUT=<ruta.zip>`; sin la variable no hace nada.
 * Personas y mascotas inventadas, fechas alrededor de diciembre de 2026.
 */
class DemoBackup {
    private val t0 = Instant.parse("2026-12-01T12:00:00Z")

    private fun record(id: String, pet: String, applied: LocalDate, next: LocalDate?, label: String?, types: List<String>, item: VaccineItem?) =
        VaccineRecord(
            id, pet, applied, next, nextDateConfirmed = next != null, nextDateLabel = label, typeIds = types,
            typeIdsToConfirm = emptyList(), items = listOfNotNull(item), vetId = "vet-1", source = RecordSource.MANUAL,
            sourcePhotoIds = emptyList(), stickerPhotoId = null, extraction = null, createdAt = t0, updatedAt = t0, deletedAt = null,
        )

    private fun care(id: String, pet: String, kind: CareKind, last: LocalDate, months: Int, next: LocalDate) =
        CareTask(id, pet, kind, null, last, months, IntervalUnit.MONTH, next, true, t0, t0, null)

    private fun event(id: String, pet: String, kind: HealthEventKind, date: LocalDate, title: String?, notes: String?, end: LocalDate? = null) =
        HealthEvent(id, pet, kind, date, end, title, notes, emptyList(), t0, t0, null)

    private val drops = LocalDateTime(2026, 12, 19, 8, 0)

    private val data = BackupData(
        pets = listOf(
            Pet("pet-lilith", "Lilith", Species.CAT, "Mestiza", Sex.FEMALE, LocalDate(2023, 3, 1), DatePrecision.MONTH,
                "Mancha blanca en la cola", "Carla Mendoza", null, null, t0, t0, null, microchip = "604000000000123",
                allergies = "Pollo", conditions = "Otitis frecuente", vetId = "vet-1",
                food = Food("Croquetas para adulto", "Bolsa de 3 kg", "30 g", listOf(LocalTime(7, 0), LocalTime(19, 0)), "Pollo, leche", "Come mejor si la dejan sola.")),
            Pet("pet-toby", "Toby", Species.DOG, "Schnauzer", Sex.MALE, LocalDate(2021, 8, 14), DatePrecision.EXACT,
                null, "Carla Mendoza", null, null, t0, t0, null),
            Pet("pet-burbuja", "Burbuja", Species.FISH, "Goldfish", null, null, null, null, "Carla Mendoza", null, null, t0, t0, null),
        ),
        vets = listOf(Vet("vet-1", "Dra. Paula Rojas", "999 888 777", t0, t0, null)),
        records = listOf(
            record("v-l1", "pet-lilith", LocalDate(2025, 12, 21), LocalDate(2026, 12, 21), "Próx. triple felina",
                listOf("calicivirus", "rinotraqueitis", "panleucopenia"), VaccineItem("Felocell 3", "774233A", LocalDate(2025, 1, 8), LocalDate(2026, 7, 5))),
            record("v-l2", "pet-lilith", LocalDate(2025, 12, 21), LocalDate(2026, 12, 21), "Próx. rabia",
                listOf("rabia"), VaccineItem("Defensor 3", "766517", LocalDate(2025, 3, 19), LocalDate(2027, 3, 18))),
            record("v-l3", "pet-lilith", LocalDate(2025, 3, 15), null, null, listOf("leucemia"), VaccineItem("Leucogen", "L5821", null, null)),
            record("v-l4", "pet-lilith", LocalDate(2024, 12, 10), null, null, listOf("calicivirus", "rinotraqueitis", "panleucopenia"), null),
            record("v-t1", "pet-toby", LocalDate(2026, 2, 3), LocalDate(2027, 2, 3), "Próx. séxtuple",
                listOf("parvovirus", "distemper", "hepatitis", "leptospirosis", "parainfluenza", "coronavirus"), VaccineItem("Vanguard Plus", "A118204", null, LocalDate(2027, 5, 1))),
            record("v-t2", "pet-toby", LocalDate(2026, 2, 3), LocalDate(2027, 2, 3), "Próx. rabia", listOf("rabia"), null),
            record("v-t3", "pet-toby", LocalDate(2025, 9, 20), LocalDate(2026, 9, 20), null, listOf("kc"), null),
        ),
        cares = listOf(
            care("c-l1", "pet-lilith", CareKind.DEWORM_INTERNAL, LocalDate(2026, 9, 15), 3, LocalDate(2026, 12, 15)),
            care("c-l2", "pet-lilith", CareKind.DEWORM_EXTERNAL, LocalDate(2026, 11, 10), 1, LocalDate(2026, 12, 10)),
            CareTask("c-b1", "pet-burbuja", CareKind.OTHER, "Cambio de agua", LocalDate(2026, 12, 18), 7, IntervalUnit.DAY, LocalDate(2026, 12, 25), true, t0, t0, null),
            CareTask("c-b2", "pet-burbuja", CareKind.OTHER, "Limpiar el filtro", LocalDate(2026, 12, 5), 1, IntervalUnit.MONTH, LocalDate(2027, 1, 5), true, t0, t0, null),
            care("c-t1", "pet-toby", CareKind.DEWORM_INTERNAL, LocalDate(2026, 10, 1), 3, LocalDate(2027, 1, 1)),
        ),
        weights = listOf(
            3600 to LocalDate(2026, 1, 10), 3750 to LocalDate(2026, 3, 12), 3900 to LocalDate(2026, 5, 20),
            4050 to LocalDate(2026, 8, 2), 4100 to LocalDate(2026, 10, 18), 4200 to LocalDate(2026, 12, 1),
        ).mapIndexed { i, (g, d) -> WeightEntry("w-l$i", "pet-lilith", d, g, t0, t0, null) },
        medications = listOf(
            Medication("m-l1", "pet-lilith", "Gotas para el oído", "3 gotas, oído derecho", 12, drops, LocalDate(2026, 12, 28), true, t0, t0, null),
            Medication("m-l2", "pet-lilith", "Antiparasitario", "Media tableta", 24, LocalDateTime(2026, 6, 1, 9, 0), LocalDate(2026, 6, 3), false, t0, t0, null),
        ),
        doses = List(9) { i ->
            val at = drops.toInstant(TimeZone.currentSystemDefault()) + (12 * i).hours + 6.minutes
            DoseLog("m-l1", i, at, at, null)
        },
        events = listOf(
            event("e-l1", "pet-lilith", HealthEventKind.DIAGNOSIS, LocalDate(2026, 12, 18), "Otitis externa", "Dra. Paula Rojas. Gotas por 10 días."),
            event("e-l2", "pet-lilith", HealthEventKind.SYMPTOM, LocalDate(2026, 12, 16), "Se rasca la oreja derecha", "Desde ayer en la noche."),
            event("e-l3", "pet-lilith", HealthEventKind.SURGERY, LocalDate(2026, 8, 8), "Limpieza dental", "Con anestesia. Sin complicaciones."),
            event("e-l4", "pet-lilith", HealthEventKind.VISIT, LocalDate(2025, 12, 21), "Control anual y vacunas", "Pesó 3,4 kg."),
            event("e-l5", "pet-lilith", HealthEventKind.HEAT, LocalDate(2026, 9, 2), null, null, end = LocalDate(2026, 9, 9)),
            event("e-b1", "pet-burbuja", HealthEventKind.VISIT, LocalDate(2026, 11, 14), "Manchas blancas", null),
        ),
        documents = listOf(
            PetDocument("d-l1", "pet-lilith", DocumentKind.TRAVEL, null, LocalDate(2027, 1, 3), null, emptyList(), t0, t0, null),
            PetDocument("d-l2", "pet-lilith", DocumentKind.INSURANCE, null, LocalDate(2027, 10, 30), null, emptyList(), t0, t0, null),
            PetDocument("d-l3", "pet-lilith", DocumentKind.MICROCHIP, null, null, null, emptyList(), t0, t0, null),
        ),
    )

    @Test
    fun writeDemoBackup() = runTest {
        val out = System.getenv("DEMO_BACKUP_OUT") ?: return@runTest
        val fs = FileSystem.SYSTEM
        val photos = OkioPhotoFileStore(Files.createTempDirectory("bestid-demo").toString(), fs)
        OkioBackupArchive(fs, photos).write(out, BackupManifest(BACKUP_FORMAT_VERSION, t0, "0.6.0"), data)
    }
}
