package dev.heyner.tvhome.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection

/**
 * Único punto de entrada del fondo de la pantalla principal.
 * - [backdrop] null: degradado oscuro genérico precalculado en un bitmap pequeño.
 * - [backdrop] con imagen: el fondo de la app enfocada (P5b). Ya trae la capa oscura pintada
 *   dentro (negro 55 % + degradado inferior): las capas a pantalla completa con degradado en
 *   vivo costaban ~45 ms de GPU por fotograma en el Chromecast (medido en P5).
 * Al cambiar de fondo hace un fundido de 300 ms. Todo se dibuja en la fase de dibujo (sin
 * recomponer) y sin desenfoque.
 */
@Composable
fun HomeBackground(modifier: Modifier = Modifier, backdrop: ImageBitmap? = null) {
    val baked = remember { bakeDefaultBackground() }
    val target = backdrop ?: baked
    // [0] = fondo de abajo (el anterior durante el fundido), [1] = el de arriba.
    val layers = remember { arrayOf<ImageBitmap?>(null, target) }
    val alpha = remember { Animatable(1f) }
    LaunchedEffect(target) {
        if (layers[1] !== target) {
            layers[0] = layers[1]
            layers[1] = target
            alpha.snapTo(0f)
            alpha.animateTo(1f, tween(FADE_MS))
            layers[0] = null
        }
    }
    Spacer(
        modifier = modifier.fillMaxSize().drawBehind {
            val a = alpha.value // lectura en la fase de dibujo: solo redibuja
            layers[0]?.let { if (a < 1f) drawFull(it, 1f) }
            layers[1]?.let { drawFull(it, a) }
        },
    )
}

private const val FADE_MS = 300

private fun DrawScope.drawFull(img: ImageBitmap, alpha: Float) {
    drawImage(
        image = img,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(img.width, img.height),
        dstSize = IntSize(size.width.toInt(), size.height.toInt()),
        alpha = alpha,
        filterQuality = FilterQuality.Low,
    )
}

private const val BAKE_W = 480
private const val BAKE_H = 270

/** Degradado vertical + halo azul, pintado una vez a 480x270 (1/4 de 1080p). */
private fun bakeDefaultBackground(): ImageBitmap {
    val bmp = ImageBitmap(BAKE_W, BAKE_H)
    val size = Size(BAKE_W.toFloat(), BAKE_H.toFloat())
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bmp), size) {
        drawRect(Brush.verticalGradient(listOf(TvHomeColors.BackgroundTop, TvHomeColors.BackgroundBottom)))
        // Radio 1400 px en 1920 de ancho → 350 en 480.
        drawRect(Brush.radialGradient(colors = listOf(Color(0x332F6FD6), Color.Transparent), radius = 350f))
    }
    return bmp
}
