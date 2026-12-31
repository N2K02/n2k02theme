package dev.n2k02.theme

import android.graphics.Bitmap
import androidx.compose.material3.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalTestApi::class)
class RenderedLayoutTest {
    @get:Rule val compose = createComposeRule()

    @Test fun lightNormal() = render(false, 1f, "light-normal")
    @Test fun darkLargeText() = render(true, 1.3f, "dark-large")

    private fun render(dark: Boolean, scale: Float, name: String) {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
                N2K02Theme(darkTheme = dark, dynamicColor = false) {
                    Surface(Modifier.fillMaxSize()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            N2K02SettingsRow("Device settings", "Connection preferences")
                            N2K02PermissionRow("Local network", "Connect to your device", false, {})
                            N2K02StatusCard("Connected", "The service is available")
                            N2K02LoadingButton("Apply", false, {}, enabled = false)
                        }
                    }
                }
            }
        }
        val title = compose.onNodeWithText("Local network", useUnmergedTree = true).assertIsDisplayed()
            .fetchSemanticsNode().boundsInRoot
        val button = compose.onNodeWithText("Allow").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Permission text and action must not overlap", title.right <= button.left)
        compose.onNodeWithText("Connection preferences").assertIsDisplayed()
        compose.onNodeWithText("Connected").assertIsDisplayed()
        compose.onNodeWithText("Apply").assertIsNotEnabled()
        capture(name, scale)
    }

    // These are first-run evidence, not hand-authored pixel goldens or a device startup benchmark.
    private fun capture(name: String, fontScale: Float) {
        val started = System.nanoTime()
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val elapsed = System.nanoTime() - started
        assertTrue(bitmap.width > 0 && bitmap.height > 0)
        val colors = (0..9).flatMap { y -> (0..9).map { x ->
            bitmap.getPixel(x * (bitmap.width - 1) / 9, y * (bitmap.height - 1) / 9)
        } }.toSet()
        assertTrue("Rendered surface must not be blank", colors.size > 1)
        val module = File("theme").takeIf { it.isDirectory } ?: File(".")
        val directory = File(module, "build/reports/ui-screenshots").apply { mkdirs() }
        File(directory, "$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        File(directory, "$name.txt").writeText(
            "renderer=Robolectric-native API 35\nfontScale=$fontScale\nwidth=${bitmap.width}\nheight=${bitmap.height}\ncaptureNanos=$elapsed\n"
        )
    }

}
