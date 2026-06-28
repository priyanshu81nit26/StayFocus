package app.learngate.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.learngate.data.AppUsageSummary
import app.learngate.data.LearnGateRepository
import app.learngate.data.PrefsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import app.learngate.ui.navigation.LockoutNotice

data class DashboardStats(
    val totalChallenges: Int = 0,
    val correctAnswers: Int = 0,
    val accuracy: Int = 0,
    val appsBlocked: Int = 0,
    val turnedBack: Int = 0,
    val lockouts: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0
)

data class BudgetInfo(
    val enabled: Boolean = false,
    val budgetMin: Int = 60,
    val usedSeconds: Long = 0,
    val remainingSeconds: Long = 3600
)

data class RewardInfo(
    val points: Int = 0,
    val totalEarned: Int = 0,
    val voluntaryBacks: Int = 0,
    val noHintSolves: Int = 0,
    val achievements: Set<String> = emptySet()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repo: LearnGateRepository,
    private val prefs: PrefsManager
) : ViewModel() {

    private val _stats = MutableStateFlow(DashboardStats())
    val stats: StateFlow<DashboardStats> = _stats

    private val _childName = MutableStateFlow("your child")
    val childName: StateFlow<String> = _childName

    private val _blockedApps = MutableStateFlow<List<String>>(emptyList())
    val blockedApps: StateFlow<List<String>> = _blockedApps

    private val _appUsage = MutableStateFlow<List<AppUsageSummary>>(emptyList())
    val appUsage: StateFlow<List<AppUsageSummary>> = _appUsage

    private val _budgetInfo = MutableStateFlow(BudgetInfo())
    val budgetInfo: StateFlow<BudgetInfo> = _budgetInfo

    private val _rewardInfo = MutableStateFlow(RewardInfo())
    val rewardInfo: StateFlow<RewardInfo> = _rewardInfo

    val monitoringEnabled = prefs.monitoringEnabled.stateIn(
        viewModelScope, SharingStarted.Eagerly, true
    )

    val dashboardLockoutNotice = combine(
        prefs.dashboardLockoutNoticeApp,
        prefs.dashboardLockoutNoticeMinutes
    ) { appPackage, minutes ->
        if (appPackage.isNotBlank()) LockoutNotice(appPackage, minutes.coerceAtLeast(0)) else null
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val sessionPassMin = prefs.progressiveSessionPassMin.stateIn(
        viewModelScope, SharingStarted.Eagerly, PrefsManager.DEFAULT_SESSION_PASS_MIN
    )

    val sessionPassUntil = prefs.sessionPassUntil.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0L
    )

    val progressiveStage = prefs.progressiveStage.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0
    )

    val lockoutMin = prefs.lockoutDurationMin.stateIn(
        viewModelScope, SharingStarted.Eagerly, PrefsManager.DEFAULT_LOCKOUT_MIN
    )

    val lockoutUntil = prefs.lockoutUntil.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0L
    )

    val childLevel = prefs.childLevel.stateIn(
        viewModelScope, SharingStarted.Eagerly, 1
    )

    val childXp = prefs.childXp.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0
    )

    val childAvatar = prefs.childAvatar.stateIn(
        viewModelScope, SharingStarted.Eagerly, PrefsManager.AVATARS[0]
    )

    val childPhotoUri = prefs.childPhotoUri.stateIn(
        viewModelScope, SharingStarted.Eagerly, ""
    )

    val childTitle = prefs.childTitle.stateIn(
        viewModelScope, SharingStarted.Eagerly, PrefsManager.levelTitle(1)
    )

    val screenTimeSavedSec = prefs.screenTimeSavedSec.stateIn(
        viewModelScope, SharingStarted.Eagerly, 0L
    )

    init {
        viewModelScope.launch {
            prefs.blockedApps.collect { apps ->
                _blockedApps.value = apps.toList()
            }
        }
        viewModelScope.launch {
            prefs.childNameLocal.collect { name ->
                _childName.value = name.ifBlank { "your child" }
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            val apps = prefs.blockedApps.first()
            _blockedApps.value = apps.toList()
            _appUsage.value = prefs.getActiveProfileAnalytics()

            val budgetEnabled = prefs.dailyBudgetEnabled.first()
            val budgetMin = prefs.dailyBudgetMin.first()
            val usedSec = prefs.dailyUsageSeconds.first()
            val remaining = prefs.getDailyRemainingSeconds()
            _budgetInfo.value = BudgetInfo(budgetEnabled, budgetMin, usedSec, remaining)

            val points = prefs.rewardPoints.first()
            val totalEarned = prefs.totalPointsEarned.first()
            val vBacks = prefs.voluntaryBacks.first()
            val nhSolves = prefs.noHintSolves.first()
            val achvs = prefs.achievements.first()
            _rewardInfo.value = RewardInfo(points, totalEarned, vBacks, nhSolves, achvs)

            val childId = prefs.childId.first()
            if (childId.isBlank()) return@launch

            try {
                val children = repo.getChildren()
                val child = children.firstOrNull { it["id"] == childId }
                if (child != null) {
                    _childName.value = child["name"] as? String ?: "your child"
                    val streak = (child["streakCount"] as? Number)?.toInt() ?: 0
                    val longest = (child["longestStreak"] as? Number)?.toInt() ?: 0

                    prefs.checkWeeklyStreakBonus(streak)

                    val summary = repo.getActivitySummary(childId, "today")
                    val total = (summary["totalChallenges"] as? Number)?.toInt() ?: 0
                    val correct = (summary["correctAnswers"] as? Number)?.toInt() ?: 0
                    val acc = (summary["accuracy"] as? Number)?.toInt() ?: 0
                    val blocked = (summary["appsBlocked"] as? Number)?.toInt() ?: 0
                    val turned = (summary["turnedBack"] as? Number)?.toInt() ?: 0
                    val locks = (summary["lockouts"] as? Number)?.toInt() ?: 0

                    _stats.value = DashboardStats(
                        totalChallenges = total,
                        correctAnswers = correct,
                        accuracy = acc,
                        appsBlocked = blocked,
                        turnedBack = turned,
                        lockouts = locks,
                        currentStreak = streak,
                        longestStreak = longest
                    )
                }
            } catch (_: Exception) { }
        }
    }

    fun dismissLockoutNotice() {
        viewModelScope.launch {
            prefs.clearDashboardLockoutNotice()
        }
    }
}
