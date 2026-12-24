package com.bestid.core.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.time.Instant

/**
 * Entidades del MVP (sección 9 de SYSTEM_DESIGN.md). Los IDs son UUID en texto y toda entidad
 * editable lleva `createdAt`, `updatedAt` y `deletedAt` (borrado lógico) para el respaldo.
 */
data class Pet(
    val id: String,
    val name: String,
    val species: Species,
    val breed: String?,
    val sex: Sex?,
    val birthDate: LocalDate?,
    val birthDatePrecision: DatePrecision?,
    /** Señas particulares, por ejemplo "mancha blanca en la cola". */
    val distinguishingMarks: String?,
    val ownerName: String?,
    val ownerAddress: String?,
    /** Ruta relativa dentro del directorio privado de la app. */
    val photoPath: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
    /** Número del microchip, tal como lo anotó la persona. */
    val microchip: String? = null,
    /** Alergias y condiciones como las escribió la persona: van en el carnet y en la ficha. */
    val allergies: String? = null,
    val conditions: String? = null,
    val food: Food? = null,
    /** Su veterinaria, para llamarla. */
    val vetId: String? = null,
)

/** Ficha de comida: lo que la persona anotó. La app no recomienda dietas ni cantidades. */
data class Food(
    val name: String,
    /** Presentación o marca, por ejemplo "Gato adulto, bolsa de 3 kg". */
    val detail: String? = null,
    /** Cantidad en cada comida, por ejemplo "30 g". */
    val amount: String? = null,
    val times: List<LocalTime> = emptyList(),
    /** Lo que le cae mal, separado por comas. */
    val avoid: String? = null,
    val notes: String? = null,
)

/** Veterinaria, se autocompleta en formularios. */
data class Vet(
    val id: String,
    val name: String,
    /** Teléfono o WhatsApp. */
    val contact: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
)

/** Tipo de vacuna: catálogo semilla o escrito a mano. */
data class VaccineType(
    /** "calicivirus" para el catálogo o "custom:<uuid>" para los escritos a mano. */
    val id: String,
    val label: String,
    val species: Set<Species>,
    val isCustom: Boolean,
)

data class VaccineRecord(
    val id: String,
    val petId: String,
    val applicationDate: LocalDate,
    val nextDate: LocalDate?,
    /** Sin confirmar no se programa aviso. */
    val nextDateConfirmed: Boolean,
    /** Por ejemplo "Próx. leucemia". */
    val nextDateLabel: String?,
    val typeIds: List<String>,
    /** Tipos que la persona debe confirmar (sticker con casilla sin marcar). */
    val typeIdsToConfirm: List<String>,
    val items: List<VaccineItem>,
    val vetId: String?,
    val source: RecordSource,
    /** Páginas de la cartilla. */
    val sourcePhotoIds: List<String>,
    val stickerPhotoId: String?,
    val extraction: ExtractionMeta?,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
)

/** Un sticker de frasco. */
data class VaccineItem(
    val productName: String?,
    val lot: String?,
    val manufactureDate: LocalDate?,
    val expiryDate: LocalDate?,
)

/** Metadatos de la lectura: confianza por campo y versión del modelo. */
data class ExtractionMeta(
    val modelVersion: String,
    val fieldConfidence: Map<String, Double>,
    /** Cuántos campos corrigió la persona (sin contenido), para medir exactitud. */
    val correctedFields: Int,
)

/**
 * Desparasitación u otro cuidado periódico. El intervalo lo pone el dueño (la app no sugiere).
 * Decisión: `intervalValue` + `intervalUnit` en lugar de `intervalDays` (ver docs/DECISIONS.md).
 */
data class CareTask(
    val id: String,
    val petId: String,
    val kind: CareKind,
    /** Obligatorio solo si [kind] es OTHER. */
    val title: String?,
    val lastDate: LocalDate?,
    val intervalValue: Int?,
    val intervalUnit: IntervalUnit?,
    val nextDate: LocalDate?,
    val reminderEnabled: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
)

data class WeightEntry(
    val id: String,
    val petId: String,
    val date: LocalDate,
    /** En gramos para evitar decimales. */
    val grams: Int,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
)

data class Photo(
    val id: String,
    /** Ruta relativa dentro del directorio privado de la app. */
    val path: String,
    val width: Int,
    val height: Int,
    val createdAt: Instant,
)

/** Cola local de fotos pendientes de leer. */
data class ScanJob(
    val id: String,
    val petId: String?,
    val photoIds: List<String>,
    val status: ScanStatus,
    val error: String?,
    val createdAt: Instant,
)

/** Lo programado, para comparar y reprogramar solo la diferencia. */
data class ScheduledNotification(
    val id: String,
    val refType: String,
    val refId: String,
    val fireAt: Instant,
)

/** Medicina que indicó la veterinaria. La app no sugiere dosis: guarda lo que la persona escribe. */
data class Medication(
    val id: String,
    val petId: String,
    val name: String,
    /** Como la indicó la veterinaria, por ejemplo "3 gotas, oído derecho". */
    val dose: String?,
    val everyHours: Int,
    /** Primera dosis, en hora local. Las demás salen de aquí y de [everyHours]. */
    val start: LocalDateTime,
    /** Último día, incluido. `null` = sin fecha de fin. */
    val endDate: LocalDate?,
    val reminderEnabled: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
)

/** "Ya se la di": la dosis número [dose] (desde 0) de una medicina. Como mucho una por dosis. */
data class DoseLog(
    val medicationId: String,
    val dose: Int,
    val givenAt: Instant,
    val updatedAt: Instant,
    /** Se deshizo. */
    val deletedAt: Instant?,
) {
    val id: String get() = "$medicationId:$dose"
}

/** Algo de su salud con fecha: una visita, un síntoma, un celo… */
data class HealthEvent(
    val id: String,
    val petId: String,
    val kind: HealthEventKind,
    val date: LocalDate,
    /** Fin de un celo o una gestación. */
    val endDate: LocalDate?,
    val title: String?,
    val notes: String?,
    val photoIds: List<String>,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
)

/** Papel de la mascota (seguro, certificado de viaje…), con sus fotos. */
data class PetDocument(
    val id: String,
    val petId: String,
    val kind: DocumentKind,
    val title: String?,
    val expiresOn: LocalDate?,
    val notes: String?,
    val photoIds: List<String>,
    val createdAt: Instant,
    val updatedAt: Instant,
    val deletedAt: Instant?,
)
