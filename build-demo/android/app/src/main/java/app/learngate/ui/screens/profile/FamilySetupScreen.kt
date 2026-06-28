package app.learngate.ui.screens.profile

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.LockType
import app.learngate.data.AccountType
import app.learngate.data.PrefsManager
import app.learngate.data.ProfileRole
import app.learngate.ui.components.GlassCard
import app.learngate.ui.screens.setup.hasUsageStatsPermission
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Slate400
import kotlinx.coroutines.launch

private val DEFAULT_BLOCKED = setOf(
    "com.instagram.android",
    "com.google.android.youtube",
    "com.zhiliaoapp.musically",
    "com.snapchat.android"
)

@Composable
fun FamilySetupScreen(
    prefs: PrefsManager,
    defaultParentName: String,
    onComplete: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var step by remember { mutableIntStateOf(0) }

    // Father
    var fatherName by remember { mutableStateOf(defaultParentName) }
    var fatherAge by remember { mutableStateOf("") }
    var fatherAvatar by remember { mutableStateOf(PrefsManager.AVATARS[0]) }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    val createdProfileIds = remember { mutableStateListOf<String>() }

    // Mother
    var motherName by remember { mutableStateOf("") }
    var motherAge by remember { mutableStateOf("") }
    var motherAvatar by remember { mutableStateOf(PrefsManager.AVATARS[1]) }

    // Children
    var childName by remember { mutableStateOf("") }
    var childAge by remember { mutableStateOf("") }
    var childAvatar by remember { mutableStateOf(PrefsManager.AVATARS[2]) }
    val addedChildren = remember { mutableStateListOf<String>() }

    var usageGranted by remember { mutableStateOf(hasUsageStatsPermission(context)) }

    val steps = listOf("Father", "Mother", "Children", "Apps", "Permissions")
    val progress = (step + 1).toFloat() / steps.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = { if (step > 0) step -= 1 else onBack() },
                modifier = Modifier.height(38.dp)
            ) {
                Icon(Icons.Filled.ArrowBack, "Back", modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Back", fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Family Setup", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Step ${step + 1} of ${steps.size}: ${steps[step]}", color = Slate400, fontSize = 14.sp)
        Spacer(Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = Indigo400
        )
        Spacer(Modifier.height(24.dp))

        when (step) {
            0 -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Text("Your Profile (Father)", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("You are the family admin", color = Slate400, fontSize = 12.sp)
                    Spacer(Modifier.height(16.dp))
                    NameAgeAvatar(
                        name = fatherName, onName = { fatherName = it },
                        age = fatherAge, onAge = { fatherAge = it },
                        avatar = fatherAvatar, onAvatar = { fatherAvatar = it }
                    )
                    Spacer(Modifier.height(12.dp))
                    PinField(pin, { pin = it }, "Admin PIN (4-6 digits)")
                    Spacer(Modifier.height(8.dp))
                    PinField(confirmPin, { confirmPin = it }, "Confirm PIN")
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                val id = prefs.createProfile(
                                    role = ProfileRole.PARENT,
                                    name = fatherName,
                                    age = fatherAge.toIntOrNull() ?: 35,
                                    avatar = fatherAvatar,
                                    blockedApps = DEFAULT_BLOCKED,
                                    makeActive = true
                                )
                                prefs.setProfileLock(id, LockType.PIN, pin)
                                // Father's admin PIN also backs the legacy parent-PIN
                                // gate used by Settings and parent overrides.
                                prefs.setParentPin(pin)
                                createdProfileIds.add(id)
                                step = 1
                            }
                        },
                        enabled = fatherName.isNotBlank() && pin.length >= 4 && pin == confirmPin,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                    ) { Text("Continue", fontWeight = FontWeight.SemiBold) }
                }
            }

            1 -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Text("Add Mother (optional)", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("She'll create her own lock on first entry", color = Slate400, fontSize = 12.sp)
                    Spacer(Modifier.height(16.dp))
                    NameAgeAvatar(
                        name = motherName, onName = { motherName = it },
                        age = motherAge, onAge = { motherAge = it },
                        avatar = motherAvatar, onAvatar = { motherAvatar = it }
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { step = 2 },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Skip") }
                        Button(
                            onClick = {
                                scope.launch {
                                    val id = prefs.createProfile(
                                        role = ProfileRole.PARENT,
                                        name = motherName,
                                        age = motherAge.toIntOrNull() ?: 32,
                                        avatar = motherAvatar,
                                        blockedApps = DEFAULT_BLOCKED
                                    )
                                    createdProfileIds.add(id)
                                    step = 2
                                }
                            },
                            enabled = motherName.isNotBlank(),
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                        ) { Text("Add Mother", fontWeight = FontWeight.SemiBold) }
                    }
                }
            }

            2 -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Text("Add Children", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Add each child who uses this device", color = Slate400, fontSize = 12.sp)
                    if (addedChildren.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        addedChildren.forEach { name ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                                Icon(Icons.Filled.Check, null, tint = Emerald400, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(name, color = Emerald400, fontSize = 14.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    NameAgeAvatar(
                        name = childName, onName = { childName = it },
                        age = childAge, onAge = { childAge = it },
                        avatar = childAvatar, onAvatar = { childAvatar = it }
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val id = prefs.createProfile(
                                    role = ProfileRole.CHILD,
                                    name = childName.trim(),
                                    age = childAge.toIntOrNull() ?: 10,
                                    avatar = childAvatar,
                                    blockedApps = DEFAULT_BLOCKED
                                )
                                createdProfileIds.add(id)
                                addedChildren.add(childName.trim())
                                childName = ""; childAge = ""
                            }
                        },
                        enabled = childName.isNotBlank() && childAge.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("+ Add This Child") }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { step = 3 },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                    ) {
                        Text(
                            if (addedChildren.isEmpty()) "Continue Without Children" else "Continue (${addedChildren.size})",
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                    }
                }
            }

            3 -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Text("Blocked Apps", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Applied to everyone. Customize per profile later.", color = Slate400, fontSize = 12.sp)
                    Spacer(Modifier.height(12.dp))
                    listOf("Instagram", "YouTube", "TikTok", "Snapchat").forEach { app ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
                            Icon(Icons.Filled.Check, null, tint = Emerald400, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(app, fontSize = 16.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { step = 4 },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                    ) {
                        Text("Continue", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                    }
                }
            }

            4 -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Text("Usage Access", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "LearnGate needs Usage Access to detect when blocked apps open.",
                        color = Slate400,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    val granted = usageGranted || hasUsageStatsPermission(context)
                    if (!granted) {
                        OutlinedButton(
                            onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Grant Usage Access") }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { usageGranted = hasUsageStatsPermission(context) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("I Granted Usage Access") }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Check, null, tint = Emerald400, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Usage access is active", color = Emerald400, fontSize = 14.sp)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                prefs.setAccountType(AccountType.FAMILY)
                                prefs.setChildOnboarded(true)
                                prefs.setSetupDone(true)
                                onComplete()
                            }
                        },
                        enabled = granted,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald400)
                    ) {
                        Text("Finish Setup", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun NameAgeAvatar(
    name: String, onName: (String) -> Unit,
    age: String, onAge: (String) -> Unit,
    avatar: String, onAvatar: (String) -> Unit
) {
    OutlinedTextField(
        value = name,
        onValueChange = { if (it.length <= 24) onName(it) },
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
        value = age,
        onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 2) onAge(it) },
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
    Text("Avatar", color = Slate400, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PrefsManager.AVATARS.forEach { a ->
            val selected = a == avatar
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (selected) Indigo400.copy(alpha = 0.3f) else Slate400.copy(alpha = 0.1f))
                    .border(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) Indigo400 else Slate400.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
                    .clickable { onAvatar(a) },
                contentAlignment = Alignment.Center
            ) { Text(a, fontSize = 22.sp) }
        }
    }
}

@Composable
private fun PinField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) onChange(it) },
        label = { Text(label) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Indigo400,
            unfocusedBorderColor = Slate400
        )
    )
}
