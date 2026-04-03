package com.focusshield.ui.screens.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusshield.domain.model.Session
import com.focusshield.domain.model.SessionTemplate
import com.focusshield.domain.repository.AppRepository
import com.focusshield.domain.repository.SessionRepository
import com.focusshield.service.BlockingOverlayService
import com.focusshield.service.BlockingService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val activeSession: Session? = null,
    val sessions: List<Session> = emptyList(),
    val blockedAppsCount: Int = 0,
    val isLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val appRepository: AppRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combine(
        sessionRepository.getActiveSession(),
        sessionRepository.getAllSessions(),
        _isLoading
    ) { activeSession, sessions, isLoading ->
        val blockedCount = activeSession?.let { session ->
            appRepository.getBlockedPackageNames(session.id).size
        } ?: 0

        HomeUiState(
            activeSession = activeSession,
            sessions = sessions.filter { !it.isActive },
            blockedAppsCount = blockedCount,
            isLoading = isLoading
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        HomeUiState()
    )

    fun createSession(name: String, durationMinutes: Int, strictMode: Boolean, template: SessionTemplate? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            val session = Session(
                name = name,
                durationMinutes = durationMinutes,
                strictMode = strictMode
            )
            val sessionId = sessionRepository.createSession(session)
            
            // If template is provided, set blocked apps
            template?.let {
                appRepository.setBlockedApps(sessionId, it.suggestedApps)
            }
            
            _isLoading.value = false
        }
    }

    fun createSessionFromTemplate(template: SessionTemplate, strictMode: Boolean = false) {
        createSession(
            name = template.displayName,
            durationMinutes = template.defaultDurationMinutes,
            strictMode = strictMode,
            template = template
        )
    }

    fun startSession(sessionId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            sessionRepository.startSession(sessionId)
            BlockingService.start(context, sessionId)
            _isLoading.value = false
        }
    }

    fun stopSession(sessionId: Long) {
        viewModelScope.launch {
            sessionRepository.stopSession(sessionId)
            BlockingService.stop(context)
            BlockingOverlayService.hide(context)
        }
    }

    fun deleteSession(session: Session) {
        viewModelScope.launch {
            sessionRepository.deleteSession(session)
            appRepository.removeBlockedApps(session.id)
        }
    }
}