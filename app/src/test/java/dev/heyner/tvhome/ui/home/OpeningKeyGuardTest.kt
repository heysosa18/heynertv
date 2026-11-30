package dev.heyner.tvhome.ui.home

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** El diálogo abierto con una pulsación larga ignora el final de esa pulsación. */
class OpeningKeyGuardTest {

    @Test
    fun soltarSinPulsarDentroSeIgnora() {
        val g = OpeningKeyGuard()
        assertTrue(g.consume(isDown = false, repeatCount = 0))
    }

    // Control físico: al mantener OK llegan repeticiones (DOWN con repeatCount > 0) ya con el
    // diálogo abierto. Siguen siendo la misma pulsación: el UP tampoco debe seleccionar.
    @Test
    fun repeticionesDeLaPulsacionQueAbrioNoCuentan() {
        val g = OpeningKeyGuard()
        assertTrue(g.consume(isDown = true, repeatCount = 5))
        assertTrue(g.consume(isDown = true, repeatCount = 6))
        assertTrue(g.consume(isDown = false, repeatCount = 0))
    }

    @Test
    fun unaPulsacionNuevaDentroFuncionaNormal() {
        val g = OpeningKeyGuard()
        g.consume(isDown = true, repeatCount = 3)
        g.consume(isDown = false, repeatCount = 0)
        assertFalse(g.consume(isDown = true, repeatCount = 0))
        assertFalse(g.consume(isDown = false, repeatCount = 0))
        // Mantener dentro del diálogo (repeticiones de una pulsación nueva) tampoco se bloquea.
        assertFalse(g.consume(isDown = true, repeatCount = 0))
        assertFalse(g.consume(isDown = true, repeatCount = 1))
        assertFalse(g.consume(isDown = false, repeatCount = 0))
    }
}
