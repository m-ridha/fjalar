# Security boundaries and verification

## Android keyguard and alarm presentation

The ordinary `MainActivity` must remain behind Android's keyguard. It must not
set `showWhenLocked`, `turnScreenOn`, `FLAG_SHOW_WHEN_LOCKED`, or request keyguard
dismissal to expose application navigation. Authentication belongs to the system;
Fjalar does not implement its own PIN or password screen.

The alarm presentation uses a separate, non-exported `AlarmActivity` and task
configured in `androidApp/src/AndroidManifest.xml` with `android:exported="false"`,
`android:excludeFromRecents="true"`, `android:launchMode="singleTask"`,
`android:taskAffinity="com.muhammadridha.fjalar.alarm"`, `android:showWhenLocked="true"`,
and `android:turnScreenOn="true"`. Only this restricted activity may show above the
keyguard. At runtime, `AlarmActivity` adds `WindowManager.LayoutParams.FLAG_SECURE`
(`androidApp/src/AlarmActivity.kt`) to exclude ringing surfaces from task previews
and screenshots. Its ViewModel retains in-flight actions across activity recreation.
The task waits for action side effects to finish before closing. It must validate
its explicit alarm intent against the current ringing state, present generic alarm
copy instead of a saved destination or location, and expose only the existing
slide-to-stop and two-minute snooze actions. Ending ringing must finish that task
via `finishAndRemoveTask()` without launching the main application.
Notification/full-screen intents route to this restricted surface rather than to
ordinary application navigation. The notification uses private visibility with a
generic public version.

These are activity/task boundaries, not a conditional overlay protecting an
otherwise accessible navigation tree. Preserve this distinction in future
notification and deep-link changes. Android can restrict full-screen notifications;
users may need to grant notification and full-screen alarm access in system settings.

### Device verification matrix

Use a PIN/password-protected test emulator or device. Verify on API 26 (legacy
window flags), API 27-28 (activity APIs), and a current Android release. Do not
substitute source or JVM tests for keyguard/task-stack behavior.

1. Save an alarm with a recognizable private label and destination. Leave the
   normal app open, lock the device, and trigger the alarm using a simulated
   location entering its radius during its active window.
2. Confirm only generic ringing UI is visible. No map, destination label,
   coordinates, alarms list, editor, or general navigation may appear.
3. Try Back, Home, notification taps, and Recents. The locked device must not
   expose normal application controls. A single tap must not dismiss ringing.
4. Complete the slide-to-stop gesture. Audio/vibration must stop, scheduled-window
   suppression must remain intact, and the restricted task must close to the
   system lock screen. Repeat with snooze. Verify its two-minute deadline persists
   and the next alarm still has only restricted actions.
5. Unlock normally and confirm the main application remains usable. Repeat while
   the app was backgrounded or its process was recreated before the alarm.
6. Rotate/recreate the restricted activity while ringing, and deliver missing,
   malformed, stale, and non-ringing alarm IDs from an in-app test harness. It
   must fail closed without revealing navigation or mutating another alarm.
   An external `adb shell am start -n
   com.muhammadridha.fjalar/.AlarmActivity` must be rejected as non-exported.
7. Repeat when another alarm becomes the ringing owner, and when dismiss/snooze
   fails: stale UI must not control another alarm. Failures must allow retry.

Record the device/API, secure-keyguard state, exact steps, and observed results.
Device checks that have not been executed remain unverified.

## GitHub Actions workflow-command injection

A PR title is attacker-controlled even when passed safely through `env`. The
runner interprets commands in standard output, including legacy `##[...]`
commands embedded after a fixed prefix. Shell quoting alone does not prevent
that second interpreter from registering masks or annotations.

`pr-check.yml` suspends command processing using a cryptographically random,
per-invocation 256-bit token (`secrets.token_hex(32)`) before printing `PR_TITLE`
with a fixed `printf` format. It resumes with the same token before emitting
trusted conventional-title diagnostics. The title never becomes executable shell
source. Do not replace the token with a fixed value or print other untrusted
metadata outside this boundary.

The workflow command audit in `scripts/test_workflow_command_safety.py`
covers `.github/workflows/pr-check.yml` (PR title command safety and Apple SDK
selection) and `.github/workflows/release-assets.yml` (Apple SDK selection). In
`pr-check.yml`, the event title is passed through the environment, concurrency
metadata and action/cache inputs are not interpolated into executable shell
source, and permissions and build steps remain unchanged. Static security
analysis also runs via `.github/workflows/codeql.yml` across `actions`, `python`,
and manual-build `java-kotlin` targets.

```sh
python3 scripts/test_android_alarm_security.py
python3 scripts/test_workflow_command_safety.py
```

`scripts/test_workflow_command_safety.py` runs the actual extracted shell and a
local model of modern and legacy runner-command parsing. It covers
multiline/CR payloads, masks, annotations, nested stop commands, shell
metacharacters, token freshness, and resumption of later diagnostics.
`scripts/test_android_alarm_security.py` asserts manifest keyguard/task
isolation attributes, Play Store manifest hardening
(`test_manifest_play_store_hardening`: `android:allowBackup="false"`,
`USE_EXACT_ALARM`, and `SCHEDULE_EXACT_ALARM` capped at `android:maxSdkVersion="32"`),
`FLAG_SECURE`, non-exported status, `finishAndRemoveTask()` lifecycle guards
(`test_locked_device_window_flags_and_lifecycle_on_dismiss`), and `BackHandler`
guarding while ringing (`test_alarm_activity_guards_back_press_while_ringing`).
Both are contract-level verification rather than execution on a hosted GitHub
runner or physical locked device.

## References

- [Android activity keyguard APIs](https://developer.android.com/reference/android/app/Activity#setShowWhenLocked(boolean))
- [Android urgent notification presentation](https://developer.android.com/develop/ui/compose/notifications/create-notification)
- [GitHub stop/resume workflow commands](https://docs.github.com/en/actions/reference/workflows-and-actions/workflow-commands#stopping-and-starting-workflow-commands)
- [Actions runner command parser](https://github.com/actions/runner/blob/main/src/Runner.Common/ActionCommand.cs)
- [Actions runner command manager](https://github.com/actions/runner/blob/main/src/Runner.Worker/ActionCommandManager.cs)

## Recorded verification

- **Android API 37 Emulator (`Medium_Phone_API_37.0`, PR #18):** Debug application started through the shipping Android Koin module, and an external attempt to launch `AlarmActivity` was rejected with Android's non-exported-component `SecurityException`. With a temporary secure PIN and lockdown enabled, launching `MainActivity` left the keyguard showing, input-restricted, and unoccluded (`deviceLocked=1`, `showing=true`, `inputRestricted=true`, `occluded=false`). The temporary PIN was removed afterward.
- **Android API 37 Emulator (`Medium_Phone_API_37.0`, `main` `5c87d42` debug APK):**
  - External `adb shell am start -n com.muhammadridha.fjalar/.AlarmActivity` rejected with `SecurityException` (`not exported`).
  - With temporary PIN `1234` locked (`showing=true, inputRestricted=true`) and `USE_FULL_SCREEN_INTENT` granted via `appops`, simulated GPS entering the 500 m radius launched `AlarmActivity` in isolated task `t40` (`occluded=true`) with `FLAG_SECURE` (`SECURE`) and a `VISIBILITY_PRIVATE` alarm notification + generic `publicVersion`.
  - `Recents` kept keyguard locked/occluded; rotation (`ROTATION_90` → `ROTATION_0`) kept `AlarmActivity` over keyguard.
  - `Snooze (+2 min)` scheduled exact `RTC_WAKEUP` (`window=0`) in `AlarmManager`; re-locking with PIN `1234` and waiting 2 minutes automatically re-launched `AlarmActivity` (`t42`, `FLAG_SECURE`) over the locked keyguard; single-tap on the Slide-to-Stop thumb did not dismiss. Temporary PIN was cleared afterward.
  - Pressing system `Back` while ringing exposed an accidental exit bug (`BackHandler` was previously gated only on `state.isOperationPending`), which is now guarded in `AlarmActivity.kt` (`state.isLoading || state.alarm != null || state.isOperationPending`) and asserted in `scripts/test_android_alarm_security.py`.
- **Contract-level regression checks (`scripts/test_android_alarm_security.py`):** Asserts manifest keyguard/task isolation attributes, Play Store manifest hardening (`test_manifest_play_store_hardening`), `FLAG_SECURE`, non-exported status, `finishAndRemoveTask()` lifecycle guards, and `BackHandler` guarding while ringing (`test_alarm_activity_guards_back_press_while_ringing`); `AlarmStateTransitionTest.kt` covers pure domain ringing, snooze, and dismiss transitions without lock state.
- **Still unverified:** Completing the locked-screen Slide-to-Stop swipe gesture on Android, physical TalkBack speech audio, foldable postures, map-bearing rotation, and older Android APIs (API 26–33).
