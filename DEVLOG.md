# Devlog

## 2026-12-18 – Step 1: skeleton runs in the emulator
- Configured the repo as a PICO Spatial project (`pico-cli project configure --platform spatial`).
- Scaffolded with `pico-cli project create --template planar` (Spatial SDK BOM 6.3.4, Kotlin, Compose + SpatialUI).
- Package `com.calmaid.spatial`. First `./gradlew assembleDebug` succeeds.
- Created a separate AVD `CalmAid_Emulator` (PICO Emulator 6.3.1), installed + launched the APK: empty planar window renders.
