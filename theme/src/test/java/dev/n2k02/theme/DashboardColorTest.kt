package dev.n2k02.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class DashboardColorTest {
    @Test fun paletteIsExplicitlyOptInAndNeverChangesLightTheme() {
        val dark = darkColorScheme()
        val light = lightColorScheme(primary = Color(0xFF396E4F), surface = Color(0xFFFFF7E4))
        assertSame(dark, dashboardScheme(dark, false))
        assertSame(light, dashboardScheme(light, true))
        val modern = dashboardScheme(dark, true)
        assertEquals(Color(0xFF0C0E16), modern.background)
        assertEquals(Color(0xFF121520), modern.surface)
        assertEquals(Color(0xFF191D2A), modern.surfaceContainerLow)
        assertEquals(Color(0xFF232838), modern.surfaceContainerHigh)
        assertEquals(dark.tertiary, modern.tertiary)
        assertTrue(dashboardContrast(modern.onSurface, modern.surface) >= 4.5f)
        assertTrue(dashboardContrast(modern.onBackground, modern.background) >= 4.5f)
        assertTrue(dashboardContrast(modern.onSurface, modern.surfaceContainerLow) >= 4.5f)
        assertTrue(dashboardContrast(modern.primary, modern.background) >= 4.5f)
        assertTrue(dashboardContrast(modern.onSurfaceVariant, modern.surfaceContainerHigh) >= 4.5f)
        assertTrue(dashboardContrast(modern.onSurfaceVariant, modern.surfaceContainerLow) >= 4.5f)
        assertTrue(dashboardContrast(modern.onPrimary, modern.primary) >= 4.5f)
        assertTrue(dashboardContrast(modern.onErrorContainer, modern.errorContainer) >= 4.5f)
    }

    @Test fun readableStatusInkOnLightDarkAndIntermediateSurfaces() {
        val surfaces = listOf(Color(0xFF191D2A), Color(0xFF232838), Color.White,
            Color(0xFFF7F8FA), Color(0xFF999999), Color(0xFF777777), Color(0xFF202020),
            Color(0xFF446688), Color(0xFF89AA77))
        for (surface in surfaces) for (tone in N2K02DashboardTone.entries) {
            val colors = tone.colorsFor(surface)
            assertEquals(1f, colors.container.alpha, 0f)
            assertTrue("$tone on $surface", dashboardContrast(colors.ink, colors.container) >= 4.5f)
            assertTrue("$tone on original $surface", dashboardContrast(colors.surfaceInk, surface) >= 4.5f)
        }
        assertNotEquals(N2K02DashboardTone.GOOD.colorsFor(Color.White).container,
            N2K02DashboardTone.ERROR.colorsFor(Color.White).container)
    }
}
