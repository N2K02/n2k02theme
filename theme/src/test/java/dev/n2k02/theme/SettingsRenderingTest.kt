package dev.n2k02.theme

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class SettingsRenderingTest {
    @get:Rule val compose = createComposeRule()
    @Test fun darkGroupedSettings() = render(true, 1f, "settings-dark")
    @Test fun largeLightGroupedSettings() = render(false, 1.5f, "settings-light-large")
    private fun render(dark: Boolean, fontScale: Float, name: String) {
        val toggles = AtomicInteger()
        val disabledClicks = AtomicInteger()
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                N2K02Theme(darkTheme = dark, dynamicColor = false) {
                    N2K02DashboardTheme {
                        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                            var destination by remember { mutableStateOf(false) }
                            var checked by remember { mutableStateOf(true) }
                            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (destination) {
                                    N2K02SettingsGroup("Sample destination") {
                                        N2K02SettingsRow("Return to settings", onClick = { destination = false })
                                    }
                                } else {
                                    N2K02SettingsGroup("General") {
                                        N2K02SettingsRow("Open sample", Icons.Filled.Info,
                                            subtitle = "Browse synthetic preferences", onClick = { destination = true })
                                        N2K02SettingsDivider()
                                        N2K02SettingsToggleRow("Sample switch", checked,
                                            { checked = it; toggles.incrementAndGet() }, Icons.Filled.Info,
                                            subtitle = "Retain the existing setting value")
                                    }
                                    N2K02SettingsGroup("App") {
                                        N2K02SettingsRow("Updates", Icons.Filled.Info,
                                            subtitle = "Version and release channels",
                                            onClick = { destination = true },
                                            trailing = { N2K02DashboardStatusChip("Update ready", N2K02DashboardTone.WARN, compact = true) })
                                        N2K02SettingsDivider()
                                        N2K02SettingsRow("Unavailable sample", Icons.Filled.Info, enabled = false,
                                            subtitle = "Not available in this fixture", onClick = { disabledClicks.incrementAndGet() })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        compose.onNodeWithText("General").assertIsDisplayed()
        compose.onNodeWithText("App").assertIsDisplayed()
        val navigation = compose.onNodeWithText("Open sample").assertIsDisplayed().assertHasClickAction()
        assertTrue(navigation.fetchSemanticsNode().boundsInRoot.height >= 56f * compose.density.density - 1f)
        val toggle = compose.onNodeWithText("Sample switch").assertIsOn()
        assertTrue(toggle.fetchSemanticsNode().boundsInRoot.height >= 56f * compose.density.density - 1f)
        compose.onNodeWithText("Updates").performScrollTo().assertIsDisplayed()
        val label = compose.onNodeWithText("Updates", useUnmergedTree = true).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val badge = compose.onNodeWithText("Update ready", useUnmergedTree = true).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Badge and row title must not overlap",
            badge.left >= label.right || badge.top >= label.bottom || label.top >= badge.bottom)
        navigation.performScrollTo()
        capture(name)
        toggle.performScrollTo().performClick().assertIsOff()
        assertEquals("One full-row toggle invokes exactly one change", 1, toggles.get())
        navigation.performScrollTo().performClick()
        compose.onNodeWithText("Sample destination").assertIsDisplayed()
        compose.onNodeWithText("Return to settings").performClick()
        compose.onNodeWithText("General").assertIsDisplayed()
        compose.onNodeWithText("Unavailable sample").performScrollTo().assertIsNotEnabled()
        assertEquals(0, disabledClicks.get())
    }
    private fun capture(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        assertTrue(bitmap.width > 0 && bitmap.height > 0)
        val colors = (0..9).flatMap { y -> (0..9).map { x ->
            bitmap.getPixel(x * (bitmap.width - 1) / 9, y * (bitmap.height - 1) / 9)
        } }.toSet()
        assertTrue(colors.size > 1)
        val module = File("theme").takeIf { it.isDirectory } ?: File(".")
        val directory = File(module, "build/reports/ui-screenshots").apply { mkdirs() }
        File(directory, "$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }
}
