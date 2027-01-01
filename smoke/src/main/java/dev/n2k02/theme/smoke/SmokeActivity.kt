package dev.n2k02.theme.smoke

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density,
                if (large) 1.5f else 1f)) {
                N2K02Theme(darkTheme = !large, dynamicColor = false) {
                    N2K02DashboardTheme {
                        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                            Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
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
