package dev.heyner.tvhome.ui.home

/**
 * ¿El intent de un póster apunta a la app que lo publicó? El componente manda sobre el paquete;
 * un intent sin ninguno de los dos se permite porque se fija a [publisher] antes de lanzarlo.
 */
fun contentTargetAllowed(componentPkg: String?, intentPkg: String?, publisher: String): Boolean {
    val target = componentPkg ?: intentPkg
    return target == null || target == publisher
}
