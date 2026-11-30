package com.yapp.plus.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
    darkColorScheme(
        primary = Purple80,
        secondary = PurpleGrey80,
        tertiary = Pink80,
    )

private val LightColorScheme =
    lightColorScheme(
        primary = YappColor.brand,
        onPrimary = YappColor.white,
        primaryContainer = YappColor.brandWeak,
        onPrimaryContainer = YappColor.brandContrast,
        secondary = YappColor.neutralSolid,
        onSecondary = YappColor.white,
        secondaryContainer = YappColor.backgroundBasement,
        onSecondaryContainer = YappColor.foregroundNeutral,
        tertiary = YappColor.brandContrast,
        onTertiary = YappColor.white,
        tertiaryContainer = YappColor.brandWeakSurface,
        onTertiaryContainer = YappColor.brandContrast,
        background = YappColor.backgroundCanvas,
        onBackground = YappColor.foregroundNeutral,
        surface = YappColor.white,
        onSurface = YappColor.foregroundNeutral,
        surfaceTint = YappColor.brand,
        surfaceDim = YappColor.backgroundBasement,
        surfaceBright = YappColor.white,
        surfaceContainerLowest = YappColor.white,
        surfaceContainerLow = YappColor.layerFill,
        surfaceContainer = YappColor.backgroundBasement,
        surfaceContainerHigh = YappColor.backgroundBasement,
        surfaceContainerHighest = YappColor.strokeNeutralWeak,
        surfaceVariant = YappColor.layerFill,
        onSurfaceVariant = YappColor.foregroundMuted,
        outline = YappColor.strokeNeutralWeak,
        outlineVariant = YappColor.strokeNeutralWeak,
        inverseSurface = YappColor.neutralSolid,
        inverseOnSurface = YappColor.white,
        inversePrimary = YappColor.brandWeak,
        error = YappColor.critical,
        onError = YappColor.white,
        errorContainer = YappColor.criticalWeak,
        onErrorContainer = YappColor.critical,
        scrim = YappColor.black,
    )

@Composable
fun YappTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
