package dev.heyner.tvhome.data.model

import android.content.Intent
import android.graphics.drawable.Drawable
import java.util.Objects

/**
 * Una app instalada que se puede mostrar en la fila.
 * [loadBanner] y [loadIcon] se resuelven bajo demanda (cuestan memoria).
 *
 * Dos entradas son iguales si coinciden paquete, nombre, [updatedAt] (última instalación o
 * actualización; 0 si no se pudo leer) y [launchComponent] (la actividad de [launchIntent],
 * como texto porque Intent no compara por contenido). Los lambdas son nuevos en cada recarga y
 * no cuentan: así una recarga sin cambios no redibuja el dock.
 */
class AppEntry(
    val packageName: String,
    val label: String,
    val launchIntent: Intent?,
    val updatedAt: Long = 0,
    val launchComponent: String? = null,
    val loadBanner: () -> Drawable? = { null },
    val loadIcon: () -> Drawable? = { null },
) {
    override fun equals(other: Any?): Boolean =
        this === other || other is AppEntry &&
            packageName == other.packageName && label == other.label &&
            updatedAt == other.updatedAt && launchComponent == other.launchComponent

    override fun hashCode(): Int = Objects.hash(packageName, label, updatedAt, launchComponent)
}
