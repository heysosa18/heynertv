package dev.heyner.tvhome.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WatchProgressTest {
    @Test
    fun posicionSobreDuracion() {
        assertEquals(0.25f, watchProgress(30_000, 120_000))
    }

    @Test
    fun datosAusentesOInvalidosSinBarra() {
        assertNull(watchProgress(null, 120_000))
        assertNull(watchProgress(30_000, null))
        assertNull(watchProgress(30_000, 0))
        assertNull(watchProgress(0, 120_000))
        assertNull(watchProgress(-5, 120_000))
        assertNull(watchProgress(30_000, -1))
    }

    @Test
    fun posicionMayorQueDuracionLlenaLaBarra() {
        assertEquals(1f, watchProgress(200_000, 120_000))
    }
}
