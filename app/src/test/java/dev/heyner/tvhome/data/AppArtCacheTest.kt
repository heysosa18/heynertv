package dev.heyner.tvhome.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AppArtCacheTest {
    @Test fun claveIncluyeActualizacion() = assertEquals("a@5", artKey("a", 5))

    @Test fun claveCambiaAlActualizar() = assertNotEquals(artKey("a", 5), artKey("a", 6))
}
