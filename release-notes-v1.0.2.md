# Personal App Android 1.0.2

## Finance account and transaction links

- Receipt capture lets you select an active account for income, expense, and investment transactions.
- The selected account ID is sent with the transaction request and participates in backend idempotency checks.
- Transfers remain unassigned because the data model still needs separate source and destination account references.
- Account cards display the current annual interest rate when one is recorded.

## Manual testing

The CI debug APK uses a separate `.debug` application ID, targets `127.0.0.1:3000`, and can be installed alongside the signed release. For a USB-connected phone, run `adb reverse tcp:3000 tcp:3000` and start the updated backend locally from the `dev` branch on port 3000. The workflow artifact is retained for 30 days and can be rebuilt with the manual workflow trigger.

## Compatibility

- Requires the updated Personal App backend API for account assignment on new ordinary transactions.
- Historical transactions without an account remain viewable.
- This source update does not publish a signed release APK. The Android CI workflow builds a debug APK for manual testing; release signing remains local to the protected keystore configuration.
