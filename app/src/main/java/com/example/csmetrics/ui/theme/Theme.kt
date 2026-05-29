package com.example.csmetrics.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier


private val DarkColorScheme = darkColorScheme(
    background = CsBackgroundPrimary,
    surface = CsBackgroundSecondary,

    primary = CsPrem_Red,

    outline = CsInputBorder,
    outlineVariant = CsTextSecondary,

    onBackground = CsTextPrimary,
    onSurface = CsTextPrimary,
    onSurfaceVariant = CsTextSecondary,

    error = CsFailure,
    tertiary = CsSuccess
)

@Composable
fun CSMETRICSTheme(
    content: @Composable () -> Unit
)
{
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}