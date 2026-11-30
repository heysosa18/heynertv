package dev.heyner.tvhome.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.tv.material3.ListItem
import androidx.tv.material3.Switch
import androidx.tv.material3.Text

private val PanelShape = RoundedCornerShape(20.dp)
private val PanelColor = Color(0xF0202024)

/**
 * Panel de diálogo. Ignora la tecla que se suelta sin haberse pulsado dentro del diálogo:
 * es el final de la pulsación larga que lo abrió y no debe activar la primera opción.
 */
@Composable
private fun Panel(title: String, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        val sawDown = remember { BooleanArray(1) }
        Column(
            modifier = Modifier
                .width(380.dp)
                .background(PanelColor, PanelShape)
                .padding(24.dp)
                .onPreviewKeyEvent { e ->
                    if (e.type == KeyEventType.KeyDown) sawDown[0] = true
                    e.type == KeyEventType.KeyUp && !sawDown[0]
                },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = title, color = Color.White, fontSize = 18.sp)
            content()
        }
    }
}

/** Mantener OK sobre el engranaje: qué ajustes abrir. */
@Composable
fun GearMenu(
    onHeynerSettings: () -> Unit,
    onSystemSettings: () -> Unit,
    onApps: () -> Unit,
    onDismiss: () -> Unit,
) {
    val first = remember { FocusRequester() }
    Panel(title = "Ajustes", onDismiss = onDismiss) {
        Column {
            ListItem(
                selected = false,
                onClick = onHeynerSettings,
                headlineContent = { Text("Ajustes de HeynerTV") },
                modifier = Modifier.focusRequester(first),
            )
            ListItem(selected = false, onClick = onSystemSettings, headlineContent = { Text("Ajustes del sistema") })
            ListItem(selected = false, onClick = onApps, headlineContent = { Text("Orden y apps visibles") })
        }
    }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { first.requestFocus() }
    }
}

/** Diálogo "Apps" (desde el menú del engranaje o los Ajustes): todas las apps con visible/oculta. */
@Composable
fun AppsDialog(apps: List<AppToggle>, onToggle: (String, Boolean) -> Unit, onDismiss: () -> Unit) {
    val first = remember { FocusRequester() }
    val firstPkg = apps.firstOrNull()?.app?.packageName
    Panel(title = "Apps", onDismiss = onDismiss) {
        LazyColumn(modifier = Modifier.heightIn(max = 380.dp)) {
            items(apps, key = { it.app.packageName }) { item ->
                ListItem(
                    selected = false,
                    onClick = { onToggle(item.app.packageName, !item.visible) },
                    headlineContent = { Text(item.app.label) },
                    trailingContent = { Switch(checked = item.visible, onCheckedChange = null) },
                    modifier = if (item.app.packageName == firstPkg) Modifier.focusRequester(first) else Modifier,
                )
            }
        }
    }
    LaunchedEffect(apps.isNotEmpty()) {
        if (apps.isEmpty()) return@LaunchedEffect
        withFrameNanos { }
        runCatching { first.requestFocus() }
    }
}
