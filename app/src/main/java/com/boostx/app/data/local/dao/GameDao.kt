package com.boostx.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.boostx.app.data.local.entity.GameEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query(
        """
        SELECT * FROM games
        ORDER BY CASE WHEN lastPlayedAt IS NULL THEN 1 ELSE 0 END,
                 lastPlayedAt DESC,
                 name COLLATE NOCASE ASC
        """,
    )
    fun observeAll(): Flow<List<GameEntity>>

    @Query(
        """
        SELECT * FROM games
        ORDER BY CASE WHEN lastPlayedAt IS NULL THEN 1 ELSE 0 END,
                 lastPlayedAt DESC,
                 name COLLATE NOCASE ASC
        LIMIT 1
        """,
    )
    fun observeMostRecent(): Flow<GameEntity?>

    @Query("SELECT * FROM games WHERE packageName = :packageName LIMIT 1")
    suspend fun getByPackage(packageName: String): GameEntity?

    @Query(
        """
        SELECT * FROM games
        ORDER BY CASE WHEN lastPlayedAt IS NULL THEN 1 ELSE 0 END,
                 lastPlayedAt DESC,
                 name COLLATE NOCASE ASC
        """,
    )
    suspend fun getAll(): List<GameEntity>

    @Upsert
    suspend fun upsert(game: GameEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(games: List<GameEntity>): List<Long>

    @Query("UPDATE games SET name = :name WHERE packageName = :packageName")
    suspend fun updateName(packageName: String, name: String)

    @Query("UPDATE games SET profileId = :profileId WHERE packageName = :packageName")
    suspend fun updateProfileId(packageName: String, profileId: Long)

    @Query("UPDATE games SET profileId = :defaultProfileId WHERE profileId = :oldProfileId")
    suspend fun resetProfileToDefault(oldProfileId: Long, defaultProfileId: Long)

    @Query(
        """
        UPDATE games
        SET lastPlayedAt = :endedAt,
            totalPlayMs = totalPlayMs + :durationMs
        WHERE packageName = :packageName
        """,
    )
    suspend fun recordSessionPlayed(packageName: String, endedAt: Long, durationMs: Long)

    @Query("DELETE FROM games WHERE packageName = :packageName")
    suspend fun deleteByPackage(packageName: String)
}
