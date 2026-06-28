package app.learngate.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseRepository @Inject constructor() : LearnGateRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val functions = FirebaseFunctions.getInstance()

    val currentUser get() = auth.currentUser

    companion object {
        private val DEMO_EMAILS = setOf("test1@gmail.com", "test2@gmail.com")
        private const val DEMO_PASSWORD = "LearnGateDemo#2026"
    }

    override val authState: Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser != null) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override fun isLoggedIn(): Boolean = auth.currentUser != null

    override fun currentAccount(): AuthAccount? {
        val user = auth.currentUser ?: return null
        return AuthAccount(
            uid = user.uid,
            email = user.email.orEmpty(),
            displayName = user.displayName.orEmpty()
        )
    }

    override suspend fun loginWithEmail(email: String, password: String) {
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail in DEMO_EMAILS) {
            loginWithDemoEmail(normalizedEmail, password)
        } else {
            auth.signInWithEmailAndPassword(normalizedEmail, password).await()
        }
    }

    override suspend fun signUpWithEmail(email: String, password: String, name: String) {
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail in DEMO_EMAILS) {
            loginWithDemoEmail(normalizedEmail, password)
        } else {
            auth.createUserWithEmailAndPassword(normalizedEmail, password).await()
        }
    }

    override suspend fun loginWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).await()
    }

    override suspend fun logout() {
        auth.signOut()
    }

    private suspend fun loginWithDemoEmail(email: String, typedPassword: String) {
        try {
            auth.signInWithEmailAndPassword(email, DEMO_PASSWORD).await()
            return
        } catch (_: Exception) {
            // Continue below: the demo account may not exist yet or may have been created manually.
        }

        try {
            auth.createUserWithEmailAndPassword(email, DEMO_PASSWORD).await()
            return
        } catch (createError: Exception) {
            if (createError is FirebaseAuthException && createError.errorCode != "ERROR_EMAIL_ALREADY_IN_USE") {
                throw createError
            }
        }

        auth.signInWithEmailAndPassword(email, typedPassword).await()
        try {
            auth.currentUser?.updatePassword(DEMO_PASSWORD)?.await()
        } catch (_: Exception) {
            // If Firebase requires recent credentials or disallows the update, the typed-password login still succeeded.
        }
    }

    // ---- Data ----
    override suspend fun addChild(name: String, age: Int, grade: String): String {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Not logged in")
        val ref = db.collection("children").document()
        val data = hashMapOf(
            "id" to ref.id,
            "parentId" to uid,
            "name" to name,
            "age" to age,
            "grade" to grade,
            "avatar" to "default",
            "difficultyLevel" to 3.0,
            "streakCount" to 0,
            "longestStreak" to 0,
            "createdAt" to com.google.firebase.Timestamp.now(),
            "updatedAt" to com.google.firebase.Timestamp.now()
        )
        ref.set(data).await()
        return ref.id
    }

    override suspend fun getChildren(): List<Map<String, Any>> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        val snapshot = db.collection("children")
            .whereEqualTo("parentId", uid)
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.data }
    }

    override suspend fun getChallenges(count: Int, subjects: List<String>, difficulty: Int): Map<String, Any> {
        val result = functions.getHttpsCallable("getChallenges").call(
            hashMapOf("count" to count, "subjects" to subjects, "difficulty" to difficulty)
        ).await()
        @Suppress("UNCHECKED_CAST")
        return result.data as Map<String, Any>
    }

    override suspend fun validateChallenges(
        sessionId: String,
        answers: List<Map<String, Any>>,
        childId: String
    ): Map<String, Any> {
        val result = functions.getHttpsCallable("validateChallenges").call(
            hashMapOf("sessionId" to sessionId, "answers" to answers, "childId" to childId)
        ).await()
        @Suppress("UNCHECKED_CAST")
        return result.data as Map<String, Any>
    }

    override suspend fun logActivity(events: List<Map<String, Any>>) {
        functions.getHttpsCallable("logActivities").call(
            hashMapOf("events" to events)
        ).await()
    }

    override suspend fun getActivitySummary(childId: String, period: String): Map<String, Any> {
        val result = functions.getHttpsCallable("getActivitySummary").call(
            hashMapOf("childId" to childId, "period" to period)
        ).await()
        @Suppress("UNCHECKED_CAST")
        return result.data as Map<String, Any>
    }

    override suspend fun getHint(sessionId: String, challengeId: String, hintIndex: Int): Map<String, Any> {
        val result = functions.getHttpsCallable("getHint").call(
            hashMapOf("sessionId" to sessionId, "challengeId" to challengeId, "hintIndex" to hintIndex)
        ).await()
        @Suppress("UNCHECKED_CAST")
        return result.data as Map<String, Any>
    }

    override suspend fun getLeaderboard(): Map<String, Any> {
        val result = functions.getHttpsCallable("getLeaderboard").call(
            hashMapOf<String, Any>()
        ).await()
        @Suppress("UNCHECKED_CAST")
        return result.data as Map<String, Any>
    }

    override suspend fun submitScore(childId: String, data: Map<String, Any>) {
        functions.getHttpsCallable("submitScore").call(
            hashMapOf("childId" to childId, "data" to data)
        ).await()
    }

    suspend fun updateBlockedApps(childId: String, apps: List<String>) {
        val uid = auth.currentUser?.uid ?: return
        val devicesSnapshot = db.collection("devices")
            .whereEqualTo("childId", childId)
            .whereEqualTo("parentId", uid)
            .get()
            .await()

        for (doc in devicesSnapshot.documents) {
            val configRef = db.collection("deviceConfigs").document(doc.id)
            configRef.update("blockedApps", apps).await()
        }
    }
}
