<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/header-dark.svg">
  <img alt="TextLector — free, offline text-to-speech reader" src="docs/assets/header-light.svg" width="100%">
</picture>

<br>
<br>

<a href="https://www.rustore.ru/catalog/app/com.nedmah.textlector"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/rustore-dark.svg"><img alt="Download from RuStore" src="docs/assets/rustore-light.svg" height="56"></picture></a>
&nbsp;&nbsp;
<a href="https://github.com/nedmah/TextLector/releases/latest"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/assets/github-dark.svg"><img alt="Download from GitHub" src="docs/assets/github-light.svg" height="56"></picture></a>

<br>
<br>

[![Latest release](https://img.shields.io/github/v/release/nedmah/TextLector?label=release)](https://github.com/nedmah/TextLector/releases/latest)
[![Offline](https://img.shields.io/badge/Offline-100%25-brightgreen)]()
[![GitHub downloads](https://img.shields.io/github/downloads/nedmah/TextLector/total?label=GitHub%20downloads)](https://github.com/nedmah/TextLector/releases)
[![License](https://img.shields.io/github/license/nedmah/TextLector)](LICENSE)
[![Stars](https://img.shields.io/github/stars/nedmah/TextLector?style=flat)](https://github.com/nedmah/TextLector/stargazers)

**Import a PDF, a book or a web page and listen to it with natural offline voices.**<br>
An open-source alternative to Speechify: no subscription, no account, no internet needed, nothing
leaves your device.

</div>

---

## Screenshots

<p align="center">
  <img src="screenshots/library.png" width="19%" alt="Library"/>
  <img src="screenshots/reader.png" width="19%" alt="Reader with the current paragraph highlighted"/>
  <img src="screenshots/reading-settings.png" width="19%" alt="Reading settings"/>
  <img src="screenshots/voices.png" width="19%" alt="Voices"/>
  <img src="screenshots/import.png" width="19%" alt="Import"/>
</p>

<details>
<summary><b>Demo videos</b></summary>

### Mobile

https://github.com/user-attachments/assets/0756bb22-88df-4ab7-adac-295487bf5d66

### Desktop

https://github.com/user-attachments/assets/0640d881-ff36-47c6-a53e-8826d8dea5d6

</details>

---

## Why TextLector

- **Free.** Every feature is free. No subscription, no trial, no ads.
- **Offline.** Voices run on your device. After a voice is downloaded, reading needs no internet at
  all.
- **Private.** No account and no server. Your documents never leave the device.
- **Open source.** The whole app is on GitHub under the Apache 2.0 license.

---

## Features

**Import anything you want to listen to**

- PDF, EPUB, FB2 (incl. `.fb2.zip`), TXT (UTF-8, UTF-16, windows-1251)
- Web pages by link, a photo of a page (OCR), or pasted text
- Share a file, a link or text to TextLector from another app (Android)

**Natural offline voices**

- Pick a reading language, then a voice for it; the choice is remembered per language
- Listen to a sample of every voice before downloading it
- System voices (Android, iOS), **Piper** (51 neural voices in 37 languages, 28–114 MB each) and
  **Supertonic** (one ~145 MB model, 31 languages, 10 voices)

**Comfortable listening**

- The current paragraph is highlighted and the text follows the voice
- Tap a paragraph to read from there, long-press to copy or share it
- Background playback with controls on the lock screen, in the notification and on headphones
- Sleep timer: 15–60 minutes or until the end of the paragraph
- Quick settings right in the player: speed (0.5×–2× in 0.05 steps), font size, pause between
  paragraphs, follow the text

**Your library**

- Reading progress saved for every document, favorites, sorting, rename and delete
- System, light and dark theme
- Downloaded voices with their sizes, delete what you don't need

**Desktop app** for macOS and Windows with a layout for wide windows. System voices and camera
import are not available on desktop; Piper is the default voice there.

---

## Download

| Platform              | Where                                                                                                                                                |
|-----------------------|------------------------------------------------------------------------------------------------------------------------------------------------------|
| Android               | [RuStore](https://www.rustore.ru/catalog/app/com.nedmah.textlector) · APK on [GitHub Releases](https://github.com/nedmah/TextLector/releases/latest) |
| macOS (Apple Silicon) | `.dmg` on [GitHub Releases](https://github.com/nedmah/TextLector/releases/latest)                                                                    |
| Windows (x64)         | `.msi` on [GitHub Releases](https://github.com/nedmah/TextLector/releases/latest)                                                                    |
| iOS                   | build from source, see [Building](docs/BUILDING.md#ios)                                                                                              |

The desktop builds are not signed, so the system warns you on the first launch:

- **macOS:** open the app once, then go to *System Settings → Privacy & Security* and click **Open
  Anyway**.
- **Windows:** if SmartScreen appears, click **More info → Run anyway**.

---

## Privacy

- Documents, reading progress and settings stay on the device. There is no account and no server.
- The network is used only to download voices and to open a web page you asked to import.
- The Android app sends anonymous crash reports and basic usage statistics via Firebase, never your
  documents, their names or addresses.

Details: [PRIVACY.md](PRIVACY.md).

---

## Roadmap

- [x] PDF, EPUB, FB2, TXT, web page, camera (OCR) and pasted text import
- [x] System, Piper and Supertonic voices; 37 languages; voice samples
- [x] Background playback (Android media session, iOS Now Playing)
- [x] Desktop app (macOS, Windows)
- [x] Sleep timer and quick reading settings in the player
- [x] Share files, links and text to TextLector (Android)
- [ ] Share to TextLector on iOS
- [ ] Headings, lists and images from EPUB, FB2 and Markdown; table of contents
- [ ] Pronunciation dictionary
- [ ] Desktop: drag & drop import, keyboard shortcuts, OCR for scanned PDFs

---

## For developers

TextLector is built with Kotlin Multiplatform and Compose Multiplatform: one codebase for Android,
iOS and desktop.

- [Building](docs/BUILDING.md): setup, Android flavors, iOS, desktop installers
- [Architecture](docs/ARCHITECTURE.md): TTS engines, playback, tech stack, project structure

Bug reports and ideas are welcome in [Issues](https://github.com/nedmah/TextLector/issues).

---

## Credits

TextLector stands on the shoulders of these projects:

- [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) — on-device speech synthesis (ONNX Runtime,
  eSpeak NG)
- [Piper](https://github.com/rhasspy/piper) — neural voices
- [Supertonic](https://github.com/supertone-inc/supertonic) — multilingual neural TTS model
- [Tesseract4Android](https://github.com/adaptech-cz/Tesseract4Android) — text recognition on
  Android
- [PdfBox-Android](https://github.com/TomRoush/PdfBox-Android)
  and [Apache PDFBox](https://pdfbox.apache.org/) — PDF text
- [Ksoup](https://github.com/fleeksoft/ksoup) — web page parsing

---

## License

The source code is licensed under the [Apache License 2.0](LICENSE).
The TextLector name and logo are not covered by this license.

Third-party libraries and voice models are distributed under their own licenses,
see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).