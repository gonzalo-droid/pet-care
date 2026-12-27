package com.bestid.core.model

/** SMALL_MAMMAL se muestra como "Roedor"; el nombre no cambia porque ya está guardado en los teléfonos. */
enum class Species { DOG, CAT, REPTILE, BIRD, SMALL_MAMMAL, OTHER, RABBIT, FISH, TURTLE }

enum class Sex { FEMALE, MALE }

/** Precisión de una fecha aproximada (por ejemplo, el nacimiento). */
enum class DatePrecision { EXACT, MONTH, YEAR }

enum class RecordSource { SCAN, MANUAL }

enum class CareKind { DEWORM_INTERNAL, DEWORM_EXTERNAL, OTHER }

/** Lo que se anota en Salud con fecha: historial médico, síntomas, celo y gestación. */
enum class HealthEventKind { VISIT, DIAGNOSIS, SURGERY, STERILIZATION, NOTE, SYMPTOM, HEAT, PREGNANCY }

enum class DocumentKind { TRAVEL, INSURANCE, MICROCHIP, PEDIGREE, OTHER }

/** Unidad del intervalo de un cuidado. Los meses son de calendario, no 30 días. */
enum class IntervalUnit { DAY, MONTH }

/** Estado de un trabajo de lectura de la cartilla. `[Propuesta]`: se revisa en M3. */
enum class ScanStatus {
    /** Fotos guardadas, esperando lectura (por ejemplo, sin internet). */
    PENDING,

    /** Enviado al servicio de lectura. */
    READING,

    /** Lectura recibida; falta que la persona confirme en "Revisar lectura". */
    DONE,

    /** La lectura falló; ver `ScanJob.error`. */
    FAILED,

    /** La persona canceló la lectura. */
    CANCELLED,
}
