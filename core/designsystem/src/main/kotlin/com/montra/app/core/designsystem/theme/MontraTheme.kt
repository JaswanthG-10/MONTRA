package com.montra.app.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.montra.app.core.designsystem.R

val MontraPlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
)

val MontraEditorialSerif = MontraPlusJakartaSans
val MontraBodyFont = MontraPlusJakartaSans

val MontraTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.4).sp
    ),
    displaySmall = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 27.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp
    ),
    titleMedium = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.5.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.5.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp
    )
)

/**
 * Centralized typographic tokens for Home & Navigation hierarchy (all SP units for 150%+ scaling).
 */
object MontraTextStyles {
    val todaySectionHeading = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp
    )

    val progressHeroMetric = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    )

    val progressRingPercent = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
        lineHeight = 14.sp,
        fontFeatureSettings = "tnum"
    )

    val sectionTimeLabel = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    )

    val bottomNavLabel = TextStyle(
        fontFamily = MontraPlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 15.sp
    )
}

val TabularTimerStyle = TextStyle(
    fontFamily = MontraPlusJakartaSans,
    fontWeight = FontWeight.Bold,
    fontSize = 40.sp,
    lineHeight = 46.sp,
    letterSpacing = (-0.5).sp,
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
            onBackground = MontraColors.HeadingInk,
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
