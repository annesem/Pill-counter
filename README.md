# Medication Tracker

An Android medication adherence app that helps users manage their daily medications, log doses, track progress, and stay on target with a personalised goal.

---

## Features

- **Add medications** — name, dosage unit, schedule (daily or specific days), date range, reminder sound, optional photo/colour
- **Daily view** — week calendar strip, doses grouped by Morning / Afternoon / Evening, one-tap logging
- **Intelligent logging** — future doses show "Upcoming" and cannot be tapped; past/current doses toggle between "Log now" and "Taken"
- **Progress screen** — weekly adherence ring, taken-vs-scheduled count, goal comparison
- **Personal goal** — set a 10–100 % adherence target via a SeekBar; displayed and evaluated on the Progress screen
- **Medication reminders** — AlarmManager-based notifications at each scheduled dose time
- **Fully offline** — no network connection required; all data stored on device

---

## App Screens / Activities

### Live activities (reachable via normal navigation)

| Activity | Purpose |
|---|---|
| `SplashActivity` | Animated launch screen |
| `MainActivity` | Navigation host; bottom nav bar with Today, Progress, Goal, Medications, Add items |
| `AddPillActivity` | Add or edit a medication — name, dosage, schedule, start/end dates, reminder times |
| `GoalActivity` | Set personal weekly adherence goal (10–100 %, step 10) |
| `ProgressActivity` | Weekly adherence ring, taken/scheduled breakdown, goal evaluation |

### Fragments hosted by MainActivity

| Fragment | Purpose |
|---|---|
| `TodayFragment` | Daily dose view with week calendar; swipe to navigate weeks; tap a dose to log it |
| `MedicationsFragment` | Full medication list; tap a medication to view/edit it in `AddPillActivity` |

### Legacy / superseded activities

Declared in `AndroidManifest.xml` from an earlier version of the app but no longer launched from the current UI. Their original responsibilities (dosage entry, schedule/time selection, reminder sound, colour/photo picker, advanced config) were consolidated into `AddPillActivity`:

- `AddDosageActivity`
- `ScheduleActivity`
- `AlertSoundActivity`
- `AddColorOrPhotoActivity`
- `MedicineConfigActivity`

`BaseActivity` is a shared base class providing common setup (locale handling, edge-to-edge system bars) for the activities above — it is not a navigable screen on its own.

---

## Assignment Requirement Mapping

| # | Requirement | How it is satisfied |
|---|---|---|
| 1 | User specifies individual goal | `GoalActivity` — SeekBar persists goal to `SharedPreferences`; `ProgressActivity` evaluates adherence against it using `AdherenceCalculator.isGoalMet()` |
| 2 | Screens to enter performance data | `AddPillActivity` — full medication add/edit form (name, dosage, schedule, times); `TodayFragment` — tap a scheduled dose to log it as taken |
| 3 | Data storage + progress evaluation | SQLite (`PillReminder.db` via `DataBaseHelper`) for medication records; `SharedPreferences "today_doses"` for dose-taken state; `AdherenceCalculator` for percentage arithmetic; `ProgressActivity` renders the weekly summary |
| 4 | Several Android activities | 5 reachable activities — `SplashActivity`, `MainActivity`, `AddPillActivity`, `GoalActivity`, `ProgressActivity` (additional legacy activities are declared in `AndroidManifest.xml` but superseded — see _App Screens / Activities_) |
| 5 | Unit tests | `AdherenceCalculatorTest` (16), `TimeSlotUtilsTest` (26), `MedicationIconUtilsTest` (34), `MedicineStatusUtilsTest` (15), and `NotificationTimeFormatterTest` (7) — 98 test methods total, all run on the host JVM with `.\gradlew.bat testDebugUnitTest` |
| 6 | Material Design guidelines | `com.google.android.material:material:1.12.0` dependency; `AppCompatActivity` base; `RecyclerView`, `MaterialButton`, `CircularProgressIndicator`; edge-to-edge window treatment; consistent 4 dp grid spacing and minimum 48 dp touch targets; see _Material Design_ section below |
| 7 | Source code documentation / KDoc | All major public classes and methods carry KDoc: `DataBaseHelper`, `MainActivity`, `AddPillActivity`, `TodayFragment`, `TodayMedicationAdapter`, `GoalActivity`, `ProgressActivity`, `AdherenceCalculator`, `TimeSlotUtils` |
| 8 | GitHub repository readiness | Clean build from source; `.gitignore` covers all generated and local files; `local.properties` excluded; no secrets in source; `README.md` present |

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | XML Layouts + ViewBinding |
| Navigation | Explicit Intents + ViewPager2 |
| State | Activity/fragment state with SharedPreferences and SQLite |
| Database | SQLite via `DataBaseHelper` (asset-copy pattern) |
| Dependency Injection | Manual constructor injection |
| Async | Android framework callbacks and broadcast receivers |
| Image loading | Glide |
| Notifications | AlarmManager + BroadcastReceiver |
| UI components | Material Components 1.12.0, AppCompat |
| Min SDK | 23 (Android 6.0) |
| Target / Compile SDK | 34 (Android 14) |

---

## Data Storage

### Medication records — SQLite

`DataBaseHelper` copies a pre-built `PillReminder.db` from `assets/` on first launch and opens it as a read/write SQLite database. The `Medicine` table stores all medication metadata: name, dosage, schedule, date range, frequency, reminder sound, and colour/photo.

### Dose-taken state — SharedPreferences

Each logged dose is stored as a boolean entry in the `"today_doses"` SharedPreferences file with the key format:

```
"${medicineId}_${yyyy-MM-dd}_${timeLabel}"
```

For example: `"3_2025-06-09_08/00 AM"`. When a medication is deleted, all matching keys are pruned by `DataBaseHelper.delete()`.

### Adherence goal — SharedPreferences (default file)

The user's goal percentage is saved as an integer under `Constant.GOAL_PREFS_KEY = "adherence_goal"` in the app's default SharedPreferences file. The default value is `Constant.GOAL_DEFAULT = 80` (80 %).

---

## Progress Evaluation

`ProgressActivity.calculateWeeklyProgress()` counts taken and scheduled doses for the current week (Monday through today only — future days are excluded to avoid deflating the percentage). `AdherenceCalculator.achievedPercent(taken, scheduled)` returns an integer percentage. `AdherenceCalculator.isGoalMet(achieved, goal)` compares it against the stored goal and drives the "Goal Met ✓" / "Below Goal" label colour.

---

## Notifications

Reminders are delivered through `AlarmManager` and `MyBroadcastReceiver`, which re-arms itself for the next day after each notification fires. The reminder time shown in the notification title is converted by the pure `NotificationTimeFormatter.formatNotificationTime()` helper: the stored 24-hour `HH/mm` value (for example `17/18`) is converted to the app's standard 12-hour display (`5:18 PM`). This formatter is covered by seven dedicated host-side JUnit tests (`NotificationTimeFormatterTest`). Unit testing covers this time-formatting logic only — the broader notification/alarm pipeline (`AlarmUtils`, `MyBroadcastReceiver`, `OnBootReceiver`) is not unit-tested, since it depends on Android framework classes that don't run on the host JVM.

---

## Material Design

The app uses the `com.google.android.material:material:1.12.0` library and follows Material Design principles:

- **Components**: `MaterialButton`, `CircularProgressIndicator`, `RecyclerView` with `LinearLayoutManager`, `AppCompatActivity`, `BottomNavigationView`
- **Touch targets**: All interactive elements meet the 48 dp minimum
- **Spacing**: 4 dp base grid used throughout layouts
- **Typography**: Consistent heading / body / caption hierarchy
- **Colour system**: Coordinated primary (teal), surface, and accent palette defined in `res/values/colors.xml`
- **Edge-to-edge**: `WindowCompat.setDecorFitsSystemWindows(window, false)` applied on all screens; `ViewCompat.setOnApplyWindowInsetsListener` adjusts padding/margin per screen
- **Elevation and shadows**: Cards use `elevation` attributes; bottom navigation uses a subtle shadow separator
- **Navigation**: Single-activity host (`MainActivity`) with a bottom navigation bar and `ViewPager2` for the two main tabs

---

## Build Instructions

### Requirements

- **JDK 17**, or the JetBrains Runtime (JBR) bundled with a compatible Android Studio installation. A verified JDK 17 distribution is already bundled under `.gradle/jdks/temurin17/` in this repository — no separate install is required. **Java 8 is not supported**: the project's `compileOptions`/`kotlinOptions` target Java 17, and the Android Gradle Plugin version used here will fail to resolve if Gradle runs on a Java 8 JVM.
- Android SDK with Build Tools 34 and Platform 34
- No network required at build time (all dependencies cached in Gradle)

### Build (Windows PowerShell)

```powershell
$env:JAVA_HOME = (Resolve-Path '.gradle\jdks\temurin17\jdk-17.0.19+10').Path
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat assembleDebug
```

The APK is output to `app/build/outputs/apk/debug/app-debug.apk`.

### Build (macOS / Linux bash)

```bash
export JAVA_HOME=$(realpath .gradle/jdks/temurin17/jdk-17.0.19+10)
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew assembleDebug
```

---

## Test Instructions

Unit tests run on the host JVM (no device required):

```powershell
# Windows PowerShell
$env:JAVA_HOME = (Resolve-Path '.gradle\jdks\temurin17\jdk-17.0.19+10').Path
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat testDebugUnitTest
```

```bash
# macOS / Linux
./gradlew testDebugUnitTest
```

Lint can be run the same way, substituting `lintDebug` for `testDebugUnitTest`; the HTML report is written to `app/build/reports/lint-results-debug.html`.

The project contains **98 test methods, all passing**, across five test classes:

| Test class | Tests | What it covers |
|---|---|---|
| `AdherenceCalculatorTest` | 16 | `achievedPercent` and `isGoalMet` arithmetic, edge cases, integer truncation |
| `TimeSlotUtilsTest` | 26 | Time-string parsing, slot classification (Morning/Afternoon/Evening boundaries), 12-hour display formatting, sort-key generation |
| `MedicationIconUtilsTest` | 34 | Medication icon mapping from name/dosage keywords (spray, drops, liquid/ml/cc/syrup/spoon, tablet, vitamin/supplement family, pill fallback), case-insensitive matching, keyword-priority ordering, and Morning/Afternoon/Evening tile background + tint colour resource mappings |
| `MedicineStatusUtilsTest` | 15 | Active / Paused / Completed status derivation, Paused taking precedence over Completed, past/today/future End Date handling, blank/malformed End Date fallback to Active, time-of-day normalization at the day boundary, and status-to-colour resource mapping |
| `NotificationTimeFormatterTest` | 7 | Conversion of stored `HH/mm` time strings, including legacy AM/PM suffixes, to 12-hour display (for example `'17/18'` → `5:18 PM`) |
| **Total** | **98** | All 98 tests pass: 0 failures, 0 errors, 0 skipped |

**Known limitations:** these are host-JVM unit tests of pure logic only — there are no database tests (`DataBaseHelper` / SQLite), no activity or UI instrumentation tests, and no notification/alarm scheduling tests. Unit testing covers the `NotificationTimeFormatter` time-conversion logic only, not the full notification/alarm delivery pipeline.

---

## KDoc / Documentation

All public classes and their significant methods carry KDoc comments explaining purpose, parameters, return values, and non-obvious implementation decisions:

- `DataBaseHelper` — asset-copy pattern, all CRUD methods documented
- `MainActivity` — navigation setup, edge-to-edge system bar handling
- `AddPillActivity` — add/edit flow, mode switching (add vs. view vs. edit)
- `TodayFragment` — dose list building, loggability logic, week navigation
- `TodayMedicationAdapter` — state machine (Upcoming / Log now / Taken), section count pill
- `GoalActivity` — SeekBar encoding (index × 10 = percent)
- `ProgressActivity` — weekly calculation, date-range helpers
- `AdherenceCalculator` — pure arithmetic, integer truncation rationale
- `TimeSlotUtils` — time parsing, slot classification, display formatting
- `MedicineStatusUtils` — Active/Paused/Completed status derivation rules
- `NotificationTimeFormatter` — stored `HH/mm` time to 12-hour display conversion

---

## Repository / Submission Notes

- All source code, resources, and the pre-built `PillReminder.db` asset are committed
- `local.properties` (SDK path) is excluded via `.gitignore` — set `sdk.dir` to your local Android SDK path before building
- No API keys or secrets are present in the source tree
- The `app/build/` directory is excluded; the APK must be built locally
