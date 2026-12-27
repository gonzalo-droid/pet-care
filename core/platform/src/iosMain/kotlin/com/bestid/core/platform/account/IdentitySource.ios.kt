package com.bestid.core.platform.account

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.bestid.core.domain.port.IdentitySource
import com.bestid.core.domain.port.IdentityToken
import com.bestid.core.domain.port.SignInConfig
import com.bestid.core.domain.port.SignInProvider
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.submitForm
import io.ktor.client.statement.bodyAsText
import io.ktor.http.URLBuilder
import io.ktor.http.Url
import io.ktor.http.isSuccess
import io.ktor.http.parameters
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.io.encoding.Base64
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.koin.compose.koinInject
import platform.AuthenticationServices.ASAuthorization
import platform.AuthenticationServices.ASAuthorizationAppleIDCredential
import platform.AuthenticationServices.ASAuthorizationAppleIDProvider
import platform.AuthenticationServices.ASAuthorizationController
import platform.AuthenticationServices.ASAuthorizationControllerDelegateProtocol
import platform.AuthenticationServices.ASAuthorizationControllerPresentationContextProvidingProtocol
import platform.AuthenticationServices.ASAuthorizationErrorCanceled
import platform.AuthenticationServices.ASAuthorizationScopeEmail
import platform.AuthenticationServices.ASAuthorizationScopeFullName
import platform.AuthenticationServices.ASPresentationAnchor
import platform.AuthenticationServices.ASWebAuthenticationPresentationContextProvidingProtocol
import platform.AuthenticationServices.ASWebAuthenticationSession
import platform.AuthenticationServices.ASWebAuthenticationSessionErrorCodeCanceledLogin
import platform.CoreCrypto.CC_SHA256
import platform.CoreCrypto.CC_SHA256_DIGEST_LENGTH
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSDictionary
import platform.Foundation.NSError
import platform.Foundation.NSPersonNameComponentsFormatter
import platform.Foundation.NSPersonNameComponentsFormatterStyleDefault
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUUID
import platform.Foundation.create
import platform.Foundation.dictionaryWithContentsOfFile
import platform.UIKit.UIApplication
import platform.UIKit.UIWindow
import platform.darwin.NSObject

@Composable
internal actual fun rememberPlatformIdentitySource(): IdentitySource {
    val config = koinInject<SignInConfig>()
    val http = koinInject<HttpClient>()
    return remember(config, http) { IosIdentitySource(config, http) }
}

/** De GoogleService-Info.plist: sin ese archivo, o sin el ingreso activado en Firebase, quedan vacías. */
internal fun signInConfig(): SignInConfig {
    val file = NSBundle.mainBundle.pathForResource("GoogleService-Info", "plist")?.let { NSDictionary.dictionaryWithContentsOfFile(it) }
    return SignInConfig(
        apiKey = file?.get("API_KEY") as? String ?: "",
        googleClientId = file?.get("CLIENT_ID") as? String ?: "",
    )
}

private class IosIdentitySource(private val config: SignInConfig, private val http: HttpClient) : IdentitySource {
    // Apple exige su botón donde haya otro proveedor, y no por debajo.
    override val providers = if (config.isReady) listOf(SignInProvider.APPLE, SignInProvider.GOOGLE) else emptyList()

    /** Las dos hojas guardan su delegado sin retenerlo: tiene que vivir aquí hasta que respondan. */
    private var open: Any? = null

    override suspend fun ask(provider: SignInProvider): IdentityToken? = try {
        when (provider) {
            SignInProvider.APPLE -> apple()
            SignInProvider.GOOGLE -> google()
        }
    } finally {
        open = null
    }

    private suspend fun apple(): IdentityToken? {
        val nonce = randomText()
        val request = ASAuthorizationAppleIDProvider().createRequest()
        request.requestedScopes = listOf(ASAuthorizationScopeFullName, ASAuthorizationScopeEmail)
        request.nonce = sha256(nonce).toHexString()
        val credential = suspendCancellableCoroutine<ASAuthorizationAppleIDCredential?> { waiting ->
            val sheet = AppleSheet { credential, error ->
                when {
                    credential != null -> waiting.resume(credential)
                    error?.code == ASAuthorizationErrorCanceled -> waiting.resume(null)
                    else -> waiting.resumeWithException(IllegalStateException("Apple ${error?.code}"))
                }
            }
            val controller = ASAuthorizationController(authorizationRequests = listOf(request))
            controller.delegate = sheet
            controller.presentationContextProvider = sheet
            open = listOf(sheet, controller)
            controller.performRequests()
        } ?: return null
        val token = credential.identityToken?.text() ?: error("Apple no envió el token")
        val name = credential.fullName?.let {
            NSPersonNameComponentsFormatter.localizedStringFromPersonNameComponents(it, NSPersonNameComponentsFormatterStyleDefault, 0u)
        }
        return IdentityToken(SignInProvider.APPLE, token, nonce, name, credential.authorizationCode?.text())
    }

    /** La página de Google en la ventana de ingreso del sistema: su SDK solo envolvería esto. */
    private suspend fun google(): IdentityToken? {
        val verifier = randomText()
        val back = suspendCancellableCoroutine<NSURL?> { waiting ->
            val window = SheetWindow()
            val session = ASWebAuthenticationSession(
                uRL = requireNotNull(NSURL.URLWithString(googleSignInUrl(config.googleClientId, verifier))),
                callbackURLScheme = googleScheme(config.googleClientId),
                completionHandler = { url, error ->
                    when {
                        url != null -> waiting.resume(url)
                        error?.code == ASWebAuthenticationSessionErrorCodeCanceledLogin -> waiting.resume(null)
                        else -> waiting.resumeWithException(IllegalStateException("Google ${error?.code}"))
                    }
                },
            )
            session.presentationContextProvider = window
            open = listOf(window, session)
            session.start()
        } ?: return null
        val code = Url(back.absoluteString.orEmpty()).parameters["code"] ?: return null // no aceptó en la página
        val response = http.submitForm(
            url = "https://oauth2.googleapis.com/token",
            formParameters = parameters {
                append("client_id", config.googleClientId)
                append("code", code)
                append("code_verifier", verifier)
                append("grant_type", "authorization_code")
                append("redirect_uri", googleRedirect(config.googleClientId))
            },
        )
        check(response.status.isSuccess()) { "Google ${response.status.value}" }
        val token = Json.parseToJsonElement(response.bodyAsText()).jsonObject.getValue("id_token").jsonPrimitive.content
        return IdentityToken(SignInProvider.GOOGLE, token)
    }
}

/** 64 caracteres que nadie puede adivinar: un UUID versión 4 sale del generador seguro del sistema. */
private fun randomText(): String = (NSUUID().UUIDString + NSUUID().UUIDString).replace("-", "").lowercase()

/** "123-abc.apps.googleusercontent.com" → "com.googleusercontent.apps.123-abc", el esquema propio de la app. */
internal fun googleScheme(clientId: String): String = clientId.split(".").reversed().joinToString(".")

private fun googleRedirect(clientId: String) = googleScheme(clientId) + ":/oauth2redirect"

/** La página devuelve un código que solo sirve junto con [verifier], que no sale antes de la app (PKCE). */
internal fun googleSignInUrl(clientId: String, verifier: String): String =
    URLBuilder("https://accounts.google.com/o/oauth2/v2/auth").apply {
        parameters.append("client_id", clientId)
        parameters.append("redirect_uri", googleRedirect(clientId))
        parameters.append("response_type", "code")
        parameters.append("scope", "openid email profile")
        parameters.append("code_challenge", Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT).encode(sha256(verifier)))
        parameters.append("code_challenge_method", "S256")
    }.buildString()

@OptIn(ExperimentalForeignApi::class)
internal fun sha256(text: String): ByteArray {
    val input = text.encodeToByteArray()
    val digest = UByteArray(CC_SHA256_DIGEST_LENGTH)
    input.usePinned { from -> digest.usePinned { to -> CC_SHA256(from.addressOf(0), input.size.convert(), to.addressOf(0)) } }
    return digest.toByteArray()
}

@OptIn(BetaInteropApi::class)
private fun NSData.text(): String? = NSString.create(this, NSUTF8StringEncoding)?.toString()

private fun window(): UIWindow = UIApplication.sharedApplication.keyWindow ?: UIWindow()

private class SheetWindow : NSObject(), ASWebAuthenticationPresentationContextProvidingProtocol {
    override fun presentationAnchorForWebAuthenticationSession(session: ASWebAuthenticationSession): ASPresentationAnchor = window()
}

private class AppleSheet(
    private val onAnswer: (ASAuthorizationAppleIDCredential?, NSError?) -> Unit,
) : NSObject(), ASAuthorizationControllerDelegateProtocol, ASAuthorizationControllerPresentationContextProvidingProtocol {
    override fun authorizationController(controller: ASAuthorizationController, didCompleteWithAuthorization: ASAuthorization) =
        onAnswer(didCompleteWithAuthorization.credential as? ASAuthorizationAppleIDCredential, null)

    override fun authorizationController(controller: ASAuthorizationController, didCompleteWithError: NSError) =
        onAnswer(null, didCompleteWithError)

    override fun presentationAnchorForAuthorizationController(controller: ASAuthorizationController): ASPresentationAnchor = window()
}
