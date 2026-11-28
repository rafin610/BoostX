package com.boostx.app.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BoostXDatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        BoostXDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory(),
    )

    @Test
    fun migrate1To2_preservesExistingDataAndAddsMemoryManagerTables() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                """
                INSERT INTO profiles (
                    id, name, dnd, freeMemory, floatingStats,
                    keepScreenOn, lockBrightness, brightnessPercent, orientation,
                    overheatAlert, overheatTempC, lowBatteryAlert, lowBatteryPercent, pingHost
                ) VALUES (1, 'Default', 1, 1, 0, 1, 0, 70, 'AUTO', 1, 42, 1, 20, '8.8.8.8')
                """.trimIndent(),
            )
            execSQL(
                """
                INSERT INTO games (packageName, name, lastPlayedAt, totalPlayMs, profileId)
                VALUES ('com.example.game', 'Example Game', 1700000000000, 600000, 1)
                """.trimIndent(),
            )
            execSQL(
                """
                INSERT INTO sessions (id, packageName, startedAt, endedAt, avgTempC, batteryDropPercent, memoryFreedMb)
                VALUES (10, 'com.example.game', 1700000000000, 1700000600000, 38.5, 4, 320)
                """.trimIndent(),
            )
            close()
        }

        val migratedDb = helper.runMigrationsAndValidate(
            TEST_DB,
            2,
            true,
            BoostXDatabase.MIGRATION_1_2,
        )

        migratedDb.query("SELECT cleanupAggressiveness FROM profiles WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("BALANCED", cursor.getString(0))
        }

        migratedDb.query("SELECT name FROM games WHERE packageName = 'com.example.game'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Example Game", cursor.getString(0))
        }

        migratedDb.execSQL(
            """
            INSERT INTO cleanup_runs (
                startedAt, availableBeforeMb, availableAfterMb, freedMb,
                killedCount, durationMs, mode, aggressiveness, trigger
            ) VALUES (1700001000000, 2000, 2250, 250, 4, 2100, 'NORMAL', 'BALANCED', 'MANUAL')
            """.trimIndent(),
        )
        migratedDb.execSQL("INSERT INTO keep_apps (packageName) VALUES ('com.music.app')")
        migratedDb.execSQL(
            "INSERT INTO session_memory_samples (sessionId, tOffsetSec, availableMb) VALUES (10, 0, 2100)",
        )
        migratedDb.close()
    }

    private companion object {
        const val TEST_DB = "boostx-migration-test.db"
    }
}
