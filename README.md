# TextLector

[![Kotlin](https://img.shields.io/badge/Kotlin-2.3-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-4285F4?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![Platform](https://img.shields.io/badge/Platform-Android%20%7C%20iOS%20%7C%20macOS%20%7C%20Windows-green.svg)]()
[![Offline](https://img.shields.io/badge/Offline-100%25-brightgreen)]()
[![Latest Release](https://img.shields.io/github/v/release/nedmah/TextLector)](https://github.com/nedmah/TextLector/releases)

A free, offline text-to-speech reader for Android, iOS, macOS and Windows, built with Kotlin Multiplatform and Compose Multiplatform.

> Open-source alternative to Speechify — no subscriptions, no internet required, no data leaves your device.

---

## Download

| Platform | Where                                                                                 |
|----------|---------------------------------------------------------------------------------------|
| Android | [RuStore](https://www.rustore.ru/catalog/app/com.nedmah.textlector) · APK on [GitHub Releases](https://github.com/nedmah/TextLector/releases) |
| macOS (Apple Silicon) | `.dmg` on [GitHub Releases](https://github.com/nedmah/TextLector/releases)            |
| Windows (x64) | `.msi` on [GitHub Releases](https://github.com/nedmah/TextLector/releases)            |
| iOS | build from source (see [Building](#ios))                                              |

The desktop builds are not signed, so the OS will warn you on first launch:

- **macOS** — open the app once, then go to *System Settings → Privacy & Security* and click **Open Anyway**.
- **Windows** — if SmartScreen appears, click **More info → Run anyway**.

---

## Demo

### Mobile

https://github.com/user-attachments/assets/0756bb22-88df-4ab7-adac-295487bf5d66

### Desktop

https://github.com/user-attachments/assets/0640d881-ff36-47c6-a53e-8826d8dea5d6

---

## Screenshots

<p float="left">
  <img src="screenshots/library.png" width="200"/>
  <img src="screenshots/reader.png" width="200"/>
  <img src="screenshots/settings.png" width="200"/>
</p>

---

## Features

- **Import** — PDF, TXT (UTF-8, UTF-16, windows-1251), EPUB, FB2 (incl. `.fb2.zip`), URL, camera (OCR), or paste text
- **Offline voices in many languages** — pick a reading language, then a voice for it; the choice is remembered per language
  - system voices (Android / iOS)
  - Piper: 51 neural voices in 37 languages, 28–114 MB each
  - Supertonic: one ~145 MB multilingual model, 31 languages, 10 voices
- **Background playback** — keeps reading with the screen off; controls on the lock screen, in the notification and on headphones
- **Paragraph highlighting** — the reader follows the voice; tap a paragraph to read from there, long-press to copy or share it
- **Reading settings** — speed 0.5×–2×, pause between paragraphs, follow the text, keep the screen on
- **Appearance** — system / light / dark theme, font size with a live preview
- **Library** — reading progress for every document, favorites, sorting, rename and delete
- **Storage** — see and delete downloaded voices
- **Desktop app** — adaptive layout for wide windows with side navigation and a centered reader

On desktop, system TTS and camera import are not available — Piper is the default engine.

---

## Privacy

Documents, reading progress and settings stay on the device; there is no account and no server.
Network is used only to download voice models and to import a web page you ask for.
The Android app sends anonymous crash reports and basic usage statistics via Firebase — never your documents, their names or addresses.
See [PRIVACY.md](PRIVACY.md).

---

## TTS Architecture

TextLector uses a three-tier TTS system managed by a single `SwitchableTtsEngine`.

**Tier 1 — System TTS (Android / iOS)**
Android `TextToSpeech` and iOS `AVSpeechSynthesizer` — available immediately, no downloads.

**Tier 2 — Neural TTS via Piper / sherpa-onnx**
[sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) bundles ONNX Runtime and eSpeak-NG. Piper VITS models (~63 MB each) are downloaded on demand from HuggingFace and stored locally.

**Tier 3 — Neural TTS via Supertonic / sherpa-onnx**
[Supertonic 3](https://github.com/supertone-inc/supertonic) run through sherpa-onnx's built-in Supertonic support. Flow-matching synthesis with 10 voices (M1–M5, F1–F5); one multilingual model serves all 31 languages. The int8 model (~145 MB) is downloaded once, file by file, then works fully offline.

Compared to Piper: higher naturalness, but slower generation on mobile CPU. `SupertonicModel.NUM_STEPS` trades quality for speed.

Both ONNX-based engines use a shared `TtsQueue` that prefetches the next paragraph in the background while the current one plays.
Playback is driven by `PlaybackController`; on Android it is exposed as a Media3 session (`PlaybackService`), on iOS through `MPNowPlayingInfoCenter` and remote commands.

On desktop, the same models run through the sherpa-onnx JVM library and audio is played with `javax.sound`.

---

## Tech Stack

| Layer         | Technology                                                     |
|---------------|----------------------------------------------------------------|
| UI            | Compose Multiplatform 1.10 (Android, iOS, Desktop), Material 3 |
| Architecture  | MVI + ViewModel (commonMain)                                   |
| DI            | Koin Multiplatform                                             |
| Navigation    | Navigation Compose CMP (typesafe routes)                       |
| Database      | SQLDelight 2.x                                                 |
| Preferences   | multiplatform-settings                                         |
| File I/O      | okio, kmp-zip                                                  |
| HTTP          | Ktor Client 3.x                                                |
| HTML parsing  | Ksoup (Jsoup KMP port)                                         |
| Neural TTS    | sherpa-onnx 1.13.8 (Piper VITS + Supertonic 3)                 |
| Media session | AndroidX Media3 session (Android), MediaPlayer framework (iOS) |
| PDF (Android) | PdfBox-Android                                                 |
| PDF (iOS)     | PDFKit + Vision OCR fallback                                   |
| PDF (Desktop) | Apache PDFBox                                                  |
| OCR           | Tesseract4Android / Vision (iOS)                               |

---

## Project Structure

```
composeApp/src/
├── commonMain/          # shared UI, ViewModels, domain, data
│   ├── domain/          # models, repository interfaces, use cases, parsers
│   ├── data/            # SQLDelight, repository implementations, preferences
│   ├── ui/              # Compose screens and components
│   └── common/
│       ├── playback/    # PlaybackController: one player for the reader, mini player and media session
│       └── platform/    # TTS engine interfaces, TtsQueue, FileReader, OCR, review, logging
├── jvmAndAndroidMain/   # java.io code shared by Android and Desktop: downloads, model repositories, WAV
├── androidMain/         # Android actuals: sherpa-onnx engines, media session, OCR, PDF
├── androidRustore/      # RuStore flavor: in-app review via RuStore SDK
├── androidPlay/         # Google Play flavor: no-op review
├── iosMain/             # iOS actuals: Now Playing, audio session
├── jvmMain/             # Desktop actuals: sherpa-onnx JVM engines, audio, file dialogs, app data dir
├── commonTest/          # unit tests for pure logic (parsers, preferences, voices)
└── jvmTest/             # Koin module verification

iosApp/iosApp/           # Swift: IosSherpaEngine, IosSupertonicEngine, SherpaOnnxTtsBridge,
                         # PdfTextExtractor, IosOcrEngine, IosFileDownloader, IosTarExtractor
```

---

## Building

### Prerequisites

- Android Studio (recent stable)
- JDK 21 — for desktop packaging use a vendor build (Temurin, Corretto); Homebrew's OpenJDK is rejected by the packaging check
- Xcode 16+ (iOS only)

### Local setup

These files are not in the repository:

- `local.properties` in the project root (optional for debug and desktop builds):
  ```properties
  sdk.dir=/path/to/Android/sdk
  KEYSTORE_PASSWORD=...
  KEY_PASSWORD=...
  ```
  The signing keys are only needed for signed Android release builds.
- `composeApp/google-services.json` — Firebase config (Crashlytics), Android only.

### Android

The app has two product flavors: `rustore` (with RuStore in-app review) and `play`.

```bash
./gradlew :composeApp:assembleRustoreDebug
./gradlew :composeApp:assembleRustoreRelease   # signed, needs textlector.jks
./gradlew :composeApp:assemblePlayRelease
./gradlew :composeApp:bundlePlayRelease        # AAB for Google Play
```

The sherpa-onnx Android library is a local AAR in `composeApp/libs/`
(`sherpa-onnx-static-link-onnxruntime-<version>.aar` from [sherpa-onnx releases](https://github.com/k2-fsa/sherpa-onnx/releases)).

### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and run on a device. sherpa-onnx is pulled in via Swift Package Manager — see [iosApp/README.md](iosApp/README.md).

### Desktop

Supported: macOS on Apple Silicon and Windows x64.

```bash
./gradlew :composeApp:run           # run from sources
./gradlew :composeApp:packageDmg    # macOS → composeApp/build/compose/binaries/main/dmg/
./gradlew :composeApp:packageMsi    # Windows → composeApp/build/compose/binaries/main/msi/
```

Each installer must be built on its own OS. The sherpa-onnx JVM library and its native libraries are in `composeApp/libs/desktop/`
(`sherpa-onnx-jvm-<version>.jar` and `sherpa-onnx-native-lib-<os>-<version>.jar`); the right native jar is picked for the build machine.

The [Desktop build](.github/workflows/desktop.yml) workflow builds both installers on GitHub Actions.

App data (database, voice models, log) is stored in `~/Library/Application Support/TextLector` on macOS and `%APPDATA%\TextLector` on Windows.

### Shared KMP module

```bash
./gradlew :composeApp:compileKotlinIosArm64
./gradlew :composeApp:jvmTest
```

---

## Roadmap

- [x] PDF, TXT, EPUB, FB2, manual text import
- [x] URL import
- [x] Native TTS (Android + iOS)
- [x] Neural TTS via Piper / sherpa-onnx (Android + iOS)
- [x] Camera / OCR import
- [x] Neural TTS via Supertonic — flow-matching, 31 languages
- [x] Desktop app (macOS + Windows)
- [x] Background playback (Media3 session / Now Playing)
- [x] Voices for 37 languages, language-first voice picker
- [ ] Quick reading settings inside the reader, sleep timer
- [ ] Share text, links and files to TextLector
- [ ] Headings, lists and images from EPUB / FB2 / Markdown
- [ ] Pronunciation dictionary
- [ ] Desktop: drag & drop import, keyboard shortcuts, OCR for scanned PDFs

---

## License

[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)

Third-party libraries and voice models are distributed under their own licenses — see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).