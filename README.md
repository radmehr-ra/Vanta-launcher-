# Vanta Launcher

Vanta is a native Android launcher project built with Kotlin and Jetpack Compose. This delivery consolidates the Stage 1 foundation and the first integrated implementation pass for the three-stage plan.

## Included in this source snapshot

### Launcher foundation
- Android HOME / DEFAULT intent filter.
- Installed application discovery through `LauncherApps`.
- Launching apps through `LauncherApps.startMainActivity`.
- Badged app icons and best-effort profile enumeration.
- DataStore-backed settings with atomic read-modify-write updates.

### Home, navigation and discovery
- Horizontal multi-page home surface (up to 12 pages).
- Configurable home grid rows and columns.
- Configurable icon and label sizes.
- Dock visibility and dock capacity settings.
- Long-press app menu to pin/unpin apps from the dock, hide apps, or open app info.
- Full-screen app drawer with grid/list presentation and live name filtering.
- Dedicated live app search overlay.

### Appearance and personalization
- Dark AMOLED-oriented visual foundation.
- Teal, violet, amber, rose, blue and neutral accent presets.
- Persistent home, dock, drawer and animation-scale settings.
- Reset settings action.

## Important implementation boundaries

This is a functional development baseline, not a fully finished commercial launcher. The following items remain for subsequent implementation and device testing:
- User-positioned icon layouts, full drag-and-drop and actual folder containers.
- Real Android AppWidgetHost picker, binding, resizing and widget persistence.
- Third-party icon-pack discovery and per-app icon editor.
- Full font manager, wallpaper picker/blur engine and per-component color editor.
- Full animation catalog and gesture-to-action mapper.
- Backup/restore file workflow and named launcher profiles.
- Automated UI tests, Android-version matrix tests and performance profiling.

No button or setting is presented for those unfinished capabilities. Android restrictions (for example lock-screen control and notification shade expansion) require explicit platform support and cannot be promised as ordinary launcher actions.

## Build

1. Open this folder in Android Studio (Giraffe or newer; current stable recommended).
2. Install Android SDK Platform 35 and Android Build Tools 35.x.
3. Allow Gradle sync to download the declared dependencies.
4. Run the `app` configuration on an Android 10+ device or emulator.
5. Press Home and select Vanta as the default Home app.

This environment did not contain an Android SDK, Gradle installation, or network access. Therefore this archive has **not** been compiled, installed, or device-tested here. Do not treat it as a verified APK.

## Project identity
- Namespace / application ID: `app.vanta.launcher`
- Minimum SDK: 29 (Android 10)
- Compile / target SDK: 35
- Kotlin + Jetpack Compose
