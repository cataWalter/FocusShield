package com.focusshield.domain.repository

import com.focusshield.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun getAllSessions(): Flow<List<Session>>
    fun getActiveSession(): Flow<Session?>
    suspend fun getSessionById(id: Long): Session?
    suspend fun createSession(session: Session): Long
    suspend fun updateSession(session: Session)
    suspend fun deleteSession(session: Session)
    suspend fun startSession(sessionId: Long)
    suspend fun stopSession(sessionId: Long)
}
