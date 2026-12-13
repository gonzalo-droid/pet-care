# Capturas de tienda y del README

Se sacan de la app real con datos de ejemplo (mascotas y personas inventadas), nunca con datos de alguien. Las
capturas de entrada y las imágenes finales no van a git (`docs/tienda/capturas/` y `docs/tienda/salida/` están en
`.gitignore`); el guion sí (`docs/tienda/guion.json`). Hechas por primera vez el 2026-12-07 para 0.6.0.

## 1. Datos de ejemplo
```bash
DEMO_BACKUP_OUT=/tmp/bestid-respaldo.zip ./gradlew :core:data:jvmTest --tests '*DemoBackup*' --rerun
```
`core/data/src/jvmTest/.../DemoBackup.kt` escribe un respaldo con Lilith (gata) y Toby (perro), 7 vacunas,
3 cuidados y 6 pesos, con fechas alrededor de diciembre de 2026. Si se sacan en otra fecha, ajusta las fechas para
que Inicio muestre algo "pronto".

## 2. Cargarlos en cada dispositivo
Usa simuladores y un emulador propios, no los de otras sesiones.
- **Android:** `adb push /tmp/bestid-respaldo.zip /sdcard/Download/bestid-respaldo.zip`, luego en la app:
  Bienvenida → Saltar → Tengo un respaldo → Importar respaldo → Downloads → el zip.
- **iOS (iPhone y iPad):** abre la app Archivos una vez y copia el zip en
  `~/Library/Developer/CoreSimulator/Devices/<udid>/data/Containers/Shared/AppGroup/*/File Provider Storage/`.
  En la app: Tengo un respaldo → Importar respaldo → Browse → On My iPhone (On My iPad) → el zip.

## 3. Barra de estado limpia
- iOS: `xcrun simctl status_bar <udid> override --time 9:41 --batteryState charged --batteryLevel 100 --cellularBars 4 --wifiBars 3 --operatorName ""`
- Android: `adb shell settings put global sysui_demo_allowed 1` y los `am broadcast -a com.android.systemui.demo`
  (`enter`, `clock -e hhmm 0941`, `battery -e level 100 -e plugged false`, `network -e mobile hide`,
  `notifications -e visible false`).

## 4. Pantallas
Inicio, Cartilla, Detalle de la vacuna "Defensor 3", Salud (Cuidados y Peso), Mascota y Compartir ficha, con Lilith.
Guárdalas en `docs/tienda/capturas/` como `ios-<x>.png` y `android-<x>.png` (los nombres del guion).

## 5. Generar
Con la skill `store-screenshots`:
```bash
node ~/.claude/skills/store-screenshots/scripts/build.js docs/tienda/guion.json
```
Sale en `docs/tienda/salida/`: Play 1080×1920 y gráfico 1024×500, iPhone 1206×2622 (obligatorio) y 1320×2868.
Las de iPad 13" (2064×2752) son capturas directas del simulador "iPad Pro 13-inch (M5)" en
`docs/tienda/salida/ipad/2064x2752/`: la skill no hace iPad todavía.

Las del README son las de iPhone reducidas a 1200 px de alto en `docs/screenshots/`.
