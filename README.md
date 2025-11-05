## AdvancedMobilePayment

### Overview
AdvancedMobilePayment is a minimal Android app that simulates a payment transaction via a JSON-driven state machine. It uses Kotlin, Jetpack Compose, and Hilt with an MVVM architecture. There is no real hardware or payment network logic — everything is simulated.

### Key Features
- JSON-driven state machine (no hardcoded transitions)
- MVVM with clear separation of concerns
- Simple Compose UI that walks through the flow
- Cancellation from any step back to Start
- Unit tests for repository (JSON parsing) and ViewModel (state transitions)

### Architecture (MVVM)
- View (Compose): `PaymentFlowScreen` renders screens based on `uiState` and sends user intents.
- ViewModel: `PaymentViewModel` loads the JSON, tracks current state, and transitions on success/error/cancel.
- Model: `StateMachineConfig` + `StateNode` map the JSON schema.
- Repository: `PaymentRepository` reads JSON from `assets` and parses with Gson.
- DI: `di/AppModule` provides `Gson` (Hilt).

Directory layout (feature-first):
- `app/src/main/java/.../ui/payment/model` – state machine models
- `app/src/main/java/.../ui/payment/repository` – repository
- `app/src/main/java/.../ui/payment/ui/viewmodel` – ViewModel
- `app/src/main/java/.../ui/payment/ui/view` – Compose screens
- `app/src/main/assets` – `payment_state_machine.json`

### State Machine
JSON schema
```json
{
  "commandName": "purchase",
  "states": [
    { "name": "AMOUNT_ENTRY", "function": "enterAmount", "nextState": "CARD_ENTRY", "errorState": "FAILED" },
    { "name": "CARD_ENTRY", "function": "readCard", "nextState": "AUTHORIZATION", "errorState": "FAILED" },
    { "name": "AUTHORIZATION", "function": "authorizePayment", "nextState": "COMPLETED", "errorState": "DECLINED" },
    { "name": "COMPLETED", "function": "complete" },
    { "name": "DECLINED", "function": "decline" },
    { "name": "FAILED", "function": "fail" }
  ]
}
```
Implementation calls functions by string name (e.g., `"readCard"`) to determine which UI and behavior to show. On success → `nextState`, on error → `errorState`. Cancel resets to Start.

#### Function ID mapping (enum)
To keep JSON string-driven while improving type safety, function strings are mapped to an enum in code:
```kotlin
enum class FunctionId(val id: String) {
    ENTER_AMOUNT("enterAmount"),
    READ_CARD("readCard"),
    AUTHORIZE_PAYMENT("authorizePayment"),
    COMPLETE("complete"),
    DECLINE("decline"),
    FAIL("fail");

    companion object {
        fun from(value: String): FunctionId? = entries.firstOrNull { it.id == value }
    }
}
```
This enum is used in the ViewModel to render the correct UI state:
```kotlin
when (FunctionId.from(node.function)) {
    FunctionId.ENTER_AMOUNT -> PaymentUiState.AmountEntry
    FunctionId.READ_CARD -> PaymentUiState.CardEntry
    FunctionId.AUTHORIZE_PAYMENT -> PaymentUiState.Authorization
    FunctionId.COMPLETE -> PaymentUiState.ResultCompleted
    FunctionId.DECLINE -> PaymentUiState.ResultDeclined
    FunctionId.FAIL -> PaymentUiState.ResultFailed
    null -> PaymentUiState.Start
}
```

### UI Flow
1. Start Purchase
2. Amount Entry (input + continue/cancel)
3. Card Entry (success/rejected/cancel)
4. Authorization (simulated short delay → result)
5. Result (Completed/Declined/Failed) with action to start new purchase


### Testing
Unit tests live under `app/src/test`:
- `PaymentRepositoryTest`: verifies JSON parsing into `StateMachineConfig` and nodes.
- `PaymentViewModelTest`: verifies transitions across all branches, cancellation, and authorization outcomes.
- `MainDispatcherRule`: sets/testing `Dispatchers.Main`.

Run tests:
./gradlew :app:testDebugUnitTest

### Build & Run
Requirements: Android Studio (AGP 8.x), Kotlin 2.0, minSdk 24, targetSdk 35.

Build (debug):
./gradlew :app:assembleDebug


Run from Android Studio or install the generated APK on a device/emulator.

### Dependencies
- Compose: Activity, Material3, BOM
- Hilt: Android, Navigation Compose, KAPT
- Gson: JSON parsing
- Testing: JUnit4, Truth, MockK, Turbine, kotlinx-coroutines-test


### Configuration
- App label: `AdvancedMobilePayment`
- Root project name: `AdvancedMobilePayment`
- JSON file: `app/src/main/assets/payment_state_machine.json` controls the flow; edit to customize states and transitions.


### Architecture
- Flow (V-View, VM-ViewModel)
V -- observes uiState / sends intents --> VM
VM -- exposes --> State
VM -- loads config --> Repo
Repo -- parses JSON --> Assets

- DI wiring 
AppModule -- provides --> Gson 
AppModule -- injects --> VMNode 
AppModule -- injects --> Repo


