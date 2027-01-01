package dev.n2k02.theme

import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.graphics.Color
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class PlatformPaletteTest {
    @Test @Config(sdk=[28],qualifiers="night")
    fun legacyNightFallbackAndXmlStayNeutralAndReadable() {
        val context=ApplicationProvider.getApplicationContext<android.content.Context>()
        val p=N2K02PlatformPalette.resolve(context)
        assertTrue(p.darkTheme)
        assertFalse(p.dynamicColorApplied)
        assertEquals(0xFF101010.toInt(),p.background)
        assertEquals(0xFF171717.toInt(),p.surface)
        assertEquals(context.getColor(R.color.n2k02_window_background),p.background)
        assertEquals(context.getColor(R.color.n2k02_surface),p.surface)
        val xmlAccent=context.getColor(R.color.n2k02_control_accent)
        val xmlInk=context.getColor(R.color.n2k02_control_on_accent)
        assertTrue(dashboardContrast(Color(xmlAccent),Color(xmlInk))>=4.5f)
    }

    @Test @Config(sdk=[28],qualifiers="notnight")
    fun freshContextConfigurationReresolvesModeWithoutStaticCache(){
        val context=ApplicationProvider.getApplicationContext<android.content.Context>()
        val light=N2K02PlatformPalette.resolve(context)
        assertFalse(light.darkTheme)
        assertFalse(light.dynamicColorApplied)
        assertTrue(dashboardContrast(Color(light.primary),Color(light.onPrimary))>=4.5f)
        val config=Configuration(context.resources.configuration)
        config.uiMode=(config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or Configuration.UI_MODE_NIGHT_YES
        val dark=N2K02PlatformPalette.resolve(context.createConfigurationContext(config))
        assertTrue(dark.darkTheme)
        assertNotEquals(light.background,dark.background)
        assertEquals(0xFF101010.toInt(),dark.background)
    }
}
