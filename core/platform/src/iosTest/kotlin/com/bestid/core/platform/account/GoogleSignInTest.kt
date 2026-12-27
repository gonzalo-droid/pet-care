package com.bestid.core.platform.account

import io.ktor.http.Url
import kotlin.test.Test
import kotlin.test.assertEquals

/** Ingreso con Google en iOS (D66): el código que devuelve la página solo sirve con el verificador. */
class GoogleSignInTest {
    @Test
    fun pageIsAskedWithTheChallengeOfTheStandard() {
        // Verificador y desafío del RFC 7636, apéndice B.
        val url = Url(googleSignInUrl("12-ab.apps.googleusercontent.com", "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"))

        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM", url.parameters["code_challenge"])
        assertEquals("com.googleusercontent.apps.12-ab:/oauth2redirect", url.parameters["redirect_uri"])
    }
}
