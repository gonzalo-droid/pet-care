# Rendimiento por release

Una fila por release (D55, PERF-01). Sirve para notar a tiempo si una dependencia o un cambio hace la app más
pesada o más lenta. El tamaño se mide al compilar el release; el arranque en frío, en la sesión de pruebas en
dispositivo (`PENDIENTES.md`).

| Versión | APK release (R8) | AAB | IPA / app iOS | Arranque en frío Android | Arranque en frío iOS | Notas |
|---|---|---|---|---|---|---|
| 0.6.0 (build 4) | 7,0 MB | por medir | por medir | por medir | por medir | Con R8 (D51): antes pesaba 16,9 MB. APK sin firmar medido el 26/11 |

Cómo medir:
- **APK y AAB:** `./gradlew :androidApp:assembleRelease :androidApp:bundleRelease`; tamaños en
  `androidApp/build/outputs/`.
- **iOS:** archivar en Xcode (Release) y anotar el tamaño de descarga del informe de App Store Connect.
- **Arranque en frío en Android:** `adb shell am start -W -n com.nekodojo.bestid/com.bestid.app.MainActivity`
  después de `adb shell am force-stop com.nekodojo.bestid`; anotar `TotalTime`, la mediana de 5 intentos, en un
  teléfono real.
- **Arranque en frío en iOS:** Instruments → App Launch en un iPhone real, la mediana de 5 intentos.
