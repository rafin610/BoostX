package com.boostx.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.boostx.app.data.local.entity.SessionMemorySampleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionMemorySampleDao {
    @Query(
        "SELECT * FROM session_memory_samples " +
            "WHERE sessionId = :sessionId " +
            "ORDER BY tOffsetSec ASC",
    )
    fun observeForSession(sessionId: Long): Flow<List<SessionMemorySampleEntity>>

    @Query(
        "SELECT * FROM session_memory_samples " +
            "WHERE sessionId = :sessionId " +
            "ORDER BY tOffsetSec ASC",
    )
    suspend fun getForSession(sessionId: Long): List<SessionMemorySampleEntity>

    @Query(
        "SELECT * FROM session_memory_samples " +
            "WHERE sessionId = (SELECT id FROM sessions ORDER BY startedAt DESC, id DESC LIMIT 1) " +
            "ORDER BY tOffsetSec ASC",
    )
    fun observeLatestSessionSamples(): Flow<List<SessionMemorySampleEntity>>

    @Query("SELECT * FROM session_memory_samples ORDER BY sessionId DESC, tOffsetSec ASC")
    fun observeAllSamples(): Flow<List<SessionMemorySampleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(samples: List<SessionMemorySampleEntity>)

    @Query("DELETE FROM session_memory_samples WHERE sessionId = :sessionId")
    suspend fun deleteForSession(sessionId: Long)

    @Query("DELETE FROM session_memory_samples")
    suspend fun clearAll()
}
