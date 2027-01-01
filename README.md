<p align="center">
  <img src="assets/readme/hero.svg" alt="Morphix Music, a hand-drawn sketch-themed music player for Android" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/ShadowByte01/Morphix-Music/releases/latest"><img src="assets/readme/download.svg" alt="Download on Android" width="420" /></a>
</p>
<p align="center">
  <a href="LICENSE"><img alt="License: GPL-3.0" src="https://img.shields.io/badge/License-GPL--3.0-111111.svg?style=flat-square" /></a>
  <a href="https://github.com/ShadowByte01/Morphix-Music/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/ShadowByte01/Morphix-Music?style=flat-square&color=111111" /></a>
  <img alt="Platform: Android" src="https://img.shields.io/badge/Platform-Android-111111.svg?style=flat-square" />
</p>

<p align="center">
  <img src="assets/readme/title-features.svg" alt="What's inside" width="100%" />
</p>
<p align="center">
  <img src="assets/readme/features.svg" alt="Sketch UI, full-colour artwork, redesigned player, liked songs and history, listening board, in-app updater" width="100%" />
</p>

<details>
<summary><b>More under the hood</b></summary>

- Lyrics, Output, Listen Together and Queue are one tap away on Now Playing, with a 4:3 portrait mode.
- Folders for Downloads, Local Music, Liked Songs, Songs and History.
- Liked Songs, history and your name are kept in Android Auto Backup and mirrored to `Documents/Morphix/`.
- Modules for phone, Android TV and Wear OS, native C++ audio helpers and a Go Listen Together service.

</details>

<p align="center">
  <img src="assets/readme/title-themes.svg" alt="Paper by day, blackboard by night" width="100%" />
</p>
<p align="center">
  <img src="assets/readme/themes.svg" alt="Light paper and dark blackboard themes" width="100%" />
</p>

<p align="center">
  <img src="assets/readme/title-get.svg" alt="Get Morphix" width="100%" />
</p>
<p align="center">
  <a href="https://github.com/ShadowByte01/Morphix-Music/releases/latest"><img src="assets/readme/download.svg" alt="Download on Android" width="420" /></a>
</p>
<p align="center">
  Tap the button, then grab the APK under <b>Assets</b> on the latest release.
</p>

<p align="center">
  <img src="assets/readme/title-build.svg" alt="Build it yourself" width="100%" />
</p>

<details>
<summary><b>Build instructions</b></summary>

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

</details>

<details>
<summary><b>Repository structure</b></summary>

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

</details>

## Credits and license

Morphix is made by **Abhinit Kumar** ([ShadowByte01](https://github.com/ShadowByte01)) under **Xentara**. It is built on the open-source streaming and audio baseline of [BitChord](https://github.com/TeamBitChord/BitChord) by Kushagra Singh.

- **Application Source Code:** GNU General Public License v3.0 — see [LICENSE](LICENSE).
- **Fonts & Third-Party Libraries:** See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) and the [LICENSES/](LICENSES/) folder.
  - `Patrick Hand` — SIL Open Font License 1.1 ([OFL-PatrickHand.txt](LICENSES/OFL-PatrickHand.txt))
  - `Vazirmatn` — SIL Open Font License 1.1 ([OFL-Vazirmatn.txt](LICENSES/OFL-Vazirmatn.txt))
  - `DST Decoder` — LGPL-2.1-or-later ([LGPL-2.1-DST.txt](LICENSES/LGPL-2.1-DST.txt))

See [CONTRIBUTING.md](CONTRIBUTING.md), [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) and [SECURITY.md](SECURITY.md).

<p align="center">
  <img src="assets/readme/footer.svg" alt="Made with love by Abhinit Kumar. A Xentara project under GPL-3.0" width="100%" />
</p>
