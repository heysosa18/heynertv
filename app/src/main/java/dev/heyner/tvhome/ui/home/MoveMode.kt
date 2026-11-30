package dev.heyner.tvhome.ui.home

/**
 * Teclas del modo mover (estilo nativo): mantener OK sobre una app la "suelta"; IZQ/DER la mueven;
 * OK o BACK la fijan. Clase pura para probarla en JVM.
 */
enum class MoveKey { Left, Right, Confirm, Back, Up, Down, Other }

sealed interface MoveEffect {
    data class Move(val delta: Int) : MoveEffect
    data object Exit : MoveEffect
    data object None : MoveEffect
}

class MoveModeKeys {
    /** OK se pulsó dentro del modo (no es el final de la pulsación larga que lo abrió). */
    private var confirmDown = false

    /**
     * [down] = pulsación (false = soltar). [repeat] = repeticiones de la tecla mantenida.
     * Todas las teclas se consumen mientras dura el modo (el foco no sale de la tarjeta).
     */
    fun onKey(key: MoveKey, down: Boolean, repeat: Int): MoveEffect = when (key) {
        // Mantener una flecha sigue moviendo (repeticiones incluidas).
        MoveKey.Left -> if (down) MoveEffect.Move(-1) else MoveEffect.None
        MoveKey.Right -> if (down) MoveEffect.Move(+1) else MoveEffect.None
        MoveKey.Confirm -> when {
            down && repeat == 0 -> { confirmDown = true; MoveEffect.None }
            // Se fija al soltar, para que el OK no llegue a la tarjeta y abra la app.
            !down && confirmDown -> { confirmDown = false; MoveEffect.Exit }
            else -> MoveEffect.None // soltar de la pulsación larga, o repeticiones
        }
        MoveKey.Back -> if (!down) MoveEffect.Exit else MoveEffect.None
        else -> MoveEffect.None
    }
}
