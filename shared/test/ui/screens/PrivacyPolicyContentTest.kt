package com.muhammadridha.fjalar.ui.screens

import androidx.compose.ui.graphics.Color
import com.muhammadridha.fjalar.domain.model.AppLocale
import com.muhammadridha.fjalar.localization.PRIVACY_ISSUES_URL
import com.muhammadridha.fjalar.localization.PRIVACY_POLICY_URL
import com.muhammadridha.fjalar.ui.theme.DarkLiquidGlassColors
import com.muhammadridha.fjalar.ui.theme.FjalarStringKey
import com.muhammadridha.fjalar.ui.theme.FjalarStrings
import com.muhammadridha.fjalar.ui.theme.LightLiquidGlassColors
import com.muhammadridha.fjalar.ui.theme.ReducedTransparencyDarkLiquidGlassColors
import com.muhammadridha.fjalar.ui.theme.ReducedTransparencyLightLiquidGlassColors
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PrivacyPolicyContentTest {

    @Test
    fun privacyPolicySpecCoversHeroChipsAndAllFiveSectionsBilingually() {
        val chips = privacyPolicyHeroChips()
        assertEquals(3, chips.size)

        val sections = privacyPolicySections()
        assertEquals(5, sections.size)

        val sec1 = assertIs<PrivacyPolicySectionSpec.Bullets>(sections[0])
        assertEquals(4, sec1.bulletKeys.size)

        val sec2 = assertIs<PrivacyPolicySectionSpec.Bullets>(sections[1])
        assertEquals(3, sec2.bulletKeys.size)

        val sec3 = assertIs<PrivacyPolicySectionSpec.Bullets>(sections[2])
        assertEquals(3, sec3.bulletKeys.size)

        val sec4 = assertIs<PrivacyPolicySectionSpec.Permissions>(sections[3])
        assertEquals(4, sec4.androidItems.size)
        assertEquals(2, sec4.iosItems.size)
        assertTrue(sec4.androidItems.all { it.permissionIdentifiers.isNotEmpty() })
        assertTrue(sec4.iosItems.all { it.permissionIdentifiers.isNotEmpty() })

        val sec5 = assertIs<PrivacyPolicySectionSpec.DeletionAndSupport>(sections[4])
        assertEquals(FjalarStringKey.PRIVACY_SUPPORT_CTA, sec5.supportCtaKey)

        for (locale in AppLocale.entries) {
            for (chip in chips) {
                assertTrue(FjalarStrings.get(chip, locale).isNotBlank())
            }
            for (section in sections) {
                assertTrue(FjalarStrings.get(section.titleKey, locale).isNotBlank())
            }
            assertTrue(FjalarStrings.get(FjalarStringKey.PRIVACY_PERM_ANDROID_HEADER, locale).isNotBlank())
            assertTrue(FjalarStrings.get(FjalarStringKey.PRIVACY_PERM_IOS_HEADER, locale).isNotBlank())
            for (item in sec4.androidItems + sec4.iosItems) {
                assertTrue(FjalarStrings.get(item.titleKey, locale).isNotBlank())
                assertTrue(FjalarStrings.get(item.descriptionKey, locale).isNotBlank())
            }
        }
    }

    @Test
    fun sectionCopiesReflectDisclosureBackupExclusionIosLimitsAndLinks() {
        val enArmed = FjalarStrings.get(FjalarStringKey.PRIVACY_SEC1_BULLET_ARMED, AppLocale.EN)
        val idArmed = FjalarStrings.get(FjalarStringKey.PRIVACY_SEC1_BULLET_ARMED, AppLocale.ID)
        assertTrue(enArmed.contains("even when the app is closed or not in use"))
        assertTrue(idArmed.contains("saat aplikasi ditutup atau tidak digunakan"))

        val enBackup = FjalarStrings.get(FjalarStringKey.PRIVACY_SEC2_BULLET_NO_BACKUP, AppLocale.EN)
        val idBackup = FjalarStrings.get(FjalarStringKey.PRIVACY_SEC2_BULLET_NO_BACKUP, AppLocale.ID)
        assertTrue(enBackup.contains("allowBackup") && enBackup.contains("dataExtractionRules"))
        assertTrue(idBackup.contains("allowBackup") && idBackup.contains("dataExtractionRules"))

        val enIosBg = FjalarStrings.get(FjalarStringKey.PRIVACY_PERM_IOS_NOTIF_BG_DESC, AppLocale.EN)
        val idIosBg = FjalarStrings.get(FjalarStringKey.PRIVACY_PERM_IOS_NOTIF_BG_DESC, AppLocale.ID)
        assertTrue(enIosBg.contains("best-effort"))
        assertTrue(idIosBg.contains("best-effort"))

        assertEquals("https://github.com/m-ridha/fjalar/blob/main/docs/privacy-policy.md", PRIVACY_POLICY_URL)
        assertEquals("https://github.com/m-ridha/fjalar/issues", PRIVACY_ISSUES_URL)
    }

    @Test
    fun badgeAndActionColorsMeetWcagAaContrastAcrossAllPalettes() {
        val palettes = listOf(
            LightLiquidGlassColors,
            DarkLiquidGlassColors,
            ReducedTransparencyLightLiquidGlassColors,
            ReducedTransparencyDarkLiquidGlassColors,
        )
        for (palette in palettes) {
            val sheetBg = compositeOver(palette.glassSheet, palette.canvas)
            val pillBg = compositeOver(palette.glassPill, palette.canvas)
            val heroPillBg = compositeOver(privacyPolicyHeroBadgeFillColor(palette), sheetBg)
            val permChipBg = compositeOver(privacyPolicyPermissionChipFillColor(palette), sheetBg)

            val badgeRatio = contrastRatio(privacyPolicyHeroBadgeTextColor(palette), sheetBg)
            assertTrue(
                badgeRatio >= 4.5,
                "Hero badge contrast ratio $badgeRatio below 4.5 for isDark=${palette.isDark} reduced=${palette.isReducedTransparency}",
            )

            val tintedHeroPillRatio = contrastRatio(privacyPolicyHeroBadgeTextColor(palette), heroPillBg)
            assertTrue(
                tintedHeroPillRatio >= 4.5,
                "Tinted hero pill contrast ratio $tintedHeroPillRatio below 4.5 for isDark=${palette.isDark} reduced=${palette.isReducedTransparency}",
            )

            val actionOnPillRatio = contrastRatio(privacyPolicyActionTextColor(palette), pillBg)
            assertTrue(
                actionOnPillRatio >= 4.5,
                "Action CTA contrast ratio $actionOnPillRatio below 4.5 on pill for isDark=${palette.isDark} reduced=${palette.isReducedTransparency}",
            )

            val actionOnSheetRatio = contrastRatio(privacyPolicyActionTextColor(palette), sheetBg)
            assertTrue(
                actionOnSheetRatio >= 4.5,
                "Action/header contrast ratio $actionOnSheetRatio below 4.5 on sheet for isDark=${palette.isDark} reduced=${palette.isReducedTransparency}",
            )

            val permChipRatio = contrastRatio(privacyPolicyActionTextColor(palette), permChipBg)
            assertTrue(
                permChipRatio >= 4.5,
                "Accent permission chip contrast ratio $permChipRatio below 4.5 for isDark=${palette.isDark} reduced=${palette.isReducedTransparency}",
            )
        }
    }

    private fun compositeOver(foreground: Color, background: Color): Color {
        val alpha = foreground.alpha
        val invAlpha = 1f - alpha
        return Color(
            red = foreground.red * alpha + background.red * invAlpha,
            green = foreground.green * alpha + background.green * invAlpha,
            blue = foreground.blue * alpha + background.blue * invAlpha,
            alpha = 1f,
        )
    }

    private fun contrastRatio(foreground: Color, background: Color): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun channelLuminance(c: Float): Double {
            val d = c.toDouble()
            return if (d <= 0.04045) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channelLuminance(color.red) +
            0.7152 * channelLuminance(color.green) +
            0.0722 * channelLuminance(color.blue)
    }
}
