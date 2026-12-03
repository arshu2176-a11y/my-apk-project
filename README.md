# Dragon FX Overlay — upgraded visual-only build

This is a standalone Android overlay project. It adds the requested theme picker to the Dragon floating-logo overlay.

## Effects
- Lightning
- Comet
- Orbit
- Aurora
- Helix
- Pulse (default)
- Rainbow
- Normal (static)

Tap the floating Dragon logo to open/close the FX panel. Select an effect, hide/show the border, or close the panel. Drag the Dragon logo to reposition it. The full-screen visual layer remains non-touchable so it does not intercept game taps.

## Build
Open this folder in Android Studio, allow Gradle sync, then build `app > assembleDebug` or `assembleRelease`.
Requires Android SDK platform 34 and Android Gradle Plugin 8.2.2.

This project is visual-only. It does not automate gameplay, aim, modify game memory, or patch the uploaded game APK.
