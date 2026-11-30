package dev.heyner.tvhome.data.model

import android.content.Intent
import android.graphics.drawable.Drawable

/**
 * Una app instalada que se puede mostrar en la fila.
 * [loadBanner] y [loadIcon] se resuelven bajo demanda (cuestan memoria).
 */
data class AppEntry(
    val packageName: String,
    val label: String,
    val launchIntent: Intent?,
    val loadBanner: () -> Drawable? = { null },
    val loadIcon: () -> Drawable? = { null },
)
