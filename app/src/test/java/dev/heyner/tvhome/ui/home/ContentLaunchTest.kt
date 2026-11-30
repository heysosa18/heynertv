package dev.heyner.tvhome.ui.home

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentLaunchTest {
    @Test
    fun componenteDelPublicadorSePermite() =
        assertTrue(contentTargetAllowed("com.netflix.ninja", null, "com.netflix.ninja"))

    @Test
    fun componenteDeOtroPaqueteSeRechaza() =
        assertFalse(contentTargetAllowed("com.evil", null, "com.netflix.ninja"))

    @Test
    fun paqueteDeOtroSeRechaza() =
        assertFalse(contentTargetAllowed(null, "com.evil", "tv.twitch.android.app"))

    @Test
    fun intentImplicitoSeFijaAlPublicador() =
        assertTrue(contentTargetAllowed(null, null, "tv.twitch.android.app"))

    @Test
    fun componenteGanaSobrePaquete() =
        assertFalse(contentTargetAllowed("com.evil", "tv.twitch.android.app", "tv.twitch.android.app"))
}
