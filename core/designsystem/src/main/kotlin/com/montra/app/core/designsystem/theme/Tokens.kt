package com.montra.app.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object MontraColors {
    // Warm Off-White & Botanical Light Surfaces (Primary Visual Identity)
    val IvoryCanvas = Color(0xFFF7F5EE)
    val CreamSurface = Color(0xFFFAF8F3)
    val CardWhite = Color(0xFFFFFFFF)
    val WarmBeige = Color(0xFFEFEDE4)
    val WarmSandBorder = Color(0xFFE5E1D6)

    // Sage Green Primary Accents & Soft Mint Completion Surface
    val ForestPrimary = Color(0xFF285943)
    val BotanicalDeep = Color(0xFF1B4332)
    val SageMuted = Color(0xFF6B8E7B)
    val SageWash = Color(0xFFE0EDE5)
    val SoftMintCompleted = Color(0xFFE5F3EA)
    val MintGradientStart = Color(0xFF79C29C)
    val MintGradientEnd = Color(0xFF285943)

    // Subtle Lavender Supporting Accent
    val LavenderAccent = Color(0xFF7B6BA8)
    val WashLavender = Color(0xFFEEEAF7)

    // Warm Golden & Honey Accents
    val GoldBannerStart = Color(0xFFFFF5DC)
    val GoldBannerEnd = Color(0xFFFCE4B2)
    val HoneyGold = Color(0xFFE9AE3B)

    // Typography Inks (Medium-bold dark charcoal, heading charcoal, secondary, muted grey)
    val InkPrimary = Color(0xFF303A35)       // Primary text
    val HeadingInk = Color(0xFF26352E)       // Headings & Greetings
    val InkSecondary = Color(0xFF46534B)     // Secondary descriptions
    val MutedInk = Color(0xFF657168)         // Muted helper/secondary metadata
    val SectionLabelInk = Color(0xFF46534B)
    val TaglineInk = Color(0xFF46534B)
    val StreakFlame = Color(0xFFD97236)

    // Bottom Navigation Pill
    val ActiveNavPill = Color(0xFFD1E4D8)

    // Dark Mode Surfaces (Optional override in Appearance)
    val ObsidianBackground = Color(0xFF121815)
    val ObsidianSurface = Color(0xFF1B231F)
    val ObsidianSurfaceVariant = Color(0xFF25302A)
    val MistPrimary = Color(0xFFEDF1EC)
    val MistSecondary = Color(0xFFA6B4AC)
    val OutlineDark = Color(0xFF33413A)

    // Semantic Status (always paired with distinct icons & text)
    val DoneGreen = Color(0xFF236649)
    val SkippedAmber = Color(0xFFB78232)
    val SlipRose = Color(0xFFC25852)
    val SkyStreakBlue = Color(0xFF4F87D6)

    // Habit Tint Accents
    val Eucalyptus = Color(0xFF285943)
    val Terracotta = Color(0xFFC86D51)
    val AmberSand = Color(0xFFD49A3A)
    val IndigoMist = Color(0xFF6B629B)
    val SageTeal = Color(0xFF2F7D7A)
    val SlateBlue = Color(0xFF47697E)
    val Olive = Color(0xFF6B7B45)
    val Coral = Color(0xFFC9655B)
    val WaterTeal = Color(0xFF26788A)

    // Subtle Category Wash Backgrounds
    val WashEucalyptus = Color(0xFFE3F0E8)
    val WashWater = Color(0xFFDFF0F4)
    val WashOlive = Color(0xFFECEFD9)
    val WashTerracotta = Color(0xFFFAECE6)
    val WashAmber = Color(0xFFFBF1DA)
    val WashIndigo = Color(0xFFEEEAF7)
    val WashTeal = Color(0xFFDEF0EE)
    val WashSlate = Color(0xFFE5EDF2)
    val WashCoral = Color(0xFFFAE8E6)

    // Soft Ambient Card Shadow
    val AmbientShadow = Color(0x0E1A2E23)
}

data class HabitIconPalette(
    val iconColor: Color,
    val containerColor: Color
)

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
        "water" -> MontraColors.WaterTeal
        else -> MontraColors.Eucalyptus
    }

    /**
     * Resolves distinct category/activity icon foreground + soft tinted wash background
     * so water, walking, sleep, focus, and reflection cards feel visually distinct.
     */
    fun habitIconPalette(iconKey: String, colorToken: String): HabitIconPalette {
        val effectiveToken = when {
            iconKey == "water" && colorToken == "eucalyptus" -> "water"
            iconKey == "walk" && colorToken == "eucalyptus" -> "olive"
            iconKey == "moon" && colorToken == "eucalyptus" -> "indigo_mist"
            iconKey == "sun" && colorToken == "eucalyptus" -> "amber_sand"
            iconKey == "lotus" && colorToken == "eucalyptus" -> "sage_teal"
            iconKey == "no_phone" && colorToken == "eucalyptus" -> "slate_blue"
            else -> colorToken
        }
        return when (effectiveToken) {
            "water" -> HabitIconPalette(MontraColors.WaterTeal, MontraColors.WashWater)
            "olive" -> HabitIconPalette(MontraColors.Olive, MontraColors.WashOlive)
            "terracotta" -> HabitIconPalette(MontraColors.Terracotta, MontraColors.WashTerracotta)
            "amber_sand" -> HabitIconPalette(MontraColors.AmberSand, MontraColors.WashAmber)
            "indigo_mist" -> HabitIconPalette(MontraColors.IndigoMist, MontraColors.WashIndigo)
            "sage_teal" -> HabitIconPalette(MontraColors.SageTeal, MontraColors.WashTeal)
            "slate_blue" -> HabitIconPalette(MontraColors.SlateBlue, MontraColors.WashSlate)
            "coral" -> HabitIconPalette(MontraColors.Coral, MontraColors.WashCoral)
            else -> HabitIconPalette(MontraColors.Eucalyptus, MontraColors.WashEucalyptus)
        }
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
    val listBottomClearance = 108.dp
    val cardCorner = 24.dp
    val bannerCorner = 22.dp
    val quickTileCorner = 18.dp
    val pillCorner = 100.dp
}
