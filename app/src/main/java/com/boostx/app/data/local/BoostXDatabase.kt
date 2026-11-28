package com.boostx.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.boostx.app.data.local.dao.CleanupRunDao
import com.boostx.app.data.local.dao.GameDao
import com.boostx.app.data.local.dao.KeepAppDao
import com.boostx.app.data.local.dao.ProfileDao
import com.boostx.app.data.local.dao.SessionDao
import com.boostx.app.data.local.dao.SessionMemorySampleDao
import com.boostx.app.data.local.entity.CleanupRunEntity
import com.boostx.app.data.local.entity.GameEntity
import com.boostx.app.data.local.entity.KeepAppEntity
import com.boostx.app.data.local.entity.ProfileEntity
import com.boostx.app.data.local.entity.SessionEntity
import com.boostx.app.data.local.entity.SessionMemorySampleEntity
import com.boostx.app.domain.model.Profile

@Database(
    entities = [
        GameEntity::class,
        ProfileEntity::class,
        SessionEntity::class,
        CleanupRunEntity::class,
        KeepAppEntity::class,
        SessionMemorySampleEntity::class,
    ],
    version = BoostXDatabase.DATABASE_VERSION,
    exportSchema = true,
)
@TypeConverters(BoostXConverters::class)
abstract class BoostXDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
    abstract fun profileDao(): ProfileDao
    abstract fun sessionDao(): SessionDao
    abstract fun cleanupRunDao(): CleanupRunDao
    abstract fun keepAppDao(): KeepAppDao
    abstract fun sessionMemorySampleDao(): SessionMemorySampleDao

    companion object {
        const val DATABASE_NAME = "boostx.db"
        const val DATABASE_VERSION = 2

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `profiles` ADD COLUMN `cleanupAggressiveness` TEXT NOT NULL DEFAULT 'BALANCED'",
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cleanup_runs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `startedAt` INTEGER NOT NULL,
                        `availableBeforeMb` INTEGER NOT NULL,
                        `availableAfterMb` INTEGER NOT NULL,
                        `freedMb` INTEGER NOT NULL,
                        `killedCount` INTEGER NOT NULL,
                        `durationMs` INTEGER NOT NULL,
                        `mode` TEXT NOT NULL,
                        `aggressiveness` TEXT NOT NULL,
                        `trigger` TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_cleanup_runs_startedAt` ON `cleanup_runs` (`startedAt`)",
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `keep_apps` (
                        `packageName` TEXT NOT NULL,
                        PRIMARY KEY(`packageName`)
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `session_memory_samples` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sessionId` INTEGER NOT NULL,
                        `tOffsetSec` INTEGER NOT NULL,
                        `availableMb` INTEGER NOT NULL,
                        FOREIGN KEY(`sessionId`) REFERENCES `sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_session_memory_samples_sessionId_tOffsetSec` " +
                        "ON `session_memory_samples` (`sessionId`, `tOffsetSec`)",
                )
            }
        }

        fun seedDefaultProfileCallback(): Callback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val default = Profile.createDefault()
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO profiles (
                        id, name, dnd, freeMemory, cleanupAggressiveness, floatingStats,
                        keepScreenOn, lockBrightness, brightnessPercent, orientation,
                        overheatAlert, overheatTempC, lowBatteryAlert, lowBatteryPercent, pingHost
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """.trimIndent(),
                    arrayOf<Any>(
                        default.id,
                        default.name,
                        if (default.dnd) 1 else 0,
                        if (default.freeMemory) 1 else 0,
                        default.cleanupAggressiveness.name,
                        if (default.floatingStats) 1 else 0,
                        if (default.keepScreenOn) 1 else 0,
                        if (default.lockBrightness) 1 else 0,
                        default.brightnessPercent,
                        default.orientation.name,
                        if (default.overheatAlert) 1 else 0,
                        default.overheatTempC,
                        if (default.lowBatteryAlert) 1 else 0,
                        default.lowBatteryPercent,
                        default.pingHost,
                    ),
                )
            }
        }
    }
}
