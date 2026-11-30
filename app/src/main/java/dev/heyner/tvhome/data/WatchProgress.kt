package dev.heyner.tvhome.data

/**
 * Fracción vista (0..1] de un ítem de "Continuar viendo"; null = sin barra (dato ausente,
 * duración no positiva o nada visto).
 */
fun watchProgress(positionMillis: Long?, durationMillis: Long?): Float? {
    if (positionMillis == null || durationMillis == null) return null
    if (positionMillis <= 0 || durationMillis <= 0) return null
    return (positionMillis.toFloat() / durationMillis).coerceAtMost(1f)
}
