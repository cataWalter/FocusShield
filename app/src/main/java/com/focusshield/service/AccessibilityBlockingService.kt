package com.focusshield.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.focusshield.domain.repository.AppRepository
import com.focusshield.domain.repository.SessionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AccessibilityBlockingService : AccessibilityService() {

    companion object {
        var instance: AccessibilityBlockingService? = null
            private set
    }

    @Inject
    lateinit var sessionRepository: SessionRepository

    @Inject
    lateinit var appRepository: AppRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var lastBlockedPackage: String? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        
        val packageName = event.packageName?.toString() ?: return
        
        serviceScope.launch {
            val activeSession = sessionRepository.getActiveSession().first() ?: return@launch
            
            val blockedPackages = appRepository.getBlockedPackageNames(activeSession.id)
            if (packageName in blockedPackages && packageName != lastBlockedPackage) {
                lastBlockedPackage = packageName
                
                val appName = try {
                    packageManager.getApplicationLabel(
                        packageManager.getApplicationInfo(packageName, 0)
                    ).toString()
                } catch (e: Exception) {
                    packageName
                }
                
                BlockingOverlayService.show(
                    this@AccessibilityBlockingService,
                    packageName,
                    appName,
                    activeSession.id
                )
            } else if (packageName !in blockedPackages) {
                lastBlockedPackage = null
            }
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        instance = null
        serviceScope.cancel()
        super.onDestroy()
    }
}
