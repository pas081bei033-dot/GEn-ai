package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

@Immutable
data class VitaliaPalette(
    val hydrate: Color,
    val hydrateSoft: Color,
    val move: Color,
    val moveSoft: Color,
    val nourish: Color,
    val nourishSoft: Color,
    val mind: Color,
    val mindSoft: Color,
    val rest: Color,
    val restSoft: Color,
    val heroScrim: Color,
    val isDark: Boolean
)

val LocalVitaliaPalette = staticCompositionLocalOf {
    VitaliaPalette(
        hydrate = HydrateAqua,
        hydrateSoft = HydrateAquaSoft,
        move = MoveCoral,
        moveSoft = MoveCoralSoft,
        nourish = NourishEmerald,
        nourishSoft = NourishEmeraldSoft,
        mind = MindLavender,
        mindSoft = MindLavenderSoft,
        rest = RestAmber,
        restSoft = RestAmberSoft,
        heroScrim = ScrimDark,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = BotanicalForest,
    onPrimary = Color.White,
    primaryContainer = SoftSageContainer,
    onPrimaryContainer = OnSoftSage,
    secondary = MeadowMint,
    onSecondary = Color.White,
    secondaryContainer = MistSurfaceVariant,
    onSecondaryContainer = DeepCharcoalInk,
    tertiary = MoveCoral,
    onTertiary = Color.White,
    background = WarmAlabaster,
    onBackground = DeepCharcoalInk,
    surface = CrispLeafSurface,
    onSurface = DeepCharcoalInk,
    surfaceVariant = MistSurfaceVariant,
    onSurfaceVariant = MutedSageInk,
    outline = SubtleOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = LuminousMint,
    onPrimary = NightForestBg,
    primaryContainer = DeepMintContainer,
    onPrimaryContainer = SoftCreamInk,
    secondary = LuminousMint,
    onSecondary = NightForestBg,
    secondaryContainer = NightCardVariant,
    onSecondaryContainer = SoftCreamInk,
    tertiary = MoveCoral,
    onTertiary = Color.White,
    background = NightForestBg,
    onBackground = SoftCreamInk,
    surface = NightPineSurface,
    onSurface = SoftCreamInk,
    surfaceVariant = NightCardVariant,
    onSurfaceVariant = MutedPineInk,
    outline = NightOutline
)

private val VitaliaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun VitaliaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val palette = if (darkTheme) {
        VitaliaPalette(
            hydrate = HydrateAqua,
            hydrateSoft = HydrateAquaDarkSoft,
            move = MoveCoral,
            moveSoft = MoveCoralDarkSoft,
            nourish = LuminousMint,
            nourishSoft = NourishEmeraldDarkSoft,
            mind = MindLavender,
            mindSoft = MindLavenderDarkSoft,
            rest = RestAmber,
            restSoft = RestAmberDarkSoft,
            heroScrim = ScrimDark,
            isDark = true
        )
    } else {
        VitaliaPalette(
            hydrate = HydrateAqua,
            hydrateSoft = HydrateAquaSoft,
            move = MoveCoral,
            moveSoft = MoveCoralSoft,
            nourish = NourishEmerald,
            nourishSoft = NourishEmeraldSoft,
            mind = MindLavender,
            mindSoft = MindLavenderSoft,
            rest = RestAmber,
            restSoft = RestAmberSoft,
            heroScrim = ScrimDark,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalVitaliaPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VitaliaTypography,
            shapes = VitaliaShapes,
            content = content
        )
    }
}
