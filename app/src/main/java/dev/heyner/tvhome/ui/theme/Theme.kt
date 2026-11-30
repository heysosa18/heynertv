package dev.heyner.tvhome.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.heyner.tvhome.data.AppFont
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.LocalTextStyle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.ProvideTextStyle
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

/** Los 4 estilos que la app personaliza; el resto son los de tv-material. */
private val BaseTypography = Typography(
    displaySmall = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Light),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelMedium = TextStyle(fontSize = 12.sp),
)

/** Los 15 estilos con [family]; null deja la fuente del sistema. */
fun appTypography(family: FontFamily?): Typography {
    if (family == null) return BaseTypography
    val b = BaseTypography
    fun TextStyle.f() = copy(fontFamily = family)
    return Typography(
        displayLarge = b.displayLarge.f(), displayMedium = b.displayMedium.f(), displaySmall = b.displaySmall.f(),
        headlineLarge = b.headlineLarge.f(), headlineMedium = b.headlineMedium.f(), headlineSmall = b.headlineSmall.f(),
        titleLarge = b.titleLarge.f(), titleMedium = b.titleMedium.f(), titleSmall = b.titleSmall.f(),
        bodyLarge = b.bodyLarge.f(), bodyMedium = b.bodyMedium.f(), bodySmall = b.bodySmall.f(),
        labelLarge = b.labelLarge.f(), labelMedium = b.labelMedium.f(), labelSmall = b.labelSmall.f(),
    )
}

/**
 * Tema de la app. Además de la tipografía, [ProvideTextStyle] fija la familia en el estilo
 * por defecto: muchos `Text` solo indican `fontSize`.
 */
@Composable
fun TvHomeTheme(font: AppFont = AppFont.SYSTEM, content: @Composable () -> Unit) {
    val family = fontFamilyFor(font)
    val typography = remember(family) { appTypography(family) }
    MaterialTheme(colorScheme = ColorScheme, typography = typography) {
        ProvideTextStyle(LocalTextStyle.current.copy(fontFamily = family), content = content)
    }
}
