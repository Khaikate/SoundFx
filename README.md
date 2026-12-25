# 🔊 SoundFX - Volume Boost & Equalizer for Android

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Platform">
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square" alt="License">
</p>

> *"From LumiSnow with love ❄️🌸"* — Dedicated with elegance to **Kamisato Ayaka** (Shirasagi Himegimi 🪭).

---

## ✨ Overview

**SoundFX** is a lightweight, modern, and high-performance Android audio enhancement application built entirely with **Jetpack Compose** and **Material Design 3**. It allows users to boost device volume beyond system limits (`0` to `+20 dB`), enhance bass frequencies, and switch between professional 5-band equalizer music presets in real time.

---

## 🚀 Key Features

- **🔊 Volume Booster**: Push audio output up to **+20 dB** using Android's native `LoudnessEnhancer` audio effect API.
- **🎛️ Bass Boost Control**: Dedicated hardware bass enhancer slider (0% – 100%) for deep, punchy low-end response.
- **🎵 Equalizer Music Presets**: Quick-switch presets optimized for different genres:
  - 🎸 **Rock**: Punchy drums & crisp guitar highs.
  - 🎤 **Pop**: Enhanced vocals and crisp mids.
  - 🔊 **Bass Boost (EDM)**: Heavy low-end sub-bass for electronic music.
  - 🎻 **Acoustic**: Warm, transparent, and natural tones.
  - 🎷 **Jazz & Soft**: Smooth mid-ranges and relaxing warmth.
  - 🎧 **Gaming & Cinema**: Spatial immersion and dynamic dialogue.
  - 🎵 **Normal**: Clean, flat original sound.
- **📊 5-Band Visualizer**: Interactive frequency bar chart (`60Hz`, `230Hz`, `910Hz`, `3.6kHz`, `14kHz`) reflecting active equalizer profiles.
- **🎨 Material 3 & Dynamic You**: Full support for system Light/Dark themes and Material You dynamic color palettes (Android 12+).
- **⚡ Foreground Service**: Keeps audio effects running smoothly in the background while listening to Spotify, YouTube Music, or local players.

---

## 🛠️ Architecture & Tech Stack

- **UI Framework**: Jetpack Compose, Material 3, Material Icons Extended, Animation APIs (`animateColorAsState`, `rememberInfiniteTransition`).
- **Concurrency**: Kotlin Coroutines & StateFlow (`FxStore`).
- **Audio Processing**: `android.media.audiofx` (`LoudnessEnhancer`, `BassBoost`, `Equalizer`).
- **Persistence**: `SharedPreferences` for seamless state restoration across app launches.

```
app/src/main/java/com/lumisnow/soundfx/
├── MainActivity.kt   # Jetpack Compose UI, sliders, visualizers, theme
├── FxService.kt      # Foreground service managing audio sessions
├── FxChain.kt        # AudioEffect wrapper (LoudnessEnhancer, BassBoost, EQ)
└── FxState.kt        # Reactive state management & SharedPreferences store
```

---

## 📋 Requirements

- **Android Studio**: Ladybug / Meerkat or newer.
- **JDK**: Version 17 – 21.
- **Min SDK**: API 26 (Android 8.0+)
- **Target / Compile SDK**: API 35 (Android 15)

---

## 📦 Build & Run

1. Clone or open the project folder in Android Studio.
2. Allow Gradle to sync dependencies.
3. Connect a physical Android device (emulators lack hardware audio effects).
4. Run the app or build via terminal:
   ```bash
   ./gradlew assembleDebug
   ```
   The APK will be located at `app/build/outputs/apk/debug/`.

---

## ⚠️ Important Notes

- **System-wide audio limitations**: Android restricts full system-wide audio interception without root access. SoundFX attaches to global session (`0`) and intercepts app sessions via `ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION` (supported by Spotify, VLC, and media players with built-in equalizer support).
- **Speaker Safety**: Boosting volume past recommended thresholds (+15dB to +20dB) for extended periods may cause audio clipping or distort hardware speakers. Use responsibly!

---

## 💖 Credits

- Code by **LumiSnow** + **Claude AI** (*vibe coding ✨*).
- Inspired with love by **Kamisato Ayaka** (`❄️🌸🪭`).

---

## 📄 License

Distributed under the **MIT License**. See `LICENSE` for more information.
