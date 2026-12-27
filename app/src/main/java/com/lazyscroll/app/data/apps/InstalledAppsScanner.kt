package com.lazyscroll.app.data.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import com.lazyscroll.app.core.constants.LazyScrollConstants
import com.lazyscroll.app.core.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Discovers installed launchable apps using PackageManager and the scoped <queries> intent
 * in AndroidManifest.xml — avoiding broad QUERY_ALL_PACKAGES permission.
 */
class InstalledAppsScanner(private val context: Context) {

    private val iconCache = LruCache<String, Drawable>(80)

    suspend fun scanInstalledApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val myPkg = context.packageName
        val suggestedSet = LazyScrollConstants.SUGGESTED_PACKAGES.toSet()

        resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == myPkg) return@mapNotNull null
                val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
                val known = LazyScrollConstants.KNOWN_APPS[pkg]
                InstalledAppInfo(
                    packageName = pkg,
                    appName = label,
                    isSuggested = pkg in suggestedSet,
                    compatibilityHint = known?.displayHint ?: "Compatible app",
                    compatibilityNote = known?.note
                        ?: "Vertical swipe gestures can be used inside this app. Use App-wide mode and disable if you prefer normal volume control here."
                )
            }
            .distinctBy { it.packageName }
            .sortedWith(
                compareByDescending<InstalledAppInfo> { it.isSuggested }
                    .thenBy { it.appName.lowercase() }
            )
    }

    fun loadAppIcon(packageName: String): Drawable? {
        iconCache.get(packageName)?.let { return it }
        return runCatching {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            iconCache.put(packageName, drawable)
            drawable
        }.getOrNull()
    }
}
