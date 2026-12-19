# Architecture & data flow

```
Compose Screen -> typed action -> ViewModel -> use case -> repository contract
                                                         ^
                                                         |
                                          data repository implementation
                                          /           |               \
                                      Retrofit       Room          DataStore
```

## Catalog
The app seeds an empty Room database from bundled samples. A public DummyJSON catalog fetch requests offsets of 30, rejects duplicate or malformed pages, then atomically replaces Room rows. A failed refresh retains the prior catalog. WorkManager schedules a network-constrained refresh every 12 hours. The grid uses PagingSource windowed queries over Room. Search debounces 300 ms and clears immediately. StateFlow combines repository snapshots with loading/error state. Domain pricing uses integer cents.

## Checkout
PlaceOrder verifies stock, totals and address. LocalOrders rechecks the reviewed basket and catalog while holding the catalog write mutex, then one atomic DataStore edit stores a bounded 100-order history, the last receipt, and clears the basket. This protects repeated local submission; real payment would need server idempotency. Order history is per-installation, not per account. Demo confirmation can send a local system notification when permitted. The address is not encrypted; use a fictional address.

## Auth and settings
AccountRepository separates account operations from presentation. AuthViewModel receives actions, presents busy/error/completed state and exposes account Flow. DemoAccountRepository calls DummyJSON login/refresh via Retrofit using its public test identity. TokenVault encrypts test tokens with an Android Keystore AES-GCM key; no auth header or refresh interceptor is needed for the public catalog. Tokens are not evidence of a real Commerce account. Registration and OTP are local simulations. SettingsRepository stores onboarding completion, appearance, language and order notification preference via Preferences DataStore.

## UI architecture
Home, search, details, wishlist, cart, delivery, review and confirmation have dedicated ViewModel, UiState and UiAction. Auth and settings share typed state/action models. Read-only screens (categories, order detail, tracking, notifications) receive immutable data and callbacks. Storefront handles navigation; checkout draft state lives in rememberSaveable. Material 3 components, English/Arabic UI strings, RTL and dark mode are shared.

## Tests
Domain pricing, stock, basket, use cases; MockWebServer API paging failures; in-memory Room + DataStore repository integration; virtual-time MVI and authentication tests; local Robolectric Compose checkout and Android device test. Tests are supplied, not executed for this revision.
