package com.bestid.core.platform.account

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.bestid.core.domain.port.IdentitySource
import com.bestid.core.domain.port.IdentityToken
import com.bestid.core.domain.port.SignInConfig
import com.bestid.core.domain.port.SignInProvider
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import org.koin.compose.koinInject

@Composable
internal actual fun rememberPlatformIdentitySource(): IdentitySource {
    val activity = LocalActivity.current
    val config = koinInject<SignInConfig>()
    return remember(activity, config) { AndroidIdentitySource(activity, config) }
}

/** Solo Google: Apple no tiene hoja en Android, sería una página web con su propio servidor. */
private class AndroidIdentitySource(private val activity: Activity?, private val config: SignInConfig) : IdentitySource {
    override val providers = if (activity != null && config.isReady) listOf(SignInProvider.GOOGLE) else emptyList()

    override suspend fun ask(provider: SignInProvider): IdentityToken? {
        check(provider in providers) { "Este teléfono no puede entrar con $provider" }
        val activity = activity ?: return null
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(config.googleClientId).build())
            .build()
        val answer = try {
            CredentialManager.create(activity).getCredential(activity, request)
        } catch (_: GetCredentialCancellationException) {
            return null
        }
        return IdentityToken(SignInProvider.GOOGLE, GoogleIdTokenCredential.createFrom(answer.credential.data).idToken)
    }
}

/** De google-services.json, por nombre: sin ese archivo, o sin el ingreso activado en Firebase, no existen. */
internal fun signInConfig(context: Context) = SignInConfig(
    apiKey = context.optionalString("google_api_key"),
    googleClientId = context.optionalString("default_web_client_id"),
)

@SuppressLint("DiscouragedApi")
private fun Context.optionalString(name: String): String =
    resources.getIdentifier(name, "string", packageName).takeIf { it != 0 }?.let(::getString).orEmpty()
