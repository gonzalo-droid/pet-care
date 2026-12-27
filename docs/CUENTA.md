# Cuenta con Google y Apple (D66)

Entrar es opcional y no sincroniza nada: las mascotas quedan en el teléfono. Mientras falten los pasos de abajo, los
botones no aparecen y la app funciona como invitado.

Estado al 2026-12-27:

- **Hecho:** Authentication con Google y Apple (paso 1), huellas de la llave de debug (paso 2), "Sign in with Apple" en
  el identificador y la llave `.p8` puesta en Firebase (pasos 3 y 4), archivos de configuración en este equipo (paso 5)
  y pantalla de consentimiento en producción con el nombre BestID (paso 6). Probado en un iPhone: entrar con Apple y
  con Google, y que al eliminar la cuenta se revoque el permiso en Apple.
- **Falta:** las huellas de la llave de subida y la de Google Play, que todavía no existen (paso 2); y el logo, las URL
  legales y un correo de soporte que no sea personal en la pantalla de consentimiento (paso 6).

## Puesta en marcha (una vez)

1. **Firebase → Authentication → Comenzar.** En "Método de acceso", activar **Google** y **Apple**. Dejar "Una cuenta
   por dirección de correo electrónico" (es lo que viene marcado).
2. **Android:** Firebase → Configuración del proyecto → app Android → agregar las huellas SHA-1 y SHA-256 de la llave
   de debug, la de subida y la de firma de Google Play (Play Console → Integridad de la app).
3. **Apple Developer:**
   - Identifiers → `com.nekodojo.bestid` → activar "Sign in with Apple".
   - Keys → crear una llave con "Sign in with Apple". El archivo `.p8` se descarga una sola vez: guardarlo en el
     gestor de contraseñas, nunca en el repo.
4. **Firebase → Authentication → Apple:** completar el ID de servicios con `com.nekodojo.bestid` (la app entra de
   forma nativa), el Team ID, el Key ID y la llave privada. Sin esto se puede entrar, pero al eliminar la cuenta no se
   revoca el permiso en Apple, y Apple lo pide. Si la revocación falla, la app no muestra ningún error.
5. **Volver a descargar** `google-services.json` (a `androidApp/`) y `GoogleService-Info.plist` (a `iosApp/iosApp/`).
   Ahora deben traer el ID de cliente: `default_web_client_id` en Android y `CLIENT_ID` en iOS.
6. **Pantalla de consentimiento de Google** (Google Cloud → APIs y servicios): nombre BestID, logo, correo de soporte
   y las URL de privacidad y términos. Pasarla a producción.

## Qué probar después, en un teléfono real

- Entrar con Google en Android y con Apple y Google en iPhone; cerrar la hoja sin entrar.
- Entrar con el mismo correo por el otro proveedor: debe decir que uses el primer botón.
- Eliminar la cuenta: desaparece de Firebase → Authentication, y en iPhone, de Ajustes → tu nombre → Iniciar sesión con Apple.
- Las mascotas y los avisos siguen iguales en todos los casos.

## Antes de publicar

- Publicar la política de privacidad nueva en https://nekodojo.app/apps/bestid/privacy (`legal/`).
- Google Play pide una página web para eliminar la cuenta sin tener la app. Falta crearla.
- Actualizar las declaraciones de datos de las dos tiendas (`store/`).
