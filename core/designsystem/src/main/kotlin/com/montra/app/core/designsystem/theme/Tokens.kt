package com.montra.app.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object MontraColors {
    // Light Neutrals (Warm Linen)
    val LinenBackground = Color(0xFFFAF8F5)
    val LinenSurface = Color(0xFFFFFFFF)
    val LinenSurfaceVariant = Color(0xFFF1ECE4)
    val InkPrimary = Color(0xFF1D2420)
    val InkSecondary = Color(0xFF56615B)
    val OutlineLight = Color(0xFFD9D2C7)

    // Dark Neutrals (Obsidian Moss)
    val ObsidianBackground = Color(0xFF121614)
    val ObsidianSurface = Color(0xFF1A201D)
    val ObsidianSurfaceVariant = Color(0xFF242C28)
    val MistPrimary = Color(0xFFECEFE9)
    val MistSecondary = Color(0xFFA7B3AC)
    val OutlineDark = Color(0xFF333D37)

    // Semantic Status (paired with icons/text for accessibility)
    val DoneGreen = Color(0xFF357A5B)
    val SkippedAmber = Color(0xFFB58034)
    val SlipRose = Color(0xFFC25852)

    // Accent Presets
    val Eucalyptus = Color(0xFF3E7B67)
    val Terracotta = Color(0xFFC86D51)
    val AmberSand = Color(0xFFB78338)
    val IndigoMist = Color(0xFF4F648C)
    val SageTeal = Color(0xFF2F7D7A)
    val SlateBlue = Color(0xFF47697E)
    val Olive = Color(0xFF6B7B45)
    val Coral = Color(0xFFC9655B)
}

data class AccentPreset(
    val key: String,
    val label: String,
    val primaryLight: Color,
    val primaryDark: Color,
    val isPremium: Boolean
)

object MontraAccents {
    val all = listOf(
        AccentPreset("eucalyptus", "Eucalyptus Sage", Color(0xFF3E7B67), Color(0xFF72B59D), isPremium = false),
        AccentPreset("terracotta", "Warm Terracotta", Color(0xFFC86D51), Color(0xFFE5957C), isPremium = false),
        AccentPreset("amber_sand", "Amber Sand", Color(0xFFB78338), Color(0xFFDDAE66), isPremium = true),
        AccentPreset("indigo_mist", "Indigo Mist", Color(0xFF4F648C), Color(0xFF8AA1CC), isPremium = true),
        AccentPreset("sage_teal", "Calm Teal", Color(0xFF2F7D7A), Color(0xFF6BBDB9), isPremium = true),
        AccentPreset("slate_blue", "Harbor Slate", Color(0xFF47697E), Color(0xFF82ABC4), isPremium = true)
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
    val cardCorner = 20.dp
    val pillCorner = 14.dp
}
