package com.takohi.sanctuary.ui.theme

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

// Vert sauge historique de Sanctuary (#5c7a6d), décliné en Material 3.
private val Light = lightColorScheme(
    primary = Color(0xFF3F6B5B), onPrimary = Color.White,
    primaryContainer = Color(0xFFC2EBD9), onPrimaryContainer = Color(0xFF002118),
    secondary = Color(0xFF4C6359), secondaryContainer = Color(0xFFCFE9DC),
    tertiary = Color(0xFF3F6375), tertiaryContainer = Color(0xFFC3E8FD),
    error = Color(0xFFBA1A1A), errorContainer = Color(0xFFFFDAD6),
    background = Color(0xFFF6FBF7), surface = Color(0xFFF6FBF7),
)
private val Dark = darkColorScheme(
    primary = Color(0xFFA7D0BE), onPrimary = Color(0xFF0E3829),
    primaryContainer = Color(0xFF265143), onPrimaryContainer = Color(0xFFC2EBD9),
    secondary = Color(0xFFB3CCC0), secondaryContainer = Color(0xFF354B42),
    tertiary = Color(0xFFA8CBE0), tertiaryContainer = Color(0xFF264B5C),
    error = Color(0xFFFFB4AB), errorContainer = Color(0xFF93000A),
    background = Color(0xFF0F1512), surface = Color(0xFF0F1512),
)

@Composable
fun SanctuaryTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val ctx = LocalContext.current
    val scheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        dark -> Dark
        else -> Light
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
