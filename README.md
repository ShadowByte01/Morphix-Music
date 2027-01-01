<div align="center">

<img src="assets/readme/logo.png" alt="Morphix app icon" width="180" />

# Morphix

A minimalist, hand-drawn sketch-themed music player for Android.

<img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-111111?style=for-the-badge&logo=kotlin&logoColor=white" />
<img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack_Compose-111111?style=for-the-badge&logo=jetpackcompose&logoColor=white" />
<img alt="C++" src="https://img.shields.io/badge/C++-111111?style=for-the-badge&logo=cplusplus&logoColor=white" />
<img alt="Go" src="https://img.shields.io/badge/Go-111111?style=for-the-badge&logo=go&logoColor=white" />

[![Latest release](https://img.shields.io/github/v/release/ShadowByte01/Morphix-Music?style=for-the-badge&labelColor=111111)](https://github.com/ShadowByte01/Morphix-Music/releases/latest)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-111111?style=for-the-badge)](LICENSE)
[![Downloads](https://img.shields.io/github/downloads/ShadowByte01/Morphix-Music/total?style=for-the-badge&labelColor=111111)](https://github.com/ShadowByte01/Morphix-Music/releases)

[**Features**](#features) · [**Download**](#download) · [**Build**](#build) · [**What’s inside**](#inside) · [**Credits**](#credits)

<img src="Banner.png" alt="Morphix Music banner" width="100%" />

</div>

---

<a id="features"></a>
<p align="center">
  <img src="assets/readme/title-list.svg" alt="Features" width="100%" />
</p>

<table>
<tr>
<td width="50%" valign="top">

#### Playback

- Search, browse and play music from YouTube Music.
- Gapless playback and crossfade.
- Automix transitions between tracks.
- Offline downloads and local music.
- Playback speed, skip silence and sleep timer.
- Equalizer and bit-perfect USB output.

</td>
<td width="50%" valign="top">

#### Experience

- Hand-drawn Sketch UI in Patrick Hand.
- Full-colour artwork and animated canvas.
- Word-synced lyrics.
- Listen Together.
- Spotify and Discord integration.
- Last.fm and ListenBrainz scrobbling, plus proxy support.

</td>
</tr>
</table>

---

<a id="download"></a>
<p align="center">
  <img src="assets/readme/title-get.svg" alt="Download" width="100%" />
</p>

<div align="center">

<a href="https://github.com/ShadowByte01/Morphix-Music/releases/latest"><img src="https://cdn.jsdelivr.net/gh/JMcrafter26/badges@main/src/assets/supported/android/cozy.svg" alt="Download for Android" height="55" /></a>

Grab the latest signed APK from the [Releases](https://github.com/ShadowByte01/Morphix-Music/releases) page. Sideloading requires enabling "Install unknown apps" for whichever app you download it with.

</div>

---

<a id="build"></a>
<p align="center">
  <img src="assets/readme/title-build.svg" alt="Build it yourself" width="100%" />
</p>

Check the [prerequisites](#prerequisites) before you start.

### Debug Build

```bash
./gradlew :app:assembleProdDebug -Pmorphix.bundleWear=false
```

### Signed Release Build

1. Copy `keystore.properties.example` to `keystore.properties`.
2. Generate or supply your own signing keystore and fill in `keystore.properties` (never commit `.jks`, `.keystore`, or `keystore.properties`).
3. Run:

```bash
./gradlew :app:assembleProdRelease -Pmorphix.bundleWear=false
```

On Windows PowerShell, quote the Gradle property flag:

```powershell
.\gradlew.bat :app:assembleProdRelease "-Pmorphix.bundleWear=false"
```

### GitHub Actions Secrets (Optional)

The release workflow (`.github/workflows/android.yml`) is configured for manual dispatch (`workflow_dispatch`) so pushing to `main` will not fail before secrets are added. To build signed APKs in Actions, add:

- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`
- Optional: `LASTFM_API_KEY`, `LASTFM_SECRET`, `LISTEN_TOGETHER_SERVER`, `ADDON_AUTH_SERVER`

<a id="prerequisites"></a>

### Prerequisites

- **JDK 17 or 21**
- **Android SDK** (compileSdk 37) and **NDK `27.1.12297006`**
- Optional: `local.properties` pointing to your `sdk.dir` (and optional keys such as `LASTFM_API_KEY`, `LASTFM_SECRET`, `LISTEN_TOGETHER_SERVER`, `ADDON_AUTH_SERVER`, or `MORPHIX_RELEASE_REPO`).

---

<a id="inside"></a>
<p align="center">
  <img src="assets/readme/title-features.svg" alt="What's inside" width="100%" />
</p>

<p align="center">
  <img src="assets/readme/features.svg" alt="Sketch UI, full-colour artwork, redesigned player, liked songs and history, listening board, in-app updater" width="100%" />
</p>

> [!NOTE]
> Morphix is developed and managed by **Abhinit Kumar** ([ShadowByte01](https://github.com/ShadowByte01)) under **Xentara**. The **UI**, **Sketch UI Design System** (`Light` paper / `Dark` blackboard), **Now Playing Player**, **Persistent Liked Songs System**, **Timestamped Listening History System**, **Whiteboard/Blackboard Listening Experience Board**, **Automatic Onboarding Name Restore**, **Official Morphix Brand Assets**, and **Connected GitHub In-App Updater** are all designed and maintained by Abhinit Kumar, built on top of the open-source audio and streaming baseline of [BitChord](https://github.com/TeamBitChord/BitChord) by Kushagra Singh.

### Repository structure

```text
app/            Android phone application
shared/         Shared Kotlin Multiplatform logic & data layer
sharedUi/       Shared Compose UI, Sketch UI theme, and Compose resources
tv/             Android TV module
wearos/         Wear OS module
native/         Third-party native notes & audio references
backend/        Go backend service for Listen Together
Morphix-brand/  Official Morphix logos, icons, and banner assets
LICENSES/       Bundled font and native library licenses
docs/           Additional feature documentation
```

---

<a id="credits"></a>

## Credits and license

Morphix is developed and maintained by **Abhinit Kumar** ([ShadowByte01](https://github.com/ShadowByte01)) under **Xentara**. Special thanks to [BitChord](https://github.com/TeamBitChord/BitChord) by Kushagra Singh for providing the open-source audio and streaming baseline.

- **Application Source Code:** GNU General Public License v3.0 — see [LICENSE](LICENSE).
- **Fonts & Third-Party Libraries:** See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and the [LICENSES/](LICENSES/) folder.
  - `Patrick Hand` — SIL Open Font License 1.1 ([OFL-PatrickHand.txt](LICENSES/OFL-PatrickHand.txt))
  - `Vazirmatn` — SIL Open Font License 1.1 ([OFL-Vazirmatn.txt](LICENSES/OFL-Vazirmatn.txt))
  - `DST Decoder` — LGPL-2.1-or-later ([LGPL-2.1-DST.txt](LICENSES/LGPL-2.1-DST.txt))

See [CONTRIBUTING.md](CONTRIBUTING.md), [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) and [SECURITY.md](SECURITY.md).

<p align="center">
  Made with love by <b>Abhinit Kumar</b>
</p>
