# Kashta-Kala 🪵

A native Android app for carpenters — browse furniture designs, estimate material costs, generate price quotes, and showcase finished work.

## Features

- **Design Catalog** — 24 furniture designs in a filterable 2-column grid with favourite toggle
- **Material Estimator** — Real-time cost preview for 5 wood types with configurable labor days
- **Price Quote Generator** — Itemized breakdown saved to local Room DB with delete support
- **Quote History** — Live list from Room DB; swipe-to-delete with confirmation dialog
- **My Portfolio** — Camera capture + gallery picker; persisted locally with Room DB
- **AI Design Advisor** — Powered by Gemini 1.5 Flash; describe a furniture idea and get expert suggestions

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM |
| Local DB | Room (offline-first) |
| Navigation | Navigation Compose |
| Images | Coil |
| AI | Google Generative AI SDK (Gemini 1.5 Flash) |

## Setup

1. Clone the repo
2. Get a free Gemini API key at https://aistudio.google.com
3. Create `local.properties` in the project root (already gitignored):
   ```
   sdk.dir=/path/to/Android/Sdk
   GEMINI_API_KEY=your_key_here
   ```
4. Run `./gradlew assembleDebug`

## Build

```bash
./gradlew assembleDebug       # Debug APK
./gradlew assembleRelease     # Release APK
```
