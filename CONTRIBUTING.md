# Contributing to Morphix

Thank you for your interest in contributing to Morphix!

## How to Contribute

1. Fork this repository and create a new branch for your change.
2. Make focused, clean edits that follow the existing Kotlin / Compose / Go conventions.
3. For UI changes, follow the black-and-white hand-drawn Sketch UI theme (keeping album artwork and thumbnails in full color).
4. Verify your changes build locally:
   - Android: `./gradlew :app:assembleProdDebug -Pmorphix.bundleWear=false`
   - Backend (if changed): `cd backend && go vet ./... && go test ./...`
5. Open a pull request describing what changed and how you tested it.

## Important Rules

- Never commit keystores (`*.jks`, `*.keystore`), `keystore.properties`, `local.properties`, API keys, or built APK/AAB binaries.
- When adding new fonts or third-party assets/code, include their license text in `LICENSES/` and document them in `THIRD_PARTY_NOTICES.md`.
- Please follow our [Code of Conduct](CODE_OF_CONDUCT.md).
