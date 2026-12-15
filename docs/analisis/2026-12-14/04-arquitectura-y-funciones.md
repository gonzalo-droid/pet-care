# Arquitectura y funciones candidatas (2026-12-14)

Rama `docs/analisis-mvp` (`08f03fc`). Solo lectura: no se compiló ni se cambió código. Base: `CLAUDE.md`,
`docs/SYSTEM_DESIGN.md` (secciones 2, 4, 7, 8, 9, 11, 14), `docs/DECISIONS.md` (D44 a D63) y
`docs/auditorias/2026-11-26-base-kmp.md` (auditada en `1554529`).

---

## A. Arquitectura: qué cambió desde la auditoría del 2026-11-26

`git log 1554529..HEAD`: 44 commits (34 sin merges), 86 archivos, +2621/−339. Desde el 2026-12-01 casi todo son
documentos; el código cambió poco: la ficha PDF con cuidados y peso (D58) y los enlaces legales dentro de la app.

### Hallazgos de la auditoría que ya se cerraron

| ID | Qué se hizo | Evidencia |
|---|---|---|
| VER-01/02 | Versión en el catálogo y `checkIosVersion` dentro de `check` | `gradle/libs.versions.toml:4-5`, `composeApp/build.gradle.kts:67,83` |
| TAB-01 / D49 | Ancho máximo de 720 dp en los scaffolds | `Scaffolds.kt`, `Dimens.kt` |
| CRA / D48 | Crashlytics nativo, solo fatales y solo en release | `BestIdApplication.kt`, `iOSApp.swift`, `docs/CRASHLYTICS.md` |
| OBS-03 | `setUnhandledExceptionHook` en iOS | `composeApp/src/iosMain/.../AppStart.kt:32` |
| PUSH-03 | Un canal para vacunas y otro para cuidados | `AndroidNotificationScheduler.kt:91-114` |
| AJU-01..05 | Política, términos, contacto, compartir, reseña y licencias | `SettingsScreens.kt:177-190`, `AppLinks.kt`, `LicensesScreen.kt` |
| COD-05 | `VaccineFormScreen` y `HealthScreen` partidos en secciones | `VaccineFormSections.kt`, `HealthWeightSection.kt` |
| TST-05 | Turbine en 3 ViewModels: VaccineForm, Home y Backup | `feature/*/src/commonTest` |
| ARQ-05 | Scope de app calificado en Koin | `DomainModule.kt` |
| TRP-01 / D51 | R8 y recorte de recursos en el release, con reglas propias | `androidApp/proguard-rules.pro` |
| TST-08 / CI-01 | Maestro (Android e iOS) y hook `pre-push` activo en este clon | `.maestro/smoke.yaml`, `.githooks/pre-push` (`core.hooksPath=.githooks`) |
| SEC-01/05 | `local.properties.example`, `Secrets.xcconfig.example` y carpetas de capturas ignoradas | raíz, `iosApp/Configuration/` |
| DOC-01/02 | `PENDIENTES.md` y `CHANGELOG.md` | `docs/`, raíz |

### Riesgos actuales

| # | Riesgo | Dónde | Impacto | Acción sugerida |
|---|---|---|---|---|
| R1 | **Fotos borradas si otra entidad las usa.** `CleanUpPhotos` solo cuenta como usadas las fotos de vacunas y mascotas. Una entidad nueva con fotos (historial médico) que no se sume aquí pierde sus fotos 24 h después | `core/domain/.../usecase/PhotoUseCases.kt:69-89` (línea 81) | Pérdida de datos | Agregar cada dueño nuevo de fotos a `usedIds`, con prueba en `PhotoTest` |
| R2 | **Enums leídos con `valueOf` sin respaldo.** Un valor nuevo (p. ej. `CareKind.MEDICATION`) en un respaldo hace que una versión anterior lo rechace como "archivo inválido" en vez de "respaldo de una versión más nueva" | `Mappers.kt:52-156`, `BackupJson.kt:133-152`, `OkioBackupArchive.kt:44-49` | Mensaje confuso; la base no se rompe | Todo enum o entidad nueva sube `BACKUP_FORMAT_VERSION` (`Backup.kt:16`), así actúa la guarda `TooNew` (`BackupUseCases.kt:57`) |
| R3 | **Una entidad nueva toca unos 12 archivos:** modelo, entidad Room, DAO, mapper, repositorio, puerto, `BackupData`, `BackupMerge`, `BackupJson`, `RoomBackupStore` (snapshot y `clearAll`), `Fakes.kt` y `DemoBackup.kt` | `core/data/...`, `core/domain/backup/Backup.kt:23-72`, `core/testing/.../Fakes.kt` | Es fácil olvidar una parte (respaldo o borrar todo) | Al sumar entidades, una prueba de ida y vuelta del respaldo que cubra todas las listas de `BackupData` |
| R4 | ViewModels sin pruebas: 11 de 14. Los de más lógica son `CareFormViewModel` y `WeightFormViewModel` (`HealthViewModels.kt:150,263`), `PetFormViewModel` (`PetViewModels.kt:108`) y `ShareViewModel` (`ShareScreen.kt:93`) | `feature/health`, `pet`, `share` y `onboarding` no tienen `commonTest` | Regresiones en formularios | Turbine en CareForm y PetForm antes de ampliar Salud o Mascota |
| R5 | Pruebas de dominio: buena cobertura (ReminderEngine, NextDue, validaciones, respaldo, ficha, fotos). Faltan `SetCareReminder` (`HealthUseCases.kt:74`), `ShareFilePaths` (`PhotoUseCases.kt:95`) y pruebas directas de `BackupMerge` (`Backup.kt:51`, hoy solo se prueba a través de `ImportBackup`) | `core/domain/src/commonTest` | Bajo | Agregarlas junto al próximo cambio en esas clases |
| R6 | Archivos grandes en el design system: `component/Pet.kt` 513 líneas y `Scaffolds.kt` 387. En los features: `HealthViewModels.kt` (3 ViewModels, 295 líneas) y 5 ViewModels dentro de `*Screen.kt` (`BackupScreen.kt:96`, `SettingsScreens.kt:99`, `CardCaptureScreen.kt:91`, `ShareScreen.kt:93`, `NotificationPermissionScreen.kt:58`) | `core/designsystem`, `feature/*` | Cuesta revisarlos; `Pet.kt` crece si llega el color por mascota | Partir `Pet.kt` (carnet, avatar, selector) antes de tocarlo |
| R7 | Cada feature depende de todos los `core/*`, `core/platform` incluido | `KmpFeatureConventionPlugin.kt:18-23` | Lo que exige D1 se cumple (`check-rules.sh` revisa que un feature no importe otro), pero un feature puede usar cualquier adaptador | Aceptable con 7 features; revisar si se suma `feature/medical` |
| R8 | Documentación desactualizada: Sentry sigue en `SYSTEM_DESIGN.md:261,497,525` (D48 lo cambió por Crashlytics) y "Escanear cartilla" aparece en `:94,99,103,120`, aunque la app dice "Empezar con su cartilla" y no escanea | `docs/SYSTEM_DESIGN.md` | El documento es la fuente de verdad | Corregir esas filas en el próximo PR de documentos |
| R9 | El E2E (Maestro) y las pruebas de iOS corren solo en local; el CI corre `allTests` en Linux | `.github/workflows/ci.yml:43`, `PENDIENTES.md` (Baja) | Una regresión de iOS se ve tarde | Correr `iosSimulatorArm64Test` antes de cada build de TestFlight |
| R10 | `AppLinks.DOWNLOAD` apunta a `/descargar`; el sitio responde en `/download` gracias a una redirección permanente | `AppLinks.kt:9`, `neko-dojo/next.config.ts:54` | Funciona, con un salto más | Cambiar a `/download` cuando se toque Ajustes |

Sin cambios de riesgo: Room sigue en `version = 3` con AutoMigrations probadas en `MigrationTest`; `domain` no
depende de UI ni de plataforma; los colores salen solo de `LightBestIdColors` (`check-rules.sh` lo vigila).

---

## B. Factibilidad y costo de funciones candidatas

Días para una persona, incluidas pruebas, textos es-PE, accesibilidad y una revisión rápida de UX. Si entran
varias, conviene **una sola migración v3→v4**, porque las tres primeras tocan `PetEntity` o agregan tablas.

### Resumen

| # | Función | Días | Choca con | Recomendación |
|---|---|---|---|---|
| 1a | Microchip en la mascota | 1 | Nada | **MVP** |
| 1b | Historial médico (cirugías, esterilización, visitas, alergias, condiciones), sin avisos | 7 a 9 | Nada (R1 y R2 a cuidar) | **Después de la beta** |
| 1c | Medicamentos con dosis y aviso | 5 a 7 más | D63 lo pone en Plus; límite de 64 avisos en iOS | **Después de la beta** (con Plus) |
| 2 | Color por mascota | 3 a 4 | Regla 1 (se respeta si el color sale de tokens), semántica de primarySoft | **Después de la beta** |
| 3 | Login con Apple y Google | 6 a 9 | D61 directamente; política, Data safety, FAQ del sitio | **Descartar ahora**; junto con la nube |
| 4 | Ajustes: Sobre nosotros, enlaces reales, reseña en iOS | 0,5 a 1 | Nada | **MVP** (antes del lanzamiento público) |
| 5 | Onboarding: textos honestos | 0,5 | Nada | **MVP** |

### 1. Historial médico

**Qué hay hoy que se puede reutilizar**

| Pieza | Sirve para | Límite |
|---|---|---|
| `CareTask` + `CareKind` (`Enums.kt:11`, `Entities.kt`) | Cuidados **periódicos** con intervalo y aviso | Una cirugía, una alergia o una visita no tienen intervalo. `CareKind` también se usa en `ReminderTexts.kt:29-32`, `HealthLabels.kt:14-17` y `HealthForms.kt:141`: cada valor nuevo aparece en el selector de cuidados periódicos |
| `ReminderEngine` (`ReminderEngine.kt:43`) | Una fecha con avisos 7 días antes, 1 día antes, el mismo día y 3 días después | No sabe de tomas diarias ni de horas. Una pastilla diaria como `CareTask` cada 1 día solo avisa la próxima toma y deja de avisar hasta que se marque hecha |
| `Photo` + `ImportPhotos` + `PhotoThumb` + visor | Fotos de informes y recetas | Hay que sumar el dueño en `CleanUpPhotos` (R1) |
| `Vet` (autocompletar) | Veterinaria del evento | — |
| `BuildPetSheet` / `PetSheetPdf.kt` (D58) | Nueva sección "Historial médico" en el PDF, con casilla | Una sección sin datos no aparece (ya está resuelto) |
| Respaldo (`BackupData`, `BackupJson` con valores por defecto) | Nueva lista `medicalEvents = emptyList()` | Hay que subir `BACKUP_FORMAT_VERSION` a 2 (R2) |

**Modelo mínimo propuesto**

```kotlin
enum class MedicalEventKind { STERILIZATION, SURGERY, VET_VISIT, ALLERGY, CONDITION }

data class MedicalEvent(
    val id: String, val petId: String, val kind: MedicalEventKind,
    val title: String?,          // "Extracción dental", "Pollo", "Dermatitis atópica"
    val date: LocalDate?,        // alergia o condición: fecha de diagnóstico, opcional
    val vetId: String?, val notes: String?,
    val photoIds: List<String>,  // JSON, igual que sourcePhotoIds
    val createdAt: Instant, val updatedAt: Instant, val deletedAt: Instant?,
)
// Pet: + microchip: String?   (15 dígitos ISO 11784; validar solo dígitos y largo)
```

Por qué una entidad con tipo y no extender `CareKind`: los cinco tipos son hechos de **una vez o estados**, no
tareas periódicas. Comparten los mismos campos (fecha, veterinaria, notas, fotos). Con una sola tabla hay una
lista, un formulario cuyos campos cambian por tipo, una lista en el respaldo y una sección en el PDF. Si se
extendiera `CareKind`, el formulario de cuidados (intervalo y aviso) y el motor de avisos tendrían que ignorar
la mitad de los valores. El microchip es un dato de identidad, así que va en `Pet`, junto al carnet.

**Dónde vive**

| Capa | Cambio |
|---|---|
| `core/model` | `MedicalEvent`, `MedicalEventKind`, `Pet.microchip` |
| `core/data` | `MedicalEventEntity`, DAO, mapper, repositorio. **Room v4** con `AutoMigration(3, 4)` (tabla nueva + columna nula), `4.json` y caso en `MigrationTest`. Respaldo: `BackupJson`, `RoomBackupStore` (snapshot, `clearAll`), `DemoBackup` |
| `core/domain` | Puerto `MedicalEventRepository`, `Save/Delete/RestoreMedicalEvent`, `MedicalValidation` (fecha no futura, título si es cirugía o condición), `CleanUpPhotos`, `BackupData`/`BackupMerge`/`summary`, `BuildPetSheet`, `BACKUP_FORMAT_VERSION = 2` |
| `core/navigation` | `MedicalEventEditRoute(id?)` |
| `feature/health` | Tercer segmento "Historial" en S1 (Cuidados, Peso, Historial). No hace falta un feature nuevo: es salud de la misma mascota |
| `feature/pet` | Microchip en "Más detalles" del formulario y en el carnet. No debe contar en `missingFields()` (`PetCompleteness.kt:8`), o el carnet pediría un dato que muchos no tienen |
| `feature/share` | Casilla y sección en el PDF; el microchip va entre los datos de la mascota |

**Costo**

| Parte | Días |
|---|---|
| Microchip (campo, migración, formulario, carnet, PDF, respaldo y prueba) | 1 |
| Modelo, Room v4, repositorio, migración y prueba | 1 |
| Casos de uso, validación y pruebas en `commonTest` | 1 |
| Lista y formulario con fotos y estados vacío y error (segmento Historial) | 2,5 a 3 |
| Respaldo (formato 2, merge y prueba de ida y vuelta) + `CleanUpPhotos` | 1 |
| Sección del PDF | 0,5 a 1 |
| Textos, accesibilidad, capturas y revisión de UX | 1 |
| **Total 1a + 1b** | **8 a 9** (o 1 si solo entra el microchip) |
| **1c. Medicamentos con dosis y aviso** | **+5 a 7**: entidad `Medication` (dosis, frecuencia en horas o veces al día, inicio y fin), un `ReminderKind` por toma en el motor, el tope de 50 avisos (`ReminderInput.limit`) compartido con vacunas (una toma cada 8 h durante 7 días ya son 21), un tercer canal de Android y pruebas del motor |

**Riesgos y choques.** No choca con D61 ni con D62: todo es local y los avisos los programa el teléfono. Hay
que cuidar R1 (fotos), R2 (versión del respaldo) y el texto de privacidad, porque con esto se guardan datos de
salud, aunque sean de la mascota. Los medicamentos sí se cruzan con D63, que los lista en "BestID Plus", y con
el tope de avisos de iOS.

### 2. Color por mascota

**Cómo está hoy.** `AppTheme` siempre usa `LightBestIdColors` (`AppTheme.kt:24-25`) y se aplica una vez en
`App.kt:28`, por encima del `NavHost`. La mascota elegida se guarda en `DataStoreSelectedPetStore`
(`selected_pet_id`) y llega a la UI por `ObserveSelectedPet` (`PetUseCases.kt:48`). `MainViewModel` ya la
expone (`MainViewModel.kt:26`). Todos los componentes leen `BestIdTheme.colors`, así que cambiar el acento en
un solo lugar cambia toda la app. El PDF toma sus colores del tema (`ShareScreen.kt:145`).

**Diseño mínimo**
- `core/designsystem`: `enum class PetAccent { GREEN, BLUE, PURPLE, ROSE, SLATE }` con su terna
  (`primary`, `primarySoft`, `primaryInk`) y `AppTheme(accent: PetAccent = GREEN)`. Esto respeta la regla 1 y D1:
  el design system no conoce `Pet`, porque el enum vive en el design system.
- `core/model`: `Pet.accent: String?` (nombre del enum; si es nulo o desconocido, verde). Columna en Room v4,
  campo con valor por defecto en el respaldo.
- `core/ui`: mapeo de `Pet` a `PetAccent`. `composeApp`: `MainState.accent` → `AppTheme(accent)`.
- `feature/pet`: selector de acento en el formulario, con fichas de 48 dp, nombre del color como texto y
  `contentDescription`, y marca de seleccionado que no sea solo color (regla 2). Punto de color en `PetSelector`.
- Decisión que hace falta: el PDF y la Bienvenida (sin mascotas) **conservan el verde de la marca**.

**Paleta candidata** (calculada con la fórmula WCAG, la misma de `ContrastTest`):

| Acento | primary | primarySoft | primaryInk | blanco sobre primary | primary sobre bg | primaryInk sobre soft | ¿Sirve? |
|---|---|---|---|---|---|---|---|
| Verde (actual) | #2F7D68 | #DDF1E8 | #1F5E4D | 4,94 | 4,58 | 6,44 | Sí |
| Azul | #2F6690 | #DCEAF5 | #1E4A6B | 6,13 | 5,69 | 7,62 | Sí |
| Morado | #6B4C9A | #ECE4F6 | #4B3270 | 6,72 | 6,24 | 8,54 | Sí |
| Rosa | #A8436B | #F7E1EA | #7A2D4D | 5,71 | 5,30 | 7,32 | Sí |
| Pizarra | #55606E | #E6E9EE | #3A434E | 6,39 | 5,94 | 8,24 | Sí |
| Petróleo | #24707F | #DAEEF1 | #17525D | 5,68 | 5,27 | 7,28 | Contraste sí, pero se confunde con el verde |
| Terracota | #A9502F | #F8E3D9 | #7A3B1B | 5,42 | 5,03 | 6,88 | **No**: se confunde con el durazno (`alert`), que marca el dato dudoso (D44) |
| Ámbar | #8A6100 | #F6EBCF | #614400 | 5,54 | 5,14 | 7,58 | **No**: mismo motivo |

De la paleta actual solo el verde sirve como acento. `alertInk`, `alert` y `error` tienen significado propio y
no deben usarse como acento.

**Cómo validar el contraste.** Pasar `ContrastTest` a un bucle sobre `PetAccent.entries` con los pares de hoy
que usan primary: `onPrimary/primary`, `primary/bg`, `primary/surface`, `primaryInk/primarySoft`, `onPrimary`
sobre la trama del carnet (`idCardDot.compositeOver(primary)`) y `primary/surface` ≥ 3:1 para el borde con foco.
Así un acento que no pase no compila. Después, capturas de cada acento en Inicio, carnet y Salud.

**Riesgos y choques.** Con la regla 1 no choca si el acento sale solo de `PetAccent`. Hoy `primarySoft`
significa "estado correcto" (`Cards.kt:65,199`, `Polish.kt:54`): con otro acento, "correcto" se verá rosa o
azul. No rompe la accesibilidad, porque los estados llevan texto, pero diluye el significado y la marca. `Pet.kt`
del design system ya tiene 513 líneas (R6). **Costo: 3 a 4 días** (design system y prueba 1; modelo, migración y
respaldo 0,5; selector en el formulario, `PetSelector` y tema en la raíz 1,5; capturas y revisión 0,5 a 1).

### 3. Login opcional con Apple y Google (Firebase Auth)

**Qué aporta sin nube:** casi nada. Sin sincronización, la cuenta no guarda datos; el cambio de teléfono ya lo
resuelve el respaldo en archivo, también entre Android e iOS (D61). Solo serviría para conocer al usuario por
correo, algo que la app hoy promete no hacer.

**Qué exige**

| Requisito | Detalle |
|---|---|
| Sign in with Apple | Obligatorio en iOS si se ofrece Google (guía 4.8 del App Store) |
| Borrar la cuenta en la app | Apple 5.1.1(v); Google Play exige además un enlace web para pedir el borrado. Hay que revocar el token de Apple al borrar |
| Política, Data safety y privacidad de App Store | Pasan a declarar correo e identificador de usuario. Hoy la FAQ del sitio dice "¿Necesito una cuenta? No" (`neko-dojo/src/content/apps.ts`) y el texto de bienvenida dice "Tus datos se guardan en tu teléfono" |
| SDK en KMP | No hay SDK oficial de Firebase Auth para KMP. Hay dos caminos: los SDK nativos detrás de una interfaz `AuthProvider` (igual que `CardReader`, D57; en iOS, Swift por SPM más el puente PLT-02), o la librería de terceros GitLive. Google Sign-In en iOS necesita esquema de URL (`CFBundleURLTypes`), algo que hoy la app no tiene (2.8 DL) |
| Base KMP | Se activa el bloque 2.6 ACC entero en la próxima auditoría |

**Choques:** D61 ("sin cuenta y sin login") y la sección 2 del documento. **Costo: 6 a 9 días** (puerto y dos
adaptadores 3 a 4, pantallas de entrada y de borrar cuenta 1,5, textos legales y fichas de las tiendas 1 a 2,
pruebas en dispositivo 1), más la revisión legal. **Recomendación:** descartarlo ahora. Si llega la nube
(D63, BestID Plus), el login entra con ella y en el mismo hito, porque sin nube es costo puro.

### 4. Ajustes

| Pedido | Estado actual | Qué falta | Días |
|---|---|---|---|
| "Sobre nosotros" como página dentro de la app | `ExternalActions.openWebPage` ya abre un Custom Tab o `SFSafariViewController` (`ExternalActions.kt:16`); así se abren la política y los términos (`SettingsScreens.kt:177-178`). El sitio ya tiene `/about` y `/studio` | Una constante en `AppLinks.kt`, un string y un `TextAction` en `SettingsScreens.kt:182-190`. Elegir la URL (`/apps/bestid` o `/studio`) | 0,25 |
| Enlaces de descarga reales en "Compartir la app" | `settings_share_text` (`feature/settings/.../strings.xml:25`) usa `AppLinks.DOWNLOAD` = `https://nekodojo.app/apps/bestid/descargar`. Esa URL redirige a `/download` (`next.config.ts:54`), que manda a cada teléfono a su tienda (`store-redirect.ts`). Hoy las dos tiendas están en `url: null` (`apps.ts`, bestid), así que se llega a la página de la app | **Nada en la app.** Al publicar, poner las URL de Play y App Store en `neko-dojo/src/content/apps.ts` y cambiar `status`. Opcional: `/descargar` → `/download` (R10) | 0 (app) |
| Reseña en iOS con el ID del App Store | `openStoreReview` usa `SKStoreReviewController.requestReviewInScene`, que puede no mostrar nada y no deja escribir (`ExternalActions.ios.kt:46-53`, marcado `shortcut`) | Abrir `itms-apps://apps.apple.com/app/id<ID>?action=write-review`. El ID numérico (Apple ID) ya existe en App Store Connect → Información de la app, porque hay builds en TestFlight. Ese enlace solo funciona con la ficha pública: se puede dejar listo ahora, con el aviso nativo como respaldo | 0,25 a 0,5 |

Sin choques. **MVP**, cerrado antes del lanzamiento público (D60).

### 5. Onboarding

**Qué dice hoy** (`feature/onboarding/.../strings.xml`) contra lo que hace la app:

| Texto | ¿Lo cumple hoy? |
|---|---|
| `welcome_body`: "Guarda las fotos de su cartilla y anota sus vacunas en un solo lugar." | Sí, es honesto |
| `welcome_history_body`: "...Funciona sin internet..." | Sí. Con M3 la lectura sí necesitará internet: ajustar a "Tus datos y avisos funcionan sin internet" |
| `welcome_reminders_body` y `permission_body`: "una semana antes, un día antes y el mismo día" | Sí, pero omite el seguimiento a los 3 días (`ReminderKind.FOLLOW_UP`) |
| `welcome_scan`: "Empezar con su cartilla", con ícono de cámara (`WelcomeScreen.kt:87`) | **A medias.** Pide la mascota, después las fotos (`capture_*`) y por último el formulario a mano. El ícono de cámara y consejos como "Que se vean las fechas y los stickers" (`capture_tip_dates`) dan a entender que la app va a leer la foto |
| `welcome_privacy`: "Tus datos se guardan en tu teléfono." | Sí (D61). Con M3 las fotos saldrán para leerse: habrá que matizarlo |

**Conclusión:** no promete lectura automática (D46 lo cuidó), pero el botón principal con cámara y los consejos
de la captura insinúan que la foto se lee. La documentación sí promete de más: `SYSTEM_DESIGN.md:94,99,103,120`
dice "Escanear cartilla" (R8).

**Textos propuestos (0,5 días, MVP):**

| Clave | Hoy | Propuesta |
|---|---|---|
| `welcome_scan` | Empezar con su cartilla | Empezar con la foto de su cartilla |
| `capture_headline` | Una foto por cada página con vacunas | Guarda una foto por cada página con vacunas |
| `capture_tips_title` | Para que se vea mejor | Para que se lea bien después |
| nuevo, bajo el título de la captura | — | Guardamos las fotos junto a sus vacunas. Después anotas las fechas en un minuto. |
| `welcome_reminders_body` | Una semana antes, un día antes y el mismo día de cada vacuna y desparasitación. | Una semana antes, un día antes y el mismo día de cada vacuna y desparasitación. Si se pasa la fecha, te lo recordamos. |
| `welcome_history_body` | ...Funciona sin internet y puedes enviar su ficha en PDF a tu veterinaria. | ...Tus datos y avisos funcionan sin internet, y puedes enviar su ficha en PDF a tu veterinaria. |

Cuando llegue M3b, se vuelve a "Escanear cartilla" y la captura gana el paso O3 "Leyendo".

---

## Orden sugerido

1. **Ya (0.6.0 o 0.6.x, unos 2 días):** textos del onboarding (5), Ajustes (4), microchip (1a) y corregir `SYSTEM_DESIGN.md` (riesgo R8).
2. **Antes de cualquier entidad nueva:** prueba de ida y vuelta del respaldo (R3), `CleanUpPhotos` con prueba
   (R1) y regla "enum o entidad nueva → formato de respaldo +1" (R2).
3. **Después de la beta, según lo que pidan los 10 dueños:** historial médico (1b), color por mascota (2), todo
   en una sola migración v4.
4. **Con BestID Plus (D63):** medicamentos con aviso (1c), nube y login (3).
