# Pendientes de BestID

Tareas abiertas, por prioridad. Los IDs (`TAB-02`, `VER-01`…) son de la base KMP; el detalle y la evidencia están en
[auditorias/2026-11-26-base-kmp.md](auditorias/2026-11-26-base-kmp.md). Al cerrar una tarea, bórrala de aquí y
anota la decisión en `DECISIONS.md` si hubo una.

Release abierta: `release/0.6.0` (D50). No se cierra hasta que estén las de **Alta**.

## Alta (antes de cerrar 0.6.0)

- [ ] **Firebase (D48):** apps Android e iOS `com.nekodojo.bestid` registradas en `bestid-c931a` y archivos en
  `androidApp/` e `iosApp/iosApp/` (2026-12-05; `assembleRelease` compila con ellos). Falta el crash de prueba en
  Android y en iOS (`docs/CRASHLYTICS.md`): el panel de Crashlytics se activa con el primer informe.
- [ ] **PUB-15 / NEK-01 / NEK-02 — Política, términos y descarga en neko-dojo:** páginas hechas en la rama
  `feat/bestid-pages` de neko-dojo (inicio, `privacy`, `terms`, `support`, `download` y la redirección de
  `/apps/bestid/descargar`). Falta publicarlas y la asesoría legal (sección 14) del texto de privacidad.
- [ ] **Correo de contacto:** confirmar `contacto@gondroid.dev` en `AppLinks.kt` o cambiarlo por uno de Nekodojo.
- [ ] **TAB-02 — Prueba en iPad** (letra grande, horizontal, Stage Manager) y **DOC-04 — capturas de tienda**,
  también las de iPad 13".
- [ ] **SEC-04 — Respaldo de llaves:** completar la tabla de `docs/BETA.md` (sección 6).
- [ ] **M3 — Elegir la tecnología de lectura de la cartilla** (D4, D29, sección 10) y hacer la prueba con 10
  cartillas reales. Opciones, recomendación y lo que hace falta de Gonzalo: [M3-LECTURA.md](M3-LECTURA.md).

## Media

- [ ] **COD-07 — Commits con atribución de IA.** 63 commits (13 y 14 nov.) llevan `Co-Authored-By: Claude`.
  Decidir si se reescribe `main` (repo privado, force-push) o se deja anotado.
- [ ] **AJU-05 en iOS:** cuando haya ficha pública, abrir `itms-apps://…/id<ID>?action=write-review` en lugar
  del aviso nativo (`ExternalActions.ios.kt`).
- [ ] **Pruebas en dispositivo (una sola sesión):**
  - Release de iOS, y Android en un teléfono real, con letra grande y modo avión (TST-09, PUB-02). El release
    de Android con R8 ya pasó el flujo de Maestro en la tablet de prueba (D51).
  - TalkBack y VoiceOver por el flujo principal (A11Y-04).
  - Negar cámara, galería y avisos y seguir usando la app (PERM-02).
  - Instalar el build nuevo encima del anterior con datos (PUB-04): en Android, que los avisos lleguen por los
    canales nuevos y desaparezca el canal viejo.
  - Hojas inferiores con teclado en iPhone (TRP-02).
  - Navegación por gestos y con 3 botones (TIE-03).
  - Que un aviso de prueba llegue en 1 minuto en Android.
  - Ver en un teléfono real las transiciones de D53 (entrar al detalle y a Ajustes, cerrar hojas).
  - Medir el arranque en frío de Android e iOS y anotarlo en `docs/RENDIMIENTO.md` (PERF-01, D55).
- [ ] **DOC-03 — Capturas reales en el README:** hoy muestra el prototipo. Se sacan del simulador y del emulador
  (skill `readme-format`) junto con las de tienda (DOC-04).
- [ ] **Consolas de las tiendas:** Play App Signing (SEC-03), Data safety (PUB-10) y privacidad de App Store
  (PUB-12) según `docs/store/` (ahora declaran los informes de Crashlytics).
- [ ] **TestFlight:** probar el build 3 en el iPhone (pestañas, onboarding, fechas, demora al escribir) e invitar a
  Joseth y Miguel.

## Baja

- [ ] **Flujo E2E en el CI:** hoy `.github/scripts/e2e.sh` corre local; en GitHub necesitaría un emulador (macOS
  o KVM), que gasta muchos minutos en un repo privado. Falta definir la estrategia antes de tocarlo.
