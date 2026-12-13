# Privacy Policy — Wake Me at (Fjalar)

**Effective date:** 2026-11-29  
**Canonical URL:** `https://github.com/m-ridha/fjalar/blob/main/docs/privacy-policy.md`  
**Package / Bundle ID:** `com.muhammadridha.fjalar`

Wake Me at (*Bangunkan Saya di*) is a location-based commute and destination alarm app built with a privacy-first, on-device architecture.

---

## 1. Location Data & Background Monitoring

Wake Me at collects location data to enable destination wake-up alarms even when the app is closed or not in use, **only while an alarm is armed**.

- **Foreground Map:** When you open the Map screen, the app may request your current location to center the map and show your distance to destinations. Foreground map location updates stop when the Map screen is hidden or the app moves to the background.
- **Armed Alarm Monitoring:** When an alarm is armed (either manually or during an active commute schedule window), the app monitors your device location in the background (using a visible foreground service notification on Android and location updates/region monitoring on iOS) solely to determine when you enter your chosen trigger radius.
- **On-Device Distance Calculation:** All geofence and distance calculations are performed locally on your phone. Your live GPS coordinates, commute schedules, and saved alarm destinations are **never** uploaded to our servers or shared with third-party analytics or advertising networks.
- **Zero Background Drain Outside Active Alarms:** Background location monitoring stops immediately when an alarm is disarmed, dismissed, skipped, or outside its scheduled time window.

---

## 2. On-Device Storage & Backups

- **100% Local Storage:** Saved alarms (including per-alarm sound and vibration settings), trigger radii, schedules, recent destinations, app preferences (theme and language), last-known device coordinates (updated locally when moving at least 100 m to prevent cold-start map flashes), and local Android permission-prompt tracking flags are stored strictly in on-device storage (`SharedPreferences` on Android, `NSUserDefaults` on iOS).
- **No Cloud or Device-to-Device Backup (`android:allowBackup="false"` & `dataExtractionRules`):** Android cloud Auto Backup is disabled (`android:allowBackup="false"`), and both `<cloud-backup>` and Android 12+ `<device-transfer>` rules (`androidApp/res/xml/data_extraction_rules.xml`, `androidApp/res/xml/backup_rules.xml`) explicitly exclude `sharedpref` so your saved destinations and schedules do not leave your device via OS backups or device transfers.
- **No Accounts, No Analytics, No Ads:** Wake Me at requires no sign-in or account, contains zero analytics or crash-tracking SDKs, and displays zero advertisements.

---

## 3. External Network Requests

Wake Me at makes external HTTPS requests **only** for interactive map rendering and place search:

1. **Map Tiles:**
   - **Android:** Displays map tiles from Carto / OpenStreetMap via MapLibre. Viewing or panning the map sends tile requests that may reveal the viewed map area to the tile provider.
   - **iOS:** Displays maps via Apple MapKit (`MKMapView`), which is governed by Apple's system privacy policy.
2. **Place Search:**
   - **Android (OSM Photon):** When you type a search query of 3 or more characters, the app sends your typed query and the current map center **rounded to 2 decimal places** (approximately 1 km precision) over HTTPS to the OSM Photon geocoder. Exact distances to results are computed locally on your device. Search queries, coarse map centers, and raw provider responses are never persisted.
   - **iOS (Apple MapKit):** Place search uses Apple `MKLocalSearch`.

---

## 4. Permissions Used

### Android (`androidApp/src/AndroidManifest.xml`)
- `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`: Display your position on the map and evaluate alarm trigger radii accurately.
- `ACCESS_BACKGROUND_LOCATION`: Monitor armed destination alarms when the app is closed or not in use.
- `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_LOCATION`: Keep active alarm monitoring reliable with an ongoing user-visible notification.
- `POST_NOTIFICATIONS`: Show ongoing monitoring status, approaching-alarm alerts, and snooze/schedule notifications.
- `USE_FULL_SCREEN_INTENT`: Present the unmistakable full-screen wake-up alarm screen (`AlarmActivity`) over the lock screen when a destination alarm rings.
- `USE_EXACT_ALARM` (Android 13+) and `SCHEDULE_EXACT_ALARM` (`maxSdkVersion="32"`): Wake the device at exact commute window start/end boundaries and 2-minute snooze deadlines.
- `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `VIBRATE`: Re-arm active schedules after reboot/timezone changes and vibrate/wake reliably when an alarm triggers.
- `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` (merged transitively by MapLibre): Load online map tiles and perform user-initiated place searches.

### iOS (`iosApp/src/Info.plist`)
- `NSLocationWhenInUseUsageDescription`: Show your location on the map and monitor active trips while the app is open.
- `NSLocationAlwaysAndWhenInUseUsageDescription`: Monitor armed destination alarms in the background.
- Local Notifications & Background App Refresh (`BGTaskScheduler`): Deliver alarm alerts and synchronize scheduled alarms.

---

## 5. Data Deletion & Contact

Because all user data is stored exclusively on your device:
- You can delete any individual alarm directly inside the **Alarms** screen.
- Uninstalling the app or clearing app storage in your OS settings permanently deletes all stored alarms, recent destinations, and preferences.

For privacy questions or support, please open an issue at:  
`https://github.com/m-ridha/fjalar/issues`
