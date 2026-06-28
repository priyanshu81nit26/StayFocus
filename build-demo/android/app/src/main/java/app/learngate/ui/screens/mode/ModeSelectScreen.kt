package app.learngate.ui.screens.mode

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.PrefsManager
import app.learngate.ui.components.GlassSurface
import app.learngate.ui.components.PremiumActionSurface
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Rose400
import app.learngate.ui.theme.Slate400
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import org.json.JSONArray

private data class ModeChild(
    val id: String,
    val name: String,
    val age: Int,
    val avatar: String,
    val photoUri: String,
    val blockedApps: Set<String>
)

@Composable
fun ModeSelectScreen(
    prefs: PrefsManager,
    onParentMode: () -> Unit,
    onChildSelected: () -> Unit
) {
    val childrenJson by prefs.childrenJson.collectAsState(initial = "[]")
    val activeChildId by prefs.childId.collectAsState(initial = "")
    val children = remember(childrenJson) { parseChildren(childrenJson) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))

        Text("Choose Mode", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Select who is using this device", color = Slate400, fontSize = 14.sp)

        Spacer(Modifier.height(28.dp))

        PremiumActionSurface(
            modifier = Modifier.fillMaxWidth(),
            accentColor = Indigo400,
            selected = true,
            onClick = onParentMode
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Indigo400.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Lock, null, tint = Indigo400, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Parent Mode", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("PIN required to manage controls", color = Slate400, fontSize = 12.sp)
                }
                Icon(Icons.Filled.Shield, null, tint = Indigo400, modifier = Modifier.size(22.dp))
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Child Dashboards", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text("${children.size}", color = Slate400, fontSize = 13.sp)
        }

        Spacer(Modifier.height(12.dp))

        if (children.isEmpty()) {
            GlassSurface(modifier = Modifier.fillMaxWidth(), innerPadding = 16.dp) {
                Text(
                    "No child profiles yet. Open Parent Mode to add one.",
                    color = Slate400,
                    fontSize = 14.sp
                )
            }
        }

        children.forEach { child ->
            val isActive = child.id == activeChildId
            PremiumActionSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                accentColor = if (isActive) Emerald400 else Rose400,
                selected = isActive,
                onClick = {
                    scope.launch {
                        prefs.switchActiveChild(
                            child.id,
                            child.name,
                            child.blockedApps,
                            child.photoUri
                        )
                        prefs.setMonitoringEnabled(true)
                        onChildSelected()
                    }
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChildAvatar(photoUri = child.photoUri, avatar = child.avatar)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            child.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "Age ${child.age} - ${child.blockedApps.size} blocked apps",
                            color = Slate400,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        if (isActive) "Active" else "Open",
                        color = if (isActive) Emerald400 else Rose400,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun ChildAvatar(photoUri: String, avatar: String) {
    if (photoUri.isNotBlank()) {
        AsyncImage(
            model = photoUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Emerald400.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(avatar.ifBlank { PrefsManager.AVATARS[0] }, fontSize = 26.sp)
        }
    }
}

private fun parseChildren(json: String): List<ModeChild> = try {
    val arr = JSONArray(json.ifBlank { "[]" })
    buildList {
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val apps = mutableSetOf<String>()
            val appsArr = obj.optJSONArray("blockedApps")
            if (appsArr != null) {
                for (j in 0 until appsArr.length()) {
                    val value = appsArr.optString(j)
                    if (value.isNotBlank()) apps.add(value)
                }
            }
            add(
                ModeChild(
                    id = obj.optString("id"),
                    name = obj.optString("name", "Child"),
                    age = obj.optInt("age", 10),
                    avatar = obj.optString("avatar", PrefsManager.AVATARS[0]),
                    photoUri = obj.optString("photoUri", ""),
                    blockedApps = apps
                )
            )
        }
    }.filter { it.id.isNotBlank() }
} catch (_: Exception) {
    emptyList()
}
