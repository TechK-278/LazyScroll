package com.lazyscroll.app.service

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.lazyscroll.app.LazyScrollApplication
import com.lazyscroll.app.MainActivity
import com.lazyscroll.app.R
import com.lazyscroll.app.core.utils.AccessibilityHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Android Quick Settings Tile allowing users to toggle LazyScroll on/off
 * from the notification shade without opening the app.
 */
class LazyScrollTileService : TileService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartListening() {
        super.onStartListening()
        refreshTileVisuals()
    }

    override fun onClick() {
        super.onClick()
        val hasPermission = AccessibilityHelper.isAccessibilityServiceEnabled(this)
        if (!hasPermission) {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra(MainActivity.EXTRA_OPEN_PERMISSION_SETUP, true)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val pending = android.app.PendingIntent.getActivity(
                    this,
                    0,
                    intent,
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                )
                startActivityAndCollapse(pending)
            } else {
                openLegacyActivity(intent)
            }
            return
        }

        val app = application as? LazyScrollApplication ?: return
        val nextEnabled = !ServiceStateBus.settingsSnapshot.masterEnabled
        scope.launch {
            app.container.settingsDataStore.update { it.copy(masterEnabled = nextEnabled) }
            ServiceStateBus.updateSettingsSnapshot(
                ServiceStateBus.settingsSnapshot.copy(masterEnabled = nextEnabled)
            )
            refreshTileVisuals()
        }
    }

    @Suppress("DEPRECATION")
    @SuppressLint("StartActivityAndCollapseDeprecated")
    private fun openLegacyActivity(intent: Intent) {
        startActivityAndCollapse(intent)
    }

    private fun refreshTileVisuals() {
        val tile = qsTile ?: return
        val hasPermission = AccessibilityHelper.isAccessibilityServiceEnabled(this)
        val masterEnabled = ServiceStateBus.settingsSnapshot.masterEnabled

        tile.icon = Icon.createWithResource(this, R.drawable.ic_lazyscroll_monochrome)
        tile.label = getString(R.string.app_name)

        when {
            !hasPermission -> {
                tile.state = Tile.STATE_UNAVAILABLE
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = getString(R.string.tile_needs_permission)
                }
            }
            masterEnabled -> {
                tile.state = Tile.STATE_ACTIVE
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = getString(R.string.tile_active)
                }
            }
            else -> {
                tile.state = Tile.STATE_INACTIVE
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = getString(R.string.tile_paused)
                }
            }
        }
        tile.updateTile()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        fun requestRefresh(context: Context) {
            runCatching {
                requestListeningState(
                    context,
                    ComponentName(context, LazyScrollTileService::class.java)
                )
            }
        }
    }
}
