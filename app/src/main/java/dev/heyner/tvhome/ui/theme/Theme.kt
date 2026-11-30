package dev.heyner.tvhome.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Typography
import androidx.tv.material3.darkColorScheme

object TvHomeColors {
    val BackgroundTop = Color(0xFF1B2330)
    val BackgroundBottom = Color(0xFF07090C)
    val Accent = Color(0xFF8AB4F8)
    val Surface = Color(0xFF2A2F36)
    val OnSurface = Color(0xFFE8EAED)
    val OnSurfaceMuted = Color(0xFF9AA0A6)
}

/** Márgenes de overscan de TV. */
object Overscan {
    val Horizontal = 48.dp
    val Vertical = 27.dp
}

private val ColorScheme = darkColorScheme(
    primary = TvHomeColors.Accent,
    onPrimary = Color(0xFF0B1A33),
    surface = TvHomeColors.Surface,
    onSurface = TvHomeColors.OnSurface,
    onSurfaceVariant = TvHomeColors.OnSurfaceMuted,
    background = TvHomeColors.BackgroundBottom,
    onBackground = TvHomeColors.OnSurface,
)

private val AppTypography = Typography(
    displaySmall = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Light),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelMedium = TextStyle(fontSize = 12.sp),
)

@Composable
fun TvHomeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorScheme, typography = AppTypography, content = content)
}
