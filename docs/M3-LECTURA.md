# M3: cómo leer la cartilla (opciones para decidir)

**Decidido el 2026-12-07: opción A (D57).** El script de la prueba de 10 cartillas está en `tools/m3-eval/`.

Documento para tomar la decisión pendiente de D4 y D29 (sección 10 de `SYSTEM_DESIGN.md`). No cambia código.
Fecha: 2026-12-01. Las cifras de precios y las capacidades cambian seguido: lo marcado `[Verificar]` se confirma en
la documentación oficial el día que se decida.

## Qué tiene que hacer el lector

- Entender una cartilla peruana real: casillas marcadas, stickers de vacuna (con lote y vencimiento), sellos y
  fechas escritas a mano en formato día/mes/año.
- Devolver el JSON de la sección 10 con confianza por campo, y `null` con una nota cuando algo no se lee (regla 5:
  nunca inventar).
- Funcionar en Android y en iOS detrás de `CardReader`, que ya existe en el dominio sin implementación.
- Respetar la privacidad: hoy todo queda en el teléfono. Cualquier opción con servicio externo hace que las fotos
  salgan del teléfono, y eso cambia la política, Data safety y la privacidad de App Store.

## Lo que cambió desde D4

- **Firebase ya está en la app** (D48, solo Crashlytics, proyecto `bestid-c931a`). La opción de la sección 10 ya no
  suma Firebase desde cero: suma Firebase AI Logic y App Check al mismo proyecto.
- **App Check es obligatorio** para Firebase AI Logic. En Android usa Play Integrity, así que la app tiene que estar
  en Play (aunque sea en pruebas internas). En iOS usa App Attest.
- **Firebase AI Logic sigue sin SDK oficial para KMP**: tiene SDK para Android (Kotlin) y para iOS (Swift).
  `firebase-ai-kmp` sigue siendo una librería experimental de la comunidad. Por eso hay una implementación por
  plataforma detrás de `CardReader`, igual que los otros puertos de la sección 8.
- **Apple Foundation Models acepta imágenes** desde 2026 y corre en el teléfono. Pero solo existe en iPhone con
  Apple Intelligence, no en Android, y en Perú la mayoría usa Android.

## Opciones

| | A. Firebase AI Logic + Gemini | B. Servicio propio (Cloud Run) | C. En el teléfono | D. Posponer |
|---|---|---|---|---|
| Cómo | La app llama a Gemini con el SDK de Firebase de cada plataforma | La app sube las fotos a `POST /v1/scan`, que llama al proveedor (Gemini, Claude u otro) | ML Kit / Apple Vision (texto suelto) o Foundation Models (solo iPhone) | Sigue a mano, como hoy (D29) |
| Exactitud esperada | Alta: entiende casillas, stickers y letra a mano `[medir con las 10 cartillas]` | La del proveedor elegido; se puede cambiar sin publicar la app | Baja con OCR (no entiende casillas ni stickers); Foundation Models sin probar y solo en iPhone | No aplica |
| Sin internet | No: usa la cola sin internet (sección 4) | No: igual | Sí | Sí |
| Costo | Uso de Gemini, por imagen y por token de salida `[Verificar precio del modelo]`. Firebase AI Logic no cobra | Gemini u otro, más Cloud Run (casi nada con poco uso) | Gratis | Gratis |
| Trabajo | Medio: 2 implementaciones de `CardReader`, App Check, O3, O4 y la cola | Alto: lo de A, más un servidor que mantener y proteger | Medio, y el resultado no sirve como lector principal | Ninguno |
| Privacidad | Las fotos salen a Google. Hay que usar el **nivel de pago**: en el gratuito Google puede usar el contenido para mejorar sus productos `[Verificar por modelo]` | Las fotos pasan por el servidor propio (sin guardarse) y por el proveedor | Nada sale del teléfono | Nada sale |
| Riesgo | Cambiar el prompt o el modelo requiere publicar, salvo con Remote Config | Un servicio más que puede caerse y que cuesta aunque nadie lo use | Promete algo que no cumple | La app no se diferencia de una libreta |

## Recomendación

**A, con la prueba de 10 cartillas antes de construir las pantallas.** Por qué:

- Es la opción de la sección 10, y Firebase ya está en el proyecto.
- No hay servidor que mantener. `CardReader` deja la puerta abierta a B si la exactitud no alcanza o si se quiere
  cambiar de proveedor.
- C solo sirve como ayuda: avisar antes de enviar si la foto está borrosa o no tiene texto.
- Si la prueba sale mal, se pasa a D sin perder nada: la app ya funciona a mano.

## La prueba de 10 cartillas (antes de escribir O3 y O4)

1. Juntas 10 cartillas reales (perros y gatos, distintas veterinarias, al menos 3 con letra a mano difícil) y las
   pones en `testdata/private/` (regla 7, no van al repositorio).
2. Escribes a mano el resultado correcto de cada una (lo que una persona leería), en el mismo JSON de la sección 10.
3. `tools/m3-eval/eval.py` manda cada cartilla a 2 modelos con el prompt de la sección 10, con la clave de Gemini
   del proyecto. Por ejemplo, un Gemini Flash y un Gemini Pro.
4. Se mide por modelo:
   - **Exactitud por campo:** campos iguales al resultado correcto sobre el total.
   - **Inventados:** campos con valor cuando el correcto era `null`. Tiene que ser 0: es lo que rompe la regla 5.
   - **Dudosos bien marcados:** campos con error que el modelo marcó con confianza < 0,8.
   - Tiempo y costo por cartilla.
5. Umbral propuesto `[Propuesta]`: exactitud ≥ 85 % y 0 inventados. Si no se alcanza, se prueba con otro proveedor
   (opción B) o se lanza el escaneo como beta (sección 17).

## Lo que necesito de ti

1. Elegir la opción (A, B, C o D).
2. Si es A o B: las 10 cartillas en `testdata/private/` con su resultado correcto, y una clave de la Gemini API del
   proyecto `bestid-c931a` en `local.properties` (nunca en el repositorio).
3. Activar el nivel de pago de la Gemini API y poner un tope de gasto en Google Cloud.
4. Llevar a la asesoría legal (sección 14) que las fotos de la cartilla salen del teléfono para leerse.

## Fuentes

- Firebase AI Logic, plataformas soportadas: https://firebase.google.com/docs/ai-logic
- `firebase-ai-kmp` (comunidad, experimental): https://github.com/SeanChinJunKai/firebase-ai-kmp
- Precios de la Gemini API y uso de datos por nivel: https://ai.google.dev/gemini-api/docs/pricing
- Foundation Models con imágenes: https://developer.apple.com/documentation/foundationmodels/analyzing-images-with-multimodal-prompting
