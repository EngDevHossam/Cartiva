# Commerce • Android (Portfolio edition)

An original e-commerce storefront designed for learning Senior Android engineering using Kotlin and Jetpack Compose. Package: `com.rmztech.commerce`.

## Open in Android Studio

1. Extract the ZIP. Choose **File > Open** and select the **Commerce** directory containing `settings.gradle.kts`.
2. Use the IDE's embedded JDK 17 (or a separately installed JDK 17). Install Android SDK Platform **37** and Build Tools **36.0.0** in SDK Manager.
3. Allow Gradle Sync and dependency downloads. The wrapper is included; AGP 9.4.1 uses Gradle 9.6.0. Kotlin 2.2.10 uses AGP built-in Kotlin; no duplicate Android Kotlin plugin.
4. Select the `app` run configuration, connect an API 26+ device/emulator, and Run.
5. **This revision was not compiled in the authoring environment.** See [Verification](docs/Verification.md). Send the first actual Gradle error if sync fails; do not change many versions at once.

No Convention Plugins, API secrets, service-account credentials or production signing keys are required. The project is independent of an existing Commerce project. Keep this folder separate first.

## Demo journey

- First launch: three onboarding screens in one pager-like flow. Skip or start shopping.
- Home: featured collection, category chips, dedicated categories, navigation.
- Search: debounced query, price/rating sorting, filter by category and available stock, Paging 3.
- Details: product images, color variants for the bundled headphones, reviews, stock, favorites and add to bag.
- Wishlist and shopping cart: persisted saved items, quantities and stock limits. Promo code **SAVE10**.
- Checkout: select a **fictional** address, choose shipping and simulated card or cash. Review then place a demo order. No card data is requested or real payment taken.
- Confirmation, order history, details and simulated tracking. Last 100 receipts persist locally.
- Profile: guest mode, test login against DummyJSON, locally simulated registration, reset and OTP (123456).
- Settings: Arabic/English, dark/light/system, local order inbox and permission for optional system order notifications.
- Deep link: `adb shell am start -a android.intent.action.VIEW -d "commerce://product/-1" com.rmztech.commerce`.

![Original visual concept: browsing](docs/browse-concept.png)
![Original visual concept: checkout](docs/checkout-concept.png)

Concept images are design references from the earlier project, not screenshots of the current running build.

## Architecture

30 modules are included by default (including app), plus optional benchmark.

```text
app                 Navigation, Hilt composition root, worker
feature/            16 feature modules, 21 independent Screen.kt files
presentation/       ShopModel (StateFlow), shared actions, PagingSource
domain/             Repository contracts, business rules, use cases
data/               Repository implementations, DTO mapping
core/model          Domain value models
core/network        Retrofit, OkHttp, DTOs
core/database       Room database, DAO and schema
core/datastore      Preferences and settings
core/security       Android Keystore AES-GCM token protection
core/designsystem   Reusable Material 3 components & image resources
core/navigation     Route definitions and deep link
core/analytics      Screen analytics interface, debug log only
core/common         Shared error types
core/testing        Testing fixtures
benchmark/          Optional performance instrumentation
```

`feature` modules depend on shared presentation and domain; domain is Kotlin/JVM, depends on model, and has no Android dependencies. Data implements the domain contracts. Hilt binds repositories and injects top-level ViewModels. Existing feature ViewModels use typed actions and immutable state; some simple screens are stateless or hold transient UI state with rememberSaveable rather than artificial ViewModels.

## Run tests

```bash
./gradlew :domain:test :app:testDebugUnitTest :app:assembleDebug
./gradlew :app:connectedDebugAndroidTest
```

The connected test expects a clean English-language test device. CI configuration is in `.github/workflows/android.yml`. Optional benchmark: `./gradlew -PenableBenchmark=true :benchmark:connectedBenchmarkAndroidTest` (requires compatible device; not verified in this revision). No CI run or device benchmark is claimed.

## Real vs simulated

| Feature | Implementation |
|---|---|
| Catalog | DummyJSON public GET endpoints, bundled offline fallback, transactional Room refresh |
| Pagination | Paging 3 over cached Room windowed queries; catalog fetches all remote pages separately |
| Login / refresh | Public DummyJSON test account only; actual API calls on supported networks, encrypted local test tokens. Refresh is manual. |
| Registration, OTP, reset | Local educational simulations; no email delivery or server account lifecycle. |
| Payment | Deterministic checkout simulation, not Stripe integration. |
| Orders | Local per-installation DataStore, not server synchronization or real delivery. |
| Notifications | In-app inbox and optional local Android notification; not FCM remote push. |
| Analytics | Debug-only local screen-pattern log; no Firebase or external analytics. |
| Languages | UI translations and RTL; third-party catalog text can remain in its source language. |
| Security | HTTPS and test token encryption. No production authorization, revocation, certificate pinning, server-side payment validation or encrypted order/address storage. |

For portfolio use, this is a demo, not production commerce. Do not enter actual passwords, payment data or real delivery addresses. Clearing app data removes saved demo state. See [Architecture](docs/Architecture.md), [Verification](docs/Verification.md), [Production checklist](docs/ProductionChecklist.md).
