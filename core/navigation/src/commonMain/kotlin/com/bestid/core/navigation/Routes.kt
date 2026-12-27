package com.bestid.core.navigation

import kotlinx.serialization.Serializable

/**
 * Rutas tipadas de la app. Los features navegan entre sí solo a través de estas rutas,
 * nunca dependiendo de otro feature.
 */
sealed interface Route

/** Pestañas (sección 4). Cada una es la raíz de su propio grafo con su propia pila. */
@Serializable data object HomeGraph : Route
@Serializable data object CartillaGraph : Route
@Serializable data object HealthGraph : Route
@Serializable data object PetGraph : Route

@Serializable data object HomeRoute : Route
@Serializable data object CartillaRoute : Route
@Serializable data object HealthRoute : Route
@Serializable data object PetRoute : Route

/** Ajustes (A1). */
@Serializable data object SettingsRoute : Route

/** Tu cuenta (A3): quién entró, cerrar sesión y eliminar la cuenta. */
@Serializable data object AccountRoute : Route

/**
 * Respaldo (A2): exportar, importar y fecha del último respaldo. Con [restore] (desde la
 * Bienvenida), Importar es la acción principal y al terminar se ofrece "Continuar".
 */
@Serializable data class BackupRoute(val restore: Boolean = false) : Route

/** Licencias de la fuente, los íconos y las librerías (AJU-01). */
@Serializable data object LicensesRoute : Route

/** Compartir ficha en PDF (SH1) de la mascota seleccionada. */
@Serializable data object ShareRoute : Route

/** Catálogo de componentes del design system (herramienta de desarrollo). */
@Serializable data object ComponentCatalogRoute : Route

/** Contenedor de las 4 pestañas (barra superior con selector + barra inferior). */
@Serializable data object MainRoute : Route

/**
 * Agregar (petId = null) o editar mascota (M2). Con [thenCapture], al guardar sigue a las fotos de
 * la cartilla ([CardCaptureRoute]): es el primer uso "Escanear su cartilla" (O1).
 */
@Serializable data class PetEditRoute(val petId: String? = null, val thenCapture: Boolean = false) : Route

/** Detalle de vacuna (C2). */
@Serializable data class VaccineDetailRoute(val recordId: String) : Route

/**
 * Agregar (recordId = null) o editar vacuna a mano (C3). [photoIds]: páginas ya importadas en la
 * captura (O2), separadas por coma.
 */
@Serializable data class VaccineEditRoute(val recordId: String? = null, val photoIds: String? = null) : Route

/** Fotos de la cartilla (O2): hasta 4 páginas y después el formulario de vacuna. */
@Serializable data object CardCaptureRoute : Route

/** Visor de foto a pantalla completa. [path] es la ruta relativa guardada ("photos/…"). */
@Serializable data class PhotoViewerRoute(val path: String) : Route

/** Agregar (careId = null) o editar cuidado (S2). */
@Serializable data class CareEditRoute(val careId: String? = null) : Route

/** Agregar peso (S3). */
@Serializable data object WeightNewRoute : Route

/** Historial de peso. */
@Serializable data object WeightsRoute : Route

/** Una medicina: la dosis que toca y cómo va el tratamiento. */
@Serializable data class MedicationRoute(val medicationId: String) : Route

/** Agregar (medicationId = null) o editar medicina. */
@Serializable data class MedicationEditRoute(val medicationId: String? = null) : Route

/** Lista de salud: [group] es "HISTORY", "SYMPTOMS" o "CYCLE". */
@Serializable data class HealthLogRoute(val group: String) : Route

/** Agregar (eventId = null) o editar algo de la salud. [kind] es el nombre de `HealthEventKind`. */
@Serializable data class HealthEventEditRoute(val eventId: String? = null, val kind: String? = null) : Route

/** Ficha de comida y su formulario. */
@Serializable data object FoodRoute : Route
@Serializable data object FoodEditRoute : Route

/** Documentos, y agregar (documentId = null) o editar uno. [kind] es el nombre de `DocumentKind`. */
@Serializable data object DocumentsRoute : Route
@Serializable data class DocumentEditRoute(val documentId: String? = null, val kind: String? = null) : Route

/** "¿Qué anotamos?", el botón + de la barra. */
@Serializable data object AddRoute : Route

/** Permiso de avisos (O5), después del primer logro. */
@Serializable data class NotificationPermissionRoute(val forMedication: Boolean = false) : Route
