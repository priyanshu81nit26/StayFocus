package app.learngate.data

import kotlinx.coroutines.flow.Flow

data class AuthAccount(
    val uid: String,
    val email: String,
    val displayName: String = ""
)

/**
 * Backend abstraction shared by the whole UI layer.
 *
 * Two interchangeable implementations exist:
 *  - [FirebaseRepository] (demo build)  -> Firebase Auth + Firestore + Cloud Functions
 *  - ApiRepository        (full build)  -> Express/PostgreSQL REST API + JWT
 *
 * Every ViewModel/Composable depends only on this interface, so switching backends
 * is a single binding change in [app.learngate.di.AppModule].
 */
interface LearnGateRepository {

    // ---- Auth ----
    /** Emits true while a user session is active, false otherwise. */
    val authState: Flow<Boolean>

    /** Synchronous best-effort snapshot of the auth state (for initial UI state). */
    fun isLoggedIn(): Boolean

    /** Current authenticated account, if one exists. */
    fun currentAccount(): AuthAccount?

    suspend fun loginWithEmail(email: String, password: String)

    suspend fun signUpWithEmail(email: String, password: String, name: String = "")

    /** Only supported on the Firebase build; REST build throws. */
    suspend fun loginWithGoogle(idToken: String)

    suspend fun logout()

    // ---- Data ----
    suspend fun addChild(name: String, age: Int, grade: String): String

    suspend fun getChildren(): List<Map<String, Any>>

    suspend fun getChallenges(count: Int, subjects: List<String>, difficulty: Int): Map<String, Any>

    suspend fun validateChallenges(
        sessionId: String,
        answers: List<Map<String, Any>>,
        childId: String
    ): Map<String, Any>

    suspend fun getHint(sessionId: String, challengeId: String, hintIndex: Int): Map<String, Any>

    suspend fun logActivity(events: List<Map<String, Any>>)

    suspend fun getActivitySummary(childId: String, period: String): Map<String, Any>

    suspend fun getLeaderboard(): Map<String, Any>

    suspend fun submitScore(childId: String, data: Map<String, Any>)
}
