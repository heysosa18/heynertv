package dev.heyner.tvhome.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Hay conexión si la red dice dar Internet y Android lo ha comprobado. */
fun isOnline(hasInternet: Boolean, validated: Boolean): Boolean = hasInternet && validated

/** Margen para que la red se conecte tras arrancar antes de dar por hecho que no hay. */
private const val NO_NETWORK_GRACE_MS = 10_000L

/**
 * Sigue la red por defecto del sistema. Empieza en true para no mostrar el aviso al arrancar.
 * Necesita `ACCESS_NETWORK_STATE`.
 */
class NetworkState(context: Context) {
    private val manager = context.getSystemService(ConnectivityManager::class.java)
    private val state = MutableStateFlow(true)
    val online: StateFlow<Boolean> = state.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            state.value = isOnline(
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
            )
        }

        override fun onLost(network: Network) {
            state.value = false
        }
    }

    private val handler = Handler(Looper.getMainLooper())

    // Si se arranca sin ninguna red, el callback no llama nunca.
    private val noNetworkCheck = Runnable { if (manager.activeNetwork == null) state.value = false }

    private val registered = runCatching { manager.registerDefaultNetworkCallback(callback) }
        .onFailure { Log.w("TvHome", "No se pudo vigilar la red", it) }
        .isSuccess

    init {
        if (registered) handler.postDelayed(noNetworkCheck, NO_NETWORK_GRACE_MS)
    }

    fun close() {
        handler.removeCallbacks(noNetworkCheck)
        if (registered) manager.unregisterNetworkCallback(callback)
    }
}
