package dev.heyner.tvhome.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test

class MoveModeKeysTest {
    @Test
    fun soltarLaPulsacionLargaNoFija() {
        val k = MoveModeKeys()
        // El modo empieza durante la pulsación larga: llegan repeticiones y el soltar.
        assertEquals(MoveEffect.None, k.onKey(MoveKey.Confirm, down = true, repeat = 5))
        assertEquals(MoveEffect.None, k.onKey(MoveKey.Confirm, down = false, repeat = 0))
    }

    @Test
    fun okNuevoFijaAlSoltar() {
        val k = MoveModeKeys()
        k.onKey(MoveKey.Confirm, down = false, repeat = 0) // fin de la pulsación larga
        assertEquals(MoveEffect.None, k.onKey(MoveKey.Confirm, down = true, repeat = 0))
        assertEquals(MoveEffect.Exit, k.onKey(MoveKey.Confirm, down = false, repeat = 0))
    }

    @Test
    fun flechasMuevenTambienAlMantener() {
        val k = MoveModeKeys()
        assertEquals(MoveEffect.Move(-1), k.onKey(MoveKey.Left, down = true, repeat = 0))
        assertEquals(MoveEffect.Move(+1), k.onKey(MoveKey.Right, down = true, repeat = 3))
        assertEquals(MoveEffect.None, k.onKey(MoveKey.Right, down = false, repeat = 0))
    }

    @Test
    fun backFijaYArribaAbajoNoHacenNada() {
        val k = MoveModeKeys()
        assertEquals(MoveEffect.None, k.onKey(MoveKey.Up, down = true, repeat = 0))
        assertEquals(MoveEffect.None, k.onKey(MoveKey.Down, down = true, repeat = 0))
        assertEquals(MoveEffect.None, k.onKey(MoveKey.Back, down = true, repeat = 0))
        assertEquals(MoveEffect.Exit, k.onKey(MoveKey.Back, down = false, repeat = 0))
    }
}
