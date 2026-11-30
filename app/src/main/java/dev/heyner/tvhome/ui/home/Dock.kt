package dev.heyner.tvhome.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Medidas del dock (diseño v2). */
object DockSpec {
    /** Margen lateral: el dock va de x=32 a x=928 dp en un lienzo de 960. */
    val SideMargin = 32.dp
    /** Alto: tarjeta 90 + 16 arriba + 16 abajo. */
    val Height = 122.dp
    val CornerRadius = 28.dp
    val Fill = Color.White.copy(alpha = 0.12f)
    val BorderColor = Color.White.copy(alpha = 0.22f)
    val BorderWidth = 1.dp
}

private val DockShape = RoundedCornerShape(DockSpec.CornerRadius)

/**
 * Panel translúcido redondeado pegado abajo. Sin desenfoque (caro en este dispositivo).
 * El contenido se recorta a la forma del dock.
 */
@Composable
fun Dock(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DockSpec.SideMargin)
            .height(DockSpec.Height)
            .clip(DockShape)
            .background(DockSpec.Fill)
            .border(DockSpec.BorderWidth, DockSpec.BorderColor, DockShape),
        contentAlignment = Alignment.CenterStart,
        content = content,
    )
}
