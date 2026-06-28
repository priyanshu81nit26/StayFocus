package app.learngate.ui.screens.setup

import android.app.AppOpsManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import app.learngate.service.LearnGateDeviceAdmin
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import app.learngate.ui.components.GlassCard
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Slate400
import kotlinx.coroutines.launch

@Composable
fun SetupScreen(
    onSetupComplete: () -> Unit,
    onLogout: () -> Unit = {},
    viewModel: SetupViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var step by remember { mutableIntStateOf(0) }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var childName by remember { mutableStateOf("") }
    var childAge by remember { mutableStateOf("") }
    var usageAccessGranted by remember { mutableStateOf(hasUsageStatsPermission(context)) }

    val steps = listOf("PIN", "Child", "Apps", "Permissions", "Protection")
    val progress = (step + 1).toFloat() / steps.size

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))

        Text("Setup", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Step ${step + 1} of ${steps.size}: ${steps[step]}", color = Slate400, fontSize = 14.sp)

        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = {
                    if (step > 0) {
                        step -= 1
                    } else {
                        scope.launch {
                            viewModel.logout()
                            onLogout()
                        }
                    }
                },
                modifier = Modifier.height(38.dp)
            ) {
                Icon(
                    Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Back", fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(16.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = Indigo400
        )

        Spacer(Modifier.height(32.dp))

        when (step) {
            0 -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, null, tint = Indigo400, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Set Parent PIN", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("This PIN protects settings from your child", color = Slate400, fontSize = 13.sp)
                    Spacer(Modifier.height(20.dp))
                    OutlinedTextField(
                        value = pin, onValueChange = { if (it.length <= 6) pin = it },
                        label = { Text("PIN (4-6 digits)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Indigo400,
                            unfocusedBorderColor = Slate400
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = confirmPin, onValueChange = { if (it.length <= 6) confirmPin = it },
                        label = { Text("Confirm PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Indigo400,
                            unfocusedBorderColor = Slate400
                        )
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { scope.launch { viewModel.setPin(pin); step = 1 } },
                        enabled = pin.length >= 4 && pin == confirmPin,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                    ) { Text("Continue", fontWeight = FontWeight.SemiBold) }
                }
            }

            1 -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Person, null, tint = Indigo400, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Add Children", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Add each child who will use this device", color = Slate400, fontSize = 13.sp)

                    if (viewModel.addedChildren.isNotEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        viewModel.addedChildren.forEach { child ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Check, null, tint = Emerald400, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("${child.name}, age ${child.age}", color = Emerald400, fontSize = 14.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = childName,
                        onValueChange = { childName = it },
                        label = { Text("Child's Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Indigo400,
                            unfocusedBorderColor = Slate400
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = childAge,
                        onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 2) childAge = it },
                        label = { Text("Age") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Indigo400,
                            unfocusedBorderColor = Slate400
                        )
                    )
                    Spacer(Modifier.height(20.dp))
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                viewModel.addChild(childName.trim(), childAge.toIntOrNull() ?: 10)
                                childName = ""
                                childAge = ""
                            }
                        },
                        enabled = childName.isNotBlank() && childAge.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("+ Add This Child", fontWeight = FontWeight.SemiBold) }
                }
                if (viewModel.addedChildren.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { step = 2 },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                    ) {
                        Text(
                            "Continue (${viewModel.addedChildren.size} child${if (viewModel.addedChildren.size > 1) "ren" else ""})",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            2 -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Apps, null, tint = Indigo400, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Block Apps", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Default apps are pre-selected. You can change these later.",
                        color = Slate400,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    val defaults = listOf("Instagram", "YouTube", "TikTok", "Snapchat")
                    defaults.forEach { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Check, null, tint = Emerald400, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(app, fontSize = 16.sp)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = { scope.launch { viewModel.setDefaultBlockedApps(); step = 3 } },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                    ) { Text("Continue with defaults", fontWeight = FontWeight.SemiBold) }
                }
            }

            3 -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Security, null, tint = Indigo400, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Permissions", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "LearnGate needs Usage Access permission to detect when blocked apps are opened. This is used solely for educational gating purposes.",
                        color = Slate400,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(20.dp))
                    val hasPermission = usageAccessGranted || hasUsageStatsPermission(context)
                    if (!hasPermission) {
                        OutlinedButton(
                            onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Grant Usage Access") }
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { usageAccessGranted = hasUsageStatsPermission(context) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("I Granted Usage Access") }
                        Spacer(Modifier.height(12.dp))
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Check, null, tint = Emerald400, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Usage access is active", color = Emerald400, fontSize = 14.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                    Button(
                        onClick = { step = 4 },
                        enabled = hasPermission,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                    ) { Text("Continue", fontWeight = FontWeight.SemiBold) }
                }
            }

            4 -> GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Security, null, tint = Indigo400, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Tamper Protection", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Enable Device Admin to prevent your child from uninstalling LearnGate. This is strongly recommended.",
                        color = Slate400,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(20.dp))

                    val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
                    val adminComponent = ComponentName(context, LearnGateDeviceAdmin::class.java)
                    val isAdmin = dpm.isAdminActive(adminComponent)

                    if (!isAdmin) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                                    putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                                    putExtra(
                                        DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                                        "LearnGate needs Device Admin to prevent uninstall by your child."
                                    )
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Enable Tamper Protection") }
                        Spacer(Modifier.height(12.dp))
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Check, null, tint = Emerald400, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tamper protection is active", color = Emerald400, fontSize = 14.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    Button(
                        onClick = { scope.launch { viewModel.completeSetup(); onSetupComplete() } },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald400)
                    ) { Text("Finish Setup", fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

fun hasUsageStatsPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = appOps.unsafeCheckOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        context.packageName
    )
    return mode == AppOpsManager.MODE_ALLOWED
}
