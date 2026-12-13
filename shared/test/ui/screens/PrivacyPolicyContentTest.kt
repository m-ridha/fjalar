package com.muhammadridha.fjalar.ui.screens

import com.muhammadridha.fjalar.domain.model.AppLocale
import com.muhammadridha.fjalar.localization.PRIVACY_ISSUES_URL
import com.muhammadridha.fjalar.localization.PRIVACY_POLICY_URL
import com.muhammadridha.fjalar.ui.theme.FjalarStringKey
import com.muhammadridha.fjalar.ui.theme.FjalarStrings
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
        assertEquals(4, sec4.items.size)
        assertTrue(sec4.items.all { it.permissionIdentifiers.isNotEmpty() })

        val sec5 = assertIs<PrivacyPolicySectionSpec.DeletionAndSupport>(sections[4])
        assertEquals(FjalarStringKey.PRIVACY_SUPPORT_CTA, sec5.supportCtaKey)

        for (locale in AppLocale.entries) {
            for (chip in chips) {
                assertTrue(FjalarStrings.get(chip, locale).isNotBlank())
            }
            for (section in sections) {
                assertTrue(FjalarStrings.get(section.titleKey, locale).isNotBlank())
            }
        }
    }

    @Test
    fun sectionCopiesReflectDisclosureBackupExclusionAndLinks() {
        val enArmed = FjalarStrings.get(FjalarStringKey.PRIVACY_SEC1_BULLET_ARMED, AppLocale.EN)
        val idArmed = FjalarStrings.get(FjalarStringKey.PRIVACY_SEC1_BULLET_ARMED, AppLocale.ID)
        assertTrue(enArmed.contains("even when the app is closed or not in use"))
        assertTrue(idArmed.contains("saat aplikasi ditutup atau tidak digunakan"))

        val enBackup = FjalarStrings.get(FjalarStringKey.PRIVACY_SEC2_BULLET_NO_BACKUP, AppLocale.EN)
        val idBackup = FjalarStrings.get(FjalarStringKey.PRIVACY_SEC2_BULLET_NO_BACKUP, AppLocale.ID)
        assertTrue(enBackup.contains("allowBackup") && enBackup.contains("dataExtractionRules"))
        assertTrue(idBackup.contains("allowBackup") && idBackup.contains("dataExtractionRules"))

        assertEquals("https://github.com/m-ridha/fjalar/blob/main/docs/privacy-policy.md", PRIVACY_POLICY_URL)
        assertEquals("https://github.com/m-ridha/fjalar/issues", PRIVACY_ISSUES_URL)
    }
}
