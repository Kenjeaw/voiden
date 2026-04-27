# VOIDEN — Mindful Pause (Permission-Aware, Refined UX) Plan

GOAL:
Add a permission-aware Mindful Launch Pause feature with clear, respectful UX.
Permission prompting is proactive, non-intrusive, and correctly re-triggered if revoked.

FEATURE OVERVIEW:
- Users mark apps as “Mindful”.
- Mindful apps trigger a pause screen before launch.
- Usage Access permission is required for usage timestamps.
- Permission guidance is shown at the correct time and place.

---

## PAUSE SCREEN UI (FINAL SPEC)

Instagram

4 opens
27m used
12m ago

[ Not now ]        Open

Below the stats (ONLY if permission missing):

Enable usage access →

PLACEMENT RULE:
- “Enable usage access →” is a small text link
- Placed BELOW the stats, ABOVE the buttons
- Hidden entirely if permission is granted

---

## PERMISSION MODEL

### Required Permission
- PACKAGE_USAGE_STATS
- Needed for:
    - “Xm used”
    - “Xm ago”

### Permission State Tracking (DataStore)
- usage_permission_granted: Boolean (last known)
- usage_permission_prompt_shown: Boolean (ever shown)

### Permission Refresh Rule
- On every `onResume` of:
    - MainActivity
    - Settings screen
- Re-check permission state
- Update `usage_permission_granted`
- If permission was previously granted but is now revoked:
    - Allow re-prompt (reset `usage_permission_prompt_shown = false`)

---

## PROMPT TIMING (IMPORTANT CHANGE)

### WHEN to Prompt
- DO NOT prompt on app open
- Prompt ONLY when user:
    - Toggles an app to “Mindful” for the first time
    - AND Usage Access is not granted

### Prompt UI
- Use a **Bottom Sheet**, not modal dialog
- Appears immediately after toggling Mindful ON

### Bottom Sheet Content
Title:
Usage access

Body:
“Usage access lets VOIDEN show time used and last opened for mindful apps.”

Actions:
- Primary: Enable
    - Opens ACTION_USAGE_ACCESS_SETTINGS
- Secondary: Not now
    - Dismisses sheet

After dismissal:
- Set `usage_permission_prompt_shown = true`
- Do not auto-prompt again unless permission was later revoked

---

## SETTINGS UX

Add a permanent Settings row:

Usage access        Granted / Not granted
Show time used and last opened

[ Open usage access settings ]

RULES:
- Always visible
- Status reflects current permission state
- Button always opens ACTION_USAGE_ACCESS_SETTINGS

---

## PAUSE SCREEN BEHAVIOR

- Always shown for Mindful apps
- If permission granted:
    - Show opens, time used, last opened
- If permission missing:
    - Show opens
    - Replace other fields with “—”
    - Show “Enable usage access →” link

Buttons:
- Open → launches app
- Not now → returns to launcher
- Back button = Not now

---

## DATA STORAGE (DataStore)

- mindful_apps: Set<String>
- daily_open_counts: Map<String, Int>
- last_open_timestamp: Map<String, Long>
- last_reset_date
- usage_permission_granted: Boolean
- usage_permission_prompt_shown: Boolean

---

## DAILY LOGIC

- Increment open count on every app tap
- Reset daily counters when date changes
- UsageStats queried ONLY:
    - When pause screen opens
    - AND permission is granted

---

## NON-GOALS

- No permission prompt on app open
- No repeated nagging
- No forced permission requirement
- No countdowns or blocking
- No history beyond today

---

## DONE WHEN

- Permission prompt appears ONLY on first Mindful toggle
- Prompt is a bottom sheet
- Pause screen clearly shows missing-permission state
- “Enable usage access” link placement matches spec
- Permission revocation is detected and re-prompt is allowed
- Settings always provides a permission shortcut
- No dead ends if permission is denied or revoked

---

## IMPLEMENTATION STATUS

### COMPLETED
- [x] PreferencesRepository - all DataStore fields implemented
    - mindful_apps, daily_open_counts, last_open_timestamps
    - usage_permission_granted, usage_permission_prompt_shown
    - Permission revocation detection and re-prompt reset logic
- [x] UsageStatsHelper - time used and last opened queries
- [x] UsageAccessBottomSheet - bottom sheet UI per spec
- [x] LauncherViewModel - permission state tracking, mindful app management
- [x] addMindfulApp triggers permission prompt check
- [x] dismissPermissionPrompt / onPermissionPromptEnable handlers
- [x] PauseScreenActivity - basic pause screen with stats display
- [x] Daily reset logic for open counts

### TODO
- [x] PauseScreen: Add "Enable usage access ->" link
    - Show ONLY when permission is NOT granted
    - Placement: Below stats, above buttons
    - Opens ACTION_USAGE_ACCESS_SETTINGS on tap
- [x] SettingsScreen: Add Usage Access row
    - Title: "Usage access"
    - Subtitle: "Granted" or "Not granted" (dynamic)
    - Description: "Show time used and last opened"
    - Button: Opens ACTION_USAGE_ACCESS_SETTINGS
- [x] MainActivity: Call refreshPermissionState() in onResume (via lifecycle observer)
- [x] SettingsScreen: Call refreshPermissionState() when visible (handled by MainActivity)

---

## IMPLEMENTATION DETAILS

### 1. PauseScreen - "Enable usage access ->" Link

Location: PauseScreenActivity.kt

Add below the stats section, above the button row:

`kotlin
// After last StatsRow, before buttons
if (timeUsed == null && lastOpened == null) {
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "Enable usage access ->",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clickable {
            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
    )
}
`

### 2. SettingsScreen - Usage Access Row

Add new composable and integrate into SettingsScreen:

`kotlin
@Composable
private fun UsageAccessRow(
    isGranted: Boolean,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Usage access",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (isGranted) "Granted" else "Not granted",
                style = MaterialTheme.typography.bodyMedium,
                color = if (isGranted) 
                    MaterialTheme.colorScheme.primary 
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "Show time used and last opened",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = onOpenSettings) {
            Text("Open usage access settings")
        }
    }
}
`

### 3. Permission Refresh on Resume

MainActivity.kt - add in onResume:
`kotlin
override fun onResume() {
    super.onResume()
    viewModel.refreshPermissionState()
}
`

SettingsScreen - pass usagePermissionGranted state and refreshPermissionState callback from ViewModel.
