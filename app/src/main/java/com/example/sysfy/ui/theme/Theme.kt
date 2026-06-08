package com.example.sysfy.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlueDark,
    onPrimary = PrimaryBlue,
    primaryContainer = PrimaryBlue.copy(alpha = 0.3f),
    onPrimaryContainer = PrimaryBlueDark,
    
    tertiary = SuccessTealDark,
    onTertiary = Color.Black,
    tertiaryContainer = SuccessTeal.copy(alpha = 0.3f),
    onTertiaryContainer = SuccessTealDark,
    
    error = FeedbackOrangeDark,
    onError = Color.Black,
    errorContainer = FeedbackOrange.copy(alpha = 0.3f),
    onErrorContainer = FeedbackOrangeDark,
    
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = Color(0xFF2C2C2C),
    onSurfaceVariant = TextSecondaryDark,
    
    outline = OutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = PrimaryBlue.copy(alpha = 0.1f),
    onPrimaryContainer = PrimaryBlue,
    
    // Mapping Success to Tertiary for standard M3 compliance
    tertiary = SuccessTeal,
    onTertiary = Color.White,
    tertiaryContainer = SuccessTealLight,
    onTertiaryContainer = SuccessTeal,
    
    error = FeedbackOrange,
    onError = Color.White,
    errorContainer = FeedbackOrangeLight,
    onErrorContainer = FeedbackOrange,
    
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = TextSecondaryLight,
    
    outline = OutlineLight
)

@Composable
fun SysfyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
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
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}