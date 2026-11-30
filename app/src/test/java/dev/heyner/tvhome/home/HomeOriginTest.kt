package dev.heyner.tvhome.home

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeOriginTest {

    @Test
    fun launcherxAndSystemUiDoNotHideTvHome() {
        val t = ForegroundTracker(self = "dev.heyner.tvhome")
        t.onWindow("dev.heyner.tvhome")
        t.onWindow("com.google.android.apps.tv.launcherx")
        t.onWindow("com.android.systemui")
        t.onWindow(null)
        t.onWindow("com.android.tv.settings", paneChange = true) // panel tardío de Ajustes (visto en P9)
        assertTrue(t.inSelf())
        t.onWindow("com.netflix.ninja")
        t.onWindow("com.google.android.apps.tv.launcherx")
        assertFalse(t.inSelf())
    }

    @Test
    fun slowLauncherStillCountsAsHomeInTvHome() {
        assertTrue(isHomeInTvHome(msSincePause = 1500, fromTvHome = true)) // launcherx lento (P8)
        assertTrue(isHomeInTvHome(msSincePause = 50, fromTvHome = false)) // método A
        assertFalse(isHomeInTvHome(msSincePause = 60_000, fromTvHome = false)) // desde otra app
    }
}
