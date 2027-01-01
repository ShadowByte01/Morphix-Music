# Third-Party Notices

Morphix is licensed under the **GNU General Public License v3.0** (see [LICENSE](LICENSE)). This repository also includes or fetches third-party fonts and libraries under their own respective licenses.

## Fonts

| Font | Location | Copyright / Author | License |
| --- | --- | --- | --- |
| **Patrick Hand** | `app/src/main/res/font/patrick_hand_regular.ttf`, `sharedUi/src/commonMain/composeResources/font/patrick_hand_regular.ttf` | Copyright (c) 2012 Patrick Wagesreiter (`mail@patrickwagesreiter.at`) | SIL Open Font License 1.1 — [LICENSES/OFL-PatrickHand.txt](LICENSES/OFL-PatrickHand.txt) |
| **Vazirmatn** | `app/src/main/res/font/vazirmatn_*.ttf`, `sharedUi/src/commonMain/composeResources/font/vazirmatn_regular.ttf` | Copyright 2015 The Vazirmatn Project Authors (Saber Rastikerdar) | SIL Open Font License 1.1 — [LICENSES/OFL-Vazirmatn.txt](LICENSES/OFL-Vazirmatn.txt) |
| **Minecraft** | `tv/src/main/res/font/minecraft*.otf` | Idrees Hassan | Check upstream terms before redistribution outside this project |
| **SF Pro Display** | `app/src/main/res/font/sf_pro_display_*.otf`, `wearos/src/main/res/font/sf_pro_display_*.otf` | © 2015–2020 Apple Inc. All rights reserved. | **Proprietary** — Apple San Francisco Font License (not open source; consider replacing with an open-source fallback if distributing broadly) |
| **Google Sans** | `tv/src/main/res/font/google_sans_*.ttf` | Copyright 2017 Google Inc. All Rights Reserved. | **Proprietary** — Google proprietary font license (not open source; consider replacing with an open-source font such as Inter or Roboto/Plus Jakarta Sans if distributing broadly) |

## Native & Adapted Code

See [native/third_party/README.md](native/third_party/README.md) and [app/src/main/cpp/dsd/dst/NOTICE.md](app/src/main/cpp/dsd/dst/NOTICE.md) for full details:

| Component | Upstream | License |
| --- | --- | --- |
| **DST Decoder** (`app/src/main/cpp/dsd/dst/`) | Derived from Peter Ross's FFmpeg DST decoder via DSD-Nexus | LGPL-2.1-or-later — [LICENSES/LGPL-2.1-DST.txt](LICENSES/LGPL-2.1-DST.txt) |
| **Oboe** (fetched at build time) | https://github.com/google/oboe (v1.11.0) | Apache-2.0 |
| **libusb** (fetched at build time) | https://github.com/libusb/libusb (v1.0.27) | LGPL-2.1-or-later |
| **Bit-perfect output adaptations** (`app/src/main/cpp/bitperfect/`, `playback/audio/bitperfect/`) | Parts adapted from [Mornye](https://github.com/mornyeapp/Mornye), Copyright 2026 zarzet | LGPL-3.0-only (preserved in file headers) |

## Major Open-Source Libraries (Gradle / Go)

Morphix builds with open-source libraries resolved from Maven Central, Google Maven, JitPack, and Go module proxies, including:

- **Kotlin & Kotlinx** (Coroutines, Serialization) — Apache-2.0
- **Jetpack Compose, AndroidX, Media3** — Apache-2.0
- **Compose Multiplatform (JetBrains)** — Apache-2.0
- **Coil 3** (Image & SVG loading) — Apache-2.0
- **OkHttp & Ktor** — Apache-2.0
- **Haze** (optional backdrop utilities) — Apache-2.0
- **NewPipe Extractor** — GPL-3.0

Each dependency's full license text is provided in its upstream repository and distribution metadata.
