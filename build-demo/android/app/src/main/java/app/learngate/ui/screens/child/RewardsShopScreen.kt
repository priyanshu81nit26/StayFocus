package app.learngate.ui.screens.child

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.PrefsManager
import app.learngate.ui.components.AccentGlassCard
import app.learngate.ui.components.GlassCard
import app.learngate.ui.components.GlassSurface
import app.learngate.ui.theme.Amber400
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Rose400
import app.learngate.ui.theme.Slate400
import kotlinx.coroutines.launch

data class ShopItem(
    val emoji: String,
    val name: String,
    val description: String,
    val cost: Int,
    val action: String
)

@Composable
fun RewardsShopScreen(
    prefs: PrefsManager,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val points by prefs.rewardPoints.collectAsState(initial = 0)
    val totalEarned by prefs.totalPointsEarned.collectAsState(initial = 0)
    val avatar by prefs.childAvatar.collectAsState(initial = PrefsManager.AVATARS[0])
    val level by prefs.childLevel.collectAsState(initial = 1)
    var purchaseMessage by remember { mutableStateOf<String?>(null) }

    val shopItems = listOf(
        ShopItem("\u23F0", "+5 min Screen Time", "Add 5 extra minutes to your current pass", 100, "bonus_5"),
        ShopItem("\u23F1\uFE0F", "+15 min Screen Time", "Add 15 extra minutes to your current pass", 250, "bonus_15"),
        ShopItem("\u23F3", "+30 min Screen Time", "Add 30 extra minutes to your current pass", 450, "bonus_30"),
        ShopItem("\uD83C\uDFA8", "Change Avatar", "Pick a new avatar for your profile", 50, "avatar"),
        ShopItem("\u2728", "Skip One Puzzle", "Remove one puzzle from your next challenge (coming soon)", 300, "skip_puzzle"),
        ShopItem("\uD83D\uDC8E", "Double XP (1 day)", "Earn 2x XP on all challenges today (coming soon)", 500, "double_xp")
    )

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
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, "Back", tint = Slate400)
            }
            Text("Rewards Shop", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(48.dp))
        }

        Spacer(Modifier.height(20.dp))

        AccentGlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = Amber400
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(avatar, fontSize = 48.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, null, tint = Amber400, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("$points", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Amber400)
                    Spacer(Modifier.width(4.dp))
                    Text("points", fontSize = 16.sp, color = Slate400)
                }
                Spacer(Modifier.height(4.dp))
                Text("Level $level \u2022 $totalEarned total earned", color = Slate400, fontSize = 13.sp)
            }
        }

        if (purchaseMessage != null) {
            Spacer(Modifier.height(12.dp))
            GlassSurface(modifier = Modifier.fillMaxWidth(), innerPadding = 12.dp) {
                Text(
                    purchaseMessage!!,
                    fontSize = 14.sp,
                    color = Emerald400,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Spend Your Points", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))

        shopItems.forEach { item ->
            val canAfford = points >= item.cost
            val isComingSoon = item.action == "skip_puzzle" || item.action == "double_xp"

            GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.emoji, fontSize = 32.sp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text(item.description, color = Slate400, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, null, tint = Amber400, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "${item.cost}",
                                fontWeight = FontWeight.Bold,
                                color = if (canAfford) Amber400 else Rose400
                            )
                        }
                        if (isComingSoon) {
                            OutlinedButton(
                                onClick = { },
                                enabled = false
                            ) { Text("Coming Soon", fontSize = 13.sp) }
                        } else {
                            Button(
                                onClick = {
                                    scope.launch {
                                        when (item.action) {
                                            "bonus_5" -> {
                                                if (prefs.redeemBonusTime(5)) purchaseMessage = "+5 minutes added!"
                                                else purchaseMessage = "Not enough points"
                                            }
                                            "bonus_15" -> {
                                                if (prefs.redeemBonusTime(15)) purchaseMessage = "+15 minutes added!"
                                                else purchaseMessage = "Not enough points"
                                            }
                                            "bonus_30" -> {
                                                if (prefs.redeemBonusTime(30)) purchaseMessage = "+30 minutes added!"
                                                else purchaseMessage = "Not enough points"
                                            }
                                            "avatar" -> {
                                                if (prefs.spendRewardPoints(item.cost)) {
                                                    val newAvatar = PrefsManager.AVATARS.random()
                                                    prefs.setChildAvatar(newAvatar)
                                                    purchaseMessage = "New avatar: $newAvatar!"
                                                } else {
                                                    purchaseMessage = "Not enough points"
                                                }
                                            }
                                        }
                                    }
                                },
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canAfford) Emerald400 else Slate400
                                )
                            ) {
                                Icon(Icons.Filled.ShoppingCart, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Buy", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Text("How to Earn Points", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                EarnRow("\u2705", "Correct answer", "+10 pts each")
                Spacer(Modifier.height(8.dp))
                EarnRow("\uD83E\uDDE0", "No hints used", "+30 pts")
                Spacer(Modifier.height(8.dp))
                EarnRow("\uD83E\uDDD8", "Go back voluntarily", "+50 pts")
                Spacer(Modifier.height(8.dp))
                EarnRow("\uD83D\uDD25", "7-day streak", "+100 pts")
                Spacer(Modifier.height(8.dp))
                EarnRow("\uD83C\uDFC5", "Earn a badge", "+25 pts each")
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun EarnRow(emoji: String, action: String, reward: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 18.sp)
            Spacer(Modifier.width(10.dp))
            Text(action, fontSize = 14.sp)
        }
        Text(reward, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Amber400)
    }
}
