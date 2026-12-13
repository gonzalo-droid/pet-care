# Crashlytics (D48)

Solo crashes fatales, solo en builds de release. Sin los archivos de Firebase la app compila igual y no
reporta nada (Gradle y Xcode lo avisan con un warning).

## Puesta en marcha (una vez)
1. Consola de Firebase → proyecto `bestid-c931a` → registrar las apps:
   - Android `com.nekodojo.bestid` → descargar `google-services.json` a `androidApp/`.
   - iOS `com.nekodojo.bestid` → descargar `GoogleService-Info.plist` a `iosApp/iosApp/`.
   Los dos están en `.gitignore` y el CI revisa que no se suban.
2. Crashlytics ya no tiene botón "Habilitar": el panel se activa con el primer informe (el crash de prueba).

Hecho el 2026-12-05 (paso 1). Crash de prueba enviado desde Android e iOS el 2026-12-07.

Con eso:
- Android: `assembleRelease`/`bundleRelease` aplican los plugins (y suben el mapping de R8 cuando se active).
- iOS: la fase "Copy GoogleService-Info.plist" lo mete en la app y "Upload dSYM to Crashlytics" sube los
  dSYM en cada build Release (archive incluido). En Debug no se llama a `FirebaseApp.configure()`.

## Crash de prueba
Nada en la app lo dispara: el código solo se compila si se pide al compilar. Crashlytics no reporta con el
depurador conectado, así que abre la app desde el ícono, no desde Android Studio ni Xcode.

Android (release). Con la keystore de subida: `./gradlew :androidApp:installRelease -PcrashlyticsTestCrash=true`.
Sin ella el APK queda sin firmar; fírmalo con la llave de debug solo para esta prueba:
```bash
./gradlew :androidApp:assembleRelease -PcrashlyticsTestCrash=true
$ANDROID_HOME/build-tools/<versión>/apksigner sign --ks ~/.android/debug.keystore --ks-pass pass:android \
  --out /tmp/crash-test.apk androidApp/build/outputs/apk/release/androidApp-release-unsigned.apk
adb install /tmp/crash-test.apk
```
Abre la app: a los 5 s se cierra. Ábrela otra vez para que envíe el reporte (en logcat,
`CctTransportBackend: Status Code: 200`). Luego desinstálala.

iOS (simulador, Release):
```bash
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Release -destination 'id=<sim>' -derivedDataPath iosApp/build ARCHS=arm64 ONLY_ACTIVE_ARCH=YES CODE_SIGN_IDENTITY=- CODE_SIGN_STYLE=Manual DEVELOPMENT_TEAM= PROVISIONING_PROFILE_SPECIFIER= OTHER_SWIFT_FLAGS='$(inherited) -DCRASHLYTICS_TEST_CRASH' build
```
Instala `iosApp/build/Build/Products/Release-iphonesimulator/BestID.app` con `xcrun simctl install`, ábrela
desde el ícono (o `xcrun simctl launch`), espera el cierre (5 s) y ábrela otra vez. El reporte tarda unos minutos
en verse. Hace falta firmar (`CODE_SIGN_IDENTITY=-`): sin firma, Firebase no accede al llavero (error `-34018`) y
no envía nada.

Nunca subas a tienda un build hecho con `-PcrashlyticsTestCrash` o `-DCRASHLYTICS_TEST_CRASH`.
