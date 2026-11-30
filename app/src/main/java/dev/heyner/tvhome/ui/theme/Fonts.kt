package dev.heyner.tvhome.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import dev.heyner.tvhome.R
import dev.heyner.tvhome.data.AppFont

/** Pesos que usa la app; cada uno sale del mismo archivo variable. */
private val Weights = listOf(300, 400, 500, 600, 700)

/**
 * Familia a partir de una fuente variable (OFL, ver third_party/fonts).
 * OptionalLocal: si el archivo no carga, Compose pasa a la fuente del sistema en vez de fallar.
 */
private fun variableFamily(resId: Int): FontFamily = FontFamily(
    Weights.map { w ->
        Font(
            resId = resId,
            weight = FontWeight(w),
            loadingStrategy = FontLoadingStrategy.OptionalLocal,
            variationSettings = FontVariation.Settings(FontVariation.weight(w)),
        )
    },
)

private val Lexend by lazy { variableFamily(R.font.lexend) }
private val Outfit by lazy { variableFamily(R.font.outfit) }
private val Nunito by lazy { variableFamily(R.font.nunito) }
private val Figtree by lazy { variableFamily(R.font.figtree) }
private val Atkinson by lazy { variableFamily(R.font.atkinson_next) }

/** Familia de [font]; null = la del sistema (la de 1.1.0). */
fun fontFamilyFor(font: AppFont): FontFamily? = when (font) {
    AppFont.SYSTEM -> null
    AppFont.LEXEND -> Lexend
    AppFont.OUTFIT -> Outfit
    AppFont.NUNITO -> Nunito
    AppFont.FIGTREE -> Figtree
    AppFont.ATKINSON -> Atkinson
}
