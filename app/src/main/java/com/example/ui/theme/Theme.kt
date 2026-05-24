package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SultanColorScheme = darkColorScheme(
    primary = SultanRed,
    onPrimary = PureWhite,
    primaryContainer = SultanRedDark,
    onPrimaryContainer = PureWhite,
    secondary = RedAccent,
    onSecondary = PureWhite,
    background = DarkPremiumBg,
    onBackground = PureWhite,
    surface = DarkDeepSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkMutedSurface,
    onSurfaceVariant = MutedText,
    outline = BorderGray,
    error = RedAccent,
    onError = PureWhite
)

@Composable
fun SultanMobileTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SultanColorScheme,
        typography = Typography,
        content = content
    )
}
