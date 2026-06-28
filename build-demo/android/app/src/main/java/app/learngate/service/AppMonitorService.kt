package app.learngate.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import app.learngate.R
import app.learngate.data.PrefsManager
import app.learngate.data.ProfileRole
import app.learngate.ui.MainActivity
import app.learngate.ui.screens.overlay.BudgetExhaustedActivity
import app.learngate.ui.screens.overlay.LockoutOverlayActivity
import app.learngate.ui.screens.overlay.NudgeOverlayActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AppMonitorService : Service() {

    @Inject lateinit var prefs: PrefsManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var isRunning = false
    private var sessionActiveApp = ""
    private var freezeOverlayView: View? = null
    private var freezeCountdownText: TextView? = null
    private var freezeOverlayJob: Job? = null
    private var lastChallengeLaunchApp = ""
    private var lastChallengeLaunchAt = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(1001, buildNotification())
        if (!isRunning) {
            isRunning = true
            serviceScope.launch { monitorLoop() }
        }
        return START_STICKY
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, "learngate_monitor")
            .setContentTitle("LearnGate Active")
            .setContentText("Blocking listed apps")
            .setSmallIcon(R.drawable.ic_shield)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private suspend fun monitorLoop() {
        while (isRunning) {
            try {
                val enabled = prefs.monitoringEnabled.first()
                val blockedApps = prefs.blockedApps.first()
                val activeRole = prefs.activeProfileRole.first()
                val shouldEnforceChildBlockList = activeRole == ProfileRole.CHILD && blockedApps.isNotEmpty()
                if (!enabled && !shouldEnforceChildBlockList) {
                    endSessionIfActive()
                    removeFreezeOverlay()
                    delay(2000)
                    continue
                }

                val foregroundApp = getForegroundApp()

                if (foregroundApp != null && foregroundApp != sessionActiveApp) {
                    endSessionIfActive()
                }

                if (foregroundApp != null) {
                    handleForegroundApp(foregroundApp)
                } else {
                    removeFreezeOverlay()
                }

                if (sessionActiveApp.isNotEmpty()) {
                    checkBudgetAndNudge()
                }
            } catch (_: Exception) {
            }
            delay(800)
        }
    }

    private suspend fun endSessionIfActive() {
        if (sessionActiveApp.isNotEmpty()) {
            prefs.endAppSession()
            sessionActiveApp = ""
        }
    }

    private suspend fun checkBudgetAndNudge() {
        val budgetEnabled = prefs.dailyBudgetEnabled.first()
        if (budgetEnabled) {
            val remaining = prefs.getDailyRemainingSeconds()
            if (remaining <= 0) {
                endSessionIfActive()
                launchBudgetExhausted()
                return
            }
            if (remaining <= 300 && !prefs.budgetWarningShown.first()) {
                prefs.setBudgetWarningShown(true)
                launchNudge("Only ${remaining / 60} minutes left in your daily budget!")
            }
        }

        val nudgeEnabled = prefs.nudgeEnabled.first()
        if (nudgeEnabled) {
            val sessionStart = prefs.currentSessionStart.first()
            if (sessionStart > 0) {
                val sessionMinutes = (System.currentTimeMillis() - sessionStart) / 60000
                val threshold = prefs.nudgeThresholdMin.first()
                if (sessionMinutes >= threshold) {
                    val lastNudge = prefs.lastNudgeTime.first()
                    val nudgeCooldown = 10 * 60 * 1000L
                    if (System.currentTimeMillis() - lastNudge > nudgeCooldown) {
                        prefs.setLastNudgeTime(System.currentTimeMillis())
                        launchNudge("You've been scrolling for $sessionMinutes minutes. Time for a break!")
                    }
                }
            }
        }
    }

    private fun getForegroundApp(): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(now - 10000, now)
        val event = UsageEvents.Event()
        var foregroundPackage: String? = null
        var foregroundTime = 0L

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val isForegroundEvent =
                event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND ||
                    (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                        event.eventType == UsageEvents.Event.ACTIVITY_RESUMED)

            if (isForegroundEvent && event.timeStamp >= foregroundTime) {
                foregroundPackage = event.packageName
                foregroundTime = event.timeStamp
            }
        }

        if (!foregroundPackage.isNullOrBlank()) return foregroundPackage

        val stats = usm.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            now - 5000,
            now
        )
        if (stats.isNullOrEmpty()) return null

        return stats
            .filter { it.lastTimeUsed > 0 }
            .maxByOrNull { it.lastTimeUsed }
            ?.packageName
    }

    private suspend fun handleForegroundApp(packageName: String) {
        if (packageName == this.packageName) {
            removeFreezeOverlay()
            return
        }

        val blockedApps = prefs.blockedApps.first()
        if (!blockedApps.contains(packageName)) {
            removeFreezeOverlay()
            return
        }

        val now = System.currentTimeMillis()
        val lockoutUntil = prefs.lockoutUntil.first()
        if (lockoutUntil > now) {
            endSessionIfActive()
            prefs.recordBlockedAttempt(packageName)
            launchFreezeCountdown()
            return
        }

        val passApp = prefs.sessionPassApp.first()
        val passUntil = prefs.sessionPassUntil.first()
        val hasActivePass = passUntil > now &&
            (passApp == PrefsManager.ALL_BLOCKED_APPS_PASS || passApp == packageName)

        if (hasActivePass) {
            removeFreezeOverlay()
            if (sessionActiveApp != packageName) {
                prefs.startAppSession(packageName)
                sessionActiveApp = packageName
            }
            return
        }

        if (passApp.isNotBlank()) {
            if (prefs.isProgressiveCycleComplete()) {
                endSessionIfActive()
                prefs.clearSessionPass()
                prefs.applyTierCompletionCooldown(packageName)
                launchFreezeCountdown()
                return
            }
            launchChallengeForExpiredAccess(packageName)
            return
        }

        if (prefs.challengeInProgress.first()) {
            val challengeApp = prefs.challengeApp.first().ifBlank { packageName }
            launchChallengeActivity(challengeApp)
            launchChallengePrompt(challengeApp)
            return
        }

        launchChallengeForExpiredAccess(packageName)
    }

    private suspend fun launchChallengeForExpiredAccess(packageName: String) {
        endSessionIfActive()
        removeFreezeOverlay()
        prefs.clearSessionPass()
        prefs.clearDashboardLockoutNotice()
        prefs.recordBlockedAttempt(packageName)
        prefs.startChallenge(packageName)
        launchChallengeActivity(packageName)
        launchChallengePrompt(packageName)
    }

    private fun launchChallengeActivity(packageName: String) {
        val now = System.currentTimeMillis()
        if (lastChallengeLaunchApp == packageName && now - lastChallengeLaunchAt < 5000L) return

        lastChallengeLaunchApp = packageName
        lastChallengeLaunchAt = now
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(MainActivity.EXTRA_CHALLENGE_APP, packageName)
        }
        startActivity(intent)
    }

    private fun launchChallengePrompt(packageName: String) {
        if (Settings.canDrawOverlays(this)) {
            serviceScope.launch(Dispatchers.Main) { showChallengePromptOverlay(packageName) }
        }
    }

    private fun showChallengePromptOverlay(packageName: String) {
        if (freezeOverlayView != null) return

        val windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.argb(235, 15, 23, 42))
            isClickable = true
            isFocusable = true
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Puzzle Time"
            setTextColor(Color.rgb(129, 140, 248))
            textSize = 30f
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

        val message = TextView(this).apply {
            text = "Your access time ended.\nSolve the LearnGate series to keep using blocked apps."
            setTextColor(Color.rgb(203, 213, 225))
            textSize = 17f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 28)
        }

        val action = Button(this).apply {
            text = "Open LearnGate"
            textSize = 16f
            setOnClickListener { launchChallengeActivity(packageName) }
        }

        val hint = TextView(this).apply {
            text = "Leaving the puzzle after it opens counts as a failed attempt."
            setTextColor(Color.rgb(148, 163, 184))
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 0)
        }

        root.addView(title, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        root.addView(message, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        root.addView(action, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        root.addView(hint, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        try {
            windowManager.addView(root, params)
            freezeOverlayView = root
        } catch (_: Exception) {
            freezeOverlayView = null
        }
    }

    private fun launchFreezeCountdown() {
        if (Settings.canDrawOverlays(this)) {
            serviceScope.launch(Dispatchers.Main) { showFreezeOverlay() }
            return
        }

        val intent = Intent(this, LockoutOverlayActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivity(intent)
    }

    private suspend fun showFreezeOverlay() {
        if (freezeOverlayView != null && freezeCountdownText == null) {
            removeFreezeOverlay()
        }
        if (freezeOverlayView == null) {
            addFreezeOverlayView()
        }
        if (freezeOverlayView == null) return

        freezeOverlayJob?.cancel()
        freezeOverlayJob = serviceScope.launch(Dispatchers.Main) {
            while (true) {
                val freezeUntil = prefs.lockoutUntil.first()
                val remainingMs = freezeUntil - System.currentTimeMillis()
                if (remainingMs <= 0) {
                    removeFreezeOverlay()
                    break
                }

                val minutes = (remainingMs / 60000).toInt()
                val seconds = ((remainingMs % 60000) / 1000).toInt()
                freezeCountdownText?.text = String.format("%02d:%02d", minutes, seconds)
                delay(1000)
            }
        }
    }

    private fun addFreezeOverlayView() {
        val windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.argb(235, 15, 23, 42))
            isClickable = true
            isFocusable = true
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Blocked App Frozen"
            setTextColor(Color.rgb(251, 113, 133))
            textSize = 28f
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }

        val message = TextView(this).apply {
            text = "This app is on your LearnGate block list.\nPress Home to keep using allowed apps."
            setTextColor(Color.rgb(148, 163, 184))
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 32)
        }

        freezeCountdownText = TextView(this).apply {
            text = "--:--"
            setTextColor(Color.WHITE)
            textSize = 64f
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 20, 0, 20)
        }

        val hint = TextView(this).apply {
            text = "Open LearnGate to see when blocked apps unlock."
            setTextColor(Color.rgb(129, 140, 248))
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 0)
        }

        root.addView(title, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        root.addView(message, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        root.addView(freezeCountdownText, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        root.addView(hint, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        try {
            windowManager.addView(root, params)
            freezeOverlayView = root
        } catch (_: Exception) {
            freezeOverlayView = null
            freezeCountdownText = null
        }
    }

    private fun removeFreezeOverlay() {
        freezeOverlayJob?.cancel()
        freezeOverlayJob = null
        freezeCountdownText = null

        val view = freezeOverlayView ?: return
        freezeOverlayView = null
        val windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        try {
            windowManager.removeView(view)
        } catch (_: Exception) {
        }
    }

    private fun launchBudgetExhausted() {
        val intent = Intent(this, BudgetExhaustedActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        startActivity(intent)
    }

    private fun launchNudge(message: String) {
        val intent = Intent(this, NudgeOverlayActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("nudge_message", message)
        }
        startActivity(intent)
    }

    override fun onDestroy() {
        isRunning = false
        removeFreezeOverlay()
        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        restartSelf()
        super.onTaskRemoved(rootIntent)
    }

    private fun restartSelf() {
        val restartIntent = Intent(applicationContext, AppMonitorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            applicationContext.startForegroundService(restartIntent)
        } else {
            applicationContext.startService(restartIntent)
        }
    }
}
