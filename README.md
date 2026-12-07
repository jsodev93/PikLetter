# 🎮 PIK LETTER

### Think fast. Win first.

A real-time multiplayer word challenge built with **Kotlin Multiplatform** and **Compose Multiplatform**.

🌐 **[▶ Play the Web Version](https://codelab.pe/pixel-rush/)** · 🎬 **[Watch the Demo](https://codelab.pe/pikletter.mp4)**

---

## 🚀 Overview

**PIK LETTER** is a real-time multiplayer word challenge. Players enter a matchmaking queue, receive the same timed word-scramble challenge, arrange the available letters, submit an answer, and compete for points across several rounds. Match standings and a global leaderboard make each result visible.

The project is built with Kotlin Multiplatform (KMP) and Compose Multiplatform. Most application behavior is implemented in the shared `:shared` module: Compose UI, presentation state, game/domain models, repository contracts, Socket.IO event parsing, and the Engine.IO polling transport.

The public web deployment keeps the existing `/pixel-rush/` URL path; the product and repository name is **PIK LETTER**.

## ✨ Gameplay Features

- ⚡ Real-time matchmaking with a shared queue.
- 🔤 Timed word-scramble rounds.
- 🎯 Server-authoritative answer validation and scoring.
- 📊 Live player progress and match standings.
- 🏆 Global leaderboard with refresh.
- 🎉 Animated letter selection, removal, and correct-answer celebration.
- 🌓 Light and dark themes.
- 🔊 Sound effects enabled by default.
- 🎵 Background music with an in-game control; five original, locally synthesized melody variations are included, with one selected in source code.
- 📲 Share and invite actions for WhatsApp, Facebook, Telegram, and copying the game URL.
- 💡 Help dialog with gameplay instructions.
- 🌐 Remote question bank maintained by the game server, allowing content updates without rebuilding the clients.

---

## 🖼️ Screenshots

PIK LETTER runs on Android, Desktop, and Web, sharing the same Kotlin Multiplatform codebase.

### 🤖 Android

| Splash Screen | Home Screen |
|:---:|:---:|
| ![Android Splash Screen](screenshots/android/SplashScreen.png) | ![Android Home Screen](screenshots/android/HomeScreen.png) |

### 🖥️ Desktop

| Splash Screen | Home Screen |
|:---:|:---:|
| ![Desktop Splash Screen](screenshots/desktop/SplashScreen.png) | ![Desktop Home Screen](screenshots/desktop/HomeScreen.png) |

### 🌍 Web

| Splash Screen | Home Screen |
|:---:|:---:|
| ![Web Splash Screen](screenshots/web/SplashScreen.png) | ![Web Home Screen](screenshots/web/HomeScreen.png) |

**Try it live:** [Play PIK LETTER](https://codelab.pe/pixel-rush/)

---

## 🎬 Demo Video

**PIK LETTER — Full Gameplay Demonstration**

<video width="100%" controls preload="metadata">
  <source src="https://codelab.pe/pikletter.mp4" type="video/mp4">
  Your browser does not support HTML video.
</video>

[▶ Open the video directly](https://codelab.pe/pikletter.mp4)

---

## 📱 Platforms and Project Modules

| Platform | Gradle module | Implementation | Build environment |
|:---|:---|:---|:---|
| 🤖 Android | `:androidApp` + `:shared` | Android application with shared Compose UI and logic | Windows, macOS, or Linux with Android SDK |
| 🖥️ Desktop | `:desktopApp` + `:shared` | JVM desktop application | Windows, macOS, or Linux; native installers are produced on their target OS |
| 🌍 Web (Kotlin/JS) | `:webApp` + `:shared` | Browser application | Windows, macOS, or Linux |
| 🌐 Web (Kotlin/Wasm) | `:webApp` + `:shared` | WebAssembly browser application | Windows, macOS, or Linux with a supported browser |
| 🍎 iOS | `:iosApp` + `:shared` | SwiftUI host embedding the shared Compose Multiplatform view | macOS with Xcode |

**iOS status:** The iOS framework targets (`iosArm64` and `iosSimulatorArm64`) are configured in Gradle. A successful iOS release still needs to be built and tested on macOS with Xcode. The presence of an iOS target does not mean that an iOS release has been verified.

---

## 🧰 Technology Stack

Versions are centrally declared in `gradle/libs.versions.toml`.

| Area | Technology | Version in this repository |
|:---|:---|:---|
| Language | Kotlin | `2.4.21` |
| Multiplatform plugin | Kotlin Multiplatform | `2.4.21` |
| UI | Compose Multiplatform | `1.13.0` |
| UI components | Material 3 | `1.13.0` |
| Android build | Android Gradle Plugin | `9.3.1` |
| Build system | Gradle Wrapper | `9.9.3` |
| HTTP client | Ktor Client | `3.6.2` |
| Asynchronous work | Kotlin Coroutines, StateFlow, SharedFlow | `1.11.0` |
| JSON | kotlinx.serialization | `1.10.0` |
| Desktop audio | Java Sound | JDK |
| Android audio | Android AudioTrack | Android SDK |
| iOS audio | AVAudioPlayer | Apple SDK |
| Browser audio | HTML Audio API | Browser |

---

## 🏗️ Architecture

The shared module uses a pragmatic layered structure. The application is small enough that it does not require a separate dependency-injection or navigation framework. `App.kt` acts as the composition root and creates the controller and shared UI.

### 🗂️ Shared Source Layout

```text
PikLetter/
├── androidApp/                  # Android application entry point and resources
├── desktopApp/                  # JVM entry point and native distribution config
├── iosApp/                      # Xcode project and SwiftUI host
├── webApp/                      # Kotlin/JS and Kotlin/Wasm browser entry points
├── shared/
│   └── src/
│       ├── commonMain/
│       │   ├── composeResources/ # Shared images and Compose resources
│       │   └── kotlin/pe/codelab/pikletter/
│       │       ├── App.kt
│       │       ├── core/         # Shared endpoint and protocol configuration
│       │       ├── data/         # Polling transport, parser, repository implementation
│       │       ├── domain/       # Game models, server events, repository contract
│       │       ├── platform/     # Audio abstraction and shared PCM/WAV generation
│       │       └── presentation/ # Controller, screens, theme, splash screen
│       ├── androidMain/          # Android audio implementation
│       ├── iosMain/              # iOS audio and UIViewController bridge
│       ├── jvmMain/              # Desktop audio implementation
│       ├── jsMain/               # Kotlin/JS browser audio implementation
│       └── wasmJsMain/           # Kotlin/Wasm browser audio implementation
├── gradle/                      # Wrapper, version catalog, JVM toolchain criteria
├── README.md
└── LICENSE                      # MIT License
```

### 🧩 Layer Responsibilities

- **Presentation:** Compose screens display `GameUiState` and forward user actions to `GameController`.
- **Controller:** `GameController` owns UI state, queue and round countdowns, and translates typed server events into state updates. It exposes state through `StateFlow`.
- **Domain:** `GameModels.kt`, `ServerEvent.kt`, and `GameRepository.kt` define the game data and repository boundary without depending on the networking implementation.
- **Data:** `GameRepositoryImpl` implements the repository contract. `EngineIoPollingClient` handles Engine.IO v4 HTTP polling and `SocketEventParser` converts Socket.IO packets into typed events.
- **Core:** `AppConfig` centralizes the server endpoint and client-side transport/game defaults.
- **Platform:** `PlatformAudioPlayer` is declared with Kotlin `expect/actual`. Audio synthesis and WAV encoding are shared; playback uses the platform's native or browser API.

---

## 🌐 Multiplayer Backend

### 🔌 Connection and Transport

The client connects to the deployed Socket.IO endpoint:

```text
https://codelab.pe/realtime-counter/socket.io/
```

The client uses Engine.IO v4 HTTP long-polling with `EIO=4&transport=polling`. It does not depend on a WebSocket upgrade. This transport choice matches the currently deployed hosting route and is intentionally retained for compatibility with the backend.

### 📤 Client-to-Server Events

| Event | Payload |
|:---|:---|
| `JOIN_QUEUE` | `{ "nickname": "..." }` |
| `LEAVE_QUEUE` | No payload |
| `SUBMIT_ANSWER` | `{ "answer": "..." }` |
| `GET_LEADERBOARD` | No payload |

### 📥 Server-to-Client Events

`GAME_CONNECTED`, `QUEUE_JOINED`, `QUEUE_STATUS`, `QUEUE_LEFT`, `MATCH_FOUND`, `ROUND_STARTED`, `ANSWER_RESULT`, `PLAYER_PROGRESS`, `ROUND_FINISHED`, `MATCH_FINISHED`, `LEADERBOARD_UPDATED`, and `GAME_ERROR`.

The backend is authoritative for matchmaking, challenge selection, answer validation, scoring, round transitions, and leaderboard data. The client countdown is a visual aid and is not used as the source of truth for accepting answers.

### ⚙️ Default Game Configuration

The client-side defaults are defined in:

`shared/src/commonMain/kotlin/pe/codelab/pikletter/core/AppConfig.kt`

| Setting | Default |
|:---|:---:|
| Minimum players to start a match | 2 |
| Maximum players in a match | 8 |
| Rounds | 5 |
| Queue countdown | 8 seconds |
| Round duration fallback | 15 seconds |
| Reconnect delay | 3 seconds |

The server may provide round-specific values in its `ROUND_STARTED` event. If the backend configuration changes, keep the client defaults and event payload contract aligned where necessary.

### 📚 Remote Question Bank

The question bank is managed by the deployed game server and loaded remotely. Updating its content does not require rebuilding the Android, Desktop, or Web client. The server's JSON URL and schema are backend deployment details; keep them consistent with the event payload expected by `SocketEventParser`.

---

## 🎵 Audio System

The common Kotlin code generates PCM samples and wraps them in a WAV byte array. The shared audio abstraction delegates playback to platform-specific implementations:

| Platform | Audio implementation |
|:---|:---|
| Android | `AudioTrack` |
| Desktop | Java Sound `Clip` |
| Kotlin/JS and Kotlin/Wasm | Browser Audio element |
| iOS | `AVAudioPlayer` |

Sound effects are enabled by default. Background music is started by the shared app launch effect and can be toggled in the game header. The current source contains five original Christmas-themed melody variations; the active variation is selected in `PixelRushAudio.kt`.

Browser autoplay policies may prevent audible playback before a user gesture. The web audio adapters include a muted fallback and enable sound after the first pointer or keyboard interaction.

---

## 📋 Requirements

- JDK 21 (the Gradle daemon JVM criteria in this repository specify Java 21).
- Git.
- Android Studio and Android SDK Platform 37 for Android builds.
- A modern Chromium, Firefox, or Safari-based browser for Web targets.
- macOS and Xcode for iOS builds and Apple signing.
- Internet access for Gradle dependency resolution and for connecting to the live game server.

---

## 🚀 Getting Started

Clone the public repository:

```bash
git clone https://github.com/jsodev93/PikLetter.git
cd PikLetter
```

Open the root folder in Android Studio and allow Gradle to sync. Do not commit `local.properties`; Android Studio creates it for the local Android SDK path.

### 🤖 Run on Android

**Windows:**

```powershell
.\gradlew.bat :androidApp:assembleDebug
.\gradlew.bat :androidApp:installDebug
```

**macOS/Linux:**

```bash
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:installDebug
```

The debug APK is generated under `androidApp/build/outputs/apk/debug/`. For a release artifact, run `:androidApp:assembleRelease` or `:androidApp:bundleRelease`. A signed Play Store release requires a locally configured signing key; do not commit keystores or signing passwords to GitHub.

### 🖥️ Run on Desktop

**macOS/Linux:**

```bash
./gradlew :desktopApp:run
```

**Windows PowerShell:**

```powershell
.\gradlew.bat :desktopApp:run
```

### 🌍 Run in a Browser

**Kotlin/JS development server:**

```powershell
# Windows PowerShell
.\gradlew.bat :webApp:jsBrowserDevelopmentRun
```

```bash
# macOS / Linux
./gradlew :webApp:jsBrowserDevelopmentRun
```

**Kotlin/Wasm development server:**

```powershell
# Windows PowerShell
.\gradlew.bat :webApp:wasmJsBrowserDevelopmentRun
```

```bash
# macOS / Linux
./gradlew :webApp:wasmJsBrowserDevelopmentRun
```

The browser opens the local development build. The Web client requires internet access to connect to the production multiplayer backend.

### 📦 Build Production Web Distributions

**Kotlin/JS:**

```powershell
.\gradlew.bat :webApp:jsBrowserDistribution
```

**Kotlin/Wasm:**

```powershell
.\gradlew.bat :webApp:wasmJsBrowserDistribution
```

On macOS or Linux, use the equivalent `./gradlew` command instead of `gradlew.bat`.

Expected production output directories:

```text
webApp/build/dist/js/productionExecutable/
webApp/build/dist/wasmJs/productionExecutable/
```

Upload the contents of the selected production distribution directory to the web hosting document root for the application. Preserve the generated JavaScript, WebAssembly, HTML, CSS, and resource files and their relative paths.

**Live deployment:** [https://codelab.pe/pixel-rush/](https://codelab.pe/pixel-rush/)

### 🧳 Package Desktop Installers

The Desktop module is configured for Windows (Exe, Msi), macOS (Dmg), and Linux (Deb). Run the packaging task on the operating system for which the installer is intended; native packaging is not a universal cross-compilation process.

**Windows PowerShell:**

```powershell
.\gradlew.bat :desktopApp:packageExe
.\gradlew.bat :desktopApp:packageMsi
```

**macOS:**

```bash
./gradlew :desktopApp:packageDmg
```

**Linux:**

```bash
./gradlew :desktopApp:packageDeb
```

The native distribution outputs are placed under `desktopApp/build/compose/binaries/`. The Windows installer uses the icon at `desktopApp/src/main/resources/icon.ico`.

### 🍎 Build and Run on iOS

iOS development requires macOS with Xcode installed and configured.

1. Open `iosApp/iosApp.xcodeproj` in Xcode.
2. Select the `iosApp` scheme.
3. Choose an iOS Simulator or a connected iPhone.
4. Build and run from Xcode. The Xcode build phase invokes `:shared:embedAndSignAppleFrameworkForXcode` to build and embed the shared framework.
5. Configure Apple signing and provisioning in Xcode when deploying to a physical device or distributing the app.

The iOS targets are configured in `shared/build.gradle.kts`; iOS builds cannot be produced or verified on Windows or Linux.

---

## 🧪 Tests

The repository keeps focused common tests for the selected-letter model and Socket.IO event parsing in `shared/src/commonTest`.

**Run the JVM test target:**

```powershell
.\gradlew.bat :shared:jvmTest
```

The multiplatform build also exposes browser test tasks for the configured JS and Wasm targets:

```powershell
.\gradlew.bat :shared:jsBrowserTest
.\gradlew.bat :shared:wasmJsBrowserTest
```

On macOS or Linux, use `./gradlew` instead. Browser tests require a supported browser environment. iOS tests require macOS and Xcode. Use `:shared:tasks --all` if your local Kotlin Gradle plugin reports a different task name.

The project intentionally does not retain generated template tests that only assert arithmetic such as `1 + 2 = 3`.

---

## 🕹️ Manual Multiplayer Verification

To verify the complete game flow, use two or more independent clients (for example, Android and Desktop):

1. Confirm that both clients connect to the server.
2. Enter different nicknames and join the matchmaking queue.
3. Confirm that the clients are matched into the same game.
4. Verify that each client receives the same round challenge and scrambled letters.
5. Submit an incorrect answer and confirm that it does not award points.
6. Submit a correct answer and verify the server-reported points and live standings.
7. Complete the match and verify the final standings and global leaderboard.
8. Open the leaderboard, refresh it, and return to the home screen.
9. Switch between light and dark themes.
10. Select and remove letters repeatedly; verify the letter animations and sound effects.
11. Toggle background music and confirm that playback stops and resumes.
12. Repeat the flow in the browser. Enable audio through a user interaction if the browser blocks autoplay.
13. Temporarily make the backend unavailable, restore it, and verify the client's disconnected/reconnecting state.

---

## 🔧 Configuration and Operational Notes

The shared endpoint and client defaults are centralized in:

```text
shared/src/commonMain/kotlin/pe/codelab/pikletter/core/AppConfig.kt
```

Do not change Socket.IO event names, payload keys, or the Engine.IO path unless the backend is updated in the same release. Client applications and browser bundles can be inspected by users, so never embed private credentials, signing secrets, or server administration tokens in the shared source code.

---

## ⚠️ Known Limitations

- The client currently uses Engine.IO HTTP long-polling rather than a WebSocket transport.
- Reconnection is attempted, but a previously active match is not restored automatically after a new Engine.IO session. Session recovery would require explicit backend support.
- Leaderboard persistence depends on the backend. If the server stores scores only in memory, a backend process restart can reset them.
- The iOS target is configured, but a release build and runtime test must be completed on macOS/Xcode before claiming iOS as a verified platform.
- Browser autoplay policies can delay audible music until the user interacts with the page.

---

## 📄 License

PIK LETTER is distributed under the [MIT License](LICENSE).

---

<p align="center">

**Built with Kotlin Multiplatform 💜**

</p>

