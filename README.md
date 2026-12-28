# Personal App Android

<p align="center">
  <img src="docs/images/personal-app-logo.png" alt="Personal App logo" width="160" />
</p>

A native Android client for a private, modular personal workspace. Finance is the first available module; the app identity and navigation are intentionally not limited to finance so other personal tools can be added later.

## Latest release

[Download Personal App 1.0.1](https://github.com/OmMahen/personal-app-mobile/releases/latest)

## App identity

- Display name: Personal App
- Android application ID: `com.mahen.personalappmobile`
- Category: Productivity
- Minimum Android version: Android 7.0 (API 24)
- Launcher artwork: AI-generated Android adaptive icon with a legacy fallback

## Stack

- Kotlin + Jetpack Compose
- Material 3 components and theme
- Navigation Compose
- ViewModel + StateFlow
- Retrofit + OkHttp cookie jar
- Vico charts
- Google ML Kit Text Recognition (on-device OCR)

## Backend

The release build uses the production Personal App backend:

- Base URL: https://a-personal-app.vercel.app/
- App lock: POST /api/lock/unlock and POST /api/lock
- Finance: read-only browsing endpoints under /api/finance/*; transaction capture can explicitly create a transaction through POST /api/finance/transactions
- Transaction capture: POST /api/finance/transaction-capture/analyze accepts OCR text and returns an editable draft. The user reviews the transaction type, amount, date, description, category, and active IDR account, then explicitly submits it through POST /api/finance/transactions with a UUID Idempotency-Key. The backend validates the active category and IDR account, and prevents duplicate submissions. Transfers remain unassigned until a two-sided transfer model is implemented.
- Account screens display the current `annual_interest_rate` when the account has a known rate. A missing rate remains blank; the client does not estimate or calculate one.

The app does not connect directly to Neon and contains no database credentials, AI-provider keys, or service tokens. AI analysis is performed by the backend using its server-side provider configuration. The session cookie is held in memory by OkHttp. The user must unlock the app after a process restart. The backend remains responsible for the 30-minute sliding idle timeout and 12-hour absolute session limit.

## Build variants

- Debug builds use the separate package ID `com.mahen.personalappmobile.debug` and can be installed alongside the signed release app. Local builds default to `http://10.0.2.2:3000/` for the Android Emulator; override with `-PapiBaseUrl=...` when needed.
- The CI debug APK targets `http://127.0.0.1:3000/` for USB-connected phones. Start the backend from the `dev` branch on port 3000, connect the phone, then run `adb reverse tcp:3000 tcp:3000` before launching Personal App Debug. This routes the phone's loopback API requests to the computer's local backend.
- Release builds default to `https://a-personal-app.vercel.app/`. Override with `-PreleaseApiBaseUrl=...` when needed.
- Cleartext HTTP is disabled in the main/production manifest. The debug manifest enables it for local development only.

## Release signing

Release APKs are signed with a private JKS keystore that must stay outside Git.

1. Create a keystore and set `release-signing.properties` in the project root. See `release-signing.properties.example` for the expected keys.
2. Keep both the keystore and properties file backed up securely. Never commit either file.
3. Build with `gradlew.bat clean testDebugUnitTest assembleRelease`.
4. The signed APK is written to `app/build/outputs/apk/release/app-release.apk`.

## Local development

- Open this folder in Android Studio and run the app configuration.
- Start the Next.js backend from C:\Code\personal-app with npm run dev.
- Debug builds target http://10.0.2.2:3000/ by default. This Android Emulator address reaches port 3000 on the Windows host.
- The app-lock cookie is kept in memory. Unlock the app in the emulator with the same app password used by the local backend.
- For a USB-connected phone, run `adb reverse tcp:3000 tcp:3000` after connecting it. Use the CI debug APK or build with `-PapiBaseUrl=http://127.0.0.1:3000/`.
- To test image capture, open a screenshot in the Gallery or another image app, choose Share, then select Analyze transaction image (Personal App Debug).
- OCR runs on-device. The original image is read from the shared content URI and is not copied into Personal App storage or uploaded.
- Review the extracted OCR text, then tap Analyze with AI. Only OCR text is sent to the backend at the moment you tap the button. The backend AI key stays on the server.
- Review only the transaction type, amount, date, description, and compatible category. Tap Submit transaction to save it. The client validates required fields and reuses an idempotency key when retrying an unchanged submission.

## Current module

Finance screens: Overview, Accounts, Transactions, Payroll, and Payslip details.

The Finance browsing screens remain read-only. Transaction screenshot capture adds local image sharing, on-device OCR, backend-assisted draft review, and explicit transaction submission after user review. New non-finance modules can be added independently without renaming the app or changing its Android application ID.
