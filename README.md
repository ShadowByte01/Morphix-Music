<p align="center">
  <img src="Banner.png" alt="Morphix Banner" width="100%" />
</p>

<h1 align="center">Morphix</h1>

<p align="center">
  A minimalist, hand-drawn sketch-themed music player for Android.
</p>

<p align="center">
  <a href="LICENSE"><img alt="License: GPL-3.0" src="https://img.shields.io/badge/License-GPL--3.0-111111.svg?style=flat-square" /></a>
  <img alt="Version" src="https://img.shields.io/badge/Version-1.4-111111.svg?style=flat-square" />
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android-111111.svg?style=flat-square" />
</p>

> [!NOTE]
> Morphix is developed and maintained by **ShadowByte01**, featuring the original **Sketch UI Design System** (`Light` paper / `Dark` blackboard), **Full-Color Artwork Rendering**, **Redesigned Now Playing Player**, **Persistent Liked Songs & Timestamped History**, **Whiteboard/Blackboard Listening Experience Board**, **Automatic Onboarding Name Restore**, **Official Morphix Brand Assets**, and a **Connected GitHub In-App Updater**, built on top of the open-source streaming and audio baseline of [BitChord](https://github.com/TeamBitChord/BitChord) by Kushagra Singh.

---

## Features

- **Hand-drawn Sketch UI** — Minimal black-and-white notebook styling using the **Patrick Hand** font (Light paper theme by default, plus inverted Dark blackboard mode).
- **Full-Color Artwork** — Keeps all album covers, thumbnails, and music videos in their real, vivid colors while keeping chrome and controls in sketch style.
- **Redesigned Now Playing Player** — Full-screen cover art with smooth blending, 4:3 portrait mode, high-contrast live lyric preview, wobbly seek bar, flat transport glyphs, and quick access to Lyrics, Output, Listen Together, and Queue.
- **Library, Liked Songs & History** — Dedicated folders for **Downloads**, **Local Music**, **Liked Songs**, **Songs**, and timestamped **History** (works signed in or signed out).
- **Classroom-Style Listening Board** — Replay stats styled as a whiteboard (light theme) or blackboard (dark theme).
- **On-Device Persistence** — Liked Songs, Listening History, and your onboarding name are persisted in Android Auto Backup (`morphix_local_history.xml`) and mirrored to `Documents/Morphix/morphix_userdata.json`.
- **In-App GitHub Updater** — Checks GitHub Releases, posts an update notification, and offers both in-app download and a link to the Releases page.
- **Multi-Platform Modules** — Includes `app/` (phone), `shared/`, `sharedUi/`, `tv/` (Android TV), `wearos/` (Wear OS), `native/` (C++ audio helpers), and `backend/` (Go Listen Together service).

## Downloads / Releases

Pre-built APKs are not committed to the source repository. Publish or download builds from this repository's **Releases** page.

## Building From Source

### Prerequisites

- **JDK 17 or 21**
- **Android SDK** (compileSdk 37) and **NDK `27.1.12297006`**
- Optional: `local.properties` pointing to your `sdk.dir` (and optional keys such as `LASTFM_API_KEY`, `LASTFM_SECRET`, `LISTEN_TOGETHER_SERVER`, `ADDON_AUTH_SERVER`, or `MORPHIX_RELEASE_REPO`).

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

## Repository Structure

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

## Licensing

- **Application Source Code:** GNU General Public License v3.0 — see [LICENSE](LICENSE).
- **Fonts & Third-Party Libraries:** See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and the [LICENSES/](LICENSES/) folder.
  - `Patrick Hand` — SIL Open Font License 1.1 ([OFL-PatrickHand.txt](LICENSES/OFL-PatrickHand.txt))
  - `Vazirmatn` — SIL Open Font License 1.1 ([OFL-Vazirmatn.txt](LICENSES/OFL-Vazirmatn.txt))
  - `DST Decoder` — LGPL-2.1-or-later ([LGPL-2.1-DST.txt](LICENSES/LGPL-2.1-DST.txt))

## Contributing & Security

- Please read [CONTRIBUTING.md](CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) before contributing.
- To report a security issue privately, follow [SECURITY.md](SECURITY.md).
