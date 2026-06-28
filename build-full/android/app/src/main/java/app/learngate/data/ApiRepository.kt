package app.learngate.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/**
 * REST implementation of [LearnGateRepository] for the full (SaaS) build.
 *
 * Drop this file into the demo app's source tree and bind it in AppModule
 * (see SETUP.md). It shares ALL UI code with the Firebase build.
 */
class ApiException(val statusCode: Int, message: String) : Exception(message)

@Singleton
class ApiRepository @Inject constructor(
    private val prefs: PrefsManager
) : LearnGateRepository {

    // Use 10.0.2.2 to reach the host machine from the Android emulator.
    private var baseUrl = "http://10.0.2.2:3000/v1"

    private var accessToken = ""
    private var refreshToken = ""
    private var tokensLoaded = false

    // ---- Auth ----
    override val authState: Flow<Boolean> = prefs.apiAccessToken.map { it.isNotEmpty() }

    override fun isLoggedIn(): Boolean = accessToken.isNotEmpty()

    private suspend fun ensureTokens() {
        if (!tokensLoaded) {
            accessToken = prefs.apiAccessToken.first()
            refreshToken = prefs.apiRefreshToken.first()
            tokensLoaded = true
        }
    }

    override suspend fun loginWithEmail(email: String, password: String) {
        val body = JSONObject().put("email", email).put("password", password)
        val response = post("/auth/login", body, authed = false)
        saveTokens(response)
    }

    override suspend fun signUpWithEmail(email: String, password: String, name: String) {
        val body = JSONObject()
            .put("email", email)
            .put("password", password)
            .put("name", name.ifBlank { email.substringBefore("@") })
        val response = post("/auth/signup", body, authed = false)
        saveTokens(response)
    }

    override suspend fun loginWithGoogle(idToken: String) {
        throw UnsupportedOperationException("Google sign-in is only available on the Firebase build")
    }

    override suspend fun logout() {
        ensureTokens()
        try {
            if (refreshToken.isNotEmpty()) {
                post("/auth/logout", JSONObject().put("refreshToken", refreshToken), authed = false)
            }
        } catch (_: Exception) {
        }
        accessToken = ""
        refreshToken = ""
        prefs.clearApiTokens()
    }

    private suspend fun saveTokens(response: JSONObject) {
        accessToken = response.optString("accessToken", "")
        refreshToken = response.optString("refreshToken", "")
        tokensLoaded = true
        val userId = response.optJSONObject("user")?.optString("id", "") ?: ""
        prefs.setApiTokens(accessToken, refreshToken, userId)
    }

    // ---- Data ----
    override suspend fun addChild(name: String, age: Int, grade: String): String {
        val body = JSONObject().put("name", name).put("age", age)
        if (grade.isNotBlank()) body.put("grade", grade)
        val response = authedPost("/children", body)
        return response.optJSONObject("child")?.optString("id", "") ?: ""
    }

    override suspend fun getChildren(): List<Map<String, Any>> {
        val response = authedGet("/children")
        val arr = response.optJSONArray("children") ?: JSONArray()
        return (0 until arr.length()).map { jsonToMap(arr.getJSONObject(it)) }
    }

    override suspend fun getChallenges(count: Int, subjects: List<String>, difficulty: Int): Map<String, Any> {
        val body = JSONObject()
            .put("count", count)
            .put("difficulty", difficulty)
            .put("subjects", JSONArray(subjects))
        val response = authedPost("/challenges/session", body)
        val sessionId = response.optString("sessionId", "")
        val arr = response.optJSONArray("challenges") ?: JSONArray()
        val challenges = (0 until arr.length()).map { jsonToMap(arr.getJSONObject(it)) }
        return mapOf("sessionId" to sessionId, "challenges" to challenges)
    }

    override suspend fun validateChallenges(
        sessionId: String,
        answers: List<Map<String, Any>>,
        childId: String
    ): Map<String, Any> {
        val answersArr = JSONArray()
        answers.forEach { a ->
            answersArr.put(JSONObject().put("challengeId", a["challengeId"]).put("answer", a["answer"]))
        }
        val body = JSONObject()
            .put("sessionId", sessionId)
            .put("answers", answersArr)
            .put("childId", childId)
        return jsonToMap(authedPost("/challenges/validate", body))
    }

    override suspend fun getHint(sessionId: String, challengeId: String, hintIndex: Int): Map<String, Any> {
        // REST challenge bank ships hints inline with the session, so there is no
        // dedicated hint endpoint. Return an empty result; the UI falls back to its
        // local hints when no server hint is available.
        return mapOf("hint" to "", "alreadyRevealed" to false)
    }

    override suspend fun logActivity(events: List<Map<String, Any>>) {
        val arr = JSONArray()
        events.forEach { e ->
            val obj = JSONObject()
            e.forEach { (k, v) -> obj.put(k, v) }
            arr.put(obj)
        }
        authedPost("/activities/batch", JSONObject().put("events", arr))
    }

    override suspend fun getActivitySummary(childId: String, period: String): Map<String, Any> {
        return jsonToMap(authedGet("/activities/summary/$childId?period=$period"))
    }

    override suspend fun getLeaderboard(): Map<String, Any> {
        // The REST backend does not ship a leaderboard; surface an empty list so the
        // UI shows the local profile only.
        return mapOf("leaderboard" to emptyList<Map<String, Any>>())
    }

    override suspend fun submitScore(childId: String, data: Map<String, Any>) {
        // No-op: scores are tracked locally on the REST build.
    }

    // ---- HTTP plumbing ----
    private suspend fun authedPost(path: String, body: JSONObject): JSONObject {
        ensureTokens()
        return try {
            post(path, body, authed = true)
        } catch (e: ApiException) {
            if (e.statusCode == 401 && tryRefresh()) post(path, body, authed = true) else throw e
        }
    }

    private suspend fun authedGet(path: String): JSONObject {
        ensureTokens()
        return try {
            get(path)
        } catch (e: ApiException) {
            if (e.statusCode == 401 && tryRefresh()) get(path) else throw e
        }
    }

    private suspend fun tryRefresh(): Boolean {
        if (refreshToken.isEmpty()) return false
        return try {
            val response = post("/auth/refresh", JSONObject().put("refreshToken", refreshToken), authed = false)
            accessToken = response.optString("accessToken", "")
            refreshToken = response.optString("refreshToken", "")
            prefs.updateApiAccessToken(accessToken, refreshToken)
            accessToken.isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    private fun post(path: String, body: JSONObject, authed: Boolean): JSONObject {
        val conn = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            if (authed && accessToken.isNotEmpty()) setRequestProperty("Authorization", "Bearer $accessToken")
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            doOutput = true
        }
        try {
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            return readResponse(conn)
        } finally {
            conn.disconnect()
        }
    }

    private fun get(path: String): JSONObject {
        val conn = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            if (accessToken.isNotEmpty()) setRequestProperty("Authorization", "Bearer $accessToken")
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
        }
        try {
            return readResponse(conn)
        } finally {
            conn.disconnect()
        }
    }

    private fun readResponse(conn: HttpURLConnection): JSONObject {
        val status = conn.responseCode
        // On non-2xx responses the body lives in errorStream, not inputStream.
        val stream = if (status in 200..299) conn.inputStream else conn.errorStream
        val text = stream?.let { BufferedReader(InputStreamReader(it)).use { r -> r.readText() } } ?: ""

        if (status !in 200..299) {
            val message = try {
                JSONObject(text).optJSONObject("error")?.optString("message")
            } catch (_: Exception) {
                null
            } ?: "Request failed (HTTP $status)"
            throw ApiException(status, message)
        }
        return if (text.isEmpty()) JSONObject() else JSONObject(text)
    }

    private fun jsonToMap(obj: JSONObject): Map<String, Any> {
        val map = mutableMapOf<String, Any>()
        obj.keys().forEach { key -> map[key] = obj.get(key) }
        return map
    }

    companion object {
        private const val TIMEOUT_MS = 15_000
    }
}
