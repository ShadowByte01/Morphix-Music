package com.music.morphix.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.halilibo.richtext.markdown.Markdown
import com.halilibo.richtext.ui.RichTextStyle
import com.halilibo.richtext.ui.material3.RichText
import com.music.morphix.R
import com.music.morphix.data.AppUpdateChecker
import com.music.morphix.ui.sketch.SketchDivider
import com.music.morphix.ui.sketch.SketchFill
import com.music.morphix.ui.sketch.SketchTheme
import com.music.morphix.ui.sketch.drawSketchHorizontalLine
import com.music.morphix.ui.sketch.sketchBox
import dev.chrisbanes.haze.HazeState

internal val ALERT_WIDTH = 300.dp
internal val ALERT_CORNER = 14.dp
internal val ACTION_HEIGHT = 46.dp
internal val SCRIM_COLOR = Color.Black.copy(alpha = 0.35f)
private val NOTES_MAX_HEIGHT = 200.dp

/**
 * Sketch-themed in-app GitHub Release updater dialog.
 * Provides direct in-app APK download/install AND a button to open the GitHub Releases page.
 */
@Composable
fun UpdateAvailableDialog(
    version: String,
    notes: String?,
    @Suppress("UNUSED_PARAMETER") hazeState: HazeState,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: () -> Unit,
    onOpenReleasePage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sketch = SketchTheme.colors
    val state by AppUpdateChecker.download.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SCRIM_COLOR)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .width(ALERT_WIDTH)
                .sketchBox(
                    fill = SketchFill.PAPER,
                    seed = 701L,
                    strokeWidth = 2.dp,
                    inset = 2.dp,
                    jitter = 1.6.dp,
                    cornerRadius = ALERT_CORNER,
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {},
                )
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Morphix Update Ready",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.W700,
                ),
                color = sketch.ink,
                textAlign = TextAlign.Center,
            )
            Text(
                text = when (state) {
                    is AppUpdateChecker.DownloadState.Downloading ->
                        "Downloading v$version… ${((state as AppUpdateChecker.DownloadState.Downloading).fraction * 100).toInt()}%"
                    is AppUpdateChecker.DownloadState.Ready ->
                        "v$version is ready to install."
                    is AppUpdateChecker.DownloadState.Failed ->
                        "Couldn’t download v$version."
                    else ->
                        "Morphix v$version is available on GitHub."
                },
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = sketch.graphite,
                textAlign = TextAlign.Center,
            )

            // Sketch progress bar while downloading
            val downloading = state as? AppUpdateChecker.DownloadState.Downloading
            if (downloading != null) {
                Canvas(
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .fillMaxWidth()
                        .height(14.dp),
                ) {
                    val cy = size.height * 0.5f
                    drawSketchHorizontalLine(
                        startX = 0f,
                        endX = size.width,
                        y = cy,
                        color = sketch.ink.copy(alpha = 0.25f),
                        strokeWidthPx = 3.dp.toPx(),
                        seed = 709L,
                        jitterPx = 1.0.dp.toPx(),
                    )
                    val fillEnd = (size.width * downloading.fraction.coerceIn(0f, 1f))
                    if (fillEnd > 2f) {
                        drawSketchHorizontalLine(
                            startX = 0f,
                            endX = fillEnd,
                            y = cy,
                            color = sketch.ink,
                            strokeWidthPx = 6.dp.toPx(),
                            seed = 719L,
                            jitterPx = 1.0.dp.toPx(),
                        )
                    }
                }
            }
            if (state is AppUpdateChecker.DownloadState.Failed) {
                Text(
                    text = (state as AppUpdateChecker.DownloadState.Failed).message,
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = sketch.ink,
                    textAlign = TextAlign.Center,
                )
            }

            if (!notes.isNullOrBlank()) {
                SketchDivider(
                    modifier = Modifier.padding(top = 14.dp),
                    seed = 727L,
                    color = sketch.ink.copy(alpha = 0.35f),
                )
                Text(
                    text = stringResource(R.string.whats_new),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = sketch.graphite,
                    textAlign = TextAlign.Start,
                )
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .heightIn(max = NOTES_MAX_HEIGHT)
                        .verticalScroll(rememberScrollState()),
                ) {
                    CompositionLocalProvider(LocalContentColor provides sketch.ink) {
                        RichText(style = RichTextStyle.Default) {
                            Markdown(notes)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            when (state) {
                is AppUpdateChecker.DownloadState.Downloading -> {
                    SketchUpdaterButton(
                        label = stringResource(R.string.cancel),
                        primary = false,
                        onClick = onCancelDownload,
                    )
                }
                is AppUpdateChecker.DownloadState.Ready -> {
                    SketchUpdaterButton(
                        label = "Install Now",
                        primary = true,
                        onClick = onInstall,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(Modifier.weight(1f)) {
                            SketchUpdaterButton(
                                label = "Releases",
                                primary = false,
                                onClick = onOpenReleasePage,
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            SketchUpdaterButton(
                                label = stringResource(R.string.later),
                                primary = false,
                                onClick = onDismiss,
                            )
                        }
                    }
                }
                is AppUpdateChecker.DownloadState.Failed -> {
                    SketchUpdaterButton(
                        label = stringResource(R.string.try_again),
                        primary = true,
                        onClick = onDownload,
                    )
                    Spacer(Modifier.height(8.dp))
                    SketchUpdaterButton(
                        label = stringResource(R.string.open_releases_page),
                        primary = false,
                        onClick = onOpenReleasePage,
                    )
                }
                else -> {
                    SketchUpdaterButton(
                        label = "Update (In App)",
                        primary = true,
                        onClick = onDownload,
                    )
                    Spacer(Modifier.height(8.dp))
                    SketchUpdaterButton(
                        label = stringResource(R.string.open_releases_page),
                        primary = false,
                        onClick = onOpenReleasePage,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.remind_me_later),
                        style = MaterialTheme.typography.bodyMedium,
                        color = sketch.graphite,
                        modifier = Modifier
                            .clickable(onClick = onDismiss)
                            .padding(vertical = 6.dp, horizontal = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SketchUpdaterButton(
    label: String,
    primary: Boolean,
    onClick: () -> Unit,
) {
    val sketch = SketchTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ACTION_HEIGHT)
            .sketchBox(
                fill = if (primary) SketchFill.INK else SketchFill.PAPER,
                seed = (label.hashCode().toLong() and 0x7FFFFFFFL).coerceAtLeast(7L),
                strokeWidth = 1.5.dp,
                inset = 2.dp,
                jitter = 1.3.dp,
                cornerRadius = 10.dp,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            color = if (primary) sketch.paper else sketch.ink,
            maxLines = 1,
        )
    }
}

/**
 * Shared Sketch-styled full-bleed action row kept for other alert dialogs in the app.
 */
@Composable
internal fun AlertAction(
    label: String,
    emphasised: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    destructive: Boolean = false,
) {
    val sketch = SketchTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ACTION_HEIGHT)
            .background(if (pressed) sketch.ink.copy(alpha = 0.09f) else Color.Transparent)
            .clickable(
                enabled = enabled,
                indication = null,
                interactionSource = interactionSource,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 17.sp,
                fontWeight = if (emphasised) FontWeight.W700 else FontWeight.W500,
            ),
            color = sketch.ink.copy(alpha = if (enabled) 1f else 0.4f),
        )
    }
}

@Composable
internal fun AlertRule(modifier: Modifier = Modifier) {
    SketchDivider(
        modifier = modifier,
        seed = 733L,
        strokeWidth = 0.9.dp,
        color = SketchTheme.colors.ink.copy(alpha = 0.25f),
    )
}
