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
