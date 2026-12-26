# Personal App — Android

<p align="center">
  <img src="docs/images/personal-app-logo.png" alt="Personal App logo" width="160" />
</p>

A native Android client for a private, modular personal workspace. Finance is the first available module; the app identity and navigation are intentionally not limited to finance so other personal tools can be added later.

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

## Backend

The release build uses the production Personal App backend:

- Base URL: `https://a-personal-app.vercel.app/`
- App lock: `POST /api/lock/unlock` and `POST /api/lock`
- Finance: read-only API endpoints under `/api/finance/*`

The app does not connect directly to Neon and contains no database credentials or service tokens. The session cookie is held in memory by OkHttp. The user must unlock the app after a process restart. The backend remains responsible for the 30-minute sliding idle timeout and 12-hour absolute session limit.

## Build variants

- Debug builds default to `http://10.0.2.2:3000/` (Android Emulator to the Windows host). Override with `-PapiBaseUrl=...` when needed.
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
- Start the Next.js backend from `C:\Code\personal-app` with `npm run dev -- --hostname 0.0.0.0`.

## Current module

Finance screens: Overview, Accounts, Transactions, Payroll, and Payslip details.

The current Android client is read-only. It does not create, edit, or delete finance records. New non-finance modules can be added independently without renaming the app or changing its Android application ID.
