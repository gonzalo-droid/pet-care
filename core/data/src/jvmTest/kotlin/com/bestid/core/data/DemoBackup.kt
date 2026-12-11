package com.bestid.core.data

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

    private val data = BackupData(
        pets = listOf(
            Pet("pet-lilith", "Lilith", Species.CAT, "Mestiza", Sex.FEMALE, LocalDate(2023, 3, 1), DatePrecision.MONTH,
                "Mancha blanca en la cola", "Carla Mendoza", null, null, t0, t0, null),
            Pet("pet-toby", "Toby", Species.DOG, "Schnauzer", Sex.MALE, LocalDate(2021, 8, 14), DatePrecision.EXACT,
                null, "Carla Mendoza", null, null, t0, t0, null),
        ),
        vets = listOf(Vet("vet-1", "Dra. Paula Rojas", null, t0, t0, null)),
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
            care("c-t1", "pet-toby", CareKind.DEWORM_INTERNAL, LocalDate(2026, 10, 1), 3, LocalDate(2027, 1, 1)),
        ),
        weights = listOf(
            3600 to LocalDate(2026, 1, 10), 3750 to LocalDate(2026, 3, 12), 3900 to LocalDate(2026, 5, 20),
            4050 to LocalDate(2026, 8, 2), 4100 to LocalDate(2026, 10, 18), 4200 to LocalDate(2026, 12, 1),
        ).mapIndexed { i, (g, d) -> WeightEntry("w-l$i", "pet-lilith", d, g, t0, t0, null) },
    )

    @Test
    fun writeDemoBackup() = runTest {
        val out = System.getenv("DEMO_BACKUP_OUT") ?: return@runTest
        val fs = FileSystem.SYSTEM
        val photos = OkioPhotoFileStore(Files.createTempDirectory("bestid-demo").toString(), fs)
        OkioBackupArchive(fs, photos).write(out, BackupManifest(BACKUP_FORMAT_VERSION, t0, "0.6.0"), data)
    }
}
