# VOIDEN

VOIDEN is a minimal Android launcher built with Kotlin and Jetpack Compose. It replaces the default home screen with a text-first app list, supports favorites, lets users choose which apps stay visible, and adds a mindful pause flow before opening selected apps.

## What It Does

- Runs as a launcher via the `HOME` intent category
- Shows installed launchable apps in a simple list
- Supports search
- Supports favorites
- Lets users choose which apps are visible from Settings
- Adds a "Mindful" mode for selected apps
- Shows a pause screen before opening mindful apps
- Optionally shows usage stats on the pause screen when Usage Access is granted

## Mindful Pause Flow

Apps marked as mindful do not open immediately.

Instead, VOIDEN opens a pause screen that shows:

- Daily open count
- Time used today
- Last opened time
- `Not now` and `Open` actions

If Android Usage Access is not granted:

- The pause screen still appears
- Daily open count is shown
- Time used and last opened fall back to `—`
- A text link to open Usage Access settings is shown

VOIDEN only prompts for Usage Access when a user marks an app as mindful and the permission has not been granted yet. The prompt is presented as a bottom sheet, not a blocking dialog.

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- AndroidX DataStore
- Android ViewModel + StateFlow
- Gradle Kotlin DSL

## Requirements

- Android Studio with Android SDK support
- JDK 11
- Android `minSdk 28`
- Android `targetSdk 36`

## Project Structure

```text
app/src/main/java/com/example/voiden/
  data/
    model/
    repository/
  receiver/
  ui/
    components/
    screens/
    theme/
  MainActivity.kt
  PauseScreenActivity.kt
```

Key areas:

- `MainActivity` wires the launcher root into the app theme
- `LauncherRoot` coordinates launcher navigation, permission refresh, and screen selection
- `PauseScreenActivity` handles the mindful pause experience
- `LauncherViewModel` coordinates app state, favorites, visible apps, and mindful state
- `PreferencesRepository` stores app preferences and daily counters in DataStore
- `UsageStatsHelper` reads usage stats when permission is available
- `AppRepository` loads installed launchable apps and opens apps or the pause screen

## Build And Run

### Android Studio

1. Open this folder in Android Studio.
2. Let Gradle sync complete.
3. Run the `app` configuration on an Android device or emulator.

### Command Line

```powershell
./gradlew assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/
```

## Set As Default Launcher

On first launch, VOIDEN shows onboarding with a shortcut to Android Home settings. To use it as the active launcher:

1. Open VOIDEN
2. Tap `Set as Default Launcher`
3. Choose VOIDEN in Android's home app settings

## Settings And Behavior

From Settings, users can:

- Manage which installed apps are visible in the launcher
- Check Usage Access status
- Open Android Usage Access settings directly

Long-pressing an app in the launcher opens an action sheet for:

- Add/remove favorite
- Add/remove mindful mode
- Remove from visible apps

## Data Storage

VOIDEN stores local preferences with DataStore, including:

- Favorite apps
- Visible apps
- Onboarding completion
- Mindful apps
- Daily open counts
- Last open timestamps
- Usage Access state
- Whether the permission prompt has already been shown

## Permission Notes

VOIDEN declares `PACKAGE_USAGE_STATS` to support:

- Time used today
- Last opened time

This is a special Android permission controlled through system settings. If the user revokes it later, VOIDEN detects that and can show the permission prompt again when mindful mode is enabled.

## Current Status

The repository includes the core launcher flow and the mindful pause feature described in [`plan.md`](plan.md).

## Tests

The project includes the default unit test and instrumented test scaffolding:

- `app/src/test/...`
- `app/src/androidTest/...`

No expanded feature-specific test suite is present yet.
