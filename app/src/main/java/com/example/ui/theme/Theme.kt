package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BattleArenaLightColorScheme = lightColorScheme(
    primary = ArenaOrange,
    onPrimary = Color.White,
    primaryContainer = ArenaOrangeSoft,
    onPrimaryContainer = ArenaOrangeDark,
    secondary = ArenaGreen,
    onSecondary = Color.White,
    secondaryContainer = ArenaGreenSoft,
    onSecondaryContainer = ArenaGreenDark,
    tertiary = ArenaBlue,
    onTertiary = Color.White,
    background = ArenaBackground,
    onBackground = ArenaTextPrimary,
    surface = ArenaSurface,
    onSurface = ArenaTextPrimary,
    surfaceVariant = ArenaSurfaceMuted,
    onSurfaceVariant = ArenaTextSecondary,
    outline = ArenaBorder,
    error = ArenaLiveRed,
    onError = Color.White
)

private val BattleArenaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun BattleArenaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BattleArenaLightColorScheme,
        typography = Typography,
        shapes = BattleArenaShapes,
        content = content
    )
}
