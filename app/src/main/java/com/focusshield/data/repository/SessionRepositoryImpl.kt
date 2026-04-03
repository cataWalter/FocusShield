package com.focusshield.data.repository

import com.focusshield.data.local.dao.SessionDao
import com.focusshield.data.local.entity.SessionEntity
import com.focusshield.domain.model.Session
import com.focusshield.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: SessionDao
) : SessionRepository {

    override fun getAllSessions(): Flow<List<Session>> {
        return sessionDao.getAllSessions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getActiveSession(): Flow<Session?> {
        return sessionDao.getActiveSession().map { it?.toDomain() }
    }

    override suspend fun getSessionById(id: Long): Session? {
        return sessionDao.getSessionById(id)?.toDomain()
    }

    override suspend fun createSession(session: Session): Long {
        return sessionDao.insertSession(session.toEntity())
    }

    override suspend fun updateSession(session: Session) {
        sessionDao.updateSession(session.toEntity())
    }

    override suspend fun deleteSession(session: Session) {
        sessionDao.deleteSession(session.toEntity())
    }

    override suspend fun startSession(sessionId: Long) {
        sessionDao.deactivateAllSessions()
        val session = sessionDao.getSessionById(sessionId)
        session?.let {
            sessionDao.updateSession(
                it.copy(
                    isActive = true,
                    startTime = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun stopSession(sessionId: Long) {
        val session = sessionDao.getSessionById(sessionId)
        session?.let {
            sessionDao.updateSession(it.copy(isActive = false, startTime = null))
        }
    }

    private fun SessionEntity.toDomain(): Session = Session(
        id = id,
        name = name,
        durationMinutes = durationMinutes,
        strictMode = strictMode,
        isActive = isActive,
        startTime = startTime,
        scheduledTime = scheduledTime,
        createdAt = createdAt
    )

    private fun Session.toEntity(): SessionEntity = SessionEntity(
        id = id,
        name = name,
        durationMinutes = durationMinutes,
        strictMode = strictMode,
        isActive = isActive,
        startTime = startTime,
        scheduledTime = scheduledTime,
        createdAt = createdAt
    )
}
