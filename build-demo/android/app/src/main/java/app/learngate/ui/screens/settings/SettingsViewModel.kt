package app.learngate.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.learngate.data.AccountType
import app.learngate.data.LearnGateRepository
import app.learngate.data.PrefsManager
import app.learngate.data.PuzzleRules
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: PrefsManager,
    private val repo: LearnGateRepository
) : ViewModel() {

    val monitoringEnabled = prefs.monitoringEnabled.stateIn(
        viewModelScope, SharingStarted.Eagerly, true
    )

    val accountType = prefs.accountType.stateIn(
        viewModelScope, SharingStarted.Eagerly, AccountType.FAMILY
    )

    val sessionPassMin = prefs.sessionPassDurationMin.stateIn(
        viewModelScope, SharingStarted.Eagerly, PrefsManager.DEFAULT_SESSION_PASS_MIN
    )

    val lockoutMin = prefs.lockoutDurationMin.stateIn(
        viewModelScope, SharingStarted.Eagerly, PrefsManager.DEFAULT_LOCKOUT_MIN
    )

    val blockedApps = prefs.blockedApps.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptySet()
    )

    val blockedAppFreezeUntil = prefs.blockedAppFreezeUntil.stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyMap()
    )

    val puzzleRules = prefs.activePuzzleRules.stateIn(
        viewModelScope, SharingStarted.Eagerly, PuzzleRules()
    )

    val dailyBudgetEnabled = prefs.dailyBudgetEnabled.stateIn(
        viewModelScope, SharingStarted.Eagerly, false
    )

    val dailyBudgetMin = prefs.dailyBudgetMin.stateIn(
        viewModelScope, SharingStarted.Eagerly, PrefsManager.DEFAULT_DAILY_BUDGET_MIN
    )

    val nudgeEnabled = prefs.nudgeEnabled.stateIn(
        viewModelScope, SharingStarted.Eagerly, true
    )

    val nudgeThresholdMin = prefs.nudgeThresholdMin.stateIn(
        viewModelScope, SharingStarted.Eagerly, PrefsManager.DEFAULT_NUDGE_THRESHOLD_MIN
    )

    private val _pinVerified = MutableStateFlow(false)
    val pinVerified: StateFlow<Boolean> = _pinVerified

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError

    fun verifyPin(pin: String) {
        viewModelScope.launch {
            val result = prefs.verifyParentOverride(pin)
            if (result) {
                _pinVerified.value = true
                _pinError.value = null
            } else {
                _pinError.value = "Incorrect PIN"
            }
        }
    }

    fun clearPinVerification() {
        _pinVerified.value = false
    }

    fun toggleMonitoring(enabled: Boolean) {
        viewModelScope.launch { prefs.setMonitoringEnabled(enabled) }
    }

    fun setSessionPassMin(minutes: Int) {
        viewModelScope.launch { prefs.setSessionPassDurationMin(minutes) }
    }

    fun setLockoutMin(minutes: Int) {
        viewModelScope.launch { prefs.setLockoutDurationMin(minutes) }
    }

    fun setBlockedApps(apps: Set<String>) {
        viewModelScope.launch { prefs.setBlockedApps(apps) }
    }

    fun updatePuzzleRules(rules: PuzzleRules) {
        viewModelScope.launch {
            val activeProfileId = prefs.childId.first()
            if (activeProfileId.isNotBlank()) {
                prefs.updateProfilePuzzleRules(activeProfileId, rules)
            }
        }
    }

    fun toggleDailyBudget(enabled: Boolean) {
        viewModelScope.launch { prefs.setDailyBudgetEnabled(enabled) }
    }

    fun setDailyBudgetMin(minutes: Int) {
        viewModelScope.launch { prefs.setDailyBudgetMin(minutes) }
    }

    fun toggleNudge(enabled: Boolean) {
        viewModelScope.launch { prefs.setNudgeEnabled(enabled) }
    }

    fun setNudgeThresholdMin(minutes: Int) {
        viewModelScope.launch { prefs.setNudgeThresholdMin(minutes) }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                prefs.clearAuthenticatedUser()
                repo.logout()
            } catch (_: Exception) { }
        }
    }
}
