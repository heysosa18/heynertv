package dev.heyner.tvhome.ui.backdrop

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class BackdropLogicTest {

    private val red = 0xFFE50914.toInt()
    private val white = 0xFFFFFFFF.toInt()

    // dominantColor
    @Test
    fun dominantColorCases() {
        assertEquals(red, dominantColor(IntArray(100) { red }))
        assertEquals(DEFAULT_BACKDROP_COLOR, dominantColor(IntArray(100) { white }))
        assertEquals(DEFAULT_BACKDROP_COLOR, dominantColor(IntArray(100) { 0xFF000000.toInt() }))
        assertEquals(DEFAULT_BACKDROP_COLOR, dominantColor(IntArray(0)))
        // Transparentes ignorados aunque tengan color.
        assertEquals(red, dominantColor(IntArray(100) { if (it < 90) 0x1000FF00 else red }))
        // Banner blanco con letras rojas (tipo Netflix) → rojo.
        assertEquals(red, dominantColor(IntArray(100) { if (it < 80) white else red }))
    }

    @Test
    fun darkenSixtyPercent() {
        assertEquals(0xFF5B0308.toInt(), darken(red, 0.4f))
    }

    // Debounce de 400 ms y cancelación
    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun threeFastFocusChangesGenerateOnce() = runTest {
        val focused = MutableStateFlow<String?>(null)
        val started = mutableListOf<String>()
        val out = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            backdropStates(focused, 400) { pkg ->
                started += pkg
                delay(100)
                pkg
            }.toList(out)
        }
        runCurrent()
        focused.value = "a"
        advanceTimeBy(150)
        focused.value = "b"
        advanceTimeBy(150)
        focused.value = "c"
        advanceTimeBy(1000)
        runCurrent()
        assertEquals(listOf("c"), started)
        assertEquals(listOf("c"), out)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun focusChangeCancelsGenerationInProgress() = runTest {
        val focused = MutableStateFlow<String?>("a")
        val cancelled = mutableListOf<String>()
        val out = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            backdropStates(focused, 400) { pkg ->
                try {
                    if (pkg == "a") awaitCancellation()
                    pkg
                } finally {
                    if (pkg == "a") cancelled += "a"
                }
            }.toList(out)
        }
        advanceTimeBy(500) // "a" empezó y no termina
        focused.value = "b"
        advanceTimeBy(500)
        runCurrent()
        assertEquals(listOf("a"), cancelled)
        assertEquals(listOf("b"), out)
    }
}
