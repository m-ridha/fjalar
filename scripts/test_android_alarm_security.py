"""Check the Android component security boundary, independently of UI visibility."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
ANDROID = "{http://schemas.android.com/apk/res/android}"


class AndroidAlarmSecurityTests(unittest.TestCase):
    """Verify Android manifest and activity security invariants for locked-device alarms."""

    def setUp(self):
        """Parse AndroidManifest.xml and index activity declarations."""
        self.manifest = ET.parse(ROOT / "androidApp/src/AndroidManifest.xml").getroot()
        self.application = self.manifest.find("application")
        self.activities = {
            activity.attrib[ANDROID + "name"]: activity
            for activity in self.application.findall("activity")
        }

    def test_manifest_play_store_hardening(self):
        """Verify allowBackup is disabled and SCHEDULE_EXACT_ALARM is capped at SDK 32."""
        self.assertEqual("false", self.application.attrib.get(ANDROID + "allowBackup"))
        permissions = {
            perm.attrib[ANDROID + "name"]: perm
            for perm in self.manifest.findall("uses-permission")
        }
        self.assertIn("android.permission.USE_EXACT_ALARM", permissions)
        self.assertIn("android.permission.SCHEDULE_EXACT_ALARM", permissions)
        self.assertEqual(
            "32",
            permissions["android.permission.SCHEDULE_EXACT_ALARM"].attrib.get(ANDROID + "maxSdkVersion"),
        )

    def test_backup_and_device_transfer_exclude_shared_preferences(self):
        """Verify cloud backup and D2D transfer rules exclude all SharedPreferences."""
        self.assertEqual(
            "@xml/data_extraction_rules",
            self.application.attrib.get(ANDROID + "dataExtractionRules"),
        )
        self.assertEqual(
            "@xml/backup_rules",
            self.application.attrib.get(ANDROID + "fullBackupContent"),
        )
        extraction = ET.parse(ROOT / "androidApp/res/xml/data_extraction_rules.xml").getroot()
        self.assertEqual("data-extraction-rules", extraction.tag)
        for section in ("cloud-backup", "device-transfer"):
            node = extraction.find(section)
            self.assertIsNotNone(node, f"Missing <{section}> in data_extraction_rules.xml")
            excludes = {
                (exclude.attrib.get("domain"), exclude.attrib.get("path"))
                for exclude in node.findall("exclude")
            }
            self.assertIn(("sharedpref", "."), excludes, f"<{section}> must exclude sharedpref")
        full_backup = ET.parse(ROOT / "androidApp/res/xml/backup_rules.xml").getroot()
        self.assertEqual("full-backup-content", full_backup.tag)
        excludes = {
            (exclude.attrib.get("domain"), exclude.attrib.get("path"))
            for exclude in full_backup.findall("exclude")
        }
        self.assertIn(("sharedpref", "."), excludes)

    def test_only_restricted_activity_can_show_over_keyguard(self):
        """Verify only AlarmActivity declares showWhenLocked in AndroidManifest.xml."""
        privileged = []
        for name, activity in self.activities.items():
            if activity.attrib.get(ANDROID + "showWhenLocked") == "true":
                privileged.append(name)
        self.assertEqual([".AlarmActivity"], privileged)
        main = (ROOT / "androidApp/src/MainActivity.kt").read_text()
        for unsafe_api in ("setShowWhenLocked", "FLAG_SHOW_WHEN_LOCKED", "FLAG_DISMISS_KEYGUARD", "requestDismissKeyguard"):
            self.assertNotIn(unsafe_api, main)

    def test_alarm_task_is_private_isolated_and_absent_from_recents(self):
        """Verify AlarmActivity is non-exported, excluded from recents, and uses singleTask."""
        alarm = self.activities[".AlarmActivity"]
        self.assertEqual("false", alarm.attrib[ANDROID + "exported"])
        self.assertEqual("true", alarm.attrib[ANDROID + "excludeFromRecents"])
        self.assertEqual("singleTask", alarm.attrib[ANDROID + "launchMode"])
        self.assertNotEqual(
            self.activities[".MainActivity"].attrib.get(ANDROID + "taskAffinity", "com.muhammadridha.fjalar"),
            alarm.attrib[ANDROID + "taskAffinity"],
        )
        self.assertEqual([], alarm.findall("intent-filter"))

    def test_notification_has_no_route_to_private_main_activity(self):
        """Verify alarm notifications target AlarmActivity with immutable PendingIntents."""
        ringer = (ROOT / "shared/src@android/adapters/ringer/AndroidSystemAlarmRingerAdapter.kt").read_text()
        self.assertIn('DEFAULT_ACTIVITY_CLASS_NAME = "com.muhammadridha.fjalar.AlarmActivity"', ringer)
        self.assertNotIn("getLaunchIntentForPackage", ringer)
        self.assertIn("PendingIntent.FLAG_IMMUTABLE", ringer)
        self.assertIn(".setPublicVersion(publicNotification)", ringer)
        self.assertIn(".setVisibility(Notification.VISIBILITY_PRIVATE)", ringer)

    def test_restricted_activity_has_no_normal_navigation_or_unlock_bypass(self):
        """Verify AlarmActivity cannot navigate to MainActivity or dismiss keyguard."""
        activity = (ROOT / "androidApp/src/AlarmActivity.kt").read_text()
        for forbidden in ("MainActivity", "FjalarViewModel", "NavController", "startActivity(", "requestDismissKeyguard", "FLAG_DISMISS_KEYGUARD"):
            self.assertNotIn(forbidden, activity)
        self.assertNotRegex(activity, r"\bApp\s*\(")
        self.assertIn("hideDestinationDetails = true", activity)
        self.assertIn("finishAndRemoveTask()", activity)
        self.assertIn("state.alarm == null && !state.isOperationPending", activity)
        self.assertIn("FLAG_SECURE", activity)
        self.assertIn("intent.action != ACTION_SHOW_ALARM", activity)

    def test_locked_device_window_flags_and_lifecycle_on_dismiss(self):
        """Verify locked-device window flags on AlarmActivity and absence on MainActivity."""
        activity = (ROOT / "androidApp/src/AlarmActivity.kt").read_text()
        self.assertIn("setShowWhenLocked(true)", activity)
        self.assertIn("setTurnScreenOn(true)", activity)
        self.assertIn("FLAG_SHOW_WHEN_LOCKED", activity)
        self.assertIn("FLAG_TURN_SCREEN_ON", activity)
        self.assertIn("FLAG_SECURE", activity)
        self.assertIn("finishAndRemoveTask()", activity)
        # Ensure keyguard window flags never leak to MainActivity
        main_activity = (ROOT / "androidApp/src/MainActivity.kt").read_text()
        for flag in ("setShowWhenLocked", "setTurnScreenOn", "FLAG_SHOW_WHEN_LOCKED", "FLAG_TURN_SCREEN_ON"):
            self.assertNotIn(flag, main_activity)

    def test_alarm_activity_guards_back_press_while_ringing(self):
        """Verify BackHandler stays enabled while AlarmActivity is loading, ringing, or completing an action."""
        activity = (ROOT / "androidApp/src/AlarmActivity.kt").read_text()
        self.assertNotIn("BackHandler(enabled = state.isOperationPending)", activity)
        self.assertRegex(
            activity,
            r"BackHandler\s*\(\s*enabled\s*=\s*state\.isLoading\s*\|\|\s*state\.alarm\s*!=\s*null\s*\|\|\s*state\.isOperationPending\s*\)",
        )


if __name__ == "__main__":
    unittest.main()
