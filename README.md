# Pulse

A small Android telemetry display for the Stark VARG MX 1.2.

> Submitted as part of the Stark Future Senior Mobile Engineer technical assessment. The brief asked for a focused two-hour exercise that reads a static JSON snapshot and renders it. The implementation honors that scope. This README applies the design discipline of a real PR review, framed using the mobile system design approach from Manuel Vicente Vivo's *Mobile System Design Interview*.

## TL;DR

- Single-screen Compose app that displays a motorcycle telemetry snapshot.
- Layered architecture (UI / Domain / Data) with a `TelemetryRepository` interface and swappable data sources.
- A `LocalTelemetryDataSource` ships with the build. `RemoteTelemetryDataSource` (Retrofit) and `BleTelemetryDataSource` are designed for, with the first one scaffolded and the second one documented for Sprint 2.
- Unit tests cover the mapper, the repository, and the ViewModel. One Compose UI test covers the happy path.
- Sealed-class enums with an `Unknown(raw)` branch make the parser resilient to firmware changes.
- Built with Kotlin, Jetpack Compose, Hilt, Kotlinx Serialization, Coroutines/Flow, Coil, JUnit 4 + MockK + Turbine.

## 1. Design Scope & Assumptions

The brief leaves architecture, libraries, and UI design entirely open. The first thirty minutes were spent treating this as a real mobile system design problem before writing a single line of code. The output of that exercise is below, framed as the clarifying questions one would have asked the product owner.

### 1.1 What are we building?

A companion Android app for the Stark VARG MX 1.2 that shows a snapshot of motorcycle telemetry. The critical user journey is a rider opening the app before a ride (or during a pit stop) to check battery, temperatures, active ride settings, and any warnings, then deciding whether the bike is ready or needs attention.

Single screen in MVP: telemetry overview. Future screens are explicitly out of scope: settings adjustment, multi-bike picker, ride history, BLE pairing flow, firmware updates.

### 1.2 For whom?

The target persona is a rider on a premium electric motocross bike. The Stark customer base skews technical and exacting. DAU is estimated in the low thousands initially, growing along with Stark's reported 77% YoY trajectory. The architecture is sized for thousands, not millions, but is shaped so that scaling concerns (caching, observability, A/B testing) can be added without rewriting the core.

Usage is glanceable: a few seconds at a time, often with gloves on, sometimes in bright sunlight, frequently with poor or no cell coverage at a track. This dictates high-contrast UI, dark mode support, and an offline-first roadmap (not implemented today, but the data layer is shaped to accept it).

### 1.3 MVP or final product?

This deliverable is the foundation slice of an MVP. The code is production-grade in style but scope-limited in features. The architecture is intentionally shaped to absorb the next several sprints:

- Sprint 2: real BLE GATT connection.
- Sprint 3: settings write path (read-only today).
- Sprint 4: telemetry, crash reporting, feature flags, and A/B testing scaffold.

### 1.4 Target market and usage context

Worldwide. The JSON uses SI units (km, °C, km/h); a unit-system toggle would be needed for US markets and is parked as future work. For warning text, the assumption is that the `code` field is the stable contract and the backend will localize `message` when sent; the app treats the code as the canonical reference and the message as a fallback in English.

### 1.5 System constraints

Android only. Min SDK 26 (Android 8.0): broad device coverage, Compose stable, modern background restrictions already in force. The bike is assumed to expose a Bluetooth 5.0+ peripheral and to be reachable via a Stark cloud backend when paired. Neither is implemented in this assessment.

### 1.6 Out of scope, explicitly

- Settings write path
- Real BLE connection
- Real cloud authentication and pairing
- Push notifications
- Multi-bike support
- Offline cache (Room or equivalent)
- Localized strings (English only)
- A second screen, navigation, or back stack

## 2. API Design Considerations

The brief supplies only a JSON payload. A senior reading the brief should be asking: what does the contract around that payload actually look like? The following is the design that the code is wired against, even though only the local path is implemented.

### 2.1 Communication protocol

| Channel | Pros | Cons | Verdict |
| --- | --- | --- | --- |
| REST polling against the cloud | Simple, stateless, easy to test, works from anywhere with internet | Latency, battery if polled aggressively, requires a backend plus a bike with a cell modem | Suitable for snapshots from home or garage |
| WebSocket or MQTT against the cloud | Push real-time, efficient | Connection management complexity, requires persistent backend | Overkill for a snapshot, justified for live race stats |
| BLE GATT direct to the bike | No internet required, minimal latency, reasonable battery with notify | Limited range, requires a pairing flow, useless from home | The "real" channel when rider and bike are co-located |

Chosen direction: REST snapshot endpoint as the primary cloud-mediated channel, BLE GATT as the on-bike channel in Sprint 2. Both sit behind the same `TelemetryRepository` interface. A future hybrid policy can prefer BLE when paired and in range, fall back to REST otherwise.

### 2.2 Endpoint shape (hypothetical)

```
GET /v1/bikes/{bikeId}/telemetry/snapshot

Headers:
  Authorization: Bearer {pairingToken}
  Accept: application/json
  Accept-Language: en, it, es-ES

Success: 200 OK with the payload described in the brief.

Errors:
  401 Unauthorized   pairing token invalid or expired
  404 Not Found      bikeId does not belong to this account
  409 Conflict       bike paired but currently offline
  429 Too Many       rate limit
  503 Service Unav.  backend down
```

The distinction between `409 bike offline` and `503 backend offline` is not cosmetic: the UI renders different messages, and the data layer represents them as separate `ErrorReason` cases.

### 2.3 Versioning and schema evolution

URL versioning (`/v1/`) for visibility and debuggability. Additive changes (new fields, new enum values) are backward compatible; breaking changes get `/v2/`. This contract justifies a specific implementation choice: enums are parsed permissively into sealed classes with an `Unknown(raw)` branch, so a firmware update that introduces `power_map: "race"` does not crash production builds. Section 4.1 covers this.

### 2.4 BLE GATT design (Sprint 2)

Documented here so that the interface scaffolding in the code makes sense without explaining it inline:

- Custom Stark Vehicle Service UUID.
- Characteristics:
  - Battery state of charge: read + notify, ~1 Hz when active.
  - Motor temperature: notify, ~1 Hz.
  - Session counters: read on demand.
  - Ride settings: read + write with auth.
  - Diagnostics: notify on warning change.
- Pairing flow: standard BLE bond plus a challenge-response over a protected characteristic to bind the bond to a specific user account.

### 2.5 Data models

Two layers of models, deliberately:

- DTOs in `data/dto/` mirror the JSON exactly with Kotlinx Serialization, using `@SerialName` to bridge snake_case to camelCase.
- Domain models in `domain/model/` are idiomatic Kotlin: `Instant` for timestamps, sealed-class enums for open-ended fields, no nullable surprise types in the UI.

The mapper between them is where defensive logic lives.

## 3. High-Level Architecture

Three strict layers, no leakage between them:

```
+--------------------------------------------------------------+
| UI layer (Jetpack Compose)                                   |
|   TelemetryScreen consumes UiState                           |
|   Section composables: BikeHeader, BatteryCard, MotorCard,   |
|     SessionCard, RideSettingsCard, WarningsList              |
|   UiState sealed class is the contract with the ViewModel    |
+----------------------------+---------------------------------+
                             |
+----------------------------v---------------------------------+
| Domain layer (pure Kotlin, no Android imports)               |
|   TelemetryViewModel exposes StateFlow<UiState>              |
|   Domain models (Bike, Battery, Motor, Diagnostic, ...)      |
|   Sealed enums (ChargingState, Severity, PowerMap, ...)      |
|   TelemetryRepository INTERFACE                              |
+----------------------------+---------------------------------+
                             |
+----------------------------v---------------------------------+
| Data layer                                                   |
|   TelemetryRepositoryImpl delegates to a TelemetryDataSource |
|   LocalTelemetryDataSource: reads assets/telemetry.json      |
|   RemoteTelemetryDataSource: Retrofit scaffold (not impl)    |
|   (BleTelemetryDataSource: future)                           |
|   DTOs with Kotlinx Serialization                            |
|   Mapper DTO -> Domain                                       |
+--------------------------------------------------------------+
```

End-to-end flow on launch:

1. The user opens the app.
2. `TelemetryScreen` collects `StateFlow<UiState>` from the injected `TelemetryViewModel`.
3. The ViewModel emits `Loading`, then calls `repository.getSnapshot()`.
4. The repository delegates to its bound data source. In this build, `LocalTelemetryDataSource` reads `assets/telemetry.json`.
5. Kotlinx Serialization produces a `TelemetryDto`. The mapper converts it to a `TelemetrySnapshot`, applying defensive enum logic.
6. The ViewModel wraps the result in `UiState.Success` (or `UiState.Error(reason)` on failure).
7. Compose recomposes the screen with the new state.

Points flagged from this diagram for the deep dives: the mapper's resilience strategy, the richer-than-naive `UiState` model, and the connection abstraction.

## 4. Design Deep Dives

### 4.1 Defensive parsing and schema resilience

**Problem.** Firmware updates ship independently of the app. Tomorrow the bike may emit `charging_state: "balancing"`, `power_map: "race"`, or `severity: "fatal"`. The app must not crash, must not silently mislead the rider, and the unknown value should be observable.

**Options considered:**

| Strategy | Pros | Cons |
| --- | --- | --- |
| Strict parsing (throw on unknown) | Catches drift immediately in development | Crashes in production whenever firmware advances |
| Permissive with a default value | No crash | Hides the problem; UI shows incorrect state silently |
| Sealed class with `Unknown(raw)` branch | No crash, observable, UI can render the raw code | More boilerplate in the mapper, requires discipline in `when` blocks |

**Decision.** Sealed-class enums with `Unknown(raw: String)`. The mapper preserves the unrecognized string. The UI can show "Mode: race (new)" as a graceful fallback. Telemetry (Sprint 4) will report unknown values so the team learns about firmware drift without waiting for crash reports.

**Trade-off accepted.** Roughly thirty extra lines in the mapper and an exhaustiveness branch in every `when`. For an app coupled to versioned hardware, this pays for itself the first time the firmware ships a new mode.

### 4.2 UI state machine

**Problem.** A naive `Loading / Success / Error / Empty` model loses real distinctions. Having a 30-second-old cached snapshot while refreshing is not the same as a cold load. An error reading "your bike is out of range" is different from "no internet". A malformed JSON is different from a timeout.

**Refined model:**

```kotlin
sealed class UiState {
    data object Loading : UiState()
    data class Success(
        val snapshot: TelemetrySnapshot,
        val isStale: Boolean = false,
        val isRefreshing: Boolean = false
    ) : UiState()
    data class Error(val reason: ErrorReason) : UiState()
    data object Empty : UiState()
}

sealed class ErrorReason {
    data object NetworkUnavailable : ErrorReason()
    data object BikeOffline : ErrorReason()
    data class ParseFailure(val detail: String) : ErrorReason()
    data class Unknown(val cause: Throwable) : ErrorReason()
}
```

**Concrete benefits.**

- `Success(isStale = true, isRefreshing = true)` lets the UI render "last updated 5 min ago, refreshing" without dropping back to a blank `Loading`.
- `ErrorReason.BikeOffline` maps to an actionable message instead of a generic "something went wrong".
- `ErrorReason.ParseFailure` is a high-signal event for analytics: it tells the team that firmware has drifted before users start churning.

**Trade-off accepted.** More cases, more transition tests. Bought willingly.

**What is out.** Persisting the last successful snapshot to disk (Room), explicit retry policy with backoff. Sprint 2.

### 4.3 Connection abstraction

**Problem.** Today the data comes from `assets/`. Tomorrow from REST. The day after from BLE. If each switch requires a rewrite across the codebase, the team stalls.

**Solution.** `TelemetryRepository` is an interface in the domain layer. `TelemetryRepositoryImpl` lives in the data layer and delegates to a `TelemetryDataSource`, itself an interface implemented today by `LocalTelemetryDataSource` and scaffolded by `RemoteTelemetryDataSource`. The Hilt module binds whichever implementation the build needs:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    abstract fun bindTelemetryDataSource(
        impl: LocalTelemetryDataSource
    ): TelemetryDataSource

    @Binds
    abstract fun bindTelemetryRepository(
        impl: TelemetryRepositoryImpl
    ): TelemetryRepository
}
```

Swapping the backend is a one-line change in the Hilt module. Each data source is independently testable. The ViewModel and the UI know nothing about where the data comes from.

**Trade-off accepted.** For a single source, this is an extra layer of indirection. Justified by the documented Sprint 2 roadmap; trivial to inline if that roadmap ever changes.

**What is out.** Automatic fallback (BLE → REST when BLE fails), a shared cache layer across data sources, request deduplication. Sprint 3.

## 5. Key Library Choices

| Concern | Choice | Why | Alternative considered |
| --- | --- | --- | --- |
| UI | Jetpack Compose | Required by brief, current Android standard | XML views (legacy) |
| Architecture pattern | MVVM with `UiState` sealed class | Sufficient at this scope; the `UiState` model is essentially MVI-lite without reducing intents | Strict MVI, overkill for one screen |
| DI | Hilt | Industry standard, low ceremony, scales as the codebase grows | Koin, faster setup but less canonical |
| Networking | Retrofit + OkHttp + Kotlinx Serialization | Standard pair, Kotlinx is first-party JetBrains and shares well with Multiplatform (nice-to-have in the JD) | Moshi, Ktor |
| Image loading | Coil 3 | Compose-first, modern fallback APIs, lightweight | Glide, Java-era ergonomics |
| Coroutines/Flow | StateFlow, Flow | Compose-native state, structured concurrency | RxJava, no longer the default on Android |
| Date/time | kotlinx-datetime | Multiplatform-ready, idiomatic Kotlin API | `java.time` is fine on Android 26+ but couples to JVM |
| Testing | JUnit 4, MockK, Turbine, Compose UI Test | Standard Kotlin testing stack; Turbine is the canonical way to assert on `Flow` emissions | Mockito-Kotlin, less ergonomic for coroutines |

## 6. Testing Strategy

Four layers of confidence, in priority order:

1. **Mapper unit tests.** The riskiest piece of logic in the app. Tests cover: happy path, every `Unknown` branch for each open enum, missing optional fields, malformed timestamp surfacing as an exception, empty `warnings` and `fault_codes` arrays, multiple warnings.
2. **Repository unit tests.** Success deserialization, malformed JSON mapped to `ParseFailure`, missing asset propagated correctly, mapper exception caught and categorized.
3. **ViewModel unit tests with Turbine.** State transitions: `Loading -> Success`, `Loading -> Error(ParseFailure)`, `Error -> Success` on refresh, `Success -> Success(isRefreshing=true) -> Success` on refresh.
4. **Compose UI test, happy path.** Asserts that the bike model and battery percentage are rendered when the ViewModel is in `Success` state.

What is intentionally not tested: integration tests against a real `MockWebServer` (the remote data source has no implementation yet; testing the scaffold would be ceremony without value), tests of the Compose theme code, tests of generated DI code.

## 7. Trade-offs Accepted

| Decision | Trade-off accepted | When I would revisit |
| --- | --- | --- |
| Hilt over Koin | Annotation processing in build time | Never for a team app; Hilt is the standard |
| Single module | Build speed degrades past ~5 features | At 8-10 features or once multiple teams contribute |
| No Room caching | No real offline support yet | Sprint 2, before BLE lands |
| Kotlinx Serialization over Moshi | Slightly smaller ecosystem | If polymorphic deserialization becomes complex |
| MVVM over strict MVI | Less formal intent reduction | If the screen grows to 5+ user actions |
| No navigation library | One-screen hardcoded route | As soon as a second screen exists |
| `Unknown(raw)` branches on every open enum | More `when` branches | If schema becomes strict and versioned per app version |

## 8. Production Roadmap

The order in which I would add the next features if this were a real product:

1. **BLE GATT data source.** The interface is already there; implement against the bike's characteristics. Add a pairing flow.
2. **Offline cache.** Room database persisting the last successful snapshot. UI shows `isStale = true` when serving from cache.
3. **Settings write path.** Send `ride_settings` changes back to the bike. Optimistic UI with rollback on failure.
4. **Observability.** Crashlytics, structured logging, and a telemetry channel that reports `Unknown` enum values so the team learns about firmware drift proactively.
5. **A/B and feature flags.** Firebase Remote Config or an equivalent. Gate new UI surfaces behind flags.
6. **Multi-bike.** A picker, per-bike pairing, per-bike state.

## 9. What I would do differently with more time

- A real `MockWebServer`-backed `RemoteTelemetryDataSource` so the Retrofit path is also covered by tests.
- A small animation on the battery percentage (`animateFloatAsState`) and on temperature gauges for polish.
- A `WarningsList` that groups by `severity` with consistent iconography.
- A small integration test that exercises the full graph from `assets/telemetry.json` through to a Compose semantics tree.
- A GitHub Action that runs unit tests on every push.

## 10. Running the project

Open in a current Android Studio (Iguana or newer). Min SDK 26, target SDK 35, JDK 17.

```
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedAndroidTest
```

No environment variables, no secrets, no remote services required for the demo build.
