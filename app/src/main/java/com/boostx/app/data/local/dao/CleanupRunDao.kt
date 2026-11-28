package com.boostx.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.boostx.app.data.local.entity.CleanupRunEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CleanupRunDao {
    @Query("SELECT * FROM cleanup_runs ORDER BY startedAt DESC, id DESC LIMIT :limit")
    fun observeRecent(limit: Int = 30): Flow<List<CleanupRunEntity>>

    @Query("SELECT * FROM cleanup_runs ORDER BY startedAt DESC, id DESC LIMIT 1")
    fun observeLatest(): Flow<CleanupRunEntity?>

    @Query("SELECT * FROM cleanup_runs ORDER BY startedAt DESC, id DESC LIMIT 1")
    suspend fun getLatest(): CleanupRunEntity?

    @Query("SELECT * FROM cleanup_runs ORDER BY startedAt DESC, id DESC LIMIT :limit")
    suspend fun getRecent(limit: Int = 2): List<CleanupRunEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(run: CleanupRunEntity): Long

    @Query("DELETE FROM cleanup_runs")
    suspend fun clearAll()
}
