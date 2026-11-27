# BharatVoice AI — Your Voice, Your Access, Your Independence

BharatVoice AI is a voice-first Android accessibility prototype (Kotlin + Jetpack Compose) designed for Indian senior citizens (ages 60–75), regional-language speakers, and users with visual or motor difficulties. It launches directly into a calm, Apple-inspired Home screen with **no login, no authentication, no cloud backend, and zero required API keys**.

## Key Features

- **5 Indian Languages**: Hindi, Bengali, Tamil, Marathi, and Hinglish — switchable via the header picker or by voice (`"Hindi mein baat karo"`, `"Bangla mein baat karo"`, `"Tamil mein baat karo"`, `"Marathi mein baat karo"`, `"Hinglish mein baat karo"`).
- **Local Transcript Normalization & Rule-Based Intent Engine**: Normalizes Indian accent and phonetic variations (`WhatsApp`/`Watsap`/`Bhatsap`, `Message`/`Mesaj`, `Bank`/`Baink`, `Dawai`/`Dawa`) locally before recognizing intents.
- **Deterministic Voice State Machine**: `IDLE → LISTENING → PROCESSING → CLARIFICATION → CONFIRMATION → EXECUTING → COMPLETED`, plus `LOW_CONFIDENCE`, `MICROPHONE_ERROR`, and `CANCELLED`.
- **Feature A — Simulated WhatsApp Messaging**: Resolves contact ambiguity (`Ramesh Sharma` vs `Ramesh Kumar`), confirms recipient & message via a high-contrast yellow confirmation card (`Haan, Bhejein` / `Nahi, Radd Karein`), and never executes without explicit confirmation. Entirely local simulation — no real messages are sent.
- **Feature B — Scam Shield (Local SMS Analysis)**: Simulates a realistic SBI PAN KYC phishing SMS, identifies 3 warning indicators (urgent threat, suspicious shortened link, OTP request), and avoids falsely classifying normal bank debit alerts as scams.
- **Feature C — Simulated Call-Analysis Prototype**: Dedicated screen analyzing a preloaded CBI "digital arrest" scam transcript across multiple corroborating dimensions (impersonation, coercion, OTP request), triggering voice warning + vibration, with a large **End Demo Call** button.
- **Feature D — Noise & Error Recovery**: Blocks execution whenever speech confidence is below `0.60`, shows an orange warning, speaks `"Aawaz saaf nahi aayi. Kripya dobara boliye."`, and provides large-font text input + preset command chips when microphone access is unavailable.

## Project Structure

- `app/src/main/java/com/bharatvoice/ai/` — Feature-oriented Android app (`core`, `data`, `domain`, `feature`, `service`)
- `app/src/test/java/com/bharatvoice/ai/` — Unit tests & Robolectric Jetpack Compose UI tests
- `web-demo/` — Companion React + TypeScript browser demo mirroring every Android workflow
- `Dockerfile` & `docker-compose.yml` — Zero-configuration Docker deployment on port `3000`

## Running the Android App

1. Open the project in Android Studio (or build via Gradle):
   ```bash
   gradle :app:assembleDebug
   ```
2. Run unit tests and Robolectric Compose UI tests:
   ```bash
   gradle :app:testDebugUnitTest
   ```
3. Launch the app — it opens directly into the BharatVoice AI Home screen with no sign-in required.

## Running the Docker Browser Demo (Port 3000)

No `.env` file or API keys are required. From the repository root:

```bash
docker compose up --build
```

Then open:

```text
http://localhost:3000
```

## Environment Variables (Optional)

See `.env.example`:

```dotenv
APP_MODE=demo
API_BASE_URL=
AI_API_KEY=
SPEECH_PROVIDER=mock
```
