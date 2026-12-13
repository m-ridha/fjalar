package com.muhammadridha.fjalar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.muhammadridha.fjalar.ui.FjalarApp
import com.muhammadridha.fjalar.ui.FjalarViewModel
import com.muhammadridha.fjalar.ui.accessibility.isReduceTransparencyActive
import org.koin.compose.viewmodel.koinViewModel

/** Production composition requires the platform's initialized Koin application. */
@Composable
fun App(
    viewModel: FjalarViewModel = koinViewModel(),
    reducedTransparency: Boolean = isReduceTransparencyActive(),
    suppressPermissionBanner: Boolean = false,
    onRequestPermission: (() -> Unit)? = null,
    showFullScreenIntentBanner: Boolean = false,
    onOpenFullScreenIntentSettings: (() -> Unit)? = null,
    onDismissFullScreenIntentBanner: (() -> Unit)? = null,
    isMapObscured: Boolean = false,
    modifier: Modifier = Modifier,
) {
    FjalarApp(
        viewModel = viewModel,
        modifier = modifier,
        reducedTransparency = reducedTransparency,
        suppressPermissionBanner = suppressPermissionBanner,
        onRequestPermission = onRequestPermission,
        showFullScreenIntentBanner = showFullScreenIntentBanner,
        onOpenFullScreenIntentSettings = onOpenFullScreenIntentSettings,
        onDismissFullScreenIntentBanner = onDismissFullScreenIntentBanner,
        isMapObscured = isMapObscured,
    )
}
