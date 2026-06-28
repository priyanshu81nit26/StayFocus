package app.learngate.data

import android.content.Context
import android.os.SystemClock
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "learngate_prefs")

data class AppUsageSummary(
    val packageName: String,
    val secondsUsed: Long,
    val blockedAttempts: Int
)

@Singleton
class PrefsManager @Inject constructor(@ApplicationContext private val context: Context) {

    companion object {
        val KEY_PARENT_PIN_HASH = stringPreferencesKey("parent_pin_hash")
        val KEY_IS_SETUP_DONE = booleanPreferencesKey("is_setup_done")
        val KEY_BLOCKED_APPS = stringSetPreferencesKey("blocked_apps")
        val KEY_LOCKOUT_UNTIL = longPreferencesKey("lockout_until")
        val KEY_LOCKOUT_BOOT_REF = longPreferencesKey("lockout_boot_ref")
        val KEY_CHILD_ID = stringPreferencesKey("child_id")
        val KEY_SESSION_PASS_UNTIL = longPreferencesKey("session_pass_until")
        val KEY_SESSION_PASS_BOOT_REF = longPreferencesKey("session_pass_boot_ref")
        val KEY_SESSION_PASS_APP = stringPreferencesKey("session_pass_app")
        val KEY_PROGRESSIVE_STAGE = intPreferencesKey("progressive_stage")
        val KEY_CHALLENGE_IN_PROGRESS = booleanPreferencesKey("challenge_in_progress")
        val KEY_CHALLENGE_APP = stringPreferencesKey("challenge_app")
        val KEY_CHALLENGE_STARTED_AT = longPreferencesKey("challenge_started_at")
        val KEY_CHALLENGE_COUNT = stringPreferencesKey("challenge_count")
        val KEY_DIFFICULTY = stringPreferencesKey("difficulty")
        val KEY_PIN_ATTEMPTS = intPreferencesKey("pin_attempts")
        val KEY_PIN_LOCKED_UNTIL = longPreferencesKey("pin_locked_until")
        val KEY_MONITORING_ENABLED = booleanPreferencesKey("monitoring_enabled")
        val KEY_SESSION_PASS_DURATION_MIN = intPreferencesKey("session_pass_duration_min")
        val KEY_PROGRESSIVE_SESSION_PASS_MIN = intPreferencesKey("progressive_session_pass_min")
        val KEY_LOCKOUT_DURATION_MIN = intPreferencesKey("lockout_duration_min")
        private const val MAX_PIN_ATTEMPTS = 5
        private const val PIN_LOCKOUT_MS = 5 * 60 * 1000L
        const val ALL_BLOCKED_APPS_PASS = "*"
        const val DEFAULT_SESSION_PASS_MIN = 3
        const val MAX_PROGRESSIVE_SESSION_PASS_MIN = 10
        const val DEMO_LOCKOUT_MIN = 15
        const val DEFAULT_LOCKOUT_MIN = DEMO_LOCKOUT_MIN
        const val MAX_PROGRESSIVE_STAGE = 3
        const val BLOCKLIST_FREEZE_DAYS = 21L
        const val BLOCKLIST_FREEZE_MS = BLOCKLIST_FREEZE_DAYS * 24L * 60L * 60L * 1000L

        val KEY_DAILY_BUDGET_MIN = intPreferencesKey("daily_budget_min")
        val KEY_DAILY_BUDGET_ENABLED = booleanPreferencesKey("daily_budget_enabled")
        val KEY_DAILY_USAGE_DATE = stringPreferencesKey("daily_usage_date")
        val KEY_DAILY_USAGE_SECONDS = longPreferencesKey("daily_usage_seconds")
        val KEY_CURRENT_SESSION_START = longPreferencesKey("current_session_start")
        val KEY_CURRENT_SESSION_APP = stringPreferencesKey("current_session_app")
        val KEY_NUDGE_THRESHOLD_MIN = intPreferencesKey("nudge_threshold_min")
        val KEY_NUDGE_ENABLED = booleanPreferencesKey("nudge_enabled")
        val KEY_LAST_NUDGE_TIME = longPreferencesKey("last_nudge_time")
        val KEY_REWARD_POINTS = intPreferencesKey("reward_points")
        val KEY_TOTAL_POINTS_EARNED = intPreferencesKey("total_points_earned")
        val KEY_VOLUNTARY_BACKS = intPreferencesKey("voluntary_backs")
        val KEY_NO_HINT_SOLVES = intPreferencesKey("no_hint_solves")
        val KEY_WEEKLY_STREAK_BONUS_DATE = stringPreferencesKey("weekly_streak_bonus_date")
        val KEY_ACHIEVEMENTS = stringSetPreferencesKey("achievements")
        val KEY_BUDGET_WARNING_SHOWN = booleanPreferencesKey("budget_warning_shown")
        val KEY_PIN_SALT = stringPreferencesKey("pin_salt")
        val KEY_CHILD_XP = intPreferencesKey("child_xp")
        val KEY_CHILD_LEVEL = intPreferencesKey("child_level")
        val KEY_CHILD_AVATAR = stringPreferencesKey("child_avatar")
        val KEY_CHILD_PHOTO_URI = stringPreferencesKey("child_photo_uri")
        val KEY_CHILD_TITLE = stringPreferencesKey("child_title")
        val KEY_CHILD_ONBOARDED = booleanPreferencesKey("child_onboarded")
        val KEY_STREAK_DAYS = intPreferencesKey("streak_days")
        val KEY_LAST_CHALLENGE_DATE = stringPreferencesKey("last_challenge_date")
        val KEY_LONGEST_STREAK = intPreferencesKey("longest_streak")
        val KEY_TOTAL_CHALLENGES_SOLVED = intPreferencesKey("total_challenges_solved")
        val KEY_TOTAL_CORRECT = intPreferencesKey("total_correct")
        val KEY_SPEED_BONUS_COUNT = intPreferencesKey("speed_bonus_count")
        val KEY_PERFECT_SESSION_COUNT = intPreferencesKey("perfect_session_count")
        val KEY_COMBO_BEST = intPreferencesKey("combo_best")
        val KEY_SCREEN_TIME_SAVED_SEC = longPreferencesKey("screen_time_saved_sec")
        val KEY_TOTAL_BLOCKED_ATTEMPTS = intPreferencesKey("total_blocked_attempts")
        val KEY_CHILD_NAME = stringPreferencesKey("child_name")
        val KEY_CHILDREN_JSON = stringPreferencesKey("children_json")
        val KEY_ACTIVE_PROFILE_ROLE = stringPreferencesKey("active_profile_role")
        val KEY_ACTIVE_PROFILE_AGE = intPreferencesKey("active_profile_age")
        val KEY_ACCOUNT_TYPE = stringPreferencesKey("account_type")
        val KEY_DEVICE_ID = stringPreferencesKey("device_id")
        val KEY_AUTH_USER_ID = stringPreferencesKey("auth_user_id")
        val KEY_AUTH_EMAIL = stringPreferencesKey("auth_email")
        val KEY_ACCOUNT_SNAPSHOTS_JSON = stringPreferencesKey("account_snapshots_json")
        val KEY_DASHBOARD_LOCKOUT_NOTICE_APP = stringPreferencesKey("dashboard_lockout_notice_app")
        val KEY_DASHBOARD_LOCKOUT_NOTICE_MINUTES = intPreferencesKey("dashboard_lockout_notice_minutes")

        // REST (full build) auth tokens. Unused by the Firebase build.
        val KEY_API_ACCESS_TOKEN = stringPreferencesKey("api_access_token")
        val KEY_API_REFRESH_TOKEN = stringPreferencesKey("api_refresh_token")
        val KEY_API_USER_ID = stringPreferencesKey("api_user_id")

        const val DEFAULT_DAILY_BUDGET_MIN = 60
        const val DEFAULT_NUDGE_THRESHOLD_MIN = 20
        const val POINTS_VOLUNTARY_BACK = 50
        const val POINTS_NO_HINT_SOLVE = 30
        const val POINTS_WEEKLY_STREAK = 100
        const val POINTS_PER_BONUS_MINUTE = 20
        const val XP_PER_CORRECT = 10
        const val XP_SPEED_BONUS = 5
        const val XP_NO_HINT_BONUS = 15
        const val XP_PERFECT_SESSION = 50
        const val XP_STREAK_DAILY = 20

        fun xpForLevel(level: Int): Int = 100 + (level - 1) * 50

        fun levelTitle(level: Int): String = when {
            level >= 50 -> "\uD83D\uDC51 Grandmaster"
            level >= 40 -> "\uD83C\uDF1F Legend"
            level >= 30 -> "\u26A1 Master"
            level >= 20 -> "\uD83D\uDD25 Expert"
            level >= 15 -> "\uD83D\uDCAA Champion"
            level >= 10 -> "\u2B50 Rising Star"
            level >= 5 -> "\uD83C\uDF31 Learner"
            else -> "\uD83C\uDF1F Beginner"
        }

        fun normalizedProgressiveStage(stage: Int): Int = stage.coerceIn(0, MAX_PROGRESSIVE_STAGE)

        fun normalizedChallengeTier(stage: Int): Int = stage.coerceIn(0, PuzzleRules.MAX_TIER)

        fun accessMinutesForStage(stage: Int): Int = when (normalizedProgressiveStage(stage)) {
            0 -> PuzzleRules.DEFAULT_TIER1_MIN
            1 -> PuzzleRules.DEFAULT_TIER2_MIN
            else -> PuzzleRules.DEFAULT_TIER3_MIN
        }

        fun nextProgressiveStage(stage: Int): Int =
            (normalizedProgressiveStage(stage) + 1).coerceAtMost(MAX_PROGRESSIVE_STAGE)

        fun rewardAccessMinutesAfterChallenge(stage: Int): Int =
            accessMinutesForStage(normalizedChallengeTier(stage))

        fun lockoutMinutesForStage(stage: Int): Int = when (normalizedChallengeTier(stage)) {
            0 -> PuzzleRules.DEFAULT_TIER1_LOCKOUT_MIN
            1 -> PuzzleRules.DEFAULT_TIER2_LOCKOUT_MIN
            else -> PuzzleRules.DEFAULT_TIER3_LOCKOUT_MIN
        }

        fun challengeDifficultyForStage(stage: Int): Int = when (normalizedChallengeTier(stage)) {
            0 -> 3
            1 -> 5
            else -> 8
        }

        fun challengeNumberForStage(stage: Int): Int =
            normalizedChallengeTier(stage) + 1

        fun nextProgressivePassMin(current: Int): Int = when {
            current < 5 -> 5
            current < 10 -> 10
            else -> 10
        }

        fun challengeDifficultyForPass(minutes: Int): Int = when {
            minutes <= 3 -> 3
            minutes <= 5 -> 5
            else -> 8
        }

        val AVATARS = listOf(
            "\uD83E\uDDD1\u200D\uD83D\uDCBB",
            "\uD83E\uDD88",
            "\uD83E\uDDD9",
            "\uD83E\uDD16",
            "\uD83D\uDE80",
            "\uD83C\uDFA8",
            "\uD83E\uDDEC",
            "\uD83D\uDC09"
        )

        val ACHIEVEMENT_DEFS = mapOf(
            "first_solve" to "\uD83C\uDF1F First Solve",
            "streak_3" to "\uD83D\uDD25 3-Day Streak",
            "streak_7" to "\u26A1 Week Warrior",
            "streak_30" to "\uD83D\uDC51 Monthly Master",
            "no_hint_5" to "\uD83E\uDDE0 Brain Power x5",
            "no_hint_20" to "\uD83D\uDCAF Hint-Free Hero",
            "perfect_10" to "\u2728 10 Perfect Sessions",
            "level_5" to "\uD83C\uDF31 Level 5",
            "level_10" to "\u2B50 Level 10",
            "level_20" to "\uD83D\uDD25 Level 20",
            "voluntary_5" to "\uD83E\uDDD8 5 Breaks Taken",
            "speed_demon_10" to "\u23F1\uFE0F Speed Demon x10",
            "challenges_100" to "\uD83C\uDFC6 100 Challenges",
            "challenges_500" to "\uD83D\uDE80 500 Challenges"
        )

        fun hashPin(pin: String, salt: String = ""): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val salted = "$salt:$pin"
            val bytes = digest.digest(salted.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }

        fun generateSalt(): String {
            val bytes = ByteArray(16)
            SecureRandom().nextBytes(bytes)
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }

    val isSetupDone: Flow<Boolean> = context.dataStore.data.map { it[KEY_IS_SETUP_DONE] ?: false }
    val accountType: Flow<AccountType> = context.dataStore.data.map {
        AccountType.fromStorage(it[KEY_ACCOUNT_TYPE])
    }
    val authUserId: Flow<String> = context.dataStore.data.map { it[KEY_AUTH_USER_ID] ?: "" }
    val authEmail: Flow<String> = context.dataStore.data.map { it[KEY_AUTH_EMAIL] ?: "" }
    val parentPinHash: Flow<String> = context.dataStore.data.map { it[KEY_PARENT_PIN_HASH] ?: "" }
    val blockedApps: Flow<Set<String>> = context.dataStore.data.map { it[KEY_BLOCKED_APPS] ?: emptySet() }
    val childId: Flow<String> = context.dataStore.data.map { it[KEY_CHILD_ID] ?: "" }
    val sessionPassApp: Flow<String> = context.dataStore.data.map { it[KEY_SESSION_PASS_APP] ?: "" }

    val lockoutUntil: Flow<Long> = context.dataStore.data.map {
        val wallTime = it[KEY_LOCKOUT_UNTIL] ?: 0L
        if (wallTime > System.currentTimeMillis()) wallTime else 0L
    }

    val sessionPassUntil: Flow<Long> = context.dataStore.data.map {
        val wallTime = it[KEY_SESSION_PASS_UNTIL] ?: 0L
        if (wallTime > System.currentTimeMillis()) wallTime else 0L
    }

    suspend fun setSetupDone(done: Boolean) {
        context.dataStore.edit { it[KEY_IS_SETUP_DONE] = done }
    }

    suspend fun setAccountType(type: AccountType) {
        context.dataStore.edit { it[KEY_ACCOUNT_TYPE] = type.storageValue }
    }

    suspend fun getOrCreateDeviceId(): String {
        val stored = context.dataStore.data.first()[KEY_DEVICE_ID].orEmpty()
        if (stored.isNotBlank()) return stored
        val generated = "device_" + UUID.randomUUID().toString().replace("-", "").take(16)
        context.dataStore.edit { it[KEY_DEVICE_ID] = generated }
        return generated
    }

    suspend fun setParentPin(pin: String) {
        val salt = generateSalt()
        context.dataStore.edit {
            it[KEY_PIN_SALT] = salt
            it[KEY_PARENT_PIN_HASH] = hashPin(pin, salt)
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = context.dataStore.data.first()
        val lockedUntil = prefs[KEY_PIN_LOCKED_UNTIL] ?: 0L
        if (lockedUntil > System.currentTimeMillis()) return false

        val storedHash = prefs[KEY_PARENT_PIN_HASH] ?: ""
        val salt = prefs[KEY_PIN_SALT] ?: ""
        val matches = hashPin(pin, salt) == storedHash

        context.dataStore.edit {
            if (matches) {
                it[KEY_PIN_ATTEMPTS] = 0
            } else {
                val attempts = (it[KEY_PIN_ATTEMPTS] ?: 0) + 1
                it[KEY_PIN_ATTEMPTS] = attempts
                if (attempts >= MAX_PIN_ATTEMPTS) {
                    it[KEY_PIN_LOCKED_UNTIL] = System.currentTimeMillis() + PIN_LOCKOUT_MS
                    it[KEY_PIN_ATTEMPTS] = 0
                }
            }
        }
        return matches
    }

    val pinAttempts: Flow<Int> = context.dataStore.data.map { it[KEY_PIN_ATTEMPTS] ?: 0 }
    val pinLockedUntil: Flow<Long> = context.dataStore.data.map { it[KEY_PIN_LOCKED_UNTIL] ?: 0L }
    val monitoringEnabled: Flow<Boolean> = context.dataStore.data.map { it[KEY_MONITORING_ENABLED] ?: true }
    val sessionPassDurationMin: Flow<Int> = context.dataStore.data.map {
        it[KEY_SESSION_PASS_DURATION_MIN] ?: PuzzleRules.DEFAULT_TIER1_MIN
    }
    val progressiveStage: Flow<Int> = context.dataStore.data.map {
        normalizedProgressiveStage(it[KEY_PROGRESSIVE_STAGE] ?: 0)
    }
    val progressiveSessionPassMin: Flow<Int> = context.dataStore.data.map {
        it[KEY_PROGRESSIVE_SESSION_PASS_MIN] ?: accessMinutesForStage(it[KEY_PROGRESSIVE_STAGE] ?: 0)
    }
    val lockoutDurationMin: Flow<Int> = context.dataStore.data.map {
        val stage = normalizedChallengeTier(it[KEY_PROGRESSIVE_STAGE] ?: 0)
        val children = parseChildrenJson(it[KEY_CHILDREN_JSON] ?: "[]")
        val active = children.findChild(it[KEY_CHILD_ID].orEmpty())
        val rules = PuzzleRules.fromJson(active?.optJSONObject("puzzleRules"))
        rules.lockoutMinutesForTier(stage)
    }
    val dashboardLockoutNoticeApp: Flow<String> = context.dataStore.data.map { it[KEY_DASHBOARD_LOCKOUT_NOTICE_APP] ?: "" }
    val dashboardLockoutNoticeMinutes: Flow<Int> = context.dataStore.data.map { it[KEY_DASHBOARD_LOCKOUT_NOTICE_MINUTES] ?: 0 }
    val challengeInProgress: Flow<Boolean> = context.dataStore.data.map { it[KEY_CHALLENGE_IN_PROGRESS] ?: false }
    val challengeApp: Flow<String> = context.dataStore.data.map { it[KEY_CHALLENGE_APP] ?: "" }
    val activePuzzleRules: Flow<PuzzleRules> = context.dataStore.data.map {
        val children = parseChildrenJson(it[KEY_CHILDREN_JSON] ?: "[]")
        val active = children.findChild(it[KEY_CHILD_ID].orEmpty())
        PuzzleRules.fromJson(active?.optJSONObject("puzzleRules"))
    }
    val blockedAppFreezeUntil: Flow<Map<String, Long>> = context.dataStore.data.map {
        val children = parseChildrenJson(it[KEY_CHILDREN_JSON] ?: "[]")
        val active = children.findChild(it[KEY_CHILD_ID].orEmpty())
        active?.readLongMap("blockedAppFrozenUntil") ?: emptyMap()
    }

    suspend fun setMonitoringEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_MONITORING_ENABLED] = enabled }
    }

    suspend fun setSessionPassDurationMin(minutes: Int) {
        context.dataStore.edit {
            val safeMinutes = minutes.coerceIn(1, 240)
            it[KEY_SESSION_PASS_DURATION_MIN] = safeMinutes
            it[KEY_PROGRESSIVE_SESSION_PASS_MIN] = safeMinutes
        }
    }

    suspend fun setLockoutDurationMin(minutes: Int) {
        context.dataStore.edit { it[KEY_LOCKOUT_DURATION_MIN] = minutes.coerceIn(1, 240) }
    }

    suspend fun advanceProgressiveSessionPassMin() {
        val data = context.dataStore.data.first()
        val current = normalizedProgressiveStage(data[KEY_PROGRESSIVE_STAGE] ?: 0)
        context.dataStore.edit {
            val next = nextProgressiveStage(current)
            it[KEY_PROGRESSIVE_STAGE] = next
            it[KEY_PROGRESSIVE_SESSION_PASS_MIN] = accessMinutesForStage(next)
        }
    }

    suspend fun resetProgressiveSessionPassMin() {
        context.dataStore.edit {
            it[KEY_PROGRESSIVE_STAGE] = 0
            it[KEY_PROGRESSIVE_SESSION_PASS_MIN] = accessMinutesForStage(0)
            it[KEY_SESSION_PASS_DURATION_MIN] = accessMinutesForStage(0)
        }
    }

    suspend fun setBlockedApps(apps: Set<String>): Set<String> {
        val activeId = context.dataStore.data.first()[KEY_CHILD_ID].orEmpty()
        if (activeId.isNotBlank()) {
            return setProfileBlockedApps(activeId, apps)
        }
        context.dataStore.edit { it[KEY_BLOCKED_APPS] = apps }
        return apps
    }

    suspend fun getActivePuzzleRules(): PuzzleRules {
        val data = context.dataStore.data.first()
        val activeId = data[KEY_CHILD_ID].orEmpty()
        val children = parseChildrenJson(data[KEY_CHILDREN_JSON] ?: "[]")
        val active = children.findChild(activeId)
        return PuzzleRules.fromJson(active?.optJSONObject("puzzleRules"))
    }

    suspend fun currentChallengeTier(): Int {
        val data = context.dataStore.data.first()
        return normalizedChallengeTier(data[KEY_PROGRESSIVE_STAGE] ?: 0)
    }

    suspend fun challengePuzzleCountForCurrentStage(): Int {
        val tier = currentChallengeTier()
        return getActivePuzzleRules().puzzlesForTier(tier).coerceIn(1, 10)
    }

    suspend fun challengeRewardMinutesForCurrentStage(): Int {
        val tier = currentChallengeTier()
        return getActivePuzzleRules().minutesForTier(tier).coerceIn(1, 240)
    }

    suspend fun challengeLockoutMinutesForCurrentStage(): Int {
        val tier = currentChallengeTier()
        return getActivePuzzleRules().lockoutMinutesForTier(tier).coerceIn(1, 240)
    }

    suspend fun challengeDifficultyForCurrentStage(): Int =
        challengeDifficultyForStage(currentChallengeTier())

    suspend fun challengeNumberForCurrentStage(): Int =
        challengeNumberForStage(currentChallengeTier())

    suspend fun isProgressiveCycleComplete(): Boolean {
        val stage = context.dataStore.data.first()[KEY_PROGRESSIVE_STAGE] ?: 0
        return normalizedProgressiveStage(stage) > PuzzleRules.MAX_TIER
    }

    suspend fun applyTierCompletionCooldown(appPackage: String): Int {
        val minutes = getActivePuzzleRules().cooldownMin.coerceIn(1, 24 * 60)
        context.dataStore.edit {
            it[KEY_SESSION_PASS_APP] = ""
            it[KEY_SESSION_PASS_UNTIL] = 0L
            it[KEY_SESSION_PASS_BOOT_REF] = 0L
            it[KEY_PROGRESSIVE_STAGE] = 0
            it[KEY_PROGRESSIVE_SESSION_PASS_MIN] = accessMinutesForStage(0)
            it[KEY_SESSION_PASS_DURATION_MIN] = accessMinutesForStage(0)
            it[KEY_LOCKOUT_UNTIL] = System.currentTimeMillis() + minutes * 60 * 1000L
            it[KEY_LOCKOUT_BOOT_REF] = SystemClock.elapsedRealtime()
            it.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_APP)
            it.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_MINUTES)
            it[KEY_CHALLENGE_IN_PROGRESS] = false
            it[KEY_CHALLENGE_APP] = ""
            it[KEY_CHALLENGE_STARTED_AT] = 0L
        }
        saveActiveRestrictionState()
        addScreenTimeSaved(minutes * 60L)
        recordBlockedAttempt(appPackage)
        return minutes
    }

    suspend fun setLockoutUntil(timestamp: Long) {
        context.dataStore.edit {
            it[KEY_LOCKOUT_UNTIL] = timestamp
            it[KEY_LOCKOUT_BOOT_REF] = SystemClock.elapsedRealtime()
        }
        saveActiveRestrictionState()
    }

    suspend fun setDashboardLockoutNotice(appPackage: String, minutes: Int) {
        context.dataStore.edit {
            it[KEY_DASHBOARD_LOCKOUT_NOTICE_APP] = appPackage
            it[KEY_DASHBOARD_LOCKOUT_NOTICE_MINUTES] = minutes
        }
    }

    suspend fun clearDashboardLockoutNotice() {
        context.dataStore.edit {
            it.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_APP)
            it.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_MINUTES)
        }
    }

    suspend fun setChildId(id: String) {
        context.dataStore.edit { it[KEY_CHILD_ID] = id }
    }

    suspend fun setSessionPass(app: String, until: Long) {
        context.dataStore.edit {
            it[KEY_SESSION_PASS_APP] = app
            it[KEY_SESSION_PASS_UNTIL] = until
            it[KEY_SESSION_PASS_BOOT_REF] = SystemClock.elapsedRealtime()
        }
        saveActiveRestrictionState()
    }

    suspend fun clearSessionPass() {
        context.dataStore.edit {
            it[KEY_SESSION_PASS_APP] = ""
            it[KEY_SESSION_PASS_UNTIL] = 0L
            it[KEY_SESSION_PASS_BOOT_REF] = 0L
        }
        saveActiveRestrictionState()
    }

    suspend fun grantBlockedAppsAccess(minutes: Int, baseTime: Long = System.currentTimeMillis()) {
        context.dataStore.edit {
            it[KEY_SESSION_PASS_APP] = ALL_BLOCKED_APPS_PASS
            it[KEY_SESSION_PASS_UNTIL] = baseTime + minutes * 60 * 1000L
            it[KEY_SESSION_PASS_BOOT_REF] = SystemClock.elapsedRealtime()
            it[KEY_SESSION_PASS_DURATION_MIN] = minutes.coerceAtLeast(1)
        }
        saveActiveRestrictionState()
    }

    suspend fun grantInitialBlockedAppsAccess(baseTime: Long = System.currentTimeMillis()): Int {
        val minutes = getActivePuzzleRules().minutesForTier(0).coerceIn(1, 240)
        grantBlockedAppsAccess(minutes, baseTime)
        return minutes
    }

    suspend fun grantNextBlockedAppsAccessAfterSolve(baseTime: Long = System.currentTimeMillis()): Int {
        val currentStage = context.dataStore.data.first()[KEY_PROGRESSIVE_STAGE] ?: 0
        val tier = normalizedChallengeTier(currentStage)
        val minutes = getActivePuzzleRules().minutesForTier(tier).coerceIn(1, 240)
        context.dataStore.edit {
            it[KEY_PROGRESSIVE_STAGE] = nextProgressiveStage(currentStage)
            it[KEY_PROGRESSIVE_SESSION_PASS_MIN] = minutes
            it[KEY_SESSION_PASS_DURATION_MIN] = minutes
            it[KEY_SESSION_PASS_APP] = ALL_BLOCKED_APPS_PASS
            it[KEY_SESSION_PASS_UNTIL] = baseTime + minutes * 60 * 1000L
            it[KEY_SESSION_PASS_BOOT_REF] = SystemClock.elapsedRealtime()
            it[KEY_CHALLENGE_IN_PROGRESS] = false
            it[KEY_CHALLENGE_APP] = ""
            it[KEY_CHALLENGE_STARTED_AT] = 0L
        }
        saveActiveRestrictionState()
        return minutes
    }

    suspend fun grantBlockedAppsAccessAfterSolve(
        passMillis: Long,
        baseTime: Long = System.currentTimeMillis()
    ): Int {
        val currentStage = context.dataStore.data.first()[KEY_PROGRESSIVE_STAGE] ?: 0
        val minutesDisplay = ((passMillis + 59_999L) / 60_000L).toInt().coerceAtLeast(1)
        context.dataStore.edit {
            it[KEY_PROGRESSIVE_STAGE] = nextProgressiveStage(currentStage)
            it[KEY_PROGRESSIVE_SESSION_PASS_MIN] = minutesDisplay
            it[KEY_SESSION_PASS_DURATION_MIN] = minutesDisplay
            it[KEY_SESSION_PASS_APP] = ALL_BLOCKED_APPS_PASS
            it[KEY_SESSION_PASS_UNTIL] = baseTime + passMillis.coerceAtLeast(30_000L)
            it[KEY_SESSION_PASS_BOOT_REF] = SystemClock.elapsedRealtime()
            it[KEY_CHALLENGE_IN_PROGRESS] = false
            it[KEY_CHALLENGE_APP] = ""
            it[KEY_CHALLENGE_STARTED_AT] = 0L
        }
        saveActiveRestrictionState()
        return minutesDisplay
    }

    suspend fun startChallenge(appPackage: String) {
        context.dataStore.edit {
            it[KEY_CHALLENGE_IN_PROGRESS] = true
            it[KEY_CHALLENGE_APP] = appPackage
            it[KEY_CHALLENGE_STARTED_AT] = System.currentTimeMillis()
        }
        saveActiveRestrictionState()
    }

    suspend fun clearChallenge() {
        context.dataStore.edit {
            it[KEY_CHALLENGE_IN_PROGRESS] = false
            it[KEY_CHALLENGE_APP] = ""
            it[KEY_CHALLENGE_STARTED_AT] = 0L
        }
        saveActiveRestrictionState()
    }

    suspend fun applyChallengeFailure(appPackage: String): Int {
        val minutes = challengeLockoutMinutesForCurrentStage()
        context.dataStore.edit {
            it[KEY_SESSION_PASS_APP] = ""
            it[KEY_SESSION_PASS_UNTIL] = 0L
            it[KEY_SESSION_PASS_BOOT_REF] = 0L
            it[KEY_PROGRESSIVE_STAGE] = 0
            it[KEY_PROGRESSIVE_SESSION_PASS_MIN] = accessMinutesForStage(0)
            it[KEY_SESSION_PASS_DURATION_MIN] = accessMinutesForStage(0)
            it[KEY_LOCKOUT_UNTIL] = System.currentTimeMillis() + minutes * 60 * 1000L
            it[KEY_LOCKOUT_BOOT_REF] = SystemClock.elapsedRealtime()
            it.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_APP)
            it.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_MINUTES)
            it[KEY_CHALLENGE_IN_PROGRESS] = false
            it[KEY_CHALLENGE_APP] = ""
            it[KEY_CHALLENGE_STARTED_AT] = 0L
        }
        saveActiveRestrictionState()
        addScreenTimeSaved(minutes * 60L)
        recordBlockedAttempt(appPackage)
        return minutes
    }

    suspend fun resetActiveRestrictionsForChildSwitch() {
        context.dataStore.edit {
            it[KEY_SESSION_PASS_APP] = ""
            it[KEY_SESSION_PASS_UNTIL] = 0L
            it[KEY_SESSION_PASS_BOOT_REF] = 0L
            it[KEY_LOCKOUT_UNTIL] = 0L
            it[KEY_LOCKOUT_BOOT_REF] = 0L
            it[KEY_PROGRESSIVE_STAGE] = 0
            it[KEY_PROGRESSIVE_SESSION_PASS_MIN] = accessMinutesForStage(0)
            it[KEY_SESSION_PASS_DURATION_MIN] = accessMinutesForStage(0)
            it[KEY_CHALLENGE_IN_PROGRESS] = false
            it[KEY_CHALLENGE_APP] = ""
            it[KEY_CHALLENGE_STARTED_AT] = 0L
            it.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_APP)
            it.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_MINUTES)
            it[KEY_CURRENT_SESSION_START] = 0L
            it[KEY_CURRENT_SESSION_APP] = ""
        }
        saveActiveRestrictionState()
    }

    val dailyBudgetEnabled: Flow<Boolean> = context.dataStore.data.map { it[KEY_DAILY_BUDGET_ENABLED] ?: false }
    val dailyBudgetMin: Flow<Int> = context.dataStore.data.map { it[KEY_DAILY_BUDGET_MIN] ?: DEFAULT_DAILY_BUDGET_MIN }
    val dailyUsageSeconds: Flow<Long> = context.dataStore.data.map { it[KEY_DAILY_USAGE_SECONDS] ?: 0L }
    val dailyUsageDate: Flow<String> = context.dataStore.data.map { it[KEY_DAILY_USAGE_DATE] ?: "" }
    val currentSessionStart: Flow<Long> = context.dataStore.data.map { it[KEY_CURRENT_SESSION_START] ?: 0L }
    val currentSessionApp: Flow<String> = context.dataStore.data.map { it[KEY_CURRENT_SESSION_APP] ?: "" }
    val nudgeEnabled: Flow<Boolean> = context.dataStore.data.map { it[KEY_NUDGE_ENABLED] ?: true }
    val nudgeThresholdMin: Flow<Int> = context.dataStore.data.map { it[KEY_NUDGE_THRESHOLD_MIN] ?: DEFAULT_NUDGE_THRESHOLD_MIN }
    val lastNudgeTime: Flow<Long> = context.dataStore.data.map { it[KEY_LAST_NUDGE_TIME] ?: 0L }
    val rewardPoints: Flow<Int> = context.dataStore.data.map { it[KEY_REWARD_POINTS] ?: 0 }
    val totalPointsEarned: Flow<Int> = context.dataStore.data.map { it[KEY_TOTAL_POINTS_EARNED] ?: 0 }
    val voluntaryBacks: Flow<Int> = context.dataStore.data.map { it[KEY_VOLUNTARY_BACKS] ?: 0 }
    val noHintSolves: Flow<Int> = context.dataStore.data.map { it[KEY_NO_HINT_SOLVES] ?: 0 }
    val achievements: Flow<Set<String>> = context.dataStore.data.map { it[KEY_ACHIEVEMENTS] ?: emptySet() }
    val budgetWarningShown: Flow<Boolean> = context.dataStore.data.map { it[KEY_BUDGET_WARNING_SHOWN] ?: false }

    suspend fun setDailyBudgetEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DAILY_BUDGET_ENABLED] = enabled }
        updateActiveChildRecord { child ->
            child.put("dailyBudgetEnabled", enabled)
        }
    }

    suspend fun setDailyBudgetMin(minutes: Int) {
        val safeMinutes = minutes.coerceIn(10, 480)
        context.dataStore.edit { it[KEY_DAILY_BUDGET_MIN] = safeMinutes }
        updateActiveChildRecord { child ->
            child.put("dailyBudgetMin", safeMinutes)
        }
    }

    suspend fun addDailyUsage(seconds: Long) {
        val today = java.time.LocalDate.now().toString()
        context.dataStore.edit {
            val storedDate = it[KEY_DAILY_USAGE_DATE] ?: ""
            if (storedDate != today) {
                it[KEY_DAILY_USAGE_DATE] = today
                it[KEY_DAILY_USAGE_SECONDS] = seconds
                it[KEY_BUDGET_WARNING_SHOWN] = false
            } else {
                it[KEY_DAILY_USAGE_SECONDS] = (it[KEY_DAILY_USAGE_SECONDS] ?: 0L) + seconds
            }
        }
    }

    suspend fun getDailyRemainingSeconds(): Long {
        val today = java.time.LocalDate.now().toString()
        val data = context.dataStore.data.first()
        val storedDate = data[KEY_DAILY_USAGE_DATE] ?: ""
        if (storedDate != today) return (data[KEY_DAILY_BUDGET_MIN] ?: DEFAULT_DAILY_BUDGET_MIN) * 60L
        val budgetSec = (data[KEY_DAILY_BUDGET_MIN] ?: DEFAULT_DAILY_BUDGET_MIN) * 60L
        val usedSec = data[KEY_DAILY_USAGE_SECONDS] ?: 0L
        return (budgetSec - usedSec).coerceAtLeast(0)
    }

    suspend fun startAppSession(app: String) {
        context.dataStore.edit {
            it[KEY_CURRENT_SESSION_START] = System.currentTimeMillis()
            it[KEY_CURRENT_SESSION_APP] = app
        }
    }

    suspend fun endAppSession(): Long {
        val data = context.dataStore.data.first()
        val start = data[KEY_CURRENT_SESSION_START] ?: 0L
        if (start == 0L) return 0L
        val app = data[KEY_CURRENT_SESSION_APP].orEmpty()
        val elapsed = ((System.currentTimeMillis() - start) / 1000L).coerceAtLeast(0)
        context.dataStore.edit {
            it[KEY_CURRENT_SESSION_START] = 0L
            it[KEY_CURRENT_SESSION_APP] = ""
        }
        addDailyUsage(elapsed)
        if (app.isNotBlank() && elapsed > 0L) {
            addProfileAppUsage(app, elapsed)
        }
        return elapsed
    }

    suspend fun setLastNudgeTime(time: Long) {
        context.dataStore.edit { it[KEY_LAST_NUDGE_TIME] = time }
    }

    suspend fun setNudgeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NUDGE_ENABLED] = enabled }
        updateActiveChildRecord { child ->
            child.put("nudgeEnabled", enabled)
        }
    }

    suspend fun setNudgeThresholdMin(minutes: Int) {
        val safeMinutes = minutes.coerceIn(5, 120)
        context.dataStore.edit { it[KEY_NUDGE_THRESHOLD_MIN] = safeMinutes }
        updateActiveChildRecord { child ->
            child.put("nudgeThresholdMin", safeMinutes)
        }
    }

    suspend fun addRewardPoints(points: Int) {
        context.dataStore.edit {
            it[KEY_REWARD_POINTS] = (it[KEY_REWARD_POINTS] ?: 0) + points
            it[KEY_TOTAL_POINTS_EARNED] = (it[KEY_TOTAL_POINTS_EARNED] ?: 0) + points
        }
    }

    suspend fun spendRewardPoints(points: Int): Boolean {
        val current = context.dataStore.data.first()[KEY_REWARD_POINTS] ?: 0
        if (current < points) return false
        context.dataStore.edit { it[KEY_REWARD_POINTS] = current - points }
        return true
    }

    suspend fun recordVoluntaryBack() {
        context.dataStore.edit {
            it[KEY_VOLUNTARY_BACKS] = (it[KEY_VOLUNTARY_BACKS] ?: 0) + 1
        }
        addRewardPoints(POINTS_VOLUNTARY_BACK)
    }

    suspend fun recordNoHintSolve() {
        context.dataStore.edit {
            it[KEY_NO_HINT_SOLVES] = (it[KEY_NO_HINT_SOLVES] ?: 0) + 1
        }
        addRewardPoints(POINTS_NO_HINT_SOLVE)
    }

    suspend fun checkWeeklyStreakBonus(streakDays: Int) {
        if (streakDays < 7) return
        val today = java.time.LocalDate.now().toString()
        val lastBonus = context.dataStore.data.first()[KEY_WEEKLY_STREAK_BONUS_DATE] ?: ""
        if (lastBonus == today) return
        context.dataStore.edit { it[KEY_WEEKLY_STREAK_BONUS_DATE] = today }
        addRewardPoints(POINTS_WEEKLY_STREAK)
    }

    suspend fun addAchievement(id: String) {
        context.dataStore.edit {
            val current = it[KEY_ACHIEVEMENTS] ?: emptySet()
            it[KEY_ACHIEVEMENTS] = current + id
        }
    }

    suspend fun setBudgetWarningShown(shown: Boolean) {
        context.dataStore.edit { it[KEY_BUDGET_WARNING_SHOWN] = shown }
    }

    val childXp: Flow<Int> = context.dataStore.data.map { it[KEY_CHILD_XP] ?: 0 }
    val childLevel: Flow<Int> = context.dataStore.data.map { it[KEY_CHILD_LEVEL] ?: 1 }
    val childAvatar: Flow<String> = context.dataStore.data.map { it[KEY_CHILD_AVATAR] ?: AVATARS[0] }
    val childPhotoUri: Flow<String> = context.dataStore.data.map { it[KEY_CHILD_PHOTO_URI] ?: "" }
    val childTitle: Flow<String> = context.dataStore.data.map { it[KEY_CHILD_TITLE] ?: levelTitle(1) }
    val childOnboarded: Flow<Boolean> = context.dataStore.data.map { it[KEY_CHILD_ONBOARDED] ?: false }
    val streakDays: Flow<Int> = context.dataStore.data.map { it[KEY_STREAK_DAYS] ?: 0 }
    val longestStreak: Flow<Int> = context.dataStore.data.map { it[KEY_LONGEST_STREAK] ?: 0 }
    val totalChallengesSolved: Flow<Int> = context.dataStore.data.map { it[KEY_TOTAL_CHALLENGES_SOLVED] ?: 0 }
    val totalCorrect: Flow<Int> = context.dataStore.data.map { it[KEY_TOTAL_CORRECT] ?: 0 }
    val comboBest: Flow<Int> = context.dataStore.data.map { it[KEY_COMBO_BEST] ?: 0 }
    val screenTimeSavedSec: Flow<Long> = context.dataStore.data.map { it[KEY_SCREEN_TIME_SAVED_SEC] ?: 0L }
    val totalBlockedAttempts: Flow<Int> = context.dataStore.data.map { it[KEY_TOTAL_BLOCKED_ATTEMPTS] ?: 0 }
    val childNameLocal: Flow<String> = context.dataStore.data.map { it[KEY_CHILD_NAME] ?: "" }
    val perfectSessionCount: Flow<Int> = context.dataStore.data.map { it[KEY_PERFECT_SESSION_COUNT] ?: 0 }
    val speedBonusCount: Flow<Int> = context.dataStore.data.map { it[KEY_SPEED_BONUS_COUNT] ?: 0 }

    suspend fun setChildOnboarded(done: Boolean) {
        context.dataStore.edit { it[KEY_CHILD_ONBOARDED] = done }
    }

    suspend fun setChildAvatar(avatar: String) {
        context.dataStore.edit { it[KEY_CHILD_AVATAR] = avatar }
        updateActiveChildRecord { child ->
            child.put("avatar", avatar)
        }
    }

    suspend fun setChildPhotoUri(uri: String) {
        context.dataStore.edit { it[KEY_CHILD_PHOTO_URI] = uri }
        updateActiveChildRecord { child ->
            child.put("photoUri", uri)
        }
    }

    suspend fun setChildNameLocal(name: String) {
        context.dataStore.edit { it[KEY_CHILD_NAME] = name }
        updateActiveChildRecord { child ->
            child.put("name", name)
        }
    }

    suspend fun updateActiveChildProfile(name: String, photoUri: String) {
        val safeName = name.trim().ifBlank { "Child" }
        context.dataStore.edit {
            it[KEY_CHILD_NAME] = safeName
            it[KEY_CHILD_PHOTO_URI] = photoUri
            it[KEY_CHILD_ONBOARDED] = true
        }
        updateActiveChildRecord { child ->
            child.put("name", safeName)
            child.put("photoUri", photoUri)
        }
    }

    suspend fun awardXp(amount: Int): Pair<Int, Boolean> {
        var leveledUp = false
        context.dataStore.edit {
            val currentXp = (it[KEY_CHILD_XP] ?: 0) + amount
            val currentLevel = it[KEY_CHILD_LEVEL] ?: 1
            val needed = xpForLevel(currentLevel)
            if (currentXp >= needed) {
                it[KEY_CHILD_XP] = currentXp - needed
                it[KEY_CHILD_LEVEL] = currentLevel + 1
                it[KEY_CHILD_TITLE] = levelTitle(currentLevel + 1)
                leveledUp = true
            } else {
                it[KEY_CHILD_XP] = currentXp
            }
        }
        return Pair(amount, leveledUp)
    }

    suspend fun recordChallengeResult(correct: Int, total: Int, timeSeconds: Long, hintsUsed: Int) {
        val today = java.time.LocalDate.now().toString()
        var xpEarned = correct * XP_PER_CORRECT
        context.dataStore.edit {
            it[KEY_TOTAL_CHALLENGES_SOLVED] = (it[KEY_TOTAL_CHALLENGES_SOLVED] ?: 0) + total
            it[KEY_TOTAL_CORRECT] = (it[KEY_TOTAL_CORRECT] ?: 0) + correct

            val lastDate = it[KEY_LAST_CHALLENGE_DATE] ?: ""
            if (lastDate != today) {
                val yesterday = java.time.LocalDate.now().minusDays(1).toString()
                val streak = if (lastDate == yesterday) (it[KEY_STREAK_DAYS] ?: 0) + 1 else 1
                it[KEY_STREAK_DAYS] = streak
                it[KEY_LAST_CHALLENGE_DATE] = today
                val longest = it[KEY_LONGEST_STREAK] ?: 0
                if (streak > longest) it[KEY_LONGEST_STREAK] = streak
                xpEarned += XP_STREAK_DAILY
            }

            if (correct == total) {
                it[KEY_PERFECT_SESSION_COUNT] = (it[KEY_PERFECT_SESSION_COUNT] ?: 0) + 1
                xpEarned += XP_PERFECT_SESSION
            }

            if (hintsUsed == 0 && correct == total) {
                xpEarned += XP_NO_HINT_BONUS
            }

            if (timeSeconds < total * 15L) {
                it[KEY_SPEED_BONUS_COUNT] = (it[KEY_SPEED_BONUS_COUNT] ?: 0) + 1
                xpEarned += XP_SPEED_BONUS
            }
        }

        awardXp(xpEarned)
        addRewardPoints(correct * 10)
        checkAndAwardAchievements()
    }

    suspend fun recordBlockedAttempt(appPackage: String = "") {
        context.dataStore.edit {
            it[KEY_TOTAL_BLOCKED_ATTEMPTS] = (it[KEY_TOTAL_BLOCKED_ATTEMPTS] ?: 0) + 1
        }
        if (appPackage.isNotBlank()) {
            incrementProfileBlockedAttempt(appPackage)
        }
    }

    suspend fun addScreenTimeSaved(seconds: Long) {
        context.dataStore.edit {
            it[KEY_SCREEN_TIME_SAVED_SEC] = (it[KEY_SCREEN_TIME_SAVED_SEC] ?: 0L) + seconds
        }
    }

    private suspend fun checkAndAwardAchievements() {
        val data = context.dataStore.data.first()
        val current = data[KEY_ACHIEVEMENTS] ?: emptySet()
        val newBadges = mutableSetOf<String>()

        val totalSolved = data[KEY_TOTAL_CHALLENGES_SOLVED] ?: 0
        val noHints = data[KEY_NO_HINT_SOLVES] ?: 0
        val perfects = data[KEY_PERFECT_SESSION_COUNT] ?: 0
        val level = data[KEY_CHILD_LEVEL] ?: 1
        val streak = data[KEY_STREAK_DAYS] ?: 0
        val backs = data[KEY_VOLUNTARY_BACKS] ?: 0
        val speeds = data[KEY_SPEED_BONUS_COUNT] ?: 0

        if (totalSolved >= 1 && "first_solve" !in current) newBadges.add("first_solve")
        if (streak >= 3 && "streak_3" !in current) newBadges.add("streak_3")
        if (streak >= 7 && "streak_7" !in current) newBadges.add("streak_7")
        if (streak >= 30 && "streak_30" !in current) newBadges.add("streak_30")
        if (noHints >= 5 && "no_hint_5" !in current) newBadges.add("no_hint_5")
        if (noHints >= 20 && "no_hint_20" !in current) newBadges.add("no_hint_20")
        if (perfects >= 10 && "perfect_10" !in current) newBadges.add("perfect_10")
        if (level >= 5 && "level_5" !in current) newBadges.add("level_5")
        if (level >= 10 && "level_10" !in current) newBadges.add("level_10")
        if (level >= 20 && "level_20" !in current) newBadges.add("level_20")
        if (backs >= 5 && "voluntary_5" !in current) newBadges.add("voluntary_5")
        if (speeds >= 10 && "speed_demon_10" !in current) newBadges.add("speed_demon_10")
        if (totalSolved >= 100 && "challenges_100" !in current) newBadges.add("challenges_100")
        if (totalSolved >= 500 && "challenges_500" !in current) newBadges.add("challenges_500")

        if (newBadges.isNotEmpty()) {
            context.dataStore.edit {
                it[KEY_ACHIEVEMENTS] = (it[KEY_ACHIEVEMENTS] ?: emptySet()) + newBadges
            }
            addRewardPoints(newBadges.size * 25)
        }
    }

    suspend fun redeemBonusTime(minutes: Int): Boolean {
        val cost = minutes * POINTS_PER_BONUS_MINUTE
        if (!spendRewardPoints(cost)) return false
        val currentPass = context.dataStore.data.first()[KEY_SESSION_PASS_UNTIL] ?: 0L
        val base = if (currentPass > System.currentTimeMillis()) currentPass else System.currentTimeMillis()
        setSessionPass(
            context.dataStore.data.first()[KEY_SESSION_PASS_APP] ?: "",
            base + minutes * 60 * 1000L
        )
        return true
    }

    val childrenJson: Flow<String> = context.dataStore.data.map { it[KEY_CHILDREN_JSON] ?: "[]" }

    suspend fun saveChildrenJson(json: String) {
        context.dataStore.edit { it[KEY_CHILDREN_JSON] = json }
    }

    // ---- Unified family profile system ----
    // Father, mother and children are all stored in KEY_CHILDREN_JSON as profile
    // records. A "profile" generalizes the legacy "child" record by adding role,
    // age, a per-profile lock (PIN/pattern) and parent-customizable puzzle rules.

    val profiles: Flow<List<FamilyProfile>> = childrenJson.map { FamilyProfile.parse(it) }

    val activeProfileRole: Flow<ProfileRole> = context.dataStore.data.map {
        ProfileRole.fromStorage(it[KEY_ACTIVE_PROFILE_ROLE])
    }

    val activeProfileAge: Flow<Int> = context.dataStore.data.map {
        it[KEY_ACTIVE_PROFILE_AGE] ?: 10
    }

    suspend fun getProfiles(): List<FamilyProfile> =
        FamilyProfile.parse(context.dataStore.data.first()[KEY_CHILDREN_JSON] ?: "[]")

    suspend fun getProfile(profileId: String): FamilyProfile? =
        findProfileRecord(profileId)?.let { FamilyProfile.fromJson(it) }

    /**
     * Creates a new family profile. Returns its generated id. Defaults are seeded so
     * [switchActiveProfile] can hydrate the active session immediately.
     */
    suspend fun createProfile(
        role: ProfileRole,
        name: String,
        age: Int,
        avatar: String = ProfileLock.DEFAULT_AVATAR,
        blockedApps: Set<String> = emptySet(),
        makeActive: Boolean = false
    ): String {
        val id = "p_" + UUID.randomUUID().toString().replace("-", "").take(14)
        val safeName = name.trim().ifBlank { if (role == ProfileRole.PARENT) "Parent" else "Child" }
        val freezeUntil = System.currentTimeMillis() + BLOCKLIST_FREEZE_MS
        val obj = JSONObject().apply {
            put("id", id)
            put("role", role.storageValue)
            put("name", safeName)
            put("age", age)
            put("avatar", avatar.ifBlank { ProfileLock.DEFAULT_AVATAR })
            put("photoUri", "")
            put("lockType", LockType.NONE.storageValue)
            put("lockHash", "")
            put("lockSalt", "")
            put("lockSecret", "")
            put("biometricEnabled", false)
            put("blockedApps", blockedApps.toJsonArray())
            put("blockedAppFrozenUntil", JSONObject().apply {
                blockedApps.forEach { put(it, freezeUntil) }
            })
            put("appUsageSeconds", JSONObject())
            put("blockedAttemptsByApp", JSONObject())
            put("sessionPassApp", "")
            put("sessionPassUntil", 0L)
            put("sessionPassDurationMin", accessMinutesForStage(0))
            put("progressiveStage", 0)
            put("progressiveSessionPassMin", accessMinutesForStage(0))
            put("lockoutUntil", 0L)
            put("challengeInProgress", false)
            put("challengeApp", "")
            put("challengeStartedAt", 0L)
            put("puzzleRules", PuzzleRules().toJson())
            put("avatarTitle", levelTitle(1))
            put("title", levelTitle(1))
            put("xp", 0)
            put("level", 1)
            put("streakDays", 0)
            put("longestStreak", 0)
            put("totalChallengesSolved", 0)
            put("totalCorrect", 0)
            put("speedBonusCount", 0)
            put("perfectSessionCount", 0)
            put("comboBest", 0)
            put("screenTimeSavedSec", 0L)
            put("totalBlockedAttempts", 0)
            put("rewardPoints", 0)
            put("totalPointsEarned", 0)
            put("voluntaryBacks", 0)
            put("noHintSolves", 0)
            put("dailyBudgetEnabled", false)
            put("dailyBudgetMin", DEFAULT_DAILY_BUDGET_MIN)
            put("nudgeEnabled", true)
            put("nudgeThresholdMin", DEFAULT_NUDGE_THRESHOLD_MIN)
        }
        val data = context.dataStore.data.first()
        val arr = parseChildrenJson(data[KEY_CHILDREN_JSON] ?: "[]")
        arr.put(obj)
        context.dataStore.edit { it[KEY_CHILDREN_JSON] = arr.toString() }
        if (makeActive) switchActiveProfile(id)
        return id
    }

    suspend fun setProfileLock(profileId: String, lockType: LockType, secret: String) {
        val salt = ProfileLock.generateSalt()
        updateProfileRecord(profileId) { obj ->
            obj.put("lockType", lockType.storageValue)
            obj.put("lockSalt", salt)
            obj.put("lockHash", ProfileLock.hash(secret, salt))
            // Stored in clear so parents can recover a child's secret (demo requirement).
            obj.put("lockSecret", secret)
        }
    }

    suspend fun clearProfileLock(profileId: String) {
        updateProfileRecord(profileId) { obj ->
            obj.put("lockType", LockType.NONE.storageValue)
            obj.put("lockSalt", "")
            obj.put("lockHash", "")
            obj.put("lockSecret", "")
        }
    }

    suspend fun verifyProfileLock(profileId: String, secret: String): Boolean {
        val rec = findProfileRecord(profileId) ?: return false
        val hash = rec.optString("lockHash")
        if (hash.isBlank()) return true
        val salt = rec.optString("lockSalt")
        return ProfileLock.hash(secret, salt) == hash
    }

    /** Parent recovery: returns the stored clear-text secret for a profile, if any. */
    suspend fun getProfileSecret(profileId: String): String =
        findProfileRecord(profileId)?.optString("lockSecret").orEmpty()

    /**
     * Admin override: returns true if [secret] matches any parent profile's lock, or
     * the legacy parent PIN. Lets a parent enter any child's profile.
     */
    suspend fun verifyParentOverride(secret: String): Boolean {
        val data = context.dataStore.data.first()
        val children = parseChildrenJson(data[KEY_CHILDREN_JSON] ?: "[]")
        for (i in 0 until children.length()) {
            val obj = children.optJSONObject(i) ?: continue
            if (ProfileRole.fromStorage(obj.optString("role")) != ProfileRole.PARENT) continue
            val hash = obj.optString("lockHash")
            if (hash.isBlank()) continue
            val salt = obj.optString("lockSalt")
            if (ProfileLock.hash(secret, salt) == hash) return true
        }
        val legacyHash = data[KEY_PARENT_PIN_HASH].orEmpty()
        if (legacyHash.isNotBlank()) {
            val legacySalt = data[KEY_PIN_SALT].orEmpty()
            if (hashPin(secret, legacySalt) == legacyHash) return true
        }
        return false
    }

    suspend fun setProfilePhoto(profileId: String, photoUri: String) {
        updateProfileRecord(profileId) { it.put("photoUri", photoUri) }
        val activeId = context.dataStore.data.first()[KEY_CHILD_ID].orEmpty()
        if (activeId == profileId) {
            context.dataStore.edit { it[KEY_CHILD_PHOTO_URI] = photoUri }
        }
    }

    suspend fun setProfileBlockedApps(profileId: String, apps: Set<String>): Set<String> {
        val data = context.dataStore.data.first()
        val children = parseChildrenJson(data[KEY_CHILDREN_JSON] ?: "[]")
        val index = children.indexOfChild(profileId)
        if (index < 0) return apps

        val now = System.currentTimeMillis()
        val obj = children.getJSONObject(index)
        val currentApps = obj.readStringSet("blockedApps")
        val currentFreeze = obj.readLongMap("blockedAppFrozenUntil")
        val frozenApps = currentApps.filter { (currentFreeze[it] ?: 0L) > now }.toSet()
        val finalApps = apps + frozenApps
        val nextFreeze = JSONObject()

        finalApps.forEach { app ->
            val existingUntil = currentFreeze[app] ?: 0L
            val freezeUntil = if (app in currentApps && existingUntil > 0L) {
                existingUntil
            } else {
                now + BLOCKLIST_FREEZE_MS
            }
            nextFreeze.put(app, freezeUntil)
        }

        obj.put("blockedApps", finalApps.toJsonArray())
        obj.put("blockedAppFrozenUntil", nextFreeze)
        children.put(index, obj)

        context.dataStore.edit {
            it[KEY_CHILDREN_JSON] = children.toString()
            if ((it[KEY_CHILD_ID] ?: "") == profileId) {
                it[KEY_BLOCKED_APPS] = finalApps
            }
        }
        return finalApps
    }

    suspend fun updateProfilePuzzleRules(profileId: String, rules: PuzzleRules) {
        updateProfileRecord(profileId) { it.put("puzzleRules", rules.toJson()) }
    }

    suspend fun setProfileBiometric(profileId: String, enabled: Boolean) {
        updateProfileRecord(profileId) { it.put("biometricEnabled", enabled) }
    }

    suspend fun getActiveProfileAnalytics(): List<AppUsageSummary> {
        val data = context.dataStore.data.first()
        val activeId = data[KEY_CHILD_ID].orEmpty()
        val children = parseChildrenJson(data[KEY_CHILDREN_JSON] ?: "[]")
        val profile = children.findChild(activeId) ?: return emptyList()
        val usage = profile.readLongMap("appUsageSeconds")
        val attempts = profile.readIntMap("blockedAttemptsByApp")
        val packages = (usage.keys + attempts.keys + profile.readStringSet("blockedApps")).toSet()
        return packages
            .map { app -> AppUsageSummary(app, usage[app] ?: 0L, attempts[app] ?: 0) }
            .sortedWith(compareByDescending<AppUsageSummary> { it.secondsUsed }.thenByDescending { it.blockedAttempts })
    }

    private suspend fun addProfileAppUsage(appPackage: String, seconds: Long) {
        val activeId = context.dataStore.data.first()[KEY_CHILD_ID].orEmpty()
        if (activeId.isBlank()) return
        updateProfileRecord(activeId) { obj ->
            val usage = obj.optJSONObject("appUsageSeconds") ?: JSONObject()
            usage.put(appPackage, usage.optLong(appPackage, 0L) + seconds)
            obj.put("appUsageSeconds", usage)
        }
    }

    private suspend fun incrementProfileBlockedAttempt(appPackage: String) {
        val activeId = context.dataStore.data.first()[KEY_CHILD_ID].orEmpty()
        if (activeId.isBlank()) return
        updateProfileRecord(activeId) { obj ->
            val attempts = obj.optJSONObject("blockedAttemptsByApp") ?: JSONObject()
            attempts.put(appPackage, attempts.optInt(appPackage, 0) + 1)
            obj.put("blockedAttemptsByApp", attempts)
        }
    }

    /** Switches the active session to [profileId], hydrating all per-profile state. */
    suspend fun switchActiveProfile(profileId: String) {
        val rec = findProfileRecord(profileId) ?: return
        val name = rec.optString("name", "Member")
        val apps = rec.readStringSet("blockedApps")
        val photo = rec.optString("photoUri", "")
        switchActiveChild(profileId, name, apps, photo)
        context.dataStore.edit {
            it[KEY_ACTIVE_PROFILE_ROLE] = rec.optString("role", ProfileRole.CHILD.storageValue)
            it[KEY_ACTIVE_PROFILE_AGE] = rec.optInt("age", 10)
        }
    }

    private suspend fun findProfileRecord(profileId: String): JSONObject? {
        val data = context.dataStore.data.first()
        val children = parseChildrenJson(data[KEY_CHILDREN_JSON] ?: "[]")
        return children.findChild(profileId)
    }

    private suspend fun updateProfileRecord(profileId: String, update: (JSONObject) -> Unit) {
        val data = context.dataStore.data.first()
        val children = parseChildrenJson(data[KEY_CHILDREN_JSON] ?: "[]")
        val index = children.indexOfChild(profileId)
        if (index < 0) return
        val obj = children.getJSONObject(index)
        update(obj)
        children.put(index, obj)
        context.dataStore.edit { it[KEY_CHILDREN_JSON] = children.toString() }
    }

    suspend fun switchAuthenticatedUser(uid: String, email: String) {
        val safeUid = uid.trim()
        if (safeUid.isBlank()) return

        val data = context.dataStore.data.first()
        val currentUid = data[KEY_AUTH_USER_ID].orEmpty()
        if (currentUid == safeUid) {
            context.dataStore.edit {
                it[KEY_AUTH_USER_ID] = safeUid
                it[KEY_AUTH_EMAIL] = email
            }
            return
        }

        val snapshots = parseObject(data[KEY_ACCOUNT_SNAPSHOTS_JSON] ?: "{}")
        if (currentUid.isNotBlank()) {
            snapshots.put(currentUid, buildAccountSnapshot(data))
        }
        val targetSnapshot = snapshots.optJSONObject(safeUid)

        context.dataStore.edit {
            it[KEY_ACCOUNT_SNAPSHOTS_JSON] = snapshots.toString()
            it[KEY_AUTH_USER_ID] = safeUid
            it[KEY_AUTH_EMAIL] = email
            clearUserScopedPreferences(it)
            if (targetSnapshot != null) {
                restoreAccountSnapshot(it, targetSnapshot)
            }
            clearActiveRestrictionPreferences(it)
        }
    }

    suspend fun clearAuthenticatedUser() {
        val data = context.dataStore.data.first()
        val currentUid = data[KEY_AUTH_USER_ID].orEmpty()
        val snapshots = parseObject(data[KEY_ACCOUNT_SNAPSHOTS_JSON] ?: "{}")
        if (currentUid.isNotBlank()) {
            snapshots.put(currentUid, buildAccountSnapshot(data))
        }

        context.dataStore.edit {
            clearUserScopedPreferences(it)
            clearActiveRestrictionPreferences(it)
            it[KEY_ACCOUNT_SNAPSHOTS_JSON] = snapshots.toString()
            it.remove(KEY_AUTH_USER_ID)
            it.remove(KEY_AUTH_EMAIL)
        }
    }

    // ---- REST (full build) auth token persistence ----
    val apiAccessToken: Flow<String> = context.dataStore.data.map { it[KEY_API_ACCESS_TOKEN] ?: "" }
    val apiRefreshToken: Flow<String> = context.dataStore.data.map { it[KEY_API_REFRESH_TOKEN] ?: "" }
    val apiUserId: Flow<String> = context.dataStore.data.map { it[KEY_API_USER_ID] ?: "" }

    suspend fun setApiTokens(accessToken: String, refreshToken: String, userId: String) {
        context.dataStore.edit {
            it[KEY_API_ACCESS_TOKEN] = accessToken
            it[KEY_API_REFRESH_TOKEN] = refreshToken
            it[KEY_API_USER_ID] = userId
        }
    }

    suspend fun updateApiAccessToken(accessToken: String, refreshToken: String) {
        context.dataStore.edit {
            it[KEY_API_ACCESS_TOKEN] = accessToken
            it[KEY_API_REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun clearApiTokens() {
        context.dataStore.edit {
            it[KEY_API_ACCESS_TOKEN] = ""
            it[KEY_API_REFRESH_TOKEN] = ""
            it[KEY_API_USER_ID] = ""
        }
    }

    suspend fun switchActiveChild(
        childId: String,
        childName: String,
        blockedApps: Set<String>,
        photoUri: String = ""
    ) {
        val previousActiveId = context.dataStore.data.first()[KEY_CHILD_ID].orEmpty()
        val sameProfile = previousActiveId == childId
        persistActiveChildSnapshot()

        val data = context.dataStore.data.first()
        val children = parseChildrenJson(data[KEY_CHILDREN_JSON] ?: "[]")
        val target = children.findChild(childId)
        val targetName = target?.optString("name", childName)?.takeIf { it.isNotBlank() } ?: childName
        val targetApps = target?.readStringSet("blockedApps") ?: blockedApps
        val targetPhotoUri = target?.optString("photoUri", photoUri).orEmpty()
        val targetAvatar = target?.optString("avatar", AVATARS[0])?.takeIf { it.isNotBlank() } ?: AVATARS[0]
        val targetLevel = target?.optInt("level", 1) ?: 1
        val targetSessionPassApp = target?.optString("sessionPassApp", "").orEmpty()
        val targetSessionPassUntil = target?.optLong("sessionPassUntil", 0L) ?: 0L
        val targetProgressiveStage = target?.optInt("progressiveStage", 0) ?: 0
        val targetProgressivePassMin = target?.optInt("progressiveSessionPassMin", accessMinutesForStage(0))
            ?: accessMinutesForStage(0)
        val targetSessionPassDurationMin = target?.optInt("sessionPassDurationMin", targetProgressivePassMin)
            ?: targetProgressivePassMin
        val targetLockoutUntil = target?.optLong("lockoutUntil", 0L) ?: 0L
        val targetChallengeInProgress = target?.optBoolean("challengeInProgress", false) ?: false
        val targetChallengeApp = target?.optString("challengeApp", "").orEmpty()
        val targetChallengeStartedAt = target?.optLong("challengeStartedAt", 0L) ?: 0L

        context.dataStore.edit {
            it[KEY_CHILD_ID] = childId
            it[KEY_CHILD_NAME] = targetName
            it[KEY_BLOCKED_APPS] = targetApps
            it[KEY_CHILD_AVATAR] = targetAvatar
            it[KEY_CHILD_PHOTO_URI] = targetPhotoUri
            it[KEY_CHILD_ONBOARDED] = true
            it[KEY_CHILD_XP] = target?.optInt("xp", 0) ?: 0
            it[KEY_CHILD_LEVEL] = targetLevel
            it[KEY_CHILD_TITLE] = target?.optString("title", levelTitle(targetLevel)) ?: levelTitle(targetLevel)
            it[KEY_STREAK_DAYS] = target?.optInt("streakDays", 0) ?: 0
            it[KEY_LONGEST_STREAK] = target?.optInt("longestStreak", 0) ?: 0
            it[KEY_TOTAL_CHALLENGES_SOLVED] = target?.optInt("totalChallengesSolved", 0) ?: 0
            it[KEY_TOTAL_CORRECT] = target?.optInt("totalCorrect", 0) ?: 0
            it[KEY_SPEED_BONUS_COUNT] = target?.optInt("speedBonusCount", 0) ?: 0
            it[KEY_PERFECT_SESSION_COUNT] = target?.optInt("perfectSessionCount", 0) ?: 0
            it[KEY_COMBO_BEST] = target?.optInt("comboBest", 0) ?: 0
            it[KEY_SCREEN_TIME_SAVED_SEC] = target?.optLong("screenTimeSavedSec", 0L) ?: 0L
            it[KEY_TOTAL_BLOCKED_ATTEMPTS] = target?.optInt("totalBlockedAttempts", 0) ?: 0
            it[KEY_REWARD_POINTS] = target?.optInt("rewardPoints", 0) ?: 0
            it[KEY_TOTAL_POINTS_EARNED] = target?.optInt("totalPointsEarned", 0) ?: 0
            it[KEY_VOLUNTARY_BACKS] = target?.optInt("voluntaryBacks", 0) ?: 0
            it[KEY_NO_HINT_SOLVES] = target?.optInt("noHintSolves", 0) ?: 0
            it[KEY_ACHIEVEMENTS] = target?.readStringSet("achievements") ?: emptySet()
            it[KEY_DAILY_BUDGET_ENABLED] = target?.optBoolean("dailyBudgetEnabled", data[KEY_DAILY_BUDGET_ENABLED] ?: false)
                ?: (data[KEY_DAILY_BUDGET_ENABLED] ?: false)
            it[KEY_DAILY_BUDGET_MIN] = target?.optInt("dailyBudgetMin", data[KEY_DAILY_BUDGET_MIN] ?: DEFAULT_DAILY_BUDGET_MIN)
                ?: (data[KEY_DAILY_BUDGET_MIN] ?: DEFAULT_DAILY_BUDGET_MIN)
            it[KEY_NUDGE_ENABLED] = target?.optBoolean("nudgeEnabled", data[KEY_NUDGE_ENABLED] ?: true)
                ?: (data[KEY_NUDGE_ENABLED] ?: true)
            it[KEY_NUDGE_THRESHOLD_MIN] = target?.optInt("nudgeThresholdMin", data[KEY_NUDGE_THRESHOLD_MIN] ?: DEFAULT_NUDGE_THRESHOLD_MIN)
                ?: (data[KEY_NUDGE_THRESHOLD_MIN] ?: DEFAULT_NUDGE_THRESHOLD_MIN)
            it[KEY_SESSION_PASS_APP] = targetSessionPassApp
            it[KEY_SESSION_PASS_UNTIL] = targetSessionPassUntil
            it[KEY_SESSION_PASS_BOOT_REF] = if (targetSessionPassUntil > 0L) SystemClock.elapsedRealtime() else 0L
            it[KEY_LOCKOUT_UNTIL] = targetLockoutUntil
            it[KEY_LOCKOUT_BOOT_REF] = if (targetLockoutUntil > 0L) SystemClock.elapsedRealtime() else 0L
            it[KEY_PROGRESSIVE_STAGE] = normalizedProgressiveStage(targetProgressiveStage)
            it[KEY_PROGRESSIVE_SESSION_PASS_MIN] = targetProgressivePassMin.coerceAtLeast(1)
            it[KEY_SESSION_PASS_DURATION_MIN] = targetSessionPassDurationMin.coerceAtLeast(1)
            it[KEY_CHALLENGE_IN_PROGRESS] = targetChallengeInProgress
            it[KEY_CHALLENGE_APP] = targetChallengeApp
            it[KEY_CHALLENGE_STARTED_AT] = targetChallengeStartedAt
            if (!sameProfile) {
                it.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_APP)
                it.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_MINUTES)
                it[KEY_CURRENT_SESSION_START] = 0L
                it[KEY_CURRENT_SESSION_APP] = ""
            }
        }
    }

    private suspend fun persistActiveChildSnapshot() {
        val data = context.dataStore.data.first()
        val activeChildId = data[KEY_CHILD_ID].orEmpty()
        if (activeChildId.isBlank()) return

        val children = parseChildrenJson(data[KEY_CHILDREN_JSON] ?: "[]")
        val index = children.indexOfChild(activeChildId)
        if (index < 0) return

        val child = children.getJSONObject(index)
        child.put("name", data[KEY_CHILD_NAME] ?: child.optString("name", "Child"))
        child.put("avatar", data[KEY_CHILD_AVATAR] ?: child.optString("avatar", AVATARS[0]))
        child.put("photoUri", data[KEY_CHILD_PHOTO_URI] ?: child.optString("photoUri", ""))
        child.put("blockedApps", (data[KEY_BLOCKED_APPS] ?: emptySet()).toJsonArray())
        child.put("xp", data[KEY_CHILD_XP] ?: 0)
        child.put("level", data[KEY_CHILD_LEVEL] ?: 1)
        child.put("title", data[KEY_CHILD_TITLE] ?: levelTitle(data[KEY_CHILD_LEVEL] ?: 1))
        child.put("streakDays", data[KEY_STREAK_DAYS] ?: 0)
        child.put("longestStreak", data[KEY_LONGEST_STREAK] ?: 0)
        child.put("totalChallengesSolved", data[KEY_TOTAL_CHALLENGES_SOLVED] ?: 0)
        child.put("totalCorrect", data[KEY_TOTAL_CORRECT] ?: 0)
        child.put("speedBonusCount", data[KEY_SPEED_BONUS_COUNT] ?: 0)
        child.put("perfectSessionCount", data[KEY_PERFECT_SESSION_COUNT] ?: 0)
        child.put("comboBest", data[KEY_COMBO_BEST] ?: 0)
        child.put("screenTimeSavedSec", data[KEY_SCREEN_TIME_SAVED_SEC] ?: 0L)
        child.put("totalBlockedAttempts", data[KEY_TOTAL_BLOCKED_ATTEMPTS] ?: 0)
        child.put("rewardPoints", data[KEY_REWARD_POINTS] ?: 0)
        child.put("totalPointsEarned", data[KEY_TOTAL_POINTS_EARNED] ?: 0)
        child.put("voluntaryBacks", data[KEY_VOLUNTARY_BACKS] ?: 0)
        child.put("noHintSolves", data[KEY_NO_HINT_SOLVES] ?: 0)
        child.put("achievements", (data[KEY_ACHIEVEMENTS] ?: emptySet()).toJsonArray())
        child.put("dailyBudgetEnabled", data[KEY_DAILY_BUDGET_ENABLED] ?: false)
        child.put("dailyBudgetMin", data[KEY_DAILY_BUDGET_MIN] ?: DEFAULT_DAILY_BUDGET_MIN)
        child.put("nudgeEnabled", data[KEY_NUDGE_ENABLED] ?: true)
        child.put("nudgeThresholdMin", data[KEY_NUDGE_THRESHOLD_MIN] ?: DEFAULT_NUDGE_THRESHOLD_MIN)
        child.writeRestrictionState(data)
        children.put(index, child)

        context.dataStore.edit {
            it[KEY_CHILDREN_JSON] = children.toString()
        }
    }

    private suspend fun saveActiveRestrictionState() {
        val data = context.dataStore.data.first()
        val activeChildId = data[KEY_CHILD_ID].orEmpty()
        if (activeChildId.isBlank()) return
        updateProfileRecord(activeChildId) { child ->
            child.writeRestrictionState(data)
        }
    }

    private suspend fun updateActiveChildRecord(update: (JSONObject) -> Unit) {
        val data = context.dataStore.data.first()
        val activeChildId = data[KEY_CHILD_ID].orEmpty()
        if (activeChildId.isBlank()) return

        val children = parseChildrenJson(data[KEY_CHILDREN_JSON] ?: "[]")
        val index = children.indexOfChild(activeChildId)
        if (index < 0) return

        val child = children.getJSONObject(index)
        update(child)
        children.put(index, child)
        context.dataStore.edit {
            it[KEY_CHILDREN_JSON] = children.toString()
        }
    }

    private fun buildAccountSnapshot(data: Preferences): JSONObject = JSONObject().apply {
        put("isSetupDone", data[KEY_IS_SETUP_DONE] ?: false)
        put("accountType", data[KEY_ACCOUNT_TYPE] ?: AccountType.FAMILY.storageValue)
        put("parentPinHash", data[KEY_PARENT_PIN_HASH] ?: "")
        put("pinSalt", data[KEY_PIN_SALT] ?: "")
        put("pinAttempts", data[KEY_PIN_ATTEMPTS] ?: 0)
        put("pinLockedUntil", data[KEY_PIN_LOCKED_UNTIL] ?: 0L)
        put("monitoringEnabled", data[KEY_MONITORING_ENABLED] ?: true)
        put("blockedApps", (data[KEY_BLOCKED_APPS] ?: emptySet()).toJsonArray())
        put("childId", data[KEY_CHILD_ID] ?: "")
        put("childName", data[KEY_CHILD_NAME] ?: "")
        put("childAvatar", data[KEY_CHILD_AVATAR] ?: AVATARS[0])
        put("childPhotoUri", data[KEY_CHILD_PHOTO_URI] ?: "")
        put("childTitle", data[KEY_CHILD_TITLE] ?: levelTitle(data[KEY_CHILD_LEVEL] ?: 1))
        put("childOnboarded", data[KEY_CHILD_ONBOARDED] ?: false)
        put("childrenJson", data[KEY_CHILDREN_JSON] ?: "[]")
        put("childXp", data[KEY_CHILD_XP] ?: 0)
        put("childLevel", data[KEY_CHILD_LEVEL] ?: 1)
        put("streakDays", data[KEY_STREAK_DAYS] ?: 0)
        put("lastChallengeDate", data[KEY_LAST_CHALLENGE_DATE] ?: "")
        put("longestStreak", data[KEY_LONGEST_STREAK] ?: 0)
        put("totalChallengesSolved", data[KEY_TOTAL_CHALLENGES_SOLVED] ?: 0)
        put("totalCorrect", data[KEY_TOTAL_CORRECT] ?: 0)
        put("speedBonusCount", data[KEY_SPEED_BONUS_COUNT] ?: 0)
        put("perfectSessionCount", data[KEY_PERFECT_SESSION_COUNT] ?: 0)
        put("comboBest", data[KEY_COMBO_BEST] ?: 0)
        put("screenTimeSavedSec", data[KEY_SCREEN_TIME_SAVED_SEC] ?: 0L)
        put("totalBlockedAttempts", data[KEY_TOTAL_BLOCKED_ATTEMPTS] ?: 0)
        put("rewardPoints", data[KEY_REWARD_POINTS] ?: 0)
        put("totalPointsEarned", data[KEY_TOTAL_POINTS_EARNED] ?: 0)
        put("voluntaryBacks", data[KEY_VOLUNTARY_BACKS] ?: 0)
        put("noHintSolves", data[KEY_NO_HINT_SOLVES] ?: 0)
        put("weeklyStreakBonusDate", data[KEY_WEEKLY_STREAK_BONUS_DATE] ?: "")
        put("achievements", (data[KEY_ACHIEVEMENTS] ?: emptySet()).toJsonArray())
        put("dailyBudgetEnabled", data[KEY_DAILY_BUDGET_ENABLED] ?: false)
        put("dailyBudgetMin", data[KEY_DAILY_BUDGET_MIN] ?: DEFAULT_DAILY_BUDGET_MIN)
        put("dailyUsageDate", data[KEY_DAILY_USAGE_DATE] ?: "")
        put("dailyUsageSeconds", data[KEY_DAILY_USAGE_SECONDS] ?: 0L)
        put("nudgeEnabled", data[KEY_NUDGE_ENABLED] ?: true)
        put("nudgeThresholdMin", data[KEY_NUDGE_THRESHOLD_MIN] ?: DEFAULT_NUDGE_THRESHOLD_MIN)
        put("lastNudgeTime", data[KEY_LAST_NUDGE_TIME] ?: 0L)
        put("budgetWarningShown", data[KEY_BUDGET_WARNING_SHOWN] ?: false)
    }

    private fun restoreAccountSnapshot(prefs: MutablePreferences, snapshot: JSONObject) {
        prefs[KEY_IS_SETUP_DONE] = snapshot.optBoolean("isSetupDone", false)
        prefs[KEY_ACCOUNT_TYPE] = snapshot.optString("accountType", AccountType.FAMILY.storageValue)
        prefs[KEY_PARENT_PIN_HASH] = snapshot.optString("parentPinHash", "")
        prefs[KEY_PIN_SALT] = snapshot.optString("pinSalt", "")
        prefs[KEY_PIN_ATTEMPTS] = snapshot.optInt("pinAttempts", 0)
        prefs[KEY_PIN_LOCKED_UNTIL] = snapshot.optLong("pinLockedUntil", 0L)
        prefs[KEY_MONITORING_ENABLED] = snapshot.optBoolean("monitoringEnabled", true)
        prefs[KEY_BLOCKED_APPS] = snapshot.readStringSet("blockedApps")
        prefs[KEY_CHILD_ID] = snapshot.optString("childId", "")
        prefs[KEY_CHILD_NAME] = snapshot.optString("childName", "")
        prefs[KEY_CHILD_AVATAR] = snapshot.optString("childAvatar", AVATARS[0])
        prefs[KEY_CHILD_PHOTO_URI] = snapshot.optString("childPhotoUri", "")
        val level = snapshot.optInt("childLevel", 1)
        prefs[KEY_CHILD_TITLE] = snapshot.optString("childTitle", levelTitle(level))
        prefs[KEY_CHILD_ONBOARDED] = snapshot.optBoolean("childOnboarded", false)
        prefs[KEY_CHILDREN_JSON] = snapshot.optString("childrenJson", "[]")
        prefs[KEY_CHILD_XP] = snapshot.optInt("childXp", 0)
        prefs[KEY_CHILD_LEVEL] = level
        prefs[KEY_STREAK_DAYS] = snapshot.optInt("streakDays", 0)
        prefs[KEY_LAST_CHALLENGE_DATE] = snapshot.optString("lastChallengeDate", "")
        prefs[KEY_LONGEST_STREAK] = snapshot.optInt("longestStreak", 0)
        prefs[KEY_TOTAL_CHALLENGES_SOLVED] = snapshot.optInt("totalChallengesSolved", 0)
        prefs[KEY_TOTAL_CORRECT] = snapshot.optInt("totalCorrect", 0)
        prefs[KEY_SPEED_BONUS_COUNT] = snapshot.optInt("speedBonusCount", 0)
        prefs[KEY_PERFECT_SESSION_COUNT] = snapshot.optInt("perfectSessionCount", 0)
        prefs[KEY_COMBO_BEST] = snapshot.optInt("comboBest", 0)
        prefs[KEY_SCREEN_TIME_SAVED_SEC] = snapshot.optLong("screenTimeSavedSec", 0L)
        prefs[KEY_TOTAL_BLOCKED_ATTEMPTS] = snapshot.optInt("totalBlockedAttempts", 0)
        prefs[KEY_REWARD_POINTS] = snapshot.optInt("rewardPoints", 0)
        prefs[KEY_TOTAL_POINTS_EARNED] = snapshot.optInt("totalPointsEarned", 0)
        prefs[KEY_VOLUNTARY_BACKS] = snapshot.optInt("voluntaryBacks", 0)
        prefs[KEY_NO_HINT_SOLVES] = snapshot.optInt("noHintSolves", 0)
        prefs[KEY_WEEKLY_STREAK_BONUS_DATE] = snapshot.optString("weeklyStreakBonusDate", "")
        prefs[KEY_ACHIEVEMENTS] = snapshot.readStringSet("achievements")
        prefs[KEY_DAILY_BUDGET_ENABLED] = snapshot.optBoolean("dailyBudgetEnabled", false)
        prefs[KEY_DAILY_BUDGET_MIN] = snapshot.optInt("dailyBudgetMin", DEFAULT_DAILY_BUDGET_MIN)
        prefs[KEY_DAILY_USAGE_DATE] = snapshot.optString("dailyUsageDate", "")
        prefs[KEY_DAILY_USAGE_SECONDS] = snapshot.optLong("dailyUsageSeconds", 0L)
        prefs[KEY_NUDGE_ENABLED] = snapshot.optBoolean("nudgeEnabled", true)
        prefs[KEY_NUDGE_THRESHOLD_MIN] = snapshot.optInt("nudgeThresholdMin", DEFAULT_NUDGE_THRESHOLD_MIN)
        prefs[KEY_LAST_NUDGE_TIME] = snapshot.optLong("lastNudgeTime", 0L)
        prefs[KEY_BUDGET_WARNING_SHOWN] = snapshot.optBoolean("budgetWarningShown", false)
    }

    private fun clearUserScopedPreferences(prefs: MutablePreferences) {
        prefs[KEY_IS_SETUP_DONE] = false
        prefs.remove(KEY_ACCOUNT_TYPE)
        prefs.remove(KEY_PARENT_PIN_HASH)
        prefs.remove(KEY_PIN_SALT)
        prefs.remove(KEY_PIN_ATTEMPTS)
        prefs.remove(KEY_PIN_LOCKED_UNTIL)
        prefs[KEY_MONITORING_ENABLED] = true
        prefs[KEY_BLOCKED_APPS] = emptySet()
        prefs.remove(KEY_CHILD_ID)
        prefs.remove(KEY_CHILD_NAME)
        prefs.remove(KEY_CHILD_AVATAR)
        prefs.remove(KEY_CHILD_PHOTO_URI)
        prefs.remove(KEY_CHILD_TITLE)
        prefs[KEY_CHILD_ONBOARDED] = false
        prefs[KEY_CHILDREN_JSON] = "[]"
        prefs.remove(KEY_CHILD_XP)
        prefs.remove(KEY_CHILD_LEVEL)
        prefs.remove(KEY_STREAK_DAYS)
        prefs.remove(KEY_LAST_CHALLENGE_DATE)
        prefs.remove(KEY_LONGEST_STREAK)
        prefs.remove(KEY_TOTAL_CHALLENGES_SOLVED)
        prefs.remove(KEY_TOTAL_CORRECT)
        prefs.remove(KEY_SPEED_BONUS_COUNT)
        prefs.remove(KEY_PERFECT_SESSION_COUNT)
        prefs.remove(KEY_COMBO_BEST)
        prefs.remove(KEY_SCREEN_TIME_SAVED_SEC)
        prefs.remove(KEY_TOTAL_BLOCKED_ATTEMPTS)
        prefs.remove(KEY_REWARD_POINTS)
        prefs.remove(KEY_TOTAL_POINTS_EARNED)
        prefs.remove(KEY_VOLUNTARY_BACKS)
        prefs.remove(KEY_NO_HINT_SOLVES)
        prefs.remove(KEY_WEEKLY_STREAK_BONUS_DATE)
        prefs[KEY_ACHIEVEMENTS] = emptySet()
        prefs.remove(KEY_DAILY_BUDGET_ENABLED)
        prefs.remove(KEY_DAILY_BUDGET_MIN)
        prefs.remove(KEY_DAILY_USAGE_DATE)
        prefs.remove(KEY_DAILY_USAGE_SECONDS)
        prefs.remove(KEY_NUDGE_ENABLED)
        prefs.remove(KEY_NUDGE_THRESHOLD_MIN)
        prefs.remove(KEY_LAST_NUDGE_TIME)
        prefs.remove(KEY_BUDGET_WARNING_SHOWN)
    }

    private fun clearActiveRestrictionPreferences(prefs: MutablePreferences) {
        prefs[KEY_SESSION_PASS_APP] = ""
        prefs[KEY_SESSION_PASS_UNTIL] = 0L
        prefs[KEY_SESSION_PASS_BOOT_REF] = 0L
        prefs[KEY_LOCKOUT_UNTIL] = 0L
        prefs[KEY_LOCKOUT_BOOT_REF] = 0L
        prefs[KEY_PROGRESSIVE_STAGE] = 0
        prefs[KEY_PROGRESSIVE_SESSION_PASS_MIN] = accessMinutesForStage(0)
        prefs[KEY_SESSION_PASS_DURATION_MIN] = accessMinutesForStage(0)
        prefs[KEY_CHALLENGE_IN_PROGRESS] = false
        prefs[KEY_CHALLENGE_APP] = ""
        prefs[KEY_CHALLENGE_STARTED_AT] = 0L
        prefs.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_APP)
        prefs.remove(KEY_DASHBOARD_LOCKOUT_NOTICE_MINUTES)
        prefs[KEY_CURRENT_SESSION_START] = 0L
        prefs[KEY_CURRENT_SESSION_APP] = ""
    }

    private fun parseChildrenJson(json: String): JSONArray = try {
        JSONArray(json.ifBlank { "[]" })
    } catch (_: Exception) {
        JSONArray()
    }

    private fun parseObject(json: String): JSONObject = try {
        JSONObject(json.ifBlank { "{}" })
    } catch (_: Exception) {
        JSONObject()
    }

    private fun JSONArray.indexOfChild(childId: String): Int {
        for (i in 0 until length()) {
            if (optJSONObject(i)?.optString("id") == childId) return i
        }
        return -1
    }

    private fun JSONArray.findChild(childId: String): JSONObject? {
        val index = indexOfChild(childId)
        return if (index >= 0) optJSONObject(index) else null
    }

    private fun JSONObject.readStringSet(key: String): Set<String> {
        val values = optJSONArray(key) ?: return emptySet()
        return buildSet {
            for (i in 0 until values.length()) {
                val value = values.optString(i)
                if (value.isNotBlank()) add(value)
            }
        }
    }

    private fun JSONObject.readLongMap(key: String): Map<String, Long> {
        val values = optJSONObject(key) ?: return emptyMap()
        return buildMap {
            val keys = values.keys()
            while (keys.hasNext()) {
                val mapKey = keys.next()
                val value = values.optLong(mapKey, 0L)
                if (mapKey.isNotBlank() && value > 0L) put(mapKey, value)
            }
        }
    }

    private fun JSONObject.readIntMap(key: String): Map<String, Int> {
        val values = optJSONObject(key) ?: return emptyMap()
        return buildMap {
            val keys = values.keys()
            while (keys.hasNext()) {
                val mapKey = keys.next()
                val value = values.optInt(mapKey, 0)
                if (mapKey.isNotBlank() && value > 0) put(mapKey, value)
            }
        }
    }

    private fun JSONObject.writeRestrictionState(data: Preferences) {
        put("sessionPassApp", data[KEY_SESSION_PASS_APP] ?: "")
        put("sessionPassUntil", data[KEY_SESSION_PASS_UNTIL] ?: 0L)
        put("sessionPassDurationMin", data[KEY_SESSION_PASS_DURATION_MIN] ?: accessMinutesForStage(0))
        put("progressiveStage", data[KEY_PROGRESSIVE_STAGE] ?: 0)
        put("progressiveSessionPassMin", data[KEY_PROGRESSIVE_SESSION_PASS_MIN] ?: accessMinutesForStage(0))
        put("lockoutUntil", data[KEY_LOCKOUT_UNTIL] ?: 0L)
        put("challengeInProgress", data[KEY_CHALLENGE_IN_PROGRESS] ?: false)
        put("challengeApp", data[KEY_CHALLENGE_APP] ?: "")
        put("challengeStartedAt", data[KEY_CHALLENGE_STARTED_AT] ?: 0L)
    }

    private fun Set<String>.toJsonArray(): JSONArray {
        val arr = JSONArray()
        forEach { arr.put(it) }
        return arr
    }
}
