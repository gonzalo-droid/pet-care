package com.bestid.core.data

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.bestid.core.data.db.BestIdDatabase
import java.nio.file.Files
import kotlin.io.path.Path
import kotlin.test.Test
import kotlin.test.assertEquals

/** Regla 8: cada cambio de esquema trae su migración, probada con los esquemas exportados. */
class MigrationTest {
    private val helper = MigrationTestHelper(
        schemaDirectoryPath = Path("schemas"),
        databasePath = Files.createTempDirectory("bestid-migration").resolve("test.db"),
        driver = BundledSQLiteDriver(),
        databaseClass = BestIdDatabase::class,
    )

    @Test
    fun migrate1To2KeepsDataAndAddsHealthTables() {
        helper.createDatabase(1).apply {
            execSQL(
                "INSERT INTO pets (id, name, species, createdAt, updatedAt) VALUES ('lilith', 'Lilith', 'CAT', 1, 1)",
            )
            close()
        }
        val db = helper.runMigrationsAndValidate(2)
        db.prepare("SELECT name FROM pets WHERE id = 'lilith'").use { st ->
            st.step()
            assertEquals("Lilith", st.getText(0))
        }
        db.execSQL("INSERT INTO care_tasks (id, petId, kind, reminderEnabled, createdAt, updatedAt) VALUES ('c', 'lilith', 'DEWORM_INTERNAL', 1, 1, 1)")
        db.execSQL("INSERT INTO weight_entries (id, petId, date, grams, createdAt, updatedAt) VALUES ('w', 'lilith', '2026-11-05', 3800, 1, 1)")
        db.execSQL("INSERT INTO scheduled_notifications (id, refType, refId, fireAt) VALUES ('n', 'CARE', 'c', 1)")
        db.close()
    }

    @Test
    fun migrate2To3KeepsDataAndAddsPhotos() {
        helper.createDatabase(2).apply {
            execSQL("INSERT INTO pets (id, name, species, createdAt, updatedAt) VALUES ('lilith', 'Lilith', 'CAT', 1, 1)")
            close()
        }
        val db = helper.runMigrationsAndValidate(3)
        db.prepare("SELECT COUNT(*) FROM pets").use { st ->
            st.step()
            assertEquals(1, st.getLong(0))
        }
        db.execSQL("INSERT INTO photos (id, path, width, height, createdAt) VALUES ('p', 'photos/p.jpg', 2000, 1500, 1)")
        db.close()
    }

    @Test
    fun migrate3To4KeepsPetsAndAddsMicrochip() {
        helper.createDatabase(3).apply {
            execSQL("INSERT INTO pets (id, name, species, createdAt, updatedAt) VALUES ('lilith', 'Lilith', 'CAT', 1, 1)")
            close()
        }
        val db = helper.runMigrationsAndValidate(4)
        db.prepare("SELECT name, microchip FROM pets WHERE id = 'lilith'").use { st ->
            st.step()
            assertEquals("Lilith", st.getText(0))
            assertEquals(true, st.isNull(1))
        }
        db.close()
    }

    @Test
    fun migrate4To5KeepsPetsAndAddsHealthLog() {
        helper.createDatabase(4).apply {
            execSQL("INSERT INTO pets (id, name, species, createdAt, updatedAt, microchip) VALUES ('lilith', 'Lilith', 'CAT', 1, 1, '604')")
            close()
        }
        val db = helper.runMigrationsAndValidate(5)
        db.prepare("SELECT name, microchip, allergies, food, vetId FROM pets WHERE id = 'lilith'").use { st ->
            st.step()
            assertEquals("Lilith", st.getText(0))
            assertEquals("604", st.getText(1))
            assertEquals(listOf(true, true, true), listOf(st.isNull(2), st.isNull(3), st.isNull(4)))
        }
        db.execSQL("INSERT INTO medications (id, petId, name, everyHours, start, reminderEnabled, createdAt, updatedAt) VALUES ('m', 'lilith', 'Gotas', 12, '2026-12-03T08:00', 1, 1, 1)")
        db.execSQL("INSERT INTO dose_logs (id, medicationId, dose, givenAt, updatedAt) VALUES ('m:0', 'm', 0, 1, 1)")
        db.execSQL("INSERT INTO health_events (id, petId, kind, date, photoIds, createdAt, updatedAt) VALUES ('e', 'lilith', 'VISIT', '2026-12-03', '[]', 1, 1)")
        db.execSQL("INSERT INTO pet_documents (id, petId, kind, photoIds, createdAt, updatedAt) VALUES ('d', 'lilith', 'INSURANCE', '[]', 1, 1)")
        db.close()
    }
}
