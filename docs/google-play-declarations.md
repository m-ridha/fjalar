# Google Play Console Declarations Guide — Wake Me at (`com.muhammadridha.fjalar`)

Copy-paste-ready answers for Google Play Console Workstream 3 forms, aligned with Fjalar's verified implementation and `docs/privacy-policy.md`.

---

## 1. Privacy Policy URL

- **URL:** `https://github.com/m-ridha/fjalar/blob/main/docs/privacy-policy.md`

---

## 2. Data Safety Form

- **Does your app collect or share any of the required user data types?** **Yes** (location is accessed on-device for core alarm functionality, and user-initiated place search sends the typed query + coarse map center to OSM Photon).
- **Is all of the user data collected by your app encrypted in transit?** **Yes** (all outbound map tile and place search requests use HTTPS).
- **Do you provide a way for users to request that their data is deleted?** **No** (not applicable — no user accounts or off-device user data storage; users delete all data locally via in-app alarm deletion, clearing app storage, or uninstalling, and both `android:allowBackup="false"` and `dataExtractionRules`/`fullBackupContent` excluding `sharedpref` are set).

### Data Types Table

| Category | Data Type | Collected | Shared | Ephemeral | Required or Optional | Purpose |
| --- | --- | --- | --- | --- | --- | --- |
| **Location** | **Precise location** | No (on-device only; never leaves device) | No | — | — | — |
| **Location** | **Approximate location** | Yes (2-decimal `≈1 km` coarse map center sent on place search; coarse map tile viewport) | No | Yes | Optional (only when viewing online maps or searching places) | App functionality (biasing geocoder search results & loading map tiles for viewed area) |
| **App activity** | **In-app search history** *(typed search query sent transiently)* | No (queries are not stored or logged; only user-selected destinations are saved locally as Recent Destinations) | No | — | — | — |

> **Why Precise location is `No`:** Google Play Data Safety defines **Collected** strictly as data transmitted off the user's device. Fjalar evaluates GPS coordinates and trigger-radius geofence math 100% locally on-device (`allowBackup="false"`, zero analytics/crash SDKs, zero accounts), so precise location never leaves the device. Only **Approximate location** (`2-decimal ≈1 km` coarse map center for Photon search bias and viewed map tile viewport) is transmitted over HTTPS and is processed ephemerally.

---

## 3. Sensitive Permission Declarations

### A. `ACCESS_BACKGROUND_LOCATION`
- **Core functionality requiring background location:** Destination-based wake-up alarms for commuters and travelers. Users arm an alarm for a target stop or address (with a configurable 50 m – 3 km trigger radius in the editor; existing saved alarms support up to the 10 km domain maximum) and put their phone away or lock the screen while traveling. The app must evaluate GPS distance in the background even when closed or not in use so it can ring before the user misses their stop.
- **Why foreground-only location is insufficient:** Commuters lock their phones or switch to other apps during transit. Without background location monitoring while an alarm is armed, the alarm would never trigger when approaching the destination.
- **Privacy & battery guardrails:** Background polling runs **only** while at least one alarm is armed (or within its active schedule window) and stops immediately upon dismissal or disarming. All distance math runs locally on-device.

### B. `FOREGROUND_SERVICE_LOCATION`
- **Why a location foreground service is required:** Android restricts background location delivery for apps without an active foreground service. `FjalarLocationService` (`foregroundServiceType="location"`) keeps an explicit, persistent notification visible whenever an alarm is armed so the user always knows monitoring is active and can tap **Skip Today** or **Stop Monitoring** directly from the notification.

### C. `USE_FULL_SCREEN_INTENT`
- **Why full-screen intent is required:** Wake Me at is an alarm clock app triggered by destination proximity. When an armed alarm triggers while the user is asleep or has the phone locked, `AlarmActivity` must appear immediately over the lock screen (`FLAG_SECURE`, separate `taskAffinity`) with the **Slide to Stop Alarm** track and **Snooze (+2 min)** button so the user wakes up reliably without accidental pocket taps.

### D. `USE_EXACT_ALARM` (`SCHEDULE_EXACT_ALARM` capped at `maxSdkVersion="32"`)
- **Why exact alarms are required:** Users configure recurring commute schedule windows (e.g., `07:00 – 09:30` on weekdays) and 2-minute snoozes. `AlarmManager.setExactAndAllowWhileIdle()` wakes `CommuteWindowReceiver` at exact window start/end boundaries so background GPS monitoring starts only during the user's intended commute window and stops promptly when the window ends.

---

## 4. Screen-Recording Demo Video Shot List (for Play Console Review)

Record a single continuous ~45–60 second screen recording on an **Android 10 (API 29) or later** device/emulator (Android 9 and lower skip the separate background-location disclosure; use Android Studio Logcat/Screen Record or `adb shell screenrecord`):

1. **Prominent Disclosure & Background Location (`ACCESS_BACKGROUND_LOCATION` + `FOREGROUND_SERVICE_LOCATION`):**
   - Open **Wake Me at** and grant foreground location permission on launch (or tap **Grant Permission** on `LocationPermissionBanner` on the Map screen) to trigger the **Allow Background Location for Wake-Up Alarms** prominent disclosure dialog (clearly showing the mandatory disclosure text and **Privacy Policy** link).
   - Tap **Continue** (Android 11+, when `settingsOptionLabel` is provided; Android 10 displays **Grant Permission**) → grant **Allow all the time** in Android system settings.
   - Return to the app, tap the bottom bar's **`+`** (`Add Alarm`) button (or open the **Alarms** tab → **`+ Add Alarm`** / **`+ New`**), tap **`Choose destination`** on **Configure Alarm** to select a target on **Map Picker**, select **One-time trip** (or configure a **Scheduled** window that includes the current day and time so monitoring starts immediately), set a trigger radius, and tap **Save** to arm the alarm.
   - Pull down the notification shade to show the active `FjalarLocationService` foreground notification (`Monitoring alarm destination` / `Active destination monitoring`) with its single context-aware action (**Skip Today** for a scheduled alarm, or **Stop Monitoring** for a one-time alarm).
2. **Exact Alarm & Full-Screen Lock-Screen Alarm (`USE_EXACT_ALARM` + `USE_FULL_SCREEN_INTENT`):**
   - Lock the device screen while an alarm is armed.
   - Simulate entering the destination radius (e.g., via emulator location injection).
   - Show `AlarmActivity` waking the locked screen with **Slide to Stop Alarm** and **Snooze (+2 min)**, then slide to dismiss cleanly.

---

## 5. IARC Content Rating, Target Audience & Ads

- **Ads:** **No** — *"No, my app does not contain ads"* (100% free, zero ad SDKs).
- **Target Audience:** **13+ / General Public (Adults & Older Teens)** — Not designed for or directed at children under 13 (commute/transit alarm utility).
- **IARC Content Rating Questionnaire:**
  - **Category:** Utility, Productivity, Communication, or Other (Navigation / Alarm Utility).
  - **Violence / Fear / Sexuality / Gambling / Controlled Substances / Profanity:** **No** across all descriptors.
  - **User Interaction / Shares Location:** **No** social/user-to-user sharing (location stays on-device; only anonymous map tile / coarse search requests are sent).
  - **Digital Purchases:** **No** (no IAP, no subscriptions).
