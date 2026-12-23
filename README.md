# Bunyu Video

Experimental Android client based on [LibreTube 32.1](https://github.com/libre-tube/LibreTube/tree/fdaac35017df039df00f74571d5375d9e0d9c6e8). Original work by LibreTube contributors. Distributed under [GPL v3](LICENSE).

- Separate app identity and ARM64 Android 8+ debug build.
- Direct seek preview indexing with 64-bit time calculations and a six-hour boundary test.
- One retry on selected transient network failures and a 20-second extractor request limit.
- Missing uploader images and thumbnails are optional. Local dislike lookups default to off and have a 1.2-second limit. Upstream app update checks are disabled.

Choose local storage during setup to avoid account sync. Playback still contacts YouTube and enabled integrations may contact other services.

Run `./gradlew :app:assembleDebug` with Java 17 and Android SDK 36. GitHub Actions produces a single test APK. For repeatable debug signing, configure BUNYU_VIDEO_KEYSTORE as a base64-encoded dedicated standard Android debug keystore before installing. Without it each fresh runner generates a different key.
