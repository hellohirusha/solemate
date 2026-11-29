# SoleMate

> An Android footwear marketplace for buyers, sellers, and administrators.

[Explore the app](#explore-the-app) | [Architecture](#architecture) | [Quick start](#quick-start) | [Configuration](#configuration) | [Testing](#testing)

SoleMate brings product discovery, shopping, store management, and marketplace administration into one application. Buyers can browse footwear and follow orders, sellers can manage their stores and products, and administrators can review marketplace activity.

## Contents

- [Explore the app](#explore-the-app)
- [How it works](#how-it-works)
- [Architecture](#architecture)
- [Technical decisions](#technical-decisions)
- [Technology](#technology)
- [Project structure](#project-structure)
- [Quick start](#quick-start)
- [Configuration](#configuration)
- [Testing](#testing)
- [Security and operational boundaries](#security-and-operational-boundaries)
- [License](#license)

## Explore the app

| Role | What you can do |
| --- | --- |
| Buyer | Browse and search products, view product details and stores, manage a wishlist and cart, choose an address, place an order, and view order history and tracking. |
| Seller | Maintain store information and products, select a store location, and manage orders. |
| Administrator | Review sellers and products, oversee orders and disputes, and create audience-targeted in-app notifications. |

The app also supports profile management, product images, a notification inbox, and system hand-offs for calls, messages, and maps. Device sensors provide interactions such as shake-to-refresh and tilt-based product image navigation where the relevant hardware is available.

## How it works

1. **Sign in.** Firebase Authentication handles email and password authentication. The app reads the user's profile and role to open the appropriate area.
2. **Discover and select.** Buyers explore products and stores, save wishlist items, and add selected products to a cart stored locally on the device.
3. **Checkout and track.** A buyer selects an address and places an order. Payment is handed to the PayHere sandbox SDK, and order information is stored in Firestore. The tracking screen displays available location markers and connections on a map.
4. **Manage the marketplace.** Sellers work with store listings and orders. Administrators review marketplace records and create notifications for selected audiences.

Tracking lines are straight geodesic connections between coordinates, not road routes. The estimated arrival time is based on a simple distance calculation. Administrator broadcasts create Firestore notification records; the client does not send an FCM push for those broadcasts. The Firebase messaging service separately handles received FCM messages.

## Architecture

```mermaid
flowchart LR
  subgraph App["Android application"]
    UI["Activities and Fragments\nXML layouts and ViewBinding"]
    VM["ViewModels and LiveData"]
    Repo["Repositories"]
    Local["SQLite cart\nSharedPreferences session"]
    UI --> VM
    VM --> Repo
    UI --> Local
    Repo --> Local
  end
  Repo --> Auth["Firebase Authentication"]
  Repo --> Firestore["Cloud Firestore"]
  Repo --> Storage["Firebase Storage"]
  UI --> Maps["Google Maps and location"]
  UI --> PayHere["PayHere sandbox SDK"]
  FCM["Firebase Cloud Messaging"] --> App
```

Activities and Fragments present screens and handle user interaction. ViewModels expose screen state through LiveData, while repositories coordinate data access. Firebase services hold identity, marketplace records, and uploaded images. SQLite persists cart lines on the device, and SharedPreferences holds session and preference values. The project also contains a Retrofit-based REST layer used by parts of the authentication and data access flows.

## Technical decisions

- **Role-based navigation:** Buyer, seller, and administrator areas provide interfaces for their respective workflows.
- **Local cart:** SQLite keeps cart lines on the device while marketplace and order records use Firestore.
- **Lifecycle-aware screen state:** ViewModel and LiveData connect screen state to Android lifecycles, and ViewBinding provides references to XML views.
- **Platform integrations:** Google Maps and location services support store selection and order tracking; Android intents hand calls, messages, and map links to other apps.
- **Cloud media and notifications:** Firebase Storage holds uploaded images, while Firestore supports the notification inbox and the messaging service handles incoming FCM messages.

## Technology

| Layer | Technology |
| --- | --- |
| Android application | Java 11 source compatibility, Android SDK, Gradle, XML layouts |
| UI and state | AndroidX, Material Components, ViewBinding, ViewModel, LiveData, RecyclerView |
| Identity and cloud data | Firebase Authentication, Cloud Firestore, Firebase Storage, Firebase Cloud Messaging |
| Local data | SQLite, SharedPreferences |
| Maps and payments | Google Maps SDK, Google Play services location, PayHere Android SDK |
| Networking and images | Retrofit, OkHttp, Gson, Glide |
| Testing | JUnit, AndroidX Test, Espresso |

The app targets and compiles against Android API 36 and supports API 24 and later. The Gradle wrapper uses Gradle 8.13 and the Android Gradle Plugin is 8.12.3.

## Project structure

```text
solemate/
|-- app/
|   |-- build.gradle                 Android configuration and dependencies
|   |-- google-services.json         Firebase client configuration
|   +-- src/
|       |-- main/
|       |   |-- AndroidManifest.xml  Components and permissions
|       |   |-- java/com/hirusha/solemate/
|       |   |   |-- activity/        Application screens
|       |   |   |-- fragment/        Role-specific screen sections
|       |   |   |-- adapter/         List and image adapters
|       |   |   |-- viewmodel/       Lifecycle-aware screen state
|       |   |   |-- repository/      Firebase and data access
|       |   |   |-- model/           Marketplace data models
|       |   |   |-- db/              Local SQLite database
|       |   |   +-- api/, service/, receiver/, utils/
|       |   +-- res/                 Layouts, drawables, themes, and strings
|       |-- test/                    Local unit tests
|       +-- androidTest/             Instrumented tests
|-- gradle/                          Version catalog and Gradle wrapper
|-- build.gradle                     Root plugin configuration
|-- settings.gradle                  Repositories and app module
+-- LICENSE
```

## Quick start

### Prerequisites

- Android Studio with Android SDK Platform 36 and a device or emulator running Android 7.0 (API 24) or later.
- JDK 17 to run the Android Gradle Plugin. The app's Java source and target compatibility are set to Java 11.
- A Firebase project configured for the Android package `com.hirusha.solemate`, plus a Google Maps API key for map functionality.
- Network access for Gradle dependencies and the configured external services. A Google Play services-enabled device or emulator is needed for Maps and related services.

### Open and run

1. Clone the repository and open the project root in Android Studio.

   ```sh
   git clone https://github.com/hellohirusha/solemate.git
   cd solemate
   ```

2. Configure the Firebase and Maps values described below. Let Android Studio install the required SDK components and sync Gradle.
3. Select the `app` configuration and a device or emulator, then run the app.

To build a debug APK from a terminal, run `./gradlew assembleDebug` on macOS or Linux, or `gradlew.bat assembleDebug` on Windows. The APK is written under `app/build/outputs/apk/debug/`.

## Configuration

| Integration | Configuration |
| --- | --- |
| Firebase | Register `com.hirusha.solemate` in a Firebase project and place its `google-services.json` in `app/`. Enable email/password Authentication, Cloud Firestore, and Storage for the corresponding app features. FCM is used for incoming messages. The existing file points to its configured Firebase project; replace it when using your own. |
| Google Maps | Enable the Maps SDK for Android in the Google Cloud project and supply an appropriately restricted Android API key in the `google_maps_key` string in `app/src/main/res/values/strings.xml`. The manifest references that string. |
| PayHere | `PaymentActivity` selects the sandbox endpoint and reads the merchant ID and secret from `Constants.java`. Payment requests require a suitable PayHere sandbox account and configuration. |

Android Studio normally creates `local.properties` for the local SDK path. Although the Maps secrets Gradle plugin is applied, the current manifest uses the string resource above; it does not read a Maps key from `local.properties`. Firebase data, Storage access, account roles, and available marketplace records depend on the configured project's data and security rules.

## Testing

Run local unit tests with:

```sh
./gradlew testDebugUnitTest
```

On Windows, use `gradlew.bat testDebugUnitTest`. The local tests include product search filtering coverage and an example test. Instrumented test sources are in `app/src/androidTest`; run them on a connected device or emulator with `./gradlew connectedDebugAndroidTest` or `gradlew.bat connectedDebugAndroidTest` on Windows. These tests do not cover every role or external integration.

## Security and operational boundaries

The client currently contains a PayHere merchant secret in source and stores a password for re-authentication using reversible Base64 encoding in SharedPreferences. Base64 is not encryption. Payment results are handled by the client, and this repository does not contain a trusted payment-verification backend or Firebase Security Rules. Client-side role navigation alone does not enforce authorization. These boundaries matter when configuring an environment or assessing the application for real transactions and user data.

## License

Distributed under the [MIT License](LICENSE).
