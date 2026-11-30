# Chess Android project

Android project sources. Toolchain: JDK 17, AGP 8.13.2, Kotlin 2.3.10, Gradle 8.13, Android SDK 36.

## Build

Linux/macOS: `./gradlew assembleRelease bundleRelease`
Windows: `\gradlew.bat assembleRelease bundleRelease`

The text launcher downloads Gradle 8.13 on first run; it replaces the binary Gradle wrapper JAR so the project can be distributed as a source-only ZIP.

## Signing

Set `ANDROID_KEYSTORE_PATH`, `ANDROID_STORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` to sign locally. Without them, release tasks build unsigned outputs. GitHub Actions expects secrets `ANDROID_KEY_BASE64`, `ANDROID_KEY_ALIAS`, `ANDROID_STORE_PASSWORD`, and `ANDROID_KEY_PASSWORD`.

## Engine

Stockfish 18 comes from `fr.axl-lvy:stockfish-multiplatform` and is called directly
(`getStockfish()`, `setPosition()`, `search()`; package `fr.axl_lvy.stockfish_multiplatform`).
If the native engine cannot start, `BotEngineFactory` falls back to a simple legal-move bot.
Chess rules come from `io.github.cvb941:kchesslib` (Kotlin fork of chesslib, package `com.github.bhlangonijr.chesslib`).

The full Stockfish artifact bundles both NNUE networks and makes the universal APK large;
switch to `fr.axl-lvy:stockfish-multiplatform-lite` in `app/build.gradle.kts` for a much smaller build.
