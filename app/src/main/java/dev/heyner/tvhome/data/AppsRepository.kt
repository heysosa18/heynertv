package dev.heyner.tvhome.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import dev.heyner.tvhome.data.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Paquetes que se muestran por defecto, en este orden. */
val DEFAULT_ORDER = listOf(
    "com.limelight",
    "tv.twitch.android.app",
    "com.amazon.amazonvideo.livingroom",
    "com.netflix.ninja",
    "com.google.android.youtube.tv",
    "com.disney.disneyplus",
    "tv.emby.embyatv",
    "com.rcntv.rcntv",
)

/** Paquetes que nunca aparecen en la fila. */
val ALWAYS_EXCLUDED = setOf("dev.heyner.tvhome", "dev.heyner.tvprobe")

/**
 * Apps de la fila: las instaladas que están visibles en [prefs], en su orden.
 * TvHome y TvProbe nunca aparecen.
 */
fun orderApps(installed: List<AppEntry>, prefs: AppPrefs): List<AppEntry> {
    val byPackage = installed.associateBy { it.packageName }
    return visiblePackages(prefs)
        .distinct()
        .filter { it !in ALWAYS_EXCLUDED }
        .mapNotNull { byPackage[it] }
}

class AppsRepository(context: Context) {
    private val pm: PackageManager = context.applicationContext.packageManager

    /** Todas las apps con ícono de TV (sin TvHome ni TvProbe), ordenadas por nombre. */
    suspend fun loadInstalled(): List<AppEntry> = withContext(Dispatchers.IO) { queryInstalled() }

    private fun queryInstalled(): List<AppEntry> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .distinctBy { it.activityInfo.packageName }
            .filter { it.activityInfo.packageName !in ALWAYS_EXCLUDED }
            .map { ri ->
                val ai = ri.activityInfo
                AppEntry(
                    packageName = ai.packageName,
                    label = ri.loadLabel(pm).toString(),
                    launchIntent = pm.getLeanbackLaunchIntentForPackage(ai.packageName),
                    loadBanner = { ai.loadBanner(pm) ?: ai.applicationInfo.loadBanner(pm) },
                    loadIcon = { ai.loadIcon(pm) },
                )
            }
            .sortedBy { it.label.lowercase() }
    }
}
