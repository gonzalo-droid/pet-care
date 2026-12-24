package com.bestid.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalUriHandler
import com.bestid.core.model.Vet

/** El número para llamar: el primero que haya en el contacto ("01 234 5678 / 999 888 777"), o `null` si no hay ninguno. */
fun Vet.phoneNumber(): String? =
    Regex("""\+?\d[\d\s\-().]{4,}\d""").findAll(contact.orEmpty())
        .map { match -> match.value.filter { it.isDigit() || it == '+' } }
        .firstOrNull { it.length >= 6 }

/** Abre el teléfono con el número marcado; la persona decide si llama. */
@Composable
fun rememberCaller(): (String) -> Unit {
    val uriHandler = LocalUriHandler.current
    // Una tablet sin teléfono no puede abrir "tel:": no pasa nada.
    return { number -> runCatching { uriHandler.openUri("tel:$number") } }
}
