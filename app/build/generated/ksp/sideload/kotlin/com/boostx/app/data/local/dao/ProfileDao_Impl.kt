package com.boostx.app.`data`.local.dao

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.boostx.app.`data`.local.BoostXConverters
import com.boostx.app.`data`.local.entity.ProfileEntity
import com.boostx.app.domain.model.CleanupAggressiveness
import com.boostx.app.domain.model.ScreenOrientation
import javax.`annotation`.processing.Generated
import kotlin.Boolean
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
public class ProfileDao_Impl(
  __db: RoomDatabase,
) : ProfileDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfProfileEntity: EntityInsertAdapter<ProfileEntity>

  private val __boostXConverters: BoostXConverters = BoostXConverters()

  private val __upsertAdapterOfProfileEntity: EntityUpsertAdapter<ProfileEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfProfileEntity = object : EntityInsertAdapter<ProfileEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `profiles` (`id`,`name`,`dnd`,`freeMemory`,`cleanupAggressiveness`,`floatingStats`,`keepScreenOn`,`lockBrightness`,`brightnessPercent`,`orientation`,`overheatAlert`,`overheatTempC`,`lowBatteryAlert`,`lowBatteryPercent`,`pingHost`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ProfileEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmp: Int = if (entity.dnd) 1 else 0
        statement.bindLong(3, _tmp.toLong())
        val _tmp_1: Int = if (entity.freeMemory) 1 else 0
        statement.bindLong(4, _tmp_1.toLong())
        val _tmp_2: String = __boostXConverters.fromCleanupAggressiveness(entity.cleanupAggressiveness)
        statement.bindText(5, _tmp_2)
        val _tmp_3: Int = if (entity.floatingStats) 1 else 0
        statement.bindLong(6, _tmp_3.toLong())
        val _tmp_4: Int = if (entity.keepScreenOn) 1 else 0
        statement.bindLong(7, _tmp_4.toLong())
        val _tmp_5: Int = if (entity.lockBrightness) 1 else 0
        statement.bindLong(8, _tmp_5.toLong())
        statement.bindLong(9, entity.brightnessPercent.toLong())
        val _tmp_6: String = __boostXConverters.fromScreenOrientation(entity.orientation)
        statement.bindText(10, _tmp_6)
        val _tmp_7: Int = if (entity.overheatAlert) 1 else 0
        statement.bindLong(11, _tmp_7.toLong())
        statement.bindLong(12, entity.overheatTempC.toLong())
        val _tmp_8: Int = if (entity.lowBatteryAlert) 1 else 0
        statement.bindLong(13, _tmp_8.toLong())
        statement.bindLong(14, entity.lowBatteryPercent.toLong())
        statement.bindText(15, entity.pingHost)
      }
    }
    this.__upsertAdapterOfProfileEntity = EntityUpsertAdapter<ProfileEntity>(object : EntityInsertAdapter<ProfileEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `profiles` (`id`,`name`,`dnd`,`freeMemory`,`cleanupAggressiveness`,`floatingStats`,`keepScreenOn`,`lockBrightness`,`brightnessPercent`,`orientation`,`overheatAlert`,`overheatTempC`,`lowBatteryAlert`,`lowBatteryPercent`,`pingHost`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ProfileEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmp: Int = if (entity.dnd) 1 else 0
        statement.bindLong(3, _tmp.toLong())
        val _tmp_1: Int = if (entity.freeMemory) 1 else 0
        statement.bindLong(4, _tmp_1.toLong())
        val _tmp_2: String = __boostXConverters.fromCleanupAggressiveness(entity.cleanupAggressiveness)
        statement.bindText(5, _tmp_2)
        val _tmp_3: Int = if (entity.floatingStats) 1 else 0
        statement.bindLong(6, _tmp_3.toLong())
        val _tmp_4: Int = if (entity.keepScreenOn) 1 else 0
        statement.bindLong(7, _tmp_4.toLong())
        val _tmp_5: Int = if (entity.lockBrightness) 1 else 0
        statement.bindLong(8, _tmp_5.toLong())
        statement.bindLong(9, entity.brightnessPercent.toLong())
        val _tmp_6: String = __boostXConverters.fromScreenOrientation(entity.orientation)
        statement.bindText(10, _tmp_6)
        val _tmp_7: Int = if (entity.overheatAlert) 1 else 0
        statement.bindLong(11, _tmp_7.toLong())
        statement.bindLong(12, entity.overheatTempC.toLong())
        val _tmp_8: Int = if (entity.lowBatteryAlert) 1 else 0
        statement.bindLong(13, _tmp_8.toLong())
        statement.bindLong(14, entity.lowBatteryPercent.toLong())
        statement.bindText(15, entity.pingHost)
      }
    }, object : EntityDeleteOrUpdateAdapter<ProfileEntity>() {
      protected override fun createQuery(): String = "UPDATE `profiles` SET `id` = ?,`name` = ?,`dnd` = ?,`freeMemory` = ?,`cleanupAggressiveness` = ?,`floatingStats` = ?,`keepScreenOn` = ?,`lockBrightness` = ?,`brightnessPercent` = ?,`orientation` = ?,`overheatAlert` = ?,`overheatTempC` = ?,`lowBatteryAlert` = ?,`lowBatteryPercent` = ?,`pingHost` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: ProfileEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        val _tmp: Int = if (entity.dnd) 1 else 0
        statement.bindLong(3, _tmp.toLong())
        val _tmp_1: Int = if (entity.freeMemory) 1 else 0
        statement.bindLong(4, _tmp_1.toLong())
        val _tmp_2: String = __boostXConverters.fromCleanupAggressiveness(entity.cleanupAggressiveness)
        statement.bindText(5, _tmp_2)
        val _tmp_3: Int = if (entity.floatingStats) 1 else 0
        statement.bindLong(6, _tmp_3.toLong())
        val _tmp_4: Int = if (entity.keepScreenOn) 1 else 0
        statement.bindLong(7, _tmp_4.toLong())
        val _tmp_5: Int = if (entity.lockBrightness) 1 else 0
        statement.bindLong(8, _tmp_5.toLong())
        statement.bindLong(9, entity.brightnessPercent.toLong())
        val _tmp_6: String = __boostXConverters.fromScreenOrientation(entity.orientation)
        statement.bindText(10, _tmp_6)
        val _tmp_7: Int = if (entity.overheatAlert) 1 else 0
        statement.bindLong(11, _tmp_7.toLong())
        statement.bindLong(12, entity.overheatTempC.toLong())
        val _tmp_8: Int = if (entity.lowBatteryAlert) 1 else 0
        statement.bindLong(13, _tmp_8.toLong())
        statement.bindLong(14, entity.lowBatteryPercent.toLong())
        statement.bindText(15, entity.pingHost)
        statement.bindLong(16, entity.id)
      }
    })
  }

  public override suspend fun insertIgnore(profile: ProfileEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfProfileEntity.insertAndReturnId(_connection, profile)
    _result
  }

  public override suspend fun upsert(profile: ProfileEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __upsertAdapterOfProfileEntity.upsertAndReturnId(_connection, profile)
    _result
  }

  public override fun observeAll(): Flow<List<ProfileEntity>> {
    val _sql: String = "SELECT * FROM profiles ORDER BY id ASC"
    return createFlow(__db, false, arrayOf("profiles")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDnd: Int = getColumnIndexOrThrow(_stmt, "dnd")
        val _columnIndexOfFreeMemory: Int = getColumnIndexOrThrow(_stmt, "freeMemory")
        val _columnIndexOfCleanupAggressiveness: Int = getColumnIndexOrThrow(_stmt, "cleanupAggressiveness")
        val _columnIndexOfFloatingStats: Int = getColumnIndexOrThrow(_stmt, "floatingStats")
        val _columnIndexOfKeepScreenOn: Int = getColumnIndexOrThrow(_stmt, "keepScreenOn")
        val _columnIndexOfLockBrightness: Int = getColumnIndexOrThrow(_stmt, "lockBrightness")
        val _columnIndexOfBrightnessPercent: Int = getColumnIndexOrThrow(_stmt, "brightnessPercent")
        val _columnIndexOfOrientation: Int = getColumnIndexOrThrow(_stmt, "orientation")
        val _columnIndexOfOverheatAlert: Int = getColumnIndexOrThrow(_stmt, "overheatAlert")
        val _columnIndexOfOverheatTempC: Int = getColumnIndexOrThrow(_stmt, "overheatTempC")
        val _columnIndexOfLowBatteryAlert: Int = getColumnIndexOrThrow(_stmt, "lowBatteryAlert")
        val _columnIndexOfLowBatteryPercent: Int = getColumnIndexOrThrow(_stmt, "lowBatteryPercent")
        val _columnIndexOfPingHost: Int = getColumnIndexOrThrow(_stmt, "pingHost")
        val _result: MutableList<ProfileEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ProfileEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDnd: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfDnd).toInt()
          _tmpDnd = _tmp != 0
          val _tmpFreeMemory: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfFreeMemory).toInt()
          _tmpFreeMemory = _tmp_1 != 0
          val _tmpCleanupAggressiveness: CleanupAggressiveness
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfCleanupAggressiveness)
          _tmpCleanupAggressiveness = __boostXConverters.toCleanupAggressiveness(_tmp_2)
          val _tmpFloatingStats: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfFloatingStats).toInt()
          _tmpFloatingStats = _tmp_3 != 0
          val _tmpKeepScreenOn: Boolean
          val _tmp_4: Int
          _tmp_4 = _stmt.getLong(_columnIndexOfKeepScreenOn).toInt()
          _tmpKeepScreenOn = _tmp_4 != 0
          val _tmpLockBrightness: Boolean
          val _tmp_5: Int
          _tmp_5 = _stmt.getLong(_columnIndexOfLockBrightness).toInt()
          _tmpLockBrightness = _tmp_5 != 0
          val _tmpBrightnessPercent: Int
          _tmpBrightnessPercent = _stmt.getLong(_columnIndexOfBrightnessPercent).toInt()
          val _tmpOrientation: ScreenOrientation
          val _tmp_6: String
          _tmp_6 = _stmt.getText(_columnIndexOfOrientation)
          _tmpOrientation = __boostXConverters.toScreenOrientation(_tmp_6)
          val _tmpOverheatAlert: Boolean
          val _tmp_7: Int
          _tmp_7 = _stmt.getLong(_columnIndexOfOverheatAlert).toInt()
          _tmpOverheatAlert = _tmp_7 != 0
          val _tmpOverheatTempC: Int
          _tmpOverheatTempC = _stmt.getLong(_columnIndexOfOverheatTempC).toInt()
          val _tmpLowBatteryAlert: Boolean
          val _tmp_8: Int
          _tmp_8 = _stmt.getLong(_columnIndexOfLowBatteryAlert).toInt()
          _tmpLowBatteryAlert = _tmp_8 != 0
          val _tmpLowBatteryPercent: Int
          _tmpLowBatteryPercent = _stmt.getLong(_columnIndexOfLowBatteryPercent).toInt()
          val _tmpPingHost: String
          _tmpPingHost = _stmt.getText(_columnIndexOfPingHost)
          _item = ProfileEntity(_tmpId,_tmpName,_tmpDnd,_tmpFreeMemory,_tmpCleanupAggressiveness,_tmpFloatingStats,_tmpKeepScreenOn,_tmpLockBrightness,_tmpBrightnessPercent,_tmpOrientation,_tmpOverheatAlert,_tmpOverheatTempC,_tmpLowBatteryAlert,_tmpLowBatteryPercent,_tmpPingHost)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeById(id: Long): Flow<ProfileEntity?> {
    val _sql: String = "SELECT * FROM profiles WHERE id = ? LIMIT 1"
    return createFlow(__db, false, arrayOf("profiles")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDnd: Int = getColumnIndexOrThrow(_stmt, "dnd")
        val _columnIndexOfFreeMemory: Int = getColumnIndexOrThrow(_stmt, "freeMemory")
        val _columnIndexOfCleanupAggressiveness: Int = getColumnIndexOrThrow(_stmt, "cleanupAggressiveness")
        val _columnIndexOfFloatingStats: Int = getColumnIndexOrThrow(_stmt, "floatingStats")
        val _columnIndexOfKeepScreenOn: Int = getColumnIndexOrThrow(_stmt, "keepScreenOn")
        val _columnIndexOfLockBrightness: Int = getColumnIndexOrThrow(_stmt, "lockBrightness")
        val _columnIndexOfBrightnessPercent: Int = getColumnIndexOrThrow(_stmt, "brightnessPercent")
        val _columnIndexOfOrientation: Int = getColumnIndexOrThrow(_stmt, "orientation")
        val _columnIndexOfOverheatAlert: Int = getColumnIndexOrThrow(_stmt, "overheatAlert")
        val _columnIndexOfOverheatTempC: Int = getColumnIndexOrThrow(_stmt, "overheatTempC")
        val _columnIndexOfLowBatteryAlert: Int = getColumnIndexOrThrow(_stmt, "lowBatteryAlert")
        val _columnIndexOfLowBatteryPercent: Int = getColumnIndexOrThrow(_stmt, "lowBatteryPercent")
        val _columnIndexOfPingHost: Int = getColumnIndexOrThrow(_stmt, "pingHost")
        val _result: ProfileEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDnd: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfDnd).toInt()
          _tmpDnd = _tmp != 0
          val _tmpFreeMemory: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfFreeMemory).toInt()
          _tmpFreeMemory = _tmp_1 != 0
          val _tmpCleanupAggressiveness: CleanupAggressiveness
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfCleanupAggressiveness)
          _tmpCleanupAggressiveness = __boostXConverters.toCleanupAggressiveness(_tmp_2)
          val _tmpFloatingStats: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfFloatingStats).toInt()
          _tmpFloatingStats = _tmp_3 != 0
          val _tmpKeepScreenOn: Boolean
          val _tmp_4: Int
          _tmp_4 = _stmt.getLong(_columnIndexOfKeepScreenOn).toInt()
          _tmpKeepScreenOn = _tmp_4 != 0
          val _tmpLockBrightness: Boolean
          val _tmp_5: Int
          _tmp_5 = _stmt.getLong(_columnIndexOfLockBrightness).toInt()
          _tmpLockBrightness = _tmp_5 != 0
          val _tmpBrightnessPercent: Int
          _tmpBrightnessPercent = _stmt.getLong(_columnIndexOfBrightnessPercent).toInt()
          val _tmpOrientation: ScreenOrientation
          val _tmp_6: String
          _tmp_6 = _stmt.getText(_columnIndexOfOrientation)
          _tmpOrientation = __boostXConverters.toScreenOrientation(_tmp_6)
          val _tmpOverheatAlert: Boolean
          val _tmp_7: Int
          _tmp_7 = _stmt.getLong(_columnIndexOfOverheatAlert).toInt()
          _tmpOverheatAlert = _tmp_7 != 0
          val _tmpOverheatTempC: Int
          _tmpOverheatTempC = _stmt.getLong(_columnIndexOfOverheatTempC).toInt()
          val _tmpLowBatteryAlert: Boolean
          val _tmp_8: Int
          _tmp_8 = _stmt.getLong(_columnIndexOfLowBatteryAlert).toInt()
          _tmpLowBatteryAlert = _tmp_8 != 0
          val _tmpLowBatteryPercent: Int
          _tmpLowBatteryPercent = _stmt.getLong(_columnIndexOfLowBatteryPercent).toInt()
          val _tmpPingHost: String
          _tmpPingHost = _stmt.getText(_columnIndexOfPingHost)
          _result = ProfileEntity(_tmpId,_tmpName,_tmpDnd,_tmpFreeMemory,_tmpCleanupAggressiveness,_tmpFloatingStats,_tmpKeepScreenOn,_tmpLockBrightness,_tmpBrightnessPercent,_tmpOrientation,_tmpOverheatAlert,_tmpOverheatTempC,_tmpLowBatteryAlert,_tmpLowBatteryPercent,_tmpPingHost)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getById(id: Long): ProfileEntity? {
    val _sql: String = "SELECT * FROM profiles WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDnd: Int = getColumnIndexOrThrow(_stmt, "dnd")
        val _columnIndexOfFreeMemory: Int = getColumnIndexOrThrow(_stmt, "freeMemory")
        val _columnIndexOfCleanupAggressiveness: Int = getColumnIndexOrThrow(_stmt, "cleanupAggressiveness")
        val _columnIndexOfFloatingStats: Int = getColumnIndexOrThrow(_stmt, "floatingStats")
        val _columnIndexOfKeepScreenOn: Int = getColumnIndexOrThrow(_stmt, "keepScreenOn")
        val _columnIndexOfLockBrightness: Int = getColumnIndexOrThrow(_stmt, "lockBrightness")
        val _columnIndexOfBrightnessPercent: Int = getColumnIndexOrThrow(_stmt, "brightnessPercent")
        val _columnIndexOfOrientation: Int = getColumnIndexOrThrow(_stmt, "orientation")
        val _columnIndexOfOverheatAlert: Int = getColumnIndexOrThrow(_stmt, "overheatAlert")
        val _columnIndexOfOverheatTempC: Int = getColumnIndexOrThrow(_stmt, "overheatTempC")
        val _columnIndexOfLowBatteryAlert: Int = getColumnIndexOrThrow(_stmt, "lowBatteryAlert")
        val _columnIndexOfLowBatteryPercent: Int = getColumnIndexOrThrow(_stmt, "lowBatteryPercent")
        val _columnIndexOfPingHost: Int = getColumnIndexOrThrow(_stmt, "pingHost")
        val _result: ProfileEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDnd: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfDnd).toInt()
          _tmpDnd = _tmp != 0
          val _tmpFreeMemory: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfFreeMemory).toInt()
          _tmpFreeMemory = _tmp_1 != 0
          val _tmpCleanupAggressiveness: CleanupAggressiveness
          val _tmp_2: String
          _tmp_2 = _stmt.getText(_columnIndexOfCleanupAggressiveness)
          _tmpCleanupAggressiveness = __boostXConverters.toCleanupAggressiveness(_tmp_2)
          val _tmpFloatingStats: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfFloatingStats).toInt()
          _tmpFloatingStats = _tmp_3 != 0
          val _tmpKeepScreenOn: Boolean
          val _tmp_4: Int
          _tmp_4 = _stmt.getLong(_columnIndexOfKeepScreenOn).toInt()
          _tmpKeepScreenOn = _tmp_4 != 0
          val _tmpLockBrightness: Boolean
          val _tmp_5: Int
          _tmp_5 = _stmt.getLong(_columnIndexOfLockBrightness).toInt()
          _tmpLockBrightness = _tmp_5 != 0
          val _tmpBrightnessPercent: Int
          _tmpBrightnessPercent = _stmt.getLong(_columnIndexOfBrightnessPercent).toInt()
          val _tmpOrientation: ScreenOrientation
          val _tmp_6: String
          _tmp_6 = _stmt.getText(_columnIndexOfOrientation)
          _tmpOrientation = __boostXConverters.toScreenOrientation(_tmp_6)
          val _tmpOverheatAlert: Boolean
          val _tmp_7: Int
          _tmp_7 = _stmt.getLong(_columnIndexOfOverheatAlert).toInt()
          _tmpOverheatAlert = _tmp_7 != 0
          val _tmpOverheatTempC: Int
          _tmpOverheatTempC = _stmt.getLong(_columnIndexOfOverheatTempC).toInt()
          val _tmpLowBatteryAlert: Boolean
          val _tmp_8: Int
          _tmp_8 = _stmt.getLong(_columnIndexOfLowBatteryAlert).toInt()
          _tmpLowBatteryAlert = _tmp_8 != 0
          val _tmpLowBatteryPercent: Int
          _tmpLowBatteryPercent = _stmt.getLong(_columnIndexOfLowBatteryPercent).toInt()
          val _tmpPingHost: String
          _tmpPingHost = _stmt.getText(_columnIndexOfPingHost)
          _result = ProfileEntity(_tmpId,_tmpName,_tmpDnd,_tmpFreeMemory,_tmpCleanupAggressiveness,_tmpFloatingStats,_tmpKeepScreenOn,_tmpLockBrightness,_tmpBrightnessPercent,_tmpOrientation,_tmpOverheatAlert,_tmpOverheatTempC,_tmpLowBatteryAlert,_tmpLowBatteryPercent,_tmpPingHost)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteNonDefault(id: Long, protectedDefaultId: Long) {
    val _sql: String = "DELETE FROM profiles WHERE id = ? AND id != ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _argIndex = 2
        _stmt.bindLong(_argIndex, protectedDefaultId)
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
