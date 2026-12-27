package com.lazyscroll.app

import android.content.pm.PackageManager
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Non-destructive device sanity checks scoped strictly to com.lazyscroll.app.
 * Never reads other apps, system settings, or personal files.
 */
@RunWith(AndroidJUnit4::class)
class AppContextSanityTest {

    @Test
    fun packageName_matchesExpected() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.lazyscroll.app", context.packageName)
    }

    @Test
    fun manifest_doesNotDeclareInternetOrQueryAllPackages() {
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
        assertFalse("LazyScroll must NOT declare INTERNET permission", "android.permission.INTERNET" in requested)
        assertFalse("LazyScroll must NOT declare ACCESS_NETWORK_STATE permission", "android.permission.ACCESS_NETWORK_STATE" in requested)
        assertFalse("LazyScroll must NOT declare QUERY_ALL_PACKAGES", "android.permission.QUERY_ALL_PACKAGES" in requested)
        assertTrue("LazyScroll declares VIBRATE for optional haptics", "android.permission.VIBRATE" in requested)
    }

    @Test
    fun manifest_declaresAccessibilityAndTileServices() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val pm = context.packageManager
        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SERVICES.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, PackageManager.GET_SERVICES)
        }
        val services = pkgInfo.services?.map { it.name }?.toSet().orEmpty()
        assertTrue(services.contains("com.lazyscroll.app.service.ScrollAccessibilityService"))
        assertTrue(services.contains("com.lazyscroll.app.service.LazyScrollTileService"))
    }
}
