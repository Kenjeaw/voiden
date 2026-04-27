# Refactor Audit

Scope: non-functional structure only. Preserve current behavior, UI output, stored data keys, persisted formats, package names, permissions, and public app flow. Implement nothing until an explicit `Execute Phase X` request.

## Audit Table

| Issue | Complexity 1-10 | Risk L/M/H | Suggested Fix |
|---|---:|:---:|---|
| `MainActivity.kt` mixes Activity setup, lifecycle observation, route state, back handling, permission sheet wiring, and screen composition. | 5 | M | Extract `ui/LauncherRoot.kt` and `ui/navigation/Screen.kt`; leave the Activity as `enableEdgeToEdge` plus `setContent` wiring. |
| `LauncherViewModel.kt` is the central coordinator for repository creation, package refresh, permission state, filtering, partitioning, and commands. | 8 | M | Extract pure state mapping, refresh registration, and dependency construction into separate files while keeping `LauncherUiState` fields unchanged. |
| Repositories are constructed directly inside Activities/ViewModel, which couples Android context access to orchestration code. | 6 | M | Add a small factory/dependency holder so callers receive the same concrete repositories through one construction path. |
| `PreferencesRepository.kt` owns unrelated preference groups, mutation helpers, daily counters, permission flags, and codecs. | 7 | M | Split into key catalog, set mutation helpers, stats codec, and focused store classes; keep the existing repository as a delegating facade during migration. |
| String-encoded maps for counts and timestamps duplicate parse/serialize logic and are fragile around compatibility. | 5 | H | Extract codecs with round-trip tests; preserve exact delimiter format and key names until a separate migration is approved. |
| `PauseScreenActivity.kt` combines Activity bootstrapping, repository creation, async loading, formatting, screen state, and composables. | 6 | M | Move composables to `ui/screens/PauseScreen.kt`; move loading into a small state loader or ViewModel with the same inputs and outputs. |
| Leaf composables start Android settings intents directly via `LocalContext`, which mixes UI rendering with platform side effects. | 5 | M | Replace direct launches with callbacks supplied by the root/Activity; keep target intents identical. |
| Screen chrome, row layout, spacings, and section text patterns repeat across `LauncherScreen.kt`, `SettingsScreen.kt`, and `AppPickerScreen.kt`. | 4 | L | Extract shared layout primitives and constants in `ui/components` and `ui/theme/Dimens.kt` without changing values. |
| `AppActionSheet.kt` and `UsageAccessBottomSheet.kt` duplicate modal sheet shell and action-row structure. | 3 | L | Extract a `BottomSheetSurface` and `BottomSheetActionRow` component; preserve existing copy, order, icons, and callbacks. |
| `AppRepository.loadApps()` repeatedly searches the same `ResolveInfo` list after `distinct()`. | 3 | L | Build the package-to-label mapping once, then map to `AppInfo`; keep filtering and result ordering behavior unchanged. |
| `PackageChangeReceiver.kt` owns an unconstrained coroutine scope inside a receiver. | 5 | M | Move receiver work into a small handler and use receiver-safe completion boundaries; keep broadcast action and cleanup behavior unchanged. |
| Test files are default scaffolding and do not protect the planned structural extractions. | 4 | L | Replace scaffolding with unit tests for codecs and pure state mappers only; do not add feature assertions beyond existing behavior. |

## Execution Graph

1. Capture a baseline with the P1 verification command before editing any implementation file.
2. Run P1 formatting/import cleanup before P2 so mechanical diffs do not hide extraction diffs.
3. Extract `ui/navigation/Screen.kt` before moving route state out of `MainActivity.kt`.
4. Extract shared dimensions/constants before unifying screen rows and top bars.
5. Extract and test preference codecs before splitting `PreferencesRepository.kt`.
6. Split `PauseScreenActivity.kt` composables before introducing any pause-state loader or ViewModel.
7. Extract pure `LauncherStateMapper` before changing ViewModel dependency construction.
8. Introduce dependency factory seams before replacing direct repository construction.
9. Move platform intent launches to root callbacks only after the target composables have stable callback signatures.
10. Run P4 type hardening and performance cleanup only after P2/P3 structure is stable.

## 4-Phase Action Plan

### P1 (Warmup): Scriptable/Automated Fixes

- Run Kotlin optimize imports and formatter across `app/src/main/java` and Gradle Kotlin DSL files.
- Remove the empty `MainActivity.onResume()` override.
- Normalize trivial comments and stale generated-test scaffolding where it does not alter test intent.
- Keep dependency aliases and Gradle blocks sorted consistently in `app/build.gradle.kts` and `gradle/libs.versions.toml`.
- Align private naming in `PermissionState` with the public `LauncherUiState` names to reduce mapping ambiguity.

Verification:

```powershell
.\gradlew.bat :app:lintDebug :app:testDebugUnitTest
```

### P2 (Unification): Component/Logic Extraction

- Split `PauseScreenActivity.kt` into:
  - `PauseScreenActivity.kt` for Activity lifecycle and intent parsing only.
  - `ui/screens/PauseScreen.kt` for the composable screen.
  - `ui/components/StatsRow.kt` if the stat row remains reusable after extraction.
- Split `MainActivity.kt` into:
  - `MainActivity.kt` for shell wiring.
  - `ui/LauncherRoot.kt` for state collection, screen switching, bottom sheet wiring, and back handling.
  - `ui/navigation/Screen.kt` for the route enum.
- Extract shared screen chrome from `LauncherScreen.kt`, `SettingsScreen.kt`, and `AppPickerScreen.kt` into `ui/components/AppTopBar.kt` and keep all labels, icons, padding, and callbacks unchanged.
- Extract shared row patterns:
  - `SettingsRow` from `SettingsScreen.kt` to `ui/components/SettingsRow.kt`.
  - `AppPickerRow` from `AppPickerScreen.kt` to `ui/components/AppPickerRow.kt`.
  - `SectionHeader` from `LauncherScreen.kt` to `ui/components/SectionHeader.kt`.
- Extract modal helpers from `AppActionSheet.kt` and `UsageAccessBottomSheet.kt` into `ui/components/BottomSheetSurface.kt` and `ui/components/BottomSheetActionRow.kt`.
- Extract repeated spacing values to `ui/theme/Dimens.kt`; preserve exact numeric values.

Verification:

```powershell
.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest
```

### P3 (Core): Architectural Shifts

Shift 1: Activity-local routing to root coordinator.

1. Move `Screen` from `MainActivity.kt` into `ui/navigation/Screen.kt`.
2. Create `LauncherRoot` and move `currentScreen`, `BackHandler` blocks, permission sheet placement, and screen `when` branching into it.
3. Keep `MainActivity` responsible only for theme setup and root callback wiring; route names and transitions stay identical.

Shift 2: ViewModel state composition to pure mapper.

1. Create `ui/LauncherStateMapper.kt` with a pure function that receives sorted apps, query, favorites, visible apps, and permission state.
2. Replace the inline `combine` body in `LauncherViewModel.kt` with a call to the mapper.
3. Add unit tests for empty state, search filtering, favorite partitioning, and visibility partitioning using current behavior as the contract.

Shift 3: Monolithic preferences to focused stores.

1. Extract `PreferenceKeys` and string-map codecs from `PreferencesRepository.kt` without changing DataStore name, key names, or serialized formats.
2. Create focused stores for app sets, daily stats, and permission flags, all backed by the existing DataStore.
3. Keep `PreferencesRepository` as a facade first; migrate callers only after facade parity is verified.

Shift 4: Platform side effects out of leaf composables.

1. Add callback parameters for opening platform settings from `OnboardingScreen`, `UsageAccessBottomSheet`, and `PauseScreen`.
2. Wire those callbacks from `LauncherRoot`, `MainActivity`, or `PauseScreenActivity` using the same `Intent` actions.
3. Remove `LocalContext.startActivity` from leaf composables after callback wiring is complete.

Verification:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

### P4 (Polish): Type Hardening and Performance

- Add type aliases or inline wrappers for package-name arguments only where they reduce callback ambiguity; do not add persisted fields or change API payloads.
- Replace broad callback lists with stable action holder types where it reduces screen signatures without changing events.
- Optimize `AppRepository.loadApps()` by indexing launchable activity labels once instead of scanning repeatedly.
- Convert pause screen loading output into a single immutable state object after the screen split is complete.
- Narrow broad exception handling around receiver unregistering while preserving cleanup behavior.
- Add focused unit tests for extracted codecs, mappers, and state holders.

Verification:

```powershell
.\gradlew.bat :app:lintDebug :app:assembleDebug :app:testDebugUnitTest
```
