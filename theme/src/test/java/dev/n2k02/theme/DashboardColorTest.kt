package dev.n2k02.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.*
import org.junit.Test

class DashboardColorTest {
    private fun green() = darkColorScheme(
        primary = Color(0xFFA7DAB5), onPrimary = Color(0xFF123A20),
        primaryContainer = Color(0xFF244D34), onPrimaryContainer = Color(0xFFE0FFE7),
        secondary = Color(0xFFB6CCBA), onSecondary = Color(0xFF23392B),
        secondaryContainer = Color(0xFF3A5142), onSecondaryContainer = Color(0xFFD4EAD8),
        tertiary = Color(0xFFB3D1E4), onTertiary = Color(0xFF193646),
        tertiaryContainer = Color(0xFF314D60), onTertiaryContainer = Color(0xFFD0EBFF),
        inversePrimary = Color(0xFF186238),
    )
    private fun orange() = darkColorScheme(
        primary = Color(0xFFFFB870), onPrimary = Color(0xFF4D2500),
        primaryContainer = Color(0xFF703600), onPrimaryContainer = Color(0xFFFFDCB9),
        secondary = Color(0xFFE8C4A9), onSecondary = Color(0xFF422A19),
        secondaryContainer = Color(0xFF5A422C), onSecondaryContainer = Color(0xFFFFDCC0),
        tertiary = Color(0xFFD3CA9B), onTertiary = Color(0xFF383017),
        tertiaryContainer = Color(0xFF50482B), onTertiaryContainer = Color(0xFFF1E6B4),
        inversePrimary = Color(0xFF854000),
    )

    @Test fun paletteIsExplicitlyOptInAndNeverChangesLightTheme() {
        val dark = green()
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
        assertEquals(Color(0xFFB8B8B8), modern.surfaceTint)
        val surfaces = listOf(modern.surfaceContainerLowest, modern.surfaceContainerLow,
            modern.surfaceContainer, modern.surfaceContainerHigh, modern.surfaceContainerHighest)
        assertTrue(surfaces.zipWithNext().all { (lower, raised) -> lower.luminance() < raised.luminance() })
        val neutralRoles = surfaces + listOf(modern.background, modern.onBackground,
            modern.surface, modern.surfaceDim, modern.surfaceBright, modern.surfaceVariant,
            modern.onSurface, modern.onSurfaceVariant, modern.outline, modern.outlineVariant,
            modern.inverseSurface, modern.inverseOnSurface, modern.surfaceTint)
        for (color in neutralRoles) {
            assertEquals("large surface must be monochrome", color.red, color.green, 0f)
            assertEquals(color.green, color.blue, 0f)
            assertEquals(1f, color.alpha, 0f)
        }
        // Explicit app/system dark choice remains authoritative if an unusual
        // platform surface is unexpectedly bright.
        assertEquals(Color(0xFF101010), dashboardScheme(light,true,darkTheme=true).background)
    }

    @Test fun twoPlatformPalettesKeepTheirActualControlPairsAndSelectionColors() {
        for (original in listOf(green(),orange())) {
            val modern = dashboardScheme(original,true)
            assertEquals(original.primary, modern.primary)
            assertEquals(original.onPrimary, modern.onPrimary)
            assertEquals(original.primaryContainer, modern.primaryContainer)
            assertEquals(original.onPrimaryContainer, modern.onPrimaryContainer)
            assertEquals(original.secondary, modern.secondary)
            assertEquals(original.onSecondary, modern.onSecondary)
            assertEquals(original.secondaryContainer, modern.secondaryContainer)
            assertEquals(original.onSecondaryContainer, modern.onSecondaryContainer)
            assertEquals(original.tertiary, modern.tertiary)
            assertEquals(original.onTertiary, modern.onTertiary)
            assertEquals(original.tertiaryContainer, modern.tertiaryContainer)
            assertEquals(original.onTertiaryContainer, modern.onTertiaryContainer)
            assertEquals(original.inversePrimary, modern.inversePrimary)
            assertEquals(original.error, modern.error)
            assertEquals(original.errorContainer, modern.errorContainer)
            assertEquals(original.primaryFixed, modern.primaryFixed)
            assertEquals(original.secondaryFixed, modern.secondaryFixed)
            assertEquals(original.tertiaryFixed, modern.tertiaryFixed)
            assertReadable(modern)
            val p=platformPalette(modern,true,true)
            assertTrue(p.darkTheme && p.dynamicColorApplied)
            assertEquals(modern.primary.toArgb(),p.primary)
            assertEquals(modern.onPrimary.toArgb(),p.onPrimary)
            assertEquals(modern.secondaryContainer.toArgb(),p.selectedContainer)
            assertEquals(modern.onSecondaryContainer.toArgb(),p.onSelectedContainer)
            assertEquals(modern.background.toArgb(),p.background)
            assertEquals(modern.surfaceContainerLow.toArgb(),p.surfaceContainerLow)
            assertEquals(N2K02DashboardTone.INFO.colorsFor(modern.surface,modern).surfaceInk,modern.primary)
            assertEquals(N2K02DashboardTone.NEUTRAL.colorsFor(modern.surface,modern).surfaceInk,modern.onSurfaceVariant)
        }
        assertNotEquals(dashboardScheme(green(),true).primary,dashboardScheme(orange(),true).primary)
        assertNotEquals(dashboardScheme(green(),true).secondaryContainer,dashboardScheme(orange(),true).secondaryContainer)
        assertEquals(dashboardScheme(green(),true).surface,dashboardScheme(orange(),true).surface)
    }

    @Test fun invalidOemForegroundPairIsCorrectedButValidContainerRetained(){
        val original=darkColorScheme(primary=Color(0xFF232323),onPrimary=Color(0xFF232323),
            secondaryContainer=Color(0xFF4A4439),onSecondaryContainer=Color(0xFF4A4439))
        val modern=dashboardScheme(original,true)
        assertEquals(original.secondaryContainer,modern.secondaryContainer)
        assertNotEquals(original.primary,modern.primary)
        assertReadable(modern)
    }

    private fun assertReadable(s:ColorScheme) {
        val pairs = listOf(s.onSurface to s.surface,s.onBackground to s.background,
            s.onSurface to s.surfaceContainerLow,s.primary to s.background,
            s.onSurfaceVariant to s.surfaceContainerHigh,s.onSurfaceVariant to s.surfaceContainerLow,
            s.onPrimary to s.primary,s.onPrimaryContainer to s.primaryContainer,
            s.onSecondary to s.secondary,s.onSecondaryContainer to s.secondaryContainer,
            s.onTertiary to s.tertiary,s.onTertiaryContainer to s.tertiaryContainer,
            s.inverseOnSurface to s.inverseSurface,s.inversePrimary to s.inverseSurface,
            s.onError to s.error,s.onErrorContainer to s.errorContainer,
            s.onPrimaryFixed to s.primaryFixedDim,s.onPrimaryFixedVariant to s.primaryFixedDim,
            s.onSecondaryFixed to s.secondaryFixedDim,s.onSecondaryFixedVariant to s.secondaryFixedDim,
            s.onTertiaryFixed to s.tertiaryFixedDim,s.onTertiaryFixedVariant to s.tertiaryFixedDim)
        for ((ink, background) in pairs) assertTrue("readable role: $ink / $background",
            dashboardContrast(ink,background) >= 4.5f)
    }

    @Test fun readableStatusInkOnLightDarkAndIntermediateSurfaces() {
        val surfaces = listOf(Color(0xFF1C1C1C),Color(0xFF252525),Color.White,
            Color(0xFFF7F8FA),Color(0xFF999999),Color(0xFF777777),Color(0xFF202020),
            Color(0xFF446688),Color(0xFF89AA77))
        for(surface in surfaces) for(tone in N2K02DashboardTone.entries) {
            val variants = listOf(tone.colorsFor(surface),
                tone.colorsFor(surface,green()),tone.colorsFor(surface,orange()),
                tone.colorsFor(surface,lightColorScheme()))
            for(colors in variants) {
                assertEquals(1f,colors.container.alpha,0f)
                assertTrue("$tone on $surface",dashboardContrast(colors.ink,colors.container)>=4.5f)
                assertTrue("$tone on original $surface",dashboardContrast(colors.surfaceInk,surface)>=4.5f)
            }
        }
        val modern=dashboardScheme(green(),true)
        val semantic=listOf(N2K02DashboardTone.GOOD,N2K02DashboardTone.WARN,N2K02DashboardTone.ERROR)
        assertEquals(3,semantic.map{it.colorsFor(modern.surface,modern).container}.distinct().size)
        val neutral=N2K02DashboardTone.NEUTRAL.colorsFor(modern.surface).ink
        assertEquals(neutral.red,neutral.green,0f);assertEquals(neutral.green,neutral.blue,0f)
    }
}
