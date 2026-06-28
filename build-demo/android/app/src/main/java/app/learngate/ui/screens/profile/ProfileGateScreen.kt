package app.learngate.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.FamilyProfile
import app.learngate.data.LockType
import app.learngate.data.PrefsManager
import app.learngate.data.ProfileLock
import app.learngate.data.ProfileRole
import app.learngate.ui.components.GlassCard
import app.learngate.ui.components.PatternLockView
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Rose400
import app.learngate.ui.theme.Slate400
import kotlinx.coroutines.launch

@Composable
fun ProfileGateScreen(
    prefs: PrefsManager,
    profileId: String,
    onUnlocked: (ProfileRole) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var profile by remember { mutableStateOf<FamilyProfile?>(null) }

    LaunchedEffectProfile(profileId) { profile = prefs.getProfile(profileId) }

    val current = profile
    if (current == null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Loading profile...", color = Slate400)
        }
        return
    }

    if (current.hasLock) {
        VerifyLock(
            prefs = prefs,
            profile = current,
            onUnlocked = onUnlocked,
            onBack = onBack
        )
    } else {
        CreateLock(
            prefs = prefs,
            profile = current,
            onCreated = {
                scope.launch {
                    prefs.switchActiveProfile(current.id)
                    onUnlocked(current.role)
                }
            },
            onBack = onBack
        )
    }
}

@Composable
private fun VerifyLock(
    prefs: PrefsManager,
    profile: FamilyProfile,
    onUnlocked: (ProfileRole) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var resetSignal by remember { mutableIntStateOf(0) }
    var overrideMode by remember { mutableStateOf(false) }

    fun unlock() {
        scope.launch {
            prefs.switchActiveProfile(profile.id)
            onUnlocked(profile.role)
        }
    }

    GateScaffold(title = "Enter ${profile.name}", subtitle = "Verify to open this profile", onBack = onBack) {
        if (overrideMode) {
            Text("Parent override", color = Indigo400, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            PinField(value = pin, onChange = { pin = it; error = "" }, label = "Parent PIN")
            if (error.isNotBlank()) ErrorText(error)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    scope.launch {
                        if (prefs.verifyParentOverride(pin)) unlock()
                        else { error = "Incorrect parent PIN"; pin = "" }
                    }
                },
                enabled = pin.length >= 4,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
            ) { Text("Unlock", fontWeight = FontWeight.SemiBold) }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { overrideMode = false; pin = ""; error = "" }) {
                Text("Back to ${profile.name}'s lock", color = Slate400)
            }
        } else when (profile.lockType) {
            LockType.PATTERN -> {
                Text("Draw your pattern", color = Slate400)
                Spacer(Modifier.height(16.dp))
                PatternLockView(
                    modifier = Modifier.fillMaxWidth(),
                    resetSignal = resetSignal,
                    onPatternComplete = { dots ->
                        scope.launch {
                            val ok = prefs.verifyProfileLock(profile.id, ProfileLock.encodePattern(dots))
                            if (ok) unlock() else { error = "Wrong pattern"; resetSignal++ }
                        }
                    }
                )
                if (error.isNotBlank()) ErrorText(error)
            }
            else -> {
                PinField(value = pin, onChange = { pin = it; error = "" }, label = "PIN")
                if (error.isNotBlank()) ErrorText(error)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        scope.launch {
                            if (prefs.verifyProfileLock(profile.id, pin)) unlock()
                            else { error = "Incorrect PIN"; pin = "" }
                        }
                    },
                    enabled = pin.length >= 4,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                ) { Text("Unlock", fontWeight = FontWeight.SemiBold) }
            }
        }

        if (!overrideMode) {
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = { overrideMode = true; error = "" }) {
                Text("Parent override", color = Indigo400, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun CreateLock(
    prefs: PrefsManager,
    profile: FamilyProfile,
    onCreated: () -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var method by remember { mutableStateOf<LockType?>(null) }
    var firstPattern by remember { mutableStateOf<List<Int>?>(null) }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var resetSignal by remember { mutableIntStateOf(0) }

    GateScaffold(
        title = "Set up ${profile.name}",
        subtitle = "Create a lock for this profile",
        onBack = onBack
    ) {
        when (method) {
            null -> {
                Text("Choose a lock method", color = Slate400)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { method = LockType.PATTERN },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                ) { Text("Pattern Lock", fontWeight = FontWeight.SemiBold) }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { method = LockType.PIN },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Numeric PIN") }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Tip: face/fingerprint can be enabled later for young children.",
                    color = Slate400,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
            LockType.PATTERN -> {
                Text(
                    if (firstPattern == null) "Draw a new pattern" else "Draw it again to confirm",
                    color = Slate400
                )
                Spacer(Modifier.height(16.dp))
                PatternLockView(
                    modifier = Modifier.fillMaxWidth(),
                    resetSignal = resetSignal,
                    onPatternComplete = { dots ->
                        if (dots.size < ProfileLock.PATTERN_MIN_DOTS) {
                            error = "Use at least ${ProfileLock.PATTERN_MIN_DOTS} dots"
                            resetSignal++
                            return@PatternLockView
                        }
                        val first = firstPattern
                        if (first == null) {
                            firstPattern = dots
                            error = ""
                            resetSignal++
                        } else if (first == dots) {
                            scope.launch {
                                prefs.setProfileLock(
                                    profile.id,
                                    LockType.PATTERN,
                                    ProfileLock.encodePattern(dots)
                                )
                                onCreated()
                            }
                        } else {
                            error = "Patterns didn't match, start over"
                            firstPattern = null
                            resetSignal++
                        }
                    }
                )
                if (error.isNotBlank()) ErrorText(error)
            }
            else -> {
                PinField(value = pin, onChange = { pin = it; error = "" }, label = "New PIN (4-6 digits)")
                Spacer(Modifier.height(10.dp))
                PinField(value = confirmPin, onChange = { confirmPin = it; error = "" }, label = "Confirm PIN")
                if (error.isNotBlank()) ErrorText(error)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (pin.length < 4 || pin != confirmPin) {
                            error = "PINs must match and be 4-6 digits"
                        } else {
                            scope.launch {
                                prefs.setProfileLock(profile.id, LockType.PIN, pin)
                                onCreated()
                            }
                        }
                    },
                    enabled = pin.length >= 4 && pin == confirmPin,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald400)
                ) { Text("Save Lock", fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
private fun GateScaffold(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp)
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.height(36.dp),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(4.dp))
                Text("Back", fontSize = 13.sp)
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Slate400, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(24.dp))
        Icon(Icons.Filled.Lock, null, tint = Indigo400, modifier = Modifier.size(48.dp).padding(start = 8.dp))
        Spacer(Modifier.height(16.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                content()
            }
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
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Indigo400,
            unfocusedBorderColor = Slate400
        )
    )
}

@Composable
private fun ErrorText(text: String) {
    Spacer(Modifier.height(8.dp))
    Text(text, color = Rose400, fontSize = 13.sp, textAlign = TextAlign.Center)
}

@Composable
private fun LaunchedEffectProfile(key: Any?, block: suspend () -> Unit) {
    androidx.compose.runtime.LaunchedEffect(key) { block() }
}
