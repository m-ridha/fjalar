package com.muhammadridha.fjalar

import android.Manifest
import android.app.NotificationManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.location.LocationManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.muhammadridha.fjalar.ui.FjalarViewModel
import com.muhammadridha.fjalar.ui.accessibility.isReduceTransparencyActive
import com.muhammadridha.fjalar.ui.components.BackgroundLocationPermissionDialog
import com.muhammadridha.fjalar.ui.screens.PrivacyPolicyContent
import com.muhammadridha.fjalar.ui.theme.LiquidGlassTheme
import com.muhammadridha.fjalar.ui.theme.LightLiquidGlassColors
import com.muhammadridha.fjalar.ui.theme.DarkLiquidGlassColors
import com.muhammadridha.fjalar.ui.theme.resolveLiquidGlassColors

class MainActivity : ComponentActivity() {
    private val permissionPreferences by lazy {
        getSharedPreferences("location_permission_requests", Context.MODE_PRIVATE)
    }
    private var hasCompletedForegroundPermissionRequest: Boolean
        get() = permissionPreferences.getBoolean("foreground_request_completed", false)
        set(value) {
            permissionPreferences.edit().putBoolean("foreground_request_completed", value).apply()
        }

    private var hasCompletedBackgroundPermissionRequest: Boolean
        get() = permissionPreferences.getBoolean("background_request_completed", false)
        set(value) {
            permissionPreferences.edit().putBoolean("background_request_completed", value).apply()
        }

    // Written from composition once the shared startup gate opens; read by the native splash.
    @Volatile
    private var isStartupReady = false

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(StartupTheme.wrapBaseContext(newBase))
    }

    override fun onStop() {
        super.onStop()
        // Persist the current light/dark choice for the next cold start's system splash.
        StartupTheme.syncApplicationNightMode(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val launchedAt = SystemClock.elapsedRealtime()
        val splashScreen = installSplashScreen()
        // Never hold the splash past the hard cap, even if the shared gate cannot open.
        splashScreen.setKeepOnScreenCondition {
            !isStartupReady && SystemClock.elapsedRealtime() - launchedAt < SPLASH_HARD_CAP_MILLIS
        }
        window.decorView.postDelayed(
            { window.decorView.invalidate() },
            SPLASH_HARD_CAP_MILLIS + 50L,
        )
        splashScreen.setOnExitAnimationListener { splashScreenView ->
            val fadeMillis = if (animationsDisabled()) 0L else SPLASH_FADE_MILLIS
            splashScreenView.view.animate()
                .alpha(0f)
                .setDuration(fadeMillis)
                .withEndAction { splashScreenView.remove() }
                .start()
        }
        // Draw edge-to-edge behind system status and navigation bars; safe insets are handled via WindowInsetsLayoutHelper
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: FjalarViewModel = koinViewModel()
            val reducedTransparency = isReduceTransparencyActive()

            val permissionUiState by viewModel.uiState.collectAsState()
            SideEffect {
                val ready = permissionUiState.isInitialViewportReady
                if (ready && !isStartupReady) {
                    isStartupReady = true
                    window.decorView.invalidate()
                }
            }
            LaunchedEffect(permissionUiState.themeMode) {
                StartupTheme.syncApplicationNightMode(this@MainActivity, permissionUiState.themeMode)
            }
            val isDarkTheme = resolveLiquidGlassColors(
                themeMode = permissionUiState.themeMode,
                systemInDark = isSystemInDarkTheme(),
            ).isDark
            LaunchedEffect(isDarkTheme) {
                // Update icons and the pre-29 navigation scrim together. Newer versions
                // retain transparent gesture navigation and platform contrast protection.
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        )
                    },
                    navigationBarStyle = SystemBarStyle.auto(
                        LightLiquidGlassColors.canvas.toArgb(),
                        DarkLiquidGlassColors.canvas.toArgb(),
                    ) { isDarkTheme },
                )
            }
            var showBackgroundRationale by rememberSaveable { mutableStateOf(false) }
            var showRationalePrivacyPolicy by rememberSaveable { mutableStateOf(false) }
            var canUseFullScreenIntent by remember { mutableStateOf(hasFullScreenIntentPermission()) }
            var fsiBannerDismissed by rememberSaveable { mutableStateOf(false) }
            var isPermissionPromptInFlight by rememberSaveable {
                mutableStateOf(!hasForegroundLocationPermission() && !isForegroundLocationPermanentlyDenied())
            }
            val requiredPermissions = remember {
                foregroundPermissions(Build.VERSION.SDK_INT)
            }

            // Background access must be requested separately after foreground access.
            val backgroundPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
            ) { granted ->
                isPermissionPromptInFlight = false
                hasCompletedBackgroundPermissionRequest = !granted
                refreshLocationPermissionState(viewModel)
                if (hasForegroundLocationPermission()) {
                    requestMapLocation(viewModel)
                }
            }
            val applicationSettingsLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult(),
            ) {
                isPermissionPromptInFlight = false
                refreshLocationPermissionState(viewModel)
                canUseFullScreenIntent = hasFullScreenIntentPermission()
                if (canUseFullScreenIntent) {
                    fsiBannerDismissed = false
                }
                if (hasForegroundLocationPermission()) {
                    requestMapLocation(viewModel)
                }
            }
            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions(),
            ) {
                isPermissionPromptInFlight = false
                val foregroundGranted = hasForegroundLocationPermission()
                // A one-time grant can expire; only denials should retain the settings-recovery marker.
                hasCompletedForegroundPermissionRequest = !foregroundGranted
                refreshLocationPermissionState(viewModel)
                if (foregroundGranted) {
                    requestMapLocation(viewModel)
                    showBackgroundRationale = locationPermissionStep() != LocationPermissionStep.GRANTED
                }
            }
            val requestForegroundPermission = {
                isPermissionPromptInFlight = true
                if (isForegroundLocationPermanentlyDenied()) {
                    applicationSettingsLauncher.launch(applicationDetailsSettingsIntent())
                } else {
                    permissionLauncher.launch(requiredPermissions)
                }
            }

            LaunchedEffect(Unit) {
                refreshLocationPermissionState(viewModel)
                canUseFullScreenIntent = hasFullScreenIntentPermission()
                if (!hasForegroundLocationPermission()) {
                    // Settings recovery is user initiated through the permission banner.
                    if (!isForegroundLocationPermanentlyDenied()) {
                        requestForegroundPermission()
                    } else {
                        isPermissionPromptInFlight = false
                    }
                } else {
                    requestMapLocation(viewModel)
                }
            }

            DisposableEffect(viewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.onAppForegroundChanged(true)
                        refreshLocationPermissionState(viewModel)
                        canUseFullScreenIntent = hasFullScreenIntentPermission()
                        if (canUseFullScreenIntent) {
                            fsiBannerDismissed = false
                        }
                    } else if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                        viewModel.onAppForegroundChanged(false)
                    }
                }
                lifecycle.addObserver(observer)
                viewModel.requestCurrentLocation = {
                    requestMapLocation(viewModel)
                }
                onDispose {
                    viewModel.onAppForegroundChanged(false)
                    lifecycle.removeObserver(observer)
                    viewModel.requestCurrentLocation = null
                }
            }

            val showFullScreenIntentBanner = shouldPromptForFullScreenIntent(
                apiLevel = Build.VERSION.SDK_INT,
                canUseFullScreenIntent = canUseFullScreenIntent,
                hasEnabledAlarm = permissionUiState.alarms.any { it.isEnabled },
                bannerDismissed = fsiBannerDismissed,
            )

            FoldAwareControls(this@MainActivity) {
                App(
                    viewModel = viewModel,
                    reducedTransparency = reducedTransparency,
                    suppressPermissionBanner = shouldSuppressAndroidPermissionBanner(
                        showBackgroundRationale = showBackgroundRationale,
                        isPermissionPromptInFlight = isPermissionPromptInFlight,
                    ),
                    onRequestPermission = {
                        when (locationPermissionStep()) {
                            LocationPermissionStep.FOREGROUND -> requestForegroundPermission()
                            LocationPermissionStep.BACKGROUND_RUNTIME -> showBackgroundRationale = true
                            LocationPermissionStep.GRANTED -> refreshLocationPermissionState(viewModel)
                        }
                    },
                    showFullScreenIntentBanner = showFullScreenIntentBanner,
                    onOpenFullScreenIntentSettings = {
                        val fsiIntent = fullScreenIntentSettingsIntent(packageName)
                        try {
                            applicationSettingsLauncher.launch(fsiIntent)
                        } catch (_: ActivityNotFoundException) {
                            runCatching {
                                applicationSettingsLauncher.launch(applicationDetailsSettingsIntent())
                            }
                        }
                    },
                    onDismissFullScreenIntentBanner = { fsiBannerDismissed = true },
                    isMapObscured = showBackgroundRationale && showRationalePrivacyPolicy,
                )
            }

            // An educational dialog must never cover the active wake-up alarm.
            if (showBackgroundRationale && permissionUiState.activeRingingAlarm == null) {
                LiquidGlassTheme(
                    themeMode = permissionUiState.themeMode,
                    locale = permissionUiState.appLocale,
                    reducedTransparency = reducedTransparency,
                ) {
                    BackgroundLocationPermissionDialog(
                        settingsOptionLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            packageManager.backgroundPermissionOptionLabel.toString()
                        } else {
                            null
                        },
                        onDismiss = {
                            showRationalePrivacyPolicy = false
                            showBackgroundRationale = false
                        },
                        onOpenPrivacyPolicy = { showRationalePrivacyPolicy = true },
                        onGrant = {
                            showRationalePrivacyPolicy = false
                            showBackgroundRationale = false
                            when (locationPermissionStep()) {
                                LocationPermissionStep.FOREGROUND -> requestForegroundPermission()
                                LocationPermissionStep.BACKGROUND_RUNTIME -> {
                                    isPermissionPromptInFlight = true
                                    if (isBackgroundLocationPermanentlyDenied()) {
                                        applicationSettingsLauncher.launch(applicationDetailsSettingsIntent())
                                    } else {
                                        backgroundPermissionLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                                    }
                                }
                                LocationPermissionStep.GRANTED -> refreshLocationPermissionState(viewModel)
                            }
                        },
                    )

                    if (showRationalePrivacyPolicy) {
                        Dialog(
                            onDismissRequest = { showRationalePrivacyPolicy = false },
                            properties = DialogProperties(
                                usePlatformDefaultWidth = false,
                                decorFitsSystemWindows = false,
                            ),
                        ) {
                            PrivacyPolicyContent(
                                locale = permissionUiState.appLocale,
                                onSelectLocale = viewModel::onSelectLocale,
                                onBack = { showRationalePrivacyPolicy = false },
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
        }
    }

    private fun isLocationServiceEnabled(): Boolean {
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return LocationManagerCompat.isLocationEnabled(locationManager)
    }

    private fun animationsDisabled(): Boolean =
        Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

    private fun hasForegroundLocationPermission(): Boolean =
        hasPermission(Manifest.permission.ACCESS_FINE_LOCATION) ||
            hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION)

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

    private fun hasFullScreenIntentPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return true
        }
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        return notificationManager.canUseFullScreenIntent()
    }

    private fun isForegroundLocationPermanentlyDenied(): Boolean = shouldOpenForegroundLocationSettings(
        foregroundGranted = hasForegroundLocationPermission(),
        requestCompleted = hasCompletedForegroundPermissionRequest,
        fineLocationRationale = shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION),
        coarseLocationRationale = shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_COARSE_LOCATION),
    )

    private fun isBackgroundLocationPermanentlyDenied(): Boolean = shouldOpenBackgroundLocationSettings(
        apiLevel = Build.VERSION.SDK_INT,
        backgroundGranted = hasPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION),
        requestCompleted = hasCompletedBackgroundPermissionRequest,
        backgroundRationale = shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_BACKGROUND_LOCATION),
    )

    private fun applicationDetailsSettingsIntent(): Intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null),
    )

    private fun locationPermissionStep(): LocationPermissionStep = nextLocationPermissionStep(
        apiLevel = Build.VERSION.SDK_INT,
        foregroundGranted = hasForegroundLocationPermission(),
        backgroundGranted = hasPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION),
    )

    private fun refreshLocationPermissionState(viewModel: FjalarViewModel) {
        if (hasPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION)) {
            hasCompletedBackgroundPermissionRequest = false
        }
        viewModel.onLocationAccessChecked(hasForegroundLocationPermission() && isLocationServiceEnabled())
        val granted = locationPermissionStep() == LocationPermissionStep.GRANTED
        val previouslyGranted = viewModel.uiState.value.hasLocationPermission
        // The alarm permission banner stays visible until both foreground and
        // background access are ready. Map requests need only foreground access.
        viewModel.onPermissionResult(granted)
        if (granted && !previouslyGranted) {
            viewModel.syncSchedules()
        }
    }

    private fun requestMapLocation(
        viewModel: FjalarViewModel,
    ) {
        // Permission recovery/recenter refresh the existing owner, never open a second listener.
        viewModel.onAppForegroundChanged(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }

    private companion object {
        const val SPLASH_FADE_MILLIS = 200L
        const val SPLASH_HARD_CAP_MILLIS = 4_000L
    }
}
