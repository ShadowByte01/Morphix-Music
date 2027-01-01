package com.music.morphix.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.music.morphix.R
import com.music.morphix.data.settings.AppFont
import com.music.morphix.ui.sketch.DarkSketchColors
import com.music.morphix.ui.sketch.LightSketchColors
import com.music.morphix.ui.sketch.LocalSketchColors

// Strict monochrome ink accent (no color anywhere in Sketch UI).
val AccentRed = Color(0xFF1A1A1A)

private val DarkColors = darkColorScheme(
    primary = DarkSketchColors.ink,
    onPrimary = DarkSketchColors.paper,
    background = DarkSketchColors.paper,
    onBackground = DarkSketchColors.ink,
    surface = DarkSketchColors.paper,
    onSurface = DarkSketchColors.ink,
    surfaceVariant = DarkSketchColors.paper,
    onSurfaceVariant = DarkSketchColors.graphite,
    outline = DarkSketchColors.ink,
    outlineVariant = DarkSketchColors.graphite,
    secondary = DarkSketchColors.ink,
    onSecondary = DarkSketchColors.paper,
    tertiary = DarkSketchColors.graphite,
    onTertiary = DarkSketchColors.paper,
    error = DarkSketchColors.ink,
    onError = DarkSketchColors.paper,
)

private val LightColors = lightColorScheme(
    primary = LightSketchColors.ink,
    onPrimary = LightSketchColors.paper,
    background = LightSketchColors.paper,
    onBackground = LightSketchColors.ink,
    surface = LightSketchColors.paper,
    onSurface = LightSketchColors.ink,
    surfaceVariant = LightSketchColors.paper,
    onSurfaceVariant = LightSketchColors.graphite,
    outline = LightSketchColors.ink,
    outlineVariant = LightSketchColors.graphite,
    secondary = LightSketchColors.ink,
    onSecondary = LightSketchColors.paper,
    tertiary = LightSketchColors.graphite,
    onTertiary = LightSketchColors.paper,
    error = LightSketchColors.ink,
    onError = LightSketchColors.paper,
)

/**
 * Patrick Hand — handwritten font from the Sketch UI blueprint (SIL OFL).
 */
val PatrickHand = FontFamily(
    Font(R.font.patrick_hand_regular, FontWeight.W400),
    Font(R.font.patrick_hand_regular, FontWeight.W500),
    Font(R.font.patrick_hand_regular, FontWeight.W600),
    Font(R.font.patrick_hand_regular, FontWeight.W700),
    Font(R.font.patrick_hand_regular, FontWeight.W800),
)

// Kept as aliases for any existing references.
val SFProDisplay = PatrickHand
val SFProDisplayLegacy = PatrickHand

private val SketchTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 34.sp, letterSpacing = 0.2.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 30.sp, letterSpacing = 0.2.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 23.sp, letterSpacing = 0.15.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W600, fontSize = 21.sp, letterSpacing = 0.15.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 18.sp, letterSpacing = 0.15.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 18.sp, letterSpacing = 0.2.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp, letterSpacing = 0.2.sp),
    bodySmall = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp, letterSpacing = 0.2.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.W600, fontSize = 15.sp, letterSpacing = 0.2.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 14.sp, letterSpacing = 0.2.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W500, fontSize = 13.sp, letterSpacing = 0.2.sp),
).withFamily(PatrickHand)

private val MorphixTypography = SketchTypography
private val LegacyTypography = SketchTypography

/**
 * Vazirmatn for Persian UI, where SF Pro Display lacks Arabic-script glyphs.
 * Letter spacing stays at 0 so cursive Persian letters stay joined cleanly.
 */
val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.W400),
    Font(R.font.vazirmatn_medium, FontWeight.W500),
    Font(R.font.vazirmatn_semibold, FontWeight.W600),
    Font(R.font.vazirmatn_bold, FontWeight.W700),
    Font(R.font.vazirmatn_extrabold, FontWeight.W800),
)

private val VazirmatnTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 34.sp),
    headlineLarge = TextStyle(fontWeight = FontWeight.W800, fontSize = 30.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.W700, fontSize = 22.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.W700, fontSize = 20.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 16.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.W400, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.W400, fontSize = 14.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.W600, fontSize = 12.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.W600, fontSize = 11.sp),
).withFamily(Vazirmatn)

/** Applies [family] to every style in the scale, so nothing is left on Roboto. */
private fun Typography.withFamily(family: FontFamily) = Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family),
)

@Composable
fun MorphixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    @Suppress("UNUSED_PARAMETER") font: AppFont = AppFont.DEFAULT,
    content: @Composable () -> Unit,
) {
    val isPersian = LocalConfiguration.current.locales.get(0)?.language == "fa"
    val sketchColors = if (darkTheme) DarkSketchColors else LightSketchColors
    CompositionLocalProvider(LocalSketchColors provides sketchColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = if (isPersian) VazirmatnTypography else SketchTypography,
            content = content,
        )
    }
}

/**
 * Draws the status and navigation bar glyphs dark or light.
 *
 * `enableEdgeToEdge()` decides this from the *system* dark-mode setting, which
 * is the wrong input the moment the in-app theme disagrees with it: Light theme
 * on a phone in dark mode left white icons on a white bar, invisible. The bars
 * have to follow the content the app is actually painting. The player supplies
 * its own stable light-icon value and paints contrast behind it; every other
 * surface follows the theme. Hence a parameter rather than reading it here.
 */
@Composable
fun SystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = findWindow(view) ?: return
    SideEffect {
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = dark
            isAppearanceLightNavigationBars = dark
        }
    }
}

