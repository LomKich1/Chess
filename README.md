# Chess Android project

Android project sources. Toolchain: JDK 17, AGP 8.13.2, Kotlin 2.3.10, Gradle 8.13, Android SDK 36.

## Build

Linux/macOS: `./gradlew assembleRelease bundleRelease`
Windows: `\gradlew.bat assembleRelease bundleRelease`

The text launcher downloads Gradle 8.13 on first run; it replaces the binary Gradle wrapper JAR so the project can be distributed as a source-only ZIP.

## Signing

Set `ANDROID_KEYSTORE_PATH`, `ANDROID_STORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` to sign locally. Without them, release tasks build unsigned outputs. GitHub Actions expects secrets `ANDROID_KEY_BASE64`, `ANDROID_KEY_ALIAS`, `ANDROID_STORE_PASSWORD`, and `ANDROID_KEY_PASSWORD`.

## Important first-build validation

The Stockfish artifact's README documents its factory/search API but does not make the JVM facade/package name unambiguous. The adapter intentionally fails closed and the app falls back to the legal-move bot if reflection cannot resolve the native engine. Verify the adapter against the exact published artifact if you need Stockfish rather than fallback. Also verify the `kchesslib` Java/Kotlin property accessors (`isMated`, `isStaleMate`, `isDraw`, `isInsufficientMaterial`, `getSideToMove`) against 1.0.5.
