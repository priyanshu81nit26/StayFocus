package app.learngate.ui.screens.setup

import androidx.lifecycle.ViewModel
import app.learngate.data.LearnGateRepository
import app.learngate.data.PrefsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

data class ChildProfile(
    val id: String,
    val name: String,
    val age: Int,
    val blockedApps: Set<String> = emptySet(),
    val photoUri: String = "",
    val avatar: String = PrefsManager.AVATARS[0]
)

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val prefs: PrefsManager,
    private val repo: LearnGateRepository
) : ViewModel() {

    val addedChildren = mutableListOf<ChildProfile>()

    suspend fun setPin(pin: String) {
        prefs.setParentPin(pin)
    }

    suspend fun addChild(name: String, age: Int): String {
        val childId = repo.addChild(name, age, "")
        val profile = ChildProfile(childId, name, age)
        addedChildren.add(profile)
        if (addedChildren.size == 1) {
            prefs.setChildId(childId)
            prefs.setChildNameLocal(name)
        }
        return childId
    }

    suspend fun setDefaultBlockedApps() {
        val defaults = setOf(
            "com.instagram.android",
            "com.google.android.youtube",
            "com.zhiliaoapp.musically",
            "com.snapchat.android"
        )
        prefs.setBlockedApps(defaults)
        addedChildren.forEachIndexed { i, child ->
            addedChildren[i] = child.copy(blockedApps = defaults)
        }
    }

    suspend fun completeSetup() {
        val arr = JSONArray()
        for (child in addedChildren) {
            val obj = JSONObject()
            obj.put("id", child.id)
            obj.put("name", child.name)
            obj.put("age", child.age)
            obj.put("photoUri", child.photoUri)
            obj.put("avatar", child.avatar)
            val appsArr = JSONArray()
            child.blockedApps.forEach { appsArr.put(it) }
            obj.put("blockedApps", appsArr)
            arr.put(obj)
        }
        prefs.saveChildrenJson(arr.toString())
        prefs.setChildOnboarded(true)
        prefs.setSetupDone(true)
    }

    suspend fun logout() {
        prefs.clearAuthenticatedUser()
        repo.logout()
    }
}
