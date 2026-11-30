package dev.heyner.tvhome.ui.home

/**
 * Para diálogos que se abren con una pulsación larga: ignora el resto de esa pulsación, para que
 * al soltar no se active la primera opción. Lógica pura (probada en JVM).
 *
 * Solo un DOWN con `repeatCount == 0` es una pulsación nueva hecha dentro del diálogo. Las
 * repeticiones (`repeatCount > 0`), que el control físico sigue enviando mientras se mantiene la
 * tecla, y el UP final pertenecen a la pulsación que abrió el diálogo.
 */
class OpeningKeyGuard {
    private var sawFreshDown = false

    /** true = consumir la tecla (no llega a las opciones). */
    fun consume(isDown: Boolean, repeatCount: Int): Boolean {
        if (isDown && repeatCount == 0) sawFreshDown = true
        return !sawFreshDown
    }
}
