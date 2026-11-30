package dev.heyner.tvhome.ui.backdrop

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.util.Log
import dev.heyner.tvhome.data.BackdropMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Pinta el fondo de una app en un bitmap de 480x270 (se escala a pantalla completa), fuera del
 * hilo principal: degradado vertical con el color dominante del banner hacia casi negro. Va en
 * bitmap porque los degradados en vivo a pantalla completa costaban ~45 ms de GPU por
 * fotograma en el Chromecast (medido en P5).
 */
class BackdropRenderer {

    suspend fun render(banner: Drawable?, style: BackdropStyle = BackdropStyle()): Bitmap = withContext(Dispatchers.Default) {
        // "Negro fijo" no necesita el color del banner.
        val color = if (style.mode == BackdropMode.BLACK) {
            DEFAULT_BACKDROP_COLOR
        } else {
            banner?.let { rasterize(it) }?.let { dominantColor(it) } ?: DEFAULT_BACKDROP_COLOR
        }
        val bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val paint = Paint()
        paint.shader = LinearGradient(
            0f, 0f, 0f, H.toFloat(),
            gradientStops(color, style.mode, style.intensity),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        Canvas(bmp).drawRect(0f, 0f, W.toFloat(), H.toFloat(), paint)
        bmp
    }

    private fun rasterize(banner: Drawable): IntArray? = try {
        val bmp = Bitmap.createBitmap(BW, BH, Bitmap.Config.ARGB_8888)
        val d = banner.mutate()
        d.setBounds(0, 0, BW, BH)
        d.draw(Canvas(bmp))
        IntArray(BW * BH).also { bmp.getPixels(it, 0, BW, 0, 0, BW, BH) }
    } catch (e: Exception) {
        Log.w(TAG, "Fondo: no se pudo leer el banner: $e")
        null
    }

    companion object {
        const val TAG = "TvHome"
        const val W = 480
        const val H = 270
        /** Banner rasterizado (16:9) para sacar el color. */
        const val BW = 160
        const val BH = 90
    }
}
