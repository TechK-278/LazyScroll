package com.lazyscroll.app.ui.navigation

import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lazyscroll.app.core.utils.FormatUtils
import com.lazyscroll.app.optional.bluetooth.BluetoothRemoteScreen
import com.lazyscroll.app.optional.headgesture.HeadGestureScreen
import com.lazyscroll.app.ui.analytics.AnalyticsScreen
import com.lazyscroll.app.ui.appearance.AppearanceScreen
import com.lazyscroll.app.ui.apps.AppConfigScreen
import com.lazyscroll.app.ui.apps.AppManagerScreen
import com.lazyscroll.app.ui.controls.ButtonControlsScreen
import com.lazyscroll.app.ui.gestures.GestureSettingsScreen
import com.lazyscroll.app.ui.help.HelpScreen
import com.lazyscroll.app.ui.help.PrivacyPolicyScreen
import com.lazyscroll.app.ui.home.HomeScreen
import com.lazyscroll.app.ui.onboarding.OnboardingScreen
import com.lazyscroll.app.ui.permissions.PermissionSetupScreen
import com.lazyscroll.app.ui.playground.TestPlaygroundScreen
import com.lazyscroll.app.ui.settings.SettingsScreen
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens
import com.lazyscroll.app.ui.timer.SleepTimerScreen
import com.lazyscroll.app.viewmodel.LazyScrollViewModel

object Routes {
    const val ONBOARDING = "onboarding"
    const val PERMISSIONS = "permissions"
    const val HOME = "home"
    const val APPS = "apps"
    const val APP_CONFIG = "app_config/{packageName}"
    const val CONTROLS = "controls"
    const val GESTURES = "gestures"
    const val PLAYGROUND = "playground"
    const val TIMER = "timer"
    const val ANALYTICS = "analytics"
    const val SETTINGS = "settings"
    const val APPEARANCE = "appearance"
    const val HELP = "help"
    const val PRIVACY = "privacy"
    const val BLUETOOTH = "bluetooth"
    const val HEAD_GESTURE = "head_gesture"

    fun appConfig(packageName: String) = "app_config/${Uri.encode(packageName)}"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomNavTab(Routes.HOME, "Home", Icons.Rounded.Home),
    BottomNavTab(Routes.APPS, "Apps", Icons.Rounded.Apps),
    BottomNavTab(Routes.CONTROLS, "Controls", Icons.Rounded.Tune),
    BottomNavTab(Routes.SETTINGS, "Settings", Icons.Rounded.Settings)
)

private val topLevelRoutes = bottomTabs.map { it.route }.toSet()

@Composable
fun LazyScrollAppRoot(
    viewModel: LazyScrollViewModel,
    openPermissionRequest: Boolean,
    onPermissionRequestConsumed: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val navController = rememberNavController()

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val status by viewModel.serviceStatus.collectAsStateWithLifecycle()
    val permissionEnabled by viewModel.permissionEnabled.collectAsStateWithLifecycle()
    val conflictingServices by viewModel.conflictingServices.collectAsStateWithLifecycle()
    val batteryOptimized by viewModel.batteryOptimized.collectAsStateWithLifecycle()
    val cameraPermissionGranted by viewModel.cameraPermissionGranted.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val isScanningApps by viewModel.isScanningApps.collectAsStateWithLifecycle()
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnostics.collectAsStateWithLifecycle()
    val learningActive by viewModel.learningModeActive.collectAsStateWithLifecycle()
    val learnedKeyCode by viewModel.lastLearnedKeyCode.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in topLevelRoutes

    val startDestination = if (settings.onboardingCompleted) Routes.HOME else Routes.ONBOARDING

    LaunchedEffect(openPermissionRequest) {
        if (openPermissionRequest) {
            navController.navigate(Routes.PERMISSIONS) { launchSingleTop = true }
            onPermissionRequestConsumed()
        }
    }

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = colors.surface) {
                    bottomTabs.forEach { tab ->
                        val selected = backStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colors.onPrimaryContainer,
                                selectedTextColor = colors.textPrimary,
                                indicatorColor = colors.primaryContainer,
                                unselectedIconColor = colors.textSecondary,
                                unselectedTextColor = colors.textSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val transitionMs = if (settings.reducedAnimations) 0 else 180
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { fadeIn(tween(transitionMs)) },
            exitTransition = { fadeOut(tween(transitionMs)) },
            popEnterTransition = { fadeIn(tween(transitionMs)) },
            popExitTransition = { fadeOut(tween(transitionMs)) },
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    reducedAnimations = settings.reducedAnimations,
                    onFinished = {
                        viewModel.completeOnboarding()
                        navController.navigate(Routes.PERMISSIONS) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.PERMISSIONS) {
                PermissionSetupScreen(
                    permissionEnabled = permissionEnabled,
                    consentGiven = settings.permissionConsentGiven,
                    onEnableClick = { viewModel.openAccessibilitySettingsWithConsent() },
                    onMaybeLater = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.PERMISSIONS) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onOpenPrivacyPolicy = { navController.navigate(Routes.PRIVACY) { launchSingleTop = true } },
                    onBack = if (navController.previousBackStackEntry != null) {
                        { navController.popBackStack() }
                    } else null
                )
            }

            composable(Routes.HOME) {
                HomeScreen(
                    settings = settings,
                    status = status,
                    analytics = analytics,
                    timerState = timerState,
                    conflictingServices = conflictingServices,
                    onMasterToggle = { viewModel.toggleMasterEnabled() },
                    onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) { launchSingleTop = true } },
                    onOpenApps = {
                        navController.navigate(Routes.APPS) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenControls = {
                        navController.navigate(Routes.CONTROLS) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenPlayground = { navController.navigate(Routes.PLAYGROUND) { launchSingleTop = true } },
                    onOpenTimer = { navController.navigate(Routes.TIMER) { launchSingleTop = true } },
                    onOpenAnalytics = { navController.navigate(Routes.ANALYTICS) { launchSingleTop = true } },
                    onOpenSettings = {
                        navController.navigate(Routes.SETTINGS) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onToggleBedMode = { viewModel.toggleBedMode(it) },
                    onOpenAppearance = { navController.navigate(Routes.APPEARANCE) { launchSingleTop = true } }
                )
            }

            composable(Routes.APPS) {
                AppManagerScreen(
                    installedApps = installedApps,
                    appRules = settings.appRules,
                    isScanning = isScanningApps,
                    loadIcon = { viewModel.loadAppIcon(it) },
                    onToggleApp = { pkg, enabled -> viewModel.toggleAppEnabled(pkg, enabled) },
                    onSelectAllSuggested = { viewModel.selectAllSuggestedApps() },
                    onRefresh = { viewModel.refreshInstalledApps() },
                    onOpenAppConfig = { pkg -> navController.navigate(Routes.appConfig(pkg)) { launchSingleTop = true } }
                )
            }

            composable(
                route = Routes.APP_CONFIG,
                arguments = listOf(navArgument("packageName") { type = NavType.StringType })
            ) { entry ->
                val pkg = Uri.decode(entry.arguments?.getString("packageName").orEmpty())
                val appName = installedApps.firstOrNull { it.packageName == pkg }?.appName
                    ?: FormatUtils.appLabelFromPackage(pkg)
                AppConfigScreen(
                    packageName = pkg,
                    appName = appName,
                    globalSettings = settings,
                    loadIcon = { viewModel.loadAppIcon(it) },
                    onUpdateRule = { viewModel.updateAppRule(it) },
                    onResetDefaults = { viewModel.resetAppRuleToDefaults(pkg) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CONTROLS) {
                ButtonControlsScreen(
                    settings = settings,
                    onSelectAction = { isDown, pressType, action ->
                        viewModel.setButtonAction(isDown, pressType, action)
                    },
                    onReverseDirection = { viewModel.setReverseDirection(it) },
                    onDoublePressEnabled = { viewModel.setDoublePressEnabled(it) },
                    onLongPressEnabled = { viewModel.setLongPressEnabled(it) },
                    onLongPressThreshold = { viewModel.setLongPressThreshold(it) },
                    onDoublePressThreshold = { viewModel.setDoublePressThreshold(it) },
                    onHapticEnabled = { viewModel.setHapticFeedback(it) },
                    onResetDefaults = { viewModel.resetButtonMappings() },
                    onOpenGestureSettings = { navController.navigate(Routes.GESTURES) { launchSingleTop = true } },
                    onOpenBluetooth = { navController.navigate(Routes.BLUETOOTH) { launchSingleTop = true } }
                )
            }

            composable(Routes.GESTURES) {
                GestureSettingsScreen(
                    settings = settings,
                    onApplyPreset = { viewModel.applyGesturePreset(it) },
                    onDurationChange = { viewModel.setGestureDuration(it) },
                    onDistanceChange = { viewModel.setSwipeDistance(it) },
                    onXFractionChange = { viewModel.setSwipeXFraction(it) },
                    onCooldownChange = { viewModel.setGestureCooldown(it) },
                    onTestSwipe = { up, onDone -> viewModel.dispatchTestSwipe(up, onDone) },
                    onReset = { viewModel.resetGestureSettings() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PLAYGROUND) {
                TestPlaygroundScreen(
                    permissionEnabled = permissionEnabled,
                    reverseDirection = settings.reverseDirection,
                    diagnostics = diagnostics,
                    onSetPlaygroundActive = { viewModel.setPlaygroundActive(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.TIMER) {
                SleepTimerScreen(
                    timerState = timerState,
                    notifyEnabled = settings.sleepTimerNotifyEnabled,
                    onStartMinutes = { viewModel.startSleepTimer(it) },
                    onPause = { viewModel.pauseSleepTimer() },
                    onResume = { viewModel.resumeSleepTimer() },
                    onCancel = { viewModel.cancelSleepTimer() },
                    onNotifyToggle = { viewModel.setSleepTimerNotify(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ANALYTICS) {
                AnalyticsScreen(
                    analytics = analytics,
                    analyticsEnabled = settings.analyticsEnabled,
                    onToggleAnalytics = { viewModel.setAnalyticsEnabled(it) },
                    onClearAnalytics = { viewModel.clearAnalytics() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    permissionEnabled = permissionEnabled,
                    batteryOptimized = batteryOptimized,
                    cameraPermissionGranted = cameraPermissionGranted,
                    onOpenAppearance = { navController.navigate(Routes.APPEARANCE) { launchSingleTop = true } },
                    onOpenGestures = { navController.navigate(Routes.GESTURES) { launchSingleTop = true } },
                    onOpenPlayground = { navController.navigate(Routes.PLAYGROUND) { launchSingleTop = true } },
                    onHapticFeedback = { viewModel.setHapticFeedback(it) },
                    onReverseDirection = { viewModel.setReverseDirection(it) },
                    onBedMode = { viewModel.toggleBedMode(it) },
                    onAnalyticsEnabled = { viewModel.setAnalyticsEnabled(it) },
                    onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) { launchSingleTop = true } },
                    onOpenTimer = { navController.navigate(Routes.TIMER) { launchSingleTop = true } },
                    onOpenAnalytics = { navController.navigate(Routes.ANALYTICS) { launchSingleTop = true } },
                    onOpenBluetooth = { navController.navigate(Routes.BLUETOOTH) { launchSingleTop = true } },
                    onOpenHeadGesture = { navController.navigate(Routes.HEAD_GESTURE) { launchSingleTop = true } },
                    onOpenHelp = { navController.navigate(Routes.HELP) { launchSingleTop = true } },
                    onOpenPrivacyPolicy = { navController.navigate(Routes.PRIVACY) { launchSingleTop = true } },
                    onClearAnalytics = { viewModel.clearAnalytics() },
                    onResetPreferences = { viewModel.resetPreferencesOnly() },
                    onDisableLazyScroll = { viewModel.disableLazyScroll() },
                    onClearAllData = { viewModel.clearAllLocalData() }
                )
            }

            composable(Routes.APPEARANCE) {
                AppearanceScreen(
                    settings = settings,
                    onThemeMode = { viewModel.setThemeMode(it) },
                    onDynamicColor = { viewModel.setDynamicColorEnabled(it) },
                    onOledBlack = { viewModel.setOledBlackEnabled(it) },
                    onAccentPreset = { viewModel.setAccentPreset(it) },
                    onCustomHue = { viewModel.setCustomAccentHue(it) },
                    onReducedAnimations = { viewModel.setReducedAnimations(it) },
                    onHapticFeedback = { viewModel.setHapticFeedback(it) },
                    onResetAppearance = { viewModel.resetAppearancePreferences() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.HELP) {
                HelpScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.PRIVACY) {
                PrivacyPolicyScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.BLUETOOTH) {
                BluetoothRemoteScreen(
                    settings = settings,
                    permissionEnabled = permissionEnabled,
                    learningModeActive = learningActive,
                    lastLearnedKeyCode = learnedKeyCode,
                    onToggleEnabled = { viewModel.setBluetoothEnabled(it) },
                    onSetLearningMode = { viewModel.setBluetoothLearningMode(it) },
                    onSaveMapping = { code, action -> viewModel.saveBluetoothMapping(code, action) },
                    onRemoveMapping = { code -> viewModel.removeBluetoothMapping(code) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.HEAD_GESTURE) {
                HeadGestureScreen(
                    settings = settings,
                    onSensitivityChange = { viewModel.setHeadGestureSensitivity(it) },
                    onCooldownChange = { viewModel.setHeadGestureCooldown(it) },
                    onReverseChange = { viewModel.setHeadGestureReverse(it) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
