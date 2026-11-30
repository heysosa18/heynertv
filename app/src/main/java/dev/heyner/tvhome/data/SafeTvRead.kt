package dev.heyner.tvhome.data

import dev.heyner.tvhome.data.model.TvContentResult
import dev.heyner.tvhome.data.model.TvRows

// Lectura de TvProvider a prueba de fallos (P9). Lógica pura, probada en JVM.

/**
 * Convierte la lectura cruda en un resultado sin dejar escapar excepciones:
 *  - sin permiso o SecurityException → PermissionMissing
 *  - cualquier otra excepción → Error
 *  - las 3 tablas con cursor nulo → Error (el provider no respondió)
 *  - una tabla con cursor nulo → se toma como vacía
 */
fun readTvContent(hasPermission: Boolean, read: () -> TvRows): TvContentResult {
    if (!hasPermission) return TvContentResult.PermissionMissing
    val rows = try {
        read()
    } catch (e: SecurityException) {
        return TvContentResult.PermissionMissing
    } catch (e: Exception) {
        return TvContentResult.Error(e.toString())
    }
    if (rows.channels == null && rows.preview == null && rows.watchNext == null) {
        return TvContentResult.Error("TvProvider devolvió cursor nulo")
    }
    return try {
        TvContentResult.Ok(
            buildAppContent(rows.channels.orEmpty(), rows.preview.orEmpty(), rows.watchNext.orEmpty()),
        )
    } catch (e: Exception) {
        TvContentResult.Error(e.toString())
    }
}

/**
 * Qué publicar tras una recarga: si falla una recarga y ya había contenido, se conserva el
 * anterior (un fallo pasajero no vacía la tira). El resto se publica tal cual.
 */
fun mergeTvResult(previous: TvContentResult?, next: TvContentResult): TvContentResult =
    if (next is TvContentResult.Error && previous is TvContentResult.Ok) previous else next
