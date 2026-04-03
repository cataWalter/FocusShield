package com.focusshield.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusshield.domain.model.UsageStats
import com.focusshield.domain.repository.StatsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

enum class StatsPeriod {
    TODAY, THIS_WEEK, THIS_MONTH
}

data class StatsUiState(
    val usageStats: List<UsageStats> = emptyList(),
    val totalCheatAttempts: Int = 0,
    val totalBlockedTimeMinutes: Int = 0,
    val selectedPeriod: StatsPeriod = StatsPeriod.TODAY,
    val isLoading: Boolean = false,
    val mostBlockedApp: String = "",
    val mostAttempts: Int = 0
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val statsRepository: StatsRepository
) : ViewModel() {

    private val _selectedPeriod = kotlinx.coroutines.flow.MutableStateFlow(StatsPeriod.TODAY)

    val uiState: StateFlow<StatsUiState> = _selectedPeriod
        .map { period ->
            val startDate = getStartDate(period)
            StatsUiState(
                selectedPeriod = period,
                isLoading = false,
                totalCheatAttempts = 0,
                totalBlockedTimeMinutes = 0,
                mostBlockedApp = "-",
                mostAttempts = 0
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            StatsUiState()
        )

    fun selectPeriod(period: StatsPeriod) {
        _selectedPeriod.value = period
    }

    private fun getStartDate(period: StatsPeriod): Long {
        val calendar = Calendar.getInstance()
        return when (period) {
            StatsPeriod.TODAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                calendar.timeInMillis
            }
            StatsPeriod.THIS_WEEK -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                calendar.timeInMillis
            }
            StatsPeriod.THIS_MONTH -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                calendar.timeInMillis
            }
        }
    }
}