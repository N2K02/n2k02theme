package dev.n2k02.theme

import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalSoundEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.SoundEffect

/**
 * Light vibration when a button, switch, menu item or any other tappable control is used.
 *
 * [N2K02Theme] switches it on for the whole app, dialogs and menus included, so screens need no
 * code of their own. It follows the phone's own touch feedback setting and needs no permission.
 * Use [enabled] = false around a control that already gives its own feedback.
 */
@Composable
fun N2K02TouchFeedback(enabled: Boolean = true, content: @Composable () -> Unit) {
    val view = LocalView.current
    val current = LocalSoundEffect.current
    val effect = remember(view, current, enabled) {
        if (enabled) TouchFeedback.over(current) { view.performHapticFeedback(TouchFeedback.LIGHT) }
        else TouchFeedback.without(current)
    }
    CompositionLocalProvider(LocalSoundEffect provides effect, content = content)
}

/**
 * Compose reports every completed tap to its click sound, and only those: no scrolls, no disabled
 * controls. The normal click sound still plays when the phone has it switched on.
 */
internal class TouchFeedback private constructor(
    private val sound: SoundEffect,
    private val vibrate: () -> Unit,
) : SoundEffect {
    override fun playClickSound() {
        sound.playClickSound()
        vibrate()
    }

    companion object {
        /** The short tick, softer than the click of a keyboard key. */
        const val LIGHT = HapticFeedbackConstants.CONTEXT_CLICK

        /** A theme inside another theme must not vibrate twice. */
        fun over(current: SoundEffect, vibrate: () -> Unit): SoundEffect = TouchFeedback(without(current), vibrate)

        fun without(current: SoundEffect): SoundEffect = if (current is TouchFeedback) current.sound else current
    }
}
