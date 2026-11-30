package dev.heyner.tvhome.data

/**
 * Decide si un cambio de TvProvider se lee ya o al volver a estar visible.
 * Empieza activo. Sin sincronización: se usa solo desde el hilo principal.
 */
class RefreshGate {
    private var active = true
    private var dirty = false

    /** true: hay que programar una recarga ya. Inactivo, solo anota el cambio. */
    fun onChange(): Boolean {
        if (!active) dirty = true
        return active
    }

    /** true: hubo cambios mientras estaba inactivo; hay que recargar. */
    fun setActive(active: Boolean): Boolean {
        this.active = active
        if (!active) return false
        return dirty.also { dirty = false }
    }
}
