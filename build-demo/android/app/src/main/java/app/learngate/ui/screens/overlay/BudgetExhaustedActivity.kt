package app.learngate.ui.screens.overlay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import app.learngate.ui.components.GlassCard
import app.learngate.ui.theme.Amber400
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.LearnGateTheme
import app.learngate.ui.theme.Rose400
import app.learngate.ui.theme.Slate400
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BudgetExhaustedActivity : ComponentActivity() {

    @Inject lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LearnGateTheme {
                BudgetExhaustedScreen(
                    prefs = prefs,
                    onDismiss = { finishAndRemoveTask() }
                )
            }
        }
    }

    @Deprecated("Use onBackPressedDispatcher")
    override fun onBackPressed() {}
}

@Composable
private fun BudgetExhaustedScreen(prefs: PrefsManager, onDismiss: () -> Unit) {
    val points by prefs.rewardPoints.collectAsState(initial = 0)
    val scope = rememberCoroutineScope()
    var redeemMessage by remember { mutableStateOf<String?>(null) }

    val bonusCost5 = 5 * PrefsManager.POINTS_PER_BONUS_MINUTE
    val bonusCost10 = 10 * PrefsManager.POINTS_PER_BONUS_MINUTE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.HourglassBottom,
            null,
            tint = Rose400,
            modifier = Modifier.size(80.dp)
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "Daily Budget Used Up",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "You've used all your screen time for today.\nCome back tomorrow with a fresh budget!",
            color = Slate400,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(24.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.Star, null, tint = Amber400, modifier = Modifier.size(28.dp))
                Spacer(Modifier.height(8.dp))
                Text("You have $points points", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(Modifier.height(4.dp))
                Text("Redeem points for bonus screen time", color = Slate400, fontSize = 12.sp)

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        scope.launch {
                            val ok = prefs.redeemBonusTime(5)
                            redeemMessage = if (ok) "Redeemed! +5 min bonus time" else "Not enough points"
                            if (ok) onDismiss()
                        }
                    },
                    enabled = points >= bonusCost5,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald400)
                ) {
                    Text("+5 min ($bonusCost5 pts)", fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = {
                        scope.launch {
                            val ok = prefs.redeemBonusTime(10)
                            redeemMessage = if (ok) "Redeemed! +10 min bonus time" else "Not enough points"
                            if (ok) onDismiss()
                        }
                    },
                    enabled = points >= bonusCost10,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Amber400)
                ) {
                    Text("+10 min ($bonusCost10 pts)", fontWeight = FontWeight.SemiBold)
                }

                redeemMessage?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = if (it.contains("Not")) Rose400 else Emerald400, fontSize = 13.sp)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("OK, I'll do something else", fontWeight = FontWeight.SemiBold)
        }
    }
}
