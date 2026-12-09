# Chroma Icons

Chroma Icons is a native Kotlin/Jetpack Compose Android app for discovering launchable apps on-device, previewing circular icon treatments, and exporting selected PNG assets with a conventional launcher `appfilter.xml` mapping.

## Current status

This repository is an early usable build, not a Samsung-certified icon pack generator. The app discovers launcher activities with `PackageManager`, lets the user search and select them, adjusts the background color and optional logo tint, and writes PNGs plus `appfilter.xml` into a ZIP chosen with Android's document picker. It does **not** compile a secondary installable icon-pack APK on the phone. The ZIP is not an APK and its mapping format is conventional launcher metadata, not a claimed Theme Park import contract.

Samsung's public Theme Park listing says the app can apply icon packs downloaded from the Theme Store, but it does not publish a generic third-party APK or ZIP specification. Test Theme Park behavior on the target Galaxy and version before claiming compatibility. See [Samsung's Theme Park listing](https://galaxystore.samsung.com/detail/com.samsung.android.themedesigner).

The optional logo tint is a flat alpha-based tint. It cannot intelligently extract the foreground from arbitrary flattened artwork while retaining all original colors, shadows, gradients, and texture. When tint is empty, the original app icon drawable is retained over the selected circular background. No app list or icon is sent to a server.

## Build

Open this repository in Android Studio with JDK 21 and Android SDK 36, or run:

```sh
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The installable Chroma Icons debug APK is `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions runs unit tests, builds the debug APK, and publishes it as an artifact on pushes and pull requests to `main`.

## Install and use

Download the `chroma-icons-debug` artifact from a successful GitHub Actions run and install the APK on the phone. Android may ask permission to install from that source. Open Chroma Icons, choose whether to include system apps, adjust colors, search/select apps, then export a ZIP to a location you choose.

The ZIP contains artwork and mapping data for inspection and downstream conversion. It is **not directly installable**. Use Samsung Theme Park's documented import path only if that version offers a compatible source for your export; the available public documentation does not establish that it will recognize this ZIP. A successful import and application must be verified on the actual Samsung device.

## App visibility and privacy

`QUERY_ALL_PACKAGES` is declared because the core feature is selecting from all launchable installed apps. Android filters package queries for apps targeting API 30+, and Google Play reviews broad visibility permission requests. The list is processed on the device only. See [Android package visibility](https://developer.android.com/training/package-visibility).

## License

Apache-2.0. See [LICENSE](LICENSE).
