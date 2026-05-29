# ⚡ TaskSync
> A highly modern, responsive Task Management Android application with Kotlin Multiplatform (KMP) shared logic, real-time synchronization simulation, local Room DB persistence, and Material 3 design.

---

## 🏗️ Architectural Overview

TaskSync is built following the **Clean Architecture** patterns utilizing an **MVVM (Model-View-ViewModel)** topology, integrating a robust native SQLite database via Room with common cross-platform schemas:

```
               ┌──────────────────────────────┐
               │         :app Module          │
               │                              │
               │  ┌────────────────────────┐  │
               │  │  Jetpack Compose UI   │  │
               │  └───────────┬────────────┘  │
               │              │               │
               │  ┌───────────▼────────────┐  │
               │  │      TaskViewModel     │  │
               │  └───────────┬────────────┘  │
               │              │               │
               │  ┌───────────▼────────────┐  │
               │  │     TaskRepository     │  │
               │  └─────┬────────────┬─────┘  │
               │        │            │        │
               │  ┌─────▼─────┐┌─────▼─────┐  │
               │  │  Room DB  ││  SyncLog  │  │
               │  └───────────┘└───────────┘  │
               └────────┬────────────┬────────┘
                        │            │
                        │            │
               ┌────────▼────────────▼────────┐
               │       :shared KMP Core       │
               │                              │
               │  ┌────────────────────────┐  │
               │  │      Common Logic      │  │
               │  │   - Platform Interface │  │
               │  │   - SyncStatus Model   │  │
               │  └────────────────────────┘  │
               └──────────────────────────────┘
```

- **`:app` (Android Application)**
  - **Jetpack Compose UI**: Entirely declaration-based layout implementing strict Material Design 3 guidelines, container-based fluid cards, interactive states, and responsive dark colors.
  - **Room local replica DB**: For robust offline data persistence and dynamic task query updates.
  - **Coroutines & Flow**: High-concurrency operations ensuring non-blocking main operations.
- **`:shared` (Kotlin Multiplatform Module)**
  - Shared models (such as `SyncStatus`) containing status presentation formatting.
  - Multiplatform `Platform` expectations compiling to individual system binary modules.
  - Standalone multiplatform unit tests.

---

## ✨ Features Key Capabilities

1. **Robust Task Lifecycle**
   - Perform full local CRUD operations on tasks under multiple priority levels (Low, Medium, High).
   - Dynamic real-time task search queries and quick filter category tabs (All, Work, Personal, Shopping, Others).

2. **Real-time Sync Simulations & Consoles**
   - Automatic and manual synchronization controls over high-performance background connection.
   - Interactive system status icons embedded directly with Material Ripples in the active app bar.
   - Built-in operational notification feed displaying server and client coordination logs.

3. **Polished In-App Floating Banners & Notifications**
   - High-contrast animated notice headers that pop down cleanly to alert users of active team actions.
   - Graceful compatibility handling and POST_NOTIFICATIONS runtime authorization flow on Android 13+.

---

## 📸 Guided Feature Gallery

### 📱 1. Clean Task Dashboard & Control Hub
The primary application interface presents users with daily focusing strategies. It coordinates fluid card lists, priority level labels, task description fields, category filter chip options, and real-time computation of completion metrics via material circular indicators.
<p align="center">
  <img src="app/src/test/screenshots/task_dashboard.png" width="400" alt="Task Dashboard Screen" />
</p>

### ⚙️ 2. Real-Time Sync Console Dashboard
Control database status, WebSocket connectivity states, manual sync tasks, and simulation of mock network push events. It contains active details derived directly from Kotlin Multiplatform (KMP) shared modules.
<p align="center">
  <img src="app/src/test/screenshots/sync_console.png" width="400" alt="Sync Settings Console" />
</p>

### 📁 3. Interactive Auditing Timeline Logs
Track and filter database modifications dynamically using colorful, structured timelines that detail sync transactions, background event types, actor descriptions, and precise entry timestamps.
<p align="center">
  <img src="app/src/test/screenshots/sync_audit_logs.png" width="400" alt="Telemetry Audits Logger Timeline" />
</p>

### 🔔 4. Floating Notification Banner Header
Animated overlay cards pop up gracefully at the top of the viewport when real-time push messages are intercepted, showing real-time feedback of peer actions.
<p align="center">
  <img src="app/src/test/screenshots/notification_banner.png" width="450" alt="Co-Worker Activity Push Notification Alert Banner" />
</p>

---

## 📂 Codebase Directory Layout

```bash
├── app/                        # Android Client Application
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/
│   │   │   │   ├── data/       # Room Database, DAOs, Entity, Repository
│   │   │   │   ├── ui/         # Screens, Custom Styling, Components, ViewModels
│   │   │   │   └── util/       # Help configurations (Notifications, etc)
│   │   │   └── res/            # Target strings, adaptive launcher vector assets
│   │   └── test/               # Local unit, Robolectric, and Roborazzi screenshot tests
│   └── build.gradle.kts
│
├── shared/                     # KMP Core shared project module
│   ├── src/
│   │   ├── commonMain/         # Shared multiplatform core schemas and models
│   │   ├── jvmMain/            # Platform targets (e.g. JVM implementation)
│   │   └── commonTest/         # Shared module unit logic verification tests
│   └── build.gradle.kts
│
├── gradle/                     # Centralized version dependency catalogs
│   └── libs.versions.toml
├── build.gradle.kts            # Project root configuration definition
└── settings.gradle.kts         # Multi-module inclusion definitions
```

---

## 🛠️ Build and Development Procedures

This environment implements an incremental Gradle compilation scheme:

### Compile the Application
Checks syntax errors, missing imports, and performs full multi-module schema builds:
```bash
gradle assembleDebug
```

---

## 🧪 Testing Verification Suits

TaskSync includes a dual-layer strategy covering core logic and UI rendering:

### 1. Common Unit Tests (`:shared`)
Verifies serialization behavior, formatting algorithms, and state conditions inside the common multiplatform module:
```bash
gradle :shared:test
```

### 2. Local JVM Android Tests & Robolectric (`:app`)
Uses Robolectric to run Android framework unit tests directly inside developer workstations without requiring massive device emulators:
```bash
gradle :app:testDebugUnitTest
```

### 3. Visual Regression Screenshot Verification (Roborazzi)
Ensures visual stability and pixel-perfect design alignment. The system captures screenshots of key Compose layouts and compares them against verified master references:
- **Verify Design Integrity**:
  ```bash
  gradle :app:verifyRoborazziDebug
  ```
- **Record/Update Visual References** (to change design styles):
  ```bash
  gradle :app:recordRoborazziDebug
  ```
