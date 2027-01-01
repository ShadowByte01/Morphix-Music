package com.music.morphix.ui.replay

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.morphix.sharedui.resources.*
import com.music.morphix.ui.sketch.SketchFill
import com.music.morphix.ui.sketch.SketchTheme
import com.music.morphix.ui.sketch.drawSketchHorizontalLine
import com.music.morphix.ui.sketch.sketchBox
import com.music.morphix.ui.sketch.sketchSeedOf
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import java.util.Locale

/**
 * Classroom Whiteboard (light theme) / Blackboard (dark theme) Replay card.
 *
 * Crisp flat board surface with a double-pass hand-sketched board frame,
 * subtle chalk/marker tray line, handwritten ink/chalk text, and the Morphix
 * musical-note monogram in the top-right corner.
 */
@Composable
fun ReplayCreditCard(
    label: String,
    value: String,
    detail: String?,
    artworkUrl: String?,
    /** Whose card it is. Empty falls back to the localized listener label. */
    holder: String,
    /** `MM/YY`, or null when there is nothing to date it from. */
    memberSince: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sketch = SketchTheme.colors
    val boardSeed = sketchSeedOf("board-$label")
    Box(
        modifier = modifier
            .aspectRatio(CARD_RATIO)
            .sketchBox(
                fill = SketchFill.PAPER,
                seed = boardSeed,
                strokeWidth = 2.2.dp,
                inset = 2.dp,
                jitter = 1.6.dp,
                cornerRadius = 10.dp,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
    ) {
        // Subtle classroom board inner rail & chalk/marker tray tick at the bottom edge
        Canvas(modifier = Modifier.fillMaxSize()) {
            val y = size.height - 2.dp.toPx()
            drawSketchHorizontalLine(
                startX = 6.dp.toPx(),
                endX = size.width - 6.dp.toPx(),
                y = y,
                color = sketch.ink.copy(alpha = 0.25f),
                strokeWidthPx = 1.2.dp.toPx(),
                seed = boardSeed + 7L,
                jitterPx = 0.9.dp.toPx(),
            )
            // Small chalk/marker piece sitting on the tray
            val markerX = size.width * 0.72f
            drawLine(
                color = sketch.ink.copy(alpha = 0.55f),
                start = Offset(markerX, y - 3.dp.toPx()),
                end = Offset(markerX + 20.dp.toPx(), y - 3.dp.toPx()),
                strokeWidth = 3.2.dp.toPx(),
                cap = StrokeCap.Round,
            )
            val eraserX = size.width * 0.86f
            drawLine(
                color = sketch.ink.copy(alpha = 0.35f),
                start = Offset(eraserX, y - 4.dp.toPx()),
                end = Offset(eraserX + 14.dp.toPx(), y - 4.dp.toPx()),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Square,
            )
        }

        Column(Modifier.fillMaxSize().padding(bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(Res.string.your_listening_experience).uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 1.0.sp,
                    ),
                    fontWeight = FontWeight.W700,
                    color = sketch.graphite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    painter = painterResource(Res.drawable.ic_logo),
                    contentDescription = "Morphix",
                    tint = sketch.ink,
                    modifier = Modifier.size(24.dp),
                )
            }

            // Thin wobbly marker rule under the board heading
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
            ) {
                drawSketchHorizontalLine(
                    startX = 0f,
                    endX = size.width,
                    y = size.height * 0.5f,
                    color = sketch.ink.copy(alpha = 0.32f),
                    strokeWidthPx = 1.1.dp.toPx(),
                    seed = boardSeed + 19L,
                    jitterPx = 0.8.dp.toPx(),
                )
            }

            Spacer(Modifier.weight(1f))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 30.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.W700,
                ),
                color = sketch.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = label.uppercase(Locale.ROOT),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    letterSpacing = 1.4.sp,
                ),
                fontWeight = FontWeight.W600,
                color = sketch.graphite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.weight(0.75f))

            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = holder.ifBlank { stringResource(Res.string.default_replay_holder) }
                            .uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.W700,
                        ),
                        color = sketch.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (detail != null) {
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                            color = sketch.graphite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (memberSince != null) {
                    Spacer(Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(Res.string.member_since).uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                lineHeight = 9.sp,
                                letterSpacing = 0.8.sp,
                            ),
                            color = sketch.graphite,
                            textAlign = TextAlign.End,
                        )
                        Text(
                            text = memberSince,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                letterSpacing = 1.0.sp,
                                fontWeight = FontWeight.W700,
                            ),
                            color = sketch.ink,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Rank number styled in strict monochrome Sketch ink/graphite.
 */
@Composable
fun RankBadge(rank: Int, accent: Color, modifier: Modifier = Modifier) {
    val sketch = SketchTheme.colors
    Text(
        text = rank.toString(),
        style = if (rank == 1) {
            MaterialTheme.typography.titleLarge
        } else {
            MaterialTheme.typography.titleMedium
        },
        fontWeight = FontWeight.W700,
        color = if (rank == 1) sketch.ink else sketch.graphite,
        modifier = modifier.width(28.dp),
    )
}

/**
 * Hatched sketch stand-in tile for a genre or item with no cover art.
 */
@Composable
fun InitialTile(text: String, size: Dp, shape: Shape) {
    val sketch = SketchTheme.colors
    Box(
        Modifier
            .size(size)
            .clip(shape)
            .sketchBox(
                fill = SketchFill.HATCH,
                seed = sketchSeedOf(text),
                strokeWidth = 1.3.dp,
                inset = 1.dp,
                jitter = 1.1.dp,
                cornerRadius = 8.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.take(1).uppercase(Locale.ROOT),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.W700,
            color = sketch.ink,
        )
    }
}

/** 85.6mm × 54mm card ratio. */
private const val CARD_RATIO = 1.586f
