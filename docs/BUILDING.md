# Building TextLector

## Prerequisites

- Android Studio (recent stable)
- JDK 21 — for desktop packaging use a vendor build (Temurin, Corretto); Homebrew's OpenJDK is rejected by the packaging check
- Xcode 16+ (iOS only)

## Local setup

These files are not in the repository:

- `local.properties` in the project root (optional for debug and desktop builds):
  ```properties
  sdk.dir=/path/to/Android/sdk
  KEYSTORE_PASSWORD=...
  KEY_PASSWORD=...
  ```
  The signing keys are only needed for signed Android release builds.
- `composeApp/google-services.json` — Firebase config (Crashlytics), Android only.

## Android

The app has two product flavors: `rustore` and `play`. They differ in the in-app review and in-app update SDKs.

```bash
./gradlew :composeApp:assembleRustoreDebug
./gradlew :composeApp:assembleRustoreRelease   # signed, needs textlector.jks
./gradlew :composeApp:assemblePlayRelease
./gradlew :composeApp:bundlePlayRelease        # AAB for Google Play
```

The sherpa-onnx Android library is a local AAR in `composeApp/libs/`
(`sherpa-onnx-static-link-onnxruntime-<version>.aar` from [sherpa-onnx releases](https://github.com/k2-fsa/sherpa-onnx/releases)).

Add `-PskipCrashlyticsMapping` to skip the Crashlytics mapping upload for test builds.

## iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and run on a device. sherpa-onnx is pulled in via Swift Package Manager — see [iosApp/README.md](../iosApp/README.md).

## Desktop

Supported: macOS on Apple Silicon and Windows x64.

```bash
./gradlew :composeApp:run           # run from sources
./gradlew :composeApp:packageDmg    # macOS → composeApp/build/compose/binaries/main/dmg/
./gradlew :composeApp:packageMsi    # Windows → composeApp/build/compose/binaries/main/msi/
```

Each installer must be built on its own OS. The sherpa-onnx JVM library and its native libraries are in `composeApp/libs/desktop/`
(`sherpa-onnx-jvm-<version>.jar` and `sherpa-onnx-native-lib-<os>-<version>.jar`); the right native jar is picked for the build machine.

The [Desktop build](../.github/workflows/desktop.yml) workflow builds both installers on GitHub Actions.

App data (database, voice models, log) is stored in `~/Library/Application Support/TextLector` on macOS and `%APPDATA%\TextLector` on Windows.

## Shared KMP module

```bash
./gradlew :composeApp:compileKotlinIosArm64
./gradlew :composeApp:jvmTest
```