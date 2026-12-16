package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PariPartyColorScheme = darkColorScheme(
    primary = RoyalPurple,
    onPrimary = PureWhite,
    primaryContainer = MidnightSurfaceElevated,
    onPrimaryContainer = LavenderMist,
    secondary = ChampagneGold,
    onSecondary = MidnightObsidian,
    secondaryContainer = GoldDark,
    onSecondaryContainer = GoldLight,
    tertiary = NeonMagenta,
    onTertiary = PureWhite,
    background = MidnightVoid,
    onBackground = PureWhite,
    surface = MidnightSurface,
    onSurface = PureWhite,
    surfaceVariant = MidnightSurfaceElevated,
    onSurfaceVariant = MutedLilac,
    outline = SoftBorder,
    error = CrimsonAlert,
    onError = PureWhite
)

private val PariPartyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun PariPartyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PariPartyColorScheme,
        typography = PariPartyTypography,
        shapes = PariPartyShapes,
        content = content
    )
}
