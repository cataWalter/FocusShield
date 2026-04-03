package com.focusshield.ui.screens.apps

import android.graphics.drawable.Drawable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusshield.domain.model.AppInfo
import com.focusshield.domain.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppsUiState(
    val allApps: List<AppInfo> = emptyList(),
    val selectedPackages: Set<String> = emptySet(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val showSystemApps: Boolean = false
)

@HiltViewModel
class AppsViewModel @Inject constructor(
    private val appRepository: AppRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedPackages = MutableStateFlow<Set<String>>(emptySet())
    private val _showSystemApps = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(true)

    val uiState: StateFlow<AppsUiState> = combine(
        appRepository.getInstalledApps(),
        _searchQuery,
        _selectedPackages,
        _showSystemApps,
        _isLoading
    ) { apps, query, selected, showSystem, loading ->
        val filteredApps = apps
            .filter { app ->
                (showSystem || !app.isSystemApp) &&
                (query.isBlank() || app.appName.contains(query, ignoreCase = true))
            }
        
        AppsUiState(
            allApps = filteredApps,
            selectedPackages = selected,
            searchQuery = query,
            isLoading = loading,
            showSystemApps = showSystem
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AppsUiState()
    )

    init {
        loadApps()
    }

    private fun loadApps() {
        viewModelScope.launch {
            _isLoading.value = true
            appRepository.getInstalledApps().collect {
                _isLoading.value = false
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleAppSelection(packageName: String) {
        _selectedPackages.value = if (packageName in _selectedPackages.value) {
            _selectedPackages.value - packageName
        } else {
            _selectedPackages.value + packageName
        }
    }

    fun toggleShowSystemApps() {
        _showSystemApps.value = !_showSystemApps.value
    }

    fun selectAll(apps: List<AppInfo>) {
        _selectedPackages.value = apps.map { it.packageName }.toSet()
    }

    fun clearSelection() {
        _selectedPackages.value = emptySet()
    }

    fun saveSelectedApps(sessionId: Long) {
        viewModelScope.launch {
            appRepository.setBlockedApps(sessionId, _selectedPackages.value.toList())
        }
    }

    fun loadSessionBlockedApps(sessionId: Long) {
        viewModelScope.launch {
            val blocked = appRepository.getBlockedPackageNames(sessionId)
            _selectedPackages.value = blocked.toSet()
        }
    }
}
