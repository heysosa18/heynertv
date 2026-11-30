package dev.heyner.tvhome.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeSettingTest {
    @Test
    fun valorExactoPorLauncher() {
        assertEquals(
            "dev.heyner.tvhome/dev.heyner.tvhome.home.HomeButtonService",
            accessibilitySettingValue(HomeTarget.TvHome),
        )
        assertEquals(
            "com.spocky.projengmenu/com.spocky.projengmenu.services.ProjectivyAccessibilityService",
            accessibilitySettingValue(HomeTarget.Projectivy),
        )
    }

    @Test
    fun unSoloServicioSinSeparadores() {
        HomeTarget.entries.forEach { assertFalse(accessibilitySettingValue(it).contains(':')) }
    }

    @Test
    fun detectaServicioActivo() {
        val tv = accessibilitySettingValue(HomeTarget.TvHome)
        val proj = accessibilitySettingValue(HomeTarget.Projectivy)
        assertTrue(isTvHomeServiceEnabled(tv, 1))
        assertTrue(isTvHomeServiceEnabled("$proj:$tv", 1))
        assertTrue(isTvHomeServiceEnabled("dev.heyner.tvhome/.home.HomeButtonService", 1))
        assertFalse(isTvHomeServiceEnabled(tv, 0))
        assertFalse(isTvHomeServiceEnabled(proj, 1))
        assertFalse(isTvHomeServiceEnabled(null, 1))
        assertFalse(isTvHomeServiceEnabled("", 1))
    }
}
