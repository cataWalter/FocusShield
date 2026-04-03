package com.focusshield.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.focusshield.domain.repository.SessionRepository
import com.focusshield.service.BlockingService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject
    lateinit var sessionRepository: SessionRepository

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            CoroutineScope(Dispatchers.IO).launch {
                val activeSession = sessionRepository.getActiveSession().first()
                activeSession?.let {
                    BlockingService.start(context, it.id)
                }
            }
        }
    }
}
