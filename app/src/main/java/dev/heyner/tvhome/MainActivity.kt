package dev.heyner.tvhome

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dev.heyner.tvhome.data.READ_TV_LISTINGS
import dev.heyner.tvhome.home.HomeButtonService
import dev.heyner.tvhome.home.isHomeInTvHome
import dev.heyner.tvhome.home.isTvHomeServiceEnabled
import dev.heyner.tvhome.ui.home.HomeScreen
import dev.heyner.tvhome.ui.home.HomeViewModel
import dev.heyner.tvhome.ui.theme.TvHomeTheme

class MainActivity : ComponentActivity() {
    private val vm: HomeViewModel by viewModels()

    private val requestTvListings =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            Log.i(HomeViewModel.TAG, "Permiso $READ_TV_LISTINGS concedido=$granted")
            if (granted) vm.reloadContent()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings by vm.settings.collectAsState()
            TvHomeTheme(font = settings.font) {
                HomeScreen(vm)
            }
        }
        if (savedInstanceState == null && intent?.action == HomeButtonService.ACTION_OPEN_SETTINGS) vm.openSettings()
        if (checkSelfPermission(READ_TV_LISTINGS) != PackageManager.PERMISSION_GRANTED) {
            // Si el sistema no muestra diálogo, queda el camino ADB (pm grant).
            requestTvListings.launch(READ_TV_LISTINGS)
        }
    }

    override fun onStart() {
        super.onStart()
        vm.setVisible(true)
    }

    override fun onStop() {
        super.onStop()
        vm.setVisible(false)
    }

    /** Momento del último onPause (uptime). */
    private var pausedAt = 0L

    override fun onPause() {
        super.onPause()
        pausedAt = SystemClock.uptimeMillis()
    }

    /**
     * Home pulsado (lo envía [HomeButtonService]). Android pausa la Activity justo antes de
     * entregar el intent: si TvHome estaba al frente (método A) o lo tapó launcherx hace un
     * instante (método B), la pausa fue hace menos de 1 s y el foco vuelve a la primera app.
     * Desde otra app, TvHome lleva pausado mucho más. Además el servicio avisa si la última
     * ventana al frente era TvHome (cubre a launcherx lento con B, P9).
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == HomeButtonService.ACTION_OPEN_SETTINGS) {
            vm.openSettings()
            return
        }
        if (intent.action != HomeButtonService.ACTION_HOME) return
        val fromTvHome = intent.getBooleanExtra(HomeButtonService.EXTRA_FROM_TVHOME, false)
        if (isHomeInTvHome(SystemClock.uptimeMillis() - pausedAt, fromTvHome)) vm.onHomeInTvHome()
    }

    override fun onResume() {
        super.onResume()
        // Se revisa en cada vuelta: el usuario puede cambiar la accesibilidad desde Ajustes o los scripts.
        vm.setHomeAssigned(
            isTvHomeServiceEnabled(
                Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES),
                Settings.Secure.getInt(contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED, 0),
            ),
        )
    }
}
