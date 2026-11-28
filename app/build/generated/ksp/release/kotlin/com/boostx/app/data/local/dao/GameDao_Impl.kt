package com.boostx.app.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.boostx.app.`data`.local.entity.GameEntity
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class GameDao_Impl(
  __db: RoomDatabase,
) : GameDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfGameEntity: EntityInsertAdapter<GameEntity>

  private val __upsertAdapterOfGameEntity: EntityUpsertAdapter<GameEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfGameEntity = object : EntityInsertAdapter<GameEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `games` (`packageName`,`name`,`lastPlayedAt`,`totalPlayMs`,`profileId`) VALUES (?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: GameEntity) {
        statement.bindText(1, entity.packageName)
        statement.bindText(2, entity.name)
        val _tmpLastPlayedAt: Long? = entity.lastPlayedAt
        if (_tmpLastPlayedAt == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpLastPlayedAt)
        }
        statement.bindLong(4, entity.totalPlayMs)
        statement.bindLong(5, entity.profileId)
      }
    }
    this.__upsertAdapterOfGameEntity = EntityUpsertAdapter<GameEntity>(object : EntityInsertAdapter<GameEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `games` (`packageName`,`name`,`lastPlayedAt`,`totalPlayMs`,`profileId`) VALUES (?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: GameEntity) {
        statement.bindText(1, entity.packageName)
        statement.bindText(2, entity.name)
        val _tmpLastPlayedAt: Long? = entity.lastPlayedAt
        if (_tmpLastPlayedAt == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpLastPlayedAt)
        }
        statement.bindLong(4, entity.totalPlayMs)
        statement.bindLong(5, entity.profileId)
      }
    }, object : EntityDeleteOrUpdateAdapter<GameEntity>() {
      protected override fun createQuery(): String = "UPDATE `games` SET `packageName` = ?,`name` = ?,`lastPlayedAt` = ?,`totalPlayMs` = ?,`profileId` = ? WHERE `packageName` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: GameEntity) {
        statement.bindText(1, entity.packageName)
        statement.bindText(2, entity.name)
        val _tmpLastPlayedAt: Long? = entity.lastPlayedAt
        if (_tmpLastPlayedAt == null) {
          statement.bindNull(3)
        } else {
          statement.bindLong(3, _tmpLastPlayedAt)
        }
        statement.bindLong(4, entity.totalPlayMs)
        statement.bindLong(5, entity.profileId)
        statement.bindText(6, entity.packageName)
      }
    })
  }

  public override suspend fun insertIgnore(games: List<GameEntity>): List<Long> = performSuspending(__db, false, true) { _connection ->
    val _result: List<Long> = __insertAdapterOfGameEntity.insertAndReturnIdsList(_connection, games)
    _result
  }

  public override suspend fun upsert(game: GameEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfGameEntity.upsert(_connection, game)
  }

  public override fun observeAll(): Flow<List<GameEntity>> {
    val _sql: String = """
        |
        |        SELECT * FROM games
        |        ORDER BY CASE WHEN lastPlayedAt IS NULL THEN 1 ELSE 0 END,
        |                 lastPlayedAt DESC,
        |                 name COLLATE NOCASE ASC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("games")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfLastPlayedAt: Int = getColumnIndexOrThrow(_stmt, "lastPlayedAt")
        val _columnIndexOfTotalPlayMs: Int = getColumnIndexOrThrow(_stmt, "totalPlayMs")
        val _columnIndexOfProfileId: Int = getColumnIndexOrThrow(_stmt, "profileId")
        val _result: MutableList<GameEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: GameEntity
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpLastPlayedAt: Long?
          if (_stmt.isNull(_columnIndexOfLastPlayedAt)) {
            _tmpLastPlayedAt = null
          } else {
            _tmpLastPlayedAt = _stmt.getLong(_columnIndexOfLastPlayedAt)
          }
          val _tmpTotalPlayMs: Long
          _tmpTotalPlayMs = _stmt.getLong(_columnIndexOfTotalPlayMs)
          val _tmpProfileId: Long
          _tmpProfileId = _stmt.getLong(_columnIndexOfProfileId)
          _item = GameEntity(_tmpPackageName,_tmpName,_tmpLastPlayedAt,_tmpTotalPlayMs,_tmpProfileId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeMostRecent(): Flow<GameEntity?> {
    val _sql: String = """
        |
        |        SELECT * FROM games
        |        ORDER BY CASE WHEN lastPlayedAt IS NULL THEN 1 ELSE 0 END,
        |                 lastPlayedAt DESC,
        |                 name COLLATE NOCASE ASC
        |        LIMIT 1
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("games")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfLastPlayedAt: Int = getColumnIndexOrThrow(_stmt, "lastPlayedAt")
        val _columnIndexOfTotalPlayMs: Int = getColumnIndexOrThrow(_stmt, "totalPlayMs")
        val _columnIndexOfProfileId: Int = getColumnIndexOrThrow(_stmt, "profileId")
        val _result: GameEntity?
        if (_stmt.step()) {
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpLastPlayedAt: Long?
          if (_stmt.isNull(_columnIndexOfLastPlayedAt)) {
            _tmpLastPlayedAt = null
          } else {
            _tmpLastPlayedAt = _stmt.getLong(_columnIndexOfLastPlayedAt)
          }
          val _tmpTotalPlayMs: Long
          _tmpTotalPlayMs = _stmt.getLong(_columnIndexOfTotalPlayMs)
          val _tmpProfileId: Long
          _tmpProfileId = _stmt.getLong(_columnIndexOfProfileId)
          _result = GameEntity(_tmpPackageName,_tmpName,_tmpLastPlayedAt,_tmpTotalPlayMs,_tmpProfileId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getByPackage(packageName: String): GameEntity? {
    val _sql: String = "SELECT * FROM games WHERE packageName = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, packageName)
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfLastPlayedAt: Int = getColumnIndexOrThrow(_stmt, "lastPlayedAt")
        val _columnIndexOfTotalPlayMs: Int = getColumnIndexOrThrow(_stmt, "totalPlayMs")
        val _columnIndexOfProfileId: Int = getColumnIndexOrThrow(_stmt, "profileId")
        val _result: GameEntity?
        if (_stmt.step()) {
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpLastPlayedAt: Long?
          if (_stmt.isNull(_columnIndexOfLastPlayedAt)) {
            _tmpLastPlayedAt = null
          } else {
            _tmpLastPlayedAt = _stmt.getLong(_columnIndexOfLastPlayedAt)
          }
          val _tmpTotalPlayMs: Long
          _tmpTotalPlayMs = _stmt.getLong(_columnIndexOfTotalPlayMs)
          val _tmpProfileId: Long
          _tmpProfileId = _stmt.getLong(_columnIndexOfProfileId)
          _result = GameEntity(_tmpPackageName,_tmpName,_tmpLastPlayedAt,_tmpTotalPlayMs,_tmpProfileId)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAll(): List<GameEntity> {
    val _sql: String = """
        |
        |        SELECT * FROM games
        |        ORDER BY CASE WHEN lastPlayedAt IS NULL THEN 1 ELSE 0 END,
        |                 lastPlayedAt DESC,
        |                 name COLLATE NOCASE ASC
        |        
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfLastPlayedAt: Int = getColumnIndexOrThrow(_stmt, "lastPlayedAt")
        val _columnIndexOfTotalPlayMs: Int = getColumnIndexOrThrow(_stmt, "totalPlayMs")
        val _columnIndexOfProfileId: Int = getColumnIndexOrThrow(_stmt, "profileId")
        val _result: MutableList<GameEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: GameEntity
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpLastPlayedAt: Long?
          if (_stmt.isNull(_columnIndexOfLastPlayedAt)) {
            _tmpLastPlayedAt = null
          } else {
            _tmpLastPlayedAt = _stmt.getLong(_columnIndexOfLastPlayedAt)
          }
          val _tmpTotalPlayMs: Long
          _tmpTotalPlayMs = _stmt.getLong(_columnIndexOfTotalPlayMs)
          val _tmpProfileId: Long
          _tmpProfileId = _stmt.getLong(_columnIndexOfProfileId)
          _item = GameEntity(_tmpPackageName,_tmpName,_tmpLastPlayedAt,_tmpTotalPlayMs,_tmpProfileId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateName(packageName: String, name: String) {
    val _sql: String = "UPDATE games SET name = ? WHERE packageName = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, name)
        _argIndex = 2
        _stmt.bindText(_argIndex, packageName)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateProfileId(packageName: String, profileId: Long) {
    val _sql: String = "UPDATE games SET profileId = ? WHERE packageName = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, profileId)
        _argIndex = 2
        _stmt.bindText(_argIndex, packageName)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun resetProfileToDefault(oldProfileId: Long, defaultProfileId: Long) {
    val _sql: String = "UPDATE games SET profileId = ? WHERE profileId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, defaultProfileId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, oldProfileId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun recordSessionPlayed(
    packageName: String,
    endedAt: Long,
    durationMs: Long,
  ) {
    val _sql: String = """
        |
        |        UPDATE games
        |        SET lastPlayedAt = ?,
        |            totalPlayMs = totalPlayMs + ?
        |        WHERE packageName = ?
        |        
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, endedAt)
        _argIndex = 2
        _stmt.bindLong(_argIndex, durationMs)
        _argIndex = 3
        _stmt.bindText(_argIndex, packageName)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteByPackage(packageName: String) {
    val _sql: String = "DELETE FROM games WHERE packageName = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, packageName)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
