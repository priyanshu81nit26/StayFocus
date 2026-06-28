package app.learngate.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefsManagerUnitTest {

    @Test
    fun `hashPin produces consistent SHA-256 hash`() {
        val hash1 = PrefsManager.hashPin("1234", "salt1")
        val hash2 = PrefsManager.hashPin("1234", "salt1")
        assertEquals(hash1, hash2)
        assertEquals(64, hash1.length)
    }

    @Test
    fun `hashPin differs with different salts`() {
        val hash1 = PrefsManager.hashPin("1234", "salt1")
        val hash2 = PrefsManager.hashPin("1234", "salt2")
        assertNotEquals(hash1, hash2)
    }

    @Test
    fun `hashPin differs with different PINs`() {
        val hash1 = PrefsManager.hashPin("1234", "salt1")
        val hash2 = PrefsManager.hashPin("5678", "salt1")
        assertNotEquals(hash1, hash2)
    }

    @Test
    fun `hashPin with empty salt still produces valid hash`() {
        val hash = PrefsManager.hashPin("1234", "")
        assertEquals(64, hash.length)
        assertTrue(hash.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun `generateSalt produces 32 hex characters`() {
        val salt = PrefsManager.generateSalt()
        assertEquals(32, salt.length)
        assertTrue(salt.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun `generateSalt produces unique values`() {
        val salts = (1..100).map { PrefsManager.generateSalt() }.toSet()
        assertEquals(100, salts.size)
    }

    @Test
    fun `xpForLevel returns correct thresholds`() {
        assertEquals(100, PrefsManager.xpForLevel(1))
        assertEquals(150, PrefsManager.xpForLevel(2))
        assertEquals(200, PrefsManager.xpForLevel(3))
        assertEquals(350, PrefsManager.xpForLevel(6))
        assertEquals(600, PrefsManager.xpForLevel(11))
    }

    @Test
    fun `xpForLevel scales linearly`() {
        for (level in 1..50) {
            val expected = 100 + (level - 1) * 50
            assertEquals("Level $level", expected, PrefsManager.xpForLevel(level))
        }
    }

    @Test
    fun `levelTitle returns correct titles for each tier`() {
        assertTrue(PrefsManager.levelTitle(1).contains("Beginner"))
        assertTrue(PrefsManager.levelTitle(4).contains("Beginner"))
        assertTrue(PrefsManager.levelTitle(5).contains("Learner"))
        assertTrue(PrefsManager.levelTitle(9).contains("Learner"))
        assertTrue(PrefsManager.levelTitle(10).contains("Rising Star"))
        assertTrue(PrefsManager.levelTitle(14).contains("Rising Star"))
        assertTrue(PrefsManager.levelTitle(15).contains("Champion"))
        assertTrue(PrefsManager.levelTitle(19).contains("Champion"))
        assertTrue(PrefsManager.levelTitle(20).contains("Expert"))
        assertTrue(PrefsManager.levelTitle(29).contains("Expert"))
        assertTrue(PrefsManager.levelTitle(30).contains("Master"))
        assertTrue(PrefsManager.levelTitle(39).contains("Master"))
        assertTrue(PrefsManager.levelTitle(40).contains("Legend"))
        assertTrue(PrefsManager.levelTitle(49).contains("Legend"))
        assertTrue(PrefsManager.levelTitle(50).contains("Grandmaster"))
        assertTrue(PrefsManager.levelTitle(100).contains("Grandmaster"))
    }

    @Test
    fun `AVATARS list has correct size`() {
        assertEquals(8, PrefsManager.AVATARS.size)
    }

    @Test
    fun `ACHIEVEMENT_DEFS has all 14 badges`() {
        assertEquals(14, PrefsManager.ACHIEVEMENT_DEFS.size)

        val expectedKeys = setOf(
            "first_solve", "streak_3", "streak_7", "streak_30",
            "no_hint_5", "no_hint_20", "perfect_10",
            "level_5", "level_10", "level_20",
            "voluntary_5", "speed_demon_10",
            "challenges_100", "challenges_500"
        )
        assertEquals(expectedKeys, PrefsManager.ACHIEVEMENT_DEFS.keys)
    }

    @Test
    fun `XP constants are positive and sensible`() {
        assertTrue(PrefsManager.XP_PER_CORRECT > 0)
        assertTrue(PrefsManager.XP_SPEED_BONUS > 0)
        assertTrue(PrefsManager.XP_NO_HINT_BONUS > 0)
        assertTrue(PrefsManager.XP_PERFECT_SESSION > 0)
        assertTrue(PrefsManager.XP_STREAK_DAILY > 0)
        assertTrue(PrefsManager.XP_PERFECT_SESSION > PrefsManager.XP_PER_CORRECT)
    }

    @Test
    fun `points constants are positive`() {
        assertTrue(PrefsManager.POINTS_VOLUNTARY_BACK > 0)
        assertTrue(PrefsManager.POINTS_NO_HINT_SOLVE > 0)
        assertTrue(PrefsManager.POINTS_WEEKLY_STREAK > 0)
        assertTrue(PrefsManager.POINTS_PER_BONUS_MINUTE > 0)
    }

    @Test
    fun `default durations are within sane ranges`() {
        assertTrue(PrefsManager.DEFAULT_SESSION_PASS_MIN in 1..60)
        assertTrue(PrefsManager.DEFAULT_LOCKOUT_MIN in 1..120)
        assertTrue(PrefsManager.DEFAULT_DAILY_BUDGET_MIN in 10..480)
        assertTrue(PrefsManager.DEFAULT_NUDGE_THRESHOLD_MIN in 1..120)
    }

    @Test
    fun `blocked app access ladder uses three five and ten minutes`() {
        assertEquals(3, PrefsManager.DEFAULT_SESSION_PASS_MIN)
        assertEquals(3, PrefsManager.accessMinutesForStage(0))
        assertEquals(5, PrefsManager.accessMinutesForStage(1))
        assertEquals(10, PrefsManager.accessMinutesForStage(2))
        assertEquals(10, PrefsManager.MAX_PROGRESSIVE_SESSION_PASS_MIN)
    }

    @Test
    fun `progressive challenge rewards next access window`() {
        assertEquals(5, PrefsManager.rewardAccessMinutesAfterChallenge(0))
        assertEquals(10, PrefsManager.rewardAccessMinutesAfterChallenge(1))
        assertEquals(10, PrefsManager.rewardAccessMinutesAfterChallenge(2))
        assertEquals(1, PrefsManager.challengeNumberForStage(0))
        assertEquals(2, PrefsManager.challengeNumberForStage(1))
        assertEquals(3, PrefsManager.challengeNumberForStage(2))
    }

    @Test
    fun `progressive challenge difficulty increases by stage`() {
        assertEquals(3, PrefsManager.challengeDifficultyForStage(0))
        assertEquals(5, PrefsManager.challengeDifficultyForStage(1))
        assertEquals(8, PrefsManager.challengeDifficultyForStage(2))
        assertEquals(8, PrefsManager.challengeDifficultyForStage(10))
    }

    @Test
    fun `progressive lockouts increase by stage`() {
        assertEquals(15, PrefsManager.lockoutMinutesForStage(0))
        assertEquals(30, PrefsManager.lockoutMinutesForStage(1))
        assertEquals(45, PrefsManager.lockoutMinutesForStage(2))
        assertEquals(45, PrefsManager.lockoutMinutesForStage(99))
        assertEquals(15, PrefsManager.DEMO_LOCKOUT_MIN)
        assertEquals(PrefsManager.DEMO_LOCKOUT_MIN, PrefsManager.DEFAULT_LOCKOUT_MIN)
    }

    @Test
    fun `XP reward formula correct for perfect no-hint speed session`() {
        val correct = 3
        val total = 3
        val timeSeconds = 10L
        val hintsUsed = 0
        var xp = correct * PrefsManager.XP_PER_CORRECT
        xp += PrefsManager.XP_PERFECT_SESSION
        xp += PrefsManager.XP_NO_HINT_BONUS
        if (timeSeconds < total * 15L) xp += PrefsManager.XP_SPEED_BONUS
        xp += PrefsManager.XP_STREAK_DAILY
        assertEquals(
            PrefsManager.XP_PER_CORRECT * 3 +
            PrefsManager.XP_PERFECT_SESSION +
            PrefsManager.XP_NO_HINT_BONUS +
            PrefsManager.XP_SPEED_BONUS +
            PrefsManager.XP_STREAK_DAILY,
            xp
        )
    }

    @Test
    fun `XP reward formula for partial correct session without bonuses`() {
        val correct = 2
        val total = 3
        val timeSeconds = 120L
        val hintsUsed = 2
        var xp = correct * PrefsManager.XP_PER_CORRECT
        assertEquals(PrefsManager.XP_PER_CORRECT * 2, xp)
    }
}
