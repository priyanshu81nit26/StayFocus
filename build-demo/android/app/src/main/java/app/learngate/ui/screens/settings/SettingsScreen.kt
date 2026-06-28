package app.learngate.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import app.learngate.data.AccountType
import app.learngate.ui.components.GlassCard
import app.learngate.ui.components.GlassSurface
import app.learngate.ui.theme.Amber400
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Rose400
import app.learngate.ui.theme.Slate400
import app.learngate.ui.theme.Slate900

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val pinVerified by viewModel.pinVerified.collectAsState()
    val accountType by viewModel.accountType.collectAsState()

    if (!pinVerified) {
        PinGateScreen(
            onVerified = { },
            onBack = onBack,
            viewModel = viewModel,
            isIndividual = accountType == AccountType.INDIVIDUAL
        )
    } else {
        SettingsContent(
            onBack = onBack,
            onLogout = onLogout,
            viewModel = viewModel
        )
    }
}

@Composable
private fun PinGateScreen(
    onVerified: () -> Unit,
    onBack: () -> Unit,
    viewModel: SettingsViewModel,
    isIndividual: Boolean
) {
    val pinError by viewModel.pinError.collectAsState()
    var pin by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Lock, null, tint = Indigo400, modifier = Modifier.size(64.dp))

        Spacer(Modifier.height(20.dp))

        Text(if (isIndividual) "Settings" else "Parent Access", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            if (isIndividual) "Enter your PIN to continue" else "Enter your PIN to access settings",
            color = Slate400,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(32.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6) pin = it },
                    label = { Text(if (isIndividual) "PIN" else "Parent PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                    isError = pinError != null,
                    supportingText = pinError?.let { { Text(it, color = Rose400) } },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Indigo400,
                        unfocusedBorderColor = Slate400,
                        errorBorderColor = Rose400
                    )
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { viewModel.verifyPin(pin) },
            enabled = pin.length >= 4,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
        ) { Text("Unlock", fontWeight = FontWeight.SemiBold) }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Go Back")
        }
    }
}

@Composable
private fun SettingsContent(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel
) {
    val monitoringEnabled by viewModel.monitoringEnabled.collectAsState()
    val sessionPassMin by viewModel.sessionPassMin.collectAsState()
    val lockoutMin by viewModel.lockoutMin.collectAsState()
    val blockedApps by viewModel.blockedApps.collectAsState()
    val dailyBudgetEnabled by viewModel.dailyBudgetEnabled.collectAsState()
    val dailyBudgetMin by viewModel.dailyBudgetMin.collectAsState()
    val nudgeEnabled by viewModel.nudgeEnabled.collectAsState()
    val nudgeThresholdMin by viewModel.nudgeThresholdMin.collectAsState()
    val blockedAppFreezeUntil by viewModel.blockedAppFreezeUntil.collectAsState()
    val puzzleRules by viewModel.puzzleRules.collectAsState()
    val accountType by viewModel.accountType.collectAsState()
    val isIndividual = accountType == AccountType.INDIVIDUAL

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(48.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                viewModel.clearPinVerification()
                onBack()
                },
                modifier = Modifier.height(36.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(4.dp))
                Text("Back", fontSize = 13.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text("Settings", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Shield,
                            null,
                            tint = if (monitoringEnabled) Emerald400 else Rose400,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("App Monitoring", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (monitoringEnabled) "Protection is ON" else "Protection is OFF",
                                color = if (monitoringEnabled) Emerald400 else Rose400,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Switch(
                        checked = monitoringEnabled,
                        onCheckedChange = { viewModel.toggleMonitoring(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Emerald400,
                            checkedTrackColor = Emerald400.copy(alpha = 0.3f),
                            uncheckedThumbColor = Rose400,
                            uncheckedTrackColor = Rose400.copy(alpha = 0.3f)
                        )
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (isIndividual) {
                "Toggle off to pause self-monitoring on this device."
            } else {
                "Toggle off to let a parent use the device freely. Toggle on to activate monitoring for the active profile."
            },
            color = Slate400,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(20.dp))

        Text("Timer Settings", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))

        PuzzleRuleCard(
            title = "Series 1",
            subtitle = "First blocked-app attempt",
            puzzleCount = puzzleRules.tier1Puzzles,
            accessMin = puzzleRules.tier1Min,
            lockoutMin = puzzleRules.tier1LockoutMin,
            onPuzzleCount = { viewModel.updatePuzzleRules(puzzleRules.copy(tier1Puzzles = it)) },
            onAccessMin = { viewModel.updatePuzzleRules(puzzleRules.copy(tier1Min = it)) },
            onLockoutMin = { viewModel.updatePuzzleRules(puzzleRules.copy(tier1LockoutMin = it)) }
        )

        Spacer(Modifier.height(12.dp))

        PuzzleRuleCard(
            title = "Series 2",
            subtitle = "After the first access window ends",
            puzzleCount = puzzleRules.tier2Puzzles,
            accessMin = puzzleRules.tier2Min,
            lockoutMin = puzzleRules.tier2LockoutMin,
            onPuzzleCount = { viewModel.updatePuzzleRules(puzzleRules.copy(tier2Puzzles = it)) },
            onAccessMin = { viewModel.updatePuzzleRules(puzzleRules.copy(tier2Min = it)) },
            onLockoutMin = { viewModel.updatePuzzleRules(puzzleRules.copy(tier2LockoutMin = it)) }
        )

        Spacer(Modifier.height(12.dp))

        PuzzleRuleCard(
            title = "Series 3",
            subtitle = "Final high-difficulty series",
            puzzleCount = puzzleRules.tier3Puzzles,
            accessMin = puzzleRules.tier3Min,
            lockoutMin = puzzleRules.tier3LockoutMin,
            onPuzzleCount = { viewModel.updatePuzzleRules(puzzleRules.copy(tier3Puzzles = it)) },
            onAccessMin = { viewModel.updatePuzzleRules(puzzleRules.copy(tier3Min = it)) },
            onLockoutMin = { viewModel.updatePuzzleRules(puzzleRules.copy(tier3LockoutMin = it)) }
        )

        Spacer(Modifier.height(12.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.TimerOff, null, tint = Amber400, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Cooldown After Series 3", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(10.dp))
                RuleSlider(
                    label = "Cooldown",
                    value = puzzleRules.cooldownMin,
                    valueRange = 30f..360f,
                    steps = 10,
                    suffix = "m",
                    color = Amber400,
                    onValue = { viewModel.updatePuzzleRules(puzzleRules.copy(cooldownMin = it)) }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Text("Daily Screen Budget", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.HourglassBottom,
                            null,
                            tint = if (dailyBudgetEnabled) Indigo400 else Slate400,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Daily Time Limit", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (dailyBudgetEnabled) "Limit: ${dailyBudgetMin}m per day" else "No daily limit set",
                                color = if (dailyBudgetEnabled) Indigo400 else Slate400,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Switch(
                        checked = dailyBudgetEnabled,
                        onCheckedChange = { viewModel.toggleDailyBudget(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Indigo400,
                            checkedTrackColor = Indigo400.copy(alpha = 0.3f)
                        )
                    )
                }
                AnimatedVisibility(visible = dailyBudgetEnabled) {
                    Column {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Maximum screen time on blocked apps per day",
                            color = Slate400,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Slider(
                                value = dailyBudgetMin.toFloat(),
                                onValueChange = { viewModel.setDailyBudgetMin(it.toInt()) },
                                valueRange = 10f..480f,
                                steps = 46,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = Indigo400,
                                    activeTrackColor = Indigo400
                                )
                            )
                            Spacer(Modifier.width(12.dp))
                            GlassSurface(cornerRadius = 8.dp, innerPadding = 8.dp) {
                                Text(
                                    if (dailyBudgetMin >= 60) "${dailyBudgetMin / 60}h ${dailyBudgetMin % 60}m"
                                    else "${dailyBudgetMin}m",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Indigo400
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Text("Break Nudges", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Notifications,
                            null,
                            tint = if (nudgeEnabled) Amber400 else Slate400,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Break Reminders", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (nudgeEnabled) "After ${nudgeThresholdMin}m continuous use" else "Disabled",
                                color = if (nudgeEnabled) Amber400 else Slate400,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Switch(
                        checked = nudgeEnabled,
                        onCheckedChange = { viewModel.toggleNudge(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Amber400,
                            checkedTrackColor = Amber400.copy(alpha = 0.3f)
                        )
                    )
                }

                AnimatedVisibility(visible = nudgeEnabled) {
                    Column {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Show a break suggestion after continuous app use",
                            color = Slate400,
                            fontSize = 11.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Slider(
                                value = nudgeThresholdMin.toFloat(),
                                onValueChange = { viewModel.setNudgeThresholdMin(it.toInt()) },
                                valueRange = 5f..120f,
                                steps = 22,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = Amber400,
                                    activeTrackColor = Amber400
                                )
                            )
                            Spacer(Modifier.width(12.dp))
                            GlassSurface(cornerRadius = 8.dp, innerPadding = 8.dp) {
                                Text(
                                    "${nudgeThresholdMin}m",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Amber400
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Text("Blocked Apps", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))

        val allApps = listOf(
            "com.instagram.android" to "Instagram",
            "com.google.android.youtube" to "YouTube",
            "com.zhiliaoapp.musically" to "TikTok",
            "com.snapchat.android" to "Snapchat",
            "com.twitter.android" to "X (Twitter)",
            "com.facebook.katana" to "Facebook",
            "com.reddit.frontpage" to "Reddit",
            "com.discord" to "Discord",
        )
        val now = System.currentTimeMillis()

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                allApps.forEach { (pkg, name) ->
                    val isBlocked = blockedApps.contains(pkg)
                    val frozenUntil = blockedAppFreezeUntil[pkg] ?: 0L
                    val isFrozen = isBlocked && frozenUntil > now
                    val daysLeft = (((frozenUntil - now).coerceAtLeast(0L) + 86_399_999L) / 86_400_000L).toInt()
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Apps,
                                null,
                                tint = if (isBlocked) Rose400 else Slate400,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(name, fontSize = 15.sp)
                                if (isFrozen) {
                                    Text("Frozen for $daysLeft more day${if (daysLeft == 1) "" else "s"}", color = Amber400, fontSize = 11.sp)
                                }
                            }
                        }
                        Switch(
                            checked = isBlocked,
                            onCheckedChange = { checked ->
                                val updated = blockedApps.toMutableSet()
                                if (checked) updated.add(pkg) else updated.remove(pkg)
                                viewModel.setBlockedApps(updated)
                            },
                            enabled = !isFrozen,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Rose400,
                                checkedTrackColor = Rose400.copy(alpha = 0.3f)
                            )
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = {
                viewModel.clearPinVerification()
                viewModel.logout()
                onLogout()
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(Icons.Filled.Logout, null, tint = Rose400, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Sign Out", color = Rose400, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun PuzzleRuleCard(
    title: String,
    subtitle: String,
    puzzleCount: Int,
    accessMin: Int,
    lockoutMin: Int,
    onPuzzleCount: (Int) -> Unit,
    onAccessMin: (Int) -> Unit,
    onLockoutMin: (Int) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.PlayArrow, null, tint = Emerald400, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(subtitle, color = Slate400, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            RuleSlider(
                label = "Puzzles",
                value = puzzleCount,
                valueRange = 1f..10f,
                steps = 8,
                suffix = "",
                color = Indigo400,
                onValue = onPuzzleCount
            )
            RuleSlider(
                label = "Access",
                value = accessMin,
                valueRange = 1f..60f,
                steps = 58,
                suffix = "m",
                color = Emerald400,
                onValue = onAccessMin
            )
            RuleSlider(
                label = "Freeze on fail",
                value = lockoutMin,
                valueRange = 1f..120f,
                steps = 118,
                suffix = "m",
                color = Rose400,
                onValue = onLockoutMin
            )
        }
    }
}

@Composable
private fun RuleSlider(
    label: String,
    value: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    suffix: String,
    color: Color,
    onValue: (Int) -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = Slate400, fontSize = 12.sp)
            GlassSurface(cornerRadius = 8.dp, innerPadding = 8.dp) {
                Text("$value$suffix", color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValue(it.toInt()) },
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color
            )
        )
    }
}
