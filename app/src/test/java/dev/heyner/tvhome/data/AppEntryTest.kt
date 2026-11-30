package dev.heyner.tvhome.data

import android.graphics.drawable.Drawable
import dev.heyner.tvhome.data.model.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AppEntryTest {
    @Test
    fun mismaAppConLambdasDistintasEsIgual() {
        // Cada lambda captura su propio valor: son dos objetos distintos, como en cada recarga.
        fun app(banner: Drawable?) =
            AppEntry("a", "A", null, updatedAt = 1, loadBanner = { banner }, loadIcon = { banner })
        val primera = app(null)
        val segunda = app(null)

        assertEquals(primera, segunda)
        assertEquals(primera.hashCode(), segunda.hashCode())
    }

    @Test
    fun actualizacionCambiaIgualdad() {
        assertNotEquals(
            AppEntry("a", "A", null, updatedAt = 1),
            AppEntry("a", "A", null, updatedAt = 2),
        )
    }

    @Test
    fun otraActividadDeLanzamientoCambiaIgualdad() {
        // Una app puede cambiar de actividad sin actualizarse: el intent guardado ya no sirve.
        assertNotEquals(
            AppEntry("a", "A", null, updatedAt = 1, launchComponent = "a/.Principal"),
            AppEntry("a", "A", null, updatedAt = 1, launchComponent = "a/.Navidad"),
        )
    }

    @Test
    fun otroNombreUOtroPaqueteNoEsIgual() {
        val app = AppEntry("a", "A", null, updatedAt = 1)

        assertNotEquals(app, AppEntry("a", "B", null, updatedAt = 1))
        assertNotEquals(app, AppEntry("b", "A", null, updatedAt = 1))
    }
}
