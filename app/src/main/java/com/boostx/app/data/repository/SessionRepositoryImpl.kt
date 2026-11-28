package com.boostx.app.data.repository

import androidx.room.withTransaction
import com.boostx.app.data.local.BoostXDatabase
import com.boostx.app.data.local.dao.GameDao
import com.boostx.app.data.local.dao.SessionDao
import com.boostx.app.data.local.entity.SessionEntity
import com.boostx.app.domain.model.Session
import com.boostx.app.domain.repository.SessionRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val database: BoostXDatabase,
    private val sessionDao: SessionDao,
    private val gameDao: GameDao,
) : SessionRepository {
    override fun observeAllSessions(): Flow<List<Session>> =
        sessionDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeSessionsSince(sinceEpochMs: Long): Flow<List<Session>> =
        sessionDao.observeSince(sinceEpochMs).map { list -> list.map { it.toDomain() } }

    override fun observeSessionsForGame(packageName: String): Flow<List<Session>> =
        sessionDao.observeForGame(packageName).map { list -> list.map { it.toDomain() } }

    override suspend fun recordSession(session: Session): Long = database.withTransaction {
        val insertedId = sessionDao.insert(SessionEntity.fromDomain(session))
        gameDao.recordSessionPlayed(
            packageName = session.packageName,
            endedAt = session.endedAt,
            durationMs = session.durationMs,
        )
        insertedId
    }

    override suspend fun clearAllSessions() {
        sessionDao.clearAll()
    }
}
