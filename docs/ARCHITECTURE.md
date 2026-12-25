# Architecture

## TTS engines

TextLector uses three kinds of voices behind a single `ParagraphSpeakerImpl`.

**System TTS (Android, iOS)**
Android `TextToSpeech` and iOS `AVSpeechSynthesizer` — available immediately, no downloads.

**Piper via sherpa-onnx**
[sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) bundles ONNX Runtime and eSpeak NG. Piper VITS models (28–114 MB each) are downloaded on demand from Hugging Face and stored locally.

**Supertonic via sherpa-onnx**
[Supertonic 3](https://github.com/supertone-inc/supertonic) runs through sherpa-onnx's built-in Supertonic support. Flow-matching synthesis with 10 voices (M1–M5, F1–F5); one multilingual model serves all 31 languages. The int8 model (~145 MB) is downloaded once, file by file, then works fully offline.
Compared to Piper: more natural, but slower on a mobile CPU. `SupertonicModel.NUM_STEPS` trades quality for speed.

Both ONNX-based engines use a shared `TtsQueue` that prefetches the next paragraph in the background while the current one plays.
Voice samples on the voice screen are pre-rendered MP3 files bundled with the app, so a voice can be heard before it is downloaded.

On desktop, the same models run through the sherpa-onnx JVM library and audio is played with `javax.sound`.

## Playback

`PlaybackController` is the single player for the reader, the mini player and the system media controls. It owns the current document, paragraph, speed and the sleep timer.
On Android it is exposed as a Media3 session (`PlaybackService`), on iOS through `MPNowPlayingInfoCenter` and remote commands.

## Tech stack

| Layer         | Technology                                                     |
|---------------|----------------------------------------------------------------|
| UI            | Compose Multiplatform (Android, iOS, Desktop), Material 3      |
| Architecture  | MVI + ViewModel (commonMain)                                   |
| DI            | Koin Multiplatform                                             |
| Navigation    | Navigation Compose CMP (typesafe routes)                       |
| Database      | SQLDelight 2.x                                                 |
| Preferences   | multiplatform-settings                                         |
| File I/O      | okio, kmp-zip                                                  |
| HTTP          | Ktor Client 3.x                                                |
| HTML parsing  | Ksoup (Jsoup KMP port)                                         |
| Neural TTS    | sherpa-onnx 1.13.x (Piper VITS + Supertonic 3)                 |
| Media session | AndroidX Media3 session (Android), MediaPlayer framework (iOS) |
| PDF (Android) | PdfBox-Android                                                 |
| PDF (iOS)     | PDFKit + Vision OCR fallback                                   |
| PDF (Desktop) | Apache PDFBox                                                  |
| OCR           | Tesseract4Android / Vision (iOS)                               |

## Project structure

```
composeApp/src/
├── commonMain/          # shared UI, ViewModels, domain, data
│   ├── domain/          # models (document, voice, preferences), repository interfaces, use cases, parsers
│   ├── data/            # SQLDelight, repository implementations, preferences
│   ├── ui/              # Compose screens and components
│   └── common/
│       ├── playback/    # PlaybackController, sleep timer
│       └── platform/    # TTS engine interfaces, TtsQueue, FileReader, OCR, sharing, review, logging
├── jvmAndAndroidMain/   # java.io code shared by Android and Desktop: downloads, model repositories, WAV
├── androidMain/         # Android actuals: sherpa-onnx engines, media session, OCR, PDF
├── androidRustore/      # RuStore flavor: in-app review and updates via RuStore SDK
├── androidPlay/         # Google Play flavor: in-app review and updates via Play Core
├── iosMain/             # iOS actuals: Now Playing, audio session
├── jvmMain/             # Desktop actuals: sherpa-onnx JVM engines, audio, file dialogs, app data dir
├── commonTest/          # unit tests for pure logic (parsers, preferences, voices)
└── jvmTest/             # Koin module verification

iosApp/iosApp/           # Swift: IosSherpaEngine, IosSupertonicEngine, SherpaOnnxTtsBridge,
                         # PdfTextExtractor, IosOcrEngine, IosFileDownloader, IosTarExtractor
```