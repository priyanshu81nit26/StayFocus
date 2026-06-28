package app.learngate.ui.screens.overlay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.PrefsManager
import app.learngate.ui.components.GlassCard
import app.learngate.ui.theme.Amber400
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.LearnGateTheme
import app.learngate.ui.theme.Slate400
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NudgeOverlayActivity : ComponentActivity() {

    @Inject lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val message = intent.getStringExtra("nudge_message") ?: "Time for a break!"
        setContent {
            LearnGateTheme {
                NudgeScreen(
                    message = message,
                    prefs = prefs,
                    onTakeBreak = {
                        finishAndRemoveTask()
                    },
                    onContinue = {
                        finishAndRemoveTask()
                    }
                )
            }
        }
    }
}

@Composable
private fun NudgeScreen(
    message: String,
    prefs: PrefsManager,
    onTakeBreak: () -> Unit,
    onContinue: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val breatheTransition = rememberInfiniteTransition(label = "breathe")
    val breatheScale by breatheTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe_scale"
    )

    val activities = listOf(
        Triple(Icons.Filled.SelfImprovement, "Take 5 deep breaths", "Breathing helps reset your focus"),
        Triple(Icons.Filled.DirectionsWalk, "Stand up and stretch", "Move your body for 2 minutes"),
        Triple(Icons.Filled.WaterDrop, "Drink some water", "Staying hydrated helps concentration")
    )
    val suggestion = activities.random()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            suggestion.first,
            null,
            tint = Indigo400,
            modifier = Modifier
                .size(72.dp)
                .scale(breatheScale)
        )

        Spacer(Modifier.height(20.dp))

        Text(
            message,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    suggestion.second,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Emerald400,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    suggestion.third,
                    color = Slate400,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = {
                scope.launch {
                    prefs.recordVoluntaryBack()
                    prefs.addScreenTimeSaved(300)
                }
                onTakeBreak()
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Emerald400)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, null, tint = Amber400, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Take a Break (+${PrefsManager.POINTS_VOLUNTARY_BACK} pts)",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Continue Using", color = Slate400)
        }
    }
}
