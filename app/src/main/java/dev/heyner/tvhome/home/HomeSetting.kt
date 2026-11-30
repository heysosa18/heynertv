package dev.heyner.tvhome.home

/**
 * Valor de `Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES` para cada launcher.
 * Un solo servicio activo a la vez: el valor se reemplaza, no se añade.
 * Los scripts `scripts/use-tvhome.ps1` y `scripts/use-projectivy.ps1` escriben estas mismas cadenas.
 */
enum class HomeTarget(val component: String) {
    TvHome("dev.heyner.tvhome/dev.heyner.tvhome.home.HomeButtonService"),
    Projectivy("com.spocky.projengmenu/com.spocky.projengmenu.services.ProjectivyAccessibilityService"),
}

/** Cadena exacta que se guarda en `enabled_accessibility_services` para [target]. */
fun accessibilitySettingValue(target: HomeTarget): String = target.component

/**
 * ¿El servicio de TvHome está activo? [enabledServices] es el valor del ajuste (lista separada
 * por ':', puede ser null) y [accessibilityEnabled] el de `accessibility_enabled`.
 * Android acepta también la forma corta del componente (`paquete/.Clase`).
 */
fun isTvHomeServiceEnabled(enabledServices: String?, accessibilityEnabled: Int): Boolean {
    if (accessibilityEnabled != 1 || enabledServices.isNullOrBlank()) return false
    val full = HomeTarget.TvHome.component
    val short = "dev.heyner.tvhome/.home.HomeButtonService"
    return enabledServices.split(':').any { it.trim().equals(full, true) || it.trim().equals(short, true) }
}
