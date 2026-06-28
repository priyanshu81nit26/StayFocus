package app.learngate.ui.screens.overlay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.PrefsManager
import app.learngate.ui.components.AccentGlassCard
import app.learngate.ui.components.GlassCard
import app.learngate.ui.theme.Amber400
import app.learngate.ui.theme.LearnGateTheme
import app.learngate.ui.theme.Rose400
import app.learngate.ui.theme.Slate400
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject

@AndroidEntryPoint
class LockoutOverlayActivity : ComponentActivity() {

    @Inject lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LearnGateTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val lockoutUntil by prefs.lockoutUntil.collectAsState(initial = 0L)
                    LockoutScreen(
                        lockoutUntil = lockoutUntil,
                        onExpired = { finishAndRemoveTask() }
                    )
                }
            }
        }
    }

    @Deprecated("Use onBackPressedDispatcher")
    override fun onBackPressed() {}
}

@Composable
fun LockoutScreen(lockoutUntil: Long, onExpired: () -> Unit) {
    var remaining by remember { mutableLongStateOf(0L) }

    LaunchedEffect(lockoutUntil) {
        while (true) {
            val diff = lockoutUntil - System.currentTimeMillis()
            if (diff <= 0) {
                onExpired()
                break
            }
            remaining = diff
            delay(1000)
        }
    }

    val minutes = (remaining / 60000).toInt()
    val seconds = ((remaining % 60000) / 1000).toInt()

    val tips = listOf(
        "Read a chapter of your favorite book",
        "Draw something creative",
        "Help with a chore at home",
        "Practice a musical instrument",
        "Write in a journal",
        "Build something with blocks or LEGO",
        "Go outside and play"
    )
    val tip = remember { tips.random() }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val pulse = rememberInfiniteTransition(label = "pulse")
        val scale by pulse.animateFloat(
            initialValue = 1f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
            label = "scale"
        )

        Icon(Icons.Filled.Lock, null, tint = Rose400, modifier = Modifier.size(72.dp).scale(scale))

        Spacer(Modifier.height(20.dp))

        Text("Time Out", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Rose400)

        Spacer(Modifier.height(8.dp))

        Text(
            "Take a break from screens.\nCome back when the timer ends.",
            color = Slate400,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        AccentGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = Rose400) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    String.format("%02d:%02d", minutes, seconds),
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text("remaining", color = Slate400, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(32.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                Text("While you wait...", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Amber400)
                Spacer(Modifier.height(8.dp))
                Text(tip, color = Slate400, fontSize = 14.sp)
            }
        }
    }
}
