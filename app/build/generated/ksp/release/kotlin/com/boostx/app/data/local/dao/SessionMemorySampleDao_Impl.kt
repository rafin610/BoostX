package com.boostx.app.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.boostx.app.`data`.local.entity.SessionMemorySampleEntity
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
public class SessionMemorySampleDao_Impl(
  __db: RoomDatabase,
) : SessionMemorySampleDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSessionMemorySampleEntity:
      EntityInsertAdapter<SessionMemorySampleEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSessionMemorySampleEntity = object : EntityInsertAdapter<SessionMemorySampleEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `session_memory_samples` (`id`,`sessionId`,`tOffsetSec`,`availableMb`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SessionMemorySampleEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.sessionId)
        statement.bindLong(3, entity.tOffsetSec.toLong())
        statement.bindLong(4, entity.availableMb)
      }
    }
  }

  public override suspend fun insertAll(samples: List<SessionMemorySampleEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSessionMemorySampleEntity.insert(_connection, samples)
  }

  public override fun observeForSession(sessionId: Long): Flow<List<SessionMemorySampleEntity>> {
    val _sql: String = "SELECT * FROM session_memory_samples WHERE sessionId = ? ORDER BY tOffsetSec ASC"
    return createFlow(__db, false, arrayOf("session_memory_samples")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sessionId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfTOffsetSec: Int = getColumnIndexOrThrow(_stmt, "tOffsetSec")
        val _columnIndexOfAvailableMb: Int = getColumnIndexOrThrow(_stmt, "availableMb")
        val _result: MutableList<SessionMemorySampleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionMemorySampleEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpTOffsetSec: Int
          _tmpTOffsetSec = _stmt.getLong(_columnIndexOfTOffsetSec).toInt()
          val _tmpAvailableMb: Long
          _tmpAvailableMb = _stmt.getLong(_columnIndexOfAvailableMb)
          _item = SessionMemorySampleEntity(_tmpId,_tmpSessionId,_tmpTOffsetSec,_tmpAvailableMb)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getForSession(sessionId: Long): List<SessionMemorySampleEntity> {
    val _sql: String = "SELECT * FROM session_memory_samples WHERE sessionId = ? ORDER BY tOffsetSec ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sessionId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfTOffsetSec: Int = getColumnIndexOrThrow(_stmt, "tOffsetSec")
        val _columnIndexOfAvailableMb: Int = getColumnIndexOrThrow(_stmt, "availableMb")
        val _result: MutableList<SessionMemorySampleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionMemorySampleEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpTOffsetSec: Int
          _tmpTOffsetSec = _stmt.getLong(_columnIndexOfTOffsetSec).toInt()
          val _tmpAvailableMb: Long
          _tmpAvailableMb = _stmt.getLong(_columnIndexOfAvailableMb)
          _item = SessionMemorySampleEntity(_tmpId,_tmpSessionId,_tmpTOffsetSec,_tmpAvailableMb)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeLatestSessionSamples(): Flow<List<SessionMemorySampleEntity>> {
    val _sql: String = "SELECT * FROM session_memory_samples WHERE sessionId = (SELECT id FROM sessions ORDER BY startedAt DESC, id DESC LIMIT 1) ORDER BY tOffsetSec ASC"
    return createFlow(__db, false, arrayOf("session_memory_samples", "sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfTOffsetSec: Int = getColumnIndexOrThrow(_stmt, "tOffsetSec")
        val _columnIndexOfAvailableMb: Int = getColumnIndexOrThrow(_stmt, "availableMb")
        val _result: MutableList<SessionMemorySampleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionMemorySampleEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpTOffsetSec: Int
          _tmpTOffsetSec = _stmt.getLong(_columnIndexOfTOffsetSec).toInt()
          val _tmpAvailableMb: Long
          _tmpAvailableMb = _stmt.getLong(_columnIndexOfAvailableMb)
          _item = SessionMemorySampleEntity(_tmpId,_tmpSessionId,_tmpTOffsetSec,_tmpAvailableMb)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAllSamples(): Flow<List<SessionMemorySampleEntity>> {
    val _sql: String = "SELECT * FROM session_memory_samples ORDER BY sessionId DESC, tOffsetSec ASC"
    return createFlow(__db, false, arrayOf("session_memory_samples")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfSessionId: Int = getColumnIndexOrThrow(_stmt, "sessionId")
        val _columnIndexOfTOffsetSec: Int = getColumnIndexOrThrow(_stmt, "tOffsetSec")
        val _columnIndexOfAvailableMb: Int = getColumnIndexOrThrow(_stmt, "availableMb")
        val _result: MutableList<SessionMemorySampleEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionMemorySampleEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpSessionId: Long
          _tmpSessionId = _stmt.getLong(_columnIndexOfSessionId)
          val _tmpTOffsetSec: Int
          _tmpTOffsetSec = _stmt.getLong(_columnIndexOfTOffsetSec).toInt()
          val _tmpAvailableMb: Long
          _tmpAvailableMb = _stmt.getLong(_columnIndexOfAvailableMb)
          _item = SessionMemorySampleEntity(_tmpId,_tmpSessionId,_tmpTOffsetSec,_tmpAvailableMb)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteForSession(sessionId: Long) {
    val _sql: String = "DELETE FROM session_memory_samples WHERE sessionId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sessionId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAll() {
    val _sql: String = "DELETE FROM session_memory_samples"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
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
