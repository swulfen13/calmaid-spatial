# Devlog

## 2026-12-18 – Step 1: skeleton runs in the emulator
- Configured the repo as a PICO Spatial project (`pico-cli project configure --platform spatial`).
- Scaffolded with `pico-cli project create --template planar` (Spatial SDK BOM 6.3.4, Kotlin, Compose + SpatialUI).
- Package `com.calmaid.spatial`. First `./gradlew assembleDebug` succeeds.
- Created a separate AVD `CalmAid_Emulator` (PICO Emulator 6.3.1), installed + launched the APK: empty planar window renders.

## 2026-12-18 – Steps 2 + 3: emergency panel and step-by-step guide
- `tools/export-protocols.mjs` exports CalmAid's reviewed protocols (`src/engine/protocols.ts`) unchanged to `assets/protocols.json` (70 nodes + child/baby overrides). No content was rewritten for the port.
- Kotlin port of the offline engine (`engine/GuideEngine.kt` ← `localEngine.ts`): max. 2 yes/no questions, then one action per view, back navigation.
- Panel: always-visible red banner ("Call 112 / your local number first" + "Not breathing? Start CPR"), 9 quick tiles (urgent ones outlined), Adult/Child/Baby switch, original disclaimer.
- Guide view: question / action / done screens, call reminder, countdown timers (20 min cooling, 10 min pressure), CPR coach with 110 bpm metronome, pulse and push counter.
- TTS via Android TextToSpeech. Finding: the PICO emulator image has **no TTS engine** (`pm query-services -a android.intent.action.TTS_SERVICE` → none), so speech is skipped there. Added the Android 11 `<queries>` entry so real devices can bind their engine.
- JVM tests port the original safety checks (links valid, ≤ 2 questions, safe end, CPR path, no belly thrusts on babies): 5/5 pass.
- Verified in the emulator via `pico-cli interact` (Unconscious → No → No → call → AED → CPR beat running; Burn → 20 min timer).

## 2026-12-18 – Offline voice for every step
- `tools/generate-voice.py` pre-records all 89 spoken lines (protocol steps, CPR coaching, encouragement) with Kokoro (local, offline), stored as OGG in `assets/voice` (3.3 MB) with an `index.json`.
- `Speech.kt` plays the recorded clip first and only falls back to Android TTS for unknown lines. Works in the emulator, which has no TTS engine (logcat: MediaPlayer started with USAGE_ASSISTANCE_ACCESSIBILITY).
- `VoiceIndexTest` fails if a protocol line has no clip (6/6 tests pass).

## Step 4 – 3D CPR trainer (2026-12-18)
- Practice mannequin built from primitives (ECS `ModelEntity`), tilted toward the user, rendered with real depth inside the panel via `SpatialView`.
- Red hand marker on the lower half of the breastbone, pulse ring driven by the 110 / min metronome, chest compresses on every push.
- Push by tapping the chest (controller ray / pinch, `detectSpatialTapGesture`) or the Push button; push counter and rate feedback (faster / slower / good rhythm).
- Tried a separate volumetric window first: the system placed it exactly on top of the panel, so one always hid the other. Embedding the 3D view in the panel is simpler and never occludes.
- Tested in the emulator: open trainer, start beat, pushes counted, close trainer returns home. Screenshot: docs/screenshots/03-cpr-trainer.png

## Step 5 – Learn mode light (2026-12-18)
- "Learn first aid" on the home panel: five exercises taken unchanged from CalmAid `src/learn` (path.ts unit 1, lessons.ts CPR quiz):
  1. The chain of survival (put steps in order)
  2. Myth or fact? CPR
  3. CPR quiz (3 questions)
  4. Where do your hands go? – tap the right spot on the 3D mannequin (white spots on the body, or pick from the list)
  5. Rhythm challenge – 30 s of pushes on the 3D mannequin, goal 60% at 100–120 / min, optional metronome
- Progress check marks per session. Unit tests for order logic, rhythm window and spot ids (LearnTest, 4 tests).
- Tested all five in the emulator. Screenshots: docs/screenshots/04-learn.png, 05-learn-tap-spot.png
