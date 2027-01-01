package com.music.morphix.ui.sketch

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Monochrome hand-drawn Sketch UI tokens.
 *
 * Light mode (default): white sketchbook paper with black ink outlines.
 * Dark mode: matte black paper with crisp white ink outlines.
 */
@Immutable
data class SketchColors(
    val paper: Color,
    val ink: Color,
    val graphite: Color,
    val isDark: Boolean,
) {
    /** Slightly muted stroke for the second overlapping pencil pass. */
    val inkSecondPass: Color get() = ink.copy(alpha = 0.65f)

    /** 45° diagonal pencil hatching color for active / selected / pressed states. */
    val hatch: Color get() = ink.copy(alpha = 0.36f)

    /** Subtle hairline divider tone. */
    val subtleInk: Color get() = ink.copy(alpha = 0.28f)
}

val LightSketchColors = SketchColors(
    paper = Color(0xFFFAFAF7),
    ink = Color(0xFF1A1A1A),
    graphite = Color(0xFF6B6B6B),
    isDark = false,
)

val DarkSketchColors = SketchColors(
    paper = Color(0xFF111111),
    ink = Color(0xFFF5F5F0),
    graphite = Color(0xFFA3A39D),
    isDark = true,
)

val LocalSketchColors = staticCompositionLocalOf { LightSketchColors }

/** Convenience accessor for the active sketchbook palette. */
object SketchTheme {
    val colors: SketchColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSketchColors.current
}

/** Surface fill treatments for sketch primitives. */
enum class SketchFill {
    /** Flat paper background with ink outline. */
    PAPER,
    /** Paper background with 45° diagonal pencil hatching. */
    HATCH,
    /** Solid ink fill (for primary actions like Play). */
    INK,
    /** Transparent interior, outline only. */
    TRANSPARENT,
}

/** Zero-saturation greyscale filter so album art blends into the black-and-white sketchbook. */
val SketchGreyscaleFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0f) },
)

/** Deterministic Park-Miller LCG PRNG matching the Sketch UI blueprint. */
internal class SketchRng(seed: Long) {
    private var state: Long = ((seed and 0x7FFFFFFFL).takeIf { it != 0L } ?: 7L)

    fun nextFloat(): Float {
        state = (state * 16807L) % 2147483647L
        return state.toFloat() / 2147483647f
    }

    fun jitter(rangePx: Float): Float = (nextFloat() - 0.5f) * rangePx
}

/** Produces a stable positive seed from any key (e.g., song ID, tab index, card title). */
fun sketchSeedOf(key: Any?): Long {
    val h = (key?.hashCode() ?: 7).toLong()
    val mixed = (h * 2654435761L) and 0x7FFFFFFFL
    return if (mixed == 0L) 7L else mixed
}

/**
 * Adds a single wobbly pencil pass through [pts] using quadratic Bezier midpoints.
 */
private fun Path.addWobblySegment(
    ax: Float,
    ay: Float,
    bx: Float,
    by: Float,
    rng: SketchRng,
    jitterPx: Float,
    moveFirst: Boolean,
) {
    if (moveFirst) {
        moveTo(ax + rng.jitter(jitterPx), ay + rng.jitter(jitterPx))
    }
    val mx = (ax + bx) * 0.5f + rng.jitter(jitterPx)
    val my = (ay + by) * 0.5f + rng.jitter(jitterPx)
    quadraticTo(mx, my, bx + rng.jitter(jitterPx), by + rng.jitter(jitterPx))
}

private fun buildWobblyRectPath(
    rect: Rect,
    rng: SketchRng,
    jitterPx: Float,
): Path = Path().apply {
    val l = rect.left
    val t = rect.top
    val r = rect.right
    val b = rect.bottom
    addWobblySegment(l, t, r, t, rng, jitterPx, moveFirst = true)
    addWobblySegment(r, t, r, b, rng, jitterPx, moveFirst = false)
    addWobblySegment(r, b, l, b, rng, jitterPx, moveFirst = false)
    addWobblySegment(l, b, l, t, rng, jitterPx, moveFirst = false)
}

private fun buildWobblyRoundedRectPath(
    rect: Rect,
    cornerRadiusPx: Float,
    rng: SketchRng,
    jitterPx: Float,
): Path = Path().apply {
    val l = rect.left
    val t = rect.top
    val r = rect.right
    val b = rect.bottom
    val cr = cornerRadiusPx.coerceIn(0f, min(rect.width, rect.height) * 0.5f)
    if (cr <= 1f) {
        return buildWobblyRectPath(rect, rng, jitterPx)
    }
    val j = { rng.jitter(jitterPx * 0.85f) }
    val jEnd = { rng.jitter(jitterPx * 0.65f) }
    moveTo(l + cr + jEnd(), t + jEnd())
    quadraticTo((l + r) * 0.5f + j(), t + j(), r - cr + jEnd(), t + jEnd())
    quadraticTo(r + jEnd(), t + jEnd(), r + jEnd(), t + cr + jEnd())
    quadraticTo(r + j(), (t + b) * 0.5f + j(), r + jEnd(), b - cr + jEnd())
    quadraticTo(r + jEnd(), b + jEnd(), r - cr + jEnd(), b + jEnd())
    quadraticTo((l + r) * 0.5f + j(), b + j(), l + cr + jEnd(), b + jEnd())
    quadraticTo(l + jEnd(), b + jEnd(), l + jEnd(), b - cr + jEnd())
    quadraticTo(l + j(), (t + b) * 0.5f + j(), l + jEnd(), t + cr + jEnd())
    quadraticTo(l + jEnd(), t + jEnd(), l + cr + jEnd(), t + jEnd())
}

private fun buildWobblyCirclePath(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    rng: SketchRng,
    jitterPx: Float,
): Path = Path().apply {
    val steps = 8
    val step = (2.0 * PI) / steps
    val k = (1.0 / cos(step / 2.0)).toFloat()
    fun pt(angle: Double, mult: Float): Offset = Offset(
        x = cx + (cos(angle) * rx * mult).toFloat() + rng.jitter(jitterPx),
        y = cy + (sin(angle) * ry * mult).toFloat() + rng.jitter(jitterPx),
    )
    val start = pt(0.0, 1f)
    moveTo(start.x, start.y)
    for (i in 1..steps) {
        val ctrl = pt((i - 0.5) * step, k)
        val end = pt(i * step, 1f)
        quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
    }
}

private fun buildHatchPath(
    rect: Rect,
    gapPx: Float,
    rng: SketchRng,
    jitterPx: Float,
): Path = Path().apply {
    if (rect.width <= 0f || rect.height <= 0f || gapPx <= 1f) return@apply
    val l = rect.left
    val r = rect.right
    val b = rect.bottom
    val h = rect.height
    var s = l - h
    while (s < r) {
        val a = max(s, l)
        val end = min(s + h, r)
        if (end > a) {
            val y1 = b - (a - s)
            val y2 = b - (end - s)
            moveTo(a + rng.jitter(jitterPx * 0.45f), y1)
            lineTo(end + rng.jitter(jitterPx * 0.45f), y2)
        }
        s += gapPx
    }
}

/**
 * Draws a hand-sketched rectangular or rounded box behind the composable.
 * Paths are built inside [drawWithCache], so scrolling never rebuilds geometry
 * or flickers.
 */
@Composable
fun Modifier.sketchBox(
    fill: SketchFill = SketchFill.PAPER,
    seed: Long = 7L,
    strokeWidth: Dp = 1.4.dp,
    inset: Dp = 2.dp,
    jitter: Dp = 2.4.dp,
    cornerRadius: Dp = 0.dp,
    hatchGap: Dp = 7.dp,
    showOutline: Boolean = true,
    inkOverride: Color? = null,
    paperOverride: Color? = null,
): Modifier {
    val colors = SketchTheme.colors
    val ink = inkOverride ?: colors.ink
    val paper = paperOverride ?: colors.paper
    return this.drawWithCache {
        val insetPx = inset.toPx()
        val jitterPx = jitter.toPx()
        val strokePx = strokeWidth.toPx()
        val secondStrokePx = (strokeWidth * 0.68f).toPx()
        val hatchStrokePx = 1.dp.toPx()
        val gapPx = hatchGap.toPx()
        val crPx = cornerRadius.toPx()

        val w = (size.width - insetPx * 2f).coerceAtLeast(0f)
        val h = (size.height - insetPx * 2f).coerceAtLeast(0f)
        val rect = Rect(insetPx, insetPx, insetPx + w, insetPx + h)

        val rng = SketchRng(seed)
        val pass1 = buildWobblyRoundedRectPath(rect, crPx, rng, jitterPx)
        val pass2 = buildWobblyRoundedRectPath(rect, crPx, rng, jitterPx)
        val hatchPath = if (fill == SketchFill.HATCH) {
            buildHatchPath(rect, gapPx, rng, jitterPx)
        } else {
            null
        }
        val clip = if (crPx > 1f) {
            Path().apply {
                addRoundRect(androidx.compose.ui.geometry.RoundRect(rect, CornerRadius(crPx, crPx)))
            }
        } else {
            null
        }

        val stroke1 = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val stroke2 = Stroke(width = secondStrokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val hatchStroke = Stroke(width = hatchStrokePx, cap = StrokeCap.Round)
        val secondInk = ink.copy(alpha = 0.65f)
        val hatchColor = ink.copy(alpha = 0.34f)

        onDrawBehind {
            if (w <= 0f || h <= 0f) return@onDrawBehind
            when (fill) {
                SketchFill.PAPER, SketchFill.HATCH -> {
                    if (crPx > 1f) {
                        drawRoundRect(
                            color = paper,
                            topLeft = Offset(rect.left, rect.top),
                            size = Size(rect.width, rect.height),
                            cornerRadius = CornerRadius(crPx, crPx),
                        )
                    } else {
                        drawRect(
                            color = paper,
                            topLeft = Offset(rect.left, rect.top),
                            size = Size(rect.width, rect.height),
                        )
                    }
                }
                SketchFill.INK -> {
                    if (crPx > 1f) {
                        drawRoundRect(
                            color = ink,
                            topLeft = Offset(rect.left, rect.top),
                            size = Size(rect.width, rect.height),
                            cornerRadius = CornerRadius(crPx, crPx),
                        )
                    } else {
                        drawRect(
                            color = ink,
                            topLeft = Offset(rect.left, rect.top),
                            size = Size(rect.width, rect.height),
                        )
                    }
                }
                SketchFill.TRANSPARENT -> Unit
            }

            if (hatchPath != null) {
                if (clip != null) {
                    clipPath(clip) {
                        drawPath(hatchPath, color = hatchColor, style = hatchStroke)
                    }
                } else {
                    drawPath(hatchPath, color = hatchColor, style = hatchStroke)
                }
            }

            if (showOutline) {
                drawPath(pass1, color = ink, style = stroke1)
                drawPath(pass2, color = secondInk, style = stroke2)
            }
        }
    }
}

/**
 * Draws a hand-sketched circular/elliptical outline behind the composable.
 */
@Composable
fun Modifier.sketchCircle(
    fill: SketchFill = SketchFill.PAPER,
    seed: Long = 11L,
    strokeWidth: Dp = 1.4.dp,
    inset: Dp = 2.dp,
    jitter: Dp = 1.8.dp,
    hatchGap: Dp = 7.dp,
    inkOverride: Color? = null,
    paperOverride: Color? = null,
): Modifier {
    val colors = SketchTheme.colors
    val ink = inkOverride ?: colors.ink
    val paper = paperOverride ?: colors.paper
    return this.drawWithCache {
        val insetPx = inset.toPx()
        val jitterPx = jitter.toPx()
        val strokePx = strokeWidth.toPx()
        val secondStrokePx = (strokeWidth * 0.68f).toPx()
        val hatchStrokePx = 1.dp.toPx()
        val gapPx = hatchGap.toPx()

        val w = (size.width - insetPx * 2f).coerceAtLeast(0f)
        val h = (size.height - insetPx * 2f).coerceAtLeast(0f)
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val rx = w * 0.5f
        val ry = h * 0.5f
        val rect = Rect(insetPx, insetPx, insetPx + w, insetPx + h)

        val rng = SketchRng(seed)
        val pass1 = buildWobblyCirclePath(cx, cy, rx, ry, rng, jitterPx)
        val pass2 = buildWobblyCirclePath(cx, cy, rx, ry, rng, jitterPx)
        val hatchPath = if (fill == SketchFill.HATCH) buildHatchPath(rect, gapPx, rng, jitterPx) else null
        val ovalClip = if (hatchPath != null) Path().apply { addOval(rect) } else null

        val stroke1 = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val stroke2 = Stroke(width = secondStrokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val hatchStroke = Stroke(width = hatchStrokePx, cap = StrokeCap.Round)
        val secondInk = ink.copy(alpha = 0.68f)
        val hatchColor = ink.copy(alpha = 0.34f)

        onDrawBehind {
            if (rx <= 0f || ry <= 0f) return@onDrawBehind
            when (fill) {
                SketchFill.PAPER, SketchFill.HATCH -> drawOval(
                    color = paper,
                    topLeft = Offset(rect.left, rect.top),
                    size = Size(rect.width, rect.height),
                )
                SketchFill.INK -> drawOval(
                    color = ink,
                    topLeft = Offset(rect.left, rect.top),
                    size = Size(rect.width, rect.height),
                )
                SketchFill.TRANSPARENT -> Unit
            }
            if (hatchPath != null && ovalClip != null) {
                clipPath(ovalClip) {
                    drawPath(hatchPath, color = hatchColor, style = hatchStroke)
                }
            }
            drawPath(pass1, color = ink, style = stroke1)
            drawPath(pass2, color = secondInk, style = stroke2)
        }
    }
}

/** Draws a hand-sketched double-pass pencil line along the bottom edge (or full canvas). */
@Composable
fun Modifier.sketchBottomLine(
    seed: Long = 19L,
    strokeWidth: Dp = 1.2.dp,
    colorOverride: Color? = null,
): Modifier {
    val lineColor = colorOverride ?: SketchTheme.colors.ink.copy(alpha = 0.85f)
    return this.drawWithCache {
        val jitterPx = 2.dp.toPx()
        val strokePx = strokeWidth.toPx()
        val y = size.height - strokePx
        val rng = SketchRng(seed)
        val pass1 = Path().apply {
            addWobblySegment(0f, y, size.width, y, rng, jitterPx, moveFirst = true)
        }
        val pass2 = Path().apply {
            addWobblySegment(0f, y, size.width, y, rng, jitterPx, moveFirst = true)
        }
        val s1 = Stroke(width = strokePx, cap = StrokeCap.Round)
        val s2 = Stroke(width = strokePx * 0.6f, cap = StrokeCap.Round)
        val second = lineColor.copy(alpha = lineColor.alpha * 0.5f)
        onDrawBehind {
            drawPath(pass1, color = lineColor, style = s1)
            drawPath(pass2, color = second, style = s2)
        }
    }
}

/** Convenience helper to draw a sketched frame *over* an image/artwork without clipping its content. */
@Composable
fun Modifier.sketchFrameOverlay(
    seed: Long = 31L,
    strokeWidth: Dp = 1.4.dp,
    cornerRadius: Dp = 0.dp,
    inkOverride: Color? = null,
): Modifier {
    val ink = inkOverride ?: SketchTheme.colors.ink
    return this.drawWithCache {
        val jitterPx = 2.dp.toPx()
        val strokePx = strokeWidth.toPx()
        val half = strokePx * 0.5f
        val rect = Rect(half, half, (size.width - half).coerceAtLeast(half), (size.height - half).coerceAtLeast(half))
        val rng = SketchRng(seed)
        val crPx = cornerRadius.toPx()
        val pass1 = buildWobblyRoundedRectPath(rect, crPx, rng, jitterPx)
        val pass2 = buildWobblyRoundedRectPath(rect, crPx, rng, jitterPx)
        val s1 = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val s2 = Stroke(width = strokePx * 0.68f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val secondInk = ink.copy(alpha = 0.62f)
        onDrawWithContent {
            drawContent()
            drawPath(pass1, color = ink, style = s1)
            drawPath(pass2, color = secondInk, style = s2)
        }
    }
}

/** Internal reusable helper for drawing a wobbly horizontal line directly inside a DrawScope. */
fun DrawScope.drawSketchHorizontalLine(
    startX: Float,
    endX: Float,
    y: Float,
    color: Color,
    strokeWidthPx: Float,
    seed: Long = 7L,
    jitterPx: Float = 1.8f,
) {
    if (endX <= startX) return
    val rng = SketchRng(seed)
    val p1 = Path().apply {
        addWobblySegment(startX, y, endX, y, rng, jitterPx, moveFirst = true)
    }
    val p2 = Path().apply {
        addWobblySegment(startX, y, endX, y, rng, jitterPx, moveFirst = true)
    }
    drawPath(p1, color = color, style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round))
    drawPath(p2, color = color.copy(alpha = color.alpha * 0.55f), style = Stroke(width = strokeWidthPx * 0.65f, cap = StrokeCap.Round))
}
