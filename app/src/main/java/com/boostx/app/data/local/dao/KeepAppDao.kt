package com.boostx.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.boostx.app.data.local.entity.KeepAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KeepAppDao {
    @Query("SELECT * FROM keep_apps ORDER BY packageName ASC")
    fun observeAll(): Flow<List<KeepAppEntity>>

    @Query("SELECT packageName FROM keep_apps ORDER BY packageName ASC")
    fun observePackageNames(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM keep_apps")
    fun observeCount(): Flow<Int>

    @Query("SELECT packageName FROM keep_apps ORDER BY packageName ASC")
    suspend fun getAllPackageNames(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(app: KeepAppEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(apps: List<KeepAppEntity>)

    @Query("DELETE FROM keep_apps WHERE packageName = :packageName")
    suspend fun deleteByPackageName(packageName: String)

    @Query("DELETE FROM keep_apps")
    suspend fun clearAll()
}
