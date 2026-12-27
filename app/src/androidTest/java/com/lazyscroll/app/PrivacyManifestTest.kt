package com.lazyscroll.app

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies the actually installed APK enforces offline, backup-disabled,
 * and least-privilege permission guarantees.
 */
@RunWith(AndroidJUnit4::class)
class PrivacyManifestTest {

    @Test
    fun installedApk_excludesProhibitedPermissions() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val pm = context.packageManager
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        }

        val requested = pkgInfo.requestedPermissions?.toSet().orEmpty()
        val prohibited = listOf(
            "android.permission.INTERNET",
            "android.permission.ACCESS_NETWORK_STATE",
            "android.permission.ACCESS_WIFI_STATE",
            "android.permission.CHANGE_NETWORK_STATE",
            "android.permission.QUERY_ALL_PACKAGES",
            "android.permission.RECORD_AUDIO",
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.READ_CONTACTS",
            "android.permission.READ_SMS",
            "android.permission.READ_CALL_LOG",
            "android.permission.READ_PHONE_STATE"
        )

        prohibited.forEach { perm ->
            assertFalse("Prohibited permission found in installed APK: $perm", perm in requested)
        }
    }

    @Test
    fun installedApk_disablesAllowBackup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val appFlags = context.applicationInfo.flags
        assertEquals(
            "android:allowBackup must be false",
            0,
            appFlags and ApplicationInfo.FLAG_ALLOW_BACKUP
        )
    }
}
