package dev.n2k02.theme

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.toArgb

internal data class ResolvedSystemScheme(val scheme: ColorScheme, val dynamic: Boolean)

/** One resolver shared by both Compose and non-Compose Android surfaces. */
internal fun resolveSystemScheme(context: Context, darkTheme: Boolean, dynamicColor: Boolean): ResolvedSystemScheme {
    if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        try {
            return ResolvedSystemScheme(
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context),
                true,
            )
        } catch (_: Resources.NotFoundException) {
            // An OEM may not expose a complete dynamic-color resource set.
        }
    }
    return ResolvedSystemScheme(if (darkTheme) darkColorScheme() else lightColorScheme(), false)
}

/** ARGB roles for traditional Views, RemoteViews, widget/overlay rendering and
 * window adapters. Resolve again with the current Context after a configuration
 * change or on widget rerender: no static/disk cache or system settings mutation.
 * Explicit user-selected indicator colors and media artwork remain host-owned. */
data class N2K02PlatformPalette internal constructor(
    val darkTheme: Boolean,
    val dynamicColorApplied: Boolean,
    val background: Int,
    val onBackground: Int,
    val surface: Int,
    val onSurface: Int,
    val onSurfaceVariant: Int,
    val surfaceVariant: Int,
    val surfaceContainerLowest: Int,
    val surfaceContainerLow: Int,
    val surfaceContainer: Int,
    val surfaceContainerHigh: Int,
    val surfaceContainerHighest: Int,
    val outline: Int,
    val outlineVariant: Int,
    val primary: Int,
    val onPrimary: Int,
    val primaryContainer: Int,
    val onPrimaryContainer: Int,
    val secondary: Int,
    val onSecondary: Int,
    val secondaryContainer: Int,
    val onSecondaryContainer: Int,
    val tertiary: Int,
    val onTertiary: Int,
    val tertiaryContainer: Int,
    val onTertiaryContainer: Int,
    val error: Int,
    val onError: Int,
    val errorContainer: Int,
    val onErrorContainer: Int,
    val inverseSurface: Int,
    val inverseOnSurface: Int,
    val inversePrimary: Int,
) {
    /** Standard Material 3 navigation selected indicator and its content. */
    val selectedContainer: Int get() = secondaryContainer
    val onSelectedContainer: Int get() = onSecondaryContainer

    companion object {
        @JvmStatic
        @JvmOverloads
        fun resolve(
            context: Context,
            darkTheme: Boolean = context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES,
            dynamicColor: Boolean = true,
            coolDarkPalette: Boolean = true,
        ): N2K02PlatformPalette {
            val resolved = resolveSystemScheme(context, darkTheme, dynamicColor)
            return platformPalette(dashboardScheme(resolved.scheme, coolDarkPalette, darkTheme), darkTheme, resolved.dynamic)
        }
    }
}

internal fun platformPalette(scheme: ColorScheme, dark: Boolean, dynamic: Boolean) = N2K02PlatformPalette(
    darkTheme = dark,
    dynamicColorApplied = dynamic,
    background = scheme.background.toArgb(),
    onBackground = scheme.onBackground.toArgb(),
    surface = scheme.surface.toArgb(),
    onSurface = scheme.onSurface.toArgb(),
    onSurfaceVariant = scheme.onSurfaceVariant.toArgb(),
    surfaceVariant = scheme.surfaceVariant.toArgb(),
    surfaceContainerLowest = scheme.surfaceContainerLowest.toArgb(),
    surfaceContainerLow = scheme.surfaceContainerLow.toArgb(),
    surfaceContainer = scheme.surfaceContainer.toArgb(),
    surfaceContainerHigh = scheme.surfaceContainerHigh.toArgb(),
    surfaceContainerHighest = scheme.surfaceContainerHighest.toArgb(),
    outline = scheme.outline.toArgb(),
    outlineVariant = scheme.outlineVariant.toArgb(),
    primary = scheme.primary.toArgb(),
    onPrimary = scheme.onPrimary.toArgb(),
    primaryContainer = scheme.primaryContainer.toArgb(),
    onPrimaryContainer = scheme.onPrimaryContainer.toArgb(),
    secondary = scheme.secondary.toArgb(),
    onSecondary = scheme.onSecondary.toArgb(),
    secondaryContainer = scheme.secondaryContainer.toArgb(),
    onSecondaryContainer = scheme.onSecondaryContainer.toArgb(),
    tertiary = scheme.tertiary.toArgb(),
    onTertiary = scheme.onTertiary.toArgb(),
    tertiaryContainer = scheme.tertiaryContainer.toArgb(),
    onTertiaryContainer = scheme.onTertiaryContainer.toArgb(),
    error = scheme.error.toArgb(),
    onError = scheme.onError.toArgb(),
    errorContainer = scheme.errorContainer.toArgb(),
    onErrorContainer = scheme.onErrorContainer.toArgb(),
    inverseSurface = scheme.inverseSurface.toArgb(),
    inverseOnSurface = scheme.inverseOnSurface.toArgb(),
    inversePrimary = scheme.inversePrimary.toArgb(),
)
