package com.bestid.core.platform.links

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri

@Composable
actual fun rememberExternalActions(): ExternalActions {
    val context = LocalContext.current
    return remember(context) { AndroidExternalActions(context) }
}

private class AndroidExternalActions(private val context: Context) : ExternalActions {
    override val deviceInfo = "${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE}"

    override fun email(to: String, subject: String, body: String) {
        // TRP-07: Gmail no lee el destinatario ni el asunto de la URI: van también en los extras.
        launch(
            Intent(Intent.ACTION_SENDTO, "mailto:$to".toUri())
                .putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
                .putExtra(Intent.EXTRA_SUBJECT, subject)
                .putExtra(Intent.EXTRA_TEXT, body),
        )
    }

    override fun shareText(text: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        launch(Intent.createChooser(send, null))
    }

    // El extra de sesión (aunque sea nulo) es lo que pide un Custom Tab; sin navegador compatible abre el normal.
    override fun openWebPage(url: String) {
        val customTab = Bundle().apply { putBinder("android.support.customtabs.extra.SESSION", null) }
        launch(Intent(Intent.ACTION_VIEW, url.toUri()).putExtras(customTab), newTask = false)
    }

    override fun openStoreReview() {
        val pkg = context.packageName
        if (!launch(Intent(Intent.ACTION_VIEW, "market://details?id=$pkg".toUri()))) {
            launch(Intent(Intent.ACTION_VIEW, "https://play.google.com/store/apps/details?id=$pkg".toUri()))
        }
    }

    /** Otras apps van en su propia tarea; el Custom Tab se queda en la nuestra para volver con "atrás". */
    private fun launch(intent: Intent, newTask: Boolean = true): Boolean = try {
        if (newTask) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
