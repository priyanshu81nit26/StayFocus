package app.learngate.ui.screens.profile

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
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.learngate.data.FamilyProfile
import app.learngate.data.PrefsManager
import app.learngate.data.ProfileRole
import app.learngate.ui.components.PremiumActionSurface
import app.learngate.ui.theme.Amber400
import app.learngate.ui.theme.Emerald400
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Slate400
import coil.compose.AsyncImage

@Composable
fun ProfileSelectScreen(
    prefs: PrefsManager,
    onSelectProfile: (String) -> Unit
) {
    val profiles by prefs.profiles.collectAsState(initial = emptyList())
    val parents = profiles.filter { it.role == ProfileRole.PARENT }
    val children = profiles.filter { it.role == ProfileRole.CHILD }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Text("Who's using this device?", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Select your profile to continue", color = Slate400, fontSize = 14.sp)
        Spacer(Modifier.height(28.dp))

        if (parents.isNotEmpty()) {
            SectionLabel("Parents", parents.size)
            Spacer(Modifier.height(12.dp))
            parents.forEach { profile ->
                ProfileTile(profile = profile, accent = Indigo400, onClick = { onSelectProfile(profile.id) })
            }
            Spacer(Modifier.height(20.dp))
        }

        if (children.isNotEmpty()) {
            SectionLabel("Children", children.size)
            Spacer(Modifier.height(12.dp))
            children.forEach { profile ->
                ProfileTile(profile = profile, accent = Emerald400, onClick = { onSelectProfile(profile.id) })
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SectionLabel(label: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text("$count", color = Slate400, fontSize = 13.sp)
    }
}

@Composable
private fun ProfileTile(
    profile: FamilyProfile,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    PremiumActionSurface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        accentColor = accent,
        onClick = onClick
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            ProfileAvatar(photoUri = profile.photoUri, avatar = profile.avatar, accent = accent)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    profile.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${if (profile.isParent) "Parent" else "Child"} \u2022 Age ${profile.age}",
                    color = Slate400,
                    fontSize = 12.sp
                )
            }
            Icon(
                if (profile.hasLock) Icons.Filled.Lock else Icons.Filled.LockOpen,
                contentDescription = null,
                tint = if (profile.hasLock) accent else Amber400,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ProfileAvatar(
    photoUri: String,
    avatar: String,
    accent: androidx.compose.ui.graphics.Color
) {
    if (photoUri.isNotBlank()) {
        AsyncImage(
            model = photoUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(52.dp).clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text(avatar.ifBlank { PrefsManager.AVATARS[0] }, fontSize = 26.sp)
        }
    }
}
