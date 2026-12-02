package com.example.proj_soundvault.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = ClassicBlue300,
    onPrimary = ClassicBlue700,
    primaryContainer = ClassicBlue500,
    onPrimaryContainer = Color.White,
    secondary = ClassicBlue200,
    onSecondary = ClassicBlue700,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = ClassicBlue100,
    tertiary = TertiaryBrass,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = OutlineMedium,
    outlineVariant = NavDarkBorder,
    error = Color(0xFFFCA5A5)
)

private val LightColorScheme = lightColorScheme(
    primary = ClassicBlue500,
    onPrimary = Color.White,
    primaryContainer = ClassicBlue100,
    onPrimaryContainer = ClassicBlue700,
    secondary = SecondarySlate,
    onSecondary = Color.White,
    secondaryContainer = ClassicBlue50,
    onSecondaryContainer = ClassicBlue700,
    tertiary = TertiaryBrass,
    onTertiary = Color.White,
    background = IceBackground,
    onBackground = InkDark,
    surface = SurfaceWhite,
    onSurface = InkDark,
    surfaceVariant = ClassicBlue50,
    onSurfaceVariant = SlateText,
    outline = OutlineMedium,
    outlineVariant = OutlineSoft,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorSoftBg,
    onErrorContainer = ErrorRed
)

@Composable
fun Proj_SoundVaultTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dimatikan secara default agar palet Pantone 19-4052 Classic Blue konsisten di Android 12+
    dynamicColor: Boolean = false,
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
