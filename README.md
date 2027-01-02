# N2K02 Theme

Shared Jetpack Compose Material 3 Expressive design system for N2K02 Android applications.

## Principles
- Follow mRadio's uncluttered visual language, with Material You dynamic colors.
- Keep app-specific screens and permissions in their respective apps.
- Consistent controls: loading actions, settings rows, permission states, update states, status cards.
- Accessible semantics, readable contrast, large font support, no duplicated actions.
- Do not couple UI components to GitHub release APIs, Android services or app package names.

## Modules
- `theme`: reusable Android Compose UI library.

## Integration
Every merge to `main` publishes `dev.n2k02:theme:0.1.<run>` to the private GitHub Packages registry of this repository. Apps pin one exact version:

```kotlin
implementation("dev.n2k02:theme:<version>")
```

Reading the package needs a GitHub token with `read:packages`, in CI and on a developer machine. Keep that token out of the repository.

Each consuming application must use a compatible Android Gradle Plugin, Kotlin/Compose compiler and Material 3 version.

Wrap the app content in `N2K02Theme { }`. It follows the system light/dark setting and uses Material You colors on Android 12 and later, with the Material defaults on older versions. Use `N2K02Spacing` for gaps instead of new constants.

### Touch feedback
`N2K02Theme` gives a light vibration on every tap: buttons, switches, chips, menu items and tappable rows, in dialogs and menus too. It follows the phone's own touch feedback setting and needs no permission. Wrap a control that already vibrates by itself in `N2K02TouchFeedback(enabled = false) { }`.

No app update logic or sensitive signing keys belong in this repository.

## Optional modern dashboard design

The components follow LocalADB's grouped dashboard layout with a neutral charcoal dark palette, while
retaining the existing Compose and Material Expressive APIs:

```kotlin
N2K02Theme {
    N2K02DashboardTheme {
        N2K02DashboardPanel(Modifier.fillMaxWidth()) {
            N2K02DashboardSectionHeader(
                title = "Connection",
                icon = Icons.Filled.Info,
                subtitle = actualConnectionSummary,
                status = actualStatus,
                statusTone = actualTone,
            )
            N2K02DashboardMetricGrid(actualMetrics)
        }
    }
}
```

The host remains responsible for page header, navigation, actual labels,
metrics, status semantics, permissions and all service actions. Components
never infer state, invent performance values or launch operations. The
dashboard wrapper is optional: existing apps' dynamic colors, light/dark
appearance, typography, shapes and haptics are unchanged unless they opt in.
`N2K02DashboardTheme(coolDarkPalette = false)` uses the original palette with
the same dashboard components. Light colors always stay host-owned.

- `N2K02DashboardPanel`, `N2K02DashboardSectionHeader`, and
  `N2K02DashboardStatusChip`: compact rounded outlined cards, icon tiles,
  and explicit semantic tones (GOOD, INFO, WARN, ERROR, NEUTRAL).
- `N2K02DashboardMetric` and `N2K02DashboardMetricGrid`: truthful metrics,
  automatically choosing fewer columns on narrow screens/large fonts.
- `N2K02DashboardAction`, `N2K02DashboardToggle`, and
  `N2K02DashboardSearchField`: native click/toggle/text semantics and at
  least 48dp interactive targets where the host provides room. Pass a
  localized accessibility label for a toggle or clear-search action.

The separate experimental CI builds the library, renders light and dark with
large text, verifies a separate signed R8 consumer of the exact staged package
on a disposable emulator, exercises the actual toggle semantics and captures
visual evidence. It publishes only an immutable version
`0.1.0-exp-<tested-sha>` after all gates. This does not automatically update any
app, and the existing stable publication still requires owner-approved main.


For experimental consumers, pin this module specifically even if another dependency requests a higher stable version:

```kotlin
val themeVersion = "<verified-experimental-version>"
configurations.configureEach {
    resolutionStrategy.force("dev.n2k02:theme:$themeVersion")
}
dependencies {
    implementation("dev.n2k02:theme:$themeVersion") {
        version { strictly(themeVersion) }
    }
}
```

The separate smoke consumer introduces a synthetic transitive request for stable theme 0.1.21, verifies
that the exact experimental module is selected, and compares the resolved AAR SHA256 with the tested staged bytes.
Do not force unrelated modules or use an unverified experimental coordinate.


### Consistent grouped Settings

Keep each app's existing page header and scroll container. Groups do not change navigation, data,
permissions, switch state or update behavior.

```kotlin
N2K02SettingsGroup("General") {
    N2K02SettingsRow("Connection", Icons.Filled.Info,
        subtitle = "Connection preferences", onClick = openConnection)
    N2K02SettingsDivider()
    N2K02SettingsToggleRow("Start automatically", autoStart, onAutoStartChange,
        icon = Icons.Filled.Info, subtitle = "Keep the existing preference")
}
N2K02SettingsGroup("App") {
    N2K02SettingsRow("Updates", Icons.Filled.Info,
        subtitle = "Version and release channels", onClick = openUpdates,
        trailing = { /* existing non-interactive update badge */ })
}
```

Use a divider only between rows in a group. A row can be information-only (no `onClick`),
disabled, or a navigation action. Toggle rows provide a single accessible full-row switch
with no nested click target; custom badges remain non-interactive. Narrow/large-font rows
put trailing controls below readable text. Keep the existing app-owned header and scroll.
The shared dark colors use neutral charcoal: #101010 background, #171717 surface,
#1C1C1C grouped settings, #202020 standard surface and #252525 raised cards.
Ordinary controls, section labels, navigation indicators and elevation tint are grayscale;
small status chips or icons retain restrained semantic color only when meaningful. The
historical coolDarkPalette parameter name is kept for compatibility;
light/dynamic light and system bars continue to belong to the existing app theme and host.
The signed smoke consumer verifies dark/light/large-font settings rendering, navigation
and switch state, in addition to the previous dashboard gates. Actual dark screenshots
also verify exact RGB counts for the background, card, header, navigation and selected
indicator roles, neutral system bars, and limited semantic-color coverage. Light mode
remains host/system controlled.
