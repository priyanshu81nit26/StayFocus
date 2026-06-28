package app.learngate.ui.screens.child

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.PrefsManager
import app.learngate.ui.components.GlassCard
import app.learngate.ui.theme.Amber400
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Slate400
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChildOnboardingScreen(
    prefs: PrefsManager,
    onComplete: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var step by remember { mutableIntStateOf(0) }
    var selectedAvatar by remember { mutableStateOf(PrefsManager.AVATARS[0]) }
    var childName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (step) {
            0 -> {
                Text(
                    selectedAvatar,
                    fontSize = 80.sp
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    "Welcome to LearnGate!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "You're about to become a Brain Champion.\nSolve puzzles, earn XP, level up, and\nunlock your favorite apps!",
                    color = Slate400,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(40.dp))
                Button(
                    onClick = { step = 1 },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                ) {
                    Text("Let's Go!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }

            1 -> {
                Text(
                    "Pick Your Avatar",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "This is how you'll appear on the leaderboard",
                    color = Slate400,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(32.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PrefsManager.AVATARS.forEach { avatar ->
                            val isSelected = avatar == selectedAvatar
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Indigo400.copy(alpha = 0.3f)
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) Indigo400 else Slate400.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    )
                                    .clickable { selectedAvatar = avatar },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(avatar, fontSize = 32.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
                    Text(
                        selectedAvatar,
                        fontSize = 64.sp
                    )
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = { step = 2 },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                ) {
                    Text("Choose ${selectedAvatar}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            2 -> {
                Text(selectedAvatar, fontSize = 64.sp)
                Spacer(Modifier.height(16.dp))
                Text(
                    "Here's How It Works",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(24.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth()) {
                        HowItWorksRow("\uD83E\uDDE9", "Solve fun puzzles to unlock apps")
                        Spacer(Modifier.height(16.dp))
                        HowItWorksRow("\u2B50", "Earn XP and level up your brain")
                        Spacer(Modifier.height(16.dp))
                        HowItWorksRow("\uD83D\uDD25", "Build streaks for bonus rewards")
                        Spacer(Modifier.height(16.dp))
                        HowItWorksRow("\uD83C\uDFC6", "Climb the leaderboard")
                        Spacer(Modifier.height(16.dp))
                        HowItWorksRow("\uD83D\uDCA1", "Use hints if you're stuck (costs time!)")
                        Spacer(Modifier.height(16.dp))
                        HowItWorksRow("\uD83C\uDF81", "No hints = bonus points!")
                    }
                }

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        scope.launch {
                            prefs.setChildAvatar(selectedAvatar)
                            prefs.setChildOnboarded(true)
                            onComplete()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald400)
                ) {
                    Text("Start My Journey!", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun HowItWorksRow(emoji: String, text: String) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 24.sp)
        androidx.compose.foundation.layout.Spacer(Modifier.size(12.dp))
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}
