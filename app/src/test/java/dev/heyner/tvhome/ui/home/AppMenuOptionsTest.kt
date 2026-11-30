package dev.heyner.tvhome.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppMenuOptionsTest {
    @Test
    fun conVariasAppsHayTresOpciones() {
        assertEquals(listOf(AppMenuOption.MOVE, AppMenuOption.HIDE, AppMenuOption.INFO), appMenuOptions(3))
    }

    @Test
    fun ultimaAppNoSePuedeOcultar() {
        assertEquals(listOf(AppMenuOption.MOVE, AppMenuOption.INFO), appMenuOptions(1))
    }

    // Al ocultar la app enfocada, el foco pasa a una vecina del dock.
    @Test
    fun alOcultarElFocoPasaALaSiguiente() {
        assertEquals("c", focusAfterHide("b", listOf("a", "b", "c")))
    }

    @Test
    fun alOcultarLaUltimaElFocoPasaALaAnterior() {
        assertEquals("b", focusAfterHide("c", listOf("a", "b", "c")))
    }

    @Test
    fun sinVecinaNoHayDestino() {
        assertNull(focusAfterHide("a", listOf("a")))
        assertNull(focusAfterHide("x", listOf("a", "b")))
    }
}
