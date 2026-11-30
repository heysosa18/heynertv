package dev.heyner.tvhome.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkStateTest {
    @Test
    fun redConInternetValidadaEstaEnLinea() = assertTrue(isOnline(hasInternet = true, validated = true))

    /** Wi-Fi conectado a un router sin salida, o portal cautivo. */
    @Test
    fun internetSinValidarNoEstaEnLinea() = assertFalse(isOnline(hasInternet = true, validated = false))

    @Test
    fun validadaSinInternetNoEstaEnLinea() = assertFalse(isOnline(hasInternet = false, validated = true))

    @Test
    fun sinInternetNiValidarNoEstaEnLinea() = assertFalse(isOnline(hasInternet = false, validated = false))
}
