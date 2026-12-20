# KurdGameSub — Android MVP 0.1

This is the first runnable foundation for the Sorani Kurdish game-subtitle project.

## What works in this version
- Choose a screenshot/image from the phone.
- Read visible text with Google ML Kit Latin OCR (on-device).
- Translate the recognized or manually entered text into Sorani Kurdish with Gemini 2.5 Flash.
- Show the Kurdish result in the app.

## Not implemented yet
- Direct PS4/Chiaki live capture.
- Background MediaProjection capture and floating subtitle overlay.
- Android TV receiver / WebSocket subtitle display.
- Offline NLLB translation, caching, licensing and monthly subscriptions.

These require separate implementation and device testing. In particular, PS4 Remote Play/Chiaki capture and Android background screen-capture restrictions must be tested on the target phone; they are not guaranteed by this MVP.

## Build
1. Open this folder in Android Studio (or import it in a compatible Android IDE).
2. Use JDK 17 and Android SDK 35.
3. Let Gradle sync.
4. Build `app` > `assembleDebug`.
5. Install `app/build/outputs/apk/debug/app-debug.apk`.

## First use
1. Create a Gemini API key in Google AI Studio.
2. Paste the key into the app.
3. Select a screenshot containing English game text, or type the text manually.
4. Tap the translate button.

## Security note
The API key is entered locally and is not bundled in the source. This MVP keeps it in the current screen state only; it does not save it. For a public/commercial release, do not ship a shared API key in the APK. Use a small authenticated backend with quotas and abuse protection.

## Build an APK from your phone with GitHub Actions

1. Open the repository's **Actions** tab.
2. Select **Build KurdGameSub APK**. A push to `main` also starts a build.
3. When the run finishes, open it, scroll to **Artifacts**, and download `KurdGameSub-debug-apk`.
4. Extract the ZIP on Android and install `app-debug.apk`.
