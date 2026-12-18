"""Pre-records every spoken line of CalmAid Spatial as small offline voice clips.

Why: the app reads each step aloud. Android TextToSpeech is used when the headset has an
engine; the PICO emulator image has none, so the app falls back to these clips.
Voice: Kokoro (local, offline, Apache-2.0 model), voice af_heart, speed 0.95.

Usage (with the Kokoro venv python):
  python tools/generate-voice.py <path-to-kokoro-dir>
Writes app/src/main/assets/voice/<id>.ogg and voice/index.json ({utterance: file}).
Needs ffmpeg on PATH.
"""
import hashlib
import json
import subprocess
import sys
import tempfile
from pathlib import Path

import soundfile as sf
from kokoro_onnx import Kokoro

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "app" / "src" / "main" / "assets"
OUT = ASSETS / "voice"

# Spoken lines that are not protocol nodes. Keep in sync with
# engine/GuideEngine.kt (CPR_STEP) and ui/CprCoach.kt (ENCOURAGE); VoiceIndexTest checks it.
EXTRA = [
    "Push hard and fast in the center of the chest. Two hands, arms straight, 5–6 cm deep. Follow the beat. Do not stop.",
    "Push hard and fast in the center of the chest. One or two hands, about 5 cm deep (a third of the chest). Follow the beat.",
    "Push with two fingers in the center of the chest. About 4 cm deep, baby on a firm surface. Follow the beat. Do not stop.",
    "Keep going. You are doing great.",
    "Push hard and fast. Follow the beat.",
    "Let the chest come all the way up.",
    "If someone can help, switch every two minutes.",
]


def utterances():
    p = json.loads((ASSETS / "protocols.json").read_text(encoding="utf-8"))
    nodes = list(p["nodes"].values())
    for overrides in p["ageOverrides"].values():
        nodes += list(overrides.values())
    lines = []
    for n in nodes:
        if "text" in n:
            lines.append(" ".join(x for x in (n["text"], n.get("detail")) if x))
    lines += EXTRA
    return sorted(set(lines))


def spoken(text: str) -> str:
    # Read "112 / 911" as "112 or 911", and "5–6 cm" as a range.
    return text.replace(" / ", " or ").replace("–", " to ").replace("cm", "centimeters")


def main():
    kokoro_dir = Path(sys.argv[1])
    kokoro = Kokoro(str(kokoro_dir / "kokoro-v1.0.onnx"), str(kokoro_dir / "voices-v1.0.bin"))
    OUT.mkdir(parents=True, exist_ok=True)
    index = {}
    lines = utterances()
    with tempfile.TemporaryDirectory() as tmp:
        for i, line in enumerate(lines, 1):
            name = hashlib.sha1(line.encode("utf-8")).hexdigest()[:12] + ".ogg"
            index[line] = name
            dest = OUT / name
            if dest.exists():
                continue
            samples, rate = kokoro.create(spoken(line), voice="af_heart", speed=0.95, lang="en-us")
            wav = Path(tmp) / "line.wav"
            sf.write(wav, samples, rate)
            subprocess.run(
                ["ffmpeg", "-loglevel", "error", "-y", "-i", str(wav), "-ac", "1", "-c:a", "libvorbis", "-q:a", "3", str(dest)],
                check=True,
            )
            print(f"[{i}/{len(lines)}] {name}  {len(samples) / rate:.1f}s  {line[:60]}")
    for stale in OUT.glob("*.ogg"):
        if stale.name not in index.values():
            stale.unlink()
    (OUT / "index.json").write_text(json.dumps(index, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"{len(index)} clips, index written")


if __name__ == "__main__":
    main()
