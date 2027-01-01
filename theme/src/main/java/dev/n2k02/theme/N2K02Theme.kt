package dev.n2k02.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp

internal val LocalN2K02DarkTheme = compositionLocalOf<Boolean?> { null }

object N2K02Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun N2K02Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    // Observe resource configuration even when the host handles uiMode itself.
    // Dynamic color is resource-backed (e.g. wallpaper/theme overlay changes);
    // do not cache a resolved ColorScheme across configuration changes.
    LocalConfiguration.current
    val colors = resolveSystemScheme(context, darkTheme, dynamicColor).scheme
    MaterialExpressiveTheme(
        colorScheme = colors,
        motionScheme = MotionScheme.expressive(),
        shapes = MaterialTheme.shapes.copy(
            medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(28.dp),
            extraLarge = RoundedCornerShape(32.dp),
        ),
        content = { CompositionLocalProvider(LocalN2K02DarkTheme provides darkTheme) { N2K02TouchFeedback(content = content) } },
    )
}
