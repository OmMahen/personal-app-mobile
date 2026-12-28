# Personal App Android 1.0.2

## Finance account and transaction links

- Receipt capture lets you select an active account for income, expense, and investment transactions.
- The selected account ID is sent with the transaction request and participates in backend idempotency checks.
- Transfers remain unassigned because the data model still needs separate source and destination account references.
- Account cards display the current annual interest rate when one is recorded.

## Compatibility

- Requires the updated Personal App backend API for account assignment on new ordinary transactions.
- Historical transactions without an account remain viewable.
- This source update does not publish a signed release APK. The Android CI workflow builds a debug APK for manual testing; release signing remains local to the protected keystore configuration.
