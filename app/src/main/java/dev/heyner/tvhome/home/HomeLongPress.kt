package dev.heyner.tvhome.home

/**
 * Pulsación corta / larga del botón Home (método A). Clase pura para probarla en JVM; el servicio
 * pone el temporizador y llama a [onTimeout] cuando vence.
 *  - Soltar antes del tiempo → abrir TvHome.
 *  - Mantener → al vencer el tiempo se abren los Ajustes del sistema (sin esperar a soltar), y
 *    el soltar posterior no hace nada.
 */
class HomeLongPress {
    enum class Action { None, OpenHome, OpenSettings, StartTimer }

    private var down = false
    private var longFired = false

    /** DOWN de HOME. Las repeticiones de la tecla mantenida no reinician nada. */
    fun onDown(repeatCount: Int): Action {
        if (repeatCount > 0 || down) return Action.None
        down = true
        longFired = false
        return Action.StartTimer
    }

    fun onTimeout(): Action {
        if (!down || longFired) return Action.None
        longFired = true
        return Action.OpenSettings
    }

    fun onUp(): Action {
        // UP sin DOWN visto (p. ej. el servicio se activó con la tecla pulsada): pulsación corta.
        val wasLong = down && longFired
        down = false
        longFired = false
        return if (wasLong) Action.None else Action.OpenHome
    }

    companion object {
        /** Igual que el tiempo de pulsación larga por defecto de Android. */
        const val LONG_PRESS_MS = 500L
    }
}
