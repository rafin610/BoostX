package com.boostx.app.data.repository

import androidx.room.withTransaction
import com.boostx.app.data.local.BoostXDatabase
import com.boostx.app.data.local.dao.GameDao
import com.boostx.app.data.local.entity.GameEntity
import com.boostx.app.domain.model.Game
import com.boostx.app.domain.repository.GameRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class GameRepositoryImpl @Inject constructor(
    private val database: BoostXDatabase,
    private val gameDao: GameDao,
) : GameRepository {
    override fun observeGames(): Flow<List<Game>> =
        gameDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeMostRecentGame(): Flow<Game?> =
        gameDao.observeMostRecent().map { it?.toDomain() }

    override suspend fun getGame(packageName: String): Game? =
        gameDao.getByPackage(packageName)?.toDomain()

    override suspend fun getAllGames(): List<Game> =
        gameDao.getAll().map { it.toDomain() }

    override suspend fun upsertGame(game: Game) {
        gameDao.upsert(GameEntity.fromDomain(game))
    }

    override suspend fun upsertGames(games: List<Game>) {
        if (games.isEmpty()) return
        database.withTransaction {
            val entities = games.map { GameEntity.fromDomain(it) }
            val insertResults = gameDao.insertIgnore(entities)
            entities.forEachIndexed { index, entity ->
                if (insertResults.getOrNull(index) == -1L) {
                    gameDao.updateName(entity.packageName, entity.name)
                }
            }
        }
    }

    override suspend fun assignProfile(packageName: String, profileId: Long) {
        gameDao.updateProfileId(packageName = packageName, profileId = profileId)
    }

    override suspend fun recordSessionPlayed(
        packageName: String,
        endedAt: Long,
        durationMs: Long,
    ) {
        gameDao.recordSessionPlayed(
            packageName = packageName,
            endedAt = endedAt,
            durationMs = durationMs.coerceAtLeast(0L),
        )
    }

    override suspend fun deleteGame(packageName: String) {
        gameDao.deleteByPackage(packageName)
    }
}
