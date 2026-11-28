package com.boostx.app.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.boostx.app.`data`.local.BoostXConverters
import com.boostx.app.`data`.local.entity.CleanupRunEntity
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.CleanupMode
import com.boostx.app.domain.model.CleanupTrigger
import javax.`annotation`.processing.Generated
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
public class CleanupRunDao_Impl(
  __db: RoomDatabase,
) : CleanupRunDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfCleanupRunEntity: EntityInsertAdapter<CleanupRunEntity>

  private val __boostXConverters: BoostXConverters = BoostXConverters()
  init {
    this.__db = __db
    this.__insertAdapterOfCleanupRunEntity = object : EntityInsertAdapter<CleanupRunEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `cleanup_runs` (`id`,`startedAt`,`availableBeforeMb`,`availableAfterMb`,`freedMb`,`killedCount`,`durationMs`,`mode`,`aggressiveness`,`trigger`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CleanupRunEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.startedAt)
        statement.bindLong(3, entity.availableBeforeMb)
        statement.bindLong(4, entity.availableAfterMb)
        statement.bindLong(5, entity.freedMb)
        statement.bindLong(6, entity.killedCount.toLong())
        statement.bindLong(7, entity.durationMs)
        val _tmp: String = __boostXConverters.fromCleanupMode(entity.mode)
        statement.bindText(8, _tmp)
        val _tmp_1: String = __boostXConverters.fromCleanupAggressiveness(entity.aggressiveness)
        statement.bindText(9, _tmp_1)
        val _tmp_2: String = __boostXConverters.fromCleanupTrigger(entity.trigger)
        statement.bindText(10, _tmp_2)
      }
    }
  }

  public override suspend fun insert(run: CleanupRunEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfCleanupRunEntity.insertAndReturnId(_connection, run)
    _result
  }

  public override fun observeRecent(limit: Int): Flow<List<CleanupRunEntity>> {
    val _sql: String = "SELECT * FROM cleanup_runs ORDER BY startedAt DESC, id DESC LIMIT ?"
    return createFlow(__db, false, arrayOf("cleanup_runs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfAvailableBeforeMb: Int = getColumnIndexOrThrow(_stmt, "availableBeforeMb")
        val _columnIndexOfAvailableAfterMb: Int = getColumnIndexOrThrow(_stmt, "availableAfterMb")
        val _columnIndexOfFreedMb: Int = getColumnIndexOrThrow(_stmt, "freedMb")
        val _columnIndexOfKilledCount: Int = getColumnIndexOrThrow(_stmt, "killedCount")
        val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
        val _columnIndexOfMode: Int = getColumnIndexOrThrow(_stmt, "mode")
        val _columnIndexOfAggressiveness: Int = getColumnIndexOrThrow(_stmt, "aggressiveness")
        val _columnIndexOfTrigger: Int = getColumnIndexOrThrow(_stmt, "trigger")
        val _result: MutableList<CleanupRunEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CleanupRunEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpAvailableBeforeMb: Long
          _tmpAvailableBeforeMb = _stmt.getLong(_columnIndexOfAvailableBeforeMb)
          val _tmpAvailableAfterMb: Long
          _tmpAvailableAfterMb = _stmt.getLong(_columnIndexOfAvailableAfterMb)
          val _tmpFreedMb: Long
          _tmpFreedMb = _stmt.getLong(_columnIndexOfFreedMb)
          val _tmpKilledCount: Int
          _tmpKilledCount = _stmt.getLong(_columnIndexOfKilledCount).toInt()
          val _tmpDurationMs: Long
          _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
          val _tmpMode: CleanupMode
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMode)
          _tmpMode = __boostXConverters.toCleanupMode(_tmp)
          val _tmpAggressiveness: CleanupAggressiveness
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfAggressiveness)
          _tmpAggressiveness = __boostXConverters.toCleanupAggressiveness(_tmp_1)
          val _tmpTrigger: CleanupTrigger
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfTrigger)
          _tmpTrigger = __boostXConverters.toCleanupTrigger(_tmp_2)
          _item = CleanupRunEntity(_tmpId,_tmpStartedAt,_tmpAvailableBeforeMb,_tmpAvailableAfterMb,_tmpFreedMb,_tmpKilledCount,_tmpDurationMs,_tmpMode,_tmpAggressiveness,_tmpTrigger)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeLatest(): Flow<CleanupRunEntity?> {
    val _sql: String = "SELECT * FROM cleanup_runs ORDER BY startedAt DESC, id DESC LIMIT 1"
    return createFlow(__db, false, arrayOf("cleanup_runs")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfAvailableBeforeMb: Int = getColumnIndexOrThrow(_stmt, "availableBeforeMb")
        val _columnIndexOfAvailableAfterMb: Int = getColumnIndexOrThrow(_stmt, "availableAfterMb")
        val _columnIndexOfFreedMb: Int = getColumnIndexOrThrow(_stmt, "freedMb")
        val _columnIndexOfKilledCount: Int = getColumnIndexOrThrow(_stmt, "killedCount")
        val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
        val _columnIndexOfMode: Int = getColumnIndexOrThrow(_stmt, "mode")
        val _columnIndexOfAggressiveness: Int = getColumnIndexOrThrow(_stmt, "aggressiveness")
        val _columnIndexOfTrigger: Int = getColumnIndexOrThrow(_stmt, "trigger")
        val _result: CleanupRunEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpAvailableBeforeMb: Long
          _tmpAvailableBeforeMb = _stmt.getLong(_columnIndexOfAvailableBeforeMb)
          val _tmpAvailableAfterMb: Long
          _tmpAvailableAfterMb = _stmt.getLong(_columnIndexOfAvailableAfterMb)
          val _tmpFreedMb: Long
          _tmpFreedMb = _stmt.getLong(_columnIndexOfFreedMb)
          val _tmpKilledCount: Int
          _tmpKilledCount = _stmt.getLong(_columnIndexOfKilledCount).toInt()
          val _tmpDurationMs: Long
          _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
          val _tmpMode: CleanupMode
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMode)
          _tmpMode = __boostXConverters.toCleanupMode(_tmp)
          val _tmpAggressiveness: CleanupAggressiveness
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfAggressiveness)
          _tmpAggressiveness = __boostXConverters.toCleanupAggressiveness(_tmp_1)
          val _tmpTrigger: CleanupTrigger
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfTrigger)
          _tmpTrigger = __boostXConverters.toCleanupTrigger(_tmp_2)
          _result = CleanupRunEntity(_tmpId,_tmpStartedAt,_tmpAvailableBeforeMb,_tmpAvailableAfterMb,_tmpFreedMb,_tmpKilledCount,_tmpDurationMs,_tmpMode,_tmpAggressiveness,_tmpTrigger)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLatest(): CleanupRunEntity? {
    val _sql: String = "SELECT * FROM cleanup_runs ORDER BY startedAt DESC, id DESC LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfAvailableBeforeMb: Int = getColumnIndexOrThrow(_stmt, "availableBeforeMb")
        val _columnIndexOfAvailableAfterMb: Int = getColumnIndexOrThrow(_stmt, "availableAfterMb")
        val _columnIndexOfFreedMb: Int = getColumnIndexOrThrow(_stmt, "freedMb")
        val _columnIndexOfKilledCount: Int = getColumnIndexOrThrow(_stmt, "killedCount")
        val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
        val _columnIndexOfMode: Int = getColumnIndexOrThrow(_stmt, "mode")
        val _columnIndexOfAggressiveness: Int = getColumnIndexOrThrow(_stmt, "aggressiveness")
        val _columnIndexOfTrigger: Int = getColumnIndexOrThrow(_stmt, "trigger")
        val _result: CleanupRunEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpAvailableBeforeMb: Long
          _tmpAvailableBeforeMb = _stmt.getLong(_columnIndexOfAvailableBeforeMb)
          val _tmpAvailableAfterMb: Long
          _tmpAvailableAfterMb = _stmt.getLong(_columnIndexOfAvailableAfterMb)
          val _tmpFreedMb: Long
          _tmpFreedMb = _stmt.getLong(_columnIndexOfFreedMb)
          val _tmpKilledCount: Int
          _tmpKilledCount = _stmt.getLong(_columnIndexOfKilledCount).toInt()
          val _tmpDurationMs: Long
          _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
          val _tmpMode: CleanupMode
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMode)
          _tmpMode = __boostXConverters.toCleanupMode(_tmp)
          val _tmpAggressiveness: CleanupAggressiveness
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfAggressiveness)
          _tmpAggressiveness = __boostXConverters.toCleanupAggressiveness(_tmp_1)
          val _tmpTrigger: CleanupTrigger
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfTrigger)
          _tmpTrigger = __boostXConverters.toCleanupTrigger(_tmp_2)
          _result = CleanupRunEntity(_tmpId,_tmpStartedAt,_tmpAvailableBeforeMb,_tmpAvailableAfterMb,_tmpFreedMb,_tmpKilledCount,_tmpDurationMs,_tmpMode,_tmpAggressiveness,_tmpTrigger)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getRecent(limit: Int): List<CleanupRunEntity> {
    val _sql: String = "SELECT * FROM cleanup_runs ORDER BY startedAt DESC, id DESC LIMIT ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfAvailableBeforeMb: Int = getColumnIndexOrThrow(_stmt, "availableBeforeMb")
        val _columnIndexOfAvailableAfterMb: Int = getColumnIndexOrThrow(_stmt, "availableAfterMb")
        val _columnIndexOfFreedMb: Int = getColumnIndexOrThrow(_stmt, "freedMb")
        val _columnIndexOfKilledCount: Int = getColumnIndexOrThrow(_stmt, "killedCount")
        val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
        val _columnIndexOfMode: Int = getColumnIndexOrThrow(_stmt, "mode")
        val _columnIndexOfAggressiveness: Int = getColumnIndexOrThrow(_stmt, "aggressiveness")
        val _columnIndexOfTrigger: Int = getColumnIndexOrThrow(_stmt, "trigger")
        val _result: MutableList<CleanupRunEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CleanupRunEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpAvailableBeforeMb: Long
          _tmpAvailableBeforeMb = _stmt.getLong(_columnIndexOfAvailableBeforeMb)
          val _tmpAvailableAfterMb: Long
          _tmpAvailableAfterMb = _stmt.getLong(_columnIndexOfAvailableAfterMb)
          val _tmpFreedMb: Long
          _tmpFreedMb = _stmt.getLong(_columnIndexOfFreedMb)
          val _tmpKilledCount: Int
          _tmpKilledCount = _stmt.getLong(_columnIndexOfKilledCount).toInt()
          val _tmpDurationMs: Long
          _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
          val _tmpMode: CleanupMode
          val _tmp: String
          _tmp = _stmt.getText(_columnIndexOfMode)
          _tmpMode = __boostXConverters.toCleanupMode(_tmp)
          val _tmpAggressiveness: CleanupAggressiveness
          val _tmp_1: String
          _tmp_1 = _stmt.getText(_columnIndexOfAggressiveness)
          _tmpAggressiveness = __boostXConverters.toCleanupAggressiveness(_tmp_1)
          val _tmpTrigger: CleanupTrigger
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfTrigger)
          _tmpTrigger = __boostXConverters.toCleanupTrigger(_tmp_2)
          _item = CleanupRunEntity(_tmpId,_tmpStartedAt,_tmpAvailableBeforeMb,_tmpAvailableAfterMb,_tmpFreedMb,_tmpKilledCount,_tmpDurationMs,_tmpMode,_tmpAggressiveness,_tmpTrigger)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAll() {
    val _sql: String = "DELETE FROM cleanup_runs"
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
