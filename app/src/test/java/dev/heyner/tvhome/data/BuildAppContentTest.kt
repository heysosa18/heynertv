package dev.heyner.tvhome.data

import dev.heyner.tvhome.data.model.ChannelRow
import dev.heyner.tvhome.data.model.PreviewRow
import dev.heyner.tvhome.data.model.WatchNextRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildAppContentTest {
    private val pkg = "com.example.app"

    private fun wn(id: Long, title: String?, time: Long, intent: String? = "intent:$id", p: String = pkg) =
        WatchNextRow(id, p, title, time, "https://img/$id", null, intent)

    private fun pp(id: Long, channel: Long, title: String?, intent: String? = "intent:p$id", browsable: Boolean = true, p: String = pkg) =
        PreviewRow(id, p, channel, title, browsable, "https://img/p$id", 4, intent)

    @Test
    fun watchNextOrderedByDateDescending() {
        val map = buildAppContent(emptyList(), emptyList(), listOf(wn(1, "A", 100), wn(2, "B", 300), wn(3, "C", 200)))
        val section = map.getValue(pkg).sections.first()
        assertEquals(CONTINUE_WATCHING_TITLE, section.title)
        assertEquals(listOf("B", "C", "A"), section.items.map { it.title })
    }

    @Test
    fun progresoSoloEnContinuarViendo() {
        val channels = listOf(ChannelRow(10, pkg, "Canal"))
        val row = wn(1, "A", 100).copy(positionMillis = 30_000, durationMillis = 120_000)
        val sections = buildAppContent(channels, listOf(pp(2, 10, "B")), listOf(row)).getValue(pkg).sections
        assertEquals(watchProgress(30_000, 120_000), sections[0].items.single().progress)
        assertNull(sections[1].items.single().progress)
    }

    @Test
    fun channelsWithSameNameAreMerged() {
        val channels = listOf(ChannelRow(10, pkg, "Mi lista"), ChannelRow(11, pkg, "Mi lista"), ChannelRow(12, pkg, "Otros"))
        val preview = listOf(pp(1, 10, "A"), pp(2, 11, "B"), pp(3, 12, "C"))
        val sections = buildAppContent(channels, preview, emptyList()).getValue(pkg).sections
        assertEquals(listOf("Mi lista", "Otros"), sections.map { it.title })
        assertEquals(listOf("A", "B"), sections[0].items.map { it.title })
    }

    @Test
    fun duplicateIntentAppearsOnce() {
        val channels = listOf(ChannelRow(10, pkg, "Canal"))
        val preview = listOf(pp(1, 10, "A", intent = "same"), pp(2, 10, "A otra vez", intent = "same"))
        val watchNext = listOf(wn(5, "A en watch next", 1, intent = "same"))
        val app = buildAppContent(channels, preview, watchNext).getValue(pkg)
        val all = app.sections.flatMap { it.items }
        assertEquals(1, all.count { it.intentUri == "same" })
        assertEquals(CONTINUE_WATCHING_TITLE, app.sections.single().title)
    }

    @Test
    fun rowsWithoutTitleOrIntentAreDropped() {
        val channels = listOf(ChannelRow(10, pkg, "Canal"))
        val preview = listOf(pp(1, 10, null), pp(2, 10, "Sin intent", intent = null), pp(3, 10, "  "), pp(4, 10, "Ok"))
        val watchNext = listOf(wn(5, null, 1), wn(6, "Sin intent", 2, intent = null))
        val sections = buildAppContent(channels, preview, watchNext).getValue(pkg).sections
        assertEquals(1, sections.size)
        assertEquals(listOf("Ok"), sections.single().items.map { it.title })
    }

    @Test
    fun sectionsCappedAtTwentyItems() {
        val channels = listOf(ChannelRow(10, pkg, "Canal"))
        val preview = (1L..30L).map { pp(it, 10, "P$it") }
        val watchNext = (1L..25L).map { wn(100 + it, "W$it", it) }
        val sections = buildAppContent(channels, preview, watchNext).getValue(pkg).sections
        assertEquals(2, sections.size)
        sections.forEach { assertEquals(MAX_ITEMS_PER_SECTION, it.items.size) }
    }

    @Test
    fun packageWithoutRowsIsAbsent() {
        val other = "com.other"
        val channels = listOf(ChannelRow(10, pkg, "Canal"), ChannelRow(20, other, "Vacío"))
        val preview = listOf(pp(1, 10, "A"), pp(2, 20, "Oculto", browsable = false, p = other))
        val map = buildAppContent(channels, preview, emptyList())
        assertTrue(pkg in map)
        assertFalse(other in map)
        assertFalse("com.nadie" in map)
    }
}
