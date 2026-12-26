# Personal App Mobile

A native Android companion for the Personal App Finance workspace.

## Stack
- Kotlin + Jetpack Compose
- Material 3 components and theme
- Navigation Compose
- ViewModel + StateFlow
- Retrofit + OkHttp cookie jar
- Vico charts

## Backend
The app uses the existing Personal App API. It does not connect directly to Neon and contains no database credentials or service tokens.

- POST /api/lock/unlock
- POST /api/lock
- GET /api/finance/overview
- GET /api/finance/accounts
- GET /api/finance/accounts/history
- GET /api/finance/transactions
- GET /api/finance/categories
- GET /api/finance/payroll
- GET /api/finance/payroll/{id}

The session cookie is held in memory by OkHttp. The user must unlock the app after a process restart. The backend remains responsible for the 30-minute sliding idle timeout and 12-hour absolute session limit.

## Local development
- Debug builds target http://10.0.2.2:3000/ (Android Emulator -> Windows host).
- Release builds target https://a-personal-app.vercel.app/.
- The debug manifest allows cleartext traffic for localhost development only.
- Start the Next.js backend from C:\Code\personal-app with npm run dev -- --hostname 0.0.0.0.
- Open this folder in Android Studio and run the app configuration.

## Screens
Overview, Accounts, Transactions, Payroll, and Payslip details.

## Scope
This is a read-only finance client. It does not create, edit, or delete finance records. No local database or Room cache is required for the current scope.
