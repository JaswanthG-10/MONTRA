package com.montra.app.core.designsystem.theme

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

val MontraEditorialSerif = FontFamily.Serif
val MontraBodyFont = FontFamily.SansSerif

val MontraTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = MontraEditorialSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = MontraEditorialSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.1).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = MontraEditorialSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = MontraEditorialSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    )
)

/**
 * Centralized typographic tokens for Home & Navigation hierarchy (all SP units for 150%+ scaling).
 */
object MontraTextStyles {
    val todaySectionHeading = TextStyle(
        fontFamily = MontraEditorialSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.1).sp
    )

    val progressHeroMetric = TextStyle(
        fontFamily = MontraEditorialSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontFeatureSettings = "tnum"
    )

    val progressRingPercent = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontFeatureSettings = "tnum"
    )

    val sectionTimeLabel = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    )

    val bottomNavLabel = TextStyle(
        fontFamily = MontraBodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 15.sp
    )
}

val TabularTimerStyle = TextStyle(
    fontFamily = MontraBodyFont,
    fontWeight = FontWeight.Bold,
    fontSize = 40.sp,
    lineHeight = 46.sp,
    fontFeatureSettings = "tnum"
)

@Composable
fun MontraTheme(
    darkTheme: Boolean = false,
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
            secondary = MontraColors.SageMuted,
            secondaryContainer = Color(0xFF28362F),
            onSecondaryContainer = MontraColors.MistPrimary,
            tertiary = MontraColors.HoneyGold,
            background = MontraColors.ObsidianBackground,
            onBackground = MontraColors.MistPrimary,
            surface = MontraColors.ObsidianSurface,
            onSurface = MontraColors.MistPrimary,
            surfaceVariant = MontraColors.ObsidianSurfaceVariant,
            onSurfaceVariant = MontraColors.MistSecondary,
            surfaceContainer = Color(0xFF1E2722),
            surfaceContainerLow = MontraColors.ObsidianSurface,
            surfaceContainerHigh = MontraColors.ObsidianSurfaceVariant,
            outline = MontraColors.OutlineDark
        )
    } else {
        lightColorScheme(
            primary = accent.primaryLight,
            onPrimary = Color.White,
            primaryContainer = MontraColors.SageWash,
            onPrimaryContainer = MontraColors.InkPrimary,
            secondary = MontraColors.SageMuted,
            secondaryContainer = MontraColors.WarmBeige,
            onSecondaryContainer = MontraColors.InkPrimary,
            tertiary = MontraColors.HoneyGold,
            background = MontraColors.IvoryCanvas,
            onBackground = MontraColors.InkPrimary,
            surface = MontraColors.CardWhite,
            onSurface = MontraColors.InkPrimary,
            surfaceVariant = MontraColors.WarmBeige,
            onSurfaceVariant = MontraColors.InkSecondary,
            surfaceContainer = MontraColors.CreamSurface,
            surfaceContainerLow = MontraColors.CardWhite,
            surfaceContainerHigh = MontraColors.WarmBeige,
            outline = MontraColors.WarmSandBorder
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MontraTypography,
        content = content
    )
}
