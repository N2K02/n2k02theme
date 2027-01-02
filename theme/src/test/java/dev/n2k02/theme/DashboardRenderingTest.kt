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
class DashboardRenderingTest {
    @get:Rule val compose = createComposeRule()

    @Test fun darkDashboard() = render(true, 1f, "dashboard-dark")
    @Test fun lightLargeTextDashboard() = render(false, 1.5f, "dashboard-light-large")

    private fun render(dark: Boolean, scale: Float, name: String) {
        val clicks = AtomicInteger(0)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
                N2K02Theme(darkTheme = dark, dynamicColor = false) {
                    N2K02DashboardTheme {
                        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                            var enabled by remember { mutableStateOf(true) }
                            var search by remember { mutableStateOf("sample query") }
                            Column(
                                Modifier.verticalScroll(rememberScrollState()).padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                N2K02DashboardPanel(Modifier.fillMaxWidth()) {
                                    N2K02DashboardSectionHeader("Sample connection", Icons.Filled.Info,
                                        N2K02DashboardTone.INFO, subtitle = "Synthetic preview only",
                                        status = "Ready to use", statusTone = N2K02DashboardTone.GOOD)
                                    N2K02DashboardMetricGrid(listOf(
                                        N2K02DashboardMetricItem("Latency", "23 ms"),
                                        N2K02DashboardMetricItem("Capacity", "42 units"),
                                        N2K02DashboardMetricItem("State", "Waiting for input", tone = N2K02DashboardTone.WARN),
                                    ), preferredColumns = 3)
                                    N2K02DashboardAction("Sample action", { clicks.incrementAndGet() },
                                        Modifier.fillMaxWidth())
                                }
                                N2K02DashboardPanel(Modifier.fillMaxWidth(), compact = true) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        N2K02DashboardStatusChip("Feature", N2K02DashboardTone.NEUTRAL)
                                        N2K02DashboardToggle(enabled, { enabled = it },
                                            accessibilityLabel = "Sample toggle")
                                    }
                                    N2K02DashboardSearchField(search, { search = it }, label = "Search sample",
                                        clearAccessibilityLabel = "Clear sample")
                                }
                                // Existing public components remain usable inside the opt-in wrapper.
                                N2K02StatusCard("Existing card", "Compatible control")
                            }
                        }
                    }
                }
            }
        }
        val title = compose.onNodeWithText("Sample connection", useUnmergedTree = true)
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val status = compose.onNodeWithText("Ready to use", useUnmergedTree = true)
            .assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Title and status cannot overlap",
            title.right <= status.left || title.bottom <= status.top || status.bottom <= title.top)
        compose.onNodeWithText("Synthetic preview only", useUnmergedTree = true).assertIsDisplayed()
        val m1 = compose.onNodeWithText("Latency", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val m2 = compose.onNodeWithText("Capacity", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        if (scale >= 1.3f) assertTrue("Large text metrics must stack", m2.top > m1.bottom)
        capture(name)
        val action = compose.onNodeWithText("Sample action").performScrollTo().assertIsDisplayed()
        action.performClick()
        assertEquals(1, clicks.get())
        val toggle = compose.onNodeWithContentDescription("Sample toggle").performScrollTo().assertIsOn()
        val box = toggle.fetchSemanticsNode().boundsInRoot
        assertTrue("Toggle hit target too small", box.width >= 48f * compose.density.density - 1f &&
            box.height >= 48f * compose.density.density - 1f)
        toggle.performClick().assertIsOff()
        compose.onNodeWithContentDescription("Clear sample").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithContentDescription("Clear sample").assertDoesNotExist()
        compose.onNodeWithText("Existing card").performScrollTo().assertIsDisplayed()
    }

    private fun capture(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        assertTrue(bitmap.width > 0 && bitmap.height > 0)
        val colors = (0..9).flatMap { y -> (0..9).map { x ->
            bitmap.getPixel(x * (bitmap.width - 1) / 9, y * (bitmap.height - 1) / 9)
        } }.toSet()
        assertTrue("Dashboard screenshot must not be blank", colors.size > 1)
        val module = File("theme").takeIf { it.isDirectory } ?: File(".")
        val directory = File(module, "build/reports/ui-screenshots").apply { mkdirs() }
        File(directory, "$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }
}
