# Smart Gesture Screen Lock

Modular Android app that detects **double tap** anywhere on the screen and locks the device using a clean, event-driven architecture.

## Architecture

- **Clean Architecture** with clear separation: core, system, services, ui, data, manager.
- **MVVM** for UI (MainActivity + MainViewModel).
- **Event-driven** gesture handling via `EventManager` and `EventListener`.
- **Reusable** gesture engine: add new detectors (triple tap, swipe, etc.) without changing the rest of the app.

### Package layout

```
com.smartgesture.control
├── core          # Constants, event bus, gesture detection, permissions, utils
├── system        # System actions (screen lock), device admin
├── services      # GestureService (foreground), OverlayTouchView
├── ui            # MainActivity, ViewModel, layouts
├── data          # Repository, models (settings)
└── manager       # GestureManager, ActionManager
```

## Flow

1. User enables **Device Admin** in the app (required for `lockNow()`).
2. User turns on **Gesture Service** (overlay + foreground service).
3. User grants **Draw over other apps** (and notification permission on Android 13+).
4. Transparent overlay is shown; touches are passed to `GestureManager`.
5. **DoubleTapDetector** validates double tap (within 300 ms, short press, little movement).
6. **EventManager** dispatches `ACTION_SCREEN_LOCK` to listeners.
7. **ActionManager** (if double-tap feature is enabled) calls **ScreenLockAction** → `DevicePolicyManager.lockNow()`.

## Setup

1. Open the project in **Android Studio** (Hedgehog or newer recommended).
2. Sync Gradle and build.
3. On first run, add launcher icons for API &lt; 26 if needed (optional; adaptive icon is used on API 26+).
4. Install on a device or emulator (API 24+).

## Permissions

- **Device Admin** – required to lock the screen.
- **Display over other apps** – so the overlay can receive touches.
- **Foreground service** – used by the gesture service.
- **Post notifications** (Android 13+) – for the foreground service notification.

## Extending

- **New gesture:** implement a detector (e.g. `SwipeDetector`), plug it into `GestureManager`, and dispatch a new `GestureEvent` type.
- **New action:** add a constant, an action class in `system.actions`, and handle it in `ActionManager.onEvent()`.

## License

Use and modify as needed for your project.
