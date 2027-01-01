package com.music.morphix.ui.sketch

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Hand-drawn double-pass horizontal pencil divider. */
@Composable
fun SketchDivider(
    modifier: Modifier = Modifier,
    seed: Long = 13L,
    strokeWidth: Dp = 1.1.dp,
    color: Color? = null,
) {
    val lineColor = color ?: SketchTheme.colors.ink.copy(alpha = 0.45f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp),
    ) {
        drawSketchHorizontalLine(
            startX = 0f,
            endX = size.width,
            y = size.height * 0.5f,
            color = lineColor,
            strokeWidthPx = strokeWidth.toPx(),
            seed = seed,
            jitterPx = 1.6.dp.toPx(),
        )
    }
}

/** Sketch capsule switch with a moving ink circle thumb. */
@Composable
fun SketchSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    seed: Long = 29L,
) {
    val colors = SketchTheme.colors
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 4.dp,
        animationSpec = tween(durationMillis = 150),
        label = "sketchSwitchThumb",
    )
    Box(
        modifier = modifier
            .size(width = 48.dp, height = 28.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .sketchBox(
                fill = if (checked) SketchFill.HATCH else SketchFill.PAPER,
                seed = seed,
                strokeWidth = 1.4.dp,
                inset = 1.dp,
                jitter = 1.4.dp,
                cornerRadius = 14.dp,
                hatchGap = 5.dp,
            )
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(20.dp)
                .sketchCircle(
                    fill = if (checked) SketchFill.INK else SketchFill.PAPER,
                    seed = seed + 3L,
                    strokeWidth = 1.3.dp,
                    inset = 1.dp,
                    jitter = 1.0.dp,
                ),
        )
    }
}

/** Small hand-drawn checkbox with a sketched ink tick. */
@Composable
fun SketchCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    seed: Long = 41L,
) {
    val ink = SketchTheme.colors.ink
    Box(
        modifier = modifier
            .size(24.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .sketchBox(
                fill = if (checked) SketchFill.HATCH else SketchFill.PAPER,
                seed = seed,
                strokeWidth = 1.4.dp,
                inset = 1.dp,
                jitter = 1.4.dp,
            )
            .clickable(
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Canvas(Modifier.size(14.dp)) {
                val p = Path().apply {
                    moveTo(size.width * 0.14f, size.height * 0.52f)
                    lineTo(size.width * 0.42f, size.height * 0.80f)
                    lineTo(size.width * 0.88f, size.height * 0.22f)
                }
                drawPath(
                    p,
                    color = ink,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

/** Hand-drawn circular button (solid ink for primary play button, paper/hatch otherwise). */
@Composable
fun SketchCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    fill: SketchFill = SketchFill.PAPER,
    seed: Long = 7L,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = SketchTheme.colors
    val contentColor = if (fill == SketchFill.INK) colors.paper else colors.ink
    Box(
        modifier = modifier
            .size(size)
            .alpha(if (enabled) 1f else 0.4f)
            .sketchCircle(
                fill = fill,
                seed = seed,
                strokeWidth = 1.4.dp,
                inset = 2.dp,
                jitter = 1.5.dp,
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

/** Small sketch tag/badge with optional hatching. */
@Composable
fun SketchBadge(
    text: String,
    modifier: Modifier = Modifier,
    hatched: Boolean = true,
    seed: Long = sketchSeedOf(text),
) {
    val colors = SketchTheme.colors
    Box(
        modifier = modifier
            .sketchBox(
                fill = if (hatched) SketchFill.HATCH else SketchFill.PAPER,
                seed = seed,
                strokeWidth = 1.1.dp,
                inset = 1.dp,
                jitter = 1.1.dp,
                cornerRadius = 4.dp,
                hatchGap = 5.dp,
            )
            .padding(horizontal = 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = colors.ink,
        )
    }
}
