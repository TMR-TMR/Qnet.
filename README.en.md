<div align="center">
  <img src="docs/assets/qnet-cover.png" alt="Qnet — Private AI. One conversation." width="100%" />
  <h1>Qnet — local AI in one chat</h1>
  <p><a href="README.md">Русская версия</a> · <a href="README.en.md">English version</a></p>
  <p><strong>A local-first Android client for models that run on your device.</strong><br />
    Chat, local models, documents, image understanding, and opt-in tools in one conversation.
  </p>
  <p>
    <a href="https://github.com/TMR-TMR/Qnet./actions/workflows/android.yml"><img alt="Android CI" src="https://github.com/TMR-TMR/Qnet./actions/workflows/android.yml/badge.svg?branch=main" /></a>
    <img alt="Android 8.1+" src="https://img.shields.io/badge/Android-8.1%2B-3DDC84?logo=android&logoColor=white" />
    <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white" />
    <img alt="Preview" src="https://img.shields.io/badge/status-preview-E8B77C" />
  </p>
</div>

> **Status:** early preview. Qnet has a single chat with streaming local generation, model download/import, Qualcomm GenieX runtime support, vision-language image understanding, text-oriented documents, and opt-in web lookup. Local media generation, image editing, voice features, and Android assistant integration are not shipped. The app does not claim these features work when their engines are absent.

## What works in this preview

| Capability | Status |
|---|---|
| Streaming chat | Available with a compatible installed model |
| Model library | Search public Hugging Face GGUF repos, choose a file/quantization, download in-app, or import GGUF/ZIP |
| Runtime | GenieX: GGUF through llama.cpp; Qualcomm AI Engine Direct for compatible AI Hub bundles |
| Snapdragon acceleration | Hexagon/QNN is available only when the device, runtime, and model bundle are compatible |
| Images | Attach an image and ask a compatible local vision-language model about it |
| Documents | Create/edit text; import TXT, Markdown, CSV, JSON, XML, and text-based PDFs; export Markdown or create a new PDF from edited text |
| Chat history and themes | Multiple conversations persist locally; choose Glass, Warm, or Midnight |
| Throughput | Displays measured token callback rate during generation; it is not a hardware benchmark |
| Model routing | A limited heuristic can switch a complex prompt to a larger installed model when its identifier exposes a parameter count; no automatic downloads or quality guarantee |
| Web lookup | DuckDuckGo is opt-in in Settings; returned links are shown in chat |
| Image editing, media generation, voice, Android Assistant | Not implemented in this preview |

## Design

Qnet uses an original dark interface with restrained translucent surfaces, mint accents, and subtle motion. The cover image is included in `docs/assets/`.

## Build

1. Open the project in Android Studio with JDK 17 or newer.
2. Build the two debug preview variants:

   ```bash
   ./gradlew assembleSnapdragonDebug assembleCompatCpuDebug
   ```

3. APKs are written under `app/build/outputs/apk/snapdragon/debug/` and `app/build/outputs/apk/compatCpu/debug/`. They are debug-signed and intended for testing, not production distribution.
4. Open Qnet → Settings → search for a public model or import a `.gguf` / `.zip` file.

Minimum Android version is API 27 (Android 8.1). Model weights are not bundled in the APK. The Snapdragon variant includes the full GenieX runtime. `compatCpu` is CPU-only, excludes QNN/Hexagon, and targets compatible Snapdragon ARM64 devices; it is not a promise of support for every ARM64 phone.

## Qualcomm / QNN

Qnet uses Qualcomm's Android GenieX SDK (`com.qualcomm.qti:geniex-android`). GGUF models use the llama.cpp backend; Qualcomm AI Hub bundles are device-specific and are not interchangeable with generic GGUF files. NPU execution requires a supported Snapdragon SoC and a compatible bundle built for that chipset.

- [GenieX Android installation and requirements](https://geniex.aihub.qualcomm.com/en/run/android/install)
- [GenieX Android quickstart](https://geniex.aihub.qualcomm.com/en/run/android/quickstart)
- [Android API reference](https://geniex.aihub.qualcomm.com/en/run/android/api-reference)
- [Qualcomm AI Engine Direct / QNN](https://www.qualcomm.com/developer/software/qualcomm-ai-engine-direct-sdk)

## Privacy and network use

- Text generation and supported image analysis run through an installed local model.
- Chat history is stored in app-local storage; Qnet does not send it to a Qnet server.
- Model downloads contact the selected source and may expose ordinary network metadata to that source.
- Web lookup is off by default. When enabled, the search query is sent to DuckDuckGo; returned snippets are passed to the local model as reference material.
- Do not commit private model files, access tokens, documents, or credentials to this repository.

## Current limitations

- GenieX native runtime support is ARM64; NPU/QNN depends on the exact Snapdragon device and model bundle.
- Some AI Hub models require a compatible SoC ID, such as `SM8750` or `SM8850`.
- PDFs are edited as extracted text. Export creates a new text-based PDF; the source layout, figures, and formatting are not round-tripped.
- Gated Hugging Face repositories that require authentication are not supported.
- The model router uses simple text signals and names with parameter counts; it does not reason about quality and does not download a stronger model when none is installed.
- Image editing, image/music/video generation, speech input/output, live voice mode, and Android default-assistant role are not implemented.

## Contributing and license

The repository is public, but no project license has been declared. Until a `LICENSE` file is added, do not assume the code is licensed for reuse. GenieX, PDFBox, and other third-party components remain subject to their own licenses.
