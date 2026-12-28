package dev.n2k02.theme

import android.view.View
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.SoundEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TouchFeedbackTest {
    @get:Rule val compose = createComposeRule()

    private lateinit var screen: View
    private var used = 0

    private fun show(content: @Composable () -> Unit) = compose.setContent {
        N2K02Theme(dynamicColor = false) {
            screen = LocalView.current
            Column { content() }
        }
    }

    private fun tapped(tag: String): Int {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
        return compose.runOnUiThread { shadowOf(screen).lastHapticFeedbackPerformed() }
    }

    @Test fun aButtonVibratesLightlyAndStillWorks() {
        show { Button(onClick = { used++ }, modifier = Modifier.testTag("x")) { Text("Go") } }
        assertEquals(TouchFeedback.LIGHT, tapped("x"))
        assertEquals(1, used)
    }

    @Test fun anIconButtonVibrates() {
        show { IconButton(onClick = {}, modifier = Modifier.testTag("x")) { Text("i") } }
        assertEquals(TouchFeedback.LIGHT, tapped("x"))
    }

    @Test fun aSwitchVibrates() {
        show { Switch(checked = false, onCheckedChange = { used++ }, modifier = Modifier.testTag("x")) }
        assertEquals(TouchFeedback.LIGHT, tapped("x"))
        assertEquals(1, used)
    }

    @Test fun rowsThatActAsSwitchesOrLinksVibrate() {
        show { Text("Row", Modifier.testTag("x").toggleable(false) { used++ }) }
        assertEquals(TouchFeedback.LIGHT, tapped("x"))
        assertEquals(1, used)
    }

    @Test fun aButtonInADialogVibrates() {
        show {
            AlertDialog(onDismissRequest = {}, confirmButton = {
                TextButton(onClick = {}, modifier = Modifier.testTag("x")) { Text("OK") }
            })
        }
        assertEquals(TouchFeedback.LIGHT, tapped("x"))
    }

    @Test fun aMenuItemVibrates() {
        show {
            DropdownMenu(expanded = true, onDismissRequest = {}) {
                DropdownMenuItem(text = { Text("Item") }, onClick = {}, modifier = Modifier.testTag("x"))
            }
        }
        assertEquals(TouchFeedback.LIGHT, tapped("x"))
    }

    @Test fun aDisabledButtonStaysStill() {
        show { Button(onClick = {}, enabled = false, modifier = Modifier.testTag("x")) { Text("Go") } }
        assertEquals(NOTHING, tapped("x"))
    }

    @Test fun aControlCanOptOut() {
        show { N2K02TouchFeedback(enabled = false) { Text("Quiet", Modifier.testTag("x").clickable { used++ }) } }
        assertEquals(NOTHING, tapped("x"))
        assertEquals(1, used)
    }

    @Test fun nestedThemesVibrateOnceAndKeepTheClickSound() {
        val events = mutableListOf<String>()
        val phone = object : SoundEffect {
            override fun playClickSound() { events += "sound" }
        }
        val outer = TouchFeedback.over(phone) { events += "outer" }
        TouchFeedback.over(outer) { events += "inner" }.playClickSound()
        assertEquals(listOf("sound", "inner"), events)
        events.clear()
        TouchFeedback.without(outer).playClickSound()
        assertEquals(listOf("sound"), events)
    }

    private companion object {
        /** What Robolectric reports for a view that never vibrated. */
        const val NOTHING = -1
    }
}
