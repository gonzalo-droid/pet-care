package com.bestid.core.domain.port

import kotlinx.coroutines.flow.Flow

enum class SignInProvider { APPLE, GOOGLE }

/**
 * Con qué cuenta entró la persona (D66). Solo dice quién es: las mascotas y sus datos se guardan en el
 * teléfono, con o sin cuenta. [id] es el usuario en Firebase Auth.
 */
data class Account(
    val id: String,
    val provider: SignInProvider,
    val name: String? = null,
    val email: String? = null,
)

/**
 * Lo que entregan Apple o Google cuando la persona acepta. [nonce] es con el que se pidió el token.
 * [name] y [authorizationCode] solo vienen de Apple: el nombre, únicamente la primera vez; el código
 * sirve para retirarle el permiso a BestID al eliminar la cuenta.
 */
class IdentityToken(
    val provider: SignInProvider,
    val token: String,
    val nonce: String? = null,
    val name: String? = null,
    val authorizationCode: String? = null,
)

/** Las hojas de ingreso del propio teléfono. */
interface IdentitySource {
    /** Las que este teléfono puede usar, en el orden de los botones. Vacía si Firebase no está configurado. */
    val providers: List<SignInProvider>

    /** `null` si la persona cerró la hoja. */
    suspend fun ask(provider: SignInProvider): IdentityToken?
}

/** Claves públicas del proyecto de Firebase. [googleClientId] existe cuando el ingreso está activado en la consola. */
class SignInConfig(val apiKey: String = "", val googleClientId: String = "") {
    val isReady: Boolean get() = apiKey.isNotBlank() && googleClientId.isNotBlank()
}

/** El correo ya tiene una cuenta abierta con el otro proveedor. */
class OtherProviderException : Exception("El correo ya se usa con otro proveedor")

/** Al eliminar, la persona confirmó con una cuenta distinta de la que tiene abierta. */
class OtherAccountException : Exception("No es la cuenta abierta")

interface Accounts {
    /** `null` mientras se usa como invitado. */
    val account: Flow<Account?>

    suspend fun signIn(identity: IdentityToken)

    /** Vuelve a invitado. Los datos de las mascotas se quedan. */
    suspend fun signOut()

    /** Elimina la cuenta. Pide una [identity] recién dada: confirma quién es y evita guardar llaves en el teléfono. */
    suspend fun delete(identity: IdentityToken)
}
