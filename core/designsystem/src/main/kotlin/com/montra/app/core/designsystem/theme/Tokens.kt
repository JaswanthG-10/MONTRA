package com.montra.app.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object MontraColors {
    // Warm Ivory & Botanical Light Surfaces (Primary Visual Identity)
    val IvoryCanvas = Color(0xFFF7F4EC)
    val CreamSurface = Color(0xFFFAF7F0)
    val CardWhite = Color(0xFFFFFFFF)
    val WarmBeige = Color(0xFFEFECE2)
    val WarmSandBorder = Color(0xFFE4DFD3)

    // Botanical Forest & Sage Greens
    val ForestPrimary = Color(0xFF1E4D3B)
    val BotanicalDeep = Color(0xFF163A2C)
    val SageMuted = Color(0xFF6A8A78)
    val SageWash = Color(0xFFDCE7DF)
    val MintGradientStart = Color(0xFF7CC49E)
    val MintGradientEnd = Color(0xFF216147)

    // Warm Golden & Honey Accents
    val GoldBannerStart = Color(0xFFFFF5DC)
    val GoldBannerEnd = Color(0xFFFCE4B2)
    val HoneyGold = Color(0xFFF0B43E)

    // Typography Inks
    val InkPrimary = Color(0xFF1B2A23)
    val InkSecondary = Color(0xFF64726A)

    // Dark Mode Surfaces (Optional override in Appearance)
    val ObsidianBackground = Color(0xFF121815)
    val ObsidianSurface = Color(0xFF1B231F)
    val ObsidianSurfaceVariant = Color(0xFF25302A)
    val MistPrimary = Color(0xFFEDF1EC)
    val MistSecondary = Color(0xFFA6B4AC)
    val OutlineDark = Color(0xFF33413A)

    // Semantic Status (always paired with distinct icons & text)
    val DoneGreen = Color(0xFF246A4D)
    val SkippedAmber = Color(0xFFB78232)
    val SlipRose = Color(0xFFC25852)
    val SkyStreakBlue = Color(0xFF4F87D6)

    // Habit Tint Accents
    val Eucalyptus = Color(0xFF235D47)
    val Terracotta = Color(0xFFC86D51)
    val AmberSand = Color(0xFFD49A3A)
    val IndigoMist = Color(0xFF4F648C)
    val SageTeal = Color(0xFF2F7D7A)
    val SlateBlue = Color(0xFF47697E)
    val Olive = Color(0xFF6B7B45)
    val Coral = Color(0xFFC9655B)

    // Soft Ambient Card Shadow
    val AmbientShadow = Color(0x141A2E23)
}

data class AccentPreset(
    val key: String,
    val label: String,
    val primaryLight: Color,
    val primaryDark: Color
)

object MontraAccents {
    val all = listOf(
        AccentPreset("eucalyptus", "Forest Sage", Color(0xFF1E4D3B), Color(0xFF7CC49E)),
        AccentPreset("terracotta", "Warm Terracotta", Color(0xFFC86D51), Color(0xFFE5957C)),
        AccentPreset("amber_sand", "Amber Sand", Color(0xFFB78338), Color(0xFFDDAE66)),
        AccentPreset("indigo_mist", "Indigo Mist", Color(0xFF4F648C), Color(0xFF8AA1CC)),
        AccentPreset("sage_teal", "Calm Teal", Color(0xFF2F7D7A), Color(0xFF6BBDB9)),
        AccentPreset("slate_blue", "Harbor Slate", Color(0xFF47697E), Color(0xFF82ABC4))
    )

    fun resolve(key: String): AccentPreset = all.firstOrNull { it.key == key } ?: all.first()

    fun habitTint(token: String): Color = when (token) {
        "eucalyptus" -> MontraColors.Eucalyptus
        "terracotta" -> MontraColors.Terracotta
        "amber_sand" -> MontraColors.AmberSand
        "indigo_mist" -> MontraColors.IndigoMist
        "sage_teal" -> MontraColors.SageTeal
        "slate_blue" -> MontraColors.SlateBlue
        "olive" -> MontraColors.Olive
        "coral" -> MontraColors.Coral
        else -> MontraColors.Eucalyptus
    }
}

object MontraSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
    val minTouchTarget = 48.dp
    val cardCorner = 24.dp
    val bannerCorner = 22.dp
    val quickTileCorner = 18.dp
    val pillCorner = 100.dp
}
