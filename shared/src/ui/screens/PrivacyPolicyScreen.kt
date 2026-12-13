package com.muhammadridha.fjalar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.muhammadridha.fjalar.domain.model.AppLocale
import com.muhammadridha.fjalar.localization.PRIVACY_ISSUES_URL
import com.muhammadridha.fjalar.localization.PRIVACY_POLICY_URL
import com.muhammadridha.fjalar.ui.WindowInsetsLayoutHelper
import com.muhammadridha.fjalar.ui.components.LanguageDropdown
import com.muhammadridha.fjalar.ui.theme.FjalarStringKey
import com.muhammadridha.fjalar.ui.theme.FjalarStrings
import com.muhammadridha.fjalar.ui.theme.GlassLevel
import com.muhammadridha.fjalar.ui.theme.LiquidGlassColors
import com.muhammadridha.fjalar.ui.theme.LiquidGlassTheme
import com.muhammadridha.fjalar.ui.theme.glassSurface

internal data class PrivacyPolicyPermissionItem(
    val titleKey: FjalarStringKey,
    val descriptionKey: FjalarStringKey,
    val permissionIdentifiers: List<String>,
)

internal sealed interface PrivacyPolicySectionSpec {
    val titleKey: FjalarStringKey

    data class Bullets(
        override val titleKey: FjalarStringKey,
        val bulletKeys: List<FjalarStringKey>,
    ) : PrivacyPolicySectionSpec

    data class Permissions(
        override val titleKey: FjalarStringKey,
        val androidItems: List<PrivacyPolicyPermissionItem>,
        val iosItems: List<PrivacyPolicyPermissionItem>,
    ) : PrivacyPolicySectionSpec

    data class DeletionAndSupport(
        override val titleKey: FjalarStringKey,
        val bodyKey: FjalarStringKey,
        val supportCtaKey: FjalarStringKey,
        val supportA11yKey: FjalarStringKey,
    ) : PrivacyPolicySectionSpec
}

internal fun privacyPolicyHeroChips(): List<FjalarStringKey> = listOf(
    FjalarStringKey.PRIVACY_CHIP_ON_DEVICE,
    FjalarStringKey.PRIVACY_CHIP_NO_ACCOUNTS,
    FjalarStringKey.PRIVACY_CHIP_NO_ADS,
)

internal fun privacyPolicyPermissionItems(): List<PrivacyPolicyPermissionItem> = listOf(
    PrivacyPolicyPermissionItem(
        titleKey = FjalarStringKey.PRIVACY_PERM_LOCATION_TITLE,
        descriptionKey = FjalarStringKey.PRIVACY_PERM_LOCATION_DESC,
        permissionIdentifiers = listOf(
            "ACCESS_FINE_LOCATION",
            "ACCESS_COARSE_LOCATION",
            "ACCESS_BACKGROUND_LOCATION",
        ),
    ),
    PrivacyPolicyPermissionItem(
        titleKey = FjalarStringKey.PRIVACY_PERM_FGS_TITLE,
        descriptionKey = FjalarStringKey.PRIVACY_PERM_FGS_DESC,
        permissionIdentifiers = listOf(
            "FOREGROUND_SERVICE",
            "FOREGROUND_SERVICE_LOCATION",
            "POST_NOTIFICATIONS",
        ),
    ),
    PrivacyPolicyPermissionItem(
        titleKey = FjalarStringKey.PRIVACY_PERM_WAKE_TITLE,
        descriptionKey = FjalarStringKey.PRIVACY_PERM_WAKE_DESC,
        permissionIdentifiers = listOf(
            "USE_FULL_SCREEN_INTENT",
            "USE_EXACT_ALARM",
            "SCHEDULE_EXACT_ALARM",
            "WAKE_LOCK",
            "RECEIVE_BOOT_COMPLETED",
            "VIBRATE",
        ),
    ),
    PrivacyPolicyPermissionItem(
        titleKey = FjalarStringKey.PRIVACY_PERM_NETWORK_TITLE,
        descriptionKey = FjalarStringKey.PRIVACY_PERM_NETWORK_DESC,
        permissionIdentifiers = listOf(
            "INTERNET",
            "ACCESS_NETWORK_STATE",
            "ACCESS_WIFI_STATE",
        ),
    ),
)

internal fun privacyPolicyIosPermissionItems(): List<PrivacyPolicyPermissionItem> = listOf(
    PrivacyPolicyPermissionItem(
        titleKey = FjalarStringKey.PRIVACY_PERM_IOS_LOCATION_TITLE,
        descriptionKey = FjalarStringKey.PRIVACY_PERM_IOS_LOCATION_DESC,
        permissionIdentifiers = listOf(
            "NSLocationWhenInUseUsageDescription",
            "NSLocationAlwaysAndWhenInUseUsageDescription",
        ),
    ),
    PrivacyPolicyPermissionItem(
        titleKey = FjalarStringKey.PRIVACY_PERM_IOS_NOTIF_BG_TITLE,
        descriptionKey = FjalarStringKey.PRIVACY_PERM_IOS_NOTIF_BG_DESC,
        permissionIdentifiers = listOf(
            "UNUserNotificationCenter",
            "BGTaskScheduler",
        ),
    ),
)

internal fun privacyPolicyHeroBadgeTextColor(colors: LiquidGlassColors): Color =
    if (colors.isDark) colors.armed else Color(0xFF146C2E)

internal fun privacyPolicyHeroBadgeFillColor(colors: LiquidGlassColors): Color =
    if (colors.isDark) Color(0xFF00E676).copy(alpha = 0.12f) else Color(0xFF146C2E).copy(alpha = 0.10f)

internal fun privacyPolicyHeroBadgeBorderColor(colors: LiquidGlassColors): Color =
    if (colors.isDark) Color(0xFF00E676).copy(alpha = 0.35f) else Color(0xFF146C2E).copy(alpha = 0.30f)

internal fun privacyPolicyActionTextColor(colors: LiquidGlassColors): Color =
    if (colors.isDark) colors.primary else Color(0xFF0056B3)

internal fun privacyPolicyPermissionChipFillColor(colors: LiquidGlassColors): Color =
    if (colors.isDark) Color(0xFF00D2FF).copy(alpha = 0.10f) else Color(0xFF0056B3).copy(alpha = 0.07f)

internal fun privacyPolicyPermissionChipBorderColor(colors: LiquidGlassColors): Color =
    if (colors.isDark) Color(0xFF00D2FF).copy(alpha = 0.26f) else Color(0xFF0056B3).copy(alpha = 0.16f)

internal fun privacyPolicySections(): List<PrivacyPolicySectionSpec> = listOf(
    PrivacyPolicySectionSpec.Bullets(
        titleKey = FjalarStringKey.PRIVACY_SEC1_TITLE,
        bulletKeys = listOf(
            FjalarStringKey.PRIVACY_SEC1_BULLET_ARMED,
            FjalarStringKey.PRIVACY_SEC1_BULLET_FOREGROUND,
            FjalarStringKey.PRIVACY_SEC1_BULLET_LOCAL_MATH,
            FjalarStringKey.PRIVACY_SEC1_BULLET_NO_IDLE,
        ),
    ),
    PrivacyPolicySectionSpec.Bullets(
        titleKey = FjalarStringKey.PRIVACY_SEC2_TITLE,
        bulletKeys = listOf(
            FjalarStringKey.PRIVACY_SEC2_BULLET_LOCAL,
            FjalarStringKey.PRIVACY_SEC2_BULLET_NO_BACKUP,
            FjalarStringKey.PRIVACY_SEC2_BULLET_NO_TRACKING,
        ),
    ),
    PrivacyPolicySectionSpec.Bullets(
        titleKey = FjalarStringKey.PRIVACY_SEC3_TITLE,
        bulletKeys = listOf(
            FjalarStringKey.PRIVACY_SEC3_BULLET_HTTPS,
            FjalarStringKey.PRIVACY_SEC3_BULLET_TILES,
            FjalarStringKey.PRIVACY_SEC3_BULLET_SEARCH,
        ),
    ),
    PrivacyPolicySectionSpec.Permissions(
        titleKey = FjalarStringKey.PRIVACY_SEC4_TITLE,
        androidItems = privacyPolicyPermissionItems(),
        iosItems = privacyPolicyIosPermissionItems(),
    ),
    PrivacyPolicySectionSpec.DeletionAndSupport(
        titleKey = FjalarStringKey.PRIVACY_SEC5_TITLE,
        bodyKey = FjalarStringKey.PRIVACY_SEC5_BODY,
        supportCtaKey = FjalarStringKey.PRIVACY_SUPPORT_CTA,
        supportA11yKey = FjalarStringKey.PRIVACY_SUPPORT_CTA_A11Y,
    ),
)

@Composable
fun PrivacyPolicyScreen(
    locale: AppLocale,
    onSelectLocale: (AppLocale) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PrivacyPolicyContent(
        locale = locale,
        onSelectLocale = onSelectLocale,
        onBack = onBack,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrivacyPolicyContent(
    locale: AppLocale,
    onSelectLocale: (AppLocale) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LiquidGlassTheme.colors
    val uriHandler = LocalUriHandler.current
    val sections = privacyPolicySections()
    val heroChips = privacyPolicyHeroChips()
    val backLabel = FjalarStrings.get(FjalarStringKey.NAV_BACK, locale)
    val screenTitle = FjalarStrings.get(FjalarStringKey.PRIVACY_TITLE, locale)
    val viewOnlineLabel = FjalarStrings.get(FjalarStringKey.PRIVACY_VIEW_ONLINE_CTA, locale)
    val viewOnlineA11y = FjalarStrings.get(FjalarStringKey.PRIVACY_VIEW_ONLINE_CTA_A11Y, locale)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .then(WindowInsetsLayoutHelper.safeDrawingPaddingModifier()),
    ) {
        FlowRow(
            modifier = WindowInsetsLayoutHelper
                .hudTopPaddingModifier(Modifier)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .glassSurface(level = GlassLevel.PILL, shape = CircleShape)
                    .clickable(role = Role.Button, onClick = onBack)
                    .semantics {
                        role = Role.Button
                        contentDescription = backLabel
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = backLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(min = 120.dp)
                    .heightIn(min = 48.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = screenTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
            }

            LanguageDropdown(
                selectedLocale = locale,
                onSelectLocale = onSelectLocale,
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "hero") {
                PrivacyPolicyHeroCard(
                    locale = locale,
                    chipKeys = heroChips,
                )
            }

            for (section in sections) {
                item(key = section.titleKey.name) {
                    when (section) {
                        is PrivacyPolicySectionSpec.Bullets -> {
                            PrivacyPolicyBulletCard(section = section, locale = locale)
                        }
                        is PrivacyPolicySectionSpec.Permissions -> {
                            PrivacyPolicyPermissionsCard(section = section, locale = locale)
                        }
                        is PrivacyPolicySectionSpec.DeletionAndSupport -> {
                            PrivacyPolicyDeletionCard(
                                section = section,
                                locale = locale,
                                onOpenSupport = {
                                    runCatching { uriHandler.openUri(PRIVACY_ISSUES_URL) }
                                },
                            )
                        }
                    }
                }
            }

            item(key = "footer") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = FjalarStrings.get(FjalarStringKey.PRIVACY_EFFECTIVE_DATE, locale),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                    )

                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .glassSurface(level = GlassLevel.PILL, shape = CircleShape)
                            .clickable(role = Role.Button) {
                                runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) }
                            }
                            .semantics {
                                role = Role.Button
                                contentDescription = viewOnlineA11y
                            }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = viewOnlineLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = privacyPolicyActionTextColor(colors),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrivacyPolicyHeroCard(
    locale: AppLocale,
    chipKeys: List<FjalarStringKey>,
) {
    val colors = LiquidGlassTheme.colors
    val pillBorderWidth = if (colors.isReducedTransparency) 1.5.dp else 1.dp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(level = GlassLevel.SHEET, shape = RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .background(privacyPolicyHeroBadgeFillColor(colors), CircleShape)
                .border(
                    width = pillBorderWidth,
                    color = privacyPolicyHeroBadgeBorderColor(colors),
                    shape = CircleShape,
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "🛡️",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.clearAndSetSemantics {},
            )
            Text(
                text = FjalarStrings.get(FjalarStringKey.PRIVACY_HERO_BADGE, locale),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = privacyPolicyHeroBadgeTextColor(colors),
            )
        }

        Text(
            text = FjalarStrings.get(FjalarStringKey.PRIVACY_HERO_HEADLINE, locale),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )

        Text(
            text = FjalarStrings.get(FjalarStringKey.PRIVACY_HERO_SUMMARY, locale),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (chipKey in chipKeys) {
                Row(
                    modifier = Modifier
                        .glassSurface(level = GlassLevel.PILL, shape = CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(privacyPolicyHeroBadgeTextColor(colors), CircleShape)
                            .clearAndSetSemantics {},
                    )
                    Text(
                        text = FjalarStrings.get(chipKey, locale),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = colors.textPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyPolicyBulletCard(
    section: PrivacyPolicySectionSpec.Bullets,
    locale: AppLocale,
) {
    val colors = LiquidGlassTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(level = GlassLevel.SHEET, shape = RoundedCornerShape(20.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = FjalarStrings.get(section.titleKey, locale),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = privacyPolicyActionTextColor(colors),
            modifier = Modifier.semantics { heading() },
        )

        for (bulletKey in section.bulletKeys) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = "•",
                    style = MaterialTheme.typography.bodyMedium,
                    color = privacyPolicyActionTextColor(colors),
                    modifier = Modifier.clearAndSetSemantics {},
                )
                Text(
                    text = FjalarStrings.get(bulletKey, locale),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PrivacyPolicyPermissionsCard(
    section: PrivacyPolicySectionSpec.Permissions,
    locale: AppLocale,
) {
    val colors = LiquidGlassTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(level = GlassLevel.SHEET, shape = RoundedCornerShape(20.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = FjalarStrings.get(section.titleKey, locale),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = privacyPolicyActionTextColor(colors),
            modifier = Modifier.semantics { heading() },
        )

        PrivacyPolicyPermissionGroup(
            header = FjalarStrings.get(FjalarStringKey.PRIVACY_PERM_ANDROID_HEADER, locale),
            items = section.androidItems,
            locale = locale,
        )

        HorizontalDivider(
            thickness = 1.dp,
            color = colors.borderSubtle,
        )

        PrivacyPolicyPermissionGroup(
            header = FjalarStrings.get(FjalarStringKey.PRIVACY_PERM_IOS_HEADER, locale),
            items = section.iosItems,
            locale = locale,
        )
    }
}

@Composable
private fun PrivacyPolicyPermissionGroup(
    header: String,
    items: List<PrivacyPolicyPermissionItem>,
    locale: AppLocale,
) {
    val colors = LiquidGlassTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = header,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = privacyPolicyActionTextColor(colors),
            modifier = Modifier.semantics { heading() },
        )

        for (item in items) {
            PrivacyPolicyPermissionRow(item = item, locale = locale)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrivacyPolicyPermissionRow(
    item: PrivacyPolicyPermissionItem,
    locale: AppLocale,
) {
    val colors = LiquidGlassTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = FjalarStrings.get(item.titleKey, locale),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary,
        )
        Text(
            text = FjalarStrings.get(item.descriptionKey, locale),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
        val chipBorderWidth = if (colors.isReducedTransparency) 1.5.dp else 1.dp
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (identifier in item.permissionIdentifiers) {
                Box(
                    modifier = Modifier
                        .background(privacyPolicyPermissionChipFillColor(colors), CircleShape)
                        .border(
                            width = chipBorderWidth,
                            color = privacyPolicyPermissionChipBorderColor(colors),
                            shape = CircleShape,
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = identifier,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = privacyPolicyActionTextColor(colors),
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyPolicyDeletionCard(
    section: PrivacyPolicySectionSpec.DeletionAndSupport,
    locale: AppLocale,
    onOpenSupport: () -> Unit,
) {
    val colors = LiquidGlassTheme.colors
    val supportLabel = FjalarStrings.get(section.supportCtaKey, locale)
    val supportA11y = FjalarStrings.get(section.supportA11yKey, locale)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(level = GlassLevel.SHEET, shape = RoundedCornerShape(20.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = FjalarStrings.get(section.titleKey, locale),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = privacyPolicyActionTextColor(colors),
            modifier = Modifier.semantics { heading() },
        )

        Text(
            text = FjalarStrings.get(section.bodyKey, locale),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .glassSurface(level = GlassLevel.PILL, shape = CircleShape)
                .clickable(role = Role.Button, onClick = onOpenSupport)
                .semantics {
                    role = Role.Button
                    contentDescription = supportA11y
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = supportLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = privacyPolicyActionTextColor(colors),
                textAlign = TextAlign.Center,
            )
        }
    }
}
