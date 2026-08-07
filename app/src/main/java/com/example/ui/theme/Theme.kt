package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = TimberAmber,
    onSecondary = Color.White,
    secondaryContainer = AmberContainer,
    onSecondaryContainer = DarkWalnut,
    tertiary = EarthySage,
    onTertiary = Color.White,
    tertiaryContainer = SageContainer,
    background = CreamBackground,
    onBackground = DarkWalnut,
    surface = WarmParchment,
    onSurface = DarkWalnut,
    surfaceVariant = Color(0xFFF4ECE4),
    onSurfaceVariant = SoftGrayText,
    outline = WarmCardBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = DarkWalnut,
    primaryContainer = Color(0xFF5A2A1A),
    onPrimaryContainer = TerracottaContainer,
    secondary = Color(0xFFE2984A),
    secondaryContainer = Color(0xFF4A3010),
    tertiary = Color(0xFF7B9E84),
    background = Color(0xFF1B1714),
    onBackground = Color(0xFFEDE7E1),
    surface = Color(0xFF241F1B),
    onSurface = Color(0xFFEDE7E1),
    surfaceVariant = Color(0xFF332B25),
    onSurfaceVariant = Color(0xFFC0B6AD),
    outline = Color(0xFF4A4038)
)

@Composable
fun ArtisanMarketTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Use intentional theme for craft aesthetic
    content: @Composable () -> Unit
) {
    val colorScheme = when {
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
        content = content
    )
}
