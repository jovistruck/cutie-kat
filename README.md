# Furrballs 🐾

Furrballs is a cozy, offline-friendly interactive virtual cat game for Android built with **Jetpack Compose**. It features procedural cat animations, synthesized cozy audio, **Pet Mode**, **Cat TV Lounge**, **142+ hidden secrets**, **7 rotating seasonal themes**, and **18 languages**.

![Furrballs](app/src/main/res/drawable/ic_launcher_foreground.xml)

---

## ✨ Features

### 🐱 Pet Mode & 5 Interactive Rooms
- **7 Expressive Cats**:
  - **Sunny** — Playful Orange Tabby (tiger stripe pattern)
  - **Mochi** — Sweet Honey & Cream (golden caramel pattern)
  - **Oreo** — Curious Tuxedo Cat (jet obsidian pattern)
  - **Biscuit** — Cozy Cinnamon Swirl (espresso swirl pattern)
  - **Luna** — Silver Mist Tabby (grey face & slate stripes)
  - **Peaches** — Fluffy Strawberry Cat (rose berry pattern)
  - **Lucy** — Pure White Fur (soft white face with a blue right eye and green left eye)
- **5 Cozy Japanese-Inspired Rooms**:
  - **Cozy Living Room** (Relaxation Lounge)
  - **Sunny Bedroom** (Sleep & Dream Events)
  - **Garden Sunroom** (Bug Hunting & Rain)
  - **Royal Cat Palace** (Achievements & Trophies)
  - **Outdoor Catio Playroom** (Skyway Tubes & Stargazing)
- **Play, Care, and Hide & Seek**: Enjoy petting, kneading, Kitty Loaf, rolling, purring, feather play, laser chase, cardboard box train rides, cat tree climbing, milk and fish feeding, shower, toilet, and nap care, plus interactive Hide & Seek.

### 🔮 Secrets Journal & Live OTA Secrets
- **142+ Built-In Secrets** across 6 rarity tiers (from Common to prismatic Mythical) with spoiler-safe filtering, timestamped records, collectible stickers, and unlockable costumes.
- **Live OTA Secrets & Seasonal Themes**: Lightweight read-only HTTPS sync for newly published secrets (`live-secrets` branch) and 7 rotating seasonal themes (Spring, Sakura Flower, Hot Summer, Romantic Autumn, Spooky Halloween, Snowy Winter, and Christmas).

### 📺 Cat TV Lounge
- **4 Animated Channels**: Bird & Tree Window, Coral Reef Aquarium, Mouse Kitchen Floor, and Butterfly Meadow.
- **Interactive TV Antics**: Watch your cat step on the remote, peek behind the TV, slap the screen, chatter happily, or knock the TV down before it rights itself.

### 🌍 18 Languages & Privacy-First Design
- Full UI and secret localization across 18 languages (`en`, `zh-CN`, `hi`, `es`, `ar`, `pt-BR`, `ru`, `ja`, `ko`, `fr`, `de`, `id`, `tr`, `vi`, `th`, `it`, `pl`, `nl`), including Arabic RTL support.
- **Zero ads, zero in-app purchases, and zero analytics or tracking** — see [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

---

## 🛠️ Tech Stack & Requirements

- **Language**: Kotlin 2.2+
- **UI Framework**: Android Jetpack Compose (BOM 2026.02.01)
- **Minimum SDK**: Android API 24 (Nougat)
- **Target SDK**: Android API 36
- **Build System**: Gradle with Kotlin DSL

---

## 🚀 Building & Publishing

1. Clone the repository:
   ```bash
   git clone https://github.com/jovistruck/furrballs.git
   ```
2. Open the project in **Android Studio**, allow Gradle to sync, and run the app on a device or emulator.
3. For Google Play Store release signing, build verification, and submission assets, see [PLAY_STORE_RELEASE_GUIDE.md](PLAY_STORE_RELEASE_GUIDE.md) and [PLAY_STORE_LISTING.md](store_assets/PLAY_STORE_LISTING.md).
