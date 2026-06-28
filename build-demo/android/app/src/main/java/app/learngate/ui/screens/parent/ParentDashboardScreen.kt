package app.learngate.ui.screens.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.LearnGateRepository
import app.learngate.data.PrefsManager
import app.learngate.ui.components.AccentGlassCard
import app.learngate.ui.components.GlassCard
import app.learngate.ui.components.GlassSurface
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Rose400
import app.learngate.ui.theme.Slate400
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class ChildEntry(
    val id: String,
    val name: String,
    val age: Int,
    val blockedApps: Set<String>,
    val photoUri: String = "",
    val avatar: String = PrefsManager.AVATARS[0]
)

@Composable
fun ParentDashboardScreen(
    prefs: PrefsManager,
    repo: LearnGateRepository,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onChildActivated: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var phase by remember { mutableStateOf("pin") }
    var pin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf("") }
    var children by remember { mutableStateOf<List<ChildEntry>>(emptyList()) }
    val activeChildId by prefs.childId.collectAsState(initial = "")

    var addingChild by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newAge by remember { mutableStateOf("") }

    fun loadChildren(json: String) {
        try {
            val arr = JSONArray(json)
            val list = mutableListOf<ChildEntry>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val apps = mutableSetOf<String>()
                val appsArr = obj.optJSONArray("blockedApps")
                if (appsArr != null) {
                    for (j in 0 until appsArr.length()) apps.add(appsArr.getString(j))
                }
                list.add(
                    ChildEntry(
                        id = obj.optString("id"),
                        name = obj.optString("name", "Child"),
                        age = obj.optInt("age", 10),
                        blockedApps = apps,
                        photoUri = obj.optString("photoUri", ""),
                        avatar = obj.optString("avatar", PrefsManager.AVATARS[0])
                    )
                )
            }
            children = list
        } catch (_: Exception) { }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))

        when (phase) {
            "pin" -> {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Slate400)
                    }
                    Text("Parent Mode", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(48.dp))
                }

                Spacer(Modifier.height(40.dp))

                Icon(Icons.Filled.Lock, null, tint = Indigo400, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(16.dp))
                Text("Enter Parent PIN", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text("Verify your identity to manage children", color = Slate400, fontSize = 13.sp)

                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 6) { pin = it; pinError = "" } },
                    label = { Text("PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Indigo400,
                        unfocusedBorderColor = Slate400
                    )
                )

                if (pinError.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(pinError, color = Rose400, fontSize = 13.sp)
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        scope.launch {
                            val ok = prefs.verifyPin(pin)
                            if (ok) {
                                val json = prefs.childrenJson.first()
                                loadChildren(json)
                                phase = "children"
                            } else {
                                pinError = "Incorrect PIN"
                                pin = ""
                            }
                        }
                    },
                    enabled = pin.length >= 4,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                ) { Text("Unlock", fontWeight = FontWeight.SemiBold) }
            }

            "children" -> {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Slate400)
                    }
                    Text("Choose Dashboard", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(48.dp))
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "Parent Mode is PIN protected. Child dashboards open directly.",
                    color = Slate400,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))

                AccentGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable {
                            scope.launch {
                                prefs.setMonitoringEnabled(false)
                                prefs.clearSessionPass()
                                phase = "parent"
                            }
                        },
                    accentColor = Indigo400
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Indigo400.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Lock, null, tint = Indigo400, modifier = Modifier.size(24.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Parent Mode", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                Text("Pause restrictions for parent use", color = Slate400, fontSize = 12.sp)
                            }
                        }
                        Text("Open", color = Indigo400, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (children.isEmpty()) {
                    Text("No children added yet", color = Slate400, fontSize = 16.sp)
                }

                children.forEach { child ->
                    val isActive = child.id == activeChildId
                    AccentGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                scope.launch {
                                    prefs.switchActiveChild(child.id, child.name, child.blockedApps, child.photoUri)
                                    prefs.setMonitoringEnabled(true)
                                    onChildActivated()
                                }
                            },
                        accentColor = if (isActive) Emerald400 else Indigo400
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ChildProfileThumb(child.photoUri, child.avatar, isActive)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        child.name,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        "Age ${child.age} \u2022 ${child.blockedApps.size} apps blocked",
                                        color = Slate400,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            if (isActive) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Shield,
                                        null,
                                        tint = Emerald400,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Active",
                                        color = Emerald400,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            } else {
                                Text("Tap to activate", color = Indigo400, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                if (!addingChild) {
                    OutlinedButton(
                        onClick = { addingChild = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Filled.PersonAdd, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add Another Child")
                    }
                } else {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth()) {
                            Text("New Child", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Spacer(Modifier.height(12.dp))
                            OutlinedTextField(
                                value = newName,
                                onValueChange = { newName = it },
                                label = { Text("Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Indigo400,
                                    unfocusedBorderColor = Slate400
                                )
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newAge,
                                onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 2) newAge = it },
                                label = { Text("Age") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Indigo400,
                                    unfocusedBorderColor = Slate400
                                )
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { addingChild = false; newName = ""; newAge = "" },
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) { Text("Cancel") }
                                Button(
                                    onClick = {
                                        scope.launch {
                                            val defaults = setOf(
                                                "com.instagram.android",
                                                "com.google.android.youtube",
                                                "com.zhiliaoapp.musically",
                                                "com.snapchat.android"
                                            )
                                            val childId = repo.addChild(
                                                newName.trim(),
                                                newAge.toIntOrNull() ?: 10,
                                                ""
                                            )
                                            val entry = ChildEntry(
                                                childId,
                                                newName.trim(),
                                                newAge.toIntOrNull() ?: 10,
                                                defaults,
                                                photoUri = "",
                                                avatar = PrefsManager.AVATARS[0]
                                            )
                                            children = children + entry
                                            val arr = JSONArray()
                                            children.forEach { c ->
                                                val obj = JSONObject()
                                                obj.put("id", c.id)
                                                obj.put("name", c.name)
                                                obj.put("age", c.age)
                                                obj.put("photoUri", c.photoUri)
                                                obj.put("avatar", c.avatar)
                                                val appsArr = JSONArray()
                                                c.blockedApps.forEach { appsArr.put(it) }
                                                obj.put("blockedApps", appsArr)
                                                arr.put(obj)
                                            }
                                            prefs.saveChildrenJson(arr.toString())
                                            newName = ""
                                            newAge = ""
                                            addingChild = false
                                        }
                                    },
                                    enabled = newName.isNotBlank() && newAge.isNotBlank(),
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Emerald400)
                                ) { Text("Add", fontWeight = FontWeight.SemiBold) }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                GlassSurface(modifier = Modifier.fillMaxWidth(), innerPadding = 16.dp) {
                    Column(Modifier.fillMaxWidth()) {
                        Text("How it works", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "- Each child keeps their own blocked apps, photo, budget, and score\n" +
                                "- Tap a child to activate their dashboard\n" +
                                "- Open Settings after activation to customize that child\n" +
                                "- Parent Mode pauses app monitoring for parent use",
                            color = Slate400,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            "parent" -> {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { phase = "children" }) {
                        Icon(Icons.Filled.ArrowBack, "Back", tint = Slate400)
                    }
                    Text("Parent Mode", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(48.dp))
                }

                Spacer(Modifier.height(32.dp))

                AccentGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = Emerald400) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Shield, null, tint = Emerald400, modifier = Modifier.size(54.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("Restrictions Paused", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Emerald400)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Blocked apps are available until you choose a child dashboard again.",
                            color = Slate400,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = onOpenSettings,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                        ) {
                            Text("Open Settings", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { phase = "children" },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Choose Child Dashboard")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildProfileThumb(photoUri: String, avatar: String, active: Boolean) {
    if (photoUri.isNotBlank()) {
        AsyncImage(
            model = photoUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background((if (active) Emerald400 else Indigo400).copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(avatar.ifBlank { PrefsManager.AVATARS[0] }, fontSize = 22.sp)
        }
    }
}
