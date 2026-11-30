package dev.heyner.tvhome.data

import dev.heyner.tvhome.data.model.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class OrderAppsTest {
    private fun app(pkg: String) = AppEntry(packageName = pkg, label = pkg, launchIntent = null)
    private fun pkgs(list: List<AppEntry>) = list.map { it.packageName }

    @Test
    fun respetaElOrdenPreferido() {
        val installed = listOf("c", "a", "b", "otra").map(::app)
        val prefs = AppPrefs(order = listOf("a", "b", "c", "otra"), hidden = setOf("otra"))
        assertEquals(listOf("a", "b", "c"), pkgs(orderApps(installed, prefs)))
    }

    @Test
    fun omitePreferidosNoInstalados() {
        val installed = listOf("a", "c").map(::app)
        assertEquals(listOf("a", "c"), pkgs(orderApps(installed, AppPrefs(listOf("a", "b", "c"), emptySet()))))
    }

    @Test
    fun excluyeTvHomeYTvProbe() {
        val installed = listOf("a", "dev.heyner.tvhome", "dev.heyner.tvprobe").map(::app)
        val prefs = AppPrefs(listOf("dev.heyner.tvhome", "a", "dev.heyner.tvprobe"), emptySet())
        assertEquals(listOf("a"), pkgs(orderApps(installed, prefs)))
    }
}
