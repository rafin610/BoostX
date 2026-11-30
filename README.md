# BoostX

BoostX is a non-root Android game launcher and session manager built with Kotlin, Jetpack Compose (Material 3), and the **Obsidian Glass** design system.

## Core Principles

- **No fake claims**: BoostX never claims to overclock the CPU/GPU or raise hardware FPS limits, and never fabricates "apps using the most RAM" rankings without Shizuku access.
- **Real measurements only**: Live RAM pressure, available/cached/swap stats (`/proc/meminfo` with `ActivityManager.MemoryInfo` fallback), own app footprint (`Debug.getMemoryInfo`), and cleanup deltas (`availableAfterMb - availableBeforeMb`, even when zero or negative) are measured directly on-device. When freed memory is small or zero, BoostX reports that plainly.
- **Strict safety & battery hygiene**: Cleanup protects the foreground app, target game, system apps, launcher, keyboards/IME, phone/dialer, SMS/messaging apps, alarm/clock apps, BoostX itself, and the user's **Keep running** list. Memory sampling runs every 2 seconds only while a relevant screen/card/overlay is visible or a session is active, and stops otherwise. Both `BoostXApp` and `SessionMonitorService` implement `ComponentCallbacks2.onTrimMemory` to clear image caches and trim polling under memory pressure.
- **Automatic settings recovery**: Original Do Not Disturb, brightness mode/level, and auto-rotate values are persisted to DataStore before changes are applied, restored automatically when a game leaves the foreground, and recovered on next app launch if interrupted mid-session.

---

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose + Material 3, Navigation Compose
- **Design System**: Obsidian Glass (`#0B0A10` canvas + top-right `#C040FB` ambient radial glow, bundled static `Plus Jakarta Sans` font family, `chrisbanes/haze` real backdrop blur with translucent gradient fallback)
- **Architecture**: MVVM + Clean Architecture (`data`, `domain`, `ui`, `service`, `util`)
- **DI & Persistence**: Hilt, Room v2 (`games`, `profiles`, `sessions`, `cleanup_runs`, `keep_apps`, `session_memory_samples` with `MIGRATION_1_2`), Preferences DataStore
- **Optional Advanced Capability**: Shizuku API (`dev.rikka.shizuku:api` & `provider` `13.1.5`, off by default)
- **SDK Targets**: `minSdk = 26`, `targetSdk = 36`, `compileSdk = 37`

---

## Package & AIDL Structure

```text
app/src/main/
├── aidl/com/boostx/app/shizuku/
│   └── IBoostXMemoryService.aidl # Allowlisted UserService IPC (dumpsys meminfo, force-stop, trim)
└── java/com/boostx/app/
    ├── BoostXApp.kt              # Application entry point + recovery + ComponentCallbacks2 trim
    ├── MainActivity.kt           # Edge-to-edge single-activity Compose host
    ├── data/
    │   ├── di/                   # Hilt database, coroutine dispatchers & repository bindings
    │   ├── local/                # Room database v2, migrations, DAOs, entities, DataStore
    │   ├── repository/           # Game, Profile, Session, Memory, Telemetry, Preferences repos
    │   ├── shizuku/              # UserService, command validator, timeout/fallback Shizuku gateway
    │   └── source/               # ProcMemInfoParser, DumpsysMemInfoParser, battery/thermal/ping/settings
    ├── domain/
    │   ├── model/                # Game, Profile, Session, CleanupRun, KeepApp, MemoryPressure, etc.
    │   ├── repository/           # Repository, cleanup gateway, Shizuku & telemetry interfaces
    │   └── usecase/              # MemoryCleaner, PrepareBoostSession, ScanGames, RestoreSystemSettings, TestConnection
    ├── service/                  # SessionMonitorService (10s session RAM sampler + overlay), FloatingOverlayPill
    ├── ui/
    │   ├── components/           # GlassCard, HeroGlassCard, GlassNavBar, Buttons, Switch, SearchField, SessionMemoryTrendChart
    │   ├── navigation/           # BoostXNavHost (onboarding, 4-tab shell, Memory, Keep running)
    │   ├── screens/
    │   │   ├── boost/            # Pre-launch Boost checklist backed by MemoryCleaner
    │   │   ├── library/          # Live RAM card, Continue playing hero, game scanner, app picker
    │   │   ├── memory/           # MemoryScreen (pressure, clean CTA, aggressiveness, Shizuku, recent cleanups, trend) & KeepAppsScreen
    │   │   ├── onboarding/       # Explainer + optional permission checklist
    │   │   ├── profiles/         # Default & per-game profiles, aggressiveness selector, Keep running link
    │   │   ├── stats/            # Session KPIs, weekly bar chart, By game, Recent sessions & RAM trend
    │   │   └── tools/            # Smart Memory Manager entry, network diagnostics, capture, Game Mode, storage
    │   └── theme/                # Obsidian Glass palette, typography, shapes, reduce-motion support
    └── util/                     # FormatUtils, MotionUtils, PermissionUtils
```

---

## Setup & Build

### Prerequisites
- **Android Studio** supporting AGP `9.5.3` and Android SDK API `37` (`compileSdk = 37`, minor API level `2`)
- **JDK 17+**

### Build & Install
1. Open the repository root in Android Studio (`File -> Open`).
2. Ensure Android SDK Platform 37 and Build-Tools are installed via **SDK Manager**.
3. Build or install from terminal via Gradle Wrapper:

```bash
./gradlew assembleDebug
```

### Running Tests
- **JVM Unit Tests** (60+ tests across `MemoryCleanerTest`, `MemoryRepositoryImplTest`, `ProcMemInfoParserTest`, `DumpsysMemInfoParserTest`, `ShizukuCommandValidatorTest`, `MemoryPressureTest`, `SessionMemoryDownsamplerTest`, `PrepareBoostSessionUseCaseTest`, `MemoryViewModelTest`, `KeepAppsViewModelTest`, `StatsViewModelTest`, `ProfilesUiStateTest`, `FormatUtilsTest`, etc.):
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Compile & Verify Android Instrumentation Tests**:
  ```bash
  ./gradlew compileDebugAndroidTestKotlin
  ```
- **Run Instrumentation UI & Room Migration Tests** (`BoostFlowUiTest`, `BoostBottomSheetContentTest`, `FloatingOverlayPillTest`, `MemoryScreenTest`, `KeepAppsScreenTest`, `BoostXDatabaseMigrationTest`, `OnboardingScreenTest` — requires connected device/emulator):
  ```bash
  ./gradlew connectedDebugAndroidTest
  ```

---

## Permissions & Play Store Compliance

Every optional special access permission includes a clear rationale in Onboarding and Tools, can be skipped without blocking core launcher/session features, and disables only the dependent option with an inline **Turn on in settings** action when missing:

| Permission / Access | Type / Scope | Purpose in BoostX | Behavior When Denied / Disabled |
|---|---|---|---|
| **Kill background processes** (`KILL_BACKGROUND_PROCESSES`) | Normal install-time permission | Signals Android `ActivityManager.killBackgroundProcesses()` during **Clean memory now** and pre-launch Boost on eligible, non-protected user packages | Normal install-time permission; results always show measured RAM delta honestly (even zero or negative) |
| **Usage access** (`PACKAGE_USAGE_STATS`) | Special app access (user-granted in System Settings) | Filters **Light** (unused 24h+) and **Balanced** (unused 15m+) cleanup targets by recent app activity, detects foreground game exit, and queries per-game app storage via `StorageStatsManager` | Never crashes. Light/Balanced fall back cleanly to **Strong** behavior with an inline **Turn on in settings** prompt; session monitoring falls back to manual **Stop session** notification/overlay control |
| **Scoped `<queries>` visibility** | Manifest intent & package queries | Discovers launchable games (`MAIN/LAUNCHER`), protects launcher (`MAIN/HOME`), dialer (`DIAL`), SMS/messaging (`SENDTO smsto:`), alarm/clock (`SET_ALARM`, `SHOW_ALARMS`), and checks whether Shizuku (`moe.shizuku.privileged.api`) is installed | Only declared system roles and launcher apps are visible; unlisted third-party apps stay hidden from normal queries |
| **Display over other apps** (`SYSTEM_ALERT_WINDOW`) | Special overlay permission | Renders the floating glass telemetry pill (with pressure dot indicator) and optional one-time **Critical** memory non-blocking hint during a session | Floating stats toggle is disabled cleanly and skipped during Boost preparation |
| **Do not disturb access** (`ACCESS_NOTIFICATION_POLICY`) | Special notification policy access | Enables `INTERRUPTION_FILTER_ALARMS` during active play and restores the prior filter afterwards | Do Not Disturb toggle is disabled with **Turn on in settings** action |
| **Modify system settings** (`WRITE_SETTINGS`) | Special settings permission | Locks chosen brightness and rotation during play and restores original values on exit | Brightness/rotation lock toggles stay disabled; `WakeLock` screen-awake remains functional |
| **Notifications** (`POST_NOTIFICATIONS`) | Runtime notification permission (API 33+) | Displays foreground session status, controls, and overheat/low-battery alerts | Alerts remain muted in notification shade while in-overlay hints remain available |
| **Foreground services** (`FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `FOREGROUND_SERVICE_MEDIA_PROJECTION`) | Service capabilities | Keeps session timer, settings restoration, floating stats, 10-second session memory sampling, and explicit user-approved screenshots/screen recordings running during active play | Screen capture requires per-action MediaProjection consent; monitoring runs only during active sessions |
| **Shizuku API** (`moe.shizuku.manager.permission.API_V23` via `dev.rikka.shizuku`) | Optional third-party IPC (off by default) | When enabled by the user and granted inside Shizuku Manager, reads `dumpsys meminfo` for real per-app PSS/RSS rankings (**Top memory users**) and uses allowlisted `am force-stop <pkg>` / guarded `cmd activity send-trim-memory` | Disabled by default (**Top memory users** shows locked card). All calls enforce timeouts, strict package/trim allowlists (never raw user shell strings), and automatic fallback to Normal mode |

### Play Store Policy Justification Notes
- **No `QUERY_ALL_PACKAGES`**: BoostX uses targeted `<queries>` entries instead of `QUERY_ALL_PACKAGES` for launcher discovery, built-in protection of phone/SMS/clock/launcher/keyboard categories, and optional Shizuku detection.
- **Accurate user claims & non-root boundary**: BoostX requires no root access, avoids hidden `@SystemApi` memory-killing hacks, never claims hardware CPU/GPU/FPS gains, and transparently tells users when cleanup helps little or when background processes may be restarted by Android.
- **No forced battery exemption**: Never calls `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`. Background memory polling is gated on visible UI / active session lifecycles and suspends cleanly under `onTrimMemory`.
- **Safe optional privilege boundary (Shizuku)**: Shizuku integration relies strictly on user opt-in, runtime Shizuku permission approval, and narrow AIDL methods using validated package identifiers—with zero shell command construction from unvalidated user text.
# BoostX


## Firebase Analytics and automatic updates

BoostX is connected to the Firebase project `boostx-9ec61` for the Android package `com.boostx.app`. Firebase Analytics automatically reports first opens, active users, retention, device/app versions, and engagement in the Firebase Console. BoostX also sends privacy-safe `boostx_app_initialized`, `boost_started`, and `game_launch` events without account IDs, email addresses, or custom device identifiers.

The app includes Google Play Immediate In-App Updates. When a newer version is published on Google Play with a higher `versionCode`, an installed Play version prompts the user to update when the app resumes. Debug and sideload installs safely skip this Play-only flow.

For local builds, keep the downloaded Firebase file at `app/google-services.json`; it is intentionally ignored by Git. For a Play release, configure the existing release keystore properties (`boostxReleaseStoreFile`, `boostxReleaseStorePassword`, `boostxReleaseKeyAlias`, and `boostxReleaseKeyPassword`) and publish an AAB. Firebase shows users/active users; download and install counts come from Google Play Console, not Firebase Analytics.
