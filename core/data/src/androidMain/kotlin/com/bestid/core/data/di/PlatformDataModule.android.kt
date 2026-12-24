package com.bestid.core.data.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bestid.core.data.db.BestIdDatabase
import com.bestid.core.data.repository.OkioPhotoFileStore
import com.bestid.core.domain.port.PhotoFileStore
import com.bestid.core.data.backup.OkioBackupArchive
import com.bestid.core.data.repository.OkioTempFileStore
import com.bestid.core.domain.port.BackupArchive
import com.bestid.core.domain.port.TempFileStore
import okio.FileSystem
import org.koin.dsl.module

internal actual fun platformDataModule() = module {
    single<RoomDatabase.Builder<BestIdDatabase>> {
        val context = get<Context>()
        Room.databaseBuilder<BestIdDatabase>(
            context = context,
            name = context.getDatabasePath(BestIdDatabase.FILE_NAME).absolutePath,
        )
    }
    single { createPreferences(get<Context>().filesDir.resolve(PREFERENCES_FILE).absolutePath) }
    single<PhotoFileStore> { OkioPhotoFileStore(get<Context>().filesDir.absolutePath, FileSystem.SYSTEM) }
    single<TempFileStore> { OkioTempFileStore(get<Context>().cacheDir.absolutePath, FileSystem.SYSTEM) }
    single { HttpClient(OkHttp) { install(HttpTimeout) { requestTimeoutMillis = REQUEST_TIMEOUT_MS } } }
    single<BackupArchive> { OkioBackupArchive(FileSystem.SYSTEM, get()) }
}
