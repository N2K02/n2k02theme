package dev.n2k02.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.*
import org.junit.Test

class DashboardColorTest {
    @Test fun paletteIsExplicitlyOptInAndNeverChangesLightTheme() {
        val dark = darkColorScheme(primary = Color(0xFF84BDFF))
        val light = lightColorScheme(primary = Color(0xFF396E4F), surface = Color(0xFFFFF7E4))
        assertSame(dark, dashboardScheme(dark, false))
        assertSame(light, dashboardScheme(light, true))
        val modern = dashboardScheme(dark, true)
        assertEquals(Color(0xFF101010), modern.background)
        assertEquals(Color(0xFF171717), modern.surface)
        assertEquals(Color(0xFF1C1C1C), modern.surfaceContainerLow)
        assertEquals(Color(0xFF202020), modern.surfaceContainer)
        assertEquals(Color(0xFF252525), modern.surfaceContainerHigh)
        assertEquals(Color(0xFF2D2D2D), modern.surfaceContainerHighest)
        assertEquals(Color(0xFFDCDCDC), modern.primary)
        assertEquals(Color(0xFF363636), modern.secondaryContainer)
        assertEquals(Color(0xFFB8B8B8), modern.surfaceTint)
        val surfaces = listOf(modern.surfaceContainerLowest, modern.surfaceContainerLow,
            modern.surfaceContainer, modern.surfaceContainerHigh, modern.surfaceContainerHighest)
        assertTrue(surfaces.zipWithNext().all { (lower, raised) -> lower.luminance() < raised.luminance() })
        val neutralRoles = surfaces + listOf(modern.background, modern.onBackground,
            modern.surface, modern.surfaceDim, modern.surfaceBright, modern.surfaceVariant,
            modern.onSurface, modern.onSurfaceVariant, modern.outline, modern.outlineVariant,
            modern.primary, modern.onPrimary, modern.primaryContainer, modern.onPrimaryContainer,
            modern.secondary, modern.onSecondary, modern.secondaryContainer, modern.onSecondaryContainer,
            modern.tertiary, modern.onTertiary, modern.tertiaryContainer, modern.onTertiaryContainer,
            modern.inversePrimary, modern.inverseSurface, modern.inverseOnSurface, modern.surfaceTint,
            modern.primaryFixed, modern.primaryFixedDim, modern.onPrimaryFixed, modern.onPrimaryFixedVariant,
            modern.secondaryFixed, modern.secondaryFixedDim, modern.onSecondaryFixed, modern.onSecondaryFixedVariant,
            modern.tertiaryFixed, modern.tertiaryFixedDim, modern.onTertiaryFixed, modern.onTertiaryFixedVariant)
        for (color in neutralRoles) {
            assertEquals("ordinary surface/control must be monochrome", color.red, color.green, 0f)
            assertEquals("ordinary surface/control must be monochrome", color.green, color.blue, 0f)
            assertEquals(1f, color.alpha, 0f)
        }
        val pairs = listOf(modern.onSurface to modern.surface, modern.onBackground to modern.background,
            modern.onSurface to modern.surfaceContainerLow, modern.primary to modern.background,
            modern.onSurfaceVariant to modern.surfaceContainerHigh, modern.onSurfaceVariant to modern.surfaceContainerLow,
            modern.onPrimary to modern.primary, modern.onPrimaryContainer to modern.primaryContainer,
            modern.onSecondary to modern.secondary, modern.onSecondaryContainer to modern.secondaryContainer,
            modern.onTertiary to modern.tertiary, modern.onTertiaryContainer to modern.tertiaryContainer,
            modern.inverseOnSurface to modern.inverseSurface, modern.inversePrimary to modern.inverseSurface,
            modern.onError to modern.error, modern.onErrorContainer to modern.errorContainer,
            modern.onPrimaryFixed to modern.primaryFixedDim, modern.onPrimaryFixedVariant to modern.primaryFixedDim,
            modern.onSecondaryFixed to modern.secondaryFixedDim, modern.onSecondaryFixedVariant to modern.secondaryFixedDim,
            modern.onTertiaryFixed to modern.tertiaryFixedDim, modern.onTertiaryFixedVariant to modern.tertiaryFixedDim)
        for ((ink, background) in pairs) assertTrue("readable text/control contrast: $ink / $background",
            dashboardContrast(ink, background) >= 4.5f)
    }

    @Test fun readableStatusInkOnLightDarkAndIntermediateSurfaces() {
        val surfaces = listOf(Color(0xFF1C1C1C), Color(0xFF252525), Color.White,
            Color(0xFFF7F8FA), Color(0xFF999999), Color(0xFF777777), Color(0xFF202020),
            Color(0xFF446688), Color(0xFF89AA77))
        for (surface in surfaces) for (tone in N2K02DashboardTone.entries) {
            val colors = tone.colorsFor(surface)
            assertEquals(1f, colors.container.alpha, 0f)
            assertTrue("$tone on $surface", dashboardContrast(colors.ink, colors.container) >= 4.5f)
            assertTrue("$tone on original $surface", dashboardContrast(colors.surfaceInk, surface) >= 4.5f)
        }
        val dark = Color(0xFF1C1C1C)
        val semantic = N2K02DashboardTone.entries.map { it.colorsFor(dark).container }
        assertEquals("small real-status hues remain distinct", N2K02DashboardTone.entries.size, semantic.distinct().size)
        val info = N2K02DashboardTone.INFO.colorsFor(dark).ink
        assertTrue("restrained information accent", maxOf(info.red, info.green, info.blue) - minOf(info.red, info.green, info.blue) < 0.18f)
        val neutral = N2K02DashboardTone.NEUTRAL.colorsFor(dark).ink
        assertEquals(neutral.red, neutral.green, 0f)
        assertEquals(neutral.green, neutral.blue, 0f)
        assertNotEquals(N2K02DashboardTone.GOOD.colorsFor(Color.White).container,
            N2K02DashboardTone.ERROR.colorsFor(Color.White).container)
    }
}
