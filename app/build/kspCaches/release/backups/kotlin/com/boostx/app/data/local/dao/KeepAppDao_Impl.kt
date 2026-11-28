package com.boostx.app.`data`.local.dao

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import com.boostx.app.`data`.local.entity.KeepAppEntity
import javax.`annotation`.processing.Generated
import kotlin.Int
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
public class KeepAppDao_Impl(
  __db: RoomDatabase,
) : KeepAppDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfKeepAppEntity: EntityInsertAdapter<KeepAppEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfKeepAppEntity = object : EntityInsertAdapter<KeepAppEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `keep_apps` (`packageName`) VALUES (?)"

      protected override fun bind(statement: SQLiteStatement, entity: KeepAppEntity) {
        statement.bindText(1, entity.packageName)
      }
    }
  }

  public override suspend fun insert(app: KeepAppEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfKeepAppEntity.insert(_connection, app)
  }

  public override suspend fun insertAll(apps: List<KeepAppEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfKeepAppEntity.insert(_connection, apps)
  }

  public override fun observeAll(): Flow<List<KeepAppEntity>> {
    val _sql: String = "SELECT * FROM keep_apps ORDER BY packageName ASC"
    return createFlow(__db, false, arrayOf("keep_apps")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPackageName: Int = getColumnIndexOrThrow(_stmt, "packageName")
        val _result: MutableList<KeepAppEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: KeepAppEntity
          val _tmpPackageName: String
          _tmpPackageName = _stmt.getText(_columnIndexOfPackageName)
          _item = KeepAppEntity(_tmpPackageName)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observePackageNames(): Flow<List<String>> {
    val _sql: String = "SELECT packageName FROM keep_apps ORDER BY packageName ASC"
    return createFlow(__db, false, arrayOf("keep_apps")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: MutableList<String> = mutableListOf()
        while (_stmt.step()) {
          val _item: String
          _item = _stmt.getText(0)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeCount(): Flow<Int> {
    val _sql: String = "SELECT COUNT(*) FROM keep_apps"
    return createFlow(__db, false, arrayOf("keep_apps")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllPackageNames(): List<String> {
    val _sql: String = "SELECT packageName FROM keep_apps ORDER BY packageName ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: MutableList<String> = mutableListOf()
        while (_stmt.step()) {
          val _item: String
          _item = _stmt.getText(0)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteByPackageName(packageName: String) {
    val _sql: String = "DELETE FROM keep_apps WHERE packageName = ?"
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

  public override suspend fun clearAll() {
    val _sql: String = "DELETE FROM keep_apps"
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
