package com.music.morphix.ui.components

import androidx.compose.material3.SwitchColors
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.music.morphix.ui.haptics.Haptic
import com.music.morphix.ui.haptics.rememberHaptics
import com.music.morphix.ui.sketch.SketchSwitch
import com.music.morphix.ui.sketch.sketchSeedOf

/**
 * Hand-drawn Sketch UI capsule switch replacing the colored iOS switch.
 * Keeps the exact same signature so every screen and settings row updates seamlessly.
 */
@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") thumbContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") colors: SwitchColors? = null,
) {
    val haptics = rememberHaptics()
    var settled by remember { mutableStateOf(false) }
    LaunchedEffect(checked) {
        if (settled) haptics.play(if (checked) Haptic.ToggleOn else Haptic.ToggleOff)
        settled = true
    }

    val interactiveModifier = if (onCheckedChange != null) {
        modifier.minimumInteractiveComponentSize()
    } else {
        modifier
    }

    SketchSwitch(
        checked = checked,
        onCheckedChange = { onCheckedChange?.invoke(it) },
        modifier = interactiveModifier,
        enabled = enabled && onCheckedChange != null,
        seed = sketchSeedOf(checked.hashCode() * 31 + 17),
    )
}
