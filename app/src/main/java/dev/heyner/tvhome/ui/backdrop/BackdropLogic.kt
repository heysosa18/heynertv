package dev.heyner.tvhome.ui.backdrop

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.mapLatest

// Lógica pura del fondo por app (sin Android), probada en JVM.
// Diseño final de P5b (decisión del usuario): degradado con el color de la app (sin logo
// ni pósters). El mosaico de pósters y la marca de agua del logo se descartaron.

const val BACKDROP_DEBOUNCE_MS = 400L

/** Gris azulado si el banner no tiene un color útil. */
const val DEFAULT_BACKDROP_COLOR: Int = 0xFF3A4A5C.toInt()

private fun r(p: Int) = (p shr 16) and 0xFF
private fun g(p: Int) = (p shr 8) and 0xFF
private fun b(p: Int) = p and 0xFF

/**
 * Color promedio de un banner (píxeles ARGB). Ignora los casi transparentes, casi blancos y
 * casi negros; si no queda ninguno → [DEFAULT_BACKDROP_COLOR].
 */
fun dominantColor(pixels: IntArray): Int {
    var sr = 0L
    var sg = 0L
    var sb = 0L
    var n = 0L
    for (p in pixels) {
        if ((p ushr 24) < 128) continue
        val pr = r(p); val pg = g(p); val pb = b(p)
        if (pr > 225 && pg > 225 && pb > 225) continue
        if (pr < 30 && pg < 30 && pb < 30) continue
        sr += pr; sg += pg; sb += pb; n++
    }
    if (n == 0L) return DEFAULT_BACKDROP_COLOR
    return (0xFF shl 24) or ((sr / n).toInt() shl 16) or ((sg / n).toInt() shl 8) or (sb / n).toInt()
}

/** Multiplica RGB por [factor] (0..1). 0.4 = oscurecido al 60 %. */
fun darken(color: Int, factor: Float): Int {
    val f = factor.coerceIn(0f, 1f)
    return (0xFF shl 24) or ((r(color) * f).toInt() shl 16) or ((g(color) * f).toInt() shl 8) or (b(color) * f).toInt()
}

/**
 * Fondo de la app enfocada: el foco se debouncea [debounceMs] y cada cambio cancela la
 * generación en curso ([mapLatest]).
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
fun <T> backdropStates(
    focusedPackage: Flow<String?>,
    debounceMs: Long = BACKDROP_DEBOUNCE_MS,
    generate: suspend (String) -> T,
): Flow<T> =
    focusedPackage.debounce(debounceMs)
        .filterNotNull()
        .distinctUntilChanged()
        .mapLatest { generate(it) }
