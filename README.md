
# Cartiva — Android E-Commerce

A modern, modular Android e-commerce application built with Kotlin and Jetpack Compose, featuring a scalable architecture, reactive state management, offline caching, and an end-to-end shopping experience.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin)
![Android](https://img.shields.io/badge/Android-Native-3DDC84?logo=android)
![Compose](https://img.shields.io/badge/Jetpack-Compose-4285F4)
![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVI-blue)
![Modules](https://img.shields.io/badge/Modules-30-orange)
![Screens](https://img.shields.io/badge/Screens-21-success)

## Screenshots

<p align="center">
  <img src="screenshots/home.png" width="180"/>
  <img src="screenshots/search.png" width="180"/>
  <img src="screenshots/product.png" width="180"/>
</p>

<p align="center">
  <img src="screenshots/cart.png" width="180"/>
  <img src="screenshots/account.png" width="180"/>
</p>

## Features

- User authentication and guest shopping
- Onboarding and account management
- Product catalog and categories
- Product search, sorting and filtering
- Product details and reviews
- Favorites and shopping cart
- Promotional codes and price calculations
- Delivery address and shipping options
- Simulated payment and checkout
- Order history and simulated order tracking
- Local notifications
- Offline catalog caching
- Pagination
- Deep linking
- Arabic and English localization
- RTL support
- Light and dark themes

## Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Programming language |
| Jetpack Compose | Declarative UI |
| Material 3 | Design system |
| Clean Architecture | Separation of concerns |
| MVI | UI state management |
| Hilt | Dependency injection |
| Retrofit & OkHttp | REST API integration |
| Room | Local database |
| DataStore | Preferences and persistence |
| Coroutines & Flow | Asynchronous programming |
| StateFlow | Reactive UI state |
| Paging 3 | Product pagination |
| Coil | Image loading and caching |
| WorkManager | Background synchronization |
| Android Keystore | Secure test token storage |
| Navigation Compose | Screen navigation |
| GitHub Actions | CI/CD configuration |

## Architecture

The application follows Clean Architecture principles combined with MVI and a multi-module structure.

```mermaid
flowchart TD
    UI[Jetpack Compose UI] --> VM[ViewModel / MVI]
    VM --> UC[Use Cases]
    UC --> RI[Repository Interfaces]
    DATA[Repository Implementations] -. implements .-> RI
    DATA --> API[Retrofit API]
    DATA --> DB[Room Database]
    DATA --> DS[DataStore]
```

## Project Structure

```text
Cartiva/
├── app/
├── domain/
├── data/
├── presentation/
├── core/
│   ├── common/
│   ├── model/
│   ├── network/
│   ├── database/
│   ├── datastore/
│   ├── designsystem/
│   ├── navigation/
│   ├── security/
│   ├── analytics/
│   └── testing/
├── feature/
│   ├── onboarding/
│   ├── auth/
│   ├── home/
│   ├── categories/
│   ├── search/
│   ├── details/
│   ├── wishlist/
│   ├── cart/
│   ├── delivery/
│   ├── payment/
│   ├── review/
│   ├── confirmation/
│   ├── orders/
│   ├── notifications/
│   ├── profile/
│   └── settings/
├── benchmark/
└── .github/workflows/
```

## Engineering Highlights

- Multi-module architecture
- Unidirectional data flow
- Repository and use case patterns
- Immutable UI state
- Offline-first product catalog
- Debounced product search
- Lifecycle-aware state collection
- Centralized dependency management
- Loading, empty and error states
- Reusable Compose components
- Background synchronization

## Testing

The repository includes:

- JUnit unit tests
- MockK
- Turbine Flow tests
- MockWebServer integration tests
- Room database integration tests
- Robolectric tests
- Compose UI tests
- Optional Macrobenchmark module

## Getting Started

1. Clone this repository.
2. Open the project in Android Studio.
3. Configure JDK 17 and Android SDK 37.
4. Synchronize Gradle dependencies.
5. Run the application on an Android device or emulator.

```bash
git clone https://github.com/EngDevHossam/Cartiva.git
```

## API Integration

The application integrates with JSON for product catalog data and test authentication.

Payment, registration, OTP and shipment tracking are simulated. Orders are stored locally, and no real payments are processed.

## Author

**Hossam — Mobile Software Engineer**

[GitHub](https://github.com/EngDevHossam)
