# Third-party notices

TextLector is licensed under the Apache License 2.0 (see [LICENSE](LICENSE)).
It is built on the open-source libraries and models listed below; each keeps its own license.
This list is provided in good faith and is not legal advice. If you notice a mistake, please open an issue.

## Speech engines

| Component | License | Notes |
|---|---|---|
| [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) | Apache-2.0 | Android AAR, iOS xcframework, desktop JVM library |
| [ONNX Runtime](https://github.com/microsoft/onnxruntime) | MIT | bundled inside sherpa-onnx |
| [eSpeak NG](https://github.com/espeak-ng/espeak-ng) | GPL-3.0-or-later | bundled inside sherpa-onnx (phonemizer for Piper voices); `espeak-ng-data` is downloaded with the first Piper voice |

Because eSpeak NG is GPL-3.0-or-later, the distributed app binaries that include it are provided under terms compatible with the GPL; the complete source code of TextLector is available in this repository.

## Voice models (downloaded on demand, not bundled)

### Supertonic 3

- Model: Supertonic 3 by Supertone Inc., downloaded from a Hugging Face mirror of [Supertone/supertonic-3](https://huggingface.co/Supertone/supertonic-3).
- License: **BigScience Open RAIL-M**. The license contains use-based restrictions (Attachment A) — among others, the model must not be used to impersonate a person, to deceive, or to harm others. By downloading and using the Supertonic voice in TextLector you agree to these restrictions.
- Supertonic code: MIT.

### Piper voices

Piper voices are trained by the [Piper](https://github.com/rhasspy/piper) project and contributors and downloaded from Hugging Face.
**Each voice has its own license, set by the dataset its speaker recorded** — see the `MODEL_CARD` of every voice below.

| Voice | License |
|---|---|
| ru_RU-ruslan-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/ru/ru_RU/ruslan/medium/MODEL_CARD) |
| ru_RU-irina-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/ru/ru_RU/irina/medium/MODEL_CARD) |
| en_US-ryan-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/en/en_US/ryan/medium/MODEL_CARD) |
| en_US-lessac-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/en/en_US/lessac/medium/MODEL_CARD) |
| de_DE-thorsten-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/de/de_DE/thorsten/medium/MODEL_CARD) |
| de_DE-kerstin-low | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/de/de_DE/kerstin/low/MODEL_CARD) |
| fr_FR-tom-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/fr/fr_FR/tom/medium/MODEL_CARD) |
| fr_FR-siwis-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/fr/fr_FR/siwis/medium/MODEL_CARD) |
| es_ES-davefx-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/es/es_ES/davefx/medium/MODEL_CARD) |
| es_AR-daniela-high | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/es/es_AR/daniela/high/MODEL_CARD) |
| it_IT-riccardo-x_low | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/it/it_IT/riccardo/x_low/MODEL_CARD) |
| it_IT-paola-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/it/it_IT/paola/medium/MODEL_CARD) |
| pl_PL-darkman-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/pl/pl_PL/darkman/medium/MODEL_CARD) |
| pl_PL-gosia-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/pl/pl_PL/gosia/medium/MODEL_CARD) |
| pt_BR-faber-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/pt/pt_BR/faber/medium/MODEL_CARD) |
| nl_BE-rdh-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/nl/nl_BE/rdh/medium/MODEL_CARD) |
| nl_BE-nathalie-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/nl/nl_BE/nathalie/medium/MODEL_CARD) |
| uk_UA-lada-x_low | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/uk/uk_UA/lada/x_low/MODEL_CARD) |
| cs_CZ-jirka-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/cs/cs_CZ/jirka/medium/MODEL_CARD) |
| sk_SK-lili-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/sk/sk_SK/lili/medium/MODEL_CARD) |
| hu_HU-imre-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/hu/hu_HU/imre/medium/MODEL_CARD) |
| hu_HU-anna-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/hu/hu_HU/anna/medium/MODEL_CARD) |
| ro_RO-mihai-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/ro/ro_RO/mihai/medium/MODEL_CARD) |
| sv_SE-nst-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/sv/sv_SE/nst/medium/MODEL_CARD) |
| sv_SE-lisa-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/sv/sv_SE/lisa/medium/MODEL_CARD) |
| da_DK-talesyntese-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/da/da_DK/talesyntese/medium/MODEL_CARD) |
| fi_FI-harri-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/fi/fi_FI/harri/medium/MODEL_CARD) |
| el_GR-rapunzelina-low | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/el/el_GR/rapunzelina/low/MODEL_CARD) |
| tr_TR-dfki-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/tr/tr_TR/dfki/medium/MODEL_CARD) |
| ar_JO-kareem-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/ar/ar_JO/kareem/medium/MODEL_CARD) |
| hi_IN-pratham-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/hi/hi_IN/pratham/medium/MODEL_CARD) |
| hi_IN-priyamvada-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/hi/hi_IN/priyamvada/medium/MODEL_CARD) |
| lv_LV-aivars-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/lv/lv_LV/aivars/medium/MODEL_CARD) |
| sl_SI-artur-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/sl/sl_SI/artur/medium/MODEL_CARD) |
| vi_VN-vais1000-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/vi/vi_VN/vais1000/medium/MODEL_CARD) |
| id_ID-news_tts-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/id/id_ID/news_tts/medium/MODEL_CARD) |
| ka_GE-natia-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/ka/ka_GE/natia/medium/MODEL_CARD) |
| kk_KZ-iseke-x_low | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/kk/kk_KZ/iseke/x_low/MODEL_CARD) |
| kk_KZ-raya-x_low | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/kk/kk_KZ/raya/x_low/MODEL_CARD) |
| ca_ES-upc_pau-x_low | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/ca/ca_ES/upc_pau/x_low/MODEL_CARD) |
| ca_ES-upc_ona-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/ca/ca_ES/upc_ona/medium/MODEL_CARD) |
| is_IS-steinn-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/is/is_IS/steinn/medium/MODEL_CARD) |
| is_IS-salka-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/is/is_IS/salka/medium/MODEL_CARD) |
| fa_IR-amir-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/fa/fa_IR/amir/medium/MODEL_CARD) |
| ne_NP-chitwan-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/ne/ne_NP/chitwan/medium/MODEL_CARD) |
| sr_RS-serbski_institut-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/sr/sr_RS/serbski_institut/medium/MODEL_CARD) |
| sw_CD-lanfrica-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/sw/sw_CD/lanfrica/medium/MODEL_CARD) |
| cy_GB-gwryw_gogleddol-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/cy/cy_GB/gwryw_gogleddol/medium/MODEL_CARD) |
| lb_LU-marylux-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/lb/lb_LU/marylux/medium/MODEL_CARD) |
| no_NO-talesyntese-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/no/no_NO/talesyntese/medium/MODEL_CARD) |
| zh_CN-huayan-medium | [MODEL_CARD](https://huggingface.co/rhasspy/piper-voices/blob/main/zh/zh_CN/huayan/medium/MODEL_CARD) |

### OCR data

- Tesseract trained data ([tessdata](https://github.com/tesseract-ocr/tessdata_fast)), Apache-2.0 — downloaded on demand for camera import on Android.

## Libraries

| Library | License |
|---|---|
| Kotlin, kotlinx.coroutines, kotlinx.serialization, kotlinx-datetime | Apache-2.0 |
| Compose Multiplatform, Jetpack Compose, AndroidX (incl. Lifecycle, Navigation, Media3) | Apache-2.0 |
| [Koin](https://github.com/InsertKoinIO/koin) | Apache-2.0 |
| [SQLDelight](https://github.com/cashapp/sqldelight) | Apache-2.0 |
| [multiplatform-settings](https://github.com/russhwolf/multiplatform-settings) | Apache-2.0 |
| [Okio](https://github.com/square/okio) | Apache-2.0 |
| [Ktor](https://github.com/ktorio/ktor) | Apache-2.0 |
| [Ksoup](https://github.com/fleeksoft/ksoup) (portions derived from jsoup) | MIT |
| [kmp-zip](https://github.com/henrik242/kmp-zip) | MPL-2.0 |
| [uuid](https://github.com/benasher44/uuid) | MIT |
| [Apache Commons Compress](https://commons.apache.org/proper/commons-compress/) | Apache-2.0 |
| [Apache PDFBox](https://pdfbox.apache.org/) / [PdfBox-Android](https://github.com/TomRoush/PdfBox-Android) | Apache-2.0 |
| [Tesseract4Android](https://github.com/adaptech-cz/Tesseract4Android) (Tesseract, Leptonica) | Apache-2.0 / BSD-style |
| Firebase Crashlytics, Firebase Analytics (Android) | Apache-2.0 SDKs; service subject to Google's terms |
| RuStore Review SDK (`rustore` flavor) | RuStore terms of use |

The full license texts are available at the linked project pages.