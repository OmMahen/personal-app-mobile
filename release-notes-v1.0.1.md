# Personal App 1.0.1

A signed production update for Android.

## What's new

- **Receipt screenshot intake:** share a payment screenshot from another app directly into Personal App.
- **On-device OCR:** text recognition runs locally on the device. The original image is not uploaded or retained by the app.
- **AI-assisted review:** tap Analyze to send extracted OCR text to the authenticated Personal App backend. The response fills an editable transaction draft.
- **Explicit transaction submission:** review and edit type, amount, date, description, and category before tapping Submit transaction. The app does not save automatically.
- **Safer transaction writes:** the backend checks active category/type compatibility and uses an idempotency key to prevent duplicate submissions on retry.
- **Better inputs:** date picker, searchable category picker, and Rupiah amount formatting in the receipt review form.
- **Consistent IDR display:** amounts use Indonesian separators, for example `Rp 1.234.567`, without fractional digits.
- **Navigation polish:** fixed destination background rendering to prevent pages showing through each other when switching tabs.

## Backend

The release uses the production API at `https://a-personal-app.vercel.app/`. The production backend is deployed and configured to use Google Gemini for transaction analysis. The API key remains encrypted server-side and is never included in the APK.

The scanner sends OCR text only when Analyze is tapped. The image stays on-device. Submitting a transaction still requires the user's explicit action.

## Install

1. Download `Personal-App-v1.0.1.apk` from the Assets section.
2. Open the APK on your Android device.
3. Approve installation/update when Android prompts.

## App details

- Package: `com.mahen.personalappmobile`
- Version: `1.0.1` (versionCode `3`)
- Minimum Android: 7.0 (API 24)
- API: `https://a-personal-app.vercel.app/`
- Release: signed production APK (RSA-4096 keystore; Android APK signature verification performed before publication).

## Upgrade notes

Install this APK over Personal App 1.0.0 to update the existing app. Its RSA-4096 signing certificate matches 1.0.0, so Android can update it without uninstalling. Your app data is retained by Android's normal update process. The app will require unlocking again after its process/session is restarted.

## Artifact integrity

- APK: `Personal-App-v1.0.1.apk`
- Size: 57,888,883 bytes
- SHA-256: `f726d6d60920d1f4bc9e25302708c952023b07ab8818281b1a1c216a561dbd57`
- APK Signature Scheme v2 verification: passed
- Signing certificate SHA-256: `1d08c1c05b3500c557717ffdb8c7857ffe9b17a5da4653b17869d53261fc87db` (matches 1.0.0)

