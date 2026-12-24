# Pendientes de BestID

Tareas abiertas, por prioridad. Los IDs (`TAB-02`, `VER-01`…) son de la base KMP; el detalle y la evidencia están en
[auditorias/2026-11-26-base-kmp.md](auditorias/2026-11-26-base-kmp.md). Al cerrar una tarea, bórrala de aquí y
anota la decisión en `DECISIONS.md` si hubo una.

Se trabaja directo en `main` (D59). La beta cerrada con 0.6.0 sale cuando estén las de **Alta**. Las fichas públicas
de las tiendas esperan además lo de **Antes del lanzamiento público** (D60).

## Alta (antes de publicar 0.6.0)

- [ ] **Cuenta (D66):** activar Authentication en Firebase con Google y Apple, y probar en teléfonos reales. Mientras
  tanto los botones no aparecen. Pasos en [CUENTA.md](CUENTA.md).
- [ ] **Cuenta (D66), antes de publicarla:** subir la política de privacidad nueva, crear la página web para eliminar la
  cuenta que pide Google Play y actualizar los datos declarados en las dos tiendas.
- [ ] **Crashlytics:** el crash de prueba salió de Android e iOS el 2026-12-07 (respuesta 200 del servidor). Falta
  ver en la consola de Firebase que el panel se activó con los dos informes.
- [ ] **Asesoría legal (sección 14):** la política y los términos ya están publicados en
  https://nekodojo.app/apps/bestid/privacy y `/terms` sin revisión legal. Llevar también que con M3 las fotos de
  la cartilla saldrán del teléfono (D57).
- [ ] **TAB-02 — iPad en horizontal y con Stage Manager.** En vertical y con la letra más grande ya se revisó en el
  simulador de iPad Pro 13" (2026-12-07): contenido centrado a 720 dp, sin cortes. Girar el simulador necesita el
  permiso del panel de simuladores del escritorio.
- [ ] **SEC-04 — Respaldo de llaves:** completar la tabla de `docs/BETA.md` (sección 6).
- [ ] **Términos en nekodojo.app:** pasarlos al español y quitar el banner de cookies (va en el repo neko-dojo).
- [ ] **Unos 20 testers para Google Play:** una cuenta personal necesita 12 o más testers activos durante 14 días
  antes de poder publicar (análisis del 2026-12-14).
- [ ] **Versión 0.7.0 para TestFlight** con las mejoras del PR #24: avisos, textos de D64, PDF, "Hecho hoy",
  microchip (base v4) y "Sobre nosotros".

## Antes del lanzamiento público (D60)

- [ ] **M3 — Prueba de 10 cartillas** (D57): faltan de Gonzalo las cartillas con su resultado correcto en
  `testdata/private/m3/`, la clave de la Gemini API en `local.properties` y el nivel de pago con tope de gasto.
  Luego `python3 tools/m3-eval/eval.py`. Si pasa, M3b (lectura en la app) entra antes de publicar.
- [ ] **Catálogo de vacunas validado por un veterinario** (SYSTEM_DESIGN, sección 2 y asignación por especie de la
  sección de catálogo).
- [ ] **Marca BestID en INDECOPI** (SYSTEM_DESIGN, secciones 2 y 20), antes de que el nombre salga en tiendas.
- [ ] **Beta cerrada con 10 dueños** (M5): una semana sin errores bloqueantes. En Android hacen falta los ~20
  testers de arriba.

## Media

- [ ] **Capturas de "Compartir ficha":** la pantalla cambió (D58). Rehacer la 06 de las tiendas (Android, iPhone y
  iPad, ver `docs/store/CAPTURAS.md`) y `docs/screenshots/07-compartir.png` del README.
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
  - Lo nuevo de 0.7.0: "Activar avisos" en Inicio, Salud y Ajustes sin haber respondido al permiso; restaurar un
    respaldo y que pida el permiso; "Hecho hoy" con deshacer; microchip en el carnet y el PDF; actualizar desde
    0.6.0 con datos (migración de la base 3 → 4).
- [ ] **Consolas de las tiendas:** Play App Signing (SEC-03), Data safety (PUB-10) y privacidad de App Store
  (PUB-12) según `docs/store/` (ahora declaran los informes de Crashlytics).
- [ ] **TestFlight:** probar el build 3 en el iPhone (pestañas, onboarding, fechas, demora al escribir) e invitar a
  Joseth y Miguel.

## Decisiones abiertas (análisis del 2026-12-14)

- [x] Historial médico (cirugías, esterilización, visitas, alergias, condiciones): entra en esta versión (D67).
- [ ] Color por mascota: recomendado después de la beta.
- [x] Login: entra en esta versión, opcional y solo local (D66).
- [ ] Precio de prueba de BestID Plus: S/ 39.90 al año o S/ 6.90 al mes.

## Baja

- [ ] **BestID Plus con RevenueCat (D63):** después de la beta. Antes: acuerdos de pago en las dos tiendas,
  productos, precios verificados y privacidad y términos al día.

- [ ] **Flujo E2E en el CI:** hoy `.github/scripts/e2e.sh` corre local; en GitHub necesitaría un emulador (macOS
  o KVM), que gasta muchos minutos en un repo privado. Falta definir la estrategia antes de tocarlo.
