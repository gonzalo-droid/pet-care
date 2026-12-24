package com.bestid.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bestid.core.platform.notification.ReminderTaps
import com.bestid.core.platform.notification.handle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge() // El color de los íconos de las barras lo pone AppRoot, con el tema elegido.
        super.onCreate(savedInstanceState)
        ReminderTaps.handle(intent)
        setContent { App() }
    }

    /** La app ya estaba abierta y se tocó un aviso. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        ReminderTaps.handle(intent)
    }
}
