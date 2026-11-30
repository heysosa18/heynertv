package dev.heyner.tvhome.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.Log
import android.util.LruCache
import dev.heyner.tvhome.data.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Clave de la caché: cambia al actualizar la app, así su banner nuevo se vuelve a leer. */
fun artKey(pkg: String, updatedAt: Long): String = "$pkg@$updatedAt"

/** Imagen de una app ya rasterizada. [icon] solo se carga si no hay [banner]. */
data class AppArt(val banner: Bitmap?, val icon: Bitmap?)

/**
 * Banners e íconos del dock, rasterizados una sola vez fuera del hilo principal y compartidos
 * con el fondo. Nunca lanza: si una imagen falla, queda en null.
 */
class AppArtCache(maxEntries: Int = MAX_ENTRIES) {
    private val lru = LruCache<String, AppArt>(maxEntries)

    /** Un solo rasterizado a la vez: el dock y el fondo no repiten el trabajo de la misma app. */
    private val lock = Mutex()

    fun peek(app: AppEntry): AppArt? = lru.get(artKey(app.packageName, app.updatedAt))

    suspend fun get(app: AppEntry): AppArt {
        peek(app)?.let { return it }
        return withContext(Dispatchers.IO) {
            lock.withLock {
                peek(app) ?: load(app).also { lru.put(artKey(app.packageName, app.updatedAt), it) }
            }
        }
    }

    private fun load(app: AppEntry): AppArt {
        val banner = rasterize(app, "banner") { app.loadBanner()?.toBitmap(320, 180) }
        val icon = if (banner == null) rasterize(app, "ícono") { app.loadIcon()?.toBitmap(96, 96) } else null
        return AppArt(banner, icon)
    }

    private inline fun rasterize(app: AppEntry, what: String, block: () -> Bitmap?): Bitmap? = try {
        block()
    } catch (e: Exception) {
        Log.w(TAG, "No se pudo leer el $what de ${app.packageName}: $e")
        null
    }

    companion object {
        const val MAX_ENTRIES = 32
        private const val TAG = "TvHome"
    }
}

/** A su tamaño intrínseco, o al indicado si el drawable no tiene (p. ej. un color). */
private fun Drawable.toBitmap(defaultW: Int, defaultH: Int): Bitmap {
    if (this is BitmapDrawable && bitmap != null) return bitmap
    val w = if (intrinsicWidth > 0) intrinsicWidth else defaultW
    val h = if (intrinsicHeight > 0) intrinsicHeight else defaultH
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    setBounds(0, 0, w, h)
    draw(Canvas(bmp))
    return bmp
}
