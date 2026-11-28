package com.boostx.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.boostx.app.data.local.entity.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE startedAt >= :sinceEpochMs ORDER BY startedAt DESC")
    fun observeSince(sinceEpochMs: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE packageName = :packageName ORDER BY startedAt DESC")
    fun observeForGame(packageName: String): Flow<List<SessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SessionEntity): Long

    @Query("DELETE FROM sessions")
    suspend fun clearAll()
}
