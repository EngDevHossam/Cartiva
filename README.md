# Cartiva

[Companion Ktor API](https://github.com/EngDevHossam/Cartiva-Backend) · [Android CI](https://github.com/EngDevHossam/Cartiva/actions)

A native Android storefront for browsing, saving and ordering products. Explore the bundled collection as a guest, or connect to the companion Ktor API for a shared account, server-priced cart and Stripe sandbox checkout.

<p>
<img src="screenshots/discover.png" width="19%" alt="Discover products">
<img src="screenshots/dark.png" width="19%" alt="Dark theme">
<img src="screenshots/product.png" width="19%" alt="Product details">
<img src="screenshots/cart.png" width="19%" alt="Shopping cart">
<img src="screenshots/checkout.png" width="19%" alt="Checkout">
</p>

The screenshots come from a Compose UI test with native Robolectric graphics, Android API 34 and a deterministic sample store. They use the same composables and product assets as the app.

## Run

- Open this folder in Android Studio. Select JDK 17 under **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**. The wrapper pins Gradle 8.9. Use Android SDK 35, Build Tools 34.0.0 and an API 26+ device.
- Run the debug variant. The bundled guest experience includes search, filters, saved items, cart, simulated approval and decline, and local receipts. Tap Guest to refresh the catalog or sign in.
- For account features, start the [companion backend](https://github.com/EngDevHossam/Cartiva-Backend) first. The standard emulator reaches it at http://10.0.2.2:8090/. On a physical device, set cartivaUrl in user Gradle properties to your HTTPS API root, including its trailing slash. Only the debug variant allows cleartext to the emulator host alias.
- Register a disposable user with at least eight password characters. Each profile has its own cart. Signing in does not transfer guest items. Access and refresh tokens stay in process memory. A cold launch starts as Guest.
- For Stripe, set the backend test key, sign in and create a checkout. Use the hosted sandbox, then return and choose Verify payment. Keep the app process alive. Discarding a session locally does not cancel the hosted URL. No real charges or shipping.

## Architecture

| Gradle module | Responsibilities |
| --- | --- |
| app | Compose and Material 3, Hilt injection, navigation, StateFlow, actions, one-time effects and WorkManager |
| core | Shared Retrofit and OkHttp setup, endpoint validation and infrastructure dependencies |
| data | REST API, token rotation on 401, Room transactions and mapping |
| domain | Pure Kotlin contract, basket rules, receipt validation and integer-cent totals |

The catalog refresh fetches API pages of eight, then commits the completed snapshot to Room. Network failure leaves the previous snapshot intact. Paging 3 presents chunks of the filtered local list. This design suits a small catalog. It keeps search available offline, with a memory cost proportional to the catalog size. The periodic sync requests a network connection and runs on a six-hour schedule subject to Android scheduling.

Guest edits are local. Account writes require connectivity and use the server as the source of truth. The service recalculates prices and saves a receipt snapshot. The demo checkout is clearly separated from Stripe test payments.

## Verification

```sh
./gradlew :domain:test :data:testDebugUnitTest :app:testDebugUnitTest
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest
```

The last command requires an attached emulator or device. The local JVM suite covers Room relations and rollback behavior, cached products on network errors, account isolation, token refresh, totals, view-model state and a shopping flow. ScreensTest writes images to screenshots/. To regenerate after outputs are removed, rerun :app:testDebugUnitTest with --rerun-tasks. GitHub Actions runs tests, assembles debug artifacts and checks Android lint.

## Debugging

- Launch a deep link with `adb shell am start -a android.intent.action.VIEW -d cartiva://product/88 com.hossam.cartiva`.
- Break in ShopViewModel.pay and Repository.submit to inspect approved, declined and duplicate actions. In Database Inspector inspect Article, Star, CartRow, Receipt and Purchased.
- Use Network Inspector with disposable credentials. Avoid sharing access tokens, refresh tokens or Checkout URLs in logs. StrictMode flags selected main-thread disk and network work. LeakCanary is debug-only.
- Run `sh tools/profile.sh` with a connected test device to collect cold-start timing, graphics frame data and a memory snapshot under build/profile. For allocation detail, use Android Studio Profiler. Local JVM render times do not measure device performance.

## Sample data

Product images and catalog text come from [DummyJSON](https://dummyjson.com/products), IDs 78–100. The sample store has no affiliation with the represented brands.

## Optional API integration test

With the companion development server running on localhost:8090 and an empty or disposable seeded database:

```sh
CARTIVA_INTEGRATION=1 ./gradlew :data:testDebugUnitTest --tests shop.data.LiveApiTest --rerun-tasks
```

This uses the Android repository, Retrofit DTOs and an in-memory Room database. It creates a test account, saves products, signs back in and verifies a server-issued receipt. The test is skipped by default so normal pull requests do not require a live server.
