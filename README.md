# Little Lemon Android Capstone

Native Android coursework app for the Meta Android Developer Capstone on Coursera.
Built with Kotlin, Jetpack Compose, Material 3 and Navigation Compose, extending
the previous Working with Data project.

## Features

- First-launch onboarding with First name, Last name and Email validation.
- Registration state and personal information stored locally in private SharedPreferences.
- Home with Little Lemon branding, Chicago hero, search, delivery menu and profile button.
- Menu fetched with Ktor Client, decoded with Kotlin Serialization and cached in Room.
- Appetizers, Salads and Beverages filters with multiple selection.
- Name search and sorting by name or numeric price, combined with category filters.
- Dish details resolved by the item's unique ID.
- Profile reads the saved information. Log out clears the profile and registration state,
  resets navigation to onboarding, and retains the menu database.

## Wireframe

Original low-fidelity Home wireframe created in Figma and exported to JPG:

![Little Lemon Home wireframe](docs/wireframe.jpg)

[Editable Figma wireframe](https://www.figma.com/design/FwyUlDht1A1bzkEFPkHox8?node-id=2-16)

## Run in Android Studio

1. Clone this repository and open its root folder in Android Studio.
2. Set the Gradle JDK to **JDK 17**.
3. Install **Android SDK 35**, **Build-Tools 35.0.0** and Platform-Tools.
4. Let Gradle sync, select the app module and run on Android API 24 or higher.
5. Register with your own information. Internet is needed for the first menu download;
   subsequent launches can display the cached menu when a refresh fails.

Build on Windows:

~~~powershell
.\gradlew.bat assembleDebug
~~~

Build on macOS/Linux:

~~~sh
chmod +x gradlew
./gradlew assembleDebug
~~~

The Gradle Wrapper is included. Android Studio creates your local.properties file.
Dependencies: AGP 8.7.3, Gradle 8.9, Kotlin 2.0.21, Compose BOM 2024.12.01,
Navigation 2.8.5, Ktor 2.3.13, Kotlin Serialization 1.7.3 and Room 2.7.2.

## Data and assets

Official exercise endpoint:
https://raw.githubusercontent.com/Meta-Mobile-Developer-PC/Working-With-Data-API/main/menu-items-by-category.json

The endpoint supplies item IDs, titles, string prices and category titles.
It does not supply descriptions, ingredients or images. The UI uses short local
category descriptions, matching bundled photographs when available, and a Little Lemon
image placeholder otherwise. Missing ingredient information is indicated in details.

Personal information remains in SharedPreferences and is not sent to the menu endpoint.
This coursework registration is local onboarding, not server authentication.

See [ASSET_CREDITS.md](ASSET_CREDITS.md) and licenses/ for the preserved image,
font and Gradle Wrapper notices.

## Build check

assembleDebug completed successfully. Runtime behavior has not been verified on a device
or emulator; no lint or instrumentation tests were run for this delivery.
