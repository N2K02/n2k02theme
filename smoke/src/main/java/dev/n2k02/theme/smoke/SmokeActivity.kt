package dev.n2k02.theme.smoke

import android.os.Bundle
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.n2k02.theme.*

/** Synthetic, no permissions/network or real device state. Uses the published
 * artifact just like an independent consuming application, with R8 enabled. */
class SmokeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val large = intent.getBooleanExtra("large", false)
        val settings = intent.getBooleanExtra("settings", false)
        val light = intent.getBooleanExtra("light", large)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density,
                if (large) 1.5f else 1f)) {
                N2K02Theme(darkTheme = !light, dynamicColor = false) {
                    N2K02DashboardTheme {
                        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                            if (settings) SettingsFixtureScaffold(large) else Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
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
    var destination by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(true) }
    if (destination) {
        N2K02SettingsGroup("Sample destination") {
            N2K02SettingsRow("Return to settings", onClick = { destination = false })
        }
    } else {
        N2K02SettingsGroup("General") {
            N2K02SettingsRow("Open sample", Icons.Filled.Info, subtitle = "Browse synthetic preferences",
                onClick = { destination = true })
            N2K02SettingsDivider()
            N2K02SettingsToggleRow("Sample switch", checked, { checked = it }, Icons.Filled.Info,
                subtitle = "Retain the existing setting value")
        }
        N2K02SettingsGroup("App") {
            N2K02SettingsRow("Updates", Icons.Filled.Info, subtitle = "Version and release channels",
                onClick = { destination = true },
                trailing = { N2K02DashboardStatusChip("Update ready", N2K02DashboardTone.WARN, compact = true) })
            N2K02SettingsDivider()
            N2K02SettingsRow("Unavailable sample", Icons.Filled.Info, enabled = false,
                subtitle = "Not available in this fixture", onClick = { destination = true })
        }
    }
}


/** Real Material app header/navigation draw the actual shared palette roles.
 * Fixture-only: no product navigation or device functionality. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsFixtureScaffold(large: Boolean) {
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
                SettingsFixture()
            }
        }
    }
}
