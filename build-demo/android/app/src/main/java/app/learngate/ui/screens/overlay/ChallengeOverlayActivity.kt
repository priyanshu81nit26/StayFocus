package app.learngate.ui.screens.overlay

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.LearnGateRepository
import app.learngate.data.PrefsManager
import app.learngate.ui.MainActivity
import app.learngate.ui.components.GlassCard
import app.learngate.ui.components.GlassSurface
import app.learngate.ui.theme.Amber400
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.LearnGateTheme
import app.learngate.ui.theme.Rose400
import app.learngate.ui.theme.Slate400
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ChallengeOverlayActivity : ComponentActivity() {

    @Inject lateinit var repo: LearnGateRepository
    @Inject lateinit var prefs: PrefsManager
    private var challengeResolved = false
    private var currentBlockedApp = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val blockedApp = intent.getStringExtra("blocked_app") ?: ""
        currentBlockedApp = blockedApp

        setContent {
            LearnGateTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ChallengeScreen(
                        blockedApp = blockedApp,
                        repo = repo,
                        prefs = prefs,
                        onPass = {
                            challengeResolved = true
                            finishAndRemoveTask()
                        },
                        onTurnBack = {
                            challengeResolved = true
                            finishAndRemoveTask()
                        },
                        onLockout = { _, _ ->
                            challengeResolved = true
                            val dashboardIntent = Intent(this, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            }
                            startActivity(dashboardIntent)
                            finish()
                        }
                    )
                }
            }
        }
    }

    @Deprecated("Use onBackPressedDispatcher")
    override fun onBackPressed() {}

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        failChallengeForLeaving()
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) failChallengeForLeaving()
    }

    private fun failChallengeForLeaving() {
        if (challengeResolved || currentBlockedApp.isBlank()) return
        challengeResolved = true
        lifecycleScope.launch {
            prefs.applyChallengeFailure(currentBlockedApp)
            finishAndRemoveTask()
        }
    }
}

private const val HINT_PENALTY_SECONDS = 30
private const val MAX_HINTS = 3

private fun impossibleFinalChallenge(): Map<String, Any> =
    mapOf(
        "id" to "local_final_impossible",
        "question" to "Final proof check: enter the hidden verification phrase for this device session.",
        "inputType" to "text",
        "answer" to "__learngate_hidden_final__",
        "hintCount" to 0,
        "forceIncorrect" to true,
        "localHints" to emptyList<String>()
    )

private fun repeatedChallenges(
    source: List<Map<String, Any>>,
    count: Int
): List<Map<String, Any>> {
    if (source.isEmpty() || count <= 0) return emptyList()
    return List(count) { index ->
        val base = source[index % source.size]
        base + ("id" to "${base["id"]}_$index")
    }
}

private fun localChallengesForStage(stage: Int, count: Int): List<Map<String, Any>> {
    val tier = PrefsManager.normalizedChallengeTier(stage)
    val base = when (tier) {
        0 -> listOf(
            mapOf("id" to "local_1_0", "question" to "What is 7 x 8?", "inputType" to "number", "answer" to "56", "hintCount" to 3, "localHints" to listOf("7 x 7 = 49, then add 7", "It is in the 50s", "It is an even number")),
            mapOf("id" to "local_1_1", "question" to "What is 15 + 28?", "inputType" to "number", "answer" to "43", "hintCount" to 3, "localHints" to listOf("15 + 25 = 40, then add 3", "It is an odd number", "It is in the 40s")),
            mapOf("id" to "local_1_2", "question" to "What is 100 / 4?", "inputType" to "number", "answer" to "25", "hintCount" to 3, "localHints" to listOf("Think of splitting 100 into 4 groups", "It is an odd number", "It is 25"))
        )
        1 -> listOf(
            mapOf("id" to "local_2_0", "question" to "What is 12 x 9?", "inputType" to "number", "answer" to "108", "hintCount" to 3, "localHints" to listOf("12 x 10 is 120", "Subtract 12 from 120", "It is 108")),
            mapOf("id" to "local_2_1", "question" to "What is 144 / 12?", "inputType" to "number", "answer" to "12", "hintCount" to 3, "localHints" to listOf("12 x 12 = 144", "It is the same number as the divisor", "It is 12")),
            mapOf("id" to "local_2_2", "question" to "Complete the pattern: 6, 12, 24, 48, ?", "inputType" to "number", "answer" to "96", "hintCount" to 3, "localHints" to listOf("Each number doubles", "48 x 2", "It is 96"))
        )
        else -> listOf(
            mapOf("id" to "local_3_0", "question" to "What is 19 x 17?", "inputType" to "number", "answer" to "323", "hintCount" to 2, "localHints" to listOf("20 x 17 is 340", "Subtract 17")),
            mapOf("id" to "local_3_1", "question" to "A train travels 84 km in 1 hour 12 minutes. What is its speed in km/h?", "inputType" to "number", "answer" to "70", "hintCount" to 2, "localHints" to listOf("1 hour 12 minutes is 1.2 hours", "84 / 1.2")),
            mapOf("id" to "local_3_2", "question" to "Find x: 3x + 17 = 5x - 29", "inputType" to "number", "answer" to "23", "hintCount" to 2, "localHints" to listOf("Move x terms to one side", "46 = 2x")),
            mapOf("id" to "local_3_3", "question" to "What is the least common multiple of 18, 24 and 30?", "inputType" to "number", "answer" to "360", "hintCount" to 2, "localHints" to listOf("Prime factors help", "Use the highest powers of 2, 3 and 5"))
        )
    }
    val safeCount = count.coerceAtLeast(1)
    return if (tier == PrefsManager.MAX_PROGRESSIVE_STAGE - 1) {
        repeatedChallenges(base, safeCount - 1) + impossibleFinalChallenge()
    } else {
        repeatedChallenges(base, safeCount)
    }
}

@Composable
fun ChallengeScreen(
    blockedApp: String,
    repo: LearnGateRepository,
    prefs: PrefsManager,
    onPass: () -> Unit,
    onTurnBack: () -> Unit,
    onLockout: (String, Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true) }
    var sessionId by remember { mutableStateOf("") }
    var challenges by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var userAnswer by remember { mutableStateOf("") }
    val answers = remember { mutableStateListOf<Map<String, Any>>() }
    var phase by remember { mutableStateOf("challenge") }
    var resultMessage by remember { mutableStateOf("") }
    var progressiveStage by remember { mutableIntStateOf(0) }
    var challengeNumber by remember { mutableIntStateOf(1) }
    var rewardAccessMin by remember { mutableIntStateOf(5) }
    var lockoutMin by remember { mutableIntStateOf(PrefsManager.DEMO_LOCKOUT_MIN) }

    var totalHintsUsed by remember { mutableIntStateOf(0) }
    val revealedHints = remember { mutableStateListOf<String>() }
    var hintLoading by remember { mutableStateOf(false) }
    var currentHintIndex by remember { mutableIntStateOf(0) }
    var passTimeDisplay by remember { mutableStateOf("") }
    val challengeStartTime = remember { System.currentTimeMillis() }

    LaunchedEffect(Unit) {
        prefs.startChallenge(blockedApp)
        progressiveStage = prefs.progressiveStage.first()
        val puzzleCount = prefs.challengePuzzleCountForCurrentStage()
        val difficulty = prefs.challengeDifficultyForCurrentStage()
        val isFinalTier = PrefsManager.normalizedChallengeTier(progressiveStage) == PrefsManager.MAX_PROGRESSIVE_STAGE - 1
        challengeNumber = prefs.challengeNumberForCurrentStage()
        rewardAccessMin = prefs.challengeRewardMinutesForCurrentStage()
        lockoutMin = prefs.challengeLockoutMinutesForCurrentStage()

        try {
            val remoteCount = if (isFinalTier) (puzzleCount - 1).coerceAtLeast(1) else puzzleCount
            val response = repo.getChallenges(remoteCount, listOf("math", "vocabulary", "gk"), difficulty)
            sessionId = response["sessionId"] as? String ?: ""
            @Suppress("UNCHECKED_CAST")
            val remoteChallenges = response["challenges"] as? List<Map<String, Any>> ?: emptyList()
            challenges = if (isFinalTier) {
                remoteChallenges.take((puzzleCount - 1).coerceAtLeast(0)) + impossibleFinalChallenge()
            } else {
                remoteChallenges.take(puzzleCount)
            }
            if (challenges.isEmpty()) challenges = localChallengesForStage(progressiveStage, puzzleCount)
        } catch (_: Exception) {
            challenges = localChallengesForStage(progressiveStage, puzzleCount)
            sessionId = "local"
        }
        isLoading = false
    }

    fun effectivePassSeconds(): Long {
        val baseSeconds = rewardAccessMin * 60L
        val penalty = totalHintsUsed * HINT_PENALTY_SECONDS
        return (baseSeconds - penalty).coerceAtLeast(30)
    }

    fun updatePassDisplay() {
        val secs = effectivePassSeconds()
        val m = secs / 60
        val s = secs % 60
        passTimeDisplay = if (s > 0) "${m}m ${s}s" else "${m}m"
    }

    fun locallyValidateAnswers(): Map<String, Any> {
        val forceIncorrect = challenges.any { it["forceIncorrect"] as? Boolean == true }
        val correctById = challenges.associate { challenge ->
            (challenge["id"] as? String ?: "") to (challenge["answer"] as? String ?: "")
        }
        val score = answers.count { answer ->
            val challengeId = answer["challengeId"] as? String ?: ""
            val given = (answer["answer"] as? String ?: "").trim().lowercase()
            val expected = (correctById[challengeId] ?: "").trim().lowercase()
            expected.isNotEmpty() && given == expected
        }
        val total = challenges.size
        return mapOf(
            "allCorrect" to (!forceIncorrect && score == total),
            "score" to score,
            "total" to total,
            "hintPenaltyTotalSeconds" to (totalHintsUsed * HINT_PENALTY_SECONDS)
        )
    }

    LaunchedEffect(rewardAccessMin, totalHintsUsed) { updatePassDisplay() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Indigo400, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(16.dp))
            Text("Preparing challenges...", color = Slate400)
            return@Column
        }

        when (phase) {
            "challenge" -> {
                val appLabel = blockedApp.split(".").last().replaceFirstChar { it.uppercase() }

                Icon(Icons.Filled.School, null, tint = Indigo400, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text("Learn to Open $appLabel", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Series $challengeNumber: solve ${challenges.size} level ${PrefsManager.challengeDifficultyForStage(progressiveStage)} puzzles.", color = Slate400, fontSize = 13.sp)

                if (totalHintsUsed > 0) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Timer, null, tint = Amber400, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Access: $passTimeDisplay (-${totalHintsUsed * HINT_PENALTY_SECONDS}s from hints)",
                            color = Amber400,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / challenges.size.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = Indigo400
                )
                Text("${currentIndex + 1} of ${challenges.size}", color = Slate400, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))

                Spacer(Modifier.height(24.dp))

                if (currentIndex < challenges.size) {
                    val ch = challenges[currentIndex]
                    val question = ch["question"] as? String ?: ""
                    val inputType = ch["inputType"] as? String ?: "text"
                    val hintCount = (ch["hintCount"] as? Number)?.toInt() ?: MAX_HINTS
                    @Suppress("UNCHECKED_CAST")
                    val options = ch["options"] as? List<String>

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth()) {
                            Text(question, fontSize = 18.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(16.dp))

                            if (revealedHints.isNotEmpty()) {
                                revealedHints.forEachIndexed { idx, hint ->
                                    GlassSurface(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                        cornerRadius = 12.dp,
                                        innerPadding = 10.dp
                                    ) {
                                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.Lightbulb, null, tint = Amber400, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Hint ${idx + 1}: $hint", fontSize = 13.sp, color = Amber400)
                                        }
                                    }
                                }
                            }

                            if (currentHintIndex < hintCount.coerceAtMost(MAX_HINTS)) {
                                TextButton(
                                    onClick = {
                                        val chId = ch["id"] as? String ?: ""
                                        hintLoading = true
                                        scope.launch {
                                            try {
                                                @Suppress("UNCHECKED_CAST")
                                                val inlineHints = (ch["localHints"] as? List<String>)
                                                    ?: (ch["hints"] as? List<String>)
                                                if (inlineHints != null && currentHintIndex < inlineHints.size) {
                                                    revealedHints.add(inlineHints[currentHintIndex])
                                                    totalHintsUsed++
                                                    currentHintIndex++
                                                } else {
                                                    val result = repo.getHint(sessionId, chId, currentHintIndex)
                                                    val hint = result["hint"] as? String ?: "No hint available"
                                                    val alreadyRevealed = result["alreadyRevealed"] as? Boolean ?: false
                                                    revealedHints.add(hint)
                                                    if (!alreadyRevealed) totalHintsUsed++
                                                    currentHintIndex++
                                                }
                                            } catch (_: Exception) {
                                                revealedHints.add("Hint unavailable")
                                                currentHintIndex++
                                            }
                                            hintLoading = false
                                        }
                                    },
                                    enabled = !hintLoading
                                ) {
                                    if (hintLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Amber400)
                                    } else {
                                        Icon(Icons.Filled.Lightbulb, null, tint = Amber400, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    Text("Use Hint ${currentHintIndex + 1}/${hintCount.coerceAtMost(MAX_HINTS)} (-${HINT_PENALTY_SECONDS}s)", color = Amber400, fontSize = 13.sp)
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            if (options != null && options.isNotEmpty()) {
                                options.forEach { option ->
                                    OutlinedButton(
                                        onClick = { userAnswer = option },
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (userAnswer == option) Indigo400.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Text(option)
                                    }
                                }
                            } else {
                                OutlinedTextField(
                                    value = userAnswer,
                                    onValueChange = { userAnswer = it },
                                    label = { Text("Your answer") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = if (inputType == "number") KeyboardType.Number else KeyboardType.Text
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Indigo400, unfocusedBorderColor = Slate400)
                                )
                            }

                            Spacer(Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    val chId = ch["id"] as? String ?: ""
                                    answers.add(mapOf("challengeId" to chId, "answer" to userAnswer))
                                    userAnswer = ""
                                    revealedHints.clear()
                                    currentHintIndex = 0
                                    if (currentIndex + 1 < challenges.size) {
                                        currentIndex++
                                    } else {
                                        phase = "confirm"
                                    }
                                },
                                enabled = userAnswer.isNotBlank(),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                            ) {
                                Text("Submit", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            "confirm" -> {
                Icon(Icons.Filled.School, null, tint = Indigo400, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text("One more thing...", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Do you really need to use this app right now?\nYou could read a book or play outside instead.",
                    color = Slate400,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                if (totalHintsUsed > 0) {
                    Spacer(Modifier.height(12.dp))
                    GlassSurface(modifier = Modifier.fillMaxWidth(), cornerRadius = 12.dp, innerPadding = 12.dp) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Filled.Lightbulb, null, tint = Amber400, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("$totalHintsUsed hints used. Access: $passTimeDisplay", color = Amber400, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                prefs.clearSessionPass()
                                prefs.clearChallenge()
                                try {
                                    val childId = prefs.childId.first()
                                    val deviceId = prefs.getOrCreateDeviceId()
                                    repo.logActivity(listOf(mapOf(
                                        "childId" to childId,
                                        "deviceId" to deviceId,
                                        "type" to "confirm_rejected",
                                        "data" to mapOf("app" to blockedApp),
                                        "timestamp" to java.time.Instant.now().toString()
                                    )))
                                } catch (_: Exception) {
                                }
                                onTurnBack()
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Filled.Close, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Go Back")
                    }

                    Button(
                        onClick = {
                            phase = "validating"
                            scope.launch {
                                try {
                                    val childId = prefs.childId.first()
                                    val result = if (sessionId == "local") {
                                        locallyValidateAnswers()
                                    } else {
                                        repo.validateChallenges(sessionId, answers, childId)
                                    }
                                    val allCorrect = (result["allCorrect"] as? Boolean ?: false) &&
                                        challenges.none { it["forceIncorrect"] as? Boolean == true }
                                    val score = (result["score"] as? Number)?.toInt() ?: 0
                                    val total = (result["total"] as? Number)?.toInt() ?: 0
                                    val serverHintPenalty = (result["hintPenaltyTotalSeconds"] as? Number)?.toLong() ?: 0L

                                    val timeSpent = (System.currentTimeMillis() - challengeStartTime) / 1000L

                                    if (allCorrect) {
                                        val penaltySec = serverHintPenalty.takeIf { it > 0 } ?: (totalHintsUsed * HINT_PENALTY_SECONDS).toLong()
                                        val passMs = (rewardAccessMin * 60 * 1000L - penaltySec * 1000L).coerceAtLeast(30_000L)
                                        prefs.grantBlockedAppsAccessAfterSolve(passMs)
                                        prefs.startAppSession(blockedApp)
                                        if (totalHintsUsed == 0) {
                                            prefs.recordNoHintSolve()
                                        }
                                        prefs.recordChallengeResult(score, total, timeSpent, totalHintsUsed)
                                        try {
                                            val xp = prefs.childXp.first()
                                            val lvl = prefs.childLevel.first()
                                            val streak = prefs.streakDays.first()
                                            val solved = prefs.totalChallengesSolved.first()
                                            val correct = prefs.totalCorrect.first()
                                            val acc = if (solved > 0) (correct * 100 / solved) else 0
                                            val avatar = prefs.childAvatar.first()
                                            val name = prefs.childNameLocal.first()
                                            repo.submitScore(childId, mapOf(
                                                "level" to lvl,
                                                "totalXp" to xp,
                                                "streak" to streak,
                                                "totalSolved" to solved,
                                                "accuracy" to acc,
                                                "name" to name,
                                                "avatar" to avatar
                                            ))
                                        } catch (_: Exception) {
                                        }
                                        try {
                                            val deviceId = prefs.getOrCreateDeviceId()
                                            repo.logActivity(listOf(mapOf(
                                                "childId" to childId,
                                                "deviceId" to deviceId,
                                                "type" to "challenge_completed",
                                                "data" to mapOf("app" to blockedApp, "score" to score, "total" to total, "hintsUsed" to totalHintsUsed, "timeSeconds" to timeSpent),
                                                "timestamp" to java.time.Instant.now().toString()
                                            )))
                                        } catch (_: Exception) {
                                        }
                                        phase = "passed"
                                    } else {
                                        val appliedLockoutMin = prefs.applyChallengeFailure(blockedApp)
                                        prefs.recordChallengeResult(score, total, timeSpent, totalHintsUsed)
                                        try {
                                            val deviceId = prefs.getOrCreateDeviceId()
                                            repo.logActivity(listOf(mapOf(
                                                "childId" to childId,
                                                "deviceId" to deviceId,
                                                "type" to "lockout_triggered",
                                                "data" to mapOf("app" to blockedApp, "score" to score, "total" to total, "hintsUsed" to totalHintsUsed, "timeSeconds" to timeSpent),
                                                "timestamp" to java.time.Instant.now().toString()
                                            )))
                                        } catch (_: Exception) {
                                        }
                                        onLockout(blockedApp, appliedLockoutMin)
                                    }
                                } catch (_: Exception) {
                                    val appliedLockoutMin = prefs.applyChallengeFailure(blockedApp)
                                    resultMessage = "Challenge was not completed safely. Blocked apps are frozen for $appliedLockoutMin minutes."
                                    onLockout(blockedApp, appliedLockoutMin)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                    ) {
                        Text("Yes, Open")
                    }
                }
            }

            "validating" -> {
                CircularProgressIndicator(color = Indigo400, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(16.dp))
                Text("Checking answers...", color = Slate400)
            }

            "passed" -> {
                Text("\uD83C\uDF89", fontSize = 48.sp)
                Spacer(Modifier.height(8.dp))
                Icon(Icons.Filled.CheckCircle, null, tint = Emerald400, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(16.dp))
                Text("All Correct!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Emerald400)
                Text("You earned $passTimeDisplay for blocked apps!", color = Slate400, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Text("Challenges solved. XP earned.", color = Indigo400, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                if (totalHintsUsed == 0) {
                    Text("${PrefsManager.XP_NO_HINT_BONUS} XP no-hint bonus!", color = Amber400, fontSize = 13.sp)
                }
                if (totalHintsUsed > 0) {
                    Text("$totalHintsUsed hints used, -${totalHintsUsed * HINT_PENALTY_SECONDS}s penalty.", color = Amber400, fontSize = 12.sp)
                }
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onPass,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald400),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Continue to App", fontWeight = FontWeight.SemiBold)
                }
            }

            "failed" -> {
                Icon(Icons.Filled.Close, null, tint = Rose400, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(16.dp))
                Text("Not Quite", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Rose400)
                Text(resultMessage, color = Slate400, fontSize = 14.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text("Lockout timer activated.", color = Rose400, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                Text("You still earned some XP. Keep trying!", color = Indigo400, fontSize = 13.sp)
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onTurnBack,
                    colors = ButtonDefaults.buttonColors(containerColor = Rose400),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("OK", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
