package com.boostx.app.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.boostx.app.`data`.local.dao.CleanupRunDao
import com.boostx.app.`data`.local.dao.CleanupRunDao_Impl
import com.boostx.app.`data`.local.dao.GameDao
import com.boostx.app.`data`.local.dao.GameDao_Impl
import com.boostx.app.`data`.local.dao.KeepAppDao
import com.boostx.app.`data`.local.dao.KeepAppDao_Impl
import com.boostx.app.`data`.local.dao.ProfileDao
import com.boostx.app.`data`.local.dao.ProfileDao_Impl
import com.boostx.app.`data`.local.dao.SessionDao
import com.boostx.app.`data`.local.dao.SessionDao_Impl
import com.boostx.app.`data`.local.dao.SessionMemorySampleDao
import com.boostx.app.`data`.local.dao.SessionMemorySampleDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class BoostXDatabase_Impl : BoostXDatabase() {
  private val _gameDao: Lazy<GameDao> = lazy {
    GameDao_Impl(this)
  }

  private val _profileDao: Lazy<ProfileDao> = lazy {
    ProfileDao_Impl(this)
  }

  private val _sessionDao: Lazy<SessionDao> = lazy {
    SessionDao_Impl(this)
  }

  private val _cleanupRunDao: Lazy<CleanupRunDao> = lazy {
    CleanupRunDao_Impl(this)
  }

  private val _keepAppDao: Lazy<KeepAppDao> = lazy {
    KeepAppDao_Impl(this)
  }

  private val _sessionMemorySampleDao: Lazy<SessionMemorySampleDao> = lazy {
    SessionMemorySampleDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(2, "00f22093bd3041d06e218c126aa4f3cd", "cb1063b9827a8cb680eeab1c1782728f") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `games` (`packageName` TEXT NOT NULL, `name` TEXT NOT NULL, `lastPlayedAt` INTEGER, `totalPlayMs` INTEGER NOT NULL, `profileId` INTEGER NOT NULL, PRIMARY KEY(`packageName`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_games_profileId` ON `games` (`profileId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_games_lastPlayedAt` ON `games` (`lastPlayedAt`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `profiles` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `dnd` INTEGER NOT NULL, `freeMemory` INTEGER NOT NULL, `cleanupAggressiveness` TEXT NOT NULL DEFAULT 'BALANCED', `floatingStats` INTEGER NOT NULL, `keepScreenOn` INTEGER NOT NULL, `lockBrightness` INTEGER NOT NULL, `brightnessPercent` INTEGER NOT NULL, `orientation` TEXT NOT NULL, `overheatAlert` INTEGER NOT NULL, `overheatTempC` INTEGER NOT NULL, `lowBatteryAlert` INTEGER NOT NULL, `lowBatteryPercent` INTEGER NOT NULL, `pingHost` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `packageName` TEXT NOT NULL, `startedAt` INTEGER NOT NULL, `endedAt` INTEGER NOT NULL, `avgTempC` REAL NOT NULL, `batteryDropPercent` INTEGER NOT NULL, `memoryFreedMb` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_sessions_packageName` ON `sessions` (`packageName`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_sessions_startedAt` ON `sessions` (`startedAt`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `cleanup_runs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `startedAt` INTEGER NOT NULL, `availableBeforeMb` INTEGER NOT NULL, `availableAfterMb` INTEGER NOT NULL, `freedMb` INTEGER NOT NULL, `killedCount` INTEGER NOT NULL, `durationMs` INTEGER NOT NULL, `mode` TEXT NOT NULL, `aggressiveness` TEXT NOT NULL, `trigger` TEXT NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_cleanup_runs_startedAt` ON `cleanup_runs` (`startedAt`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `keep_apps` (`packageName` TEXT NOT NULL, PRIMARY KEY(`packageName`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `session_memory_samples` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `tOffsetSec` INTEGER NOT NULL, `availableMb` INTEGER NOT NULL, FOREIGN KEY(`sessionId`) REFERENCES `sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_session_memory_samples_sessionId_tOffsetSec` ON `session_memory_samples` (`sessionId`, `tOffsetSec`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '00f22093bd3041d06e218c126aa4f3cd')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `games`")
        connection.execSQL("DROP TABLE IF EXISTS `profiles`")
        connection.execSQL("DROP TABLE IF EXISTS `sessions`")
        connection.execSQL("DROP TABLE IF EXISTS `cleanup_runs`")
        connection.execSQL("DROP TABLE IF EXISTS `keep_apps`")
        connection.execSQL("DROP TABLE IF EXISTS `session_memory_samples`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsGames: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsGames.put("packageName", TableInfo.Column("packageName", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGames.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGames.put("lastPlayedAt", TableInfo.Column("lastPlayedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGames.put("totalPlayMs", TableInfo.Column("totalPlayMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGames.put("profileId", TableInfo.Column("profileId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysGames: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesGames: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesGames.add(TableInfo.Index("index_games_profileId", false, listOf("profileId"), listOf("ASC")))
        _indicesGames.add(TableInfo.Index("index_games_lastPlayedAt", false, listOf("lastPlayedAt"), listOf("ASC")))
        val _infoGames: TableInfo = TableInfo("games", _columnsGames, _foreignKeysGames, _indicesGames)
        val _existingGames: TableInfo = read(connection, "games")
        if (!_infoGames.equals(_existingGames)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |games(com.boostx.app.data.local.entity.GameEntity).
              | Expected:
              |""".trimMargin() + _infoGames + """
              |
              | Found:
              |""".trimMargin() + _existingGames)
        }
        val _columnsProfiles: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsProfiles.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("dnd", TableInfo.Column("dnd", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("freeMemory", TableInfo.Column("freeMemory", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("cleanupAggressiveness", TableInfo.Column("cleanupAggressiveness", "TEXT", true, 0, "'BALANCED'", TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("floatingStats", TableInfo.Column("floatingStats", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("keepScreenOn", TableInfo.Column("keepScreenOn", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("lockBrightness", TableInfo.Column("lockBrightness", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("brightnessPercent", TableInfo.Column("brightnessPercent", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("orientation", TableInfo.Column("orientation", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("overheatAlert", TableInfo.Column("overheatAlert", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("overheatTempC", TableInfo.Column("overheatTempC", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("lowBatteryAlert", TableInfo.Column("lowBatteryAlert", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("lowBatteryPercent", TableInfo.Column("lowBatteryPercent", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsProfiles.put("pingHost", TableInfo.Column("pingHost", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysProfiles: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesProfiles: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoProfiles: TableInfo = TableInfo("profiles", _columnsProfiles, _foreignKeysProfiles, _indicesProfiles)
        val _existingProfiles: TableInfo = read(connection, "profiles")
        if (!_infoProfiles.equals(_existingProfiles)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |profiles(com.boostx.app.data.local.entity.ProfileEntity).
              | Expected:
              |""".trimMargin() + _infoProfiles + """
              |
              | Found:
              |""".trimMargin() + _existingProfiles)
        }
        val _columnsSessions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSessions.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessions.put("packageName", TableInfo.Column("packageName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessions.put("startedAt", TableInfo.Column("startedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessions.put("endedAt", TableInfo.Column("endedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessions.put("avgTempC", TableInfo.Column("avgTempC", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessions.put("batteryDropPercent", TableInfo.Column("batteryDropPercent", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessions.put("memoryFreedMb", TableInfo.Column("memoryFreedMb", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSessions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSessions: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSessions.add(TableInfo.Index("index_sessions_packageName", false, listOf("packageName"), listOf("ASC")))
        _indicesSessions.add(TableInfo.Index("index_sessions_startedAt", false, listOf("startedAt"), listOf("ASC")))
        val _infoSessions: TableInfo = TableInfo("sessions", _columnsSessions, _foreignKeysSessions, _indicesSessions)
        val _existingSessions: TableInfo = read(connection, "sessions")
        if (!_infoSessions.equals(_existingSessions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |sessions(com.boostx.app.data.local.entity.SessionEntity).
              | Expected:
              |""".trimMargin() + _infoSessions + """
              |
              | Found:
              |""".trimMargin() + _existingSessions)
        }
        val _columnsCleanupRuns: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCleanupRuns.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCleanupRuns.put("startedAt", TableInfo.Column("startedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCleanupRuns.put("availableBeforeMb", TableInfo.Column("availableBeforeMb", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCleanupRuns.put("availableAfterMb", TableInfo.Column("availableAfterMb", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCleanupRuns.put("freedMb", TableInfo.Column("freedMb", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCleanupRuns.put("killedCount", TableInfo.Column("killedCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCleanupRuns.put("durationMs", TableInfo.Column("durationMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCleanupRuns.put("mode", TableInfo.Column("mode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCleanupRuns.put("aggressiveness", TableInfo.Column("aggressiveness", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCleanupRuns.put("trigger", TableInfo.Column("trigger", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCleanupRuns: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCleanupRuns: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesCleanupRuns.add(TableInfo.Index("index_cleanup_runs_startedAt", false, listOf("startedAt"), listOf("ASC")))
        val _infoCleanupRuns: TableInfo = TableInfo("cleanup_runs", _columnsCleanupRuns, _foreignKeysCleanupRuns, _indicesCleanupRuns)
        val _existingCleanupRuns: TableInfo = read(connection, "cleanup_runs")
        if (!_infoCleanupRuns.equals(_existingCleanupRuns)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |cleanup_runs(com.boostx.app.data.local.entity.CleanupRunEntity).
              | Expected:
              |""".trimMargin() + _infoCleanupRuns + """
              |
              | Found:
              |""".trimMargin() + _existingCleanupRuns)
        }
        val _columnsKeepApps: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsKeepApps.put("packageName", TableInfo.Column("packageName", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysKeepApps: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesKeepApps: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoKeepApps: TableInfo = TableInfo("keep_apps", _columnsKeepApps, _foreignKeysKeepApps, _indicesKeepApps)
        val _existingKeepApps: TableInfo = read(connection, "keep_apps")
        if (!_infoKeepApps.equals(_existingKeepApps)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |keep_apps(com.boostx.app.data.local.entity.KeepAppEntity).
              | Expected:
              |""".trimMargin() + _infoKeepApps + """
              |
              | Found:
              |""".trimMargin() + _existingKeepApps)
        }
        val _columnsSessionMemorySamples: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSessionMemorySamples.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionMemorySamples.put("sessionId", TableInfo.Column("sessionId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionMemorySamples.put("tOffsetSec", TableInfo.Column("tOffsetSec", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionMemorySamples.put("availableMb", TableInfo.Column("availableMb", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSessionMemorySamples: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysSessionMemorySamples.add(TableInfo.ForeignKey("sessions", "CASCADE", "NO ACTION", listOf("sessionId"), listOf("id")))
        val _indicesSessionMemorySamples: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSessionMemorySamples.add(TableInfo.Index("index_session_memory_samples_sessionId_tOffsetSec", false, listOf("sessionId", "tOffsetSec"), listOf("ASC", "ASC")))
        val _infoSessionMemorySamples: TableInfo = TableInfo("session_memory_samples", _columnsSessionMemorySamples, _foreignKeysSessionMemorySamples, _indicesSessionMemorySamples)
        val _existingSessionMemorySamples: TableInfo = read(connection, "session_memory_samples")
        if (!_infoSessionMemorySamples.equals(_existingSessionMemorySamples)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |session_memory_samples(com.boostx.app.data.local.entity.SessionMemorySampleEntity).
              | Expected:
              |""".trimMargin() + _infoSessionMemorySamples + """
              |
              | Found:
              |""".trimMargin() + _existingSessionMemorySamples)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "games", "profiles", "sessions", "cleanup_runs", "keep_apps", "session_memory_samples")
  }

  public override fun clearAllTables() {
    super.performClear(true, "games", "profiles", "sessions", "cleanup_runs", "keep_apps", "session_memory_samples")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(GameDao::class, GameDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ProfileDao::class, ProfileDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(SessionDao::class, SessionDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(CleanupRunDao::class, CleanupRunDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(KeepAppDao::class, KeepAppDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(SessionMemorySampleDao::class, SessionMemorySampleDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun gameDao(): GameDao = _gameDao.value

  public override fun profileDao(): ProfileDao = _profileDao.value

  public override fun sessionDao(): SessionDao = _sessionDao.value

  public override fun cleanupRunDao(): CleanupRunDao = _cleanupRunDao.value

  public override fun keepAppDao(): KeepAppDao = _keepAppDao.value

  public override fun sessionMemorySampleDao(): SessionMemorySampleDao = _sessionMemorySampleDao.value
}
