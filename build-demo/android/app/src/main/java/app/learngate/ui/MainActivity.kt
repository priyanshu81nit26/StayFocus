package app.learngate.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import app.learngate.data.LearnGateRepository
import app.learngate.data.PrefsManager
import app.learngate.service.AppMonitorService
import app.learngate.ui.components.GlassCard
import app.learngate.ui.navigation.LearnGateNavHost
import app.learngate.ui.navigation.LockoutNotice
import app.learngate.ui.screens.overlay.ChallengeScreen
import app.learngate.ui.screens.profile.ProfileGateScreen
import app.learngate.ui.screens.profile.ProfileSelectScreen
import app.learngate.ui.theme.Rose400
import app.learngate.ui.theme.Slate400
import app.learngate.ui.theme.LearnGateTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var prefs: PrefsManager
    @Inject lateinit var repo: LearnGateRepository
    private var lockoutNotice by mutableStateOf<LockoutNotice?>(null)
    private var activeChallengeApp by mutableStateOf("")
    private var challengeProfileId by mutableStateOf("")
    private var challengeProfileUnlocked by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleLockoutNotice(intent)
        handleChallengeRequest(intent)
        startMonitorService()
        setContent {
            LearnGateTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        LearnGateNavHost(
                            prefs = prefs,
                            repo = repo,
                            lockoutNotice = lockoutNotice,
                            onLockoutNoticeDismissed = { lockoutNotice = null }
                        )
                        lockoutNotice?.let { notice ->
                            LockoutNoticeOverlay(
                                notice = notice,
                                onDismiss = {
                                    lockoutNotice = null
                                    lifecycleScope.launch {
                                        prefs.clearDashboardLockoutNotice()
                                    }
                                }
                            )
                        }
                        if (activeChallengeApp.isNotBlank()) {
                            Surface(modifier = Modifier.fillMaxSize()) {
                                BlockedAppChallengeFlow(
                                    blockedApp = activeChallengeApp,
                                    repo = repo,
                                    prefs = prefs,
                                    selectedProfileId = challengeProfileId,
                                    profileUnlocked = challengeProfileUnlocked,
                                    onSelectProfile = {
                                        challengeProfileId = it
                                        challengeProfileUnlocked = false
                                    },
                                    onProfileUnlocked = {
                                        challengeProfileUnlocked = true
                                    },
                                    onProfileBack = {
                                        challengeProfileId = ""
                                        challengeProfileUnlocked = false
                                    },
                                    onPass = {
                                        val appToLaunch = activeChallengeApp
                                        clearActiveChallengeFlow()
                                        packageManager.getLaunchIntentForPackage(appToLaunch)?.let { launchIntent ->
                                            startActivity(launchIntent)
                                        }
                                    },
                                    onTurnBack = {
                                        clearActiveChallengeFlow()
                                    },
                                    onLockout = { _, _ ->
                                        clearActiveChallengeFlow()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLockoutNotice(intent)
        handleChallengeRequest(intent)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        failActiveChallengeForLeaving()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) failActiveChallengeForLeaving()
    }

    private fun handleLockoutNotice(intent: Intent?) {
        val notice = intent.readLockoutNotice()
        lockoutNotice = notice
        if (notice != null) {
            lifecycleScope.launch {
                prefs.setDashboardLockoutNotice(notice.appPackage, notice.minutes)
            }
        }
    }

    private fun handleChallengeRequest(intent: Intent?) {
        val appPackage = intent?.getStringExtra(EXTRA_CHALLENGE_APP).orEmpty()
        if (appPackage.isNotBlank()) {
            lockoutNotice = null
            activeChallengeApp = appPackage
            challengeProfileId = ""
            challengeProfileUnlocked = false
        }
    }

    private fun failActiveChallengeForLeaving() {
        val appPackage = activeChallengeApp
        if (appPackage.isBlank()) return
        clearActiveChallengeFlow()
        lifecycleScope.launch {
            prefs.applyChallengeFailure(appPackage)
        }
    }

    private fun clearActiveChallengeFlow() {
        activeChallengeApp = ""
        challengeProfileId = ""
        challengeProfileUnlocked = false
    }

    private fun startMonitorService() {
        val intent = Intent(this, AppMonitorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun Intent?.readLockoutNotice(): LockoutNotice? {
        val source = this ?: return null
        val appPackage = source.getStringExtra(EXTRA_LOCKOUT_APP)
            ?: source.getStringExtra(EXTRA_LOCKOUT_APP_SHORT)
        if (appPackage.isNullOrBlank()) return null
        val minutes = source.getIntExtra(
            EXTRA_LOCKOUT_MINUTES,
            source.getIntExtra(EXTRA_LOCKOUT_MINUTES_SHORT, 0)
        ).coerceAtLeast(0)
        return LockoutNotice(appPackage, minutes)
    }

    companion object {
        const val EXTRA_LOCKOUT_APP = "app.learngate.extra.LOCKOUT_APP"
        const val EXTRA_LOCKOUT_MINUTES = "app.learngate.extra.LOCKOUT_MINUTES"
        const val EXTRA_LOCKOUT_APP_SHORT = "lockout_app"
        const val EXTRA_LOCKOUT_MINUTES_SHORT = "lockout_minutes"
        const val EXTRA_CHALLENGE_APP = "app.learngate.extra.CHALLENGE_APP"
    }
}

@Composable
private fun BlockedAppChallengeFlow(
    blockedApp: String,
    repo: LearnGateRepository,
    prefs: PrefsManager,
    selectedProfileId: String,
    profileUnlocked: Boolean,
    onSelectProfile: (String) -> Unit,
    onProfileUnlocked: () -> Unit,
    onProfileBack: () -> Unit,
    onPass: () -> Unit,
    onTurnBack: () -> Unit,
    onLockout: (String, Int) -> Unit
) {
    val activeProfileId by prefs.childId.collectAsState(initial = "")

    if (activeProfileId.isNotBlank()) {
        ChallengeScreen(
            blockedApp = blockedApp,
            repo = repo,
            prefs = prefs,
            onPass = onPass,
            onTurnBack = onTurnBack,
            onLockout = onLockout
        )
        return
    }

    when {
        selectedProfileId.isBlank() -> {
            ProfileSelectScreen(
                prefs = prefs,
                onSelectProfile = onSelectProfile
            )
        }
        !profileUnlocked -> {
            ProfileGateScreen(
                prefs = prefs,
                profileId = selectedProfileId,
                onUnlocked = { _ -> onProfileUnlocked() },
                onBack = onProfileBack
            )
        }
        else -> {
            ChallengeScreen(
                blockedApp = blockedApp,
                repo = repo,
                prefs = prefs,
                onPass = onPass,
                onTurnBack = onTurnBack,
                onLockout = onLockout
            )
        }
    }
}

@Composable
private fun LockoutNoticeOverlay(
    notice: LockoutNotice,
    onDismiss: () -> Unit
) {
    val appName = displayAppName(notice.appPackage)
    val message = if (notice.minutes > 0) {
        val minutesLabel = if (notice.minutes == 1) "1 minute" else "${notice.minutes} minutes"
        "Your listed app $appName is blocked for $minutesLabel."
    } else {
        "Your listed app $appName is blocked while it remains in the block list."
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.Lock, null, tint = Rose400, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text("App Blocked", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Rose400)
                Spacer(Modifier.height(8.dp))
                Text(
                    message,
                    color = Slate400,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("OK", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun displayAppName(packageName: String): String = when (packageName) {
    "com.instagram.android" -> "Instagram"
    "com.google.android.youtube" -> "YouTube"
    "com.zhiliaoapp.musically" -> "TikTok"
    "com.snapchat.android" -> "Snapchat"
    "com.twitter.android" -> "X"
    else -> packageName
        .removePrefix("com.")
        .split(".")
        .lastOrNull()
        ?.replaceFirstChar { it.uppercase() }
        ?: packageName
}
