package dev.heyner.tvhome.home

/**
 * ¿Desde dónde se pulsó HOME? (P9). Clase pura, probada en JVM.
 *
 * El servicio anota el paquete de cada ventana que pasa al frente. launcherx (que aparece
 * por el propio HOME) y la interfaz del sistema no cuentan. Si la última ventana al frente
 * era TvHome, HOME llegó estando en TvHome aunque launcherx tarde más de 1 s en mostrarse
 * (método B con el dispositivo lento, visto en P8). Los eventos de panel (p. ej. Ajustes emite
 * "panel desaparecido" justo después de que TvHome pasa al frente) no son ventanas al frente.
 */
class ForegroundTracker(
    private val self: String,
    private val ignored: Set<String> = DEFAULT_IGNORED,
) {
    var last: String? = null
        private set

    /** [paneChange] = el evento trae `contentChangeTypes` (aparece/desaparece un panel). */
    fun onWindow(pkg: String?, paneChange: Boolean = false) {
        if (paneChange || pkg.isNullOrEmpty() || pkg in ignored) return
        last = pkg
    }

    fun inSelf(): Boolean = last == self

    companion object {
        val DEFAULT_IGNORED = setOf("com.google.android.apps.tv.launcherx", "com.android.systemui")
    }
}

const val HOME_IN_TVHOME_MS = 1000L

/** Home en TvHome: lo dice el servicio, o TvHome se pausó hace menos de [HOME_IN_TVHOME_MS]. */
fun isHomeInTvHome(msSincePause: Long, fromTvHome: Boolean): Boolean =
    fromTvHome || msSincePause < HOME_IN_TVHOME_MS
