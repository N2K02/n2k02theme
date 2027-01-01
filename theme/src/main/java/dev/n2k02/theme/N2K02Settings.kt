package dev.n2k02.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** LocalADB-style optional label and grouped surface. Host owns the page header, scroll and navigation. */
@Composable
fun N2K02SettingsGroup(
    title: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            Text(title, style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp).semantics { heading() })
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(content = content)
        }
    }
}

/** Only between rows inside the same group. */
@Composable
fun N2K02SettingsDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant)
}

/** Full-width navigation or info row. Trailing badges are host-owned and non-interactive;
 * provide a separate row for independent actions. Chevron is decorative. */
@Composable
fun N2K02SettingsRow(
    title: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    showChevron: Boolean = onClick != null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val actionModifier = if (onClick != null)
        Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
    else Modifier
    val trailingContent: (@Composable () -> Unit)? = if (showChevron || trailing != null) {
        {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                trailing?.invoke()
                if (showChevron) Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.38f))
            }
        }
    } else null
    SettingsRowLayout(title, subtitle, icon, modifier.then(actionModifier), enabled, trailingContent)
}

/** Single full-row switch action; visual switch is not a nested click target. */
@Composable
fun N2K02SettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    SettingsRowLayout(
        title, subtitle, icon,
        modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch,
            onValueChange = onCheckedChange),
        enabled,
        trailing = { Switch(checked = checked, onCheckedChange = null, enabled = enabled) },
    )
}

@Composable
private fun SettingsRowLayout(
    title: String,
    subtitle: String?,
    icon: ImageVector?,
    modifier: Modifier,
    enabled: Boolean,
    trailing: (@Composable () -> Unit)?,
) {
    BoxWithConstraints(
        modifier.fillMaxWidth().heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        val availableWidth = maxWidth
        val stackTrailing = availableWidth < 260.dp || LocalDensity.current.fontScale >= 1.3f
        val headline = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.38f)
        val supporting = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.38f)
        val words: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, color = headline)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = supporting)
                }
            }
        }
        if (stackTrailing && trailing != null) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (icon != null) Icon(icon, contentDescription = null,
                        modifier = Modifier.size(24.dp), tint = supporting)
                    Box(Modifier.weight(1f)) { words() }
                }
                Box(Modifier.align(Alignment.End)) { trailing() }
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) Icon(icon, contentDescription = null,
                    modifier = Modifier.size(24.dp), tint = supporting)
                Box(Modifier.weight(1f)) { words() }
                if (trailing != null) Box(Modifier.widthIn(max = availableWidth * 0.44f)) { trailing() }
            }
        }
    }
}
