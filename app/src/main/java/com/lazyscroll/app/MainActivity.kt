package com.lazyscroll.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lazyscroll.app.ui.navigation.LazyScrollAppRoot
import com.lazyscroll.app.ui.theme.LazyScrollTheme
import com.lazyscroll.app.viewmodel.LazyScrollViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LazyScrollViewModel by viewModels()
    private var pendingOpenPermissions by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install native Android splash screen — exits immediately once initial settings load.
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { !viewModel.settingsLoaded.value }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        pendingOpenPermissions = intent?.getBooleanExtra(EXTRA_OPEN_PERMISSION_SETUP, false) == true

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            LazyScrollTheme(
                themeMode = settings.themeMode,
                dynamicColorEnabled = settings.dynamicColorEnabled,
                oledBlackEnabled = settings.oledBlackEnabled,
                accentPreset = settings.accentPreset,
                customAccentHue = settings.customAccentHue
            ) {
                LazyScrollAppRoot(
                    viewModel = viewModel,
                    openPermissionRequest = pendingOpenPermissions,
                    onPermissionRequestConsumed = { pendingOpenPermissions = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_PERMISSION_SETUP, false)) {
            pendingOpenPermissions = true
        }
    }

    override fun onResume() {
        super.onResume()
        // Automatically refresh real Accessibility Service state when user returns from Settings.
        viewModel.refreshEnvironmentStatus()
    }

    companion object {
        const val EXTRA_OPEN_PERMISSION_SETUP = "extra_open_permission_setup"
    }
}
