package app.learngate.ui.screens.child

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.LearnGateRepository
import app.learngate.data.PrefsManager
import app.learngate.ui.components.AccentGlassCard
import app.learngate.ui.components.GlassCard
import app.learngate.ui.components.GlassSurface
import app.learngate.ui.theme.Amber400
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Rose400
import app.learngate.ui.theme.Slate400
import app.learngate.ui.theme.Slate700
import coil.compose.AsyncImage
import org.json.JSONArray

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val avatar: String,
    val photoUri: String,
    val level: Int,
    val xp: Int,
    val streak: Int,
    val isCurrentUser: Boolean = false
)

@Composable
fun LeaderboardScreen(
    prefs: PrefsManager,
    repo: LearnGateRepository,
    onBack: () -> Unit
) {
    val avatar by prefs.childAvatar.collectAsState(initial = PrefsManager.AVATARS[0])
    val photoUri by prefs.childPhotoUri.collectAsState(initial = "")
    val level by prefs.childLevel.collectAsState(initial = 1)
    val xp by prefs.childXp.collectAsState(initial = 0)
    val title by prefs.childTitle.collectAsState(initial = PrefsManager.levelTitle(1))
    val streak by prefs.streakDays.collectAsState(initial = 0)
    val longestStreak by prefs.longestStreak.collectAsState(initial = 0)
    val totalSolved by prefs.totalChallengesSolved.collectAsState(initial = 0)
    val totalCorrect by prefs.totalCorrect.collectAsState(initial = 0)
    val points by prefs.rewardPoints.collectAsState(initial = 0)
    val achievements by prefs.achievements.collectAsState(initial = emptySet())
    val perfectSessions by prefs.perfectSessionCount.collectAsState(initial = 0)
    val noHints by prefs.noHintSolves.collectAsState(initial = 0)
    val childName by prefs.childNameLocal.collectAsState(initial = "You")
    val activeChildId by prefs.childId.collectAsState(initial = "")
    val childrenJson by prefs.childrenJson.collectAsState(initial = "[]")

    var leaderboard by remember { mutableStateOf<List<LeaderboardEntry>>(emptyList()) }

    LaunchedEffect(childrenJson, activeChildId, childName, avatar, photoUri, level, xp, streak) {
        leaderboard = buildFamilyLeaderboard(
            childrenJson = childrenJson,
            activeChildId = activeChildId,
            liveName = childName.ifEmpty { "You" },
            liveAvatar = avatar,
            livePhotoUri = photoUri,
            liveLevel = level,
            liveXp = xp,
            liveStreak = streak
        )
    }

    val xpNeeded = PrefsManager.xpForLevel(level)
    val xpProgress = if (xpNeeded > 0) xp.toFloat() / xpNeeded else 0f
    val accuracy = if (totalSolved > 0) (totalCorrect * 100 / totalSolved) else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(48.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = Slate400)
            }
            Text("My Profile", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(48.dp))
        }

        Spacer(Modifier.height(20.dp))

        AccentGlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = Amber400
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                LeaderboardAvatar(photoUri = photoUri, avatar = avatar, size = 72)
                Spacer(Modifier.height(8.dp))
                Text(childName.ifEmpty { "Champion" }, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(title, fontSize = 14.sp, color = Amber400)

                Spacer(Modifier.height(16.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatBubble("Level", "$level", Indigo400)
                    StatBubble("Streak", "$streak\uD83D\uDD25", Amber400)
                    StatBubble("Points", "$points", Emerald400)
                }

                Spacer(Modifier.height(16.dp))

                Text("XP: $xp / $xpNeeded", fontSize = 12.sp, color = Slate400)
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Slate700)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(xpProgress.coerceIn(0f, 1f))
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Indigo400)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text("Stats", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassSurface(modifier = Modifier.weight(1f), innerPadding = 14.dp) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\uD83E\uDDE9", fontSize = 24.sp)
                    Text("$totalSolved", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Solved", color = Slate400, fontSize = 11.sp)
                }
            }
            GlassSurface(modifier = Modifier.weight(1f), innerPadding = 14.dp) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\uD83C\uDFAF", fontSize = 24.sp)
                    Text("$accuracy%", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Accuracy", color = Slate400, fontSize = 11.sp)
                }
            }
            GlassSurface(modifier = Modifier.weight(1f), innerPadding = 14.dp) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\u26A1", fontSize = 24.sp)
                    Text("$longestStreak", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Best Streak", color = Slate400, fontSize = 11.sp)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassSurface(modifier = Modifier.weight(1f), innerPadding = 14.dp) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\u2728", fontSize = 24.sp)
                    Text("$perfectSessions", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Perfect", color = Slate400, fontSize = 11.sp)
                }
            }
            GlassSurface(modifier = Modifier.weight(1f), innerPadding = 14.dp) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\uD83E\uDDE0", fontSize = 24.sp)
                    Text("$noHints", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("No Hints", color = Slate400, fontSize = 11.sp)
                }
            }
            GlassSurface(modifier = Modifier.weight(1f), innerPadding = 14.dp) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\uD83C\uDFC5", fontSize = 24.sp)
                    Text("${achievements.size}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Badges", color = Slate400, fontSize = 11.sp)
                }
            }
        }

        if (achievements.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))
            Text("Achievements", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Spacer(Modifier.height(12.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    achievements.forEach { badge ->
                        val label = PrefsManager.ACHIEVEMENT_DEFS[badge] ?: badge
                        Text(label, fontSize = 15.sp, modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.EmojiEvents, null, tint = Amber400, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(8.dp))
            Text("Leaderboard", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        }
        Spacer(Modifier.height(12.dp))

        if (leaderboard.isEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Loading leaderboard...",
                    color = Slate400,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            leaderboard.forEach { entry ->
                val rankColor = when (entry.rank) {
                    1 -> Amber400
                    2 -> Slate400
                    3 -> Rose400
                    else -> Slate400.copy(alpha = 0.6f)
                }
                val rankEmoji = when (entry.rank) {
                    1 -> "\uD83E\uDD47"
                    2 -> "\uD83E\uDD48"
                    3 -> "\uD83E\uDD49"
                    else -> "#${entry.rank}"
                }

                GlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    innerPadding = 14.dp
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            rankEmoji,
                            fontSize = if (entry.rank <= 3) 24.sp else 14.sp,
                            modifier = Modifier.width(40.dp)
                        )
                        LeaderboardAvatar(photoUri = entry.photoUri, avatar = entry.avatar, size = 34)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (entry.isCurrentUser) "${entry.name} (You)" else entry.name,
                                fontWeight = if (entry.isCurrentUser) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 15.sp,
                                color = if (entry.isCurrentUser) Indigo400 else androidx.compose.ui.graphics.Color.Unspecified
                            )
                            Text(
                                "Lv.${entry.level} \u2022 ${entry.streak}\uD83D\uDD25 streak",
                                color = Slate400,
                                fontSize = 12.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${entry.xp}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Amber400
                            )
                            Text("XP", color = Slate400, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

private fun buildFamilyLeaderboard(
    childrenJson: String,
    activeChildId: String,
    liveName: String,
    liveAvatar: String,
    livePhotoUri: String,
    liveLevel: Int,
    liveXp: Int,
    liveStreak: Int
): List<LeaderboardEntry> {
    val entries = mutableListOf<LeaderboardEntry>()
    try {
        val children = JSONArray(childrenJson.ifBlank { "[]" })
        for (i in 0 until children.length()) {
            val child = children.getJSONObject(i)
            val childId = child.optString("id")
            val isCurrent = childId == activeChildId
            val level = if (isCurrent) liveLevel else child.optInt("level", 1)
            val xp = if (isCurrent) liveXp else child.optInt("xp", 0)
            val streak = if (isCurrent) liveStreak else child.optInt("streakDays", 0)
            entries.add(
                LeaderboardEntry(
                    rank = 0,
                    name = if (isCurrent) liveName else child.optString("name", "Child"),
                    avatar = if (isCurrent) liveAvatar else child.optString("avatar", PrefsManager.AVATARS[0]),
                    photoUri = if (isCurrent) livePhotoUri else child.optString("photoUri", ""),
                    level = level,
                    xp = xp,
                    streak = streak,
                    isCurrentUser = isCurrent
                )
            )
        }
    } catch (_: Exception) {
        // Fall back to the active child below.
    }

    if (entries.none { it.isCurrentUser }) {
        entries.add(
            LeaderboardEntry(
                rank = 0,
                name = liveName,
                avatar = liveAvatar,
                photoUri = livePhotoUri,
                level = liveLevel,
                xp = liveXp,
                streak = liveStreak,
                isCurrentUser = true
            )
        )
    }

    return entries
        .sortedWith(compareByDescending<LeaderboardEntry> { it.level }
            .thenByDescending { it.xp }
            .thenByDescending { it.streak })
        .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
}

@Composable
private fun LeaderboardAvatar(photoUri: String, avatar: String, size: Int) {
    if (photoUri.isNotBlank()) {
        AsyncImage(
            model = photoUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size.dp)
                .clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(CircleShape)
                .background(Indigo400.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(avatar.ifBlank { PrefsManager.AVATARS[0] }, fontSize = (size / 2).sp)
        }
    }
}

@Composable
private fun StatBubble(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Slate400, fontSize = 11.sp)
    }
}
