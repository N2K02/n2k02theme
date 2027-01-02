@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
package dev.n2k02.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Semantic accents, not state inference: the host supplies the actual status. */
enum class N2K02DashboardTone(private val darkAccent: Color, private val lightAccent: Color) {
    GOOD(Color(0xFF82C4A1), Color(0xFF08633E)),
    INFO(Color(0xFFD4D4D4), Color(0xFF444444)),
    WARN(Color(0xFFD8B580), Color(0xFF805000)),
    ERROR(Color(0xFFE4A1A3), Color(0xFF9E2536)),
    NEUTRAL(Color(0xFFC6C6C6), Color(0xFF525252));

    /** Resolve on the real opaque surface; text contrast is at least 4.5:1.
     * Neutral ink is the fallback for a host's unusual intermediate colors. */
    fun colorsFor(surface: Color): N2K02DashboardToneColors =
        withAccent(surface, if (surface.luminance() > 0.5f) lightAccent else darkAccent)

    /** Resolve against the actual host scheme, including Material You.
     * Existing non-composable callers may still use the neutral fallback overload. */
    fun colorsFor(surface: Color, scheme: ColorScheme): N2K02DashboardToneColors {
        val accent = when (this) {
            INFO -> scheme.primary
            NEUTRAL -> scheme.onSurfaceVariant
            ERROR -> scheme.error
            else -> if (surface.luminance() > 0.5f) lightAccent else darkAccent
        }
        return withAccent(surface, accent)
    }

    private fun withAccent(surface: Color, accent: Color): N2K02DashboardToneColors {
        val container = accent.copy(alpha = 0.15f).compositeOver(surface)
        val border = accent.copy(alpha = 0.35f).compositeOver(surface)
        val ink = accessibleInk(accent, container)
        val surfaceInk = accessibleInk(accent, surface)
        return N2K02DashboardToneColors(ink, surfaceInk, container, border)
    }

    val uiAccent: Color
        @Composable get() = MaterialTheme.colorScheme.let { colorsFor(it.surface, it).surfaceInk }
}

data class N2K02DashboardToneColors(
    val ink: Color,
    val surfaceInk: Color,
    val container: Color,
    val border: Color,
)

internal fun dashboardContrast(a: Color, b: Color): Float {
    val first = a.luminance()
    val second = b.luminance()
    return (maxOf(first, second) + 0.05f) / (minOf(first, second) + 0.05f)
}

private fun accessibleInk(preferred: Color, background: Color): Color {
    if (dashboardContrast(preferred, background) >= 4.5f) return preferred
    return if (dashboardContrast(Color.Black, background) >= dashboardContrast(Color.White, background))
        Color.Black else Color.White
}

internal fun dashboardScheme(
    original: ColorScheme,
    coolDarkPalette: Boolean,
    darkTheme: Boolean = original.surface.luminance() <= 0.5f,
): ColorScheme {
    if (!coolDarkPalette || !darkTheme) return original
    // Keep neutral charcoal for large backgrounds and tonal elevation only.
    // Controls and selected indicators inherit the platform's actual role pairs.
    // A malformed OEM role is corrected only where it would be unreadable.
    val raised = Color(0xFF2D2D2D)
    val inverse = Color(0xFFE4E4E4)
    val primary = accessibleInk(original.primary, raised)
    val secondary = accessibleInk(original.secondary, raised)
    val tertiary = accessibleInk(original.tertiary, raised)
    val error = accessibleInk(original.error, raised)
    return original.copy(
        background = Color(0xFF101010),
        onBackground = Color(0xFFF4F4F4),
        surface = Color(0xFF171717),
        surfaceDim = Color(0xFF141414),
        surfaceBright = Color(0xFF333333),
        surfaceContainerLowest = Color(0xFF101010),
        surfaceContainerLow = Color(0xFF1C1C1C),
        surfaceContainer = Color(0xFF202020),
        surfaceContainerHigh = Color(0xFF252525),
        surfaceContainerHighest = Color(0xFF2D2D2D),
        surfaceVariant = Color(0xFF2D2D2D),
        onSurface = Color(0xFFF4F4F4),
        onSurfaceVariant = Color(0xFFCACACA),
        outline = Color(0xFF828282),
        outlineVariant = Color(0xFF414141),
        primary = primary,
        onPrimary = accessibleInk(original.onPrimary, primary),
        onPrimaryContainer = accessibleInk(original.onPrimaryContainer, original.primaryContainer),
        inversePrimary = accessibleInk(original.inversePrimary, inverse),
        secondary = secondary,
        onSecondary = accessibleInk(original.onSecondary, secondary),
        onSecondaryContainer = accessibleInk(original.onSecondaryContainer, original.secondaryContainer),
        tertiary = tertiary,
        onTertiary = accessibleInk(original.onTertiary, tertiary),
        onTertiaryContainer = accessibleInk(original.onTertiaryContainer, original.tertiaryContainer),
        inverseSurface = inverse,
        inverseOnSurface = Color(0xFF232323),
        error = error,
        onError = accessibleInk(original.onError, error),
        onErrorContainer = accessibleInk(original.onErrorContainer, original.errorContainer),
        // Neutral surface tint prevents wallpaper hue washing large elevation surfaces.
        surfaceTint = Color(0xFFB8B8B8),
        scrim = Color.Black,
        // Fixed and container backgrounds remain system-defined. Their role
        // pairs are corrected only if the original pair fails contrast.
        onPrimaryFixed = accessibleInk(original.onPrimaryFixed, original.primaryFixedDim),
        onPrimaryFixedVariant = accessibleInk(original.onPrimaryFixedVariant, original.primaryFixedDim),
        onSecondaryFixed = accessibleInk(original.onSecondaryFixed, original.secondaryFixedDim),
        onSecondaryFixedVariant = accessibleInk(original.onSecondaryFixedVariant, original.secondaryFixedDim),
        onTertiaryFixed = accessibleInk(original.onTertiaryFixed, original.tertiaryFixedDim),
        onTertiaryFixedVariant = accessibleInk(original.onTertiaryFixedVariant, original.tertiaryFixedDim),
    )
}

/**
 * Optional wrapper *inside* the existing [N2K02Theme]. It changes only the
 * dark surfaces to neutral charcoal when requested, while preserving the
 * current system's control and selection role pairs. The historical
 * coolDarkPalette parameter name is retained for source/binary compatibility.
 * Light/dynamic light remains untouched;
 * opt out of the palette to use these components with the original dark
 * dynamic colors. The existing theme's click/haptic provider remains active.
 */
@Composable
fun N2K02DashboardTheme(coolDarkPalette: Boolean = true, content: @Composable () -> Unit) {
    val original = MaterialTheme.colorScheme
    MaterialTheme(
        colorScheme = dashboardScheme(original, coolDarkPalette,
            LocalN2K02DarkTheme.current ?: (original.surface.luminance() <= 0.5f)),
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = content,
    )
}

@Composable
fun N2K02DashboardPanel(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            Modifier.padding(if (compact) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
            content = content,
        )
    }
}

/** A decorative, non-interactive status indicator. State text never truncates. */
@Composable
fun N2K02DashboardStatusChip(
    text: String,
    tone: N2K02DashboardTone,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    icon: ImageVector? = null,
) {
    // Panels use surfaceContainerLow; composite the accent against that surface
    // for an opaque, contrast-tested background on either light or dark themes.
    val scheme = MaterialTheme.colorScheme
    val colors = tone.colorsFor(scheme.surfaceContainerLow, scheme)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = colors.container,
        contentColor = colors.ink,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Row(
            Modifier.padding(horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 4.dp else 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (icon != null) Icon(icon, null, Modifier.size(if (compact) 14.dp else 16.dp))
            Text(text, style = if (compact) MaterialTheme.typography.labelSmall
                else MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun DashboardIconTile(icon: ImageVector, tone: N2K02DashboardTone, compact: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() <= 0.5f
    val colors = tone.colorsFor(if (isDark) scheme.surfaceContainerHigh else scheme.surfaceContainerLow, scheme)
    Surface(
        modifier = Modifier.size(if (compact) 38.dp else 46.dp),
        shape = RoundedCornerShape(15.dp),
        color = if (isDark) scheme.surfaceContainerHigh else colors.container,
        contentColor = if (isDark) colors.surfaceInk else colors.ink,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(if (compact) 20.dp else 24.dp))
        }
    }
}

@Composable
private fun RowScope.DashboardHeaderText(title: String, subtitle: String?, icon: ImageVector,
    tone: N2K02DashboardTone, compact: Boolean) {
    DashboardIconTile(icon, tone, compact)
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Status/actions stack beneath the title in narrow layouts or large text,
 * rather than crowding or ellipsizing the title. The trailing slot is optional
 * and host-owned; use [N2K02DashboardAction] or an equivalent 48dp target. */
@Composable
fun N2K02DashboardSectionHeader(
    title: String,
    icon: ImageVector,
    tone: N2K02DashboardTone = N2K02DashboardTone.INFO,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    status: String? = null,
    statusTone: N2K02DashboardTone = tone,
    compact: Boolean = false,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val availableWidth = maxWidth
        val stack = availableWidth < 300.dp || LocalDensity.current.fontScale >= 1.3f
        if (stack) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    DashboardHeaderText(title, subtitle, icon, tone, compact)
                }
                if (status != null) N2K02DashboardStatusChip(status, statusTone, compact = compact)
                if (trailingAction != null) Box(Modifier.align(Alignment.End)) { trailingAction() }
            }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                DashboardHeaderText(title, subtitle, icon, tone, compact)
                if (status != null || trailingAction != null) {
                    Column(Modifier.widthIn(max = availableWidth * 0.42f),
                        horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        trailingAction?.invoke()
                        if (status != null) N2K02DashboardStatusChip(status, statusTone, compact = compact)
                    }
                }
            }
        }
    }
}

/** Metric values and labels remain truthful caller-supplied text. */
@Composable
fun N2K02DashboardMetric(
    label: String,
    value: String,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    tone: N2K02DashboardTone = N2K02DashboardTone.INFO,
    compact: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = if (compact) 8.dp else 12.dp)
                .semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) Icon(icon, null, Modifier.size(16.dp),
                    tint = tone.colorsFor(colors.surfaceContainerHigh, colors).surfaceInk)
                Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            }
            Text(value, style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold, color = colors.onSurface)
        }
    }
}

data class N2K02DashboardMetricItem(
    val label: String,
    val value: String,
    val icon: ImageVector? = null,
    val tone: N2K02DashboardTone = N2K02DashboardTone.INFO,
)

@Composable
fun N2K02DashboardMetricGrid(
    items: List<N2K02DashboardMetricItem>,
    modifier: Modifier = Modifier,
    preferredColumns: Int = 2,
    compact: Boolean = false,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val scale = LocalDensity.current.fontScale
        // Every metric has approximately 128dp minimum width. Large fonts use
        // one column; caller preference cannot force tiny unreadable cells.
        val fit = if (scale >= 1.3f) 1 else ((maxWidth.value + 8f) / 136f).toInt().coerceIn(1, 4)
        val columns = minOf(fit, preferredColumns.coerceIn(1, 4))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { item ->
                        N2K02DashboardMetric(item.label, item.value, item.icon, Modifier.weight(1f),
                            item.tone, compact)
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** Primary caller-owned actions: Material semantics, ripple and at least 48dp. */
@Composable
fun N2K02DashboardAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Button(onClick = onClick, modifier = modifier.heightIn(min = 48.dp), enabled = enabled) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text)
    }
}

/** Native Material switch with one complete 48dp+ accessible toggle target.
 * Compose supplies switch role and checked state without manual state labels. */
@Composable
fun N2K02DashboardToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accessibilityLabel: String,
) {
    // Single material switch: the component owns its toggle semantics and
    // uses the system role pairs, standard state layers and motion policy.
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .semantics { contentDescription = accessibilityLabel },
    )
}

/** Host-owned search text and clear action with native text-field semantics. */
@Composable
fun N2K02DashboardSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    clearAccessibilityLabel: String = "Clear search",
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        label = { Text(label) },
        shape = RoundedCornerShape(26.dp),
        leadingIcon = { Icon(Icons.Filled.Search, null) },
        trailingIcon = if (value.isNotEmpty()) {
            { IconButton(onClick = { onValueChange("") }, enabled = enabled,
                modifier = Modifier.size(48.dp)) { Icon(Icons.Filled.Close, clearAccessibilityLabel) } }
        } else null,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceContainerLow,
            unfocusedContainerColor = colors.surfaceContainerLow,
            disabledContainerColor = colors.surfaceContainerLow,
            unfocusedBorderColor = colors.outline,
        ),
    )
}
