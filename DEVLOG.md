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
