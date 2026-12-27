package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AccentPreset(val key: String, val label: String, val primary: Color, val secondary: Color) {
    NEON_MATRIX("neon_matrix", "Neon Matrix", NeonGreen, ElectricBlue),
    ELECTRIC_ICE("electric_ice", "Electric Ice", CyberCyan, LimePulse),
    SOLAR_OVERCLOCK("solar_overclock", "Solar Pulse", SolarAmber, IceBlue);

    companion object {
        fun fromKey(key: String): AccentPreset = entries.firstOrNull { it.key == key } ?: NEON_MATRIX
    }
}

enum class SurfaceTone(val key: String, val label: String) {
    OBSIDIAN("obsidian", "Obsidian Black"),
    CARBON_SLATE("carbon_slate", "Carbon Slate");

    companion object {
        fun fromKey(key: String): SurfaceTone = entries.firstOrNull { it.key == key } ?: OBSIDIAN
    }
}

@Immutable
data class ShvExtendedColors(
    val glassBg: Color = ObsidianCard.copy(alpha = 0.88f),
    val glassBorder: Color = ObsidianOutline,
    val primaryGlow: Color = NeonGreen,
    val secondaryGlow: Color = ElectricBlue,
    val optimal: Color = StatusOptimal,
    val warning: Color = StatusWarning,
    val critical: Color = StatusCritical,
    val textTertiary: Color = TextTertiary
)

val LocalShvColors = staticCompositionLocalOf { ShvExtendedColors() }

val ShvShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SHVFFSmoothTheme(
    accentPreset: AccentPreset = AccentPreset.NEON_MATRIX,
    surfaceTone: SurfaceTone = SurfaceTone.OBSIDIAN,
    content: @Composable () -> Unit
) {
    val bg = if (surfaceTone == SurfaceTone.OBSIDIAN) ObsidianBg else SlateBg
    val surface = if (surfaceTone == SurfaceTone.OBSIDIAN) ObsidianSurface else SlateSurface
    val card = if (surfaceTone == SurfaceTone.OBSIDIAN) ObsidianCard else SlateCard
    val elevated = if (surfaceTone == SurfaceTone.OBSIDIAN) ObsidianElevated else SlateElevated
    val outline = if (surfaceTone == SurfaceTone.OBSIDIAN) ObsidianOutline else SlateOutline

    val colorScheme = darkColorScheme(
        primary = accentPreset.primary,
        onPrimary = TextOnNeon,
        primaryContainer = accentPreset.primary.copy(alpha = 0.16f),
        onPrimaryContainer = accentPreset.primary,
        secondary = accentPreset.secondary,
        onSecondary = TextOnNeon,
        secondaryContainer = accentPreset.secondary.copy(alpha = 0.16f),
        onSecondaryContainer = accentPreset.secondary,
        tertiary = SolarAmber,
        onTertiary = TextOnNeon,
        background = bg,
        onBackground = TextPrimary,
        surface = surface,
        onSurface = TextPrimary,
        surfaceVariant = card,
        onSurfaceVariant = TextSecondary,
        surfaceContainerLowest = bg,
        surfaceContainerLow = surface,
        surfaceContainer = card,
        surfaceContainerHigh = elevated,
        surfaceContainerHighest = elevated,
        outline = outline,
        outlineVariant = outline.copy(alpha = 0.55f),
        error = StatusCritical,
        onError = TextPrimary
    )

    val extendedColors = ShvExtendedColors(
        glassBg = card.copy(alpha = 0.88f),
        glassBorder = outline,
        primaryGlow = accentPreset.primary,
        secondaryGlow = accentPreset.secondary,
        optimal = StatusOptimal,
        warning = StatusWarning,
        critical = StatusCritical,
        textTertiary = TextTertiary
    )

    CompositionLocalProvider(LocalShvColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = ShvShapes,
            content = content
        )
    }
}
