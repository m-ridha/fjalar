# Agent Guide for Fjalar (Wake Me at - Location-based alarm)

## Start here

Read the user's current instructions and inspect affected code before relying on documented behavior or historical passing checks. Canonical requirements and design tokens are tracked in the Notion documents below. Private planning files or memory summaries are not prerequisites.

- **PRD (Behavior & Invariants):** [PRD: Fjalar (Wake Me at) v0.5](https://app.notion.com/p/PRD-Fjalar-Wake-Me-at-4030ee070c2381068c72ff3840f77325)
- **UI/UX & Design Tokens:** [Product and UI Design: Fjalar (Wake Me at) v0.5](https://app.notion.com/p/Product-and-UI-Design-Fjalar-Wake-Me-at-4030ee070c2381008ebeddc2ab6c654e)
- **Interactive Screens & Themes:** [Google Stitch Project 12482101652095184669](https://stitch.withgoogle.com/projects/12482101652095184669) (`Liquid Glass Transit` & `Liquid Glass Transit Dark Mode`)
- **Approved 2D Vector App Icon:** [App Icon Design v1.1](https://app.notion.com/p/4040ee070c2381ea8359ef1f191029bf) (masters in `assets/icons/`)
- **Origin Epic:** [Wake Me at (Location-based alarm)](https://app.notion.com/p/Wake-Me-at-Location-based-alarm-4020ee070c2380d7a136ee85ffaf3e3e)
- **Package & Namespace:** `com.muhammadridha.fjalar`
- **Display Name:** "Wake Me at" (English) / "Bangunkan Saya di" (Bahasa Indonesia)

---

See [Current project state](docs/current-state.md) for implemented behavior and known platform limits. Keep product requirements distinct from verified implementation.

## Setup and checks

Preserve module `com.muhammadridha.fjalar`, Kotlin 2.x, Compose Multiplatform, and JetBrains Amper project structure (`project.yaml`, `module.yaml`). Prerequisites: JDK 17+, Android SDK, macOS Xcode 26.4+ (for iOS targets), and Python 3.10+ with Pillow (for icon generation and verification). Do not silently add third-party dependencies or replace Amper with custom Gradle without task authorization.

```sh
./kotlin test                               # Run all unit tests across commonTest and platform tests
./kotlin check                              # Run code analysis and compilation checks
./kotlin run androidApp                     # Run Android application debug build
python3 scripts/test_string_catalogs.py     # Verify Android native, iOS InfoPlist, and runtime localization catalog parity
python3 scripts/test_generated_icons.py     # Verify icon assets and safe-zone constraints
python3 scripts/test_generated_splash_assets.py  # Verify launch artwork, safe circle, and platform wiring
python3 scripts/test_generated_audio.py     # Verify generated/bundled alarm.wav assets
python3 scripts/test_android_alarm_security.py    # Verify AlarmActivity keyguard/task isolation & Play manifest hardening
python3 scripts/test_workflow_command_safety.py   # Verify CI workflow command & Xcode SDK safety
python3 scripts/test_release_metadata.py          # Verify release tag parsing & version generation
python3 scripts/test_upload_release_assets.py     # Verify APK/AAB/IPA release asset upload & SHA-256 logic
python3 scripts/test_build_release_ios.py         # Verify iOS archive & unsigned IPA packaging
```

Documentation-only changes need path/link checks, consistency review, and `git status -s`, not runtime tests. Report exact fresh commands/results. Historical acceptance is not a fresh run.

---

## Architecture & Implementation Rules (Hexagonal Architecture)

Follow strict **Hexagonal Architecture (Ports and Adapters)** (reference: Alistair Cockburn / Hilmar van der Veen):

1. **Dependencies point strictly inward:**
   - **Core Domain (`shared/src/domain/`):** Pure Kotlin. Absolutely **zero platform imports** (no Android, UIKit, MapLibre, SQLDelight, or network/hardware SDKs).
   - Domain contains only Entities & Value Objects (`LocationAlarm`, `AlarmSoundConfig`, `AlarmState`, `ScheduleType`, `TimeWindow`, `ThemeMode`, `AppLocale`, `GeoCoordinates`, `TriggerRadius`, `AlarmSchedule`, `SearchResultPlace`, `PlaceCategory`, `LocationFix`, `LocationAvailability`, `TrackingTier`, `RecentDestination`, `GeofenceRegion`, `GeofenceTransitionType`, `GeofenceTransitionEvent`), pure domain services (`AlarmEvaluator`, `ScheduleEvaluator`, `HaversineCalculator`, `DistanceCalculator`, `LocationTrackingPolicy`, `AlarmService`), and domain use cases (`domain/usecase/SynchronizeAlarmsUseCase.kt`).
2. **Ports define all external interactions:**
   - **Inbound Ports (`domain/ports/inbound/`):** Explicit use cases driven by UI and system receivers (`ObserveAlarmsPort`, `SaveAlarmPort`, `ToggleAlarmPort`, `HandleLocationUpdatePort`, `HandleGeofenceTransitionPort`, `DismissAlarmPort`, `SnoozeAlarmPort`, `SkipTodayPort`, `SyncSchedulesPort`, `DeleteAlarmPort`).
   - **Outbound Ports (`domain/ports/outbound/`):** All 11 SPI contracts declared by the domain (`LocationTrackerPort`, `AlarmSchedulerPort`, `AlarmRingerPort`, `MapRendererPort`, `SearchPlacesPort`, `AlarmRepositoryPort`, `PreferencesPort`, `AccessibilityPort`, `BackgroundSyncPort`, `GeofencePort`, `RecentDestinationsPort`).
   - Do not create interfaces for every internal concrete class. Use ports at architectural boundaries.
3. **Pluggable & Interchangeable Adapters (`adapters/`):**
   - Platform mechanisms (OpenStreetMap/MapLibre, Apple MapKit, Android `LocationManager`, iOS `CLLocationManager`, `RingtoneManager`/bundled `alarm.wav`, `PlaceSearchAdapter` with `AndroidNominatimEngine`/`IosAppleLocalSearchEngine`, `SharedPreferences`/`NSUserDefaults`, `AndroidAccessibilityAdapter`/`IosAccessibilityAdapter`, `AndroidBackgroundSyncAdapter`/`IosBackgroundSyncAdapter`, `AndroidGeofenceAdapter`/`IosRegionGeofenceAdapter`, `PersistentRecentDestinationsAdapter`) live solely in adapters.
   - Any adapter must be swappable without modifying domain entities, state machines, or unit tests.
4. **Defensive Domain Validation:**
   - Validate coordinate bounds (`-90..90`, `-180..180`), radius limits (`50m..10,000m`), and minute ranges (`0..1439`) before dispatching to ports or persistence.
   - Distinguish absence from failure. Never swallow errors to fabricate false success.
5. **Code Style & Readability:**
   - Write all Kotlin for human readability rather than compactness.
   - Use descriptive names, guard clauses, and clear control flow.
   - Avoid long unreadable chained functional expressions packed onto single lines. Expand logical blocks with consistent indentation.

---

## Dependency injection and Android security

- Koin definitions belong in `shared/src/di/` and target-specific `di/` packages. Follow [Dependency injection](docs/dependency-injection.md) for module assembly, lifetimes, startup, and fake platform graphs.
- Keep domain and ordinary application classes constructor-injected and Koin-free. Resolve dependencies only at framework composition boundaries. All inbound alarm ports must share one `AlarmService` and mutation mutex.
- Do not restore manual production containers or silently fall back to fake adapters/storage. Tests use isolated Koin applications or explicit constructor-injected fakes.
- Preserve Amper. The current classic DSL uses runtime graph tests. Do not claim compiler-plugin verification without supported integration and actual build evidence.
- `MainActivity` must never show ordinary navigation over the keyguard. Only the non-exported restricted `AlarmActivity` (`FLAG_SECURE`, separate task) may show while locked, with generic alarm copy and dismiss/snooze actions. Keep it in its separate task and finish it when ringing ends. Follow [Security](docs/security.md) for regression and device checks.
- Preserve Play Store manifest hardening (`android:allowBackup="false"`, `USE_EXACT_ALARM`, and `SCHEDULE_EXACT_ALARM` capped at `android:maxSdkVersion="32"`, verified by `scripts/test_android_alarm_security.py`) and keep disclosures aligned with [Privacy Policy](docs/privacy-policy.md) and [Google Play declarations](docs/google-play-declarations.md).
- Treat event text printed by CI as untrusted runner-command input. Use a fresh unpredictable stop/resume token around such output, keep values in environment variables, and run `python3 scripts/test_workflow_command_safety.py` after workflow changes. Static security analysis also runs via `.github/workflows/codeql.yml`.

---

## UI Design Consistency (Liquid Glass & Bilingual Transit)

Follow the [Product and UI Design Specification](https://app.notion.com/p/4030ee070c2381008ebeddc2ab6c654e) and Stitch project `12482101652095184669`.

1. **Materiality & Tokens:**
   - Map is the living canvas filling 100% of the viewport edge-to-edge.
   - Use layered translucent frosted-glass surfaces with `1 dp` specular top/left rim highlights.
   - Official tokens (`shared/src/ui/theme/LiquidGlassTokens.kt`):
     - **Light Mode (`Daylight Glass`):** Canvas `#F2F3F8`, Primary `#007AFF`, Secondary `#34C759`, Text `#1A1B1F`.
     - **Dark Mode (`Nocturnal Obsidian Glass`):** Canvas `#0C0E14`, glass surfaces `#181C26`/`#1E2330`, Primary `#00D2FF`, Secondary `#00E676`, Text `#FFFFFF`.
2. **Accessibility & Reduce Transparency Fallback:**
   - `Modifier.glassSurface` currently draws tinted backgrounds and gradient borders, without Gaussian backdrop blur. Live OS reduce-transparency / high-contrast observation is wired via `AccessibilityPort`, `AndroidAccessibilityAdapter`, `IosAccessibilityAdapter`, and `expect/actual isReduceTransparencyActive()` (`shared/src/ui/accessibility/ReduceTransparency.kt`, consumed in `App.kt`, `FjalarApp.kt`, `AlarmActivity.kt`, and `LiquidGlassTheme.kt`) to switch to 92% opaque tinted surfaces:
     - `ReducedTransparencyLightLiquidGlassColors`: `#F4F3F8` @ 92% with 1.5 dp high-contrast border.
     - `ReducedTransparencyDarkLiquidGlassColors`: `#191B22` @ 92% with 1.5 dp high-contrast border.
   - Target `>= 4.5:1` WCAG AA contrast over surfaces. Token tests assert that threshold against the fallback colors; measured primary-text ratios exceed 15:1, but they do not prove contrast over every live map composition.
3. **Bilingual Layout & Text Expansion (`en` & `id`):**
   - Keep shared UI and iOS notification text in the shared English and Indonesian catalog. Keep Android notification text in native string resources and resolve it using the saved app language. Launcher names and OS permission prompts follow system localization. Display names are *Wake Me at* (EN) and *Bangunkan Saya di* (ID).
   - Bahasa Indonesia strings are `15%–25%` longer (e.g. *Geser untuk mematikan alarm*, *Alarm tersimpan*, *Lewati alarm berikutnya*; *Lewati Hari Ini* is used on Android's ongoing notification action). UI pills, cards, and bottom sheets must use adaptive auto-wrapping and flexible widths without text clipping at `320 dp–390 dp`.
   - Day chips must display `Mo Tu We Th Fr Sa Su` in English and `Sn Sl Rb Km Jm Sb Mg` in Bahasa Indonesia to avoid ambiguous single-letter duplicates (*Senin, Selasa, Sabtu*).
4. **Ergonomics & Tabular Numerals:**
   - Use tabular numbers (`tnum`) for all distance readouts (`420m`), telemetry speeds (`34 km/h`), and time windows (`07:00 – 09:30`).
5. **Browse and edit separation:**
   - Main-map taps, pans, and search results only change browsing state. A new alarm needs an explicit destination selection in the map picker. Explicit `Save` validates in place, keeps invalid input for correction, and retains the editor for retry on failed saves. Toolbar Back and Android system Back never auto-save: clean editors exit immediately, while unsaved changes prompt a 2-action confirmation dialog (`Keep editing` / `Discard`).
   - New alarms default to 100 m. Editor presets are 50, 100, 200, 300, 500, 1,000, 2,000, and 3,000 m; the slider spans 50 m to 3 km. Keep the 10 km domain maximum for existing saved values.

---

## Safety Constraints & Invariants (Hard Non-Negotiables)

Read and strictly preserve these invariant behaviors:

1. **100% On-Device Privacy:**
   - Location coordinates, saved places (home/office), and commute schedules stay strictly in on-device storage.
   - Zero remote tracking, zero analytics harvesting location coordinates, zero external server sync.
   - Online map tiles/styles (Carto/OSM via MapLibre on Android, Apple MapKit on iOS) and user-initiated place search (typed query plus map center rounded to 2 decimals, ≈1 km, sent to OSM Photon on Android or Apple `MKLocalSearch` on iOS) are the only outbound HTTPS data paths; exact distances are computed locally, and provider results, queries, and coarse centers are never persisted.
2. **0% Runaway GPS Battery Drain:**
   - Background GPS polling runs only for active alarm monitoring. A visible foreground Map may independently request location even without an armed alarm. Its map-only request must stop when the Map is hidden or the app backgrounds.
   - Outside active alarm monitoring or immediately after alarm dismissal, background location polling must stop completely.
3. **Sleepy-Eyes Dismissal Safety:**
   - When the alarm triggers, it must display an unmistakable full-screen lock-screen alert with the oversized frosted **`Slide to Stop Alarm`** track.
   - Accidental single taps, pocket touches, or quick bounces must never dismiss an active alarm.
4. **Zero Distraction / Ad Invariant:**
   - Never display an advertisement before, during, or obstructing the dismissal of an active wake-up alarm. (v1 is 100% free and ad-free).
5. **Once-Per-Window Completion Guard:**
   - When a scheduled alarm is dismissed during an active window, it transitions to `COMPLETED_FOR_WINDOW` and records `suppressedUntil` set to that window's end instant. It must not re-trigger while inside that window or before that instant (including across midnight).
6. **Graceful GPS Degradation & Accuracy Filter:**
   - Reject inaccurate GPS fixes where `horizontalAccuracy > radius * 0.8` from transitioning an alarm to `RINGING`, preventing false wakeups.
   - Android uses GPS and network providers through `LocationManager`. Keep coarse fixes available for degraded telemetry. Only fixes meeting the accuracy threshold may trigger the alarm.
7. **Snooze:**
   - Snooze persists a two-minute deadline. On iOS, its local notification is user-facing. Suspended state is reconciled on the next execution on a best-effort basis.
8. **iOS Background Execution Boundary:**
   - On Android, `AlarmManager.setExactAndAllowWhileIdle()` triggers a broadcast receiver with a `WakeLock` to invoke `syncSchedules()`.
   - On iOS, local notifications scheduled via `UNUserNotificationCenter` are strictly user-facing alerts. They do not afford background code execution to transition an alarm from `SCHEDULED_IDLE` to `ARMED_MONITORING` while the app is suspended without user interaction.
   - iOS synchronizes schedules when the app executes again. `iosApp/src/Info.plist` declares the `fetch` background mode and `BGTaskSchedulerPermittedIdentifiers` (`com.muhammadridha.fjalar.refresh`), `IosModule.kt` calls `registerBackgroundSyncTask()` at launch, and `FjalarViewModel` invokes `SynchronizeAlarmsUseCase` (on launch, foreground/background transitions, locale change, and alarm mutations) to schedule `BGAppRefreshTaskRequest` only when scheduled or snoozed alarms need refresh (cancelling otherwise). OS background delivery remains best-effort.

---

## Tests & Asset Validation

1. **Test pure domain logic in `commonTest`:**
   - Test `HaversineCalculator`, `ScheduleEvaluator`, `AlarmEvaluator`, `LocationTrackingPolicy`, `GeofenceRegion`, `SynchronizeAlarmsUseCase`, `PlaceSearchAdapter`, and `PlaceCategoryHeuristics` thoroughly using pure Kotlin without mocks or platform SDKs.
   - Cover boundary conditions: midnight-crossing windows (e.g., `23:00–02:00`), leap years, weekend/weekday bitmasks, holiday skip logic, and GPS accuracy jitter.
2. **Use Mock Adapters / Test Fakes:**
   - Use shared fakes in `shared/test/fakes/FakeAdapters.kt` (`InMemoryAlarmRepository`, `FakeLocationTracker`, `FakeAlarmRinger`, `FakeAlarmScheduler`, `FakeClock`, `FakeAccessibilityAdapter`, `FakeRecentDestinationsAdapter`, `FakeBackgroundSyncAdapter`, `FakeGeofenceAdapter`, `FakeOnlineGeocodingEngine`), `InMemoryKeyValueStorage` (`shared/test/adapters/storage/InMemoryKeyValueStorage.kt`), and `PlaceSearchAdapter` with `FakeOnlineGeocodingEngine` or a local `FakeSearchPlacesPort` (`FjalarViewModelTest.kt`) for use case and ViewModel testing.
   - Use fixed clocks / timestamps and deterministic coordinates to eliminate flaky test timing.
3. **App Icon & Audio Asset Generation & Verification:**
   - All mobile launcher icons must be generated from `assets/icons/icon_master_*.png` via `python3 scripts/generate_app_icons.py` and verified with `python3 scripts/test_generated_icons.py`:
     - Android adaptive foreground and monochrome layers must reside strictly inside the inner 66 dp (264 px / radius 132 px at xxxhdpi) safe center circle.
     - iOS 18 Asset Catalog must register Universal Light, Dark (`luminosity = dark`), and Tinted appearances in `Contents.json`.
   - Bundled fallback alarm audio (`alarm.wav`, `22.05 kHz` 16-bit mono PCM) is generated via `python3 scripts/generate_alarm_sound.py` into `assets/audio/alarm.wav`, `iosApp/src/alarm.wav`, and `androidApp/res/raw/alarm.wav` (retained during R8 resource shrinking via `androidApp/res/raw/keep.xml`), and verified via `python3 scripts/test_generated_audio.py`.
   - Native launch artwork is derived from the SVG icon masters (`assets/icons/icon_master_light.svg` and `assets/icons/icon_master_dark.svg`) via `python3 scripts/generate_splash_assets.py` (`androidApp/res/drawable[-night]/ic_splash_icon.xml`, `iosApp/src/Assets.xcassets/LaunchIcon.imageset`, `LaunchBackground.colorset`) and verified via `python3 scripts/test_generated_splash_assets.py`. Android 12+ paints only the central 192 dp of the 288 dp splash canvas inside a circular mask, so all emblem curves must stay inside a `size / 3` radius on every launch vector.
4. **Catalog Parity:**
   - Maintain automated tests asserting identical string keys and argument placeholders across `en` and `id` catalogs (`python3 scripts/test_string_catalogs.py` and `shared/test/localization/CatalogParityTest.kt`).

---

## Working Discipline and Pull Requests

1. **Autonomy & Edits:** Continue authorized reversible work autonomously. Inspect `git status` and preserve user edits.
2. **Commit Subject Format:** `<type>(<scope>): <subject>` (concise present tense, e.g. `feat(domain): add trigger radius presets`, `fix(ui): resolve contrast`). Reference: [Semantic Commit Messages](https://gist.github.com/joshbuchea/6f47e86d2510bce28f8e7f42ae84c716#file-semantic-commit-messages-md).
   - Types: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`.
   - Branch convention: `<type>/<short-kebab-case-subject>`.
3. **Pull Request Descriptions:** Must follow [`.github/pull_request_template.md`](.github/pull_request_template.md) including the Hexagonal Architecture & Invariants checklist, concrete changes made, and fresh `./kotlin test` execution evidence.
4. **Code Review Workflow (Threaded Inline Comments):**
   - **Requesting Changes via Inline Comment Threads:**
     Reviewers (human or agent) must post targeted **inline comments** on the exact diff lines or files requiring attention. Clearly categorize findings (e.g. 🚨 *Safety Invariant Violation*, ⚠️ *Quality/Edge-case*, 💡 *PRD Alignment*).
   - **Author Response & Commit Reference:**
     The author or implementing agent must address every inline thread. After making fixes, commit and push to the PR branch, then **reply directly to the comment thread** explaining what was changed and referencing the commit SHA (e.g., `Addressed in commit abc1234: ...`). Authors must not resolve comment threads themselves.
   - **Reviewer Verification & Resolution:**
     The reviewer inspects the updated code, runs fresh verification commands (`./kotlin test` / `./kotlin check`), and either:
     - **Resolves the thread:** If the fix is verified, the reviewer replies confirming the verification (e.g., `Verified in commit abc1234: ...`) and marks the thread resolved.
     - **Requests further refinement:** If issues remain, the reviewer replies to the thread explaining what is still missing.
   - **Zero Unresolved Threads to Merge:** A PR must not be merged until 100% of review comment threads are verified and resolved, and all automated checks pass cleanly.
