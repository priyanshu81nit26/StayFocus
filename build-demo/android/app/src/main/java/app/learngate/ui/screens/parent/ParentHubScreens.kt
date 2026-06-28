package app.learngate.ui.screens.parent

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.FamilyProfile
import app.learngate.data.PrefsManager
import app.learngate.data.ProfileRole
import app.learngate.ui.components.GlassSurface
import app.learngate.ui.components.PremiumActionSurface
import app.learngate.ui.theme.Amber400
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Slate400
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun ParentHubScreen(
    prefs: PrefsManager,
    onMyDashboard: () -> Unit,
    onManageChildren: () -> Unit,
    onBack: () -> Unit
) {
    val name by prefs.childNameLocal.collectAsState(initial = "")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack, modifier = Modifier.height(36.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(4.dp))
                Text("Back", fontSize = 13.sp)
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text("Welcome, ${name.ifBlank { "Parent" }}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("What would you like to do?", color = Slate400, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(28.dp))

        HubCard(
            title = "My Dashboard",
            subtitle = "Your analytics, blocked apps and progress",
            icon = Icons.Filled.Dashboard,
            accent = Indigo400,
            onClick = onMyDashboard
        )
        Spacer(Modifier.height(16.dp))
        HubCard(
            title = "Manage Family",
            subtitle = "Customize a child or view another parent's data",
            icon = Icons.Filled.ChildCare,
            accent = Emerald400,
            onClick = onManageChildren
        )
    }
}

@Composable
fun ChildManageListScreen(
    prefs: PrefsManager,
    onSelectChild: (String) -> Unit,
    onBack: () -> Unit
) {
    val profiles by prefs.profiles.collectAsState(initial = emptyList())
    val activeId by prefs.childId.collectAsState(initial = "")
    val manageableProfiles = profiles.filter { it.id != activeId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack, modifier = Modifier.height(36.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(4.dp))
                Text("Back", fontSize = 13.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text("Select Profile", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))

        if (manageableProfiles.isEmpty()) {
            GlassSurface(modifier = Modifier.fillMaxWidth(), innerPadding = 16.dp) {
                Text("No other family profiles yet.", color = Slate400, fontSize = 14.sp)
            }
        }
        manageableProfiles.forEach { child ->
            PremiumActionSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                accentColor = Emerald400,
                onClick = { onSelectChild(child.id) }
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    ChildThumb(child)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(child.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${if (child.role == ProfileRole.PARENT) "Parent" else "Child"} - Age ${child.age} - Level ${child.level} - ${child.blockedApps.size} apps",
                            color = Slate400,
                            fontSize = 12.sp
                        )
                    }
                    Text("Open", color = Emerald400, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ChildManageScreen(
    prefs: PrefsManager,
    childId: String,
    onCustomize: () -> Unit,
    onAnalytics: () -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var child by remember { mutableStateOf<FamilyProfile?>(null) }
    LaunchedEffect(childId) { child = prefs.getProfile(childId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onBack, modifier = Modifier.height(36.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(4.dp))
                Text("Back", fontSize = 13.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text(child?.name ?: "Child", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Opening this profile activates it so you can edit settings or review analytics.",
            color = Slate400,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(24.dp))

        HubCard(
            title = "Customize Settings",
            subtitle = "Blocked apps, puzzle rules, budget, lock",
            icon = Icons.Filled.Tune,
            accent = Indigo400,
            onClick = {
                scope.launch {
                    prefs.switchActiveProfile(childId)
                    onCustomize()
                }
            }
        )
        Spacer(Modifier.height(16.dp))
        HubCard(
            title = "View Analytics",
            subtitle = "Score, streak, leaderboard, telemetry",
            icon = Icons.Filled.BarChart,
            accent = Amber400,
            onClick = {
                scope.launch {
                    prefs.switchActiveProfile(childId)
                    onAnalytics()
                }
            }
        )
    }
}

@Composable
private fun HubCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    PremiumActionSurface(
        modifier = Modifier.fillMaxWidth(),
        accentColor = accent,
        selected = true,
        onClick = onClick
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Slate400, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ChildThumb(child: FamilyProfile) {
    if (child.photoUri.isNotBlank()) {
        AsyncImage(
            model = child.photoUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(48.dp).clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Emerald400.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text(child.avatar.ifBlank { PrefsManager.AVATARS[0] }, fontSize = 24.sp)
        }
    }
}
