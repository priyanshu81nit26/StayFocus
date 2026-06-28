package app.learngate.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import app.learngate.ui.components.AccentGlassCard
import app.learngate.ui.components.GlassCard
import app.learngate.ui.components.GlassSurface
import app.learngate.ui.components.PremiumActionSurface
import app.learngate.ui.components.PremiumStaticSurface
import app.learngate.ui.theme.Amber400
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Rose400
import app.learngate.ui.theme.Slate400
import app.learngate.ui.theme.Slate700
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import app.learngate.data.PrefsManager
import app.learngate.ui.navigation.LockoutNotice
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(
    lockoutNotice: LockoutNotice? = null,
    onLockoutNoticeDismissed: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToLeaderboard: () -> Unit = {},
    onNavigateToRewardsShop: () -> Unit = {},
    onNavigateToParentDashboard: () -> Unit = {},
    showProfileSwitch: Boolean = true,
    onNavigateToProfileEdit: () -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val stats by viewModel.stats.collectAsState()
    val childName by viewModel.childName.collectAsState()
    val monitoringEnabled by viewModel.monitoringEnabled.collectAsState()
    val budgetInfo by viewModel.budgetInfo.collectAsState()
    val rewardInfo by viewModel.rewardInfo.collectAsState()
    val childLevel by viewModel.childLevel.collectAsState()
    val childXp by viewModel.childXp.collectAsState()
    val childAvatar by viewModel.childAvatar.collectAsState()
    val childPhotoUri by viewModel.childPhotoUri.collectAsState()
    val childTitle by viewModel.childTitle.collectAsState()
    val screenTimeSaved by viewModel.screenTimeSavedSec.collectAsState()
    val storedLockoutNotice by viewModel.dashboardLockoutNotice.collectAsState()
    val lockoutUntil by viewModel.lockoutUntil.collectAsState()
    val sessionPassUntil by viewModel.sessionPassUntil.collectAsState()
    val sessionPassMin by viewModel.sessionPassMin.collectAsState()
    val progressiveStage by viewModel.progressiveStage.collectAsState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        viewModel.loadData()
    }

    val xpNeeded = PrefsManager.xpForLevel(childLevel)
    val xpProgress = if (xpNeeded > 0) childXp.toFloat() / xpNeeded else 0f

    val visibleLockoutNotice = lockoutNotice ?: storedLockoutNotice
    val dismissLockoutNotice = {
        viewModel.dismissLockoutNotice()
        onLockoutNoticeDismissed()
    }
    val freezeRemainingMs by produceState(initialValue = 0L, lockoutUntil) {
        while (true) {
            val remaining = (lockoutUntil - System.currentTimeMillis()).coerceAtLeast(0L)
            value = remaining
            if (remaining == 0L) break
            delay(1000)
        }
    }
    val accessRemainingMs by produceState(initialValue = 0L, sessionPassUntil) {
        while (true) {
            val remaining = (sessionPassUntil - System.currentTimeMillis()).coerceAtLeast(0L)
            value = remaining
            if (remaining == 0L) break
            delay(1000)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
        Spacer(Modifier.height(48.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("LearnGate", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (showProfileSwitch) "Active profile: $childName" else "Personal dashboard",
                    color = Slate400,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        DashboardNavBar(
            showProfileSwitch = showProfileSwitch,
            onProfiles = onNavigateToParentDashboard,
            onLeaderboard = onNavigateToLeaderboard,
            onShop = onNavigateToRewardsShop,
            onSettings = onNavigateToSettings
        )

        Spacer(Modifier.height(16.dp))

        if (freezeRemainingMs > 0) {
            FreezeCountdownBanner(remainingMs = freezeRemainingMs)
            Spacer(Modifier.height(16.dp))
        } else if (accessRemainingMs > 0) {
            AccessCountdownBanner(
                remainingMs = accessRemainingMs,
                stage = progressiveStage,
                durationMin = sessionPassMin
            )
            Spacer(Modifier.height(16.dp))
        }

        PremiumActionSurface(
            modifier = Modifier.fillMaxWidth(),
            accentColor = Indigo400,
            selected = true,
            onClick = onNavigateToProfileEdit
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DashboardAvatar(photoUri = childPhotoUri, avatar = childAvatar)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Level $childLevel", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Indigo400)
                            Text(childTitle, fontSize = 12.sp, color = Slate400)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.LocalFireDepartment,
                                null,
                                tint = Amber400,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "${stats.currentStreak}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Amber400
                            )
                        }
                        Text("streak", color = Slate400, fontSize = 11.sp)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("XP: $childXp / $xpNeeded", fontSize = 11.sp, color = Slate400)
                    Text("Tap to edit profile", fontSize = 11.sp, color = Indigo400)
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Slate700)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(xpProgress.coerceIn(0f, 1f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Indigo400)
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        PremiumStaticSurface(
            modifier = Modifier.fillMaxWidth(),
            accentColor = if (monitoringEnabled) Emerald400 else Rose400
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Shield, null,
                        tint = if (monitoringEnabled) Emerald400 else Rose400,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            if (monitoringEnabled) "Protection Active" else "Protection Paused",
                            color = if (monitoringEnabled) Emerald400 else Rose400,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        if (monitoringEnabled) {
                            Text("Blocklisted apps cannot open", color = Slate400, fontSize = 12.sp)
                        } else {
                            Text("Tap Settings to re-enable", color = Slate400, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (budgetInfo.enabled) {
            Spacer(Modifier.height(16.dp))

            Text("Daily Screen Budget", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Spacer(Modifier.height(12.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.HourglassBottom, null, tint = Indigo400, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Time Remaining", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                        val remMin = budgetInfo.remainingSeconds / 60
                        val remSec = budgetInfo.remainingSeconds % 60
                        Text(
                            "${remMin}m ${remSec}s",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = when {
                                budgetInfo.remainingSeconds <= 300 -> Rose400
                                budgetInfo.remainingSeconds <= 900 -> Amber400
                                else -> Emerald400
                            }
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    val budgetTotalSec = budgetInfo.budgetMin * 60f
                    val progress = if (budgetTotalSec > 0) (budgetInfo.usedSeconds / budgetTotalSec).coerceIn(0f, 1f) else 0f
                    val barColor = when {
                        progress > 0.9f -> Rose400
                        progress > 0.7f -> Amber400
                        else -> Emerald400
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Slate700)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(6.dp))
                                .background(barColor)
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${budgetInfo.usedSeconds / 60}m used", color = Slate400, fontSize = 11.sp)
                        Text("${budgetInfo.budgetMin}m budget", color = Slate400, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Today's Activity", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.School,
                label = "Challenges",
                value = "${stats.totalChallenges}",
                color = Indigo400
            )
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.CheckCircle,
                label = "Correct",
                value = "${stats.correctAnswers}",
                color = Emerald400
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Apps,
                label = "Blocked",
                value = "${stats.appsBlocked}",
                color = Amber400
            )
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Lock,
                label = "Lockouts",
                value = "${stats.lockouts}",
                color = Rose400
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.TrendingUp,
                label = "Accuracy",
                value = "${stats.accuracy}%",
                color = Indigo400
            )
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.BarChart,
                label = "Turned Back",
                value = "${stats.turnedBack}",
                color = Emerald400
            )
        }

        if (screenTimeSaved > 0) {
            Spacer(Modifier.height(16.dp))

            AccentGlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = Emerald400
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Timer, null, tint = Emerald400, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            val hours = screenTimeSaved / 3600
                            val mins = (screenTimeSaved % 3600) / 60
                            Text(
                                if (hours > 0) "${hours}h ${mins}m saved"
                                else "${mins}m saved",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Emerald400
                            )
                            Text("Screen time redirected to learning", color = Slate400, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Rewards", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            PremiumActionSurface(
                accentColor = Indigo400,
                innerPadding = 8.dp,
                onClick = onNavigateToRewardsShop
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Shop", color = Indigo400, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.ArrowForward, null, tint = Indigo400, modifier = Modifier.size(16.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        PremiumActionSurface(
            modifier = Modifier.fillMaxWidth(),
            accentColor = Amber400,
            selected = true,
            onClick = onNavigateToRewardsShop
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, null, tint = Amber400, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "${rewardInfo.points} Points",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Amber400
                            )
                            Text("${rewardInfo.totalEarned} total earned", color = Slate400, fontSize = 12.sp)
                        }
                    }
                    Icon(Icons.Filled.EmojiEvents, null, tint = Amber400, modifier = Modifier.size(32.dp))
                }

                Spacer(Modifier.height(16.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassSurface(modifier = Modifier.weight(1f), innerPadding = 12.dp) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.VolunteerActivism, null, tint = Emerald400, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(4.dp))
                            Text("${rewardInfo.voluntaryBacks}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Emerald400)
                            Text("Breaks Taken", color = Slate400, fontSize = 10.sp)
                        }
                    }
                    GlassSurface(modifier = Modifier.weight(1f), innerPadding = 12.dp) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.School, null, tint = Indigo400, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(4.dp))
                            Text("${rewardInfo.noHintSolves}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Indigo400)
                            Text("No-Hint Solves", color = Slate400, fontSize = 10.sp)
                        }
                    }
                }

                if (rewardInfo.achievements.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    val badgeLabels = rewardInfo.achievements.map { badge ->
                        PrefsManager.ACHIEVEMENT_DEFS[badge] ?: badge
                    }
                    Text(badgeLabels.joinToString(" - "), color = Slate400, fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text("Blocked Apps", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))

        val blockedApps by viewModel.blockedApps.collectAsState()
        val appUsage by viewModel.appUsage.collectAsState()
        val usageByApp = appUsage.associateBy { it.packageName }
        if (blockedApps.isEmpty()) {
            GlassSurface(modifier = Modifier.fillMaxWidth(), innerPadding = 14.dp) {
                Text("No blocked apps selected", color = Slate400, fontSize = 14.sp)
            }
        } else {
            blockedApps.forEach { app ->
                GlassSurface(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), innerPadding = 14.dp) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Apps, null, tint = Rose400, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(displayAppName(app), fontSize = 15.sp)
                            val usage = usageByApp[app]
                            if (usage != null && (usage.secondsUsed > 0L || usage.blockedAttempts > 0)) {
                                Text(
                                    "${formatUsageSeconds(usage.secondsUsed)} used - ${usage.blockedAttempts} blocked attempts",
                                    color = Slate400,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

            Spacer(Modifier.height(32.dp))
        }

        visibleLockoutNotice?.let { notice ->
            val appName = displayAppName(notice.appPackage)
            val blockMessage = if (notice.minutes > 0) {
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
                            blockMessage,
                            color = Slate400,
                            fontSize = 15.sp
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = dismissLockoutNotice,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("OK", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardAvatar(photoUri: String, avatar: String) {
    if (photoUri.isNotBlank()) {
        AsyncImage(
            model = photoUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
        )
    } else {
        Text(avatar, fontSize = 40.sp)
    }
}

@Composable
private fun DashboardNavBar(
    showProfileSwitch: Boolean,
    onProfiles: () -> Unit,
    onLeaderboard: () -> Unit,
    onShop: () -> Unit,
    onSettings: () -> Unit
) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 8.dp,
        innerPadding = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DashboardNavItem(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Shield,
                label = "Home",
                color = Indigo400,
                selected = true,
                onClick = {}
            )
            if (showProfileSwitch) {
                DashboardNavItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.People,
                    label = "Profiles",
                    color = Slate400,
                    selected = false,
                    onClick = onProfiles
                )
            }
            DashboardNavItem(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.EmojiEvents,
                label = "Rank",
                color = Amber400,
                selected = false,
                onClick = onLeaderboard
            )
            DashboardNavItem(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Star,
                label = "Shop",
                color = Amber400,
                selected = false,
                onClick = onShop
            )
            DashboardNavItem(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Settings,
                label = "Settings",
                color = Slate400,
                selected = false,
                onClick = onSettings
            )
        }
    }
}

@Composable
private fun DashboardNavItem(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    PremiumActionSurface(
        modifier = modifier.height(58.dp),
        accentColor = color,
        selected = selected,
        innerPadding = 0.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 7.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(19.dp))
            Spacer(Modifier.height(3.dp))
            Text(
                label,
                color = color,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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

private fun formatUsageSeconds(seconds: Long): String {
    val safeSeconds = seconds.coerceAtLeast(0L)
    val hours = safeSeconds / 3600L
    val minutes = (safeSeconds % 3600L) / 60L
    return when {
        hours > 0L -> "${hours}h ${minutes}m"
        minutes > 0L -> "${minutes}m"
        else -> "${safeSeconds}s"
    }
}

@Composable
private fun FreezeCountdownBanner(remainingMs: Long) {
    val totalSeconds = ((remainingMs + 999L) / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L

    AccentGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = Rose400
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Lock, null, tint = Rose400, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Blocked Apps Frozen", color = Rose400, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Allowed apps stay available", color = Slate400, fontSize = 12.sp)
            }
            Text(
                String.format("%02d:%02d", minutes, seconds),
                color = Rose400,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        }
    }
}

@Composable
private fun AccessCountdownBanner(remainingMs: Long, stage: Int, durationMin: Int) {
    val totalSeconds = ((remainingMs + 999L) / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    val totalWindowMs = durationMin.coerceAtLeast(1) * 60_000f
    val progress = (remainingMs / totalWindowMs).coerceIn(0f, 1f)
    val nextText = if (stage > app.learngate.data.PuzzleRules.MAX_TIER) {
        "Cooldown starts when time ends"
    } else {
        "Series ${PrefsManager.challengeNumberForStage(stage)} starts when time ends"
    }

    AccentGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = Emerald400
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Timer, null, tint = Emerald400, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Blocked Apps Open", color = Emerald400, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(nextText, color = Slate400, fontSize = 12.sp)
                }
                Text(
                    String.format("%02d:%02d", minutes, seconds),
                    color = Emerald400,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(99.dp)),
                color = Emerald400,
                trackColor = Slate700.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun StatTile(modifier: Modifier, icon: ImageVector, label: String, value: String, color: Color) {
    PremiumStaticSurface(modifier = modifier, accentColor = color, innerPadding = 16.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(8.dp))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = color)
            Text(
                label,
                color = Slate400,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
