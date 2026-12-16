package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val TawbahDarkColorScheme = darkColorScheme(
    primary = MintSage,
    onPrimary = ObsidianEmerald,
    primaryContainer = DeepEmeraldContainer,
    onPrimaryContainer = AlabasterInk,
    secondary = GoldMoonlight,
    onSecondary = ObsidianEmerald,
    secondaryContainer = GoldDarkContainer,
    onSecondaryContainer = GoldMoonlight,
    tertiary = MintSage,
    onTertiary = ObsidianEmerald,
    background = ObsidianEmerald,
    onBackground = AlabasterInk,
    surface = ObsidianEmerald,
    onSurface = AlabasterInk,
    surfaceVariant = NightMossCard,
    onSurfaceVariant = MutedSageInk,
    surfaceContainerLow = NightMossCard,
    surfaceContainer = NightMossCard,
    surfaceContainerHigh = NightMossElevated,
    outline = HairlineDark,
    outlineVariant = HairlineDark,
    error = RoseNight,
    onError = ObsidianEmerald,
    errorContainer = RoseNightContainer,
    onErrorContainer = RoseNight
)

private val TawbahLightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = SageSoftContainer,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldSoftContainer,
    onSecondaryContainer = InkCharcoal,
    tertiary = SageMuted,
    onTertiary = Color.White,
    background = AlabasterSurface,
    onBackground = InkCharcoal,
    surface = AlabasterSurface,
    onSurface = InkCharcoal,
    surfaceVariant = LinenCard,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = LinenCard,
    surfaceContainer = LinenCard,
    surfaceContainerHigh = LinenElevated,
    outline = HairlineLight,
    outlineVariant = HairlineLight,
    error = RoseGentle,
    onError = Color.White,
    errorContainer = RoseSoftContainer,
    onErrorContainer = RoseGentle
)

val TawbahShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun TawbahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> TawbahDarkColorScheme
        else -> TawbahLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = TawbahShapes,
        content = content
    )
}
