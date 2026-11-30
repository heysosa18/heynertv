package dev.heyner.tvhome.home

import dev.heyner.tvhome.data.HomeLongPressAction
import dev.heyner.tvhome.home.HomeLongPress.Action
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeLongPressTest {
    @Test
    fun pulsacionCortaAbreTvHome() {
        val h = HomeLongPress()
        assertEquals(Action.StartTimer, h.onDown(0))
        assertEquals(Action.OpenHome, h.onUp())
        assertEquals(Action.None, h.onTimeout()) // el temporizador tardío no hace nada
    }

    @Test
    fun mantenerAbreAjustesYSoltarNoHaceNada() {
        val h = HomeLongPress()
        h.onDown(0)
        assertEquals(Action.None, h.onDown(1)) // repetición
        assertEquals(Action.OpenSettings, h.onTimeout())
        assertEquals(Action.None, h.onTimeout())
        assertEquals(Action.None, h.onUp())
    }

    @Test
    fun trasUnaLargaLaSiguienteCortaVuelveAAbrirTvHome() {
        val h = HomeLongPress()
        h.onDown(0); h.onTimeout(); h.onUp()
        assertEquals(Action.StartTimer, h.onDown(0))
        assertEquals(Action.OpenHome, h.onUp())
    }

    @Test
    fun soltarSinDownEsCorta() {
        assertEquals(Action.OpenHome, HomeLongPress().onUp())
    }

    // A5: qué hace mantener HOME según el ajuste.
    @Test
    fun mantenerHomeSegunElAjuste() {
        assertEquals(Action.OpenSettings, longPressAction(HomeLongPressAction.SYSTEM_SETTINGS))
        assertEquals(Action.OpenAppSettings, longPressAction(HomeLongPressAction.APP_SETTINGS))
        assertEquals(Action.None, longPressAction(HomeLongPressAction.NOTHING))
    }
}
