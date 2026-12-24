# Decisiones

Registro de decisiones tomadas durante el desarrollo que cambian o precisan `SYSTEM_DESIGN.md`. La más reciente va arriba. Cada una dice quién la tomó y en qué hito.

## 2026-12-23 · Identidad propia

### D67. Medicinas, historial médico, comida y documentos `[Decidido por Gonzalo]`
Entran en esta versión, con la regla de siempre: **la app nunca sugiere dosis ni diagnósticos**. Responde la pregunta
abierta del 14/12 sobre el historial médico. Cómo quedó hecho `[Propuesta]`:
- **Medicinas:** la persona copia la receta (dosis, cada cuántas horas, primera dosis y fin). Las dosis salen de la hora
  local de la primera y de ese intervalo (`MedicationSchedule`, función pura). "Ya se la di" marca la que toca; se puede
  marcar cuando falta menos de medio intervalo, para que un toque doble no marque dos. Una dosis que pasó sin marcar
  queda así: no se sabe si se dio.
- **Avisos por dosis:** a la hora de cada dosis no marcada, sin aviso previo ni seguimiento. Como iOS admite 64 avisos,
  se programan hasta 30 dosis y el resto queda para vacunas y cuidados. En Android la alarma no es exacta (D28), así que
  el aviso puede demorar.
- **Historial médico, síntomas, y celo y gestación** son la misma entidad (`HealthEvent`) con distinto tipo. El celo no
  se ofrece a los machos.
- **Comida** es una ficha fija dentro de la mascota. El total del día solo se calcula si la cantidad empieza con un número.
- **Documentos** guardan fotos y, si se anota, el vencimiento: se destaca en Mascota desde un mes antes, sin aviso del
  sistema.
- **Alergias y condiciones** se ven en el carnet y en la ficha en PDF, donde se pueden desmarcar.
- Las especies sin vacunas en el catálogo tienen en Cartilla un álbum de cuidados hechos y visitas.
- El respaldo pasa al formato 2: una versión anterior de la app no lo abre y pide actualizar.

### D68. Tema oscuro e idioma `[Decidido por Gonzalo]`
Ajustes → Apariencia: tema automático, claro u oscuro; idioma automático, español o inglés. Cómo quedó hecho `[Propuesta]`:
- Los tokens tienen un juego oscuro (`DarkBestIdColors`). Correas, placas, dibujos y stickers no cambian de noche.
- El inglés está en `values-en`. En automático, un teléfono en otro idioma ve la app en español.
- Lo que escribió la persona no se traduce. Los nombres del catálogo de vacunas sí (`VaccineCatalog.nameIn`): en la
  base y en el respaldo siguen en español.
- La política de privacidad, los términos y las fichas de las tiendas siguen solo en español.

### D65. Identidad visual: la placa del collar `[Decidido por Gonzalo]`
Reemplaza los colores, la letra y los botones del prototipo (secciones 6 y 7). La acción principal es una placa con
ojal; los títulos usan Paytone One; cada especie tiene su retrato y sus colores, y "Otro" es un dinosaurio. La
Bienvenida mantiene las tres páginas de D46, cada una con una mascota, y las acciones pasan a una cuarta pantalla,
"Empieza con tu mascota". Los textos siguen D64: no prometen la lectura con foto.
Hecho: tokens, fuentes, componentes base, retratos, Bienvenida, Inicio con la placa y Cartilla como álbum de stickers.
Estos dos reemplazan a `CountdownRing` y `TimelineItem` (D43). También el ícono de la app (la placa mitad gata, mitad
perro), conejo, pez y tortuga como especies propias, y la barra de abajo con el botón "+" al centro.
Una dosis atrasada deja de mostrarse como pendiente cuando la misma vacuna se registra con una fecha posterior.
Los retratos salen del dibujo de la propuesta, convertidos a vectores. Paytone One (Google Fonts) es SIL OFL 1.1.

### D66. Ingreso con Google, Apple o como invitado, solo local `[Decidido por Gonzalo]`
Cambia D61 en una parte: esta versión incluye el ingreso, pero las mascotas siguen guardándose solo en el teléfono.
Entrar es opcional y eliminar la cuenta no borra las mascotas. También quedan aprobados el tema oscuro y el cambio
de idioma en Ajustes (D68).

Servicio de cuentas: **Firebase Auth** `[Decidido por Gonzalo]`. Cómo quedó hecho `[Propuesta]`:
- Se llama por REST con Ktor desde código común (`FirebaseAccounts`), sin el SDK de Firebase Auth.
- En el teléfono solo quedan el ID, el nombre, el correo y el proveedor. No se guardan tokens: como nada se
  sincroniza, no hacen falta. Por eso, para eliminar la cuenta se pide entrar una vez más.
- iPhone: Apple y Google. Android: solo Google, porque Apple ahí necesita una página web y un servidor propios.
- "Borrar todos los datos" cierra la sesión pero no elimina la cuenta: eso se pide en Tu cuenta.
- En Android, `res/raw/keep.xml` conserva los datos de Firebase que se leen por nombre: sin eso, el build de release
  los quita y el botón no aparece.
- Si Firebase no está configurado (falta el ID de cliente de Google en `google-services.json` o en
  `GoogleService-Info.plist`), los botones no aparecen y la app funciona como invitado. Pasos en `CUENTA.md`.

## 2026-12-15 · Mejoras del MVP

### D64. Textos que no prometen la lectura con foto `[Decidido por Gonzalo]`
Sale del análisis del MVP (`docs/analisis/2026-12-14-mvp.md`, UX A1, A3, A4 y C1). Mientras no haya M3b:
"Empezar con su cartilla" pasa a "Empezar con las fotos de su cartilla" (ícono de imagen, no de cámara) y
"Empezar sin cartilla" a "Empezar sin fotos". La captura explica que las fotos se guardan para copiar los datos
mirándolas, y "Prefiero llenarla a mano" pasa a "Seguir sin fotos". "Está al día" pasa a "no tiene nada vencido".
"Próxima" pasa a "Próxima dosis", con la ayuda de que sin esa fecha no hay aviso. Si los avisos nunca se pidieron
(se tocó "Ahora no"), Inicio, Salud y Ajustes lo dicen y ofrecen "Activar avisos". Restaurar un respaldo también
pide el permiso. Con M3b se puede volver a "Empezar con su cartilla" y a la cámara.

## 2026-12-14 · Guardado, avisos y planes

### D61. Las mascotas se guardan solo en el teléfono en el MVP `[Decidido por Gonzalo]`
Confirma la sección 2 ("Datos"). Sin Firestore, sin cuenta y sin login: Firestore obligaría a iniciar sesión, a
borrar la cuenta desde la app (Apple y Google), a reglas de seguridad, a cambiar la política y a un costo que
crece con los usuarios. El cambio de teléfono lo cubre el respaldo en archivo, también entre Android e iOS. El
esquema ya trae UUID, `updatedAt` y `deletedAt` (sección 9), así que la sincronización en la nube se puede sumar
después sin rehacer la base. Si llega, va como función de pago (D63).

### D62. Avisos locales, sin notificaciones push `[Decidido por Gonzalo]`
Los avisos de vacunas y cuidados los programa el teléfono (AlarmManager en Android, UNUserNotificationCenter en iOS,
sección 11): llegan sin internet, sin cuenta y aunque Firebase falle. No se agrega Firebase Cloud Messaging en el
MVP: no hay servidor que origine avisos y sumaría la llave APNs, filas en Data safety y en la privacidad de App
Store y otro permiso. Se vuelve a evaluar si llega la nube o el compartir con la familia. Firebase queda solo con
Crashlytics (D48) y, con M3, Firebase AI Logic (D57).

### D63. Lanzamiento gratis; plan de pago con RevenueCat después de la beta `[Decidido por Gonzalo]`
El cobro sigue fuera del MVP (sección 2). Orden: beta gratis con 10 dueños, lanzamiento público con la lectura con
foto (D60) gratis o con un límite generoso, y "BestID Plus" cuando haya algo que justifique pagar (nube o familia).
Propuesta, por validar con la beta:

| Gratis | BestID Plus |
|---|---|
| 1 o 2 mascotas | Mascotas ilimitadas |
| Vacunas a mano, cuidados, peso y gráfico | Lo mismo |
| Avisos completos | Lo mismo |
| Ficha en PDF y respaldo en archivo | Respaldo automático en la nube y cambio de teléfono sin archivo |
| Unas 3 lecturas con foto al mes | Lecturas ilimitadas |
| — | Compartir con la familia, ficha con enlace o QR, más adelante citas y medicamentos |

Los avisos nunca se cobran: son el motivo de la app y tocan la salud de la mascota. El límite natural es la
lectura con foto, porque cada una cuesta en Gemini. Se implementará con RevenueCat (`purchases-kmp`). Antes de
cobrar: acuerdo de apps de pago en App Store Connect, perfil de pagos de Google Play con datos de Perú, productos
en las dos tiendas, verificar precios de RevenueCat y precios de mercado en Perú, y actualizar privacidad y
términos.

## 2026-12-14 · Lanzamiento público

### D60. El lanzamiento público espera la lectura con foto `[Decidido por Gonzalo]`
Precisa D57. La beta cerrada (TestFlight y prueba interna de Google Play) arranca con 0.6.0 y la carga a mano.
Las fichas públicas de App Store y Google Play salen cuando M3b pase la prueba de 10 cartillas (exactitud por campo
≥ 85 % y 0 datos inventados): la lectura con foto es el diferenciador, y sin ella BestID se parece a cualquier otra
app de recordatorios. Si la prueba no alcanza, se vuelve a decidir: otro proveedor (opción B), escaneo como beta o
salir sin lectura.

## 2026-12-13 · Ficha de salud, Ajustes y ramas

### D59. Sin ramas `release/` hasta la primera versión pública `[Decidido por Gonzalo]`
Reemplaza a D50. La app todavía no está en las tiendas, así que las ramas de trabajo hacen PR directo a `main`.
El tag `v0.6.0` se pone al publicarla. Si después hace falta mantener dos versiones a la vez, se vuelve a D50.

### D58. La ficha en PDF incluye los cuidados y el peso `[Decidido por Gonzalo]`
Cambia las casillas de D34. La ficha es el reporte de salud de la mascota: suma una tabla de desparasitaciones y
otros cuidados (cuidado, última vez, próxima) y "Historial de peso" pasa a estar marcado por defecto. Todo se puede
desmarcar. "Nombre del tutor" sigue sin marcar y la dirección nunca va. El encabezado del PDF pasa de "Ficha de
vacunas" a "Ficha de salud". Una sección sin datos no aparece.

## 2026-12-07 · Cierre de pendientes de 0.6.0

### D56. Los commits viejos con atribución de IA se quedan como están `[Decidido por Gonzalo]`
COD-07: 63 commits del 13 y 14 de noviembre llevan `Co-Authored-By: Claude`. No se reescribe `main`: cambiaría
todos los hashes, obligaría a un force-push en `main` y en `release/0.6.0` y rompería los otros clones. Desde
entonces ningún commit ni PR lleva atribución de IA.

### D57. Lectura de la cartilla con Firebase AI Logic + Gemini `[Decidido por Gonzalo]`
Cierra D4 y D29 con la opción A de `docs/M3-LECTURA.md`: una implementación de `CardReader` por plataforma con el
SDK de Firebase AI Logic (Android en Kotlin, iOS en Swift), App Check (Play Integrity y App Attest) y la cola sin
internet de la sección 4. Antes de escribir O3 y O4 se corre la prueba de 10 cartillas
(`tools/m3-eval/`): exactitud por campo ≥ 85 % y 0 datos inventados. Si no alcanza, se prueba otro proveedor
(opción B) o el escaneo sale como beta. M3b no entra en 0.6.0: esta versión sale con la carga a mano.
Hace falta de Gonzalo: las 10 cartillas con su resultado correcto en `testdata/private/`, la clave de la Gemini
API en `local.properties`, el nivel de pago con tope de gasto y llevar a la asesoría legal que las fotos salen del
teléfono para leerse.

## 2026-12-01 · Pendientes de la auditoría que no necesitan dispositivo

### D54. Sin `AppResult`/`DataError` común `[Propuesta]`
ARQ-03 pide un resultado común para los errores de datos. BestID no tiene red: todo pasa por Room, DataStore y
archivos locales. Por eso cada caso de uso devuelve su propio resultado sellado, con los errores que la pantalla sabe
mostrar (`SavePetResult`, `ImportResult`, `VaccineError`…). Un `DataError` común solo agregaría casos que no pasan.
Se revisa cuando `CardReader` tenga implementación (M3): la lectura sí tiene errores de red, de cuota y de
respuesta inválida, y ahí conviene un resultado común para la lectura.

### D55. Medidas de rendimiento por release `[Propuesta]`
PERF-01: cada release anota su tamaño y su arranque en frío en `docs/RENDIMIENTO.md`, para notar a tiempo si algo
lo empeora. El tamaño se mide al compilar; el arranque, en la sesión de pruebas en dispositivo.

## 2026-11-26 · Arreglos de la auditoría KMP

Ver `docs/auditorias/2026-11-26-base-kmp.md`.

### D48. Firebase Crashlytics para errores `[Decidido por Gonzalo]`
Reemplaza a D12 (Sentry) y precisa D4: la app usa Firebase solo para Crashlytics (proyecto `bestid-c931a`). Los datos de la mascota siguen solo en el teléfono; la lectura de la cartilla se sigue decidiendo aparte (D29).
- Android: firebase-bom 35.2.0 + `firebase-crashlytics` en `androidApp`; plugins `com.google.gms.google-services` 4.6.0 y `com.google.firebase.crashlytics` 3.0.8 (verificados en Google Maven el 26/11/2026, probados con AGP 9.5 en Cazadores). Se aplican solo si existe `androidApp/google-services.json`; si falta, Gradle avisa y compila sin Crashlytics.
- iOS: `firebase-ios-sdk` 13.2.0 por SPM (producto `FirebaseCrashlytics`), fases "Copy GoogleService-Info.plist" y "Upload dSYM to Crashlytics" (solo Release). Sin el plist, Xcode avisa y la app no arranca Firebase.
- Debug no recolecta: meta-data `firebase_crashlytics_collection_enabled` en `false` (Android) y sin `FirebaseApp.configure()` con `DEBUG` (iOS). El crash de prueba solo se compila con `-PcrashlyticsTestCrash=true` o `-DCRASHLYTICS_TEST_CRASH` (`docs/CRASHLYTICS.md`).
- Solo fatales: la app no tiene red ni errores esperados que valga la pena reportar. Si un día hace falta, una interfaz `CrashReporter` en `platformModule` (OBS-01).
- Límite en iOS: el framework de Kotlin es estático; un crash de Kotlin llega como `SIGABRT` con la pila nativa. `setUnhandledExceptionHook` deja además la traza en el log del sistema (OBS-03).
- Privacidad: la política, Data safety, la privacidad de App Store, `PrivacyInfo.xcprivacy` y el texto de Ajustes declaran el informe de fallos (sin datos de la mascota ni de la persona).

### D49. iPad y tablets en 0.6.0 `[Decidido por Gonzalo]`
Se mantiene iPad (`TARGETED_DEVICE_FAMILY = "1,2"`). El contenido de las pantallas, la barra superior, la barra inferior y los botones al pie tienen un ancho máximo de 720 dp centrado (`BestIdSizes.contentMaxWidth`, `Modifier.centeredMaxWidth()` en los scaffolds del design system); en un teléfono no cambia nada. Las listas siguen en una columna. GIT-07 pide que iPad vaya en su propia release: 0.6.0 es la primera que se envía a revisión del App Store, así que no hay una versión publicada sin iPad. Antes de enviarla: prueba en iPad (letra grande, horizontal, Stage Manager) y capturas de iPad 13".

### D50. Ramas `release/X.Y.Z` y tags desde 0.6.0 `[Reemplazada por D59]`
Se adopta el flujo de la base (GIT-01..03): `main` solo recibe releases cerradas, con tag `vX.Y.Z`; la release abierta es `release/0.6.0` (creada desde `main`, su primer commit sube la versión) y las ramas de trabajo hacen PR a ella. El tag `v0.5.0` marca la beta que está en TestFlight (build 3).

### D51. R8 activo en el release de Android `[Propuesta]`
El release de Android pasa a `isMinifyEnabled = true` y `isShrinkResources = true` (TRP-01). Room, Koin, kotlinx.serialization y Navigation traen sus reglas; DataStore y Crashlytics van en `androidApp/proguard-rules.pro`. El APK baja de 16,9 MB a 7,0 MB. Se probó el release minificado (firmado con la llave de debug solo para instalarlo) en la tablet de prueba en horizontal con `.maestro/smoke.yaml`: bienvenida, primera mascota, Inicio, Ajustes y Licencias. Tras cambiar dependencias hay que repetir esa prueba antes de subir un build.

### D52. Listas en una columna en tablets `[Propuesta]`
TAB-01 pedía dos columnas si en iPad o tablet las listas se veían vacías. Con el ancho máximo de 720 dp (D49), en la tablet en horizontal la columna se ve completa, así que se quedan en una columna. Se revisa si alguien que lo pruebe lo pide.

### D53. Transiciones al entrar a una pantalla y al cerrar hojas `[Propuesta]`
Completa D47. En Android, el detalle de vacuna, los formularios y Ajustes entraban con el fundido de 700 ms que trae Navigation, en el que se ven las dos pantallas encimadas; ahora usan el eje horizontal de Material (sale en 90 ms, entra en 210 ms, desplazamiento de 1/12 del ancho). En iOS se mantiene el "push" de Navigation (`PushTransitions`, por plataforma). Las hojas inferiores (confirmar, opciones y mascotas) se cierran con su animación antes de correr la acción del botón; antes desaparecían de golpe. El texto de cada licencia se despliega con animación.

## 2026-11-23 · Bienvenida en tres páginas y transiciones

### D46. Bienvenida (O1) en tres páginas `[Decidido por Gonzalo]`
Cambia O1 de la sección 4: en lugar de una sola pantalla, tres páginas deslizables con indicador. 1) Qué es: "La cartilla de tu mascota, siempre a la mano". 2) Qué guarda: vacunas, desparasitaciones y peso, sin internet, ficha en PDF. 3) Avisos, con un aviso de ejemplo, y las acciones de siempre ("Empezar con su cartilla", "Empezar sin cartilla", "Tengo un respaldo"). Las dos primeras tienen "Siguiente" y "Saltar" (va a la tercera). Se muestra siempre que no hay mascotas, también después de "Borrar todos los datos". No promete la lectura automática de la cartilla (D29).

### D47. Transiciones `[Propuesta]`
Entre pestañas, fundido corto (sale en 90 ms y la nueva entra en 210 ms), sin desplazamiento: el predeterminado de Navigation en iOS es el "push" con sombra, pensado para entrar a un detalle. Los formularios y detalles mantienen el predeterminado de cada plataforma. La barra inferior no muestra el recuadro de pulsación: la respuesta es el fondo de la pestaña, que aparece con un fundido.

## 2026-11-23 · ID de la app

### D45. ID de la app `com.nekodojo.bestid` `[Decidido por Gonzalo]`
Reemplaza a D11 (`com.bestid.app`). Es el `applicationId` de Android, el `BUNDLE_ID` de iOS y el prefijo de la tarea en segundo plano de iOS (`com.nekodojo.bestid.refresh`). El paquete de Kotlin y el `namespace` de Android siguen siendo `com.bestid.*`, así que en `adb` la actividad se nombra completa: `com.nekodojo.bestid/com.bestid.app.MainActivity`. Las apps con el ID anterior no se actualizan: son otra app.

## 2026-11-20 · Pulido visual

### D44. Pulido visual sobre la base del prototipo `[Decidido por Gonzalo]`
Cambia la sección 7 y las decisiones 1 y 3 de la sección 6, sin tocar la paleta, la fuente ni la navegación: las tarjetas de superficie usan una sombra suave en lugar del borde de 2 dp, el durazno marca solo el dato dudoso (franja o chip con "!"), hay componentes nuevos (`DateTile`, `CountdownRing`, `TimelineItem`, `ProgressRow`) e Inicio, Cartilla y el carnet se reordenan. Diseño completo en `docs/superpowers/specs/2026-11-20-pulido-visual-design.md`.

## 2026-11-19 · Auditoría UX/UI

Ver `docs/ux-audit-2026-11-19.md`.

### D41. "Deshacer" de 10 segundos `[Propuesta]`
La sección 4 pedía el snackbar "Deshacer" durante 5 segundos. Se sube a 10 s (`UNDO_DURATION_MS`): con TalkBack o VoiceOver, 5 s no alcanzan para llegar al botón (WCAG 2.2.1). El snackbar se muestra también sobre la Bienvenida, para poder deshacer el borrado de la última mascota.

### D42. Salir sin guardar `[Propuesta]`
Los formularios (mascota, vacuna, fotos de la cartilla, cuidado, peso) preguntan "¿Salir sin guardar?" con la X o el gesto atrás cuando la persona ya cambió algo. `FlowScaffold(confirmDiscard = …)` lo resuelve en un solo lugar. Para el gesto atrás en código común se usa `navigationevent-compose` (`NavigationBackHandler`), el reemplazo de `BackHandler`, que Compose Multiplatform 1.12 marca como deprecado. La misma versión (1.1.0) ya venía con navigation-compose; ahora se declara en el catálogo.

### D43. Letra grande: lo que va lado a lado se apila `[Propuesta]`
Desde una escala de fuente de 1,3 (`LARGE_FONT_SCALE`), `ListRow` pone la etiqueta sobre el valor, las tarjetas de Inicio se apilan (`AdaptivePair`) y la hora de los avisos se escribe (`TimeInput`) en lugar del reloj. Así se cumple la regla 2 (texto al 200 % sin cortes) sin partir palabras.

## 2026-11-14 · M5

### D37. Errores sin cerrar la app `[Propuesta]`
Si la base no se puede leer (por ejemplo, disco lleno), Inicio, Cartilla, Salud, Mascota y el detalle de la vacuna muestran "No pudimos cargar los datos" con "Reintentar" (`Retry` en `core/ui`), en lugar de cerrar la app. Si guardar falla, el formulario sigue abierto con "No pudimos guardar los cambios". Si importar una foto falla, se cuenta como foto que no se pudo abrir.

### D38. Herramientas de prueba solo en debug `[Propuesta]`
Cumple D26: "Probar aviso en 1 minuto" y el catálogo de componentes se ven en Ajustes solo en compilaciones de debug (Android `FLAG_DEBUGGABLE`, iOS `Platform.isDebugBinary`), no en la beta ni en la tienda. `DebugTestReminderReceiver` ya vivía solo en el APK de debug.

### D39. Accesibilidad y reglas comprobadas en pruebas `[Propuesta]`
- `AccessibilityUiTest` (simulador iOS): con el texto al 200 %, en Bienvenida, Nueva mascota, las 4 pestañas, Ajustes y Respaldo ningún texto queda cortado y todo lo tocable mide 48 × 48 dp o más.
- `.github/scripts/check-rules.sh` (CI y local): sin colores ni tamaños sueltos fuera del design system, ningún estilo bajo 13 sp, sin textos escritos en el código, sin logs, sin `google-services.json` ni `testdata/private` en el repositorio y ningún feature importando otro.
- Queda manual: probar con TalkBack y VoiceOver en teléfonos reales (`docs/BETA.md`).

### D40. Beta y tiendas `[Propuesta]`
- **Android:** firma de subida leída de `local.properties` o de variables de entorno (nunca en el repositorio). `versionCode` se pasa con `-Pbestid.versionCode`. Sin R8 en la beta: Room, Koin y kotlinx.serialization necesitan reglas que se validan aparte.
- **iOS:**
  - El bundle es exactamente `com.bestid.app`. La plantilla le agregaba el `TEAM_ID`, lo que habría impedido usar el ID de D11.
  - Versiones en `Config.xcconfig`.
  - `PrivacyInfo.xcprivacy` sin rastreo ni recopilación.
  - `ITSAppUsesNonExemptEncryption = NO`.
- **Fichas y política:** borradores en `docs/store/` y `docs/legal/politica-de-privacidad.md`. La política sigue `[Pendiente]` de asesoría legal (sección 14).
- **Métricas:** el criterio de M5 pide "métricas de la sección 16 registrándose", pero la sección 16 y D5 deciden no usar analítica. Durante la beta se miden a mano (`docs/BETA.md`). Si Gonzalo quiere métricas automáticas, se agrega PostHog con un ID aleatorio, sin datos personales.
- **Sentry** sigue fuera hasta tener el DSN (D12).

## 2026-11-14 · M4

### D34. Qué incluye la ficha en PDF: se sigue el prototipo `[Propuesta, revisar]`
Casillas por defecto cambiadas en D58.
La sección 12 permite incluir propietario y dirección si se marcan. El prototipo (captura 14) es más estricto y es lo que se implementó: la dirección **nunca** va en la ficha, solo se puede marcar el nombre del tutor. Casillas: "Vacunas con lote y fecha" y "Fotos de la cartilla" marcadas; "Historial de peso" y "Nombre del tutor" sin marcar. Cumple el criterio de M4 (sin dirección por defecto).

### D35. Reprogramar todos los avisos al arrancar `[Propuesta]`
Android Auto Backup y la restauración del iPhone traen la base con la tabla `scheduled_notifications`, pero no las alarmas del sistema. Con la sincronización por diferencia (D24), el teléfono nuevo creería que los avisos ya están programados. Por eso la primera sincronización de cada arranque cancela y vuelve a programar todo (máximo 50 avisos); las siguientes siguen siendo solo la diferencia.

### D36. Respaldo, PDF y Ajustes: detalles técnicos `[Propuesta]`
- **Formato del respaldo:** `manifest.json` (versión del formato 1, fecha, versión de la app), `data.json` con todas las entidades (también las borradas, sin los avisos programados) y `photos/`. El JSON es propio del respaldo, no de la base: fechas ISO, instantes en milisegundos y enums por nombre. Un respaldo de una versión de formato más nueva se rechaza con un mensaje para actualizar la app.
- **Zip:** okio solo lee zips, así que se escribe con un escritor propio sin compresión (las fotos ya son JPEG) y se lee con okio, que también abre un zip vuelto a comprimir en una computadora. Probado contra `java.util.zip`.
- **Importar:** combina por ID y gana el `updatedAt` más reciente; los tipos escritos a mano y las fotos entran solo si faltan. Solo se aceptan fotos `photos/<id>.jpg`, para que un zip manipulado no escriba fuera de esa carpeta. No borra nada del teléfono.
- **Exportar e importar** usan la hoja de compartir del sistema y el selector de archivos en ambas plataformas `[Decidido por Gonzalo]`. La Bienvenida tiene "Tengo un respaldo" para importarlo en un teléfono nuevo.
- **Auto Backup de Android:** base, fotos y preferencias; la caché queda fuera.
- **PDF:** el diseño (A4, encabezado, tablas que repiten su encabezado al cambiar de página, pie en cada página, fotos a página completa) es código común y probado; cada plataforma solo dibuja (`PdfDocument`, `UIGraphicsPDFRenderer`). Usa la fuente del sistema, no Nunito.
- **Hora de los avisos:** selector de hora de Material 3 (común), reloj de 12 horas.
- **Privacidad y Acerca de:** texto provisional; el texto legal sigue `[Pendiente]` de asesoría (sección 14).
- **Ajustes** pasa a `feature/settings` y la ficha a `feature/share`. "Probar aviso" y el catálogo siguen en "Herramientas de prueba" hasta M5 (D26).

## 2026-11-13 · M3

### D33. CI solo con Android en Linux `[Decidido por Gonzalo]`
El CI compila el APK y corre `./gradlew allTests` (JVM y host de Android). Las pruebas en el emulador Android (procesado de fotos y avisos) y en el simulador de iOS (pruebas comunes, flujo de UI, compilación con Xcode y apertura de la app) se corren en local antes de cada hito. Los scripts siguen en `.github/scripts/`.
Para ahorrar minutos, el CI corre solo en PRs que cambian código de la app (filtro `paths:`; no en cambios de docs ni de `iosApp/`) o a mano desde Actions. Un push nuevo al PR cancela el build anterior, el job tiene un tope de 30 min y el APK se guarda 3 días.

### D29. M3 con fotos y sin lectura automática (opción C) `[Decidido por Gonzalo]`
Sin Firebase por ahora (D4), M3 hace todo lo que no depende de la tecnología de lectura: `ImagePicker`, `ImageProcessor`, guardado de fotos, Bienvenida (O1), fotos de la cartilla (O2), foto del sticker, foto de la mascota y visor. Quedan para cuando se elija la lectura: Leyendo (O3), Revisar lectura (O4), la cola sin internet y la hoja C4.
- Criterio de terminado ajustado: *con las fotos de la cartilla de Lilith, se registran sus 2 vacunas a mano viendo la foto; las fotos quedan en el detalle de cada vacuna y la foto de Lilith en su carnet, en ambas plataformas y sin internet.*
- `CardReader` queda declarado en el dominio, sin implementación.
- "Empezar con su cartilla" (O1) pide primero nombre y especie (sin lectura no hay de dónde sacarlos), luego las fotos y luego el formulario de vacuna con las páginas arriba. El botón dice "Empezar con su cartilla" y no "Escanear su cartilla" porque todavía no se escanea.
- "Agregar vacuna" abre las fotos de la cartilla, con "Prefiero llenarla a mano" para seguir sin fotos. Eso reemplaza la hoja C4 mientras no haya lectura.

### D30. Almacenamiento de fotos `[Propuesta]`
- Tabla `photos` (base v3, migración automática 2→3 probada). Una foto no se edita: se crea o se borra, por eso no lleva `updatedAt` ni `deletedAt` (excepción a la regla 8, igual que `Photo` en la sección 9).
- Archivo `photos/<id>.jpg` en el directorio privado (Android `filesDir`, iOS Application Support) y en la base solo la ruta relativa. Las pantallas pasan esa ruta a Coil y un `Mapper` la resuelve a la absoluta, que en iOS cambia entre instalaciones.
- La foto de la mascota también va en `photos`; `Pet.photoPath` guarda su ruta relativa.
- Las fotos se procesan y guardan apenas se eligen. Al abrir la app, `CleanUpPhotos` borra las que nadie usa (ni una vacuna ni una mascota) con más de 24 h; las de registros o mascotas borrados se conservan para poder restaurarlos y para el respaldo.

### D31. Permisos de cámara y fotos `[Propuesta]`
- Android: la app no declara el permiso de cámara, así `TakePicture` abre la cámara del sistema sin pedirlo. La galería usa el selector de fotos del sistema, que no pide permisos.
- iOS: la cámara pide permiso con el texto de `NSCameraUsageDescription` en español. La galería usa `PHPickerViewController`, que no pide permiso de fotos. Si se niega la cámara, la pantalla muestra una tarjeta con enlace a Ajustes y la galería sigue disponible.
- Las fotos se guardan sin metadatos: `ImageProcessor` vuelve a codificar el JPEG, así que no queda la ubicación.

### D32. Prueba del procesado de fotos en el emulador `[Propuesta]`
`Bitmap` y `ExifInterface` no existen en la JVM. `core/platform` tiene pruebas de dispositivo (`androidDeviceTest`) que se corren en local con un emulador o teléfono conectado (`./gradlew :core:platform:connectedAndroidDeviceTest`, ver D33): rota según EXIF, reduce a 2000 px, conserva fotos chicas, quita la ubicación y rechaza lo que no es imagen. En iOS, el flujo de UI del simulador pasa fotos generadas por el `ImageProcessor` real.

## 2026-11-13 · M2

### D22. Salud muestra cuidados, no vacunas `[Decidido por Gonzalo]`
El prototipo lista la vacuna de leucemia dentro de Cuidados. En la app, Cuidados muestra solo desparasitaciones y otros cuidados; las vacunas siguen en Cartilla. Los avisos cubren ambos, e Inicio muestra lo que venga antes (vacuna o cuidado).

### D23. Permiso de avisos después del primer logro `[Decidido por Gonzalo]`
La pantalla O5 se muestra una sola vez: al guardar la primera vacuna con próxima fecha o el primer cuidado con aviso, y solo si el sistema todavía no preguntó. Si el permiso está denegado, Inicio y Salud muestran una tarjeta con enlace a los ajustes del sistema. O5 vive en `feature/onboarding`, que en M3 recibirá el resto del primer uso.

### D24. Sincronización de avisos `[Propuesta]`
- `ReminderEngine` (dominio, puro) calcula los avisos deseados: 7 días antes, 1 día antes y el mismo día a las 9:00, y "¿Ya le pusiste…?" a los 3 días; como máximo los 50 más cercanos.
- Una vacuna deja de avisar si hay un registro posterior de la misma mascota con algún tipo en común (ya se puso la siguiente dosis). Un cuidado se actualiza al cambiar su última fecha.
- `SyncReminders` compara con la tabla `scheduled_notifications` y solo agrega o cancela la diferencia. El ID del aviso incluye una firma del texto, así que renombrar la mascota reprograma.
- `ReminderCoordinator` sincroniza mientras la app está abierta, cuando cambian los datos o la hora preferida. En Android, `RescheduleReceiver` reprograma todo tras reiniciar o cambiar la hora; en iOS, `BGAppRefreshTask` cada ~12 h.
- Los textos de los avisos se arman en `core/platform` con Compose Resources al programarlos (regla 3).
- Hora preferida fija en 9:00 hasta que Ajustes (M4) permita cambiarla.

### D25. Cuidado sin aviso `[Propuesta]`
La última fecha y el intervalo son obligatorios solo si el aviso está activo: sin ellos no hay próxima fecha. Así se puede anotar un cuidado puntual sin aviso.

### D26. Herramienta de prueba de avisos `[Propuesta, se quita en M5]`
Ajustes tiene "Probar aviso en 1 minuto" para comprobar el criterio de M2 (llega con la app cerrada y tras reiniciar) sin esperar días. El aviso de prueba se guarda en DataStore y pasa por `SyncReminders` como los reales, así que también se reprograma al reiniciar. En el APK de debug, `DebugTestReminderReceiver` permite programarlo desde `adb`; `.github/scripts/android-reminders-e2e.sh` lo usa para probar en un emulador local.

### D28. Alarmas exactas antes de Android 12 `[Propuesta]`
Antes de Android 12, la ventana de una alarma no exacta es el 75 % del tiempo que falta: un aviso a 7 días podía llegar hasta 5 días tarde. En Android 8 a 11 se usa `setExactAndAllowWhileIdle`, que en esas versiones no pide permiso. Desde Android 12 sigue `setAndAllowWhileIdle` (sección 11), que el sistema entrega a lo más 1 hora después de la hora pedida.

### D27. Limitaciones conocidas de avisos `[Riesgo]`
Android puede retrasar varios minutos las alarmas no exactas en ahorro de batería, y algunas marcas (Xiaomi, Huawei, Oppo) las cortan si la app no está exenta de optimización de batería. iOS no garantiza el horario de `BGAppRefreshTask`. Ambos casos se revisan en la beta (M5).

## 2026-11-13 · M1

### D17. Módulo `core/ui` `[Propuesta]`
Los textos y formatos que comparten varios features (especie con concordancia "Gata", sexo, fechas "21 dic 2025" y dd/MM/aaaa, "1 día / 2 días", "N vacunas registradas", avatar por especie) viven en `core/ui`. Un feature no depende de otro y el design system no conoce el modelo, así que este es el único lugar común. Depende de `core/designsystem` y `core/model`.

### D18. Fotos fuera de M1 `[Decidido por Gonzalo]`
Foto de la mascota y foto del sticker se hacen junto con `ImagePicker` e `ImageProcessor` (cuando haya captura). Mientras tanto, el avatar provisional por especie. Peso y Salud quedan para M2; Inicio muestra el peso como "Sin registro".

### D19. Formulario de vacuna sin hoja C4 `[Propuesta]`
Sin escaneo (D4), "Agregar vacuna" abre directo el formulario a mano. La hoja "Escanear o a mano" (C4) vuelve cuando exista la lectura. Cada frasco del formulario tiene producto, lote, elaboración y vencimiento (el prototipo dibuja solo producto y lote; la sección 9 pide también las fechas para validar el vencimiento).

### D20. Pruebas de datos en la JVM `[Propuesta]`
`core/model`, `core/domain` y `core/data` agregan un target `jvm()` solo para pruebas: Room en memoria con el driver empaquetado corre en la JVM sin Android. `composeApp` tiene una prueba que verifica el grafo de Koin.

### D21. Catálogo de vacunas en el dominio `[Propuesta]`
Los nombres del catálogo semilla ("Calicivirus", "Tos de perreras"...) son datos de dominio, no textos de interfaz: se guardan en la base, van al PDF y al respaldo, y los valida el veterinario. Viven en `VaccineCatalog` (`core/domain`) y se insertan en la base la primera vez que se leen.


## 2026-11-13 · Kickoff y M0

### D16. Componentes alineados con el prototipo (`docs/design/`) `[Propuesta]`
Gonzalo pasó el prototipo: capturas de las 15 pantallas, el HTML de cada una y el HTML de los flujos, en `docs/design/`. Los componentes se ajustaron a él:
- Bordes de 2 dp; campos de 54 dp con etiqueta 16/800 y texto 17/700; botón principal con texto 18/800 y secundarios con 16/800.
- ChipToggle y ChipChoice son filas con casilla o círculo visible (alto 52, radio 18), no píldoras. Los Badge son píldoras 14/800 sin ícono.
- InfoCard con radio 28; ReviewField con ícono y "Revisa: …" en una línea; selector de mascota con avatar de 40 y nombre 18/800; botón de ícono circular con borde.
- Íconos de pestaña de contorno en ambos estados: casa, portapapeles con check, corazón y huella. Ajustes usa deslizadores.
- Avatar sin foto: el gato provisional del prototipo para gatos y la huella para el resto.

Diferencias que se mantienen a propósito:
- Botón principal de 58 dp (el documento) y no de 56 (el prototipo): gana el documento.
- Bordes de campos, chips y botones secundarios en `outlineStrong`, no en `line` ni `outline` (D2: contraste de 3:1).
- Texto no seleccionado del control segmentado en `ink` (D2).
- Display de 32 (el documento) y no de 30 (el prototipo).

### D1. Estructura multimódulo con `androidApp` separado `[Decidido por Gonzalo]`
El Android Gradle Plugin 9 ya no permite aplicar `com.android.application` y Kotlin Multiplatform en el mismo módulo. Se sigue la plantilla oficial de JetBrains y se separa el punto de entrada de Android. Gonzalo pidió además clean code, arquitectura multimódulo y adaptadores por plataforma.

```
/androidApp          punto de entrada Android (Application, MainActivity, manifiesto, ícono)
/composeApp          raíz de la UI compartida: App(), navegación entre pestañas, arranque de Koin,
                     MainViewController de iOS. Genera el framework "ComposeApp" para Xcode
/core/model          entidades y enums (sección 9). Kotlin puro + kotlinx-datetime
/core/designsystem   tokens, AppTheme, componentes con previews, íconos, fuente Nunito, catálogo
/core/navigation     rutas tipadas (@Serializable). Los features navegan solo a través de ellas
/feature/home        Inicio
/feature/cartilla    Cartilla
/feature/health      Salud
/feature/pet         Mascota
/build-logic         plugins de convención de Gradle (bestid.kmp.library, .compose, .feature)
/iosApp              proyecto Xcode
```

Reglas de dependencia:
- `feature/*` depende de `core/*`, nunca de otro feature.
- `core/designsystem` no depende de `core/model`: los componentes reciben textos y tipos de UI (por ejemplo `AvatarSpecies`), y cada feature traduce su modelo.
- `core/domain` (casos de uso, `ReminderEngine`, validaciones, **puertos** de plataforma), `core/data` (Room, repositorios, respaldo) y `core/platform` (**adaptadores** Android e iOS de los puertos) se crean en el hito que los necesita por primera vez (M1 y M2), no vacíos en M0.

Puertos y adaptadores: las interfaces de la sección 8 (`ImagePicker`, `NotificationScheduler`, `CardReader`, etc.) se declaran en `core/domain` como puertos. Sus implementaciones viven en `core/platform` (`androidMain` / `iosMain`) y se registran en Koin. `CardReader` en iOS se implementa en Swift (SDK de Firebase) y se inyecta desde `iOSApp.swift`.

### D2. Contraste: token `outlineStrong` y texto `ink` en el control segmentado `[Decidido por Gonzalo]`
- `outline` (#CDBF9F) sobre `surface` da 1,82:1. WCAG 1.4.11 pide 3:1 para el borde que delimita un control. Se agrega **`outlineStrong` = #A48C55** (3,25:1 sobre surface, 3,02:1 sobre bg) para los bordes de botón secundario, botón punteado, campos y chips. `outline` queda para separadores decorativos.
- `muted` sobre `track` daba 4,54:1. El texto no seleccionado del control segmentado usa `ink` (9,61:1); el seleccionado se distingue por fondo blanco y peso 800.
- Los pares usados se verifican en `ContrastTest` (commonTest del design system).

### D3. Ktor incluido `[Decidido por Gonzalo]`
Ktor queda en el catálogo de versiones (OkHttp en Android, Darwin en iOS) para la alternativa de servicio propio de la sección 10. En M0 no lo usa ningún módulo.

### D4. Solo datos locales y sin Firebase por ahora `[Decidido por Gonzalo]` · precisada por D48 (Crashlytics)
Los datos viven solo en el teléfono y la app no usa Firebase por ahora: ni Firebase AI Logic ni App Check. Antes de M3 hay que decidir cómo se lee la cartilla (o si el escaneo se pospone); hasta entonces la app funciona con registro a mano. `CardReader` sigue siendo la interfaz que aísla esa decisión.

### D5. Analítica: no por ahora `[Decidido por Gonzalo]`
La sección 16 queda en pausa. No se agrega PostHog ni otra herramienta.

### D6. Intervalo de cuidados: `intervalValue` + `intervalUnit` `[Decidido por Gonzalo]`
`CareTask.intervalDays` se reemplaza por `intervalValue: Int?` + `intervalUnit: IntervalUnit? (DAY, MONTH)`. Los meses se suman como meses de calendario (en M2, dentro de `ReminderEngine`).

### D7. Tipos escritos a mano desde la lectura `[Decidido por Gonzalo, se detalla en M3]`
El modelo devuelve `{"id": "custom", "label": "..."}`. Al confirmar en O4 se busca un `VaccineType` con la misma etiqueta normalizada; si no existe, se crea `custom:<uuid>`.

### D8. `ScanStatus` básico `[Propuesta, se revisa en M3]`
`PENDING`, `READING`, `DONE`, `FAILED`, `CANCELLED`.

### D9. Íconos: Material Symbols Rounded como vectores `[Decidido por Gonzalo]`
`material-icons-extended` de Compose Multiplatform está congelado en 1.7.3 y no trae Material Symbols. Se importan solo los SVG usados (paquete npm `@material-symbols/svg-400`, estilo rounded, peso 400) convertidos a vector XML en `core/designsystem/composeResources/drawable`. Licencia Apache 2.0 en `feature/settings/src/commonMain/composeResources/files/licenses/` (se ve en Ajustes → Licencias).

### D10. Fuente Nunito estática `[Propuesta]`
Google Fonts publica Nunito solo como fuente variable. Se generaron instancias estáticas 500, 700 y 800 con `fonttools varLib.instancer` para que el peso se vea igual en Android e iOS. Licencia OFL en `feature/settings/src/commonMain/composeResources/files/licenses/` (se ve en Ajustes → Licencias).

### D11. ID de la app `com.bestid.app` `[Decidido por Gonzalo]` · reemplazada por D45
Android `applicationId` y `BUNDLE_ID` de iOS. Reemplaza el valor por defecto `pe.<dominio>.bestid` de la sección 20.

### D12. Sentry fuera de M0 `[Decidido por Gonzalo]` · reemplazada por D48
Se agrega cuando Gonzalo tenga el DSN. Se leerá de `local.properties` o de un secreto de CI y quedará apagado si falta.

### D13. Versiones `[Propuesta]`
Últimas estables al 13/11/2026: Kotlin 2.4.21, Compose Multiplatform 1.12.2, Material 3 1.9.0 (la que fija el plugin de Compose 1.12.2), AGP 9.5.1, Gradle 9.9.1, Navigation 2.10.0, Lifecycle 2.11.0, Koin 4.2.2, Coroutines 1.11.0, Serialization 1.13.0, kotlinx-datetime 0.8.0, Ktor 3.6.1, Coil 3.6.3, Turbine 1.2.1, Room 2.8.5 (`androidx.room`, no `room3`), DataStore 1.3.0. `compileSdk` y `targetSdk` 37, `minSdk` 26 (Android 8.0) e iOS 15.3 como mínimo `[Decidido por Gonzalo]`.

### D14. Selector de fecha nativo detrás de un puerto `[Decidido por Gonzalo]`
La sección 7 pide el selector **nativo** de fecha. Se agrega a las interfaces de plataforma: `DatePicker` con adaptadores `DatePickerDialog` (Android) y `UIDatePicker` (iOS), en M1. `DateField` sigue siendo de solo lectura con `onClick`.

### D15. Datos de ejemplo en previews y catálogo `[Propuesta]`
Las previews y el catálogo de componentes (herramienta de desarrollo, se abre desde Ajustes) usan datos de ejemplo de `PreviewData`. No son textos de la app: las pantallas reales leen todo de Compose Resources.
