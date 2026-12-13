package com.muhammadridha.fjalar.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.muhammadridha.fjalar.domain.model.AppLocale
import com.muhammadridha.fjalar.localization.PRIVACY_POLICY_URL
import com.muhammadridha.fjalar.ui.theme.FjalarStringKey
import com.muhammadridha.fjalar.ui.theme.FjalarStrings
import com.muhammadridha.fjalar.ui.theme.LiquidGlassTheme

@Composable
internal fun PrivacyPolicyLink(
    locale: AppLocale,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
    onOpenPrivacyPolicy: (() -> Unit)? = null,
) {
    val uriHandler = LocalUriHandler.current
    val colors = LiquidGlassTheme.colors
    TextButton(
        onClick = {
            if (onOpenPrivacyPolicy != null) {
                onOpenPrivacyPolicy()
            } else {
                runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) }
            }
        },
        modifier = modifier.heightIn(min = 48.dp),
        contentPadding = contentPadding,
    ) {
        Text(
            text = FjalarStrings.get(FjalarStringKey.PRIVACY_POLICY_LINK, locale),
            style = MaterialTheme.typography.labelMedium.copy(
                textDecoration = TextDecoration.Underline,
            ),
            color = colors.primary,
        )
    }
}

@Composable
fun BackgroundLocationPermissionDialog(
    settingsOptionLabel: String?,
    onGrant: () -> Unit,
    onDismiss: () -> Unit,
    onOpenPrivacyPolicy: (() -> Unit)? = null,
) {
    val locale = LiquidGlassTheme.locale
    val colors = LiquidGlassTheme.colors
    val explanation = FjalarStrings.get(FjalarStringKey.PERM_LOCATION_BODY, locale)
    val instructions = settingsOptionLabel?.let {
        FjalarStrings.get(FjalarStringKey.PERM_BACKGROUND_SETTINGS_BODY, locale, it)
    }
    val actionKey = if (settingsOptionLabel == null) {
        FjalarStringKey.PERM_LOCATION_GRANT
    } else {
        FjalarStringKey.PERM_BACKGROUND_SETTINGS_ACTION
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassModal,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        shape = RoundedCornerShape(24.dp),
        title = { Text(FjalarStrings.get(FjalarStringKey.PERM_LOCATION_TITLE, locale)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (instructions == null) explanation else "$explanation\n\n$instructions")
                PrivacyPolicyLink(
                    locale = locale,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 12.dp),
                    onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onGrant,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = FjalarStrings.get(actionKey, locale),
                    color = colors.primary,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = FjalarStrings.get(FjalarStringKey.PERM_LOCATION_DISMISS, locale),
                    color = colors.textSecondary,
                )
            }
        },
    )
}
