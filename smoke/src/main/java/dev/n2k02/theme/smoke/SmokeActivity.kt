package dev.n2k02.theme.smoke

import android.os.Bundle
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.WindowCompat
import android.os.Build
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.n2k02.theme.*

/** Synthetic, no permissions/network or real device state. Uses the published
 * artifact just like an independent consuming application, with R8 enabled. */
class SmokeActivity : ComponentActivity() {
    private var renderedLightBars: Boolean? = null
    private fun syncBarAppearance(light: Boolean) {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) renderedLightBars?.let(::syncBarAppearance)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw the actual Compose scheme behind both system bars, including
        // three-button navigation and explicit fixture theme overrides.
        // Insets remain respected by the scaffold's safeDrawingPadding.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        @Suppress("DEPRECATION")
        window.statusBarColor = Color.TRANSPARENT
        @Suppress("DEPRECATION")
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        val large = intent.getBooleanExtra("large", false)
        val settings = intent.getBooleanExtra("settings", false)
        val light = intent.getBooleanExtra("light", large)
        val system = intent.getBooleanExtra("system", false)
        setContent {
            val dark = if (system) isSystemInDarkTheme() else !light
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density,
                if (large) 1.5f else 1f)) {
                N2K02Theme(darkTheme = dark, dynamicColor = system) {
                    N2K02DashboardTheme {
                        val barBackground = MaterialTheme.colorScheme.background.toArgb()
                        val lightBars = MaterialTheme.colorScheme.background.luminance() > 0.5f
                        SideEffect {
                            // On API35+ three-button navigation may derive its
                            // backdrop from the underlying window background.
                            window.setBackgroundDrawable(ColorDrawable(barBackground))
                            window.decorView.setBackgroundColor(barBackground)
                            @Suppress("DEPRECATION")
                            window.navigationBarColor = barBackground
                            if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
                            renderedLightBars = lightBars
                            syncBarAppearance(lightBars)
                        }
                        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                            if (settings) SettingsFixtureScaffold(large, system) else Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
                                Column(
                                    Modifier.widthIn(max = if (large) 320.dp else 480.dp)
                                        .fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    var enabled by remember { mutableStateOf(true) }
                                    var text by remember { mutableStateOf("sample query") }
                                    N2K02DashboardPanel(Modifier.fillMaxWidth()) {
                                        N2K02DashboardSectionHeader("Sample connection", Icons.Filled.Info,
                                            subtitle = "Synthetic preview only", status = "Ready to use",
                                            statusTone = N2K02DashboardTone.GOOD)
                                        N2K02DashboardMetricGrid(listOf(
                                            N2K02DashboardMetricItem("Latency", "23 ms"),
                                            N2K02DashboardMetricItem("Capacity", "42 units"),
                                            N2K02DashboardMetricItem("State", "Waiting for input",
                                                tone = N2K02DashboardTone.WARN)), preferredColumns = 3)
                                        N2K02DashboardAction("Sample action", {}, Modifier.fillMaxWidth())
                                    }
                                    N2K02DashboardPanel(Modifier.fillMaxWidth(), compact = true) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            N2K02DashboardStatusChip("Feature", N2K02DashboardTone.NEUTRAL)
                                            N2K02DashboardToggle(enabled, { enabled = it },
                                                accessibilityLabel = "Sample toggle")
                                        }
                                        N2K02DashboardSearchField(text, { text = it }, "Search sample")
                                    }
                                    N2K02StatusCard("Existing card", "Compatible control")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun SettingsFixture() {
    var destination by rememberSaveable { mutableStateOf("settings") }
    var checked by rememberSaveable { mutableStateOf(true) }
    if (destination == "sample") {
        N2K02SettingsGroup("Sample destination") {
            N2K02SettingsRow("Return to settings", onClick = { destination = "settings" })
        }
    } else if (destination == "updates") {
        var state by remember { mutableStateOf<N2K02UpdateState>(N2K02UpdateState.Available("2.0-test","Synthetic release notes")) }
        N2K02SettingsGroup("Sample updates") {
            N2K02UpdateCard("1.0-test",state,onCheck={state=N2K02UpdateState.Current},
                onDownload={state=N2K02UpdateState.Ready("2.0-test")},
                onInstall={state=N2K02UpdateState.Current},onRetry={})
            N2K02SettingsRow("Return to settings", onClick = { destination = "settings" })
        }
    } else {
        N2K02SettingsGroup("General") {
            N2K02SettingsRow("Open sample", Icons.Filled.Info, subtitle = "Browse synthetic preferences",
                onClick = { destination = "sample" })
            N2K02SettingsDivider()
            N2K02SettingsToggleRow("Sample switch", checked, { checked = it }, Icons.Filled.Info,
                subtitle = "Retain the existing setting value")
        }
        N2K02SettingsGroup("App") {
            N2K02SettingsRow("Updates", Icons.Filled.Info, subtitle = "Version and release channels",
                onClick = { destination = "updates" },
                trailing = { N2K02DashboardStatusChip("Update ready", N2K02DashboardTone.WARN, compact = true) })
            N2K02SettingsDivider()
            N2K02SettingsRow("Unavailable sample", Icons.Filled.Info, enabled = false,
                subtitle = "Not available in this fixture", onClick = { destination = "sample" })
        }
    }
}

/** Actual resolved Compose roles, non-Compose API and XML aliases must agree.
 * API35 signed system palette fixture uses real Android resources, not injected colors. */
@Composable
private fun SystemPaletteProbe() {
    LocalConfiguration.current
    val context=LocalContext.current
    val scheme=MaterialTheme.colorScheme
    val platform=N2K02PlatformPalette.resolve(context)
    val match = platform.dynamicColorApplied &&
        platform.darkTheme==isSystemInDarkTheme() &&
        platform.primary==scheme.primary.toArgb() &&
        platform.onPrimary==scheme.onPrimary.toArgb() &&
        platform.secondary==scheme.secondary.toArgb() &&
        platform.selectedContainer==scheme.secondaryContainer.toArgb() &&
        platform.onSelectedContainer==scheme.onSecondaryContainer.toArgb() &&
        platform.tertiary==scheme.tertiary.toArgb() &&
        platform.background==scheme.background.toArgb() &&
        platform.surface==scheme.surface.toArgb() &&
        platform.surfaceContainerLow==scheme.surfaceContainerLow.toArgb() &&
        platform.onSurface==scheme.onSurface.toArgb()
    val xmlMatch = platform.primary==context.getColor(dev.n2k02.theme.R.color.n2k02_control_accent) &&
        platform.onPrimary==context.getColor(dev.n2k02.theme.R.color.n2k02_control_on_accent) &&
        platform.selectedContainer==context.getColor(dev.n2k02.theme.R.color.n2k02_selected_container) &&
        platform.onSelectedContainer==context.getColor(dev.n2k02.theme.R.color.n2k02_on_selected_container) &&
        platform.surface==context.getColor(dev.n2k02.theme.R.color.n2k02_surface)
    fun hex(value:Int)=String.format(java.util.Locale.ROOT,"%06X",value and 0xFFFFFF)
    Text(if(match&&xmlMatch) "System palette verified" else "System palette mismatch",
        style=MaterialTheme.typography.labelMedium)
    Text("Palette ${if(platform.darkTheme) "dark" else "light"} primary=${hex(platform.primary)} selected=${hex(platform.selectedContainer)} onPrimary=${hex(platform.onPrimary)} onSelected=${hex(platform.onSelectedContainer)}",
        style=MaterialTheme.typography.labelSmall)
}


/** Real Material app header/navigation draw the actual shared palette roles.
 * Fixture-only: no product navigation or device functionality. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsFixtureScaffold(large: Boolean, system: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val noInsets = WindowInsets(0, 0, 0, 0)
    Scaffold(
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        containerColor = scheme.background,
        contentWindowInsets = noInsets,
        topBar = {
            TopAppBar(title = { Text("Settings") }, windowInsets = noInsets,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = scheme.surface))
        },
        bottomBar = {
            NavigationBar(containerColor = scheme.surfaceContainer, tonalElevation = 0.dp, windowInsets = noInsets) {
                NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Filled.Home, null) }, label = { Text("Home") })
                NavigationBarItem(selected = true, onClick = {}, icon = { Icon(Icons.Filled.Settings, null) }, label = { Text("Settings") })
                NavigationBarItem(selected = false, onClick = {}, icon = { Icon(Icons.Filled.Close, null) }, label = { Text("Quit") })
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = if (large) 320.dp else 480.dp)
                .fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (system) SystemPaletteProbe()
                SettingsFixture()
            }
        }
    }
}
