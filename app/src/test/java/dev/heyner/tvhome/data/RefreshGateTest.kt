package dev.heyner.tvhome.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RefreshGateTest {
    private val gate = RefreshGate()

    @Test
    fun cambioActivoRecargaYa() = assertTrue(gate.onChange())

    @Test
    fun cambioEnSegundoPlanNoRecarga() {
        gate.setActive(false)
        assertFalse(gate.onChange())
    }

    @Test
    fun cambioEnSegundoPlanRecargaAlVolver() {
        gate.setActive(false)
        gate.onChange()
        assertTrue(gate.setActive(true))
    }

    @Test
    fun volverSinCambiosNoRecarga() {
        gate.setActive(false)
        assertFalse(gate.setActive(true))
    }

    @Test
    fun soloUnaRecargaPorVuelta() {
        gate.setActive(false)
        gate.onChange()
        gate.setActive(true)
        gate.setActive(false)
        assertFalse(gate.setActive(true))
    }
}
