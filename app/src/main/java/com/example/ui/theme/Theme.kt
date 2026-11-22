package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MeshDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF021F1A),
    primaryContainer = Color(0xFF003D35),
    onPrimaryContainer = NeonCyan,
    secondary = CyberGreen,
    onSecondary = Color(0xFF042100),
    secondaryContainer = Color(0xFF0D3306),
    onSecondaryContainer = CyberGreen,
    tertiary = ElectricAzure,
    onTertiary = Color(0xFF001E2B),
    tertiaryContainer = Color(0xFF003549),
    onTertiaryContainer = ElectricAzure,
    background = MeshObsidian,
    onBackground = TextIce,
    surface = MeshMidnight,
    onSurface = TextIce,
    surfaceVariant = MeshSurfaceElevated,
    onSurfaceVariant = TextMuted,
    surfaceContainerLow = MeshMidnight,
    surfaceContainer = MeshSurfaceElevated,
    surfaceContainerHigh = MeshSurfaceGlass,
    outline = MeshBorderSubtle,
    outlineVariant = Color(0xFF1A283D),
    error = AlertCoral,
    onError = Color(0xFF2B000B),
    errorContainer = Color(0xFF470817),
    onErrorContainer = Color(0xFFFFB3C1)
)

private val MeshShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun P2PMeshTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MeshDarkColorScheme,
        typography = MeshTypography,
        shapes = MeshShapes,
        content = content
    )
}
