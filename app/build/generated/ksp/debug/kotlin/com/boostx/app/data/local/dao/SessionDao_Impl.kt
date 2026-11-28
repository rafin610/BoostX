package com.boostx.app.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.boostx.app.`data`.local.entity.SessionEntity
import javax.`annotation`.processing.Generated
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class SessionDao_Impl(
  __db: RoomDatabase,
) : SessionDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSessionEntity: EntityInsertAdapter<SessionEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSessionEntity = object : EntityInsertAdapter<SessionEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `sessions` (`id`,`packageName`,`startedAt`,`endedAt`,`avgTempC`,`batteryDropPercent`,`memoryFreedMb`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SessionEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.packageName)
        statement.bindLong(3, entity.startedAt)
        statement.bindLong(4, entity.endedAt)
        statement.bindDouble(5, entity.avgTempC.toDouble())
        statement.bindLong(6, entity.batteryDropPercent.toLong())
        statement.bindLong(7, entity.memoryFreedMb)
      }
    }
  }

  public override suspend fun insert(session: SessionEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfSessionEntity.insertAndReturnId(_connection, session)
    _result
  }

  public override fun observeAll(): Flow<List<SessionEntity>> {
    val _sql: String = "SELECT * FROM sessions ORDER BY startedAt DESC"
    return createFlow(__db, false, arrayOf("sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfEndedAt: Int = getColumnIndexOrThrow(_stmt, "endedAt")
        val _columnIndexOfAvgTempC: Int = getColumnIndexOrThrow(_stmt, "avgTempC")
        val _columnIndexOfBatteryDropPercent: Int = getColumnIndexOrThrow(_stmt, "batteryDropPercent")
        val _columnIndexOfMemoryFreedMb: Int = getColumnIndexOrThrow(_stmt, "memoryFreedMb")
        val _result: MutableList<SessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpEndedAt: Long
          _tmpEndedAt = _stmt.getLong(_columnIndexOfEndedAt)
          val _tmpAvgTempC: Float
          _tmpAvgTempC = _stmt.getDouble(_columnIndexOfAvgTempC).toFloat()
          val _tmpBatteryDropPercent: Int
          _tmpBatteryDropPercent = _stmt.getLong(_columnIndexOfBatteryDropPercent).toInt()
          val _tmpMemoryFreedMb: Long
          _tmpMemoryFreedMb = _stmt.getLong(_columnIndexOfMemoryFreedMb)
          _item = SessionEntity(_tmpId,_tmpPackageName,_tmpStartedAt,_tmpEndedAt,_tmpAvgTempC,_tmpBatteryDropPercent,_tmpMemoryFreedMb)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSince(sinceEpochMs: Long): Flow<List<SessionEntity>> {
    val _sql: String = "SELECT * FROM sessions WHERE startedAt >= ? ORDER BY startedAt DESC"
    return createFlow(__db, false, arrayOf("sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, sinceEpochMs)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfEndedAt: Int = getColumnIndexOrThrow(_stmt, "endedAt")
        val _columnIndexOfAvgTempC: Int = getColumnIndexOrThrow(_stmt, "avgTempC")
        val _columnIndexOfBatteryDropPercent: Int = getColumnIndexOrThrow(_stmt, "batteryDropPercent")
        val _columnIndexOfMemoryFreedMb: Int = getColumnIndexOrThrow(_stmt, "memoryFreedMb")
        val _result: MutableList<SessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpEndedAt: Long
          _tmpEndedAt = _stmt.getLong(_columnIndexOfEndedAt)
          val _tmpAvgTempC: Float
          _tmpAvgTempC = _stmt.getDouble(_columnIndexOfAvgTempC).toFloat()
          val _tmpBatteryDropPercent: Int
          _tmpBatteryDropPercent = _stmt.getLong(_columnIndexOfBatteryDropPercent).toInt()
          val _tmpMemoryFreedMb: Long
          _tmpMemoryFreedMb = _stmt.getLong(_columnIndexOfMemoryFreedMb)
          _item = SessionEntity(_tmpId,_tmpPackageName,_tmpStartedAt,_tmpEndedAt,_tmpAvgTempC,_tmpBatteryDropPercent,_tmpMemoryFreedMb)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeForGame(packageName: String): Flow<List<SessionEntity>> {
    val _sql: String = "SELECT * FROM sessions WHERE packageName = ? ORDER BY startedAt DESC"
    return createFlow(__db, false, arrayOf("sessions")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, packageName)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfEndedAt: Int = getColumnIndexOrThrow(_stmt, "endedAt")
        val _columnIndexOfAvgTempC: Int = getColumnIndexOrThrow(_stmt, "avgTempC")
        val _columnIndexOfBatteryDropPercent: Int = getColumnIndexOrThrow(_stmt, "batteryDropPercent")
        val _columnIndexOfMemoryFreedMb: Int = getColumnIndexOrThrow(_stmt, "memoryFreedMb")
        val _result: MutableList<SessionEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SessionEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpEndedAt: Long
          _tmpEndedAt = _stmt.getLong(_columnIndexOfEndedAt)
          val _tmpAvgTempC: Float
          _tmpAvgTempC = _stmt.getDouble(_columnIndexOfAvgTempC).toFloat()
          val _tmpBatteryDropPercent: Int
          _tmpBatteryDropPercent = _stmt.getLong(_columnIndexOfBatteryDropPercent).toInt()
          val _tmpMemoryFreedMb: Long
          _tmpMemoryFreedMb = _stmt.getLong(_columnIndexOfMemoryFreedMb)
          _item = SessionEntity(_tmpId,_tmpPackageName,_tmpStartedAt,_tmpEndedAt,_tmpAvgTempC,_tmpBatteryDropPercent,_tmpMemoryFreedMb)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAll() {
    val _sql: String = "DELETE FROM sessions"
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
