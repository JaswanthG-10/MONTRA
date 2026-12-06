package com.montra.app.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val MontraDisplayFont = FontFamily.SansSerif
val MontraBodyFont = FontFamily.SansSerif

val MontraTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = MontraDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = MontraDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = MontraDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    )
)

val TabularTimerStyle = TextStyle(
    fontFamily = MontraDisplayFont,
    fontWeight = FontWeight.SemiBold,
    fontSize = 44.sp,
    lineHeight = 52.sp,
    fontFeatureSettings = "tnum"
)

@Composable
fun MontraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentKey: String = "eucalyptus",
    content: @Composable () -> Unit
) {
    val accent = MontraAccents.resolve(accentKey)
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accent.primaryDark,
            onPrimary = MontraColors.ObsidianBackground,
            primaryContainer = Color(0xFF243B32),
            onPrimaryContainer = MontraColors.MistPrimary,
            secondary = MontraColors.Terracotta,
            secondaryContainer = Color(0xFF2A3530),
            onSecondaryContainer = MontraColors.MistPrimary,
            background = MontraColors.ObsidianBackground,
            onBackground = MontraColors.MistPrimary,
            surface = MontraColors.ObsidianSurface,
            onSurface = MontraColors.MistPrimary,
            surfaceVariant = MontraColors.ObsidianSurfaceVariant,
            onSurfaceVariant = MontraColors.MistSecondary,
            surfaceContainer = Color(0xFF1E2622),
            surfaceContainerLow = MontraColors.ObsidianSurface,
            surfaceContainerHigh = MontraColors.ObsidianSurfaceVariant,
            outline = MontraColors.OutlineDark
        )
    } else {
        lightColorScheme(
            primary = accent.primaryLight,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE0ECE7),
            onPrimaryContainer = MontraColors.InkPrimary,
            secondary = MontraColors.Terracotta,
            secondaryContainer = Color(0xFFE7EDE9),
            onSecondaryContainer = MontraColors.InkPrimary,
            background = MontraColors.LinenBackground,
            onBackground = MontraColors.InkPrimary,
            surface = MontraColors.LinenSurface,
            onSurface = MontraColors.InkPrimary,
            surfaceVariant = MontraColors.LinenSurfaceVariant,
            onSurfaceVariant = MontraColors.InkSecondary,
            surfaceContainer = Color(0xFFF3EFE8),
            surfaceContainerLow = MontraColors.LinenSurface,
            surfaceContainerHigh = MontraColors.LinenSurfaceVariant,
            outline = MontraColors.OutlineLight
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MontraTypography,
        content = content
    )
}
