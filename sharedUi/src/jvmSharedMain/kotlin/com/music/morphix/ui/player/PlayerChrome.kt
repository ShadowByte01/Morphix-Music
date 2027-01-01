package com.music.morphix.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import com.music.morphix.ui.sketch.SketchTheme

/**
 * Sketch UI disables additive/color-dodge blending so icons and text always
 * render in crisp flat ink on paper (dark or light).
 */
internal val LocalPlayerChrome = compositionLocalOf { false }

internal val LocalChromeSoftened = compositionLocalOf { false }

internal const val CHROME_FULL_ALPHA = 1f

/** Active ink color at [alpha], following the current Sketch theme (black on paper or white on dark). */
@Composable
@ReadOnlyComposable
internal fun chromeWhite(alpha: Float): Color =
    SketchTheme.colors.ink.copy(alpha = alpha)

/** Ink fallback constant (kept for API compatibility). */
val VibrantChromeInk = Color(0xFF1A1A1A)

/** No-op in Sketch UI: flat ink on paper needs no additive blend layer. */
fun Modifier.additiveChrome(enabled: Boolean): Modifier = this

/** No-op in Sketch UI: flat ink on paper needs no color-dodge blend layer. */
fun Modifier.vibrantChrome(enabled: Boolean): Modifier = this
