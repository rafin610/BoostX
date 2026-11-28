package com.boostx.app.domain.repository

import com.boostx.app.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeAllSessions(): Flow<List<Session>>
    fun observeSessionsSince(sinceEpochMs: Long): Flow<List<Session>>
    fun observeSessionsForGame(packageName: String): Flow<List<Session>>
    suspend fun recordSession(session: Session): Long
    suspend fun clearAllSessions()
}
