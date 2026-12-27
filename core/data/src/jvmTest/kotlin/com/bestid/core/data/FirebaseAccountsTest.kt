package com.bestid.core.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.bestid.core.data.account.FirebaseAccounts
import com.bestid.core.domain.port.Account
import com.bestid.core.domain.port.IdentityToken
import com.bestid.core.domain.port.OtherAccountException
import com.bestid.core.domain.port.OtherProviderException
import com.bestid.core.domain.port.SignInConfig
import com.bestid.core.domain.port.SignInProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toOkioPath
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Cuenta con Firebase Auth (D66): qué se pide, qué queda en el teléfono y qué se elimina. */
class FirebaseAccountsTest {
    private val file = createTempDirectory("bestid").resolve("prefs.preferences_pb").toFile()
    private val prefs = PreferenceDataStoreFactory.createWithPath { file.toPath().toOkioPath() }

    /** "ruta cuerpo" de cada llamada, en orden. */
    private val calls = mutableListOf<String>()

    /** Lo que responde Firebase al entrar; `null` es un error del servidor. */
    private var user: String? = LILY
    private var revokeFails = false

    private val accounts = FirebaseAccounts(
        HttpClient(
            MockEngine { request ->
                val path = request.url.encodedPath
                calls += path + " " + (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
                assertEquals("clave", request.url.parameters["key"])
                val answer = user
                when {
                    path.endsWith("revokeToken") && revokeFails -> respond("{}", HttpStatusCode.BadRequest)
                    !path.endsWith("signInWithIdp") -> respond("{}")
                    answer == null -> respond("{}", HttpStatusCode.InternalServerError)
                    else -> respond(answer)
                }
            },
        ),
        SignInConfig(apiKey = "clave", googleClientId = "cliente"),
        prefs,
    )
    private val google = IdentityToken(SignInProvider.GOOGLE, "token-google")
    private val apple = IdentityToken(SignInProvider.APPLE, "token-apple", nonce = "n1", name = "Carla M.", authorizationCode = "codigo")

    @Test
    fun signInKeepsWhoItIsAndNoKeys() = runTest {
        assertNull(accounts.account.first())
        accounts.signIn(google)

        assertEquals(Account("uid-1", SignInProvider.GOOGLE, "Carla Mendoza", "carla@ejemplo.com"), accounts.account.first())
        assertTrue("id_token=token-google&providerId=google.com" in calls.single(), calls.single())
        assertFalse("llave" in file.readText(), "Ninguna llave de Firebase queda en el teléfono")
        accounts.signOut()
        assertNull(accounts.account.first())
    }

    @Test
    fun appleSendsItsNonceAndGivesTheName() = runTest {
        user = """{"localId":"uid-1","idToken":"llave","email":"x@privaterelay.appleid.com"}"""
        accounts.signIn(apple)
        assertTrue("providerId=apple.com&nonce=n1" in calls.single(), calls.single())
        assertEquals("Carla M.", accounts.account.first()?.name)
    }

    @Test
    fun failuresLeaveTheGuestAsItWas() = runTest {
        user = null
        assertFailsWith<IllegalStateException> { accounts.signIn(google) }
        user = """{"needConfirmation":true,"email":"carla@ejemplo.com"}"""
        assertFailsWith<OtherProviderException> { accounts.signIn(google) }
        assertNull(accounts.account.first())
    }

    @Test
    fun deletingWithAppleRevokesFirstAndDeletesEvenIfThatFails() = runTest {
        accounts.signIn(apple)
        calls.clear()
        revokeFails = true
        accounts.delete(apple)

        assertEquals(
            listOf("/v1/accounts:signInWithIdp", "/v2/accounts:revokeToken", "/v1/accounts:delete"),
            calls.map { it.substringBefore(" ") },
        )
        assertTrue(""""token":"codigo"""" in calls[1] && """"idToken":"llave"""" in calls[2])
        assertNull(accounts.account.first())
    }

    @Test
    fun confirmingWithAnotherAccountDeletesNothingOfTheOpenOne() = runTest {
        accounts.signIn(google)

        // Otra cuenta que ya existía: no se toca.
        user = """{"localId":"uid-2","idToken":"llave-2","email":"otra@ejemplo.com"}"""
        calls.clear()
        assertFailsWith<OtherAccountException> { accounts.delete(google) }
        assertEquals(1, calls.size)

        // Otra que no existía: se borra la recién creada y la abierta sigue.
        user = """{"localId":"uid-3","idToken":"llave-3","email":"nueva@ejemplo.com","isNewUser":true}"""
        calls.clear()
        assertFailsWith<OtherAccountException> { accounts.delete(google) }
        assertTrue(""""idToken":"llave-3"""" in calls.last())
        assertEquals("uid-1", accounts.account.first()?.id)
    }

    @Test
    fun anAccountDeletedOnAnotherPhoneCanBeClosedHereToo() = runTest {
        accounts.signIn(google)
        user = """{"localId":"uid-9","idToken":"llave","email":"carla@ejemplo.com","isNewUser":true}"""
        accounts.delete(google)
        assertTrue(calls.last().startsWith("/v1/accounts:delete"))
        assertNull(accounts.account.first())
    }

    private companion object {
        const val LILY = """{"localId":"uid-1","idToken":"llave","refreshToken":"llave-larga","displayName":"Carla Mendoza","email":"carla@ejemplo.com","otro":1}"""
    }
}
