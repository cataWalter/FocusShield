package com.focusshield.ui.screens.settings

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusshield.admin.FocusShieldDeviceAdminReceiver
import com.focusshield.domain.repository.AppRepository
import com.focusshield.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val overlayPermission: Boolean = false,
    val usageStatsPermission: Boolean = false,
    val accessibilityPermission: Boolean = false,
    val deviceAdminEnabled: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun checkPermissions(context: Context) {
        val overlayEnabled = Settings.canDrawOverlays(context)
        val usageStatsEnabled = checkUsageStatsPermission(context)
        val accessibilityEnabled = checkAccessibilityPermission(context)
        
        _uiState.value = SettingsUiState(
            overlayPermission = overlayEnabled,
            usageStatsPermission = usageStatsEnabled,
            accessibilityPermission = accessibilityEnabled,
            deviceAdminEnabled = false
        )
    }

    private fun checkUsageStatsPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
        val mode = appOps.checkOpNoThrow(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return mode == android.app.AppOpsManager.MODE_ALLOWED
    }

    private fun checkAccessibilityPermission(context: Context): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        return enabledServices?.contains(context.packageName) == true
    }
}
