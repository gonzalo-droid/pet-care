package com.bestid.core.data.account

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bestid.core.domain.port.Account
import com.bestid.core.domain.port.Accounts
import com.bestid.core.domain.port.IdentityToken
import com.bestid.core.domain.port.OtherAccountException
import com.bestid.core.domain.port.OtherProviderException
import com.bestid.core.domain.port.SignInConfig
import com.bestid.core.domain.port.SignInProvider
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.formUrlEncode
import io.ktor.http.isSuccess
import io.ktor.http.parameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Cuenta con la API REST de Firebase Auth (D66): el mismo código en Android y iOS, sin sumar los SDK
 * nativos por tres llamadas. En el teléfono solo queda quién entró, ninguna llave: no hay servidor que
 * las pida, y para eliminar la cuenta se vuelve a confirmar con Apple o Google.
 */
class FirebaseAccounts(
    private val http: HttpClient,
    private val config: SignInConfig,
    private val prefs: DataStore<Preferences>,
) : Accounts {
    private val key = stringPreferencesKey("account")

    @Serializable
    private data class Stored(val id: String, val provider: SignInProvider, val name: String? = null, val email: String? = null)

    @Serializable
    private data class User(
        val localId: String = "",
        val idToken: String? = null,
        val displayName: String? = null,
        val email: String? = null,
        val isNewUser: Boolean = false,
        /** El correo tiene cuenta con otro proveedor y este no puede probar que sea suya. */
        val needConfirmation: Boolean = false,
    )

    override val account: Flow<Account?> = prefs.data.map { p -> p[key]?.let(::read) }.distinctUntilChanged()

    override suspend fun signIn(identity: IdentityToken) {
        val user = enter(identity)
        val name = (identity.name ?: user.displayName)?.ifBlank { null }
        prefs.edit { it[key] = json.encodeToString(Stored(user.localId, identity.provider, name, user.email)) }
    }

    override suspend fun signOut() {
        prefs.edit { it.remove(key) }
    }

    override suspend fun delete(identity: IdentityToken) {
        val current = account.first() ?: return
        val user = enter(identity)
        // Si ya se había eliminado desde otro teléfono, confirmar la vuelve a crear con el mismo correo.
        val same = user.localId == current.id || (user.isNewUser && user.email == current.email)
        if (same) revokeApple(identity, user)
        // Con otra cuenta que no existía, entrar la acaba de crear: tampoco debe quedar.
        if (same || user.isNewUser) call("v1/accounts:delete") { put("idToken", user.idToken) }
        if (!same) throw OtherAccountException()
        signOut()
    }

    /** Apple pide retirar el permiso al eliminar la cuenta. Si falla, la cuenta se elimina igual: es lo que pidió la persona. */
    private suspend fun revokeApple(identity: IdentityToken, user: User) {
        val code = identity.authorizationCode ?: return
        try {
            call("v2/accounts:revokeToken") {
                put("providerId", identity.provider.id)
                put("tokenType", "3") // código de autorización
                put("token", code)
                put("idToken", user.idToken)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    private suspend fun enter(identity: IdentityToken): User {
        val body = call("v1/accounts:signInWithIdp") {
            put("requestUri", "http://localhost") // obligatorio, sin uso fuera de un navegador
            put("returnSecureToken", true)
            put(
                "postBody",
                parameters {
                    append("id_token", identity.token)
                    append("providerId", identity.provider.id)
                    identity.nonce?.let { append("nonce", it) }
                }.formUrlEncode(),
            )
        }
        val user = json.decodeFromString<User>(body)
        if (user.needConfirmation) throw OtherProviderException()
        check(user.idToken != null && user.localId.isNotEmpty()) { "Firebase no abrió la cuenta" }
        return user
    }

    private suspend fun call(path: String, body: JsonObjectBuilder.() -> Unit): String {
        val response = http.post("https://identitytoolkit.googleapis.com/$path?key=${config.apiKey}") {
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject(body).toString())
        }
        // Sin el cuerpo de la respuesta: puede traer datos de la persona (regla 6).
        check(response.status.isSuccess()) { "Firebase Auth ${response.status.value}" }
        return response.bodyAsText()
    }

    private fun read(text: String): Account? =
        runCatching { json.decodeFromString<Stored>(text) }.getOrNull()?.let { Account(it.id, it.provider, it.name, it.email) }

    private companion object {
        val json = Json { ignoreUnknownKeys = true }

        val SignInProvider.id: String
            get() = when (this) {
                SignInProvider.APPLE -> "apple.com"
                SignInProvider.GOOGLE -> "google.com"
            }
    }
}
