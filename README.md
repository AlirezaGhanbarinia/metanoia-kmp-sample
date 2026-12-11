# Metanoia KMP Sample

A Kotlin Multiplatform portfolio sample for Android and iOS. It demonstrates shared Compose UI, feature
modules, MVI, Koin, and lifecycle-aware handling of platform effects.

## Demo

Greeting toggles a platform greeting and exercises two kinds of app feedback:

- **Notifications.** Request permission and post a local test notification. Android uses its notification manager,
  and iOS uses UserNotifications with foreground presentation.
- **Snackbars.** One action sends a Compose string resource. Another sends a formatted string containing the click
  count. Both use the same snackbar host at the app root.

The portfolio snapshot opens Greeting. In a checkout where `App()` opens Home, call `GreetingApp()` from
`App()` to try the demo. Home is a minimal example of a second feature module.

## Modules

| Module | Responsibility |
| --- | --- |
| [`androidApp`](androidApp) | Android application and activity, Koin startup, notification permission and delivery |
| [`iosApp`](iosApp) | SwiftUI application entry point, shared framework integration, foreground notification delegate |
| [`:shared`](shared) | App root, snackbar host, Koin module assembly, and the Kotlin iOS view controller |
| [`:shared:feature:greeting`](shared/feature/greeting) | Greeting UI, ViewModel, MVI contract, and Compose resources |
| [`:shared:feature:home`](shared/feature/home) | Minimal Home entry point |
| [`:shared:presentation`](shared/presentation) | Reusable MVI base and snackbar message model |
| [`:shared:domain`](shared/domain) | Repository contract and greeting use case |
| [`:shared:data`](shared/data) | Implementation of the platform repository |

## Data and event flow

```text
UI action → sendAction → ViewModel → use case → repository contract
                             │
                             ├─ StateFlow → lifecycle-aware Compose rendering
                             └─ sideEffects → platform collector → system API or App snackbar
```

Koin binds the repository implementation, use case, and ViewModel at startup. The Greeting composable
receives state and dispatches actions. Each platform has one lifecycle-aware collector for Greeting
effects. The platform returns the notification permission result as an action, and the ViewModel
updates the shared UI state. The Compose snackbar host stays at the `App` level.

## Run locally

Dependencies and SDK versions are pinned in the [version catalog](gradle/libs.versions.toml).
The Gradle daemon uses JDK 21. Use the checked-in wrapper and an Android SDK matching the
catalog's compile SDK, including its minor API level. The wrapper and repository mirrors are
configured in [Gradle wrapper properties](gradle/wrapper/gradle-wrapper.properties) and
[settings.gradle.kts](settings.gradle.kts).

- **Android** — Open the repository in Android Studio, let it configure the local SDK path, and run
  `androidApp` on an emulator or device. You can also assemble it with `./gradlew :androidApp:assembleDebug`.
- **iOS** — On macOS, open [iosApp.xcodeproj](iosApp/iosApp.xcodeproj) in Xcode and run the `iosApp` target
  on an Apple Silicon simulator running iOS 18.2 or newer. The Xcode build phase integrates the shared
  Kotlin framework. For a physical device, choose your own Apple development team and bundle identifier.

In Greeting, try both snackbar buttons and then grant notification permission before sending a
local notification. On Android 13 and later, use a fresh install to see the permission prompt.
