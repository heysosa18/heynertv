package dev.heyner.tvhome.ui.home

/** Opciones del menú que se abre al mantener OK sobre una app del dock. */
enum class AppMenuOption(val label: String) { MOVE("Mover"), HIDE("Ocultar"), INFO("Info de la app") }

/** Con una sola app visible no se ofrece ocultar ([dev.heyner.tvhome.data.hideApp] tampoco lo haría). */
fun appMenuOptions(visibleCount: Int): List<AppMenuOption> =
    AppMenuOption.entries.filter { it != AppMenuOption.HIDE || visibleCount > 1 }

/** App que recibe el foco al ocultar [pkg]: la siguiente del dock o, si era la última, la anterior. */
fun focusAfterHide(pkg: String, visible: List<String>): String? {
    val i = visible.indexOf(pkg)
    if (i < 0) return null
    return visible.getOrNull(i + 1) ?: visible.getOrNull(i - 1)
}
