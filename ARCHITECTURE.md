# LazyScroll — Architecture Documentation

## 1. High-Level Architecture

LazyScroll follows **MVVM with clean separation of concerns** and a lightweight manual `AppContainer` inside `LazyScrollApplication` (avoiding Hilt/Dagger complexity while keeping dependencies explicit and easy for beginners to follow).

```mermaid
flowchart TD
    UI["Jetpack Compose UI (12 Screens)"]
    VM["LazyScrollViewModel (StateFlow)"]
    BUS["ServiceStateBus (In-Memory Snapshot)"]
    DS["SettingsDataStore (Preferences DataStore)"]
    ROOM["LazyScrollDatabase (Room Analytics)"]
    SCAN["InstalledAppsScanner (PackageManager)"]
    ACC["ScrollAccessibilityService"]
    TILE["LazyScrollTileService"]
    ENG["Engine Layer: ButtonEventProcessor, GestureEngine, ForegroundAppDetector, VolumeController"]
    TMR["TimerManager (Coroutines)"]

    UI --> VM
    VM --> UI
    VM --> DS
    VM --> ROOM
    VM --> SCAN
    VM --> TMR
    VM --> BUS
    DS -->|"sync snapshot (zero disk IO in onKeyEvent)"| BUS
    BUS --> ACC
    BUS --> TILE
    ACC --> ENG
    ACC -->|"aggregated swipe counts only"| ROOM
    TMR -->|"auto-pause on expiry"| DS
```

## 2. Package Responsibilities

| Package | Responsibility |
|---|---|
| `core/constants` | Timing defaults, safe bounds, and curated short-video app profiles |
| `core/model` | Pure Kotlin immutable models (`LazyScrollSettings`, `AppRule`, `ButtonAction`, `ServiceStatus`, etc.) |
| `core/utils` | Real Android Accessibility status checks, conflict detection, phone-call & lock guards, formatting |
| `data/preferences` | Preferences DataStore with `org.json` encoding for per-app rules and external remote keys |
| `data/database` | Room DB storing **only** aggregated daily swipe counts per package |
| `data/apps` | Queries launchable apps via `<queries>` without `QUERY_ALL_PACKAGES` |
| `data/repository` | `AnalyticsRepository` producing `Flow<AnalyticsSummary>` |
| `engine/` | Pure-Kotlin `ButtonEventProcessor`, `GestureMath`, `ForegroundAppDetector` + Android `GestureEngine`, `VolumeController`, `TimerManager` |
| `service/` | `ScrollAccessibilityService`, `LazyScrollTileService`, and `ServiceStateBus` |
| `optional/bluetooth` | Key-code formatting & button-learning UI for HID remotes (no Bluetooth permission needed) |
| `optional/headgesture` | Isolated CameraX + ML Kit Face Detection in-app demo & calibration screen |
| `viewmodel/` | `LazyScrollViewModel` exposing immutable `StateFlow` streams to Compose |
| `ui/` | Material 3 theme, reusable components, Navigation Compose graph, and all 12 screens |

## 3. Button Event Processing Flow

```mermaid
sequenceDiagram
    participant HW as Volume Button (KeyEvent)
    participant SVC as ScrollAccessibilityService
    participant DET as ForegroundAppDetector
    participant PROC as ButtonEventProcessor
    participant GEST as GestureEngine
    participant AUD as VolumeController

    HW->>SVC: onKeyEvent(ACTION_DOWN)
    SVC->>SVC: Guard: in phone call? screen locked?
    SVC->>DET: evaluate(settingsSnapshot, selfPkg, inPlayground)
    alt Unsupported app or disabled
        DET-->>SVC: shouldRemap = false
        SVC-->>HW: return false (normal Android volume)
    else Active app or Test Playground
        DET-->>SVC: shouldRemap = true + activeRule
        SVC->>PROC: onKeyEvent(DOWN)
        PROC-->>SVC: consume = true
        Note over PROC: Schedules long-press timer (default 500ms)
        alt Held past threshold
            PROC->>SVC: onPressDetected(LONG)
            SVC->>AUD: adjustStreamVolume(STREAM_MUSIC)
        else Released before threshold
            HW->>SVC: onKeyEvent(ACTION_UP)
            SVC->>PROC: onKeyEvent(UP)
            PROC->>SVC: onPressDetected(SINGLE or DOUBLE)
            SVC->>GEST: performVerticalSwipe(...)
            GEST-->>SVC: onCompleted / onCancelled
        end
    end
```

## 4. State Machine Guarantees (`ButtonEventProcessor`)

1. **Zero latency by default:** When `doublePressEnabled == false`, `SINGLE` fires immediately on `ACTION_UP`.
2. **Hold never leaks a swipe:** Once `longPressFired` becomes `true`, the trailing `ACTION_UP` is consumed without dispatching a swipe.
3. **Key repeat suppression:** Hardware events with `repeatCount > 0` are ignored while preserving consumption consistency.
4. **Simultaneous presses:** Pressing both Volume Up and Volume Down calls `reset()` and returns `false` so Android screenshot/accessibility combos keep working.
5. **App switch safety:** Whenever `onAccessibilityEvent` reports a new foreground package, `buttonProcessor.reset()` cancels all pending timers immediately.

## 5. Performance & Zero-IO Hot Path

Android expects `AccessibilityService.onKeyEvent()` to return within milliseconds. LazyScroll collects `SettingsDataStore.settingsFlow` asynchronously in `AppContainer` and caches the immutable `LazyScrollSettings` object in `ServiceStateBus.settingsSnapshot` (`@Volatile`). As a result:

- `onKeyEvent()` performs **zero disk reads** and **zero database queries**.
- Gesture dispatch runs via Android's async `dispatchGesture()` callback handler.
- Analytics writes execute on `Dispatchers.IO` *after* a gesture completes.

## 6. Gesture Coordinate Calculation

`GestureMath.calculateVerticalSwipe()` computes pixel coordinates from `UsableScreenBounds` (on Android 11+/API 30+, using `WindowMetrics.windowInsets` ignoring visibility for system bars & display cutouts):

- Default upward swipe (next video): `X = 50%`, `Y = 75% → 25%`, `duration = 220 ms`
- Default downward swipe (previous video): `X = 50%`, `Y = 25% → 75%`, `duration = 220 ms`
- Safe vertical margins clamped to `[12%, 88%]` to avoid status bars and bottom gesture navigation bars.

## 7. Privacy & Security Boundaries

- **No `INTERNET` permission** in `AndroidManifest.xml`.
- **`canRetrieveWindowContent="false"`** in `accessibility_service_config.xml`.
- **No `isAccessibilityTool="true"`** declaration (honest utility classification).
- **In-memory diagnostics only** inside Test Playground.
- **Head Gesture frames** are closed immediately in `ImageAnalysis.Analyzer` and never saved.
