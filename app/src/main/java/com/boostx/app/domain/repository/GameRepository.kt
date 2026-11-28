package com.boostx.app.domain.repository

import com.boostx.app.domain.model.Game
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    fun observeGames(): Flow<List<Game>>
    fun observeMostRecentGame(): Flow<Game?>
    suspend fun getGame(packageName: String): Game?
    suspend fun getAllGames(): List<Game>
    suspend fun upsertGame(game: Game)
    suspend fun upsertGames(games: List<Game>)
    suspend fun assignProfile(packageName: String, profileId: Long)
    suspend fun recordSessionPlayed(packageName: String, endedAt: Long, durationMs: Long)
    suspend fun deleteGame(packageName: String)
}
