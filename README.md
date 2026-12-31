# Guru Kula Desam — Official Android App

Native Kotlin + Jetpack Compose + Material 3 Android application powered by **`https://gurukuladesam.org/`** and **`@guru-kula-desam`** YouTube content.

## Features
- **462+ Books in 4 Languages** (`EN`, `தமிழ்`, `हिन्दी`, `తెలుగు`) with live search, tier filters (Pre-School, School, UG, PG, PhD, 108 Sacred Lives, Upanishads, Research), bookmarks, and full-screen illustrated Web Reader.
- **`@guru-kula-desam` Media Hub**: 1,597+ videos, 53 curated playlists, 126 YouTube Music releases, and 6 Google Drive pure-audio albums (`@guru-kula-desam`, `@karmicgenie`, `@influenzian`).
- **Background Audio Player**: AndroidX Media3 (`ExoPlayer` + `MediaSessionService`) streaming 23 audiobook series and devotional MP3 albums via `https://gurukuladesam.org/api/gdrive-audio/<id>` with lock-screen controls.
- **133 Thirukkural Chapters (1,330 Kurals)** with daily Kural card, matched song playback, bookmarking, and sharing.
- **108 Life & Family Counseling Programs** & **7 Academy Levels**.
- **Offline-First**: Bundled seed JSON snapshots inside `app/src/main/assets/seed/` for instant Day-1 offline browsing, automatically refreshed in the background from `https://gurukuladesam.org/data/*.json`.
- **Google Play Ready**: Targets **Android 16 (API 36)**, `minSdk 24`, zero ad SDKs, zero personal data collection, HTTPS-only, adaptive icons, Play Store `512×512` icon & `1024×500` feature graphic, and Privacy Policy under `store/`.

## Publishing to Google Play
1. Generate a release upload keystore (keep it strictly offline / backed up safely — never commit it to git):
   ```bash
   keytool -genkeypair -v -keystore gkd-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias gkd-upload
   ```
2. Add the following GitHub Actions secrets in `shishyan/GuruKulaDesam-Android`:
   - `ANDROID_KEYSTORE_BASE64` — `base64 -w0 gkd-release.jks`
   - `ANDROID_KEYSTORE_PASSWORD`
   - `ANDROID_KEY_ALIAS` (`gkd-upload`)
   - `ANDROID_KEY_PASSWORD`
   - `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` — Play Console API service account JSON with release permissions for `org.gurukuladesam.app`
3. Upload the first signed AAB (`gurukuladesam-release.aab`) manually once to create the `org.gurukuladesam.app` app entry in Play Console (with `store/icon-512.png`, `store/feature-graphic-1024x500.png`, and `store/play-store-listing.md`), then trigger `.github/workflows/play-publish.yml` for all future automated releases.
