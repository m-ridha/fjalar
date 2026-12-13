package com.muhammadridha.fjalar

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

internal enum class LocationPermissionStep {
    FOREGROUND,
    BACKGROUND_RUNTIME,
    GRANTED,
}

internal fun nextLocationPermissionStep(
    apiLevel: Int,
    foregroundGranted: Boolean,
    backgroundGranted: Boolean,
): LocationPermissionStep = when {
    !foregroundGranted -> LocationPermissionStep.FOREGROUND
    apiLevel < Build.VERSION_CODES.Q || backgroundGranted -> LocationPermissionStep.GRANTED
    else -> LocationPermissionStep.BACKGROUND_RUNTIME
}

internal fun foregroundPermissions(apiLevel: Int): Array<String> = buildList {
    add(Manifest.permission.ACCESS_FINE_LOCATION)
    add(Manifest.permission.ACCESS_COARSE_LOCATION)
    if (apiLevel >= Build.VERSION_CODES.TIRAMISU) {
        add(Manifest.permission.POST_NOTIFICATIONS)
    }
}.toTypedArray()

internal fun shouldOpenForegroundLocationSettings(
    foregroundGranted: Boolean,
    requestCompleted: Boolean,
    fineLocationRationale: Boolean,
    coarseLocationRationale: Boolean,
): Boolean = !foregroundGranted && requestCompleted && !fineLocationRationale && !coarseLocationRationale

internal fun shouldOpenBackgroundLocationSettings(
    apiLevel: Int,
    backgroundGranted: Boolean,
    requestCompleted: Boolean,
    backgroundRationale: Boolean,
): Boolean = !backgroundGranted && requestCompleted &&
    (apiLevel >= Build.VERSION_CODES.R || !backgroundRationale)

internal fun shouldSuppressAndroidPermissionBanner(
    showBackgroundRationale: Boolean,
    isPermissionPromptInFlight: Boolean,
): Boolean = showBackgroundRationale || isPermissionPromptInFlight

internal fun shouldPromptForFullScreenIntent(
    apiLevel: Int,
    canUseFullScreenIntent: Boolean,
    hasEnabledAlarm: Boolean,
    bannerDismissed: Boolean,
): Boolean = apiLevel >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
    !canUseFullScreenIntent &&
    hasEnabledAlarm &&
    !bannerDismissed

internal fun fullScreenIntentSettingsIntent(packageName: String): Intent = Intent(
    Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
    Uri.fromParts("package", packageName, null),
)
