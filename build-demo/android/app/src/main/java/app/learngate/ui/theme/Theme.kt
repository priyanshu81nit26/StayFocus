package app.learngate.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val Slate900 = Color(0xFF111111)
val Slate800 = Color(0xFF1F1F1F)
val Slate700 = Color(0xFFE6E6E6)
val Slate600 = Color(0xFF737373)
val Slate400 = Color(0xFF6B7280)
val Slate200 = Color(0xFFF1F1F1)
val Slate50 = Color(0xFFFFFFFF)

val Indigo500 = Color(0xFF000000)
val Indigo400 = Color(0xFF111111)
val Indigo300 = Color(0xFF2E2E2E)
val Indigo200 = Color(0xFFEDEDED)

val Emerald500 = Color(0xFF10B981)
val Emerald400 = Color(0xFF34D399)

val Rose500 = Color(0xFFF43F5E)
val Rose400 = Color(0xFFFB7185)

val Amber500 = Color(0xFFF59E0B)
val Amber400 = Color(0xFFFBBF24)

val GlassWhite = Color(0xEFFFFFFF)
val GlassBorder = Color(0xFFE5E7EB)

private val LearnGateColorScheme = lightColorScheme(
    primary = Indigo400,
    onPrimary = Slate50,
    primaryContainer = Indigo500,
    onPrimaryContainer = Indigo200,
    secondary = Emerald400,
    onSecondary = Slate900,
    secondaryContainer = Emerald500,
    tertiary = Amber400,
    onTertiary = Slate900,
    background = Color(0xFFF7F7F5),
    onBackground = Slate900,
    surface = Slate50,
    onSurface = Slate900,
    surfaceVariant = Slate700,
    onSurfaceVariant = Slate400,
    error = Rose500,
    onError = Slate50,
    outline = Slate600,
    outlineVariant = GlassBorder,
)

private val LearnGateShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(12.dp),
)

@Composable
fun LearnGateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LearnGateColorScheme,
        shapes = LearnGateShapes,
        content = content,
    )
}
