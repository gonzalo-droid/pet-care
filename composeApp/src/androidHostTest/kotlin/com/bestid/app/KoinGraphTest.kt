package com.bestid.app

import com.bestid.feature.health.HealthLogGroup
import com.bestid.core.model.HealthEventKind
import com.bestid.core.model.DocumentKind
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.lifecycle.SavedStateHandle
import androidx.room.RoomDatabase
import com.bestid.app.di.appModules
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.test.Test

/**
 * Verifica que cada definición de Koin encuentra sus dependencias. Un fallo aquí haría que la app
 * se cierre al abrir una pantalla. Context, Room y DataStore los aporta la plataforma en ejecución.
 */
class KoinGraphTest {
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun appGraphResolves() {
        module { includes(appModules) }.verify(
            extraTypes = listOf(
                Context::class,
                RoomDatabase.Builder::class,
                DataStore::class,
                SavedStateHandle::class,
                // Motor y opciones de red: los fija platformDataModule al crear el HttpClient.
                HttpClientEngine::class,
                HttpClientConfig::class,
                // Los pasa cada pantalla con parametersOf.
                HealthLogGroup::class,
                HealthEventKind::class,
                DocumentKind::class,
            ),
        )
    }
}
