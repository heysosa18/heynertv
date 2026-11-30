package dev.heyner.tvhome.ui.home

import dev.heyner.tvhome.data.model.AppContent
import dev.heyner.tvhome.data.model.ContentItem
import dev.heyner.tvhome.data.model.ContentSection
import dev.heyner.tvhome.data.model.TvContentResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShelfLogicTest {

    // 1. posterWidthDp
    @Test
    fun posterWidthByAspect() {
        assertEquals(113, posterWidthDp(2f / 3f))
        assertEquals(302, posterWidthDp(16f / 9f))
        assertEquals(302, posterWidthDp(null))
        assertEquals(302, posterWidthDp(Float.NaN))
        assertEquals(302, posterWidthDp(0f))
        assertEquals(302, posterWidthDp(-1f))
        assertEquals(100, posterWidthDp(0.1f))
        assertEquals(320, posterWidthDp(10f))
    }

    // 2. resolveLaunch
    @Test
    fun resolveLaunchInvalidOpensApp() {
        assertEquals(LaunchTarget.OpenApp, resolveLaunch(null))
        assertEquals(LaunchTarget.OpenApp, resolveLaunch(""))
        assertEquals(LaunchTarget.OpenApp, resolveLaunch("   "))
        assertEquals(LaunchTarget.OpenApp, resolveLaunch("sin esquema"))
        assertEquals(LaunchTarget.OpenApp, resolveLaunch("intent:#Intent;component=a/.B"))
    }

    @Test
    fun resolveLaunchValidOpensContent() {
        val intent = "intent:#Intent;component=com.limelight/.ShortcutTrampoline;S.Name=PC;end"
        val https = "https://app.primevideo.com/watch?gti=x"
        val twitch = "twitch://game/IRL?tt_content=launcher"
        assertEquals(LaunchTarget.OpenContent(intent), resolveLaunch(intent))
        assertEquals(LaunchTarget.OpenContent(https), resolveLaunch(https))
        assertEquals(LaunchTarget.OpenContent(twitch), resolveLaunch(twitch))
    }

    // 3. Debounce del foco
    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun threeFastFocusChangesEmitOnce() = runTest {
        val content = MutableStateFlow<TvContentResult?>(
            TvContentResult.Ok(mapOf("a" to app("a"), "b" to app("b"), "c" to app("c"))),
        )
        val focused = MutableStateFlow<String?>(null)
        val out = mutableListOf<ShelfState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            shelfStates(focused, content, 250).toList(out)
        }
        runCurrent()
        focused.value = "a"
        advanceTimeBy(100)
        focused.value = "b"
        advanceTimeBy(100)
        focused.value = "c"
        advanceTimeBy(300)
        runCurrent()
        assertEquals(1, out.size)
        assertEquals("c", out.single().packageName)
        assertTrue(out.single() is ShelfState.Content)
    }

    // 4. El foco en la tira (o el engranaje) no cambia focusedPackage
    @Test
    fun shelfFocusDoesNotChangeFocusedPackage() {
        val focus = HomeFocus()
        focus.onDockFocused("com.amazon.amazonvideo.livingroom")
        focus.onShelfFocused(item("tv.twitch.android.app", "x"))
        assertEquals("com.amazon.amazonvideo.livingroom", focus.focusedPackage.value)
        assertEquals(FocusArea.Shelf, focus.area.value)
        focus.onSettingsFocused()
        assertEquals("com.amazon.amazonvideo.livingroom", focus.focusedPackage.value)
        focus.onDockFocused("com.netflix.ninja")
        assertEquals("com.netflix.ninja", focus.focusedPackage.value)
        assertEquals(FocusArea.Dock, focus.area.value)
    }

    // Extra: estados y aplanado
    @Test
    fun shelfStateForCases() {
        val ok = TvContentResult.Ok(mapOf("a" to app("a")))
        assertTrue(shelfStateFor("a", ok) is ShelfState.Content)
        assertEquals(ShelfState.Empty("rcn"), shelfStateFor("rcn", ok))
        assertEquals(ShelfState.PermissionMissing, shelfStateFor("a", TvContentResult.PermissionMissing))
        assertEquals(ShelfState.Loading, shelfStateFor("a", null))
    }

    @Test
    fun flattenRenamesContinueWatchingAndMarksSections() {
        val app = AppContent(
            "p",
            listOf(
                ContentSection("Continuar viendo", listOf(item("p", "1"), item("p", "2"))),
                ContentSection("Otros", listOf(item("p", "3"))),
            ),
        )
        val e = flattenShelf(app)
        assertEquals(listOf("Seguir viendo", null, "Otros"), e.map { it.sectionTitle })
        assertEquals(listOf(true, false, false), e.map { it.isFirst })
        assertEquals(listOf(false, false, true), e.map { it.isLast })
    }

    // Reintento de pósters: solo los que fallaron, y solo con red.
    @Test
    fun soloSeReintentanLosPostersFallidosCuandoHayRed() {
        assertTrue(shouldRetryPoster(online = true, failed = true, posterUri = "https://x/p.jpg"))
        assertFalse(shouldRetryPoster(online = false, failed = true, posterUri = "https://x/p.jpg"))
        assertFalse(shouldRetryPoster(online = true, failed = false, posterUri = "https://x/p.jpg"))
        assertFalse(shouldRetryPoster(online = true, failed = true, posterUri = null))
    }

    private fun item(pkg: String, id: String) = ContentItem(id, pkg, "T$id", null, "intent:$id", 2f / 3f)
    private fun app(pkg: String) = AppContent(pkg, listOf(ContentSection("S", listOf(item(pkg, "1")))))
}
