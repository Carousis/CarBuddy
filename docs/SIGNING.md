# Permanent Android test APK signing

Status: configuration prepared; owner-only secret setup and CI signing verification are pending.

## Why

Phase 1 and Phase 2.1 test APKs were signed with disposable debug keys on fresh GitHub-hosted runners. The installed debug-signed APK cannot be updated with a differently signed application. Use a single dedicated CarBuddy release keystore for all future test and release APKs. The app id remains com.carousis.carbuddy.

## One-time owner setup (Windows; no Flutter SDK needed)

1. Use the existing JDK keytool. Run scripts/create_signing_key.ps1 in an interactive PowerShell session. The script prompts for the PKCS12 keystore password via keytool, does not store the password, and never overwrites an existing key. Use a strong password and save it separately in a password manager. The key alias is carbuddy and the default path is outside the repository, Documents/CarBuddySigning/carbuddy.p12.
2. Open https://github.com/Carousis/CarBuddy/settings/secrets/actions and add two **repository secrets**:
   - CARBUDDY_KEYSTORE_BASE64: paste the Base64 of the encrypted PKCS12 file (the script copies this to the clipboard).
   - CARBUDDY_KEYSTORE_PASSWORD: enter the same password used by keytool.
3. Clear the clipboard after pasting; avoid clipboard history or sync while handling secrets. Keep an offline backup of the encrypted keystore and securely retain the password. Never upload the keystore to the repository, commit it, send it in chat, or include it in a CI artifact. Losing the signing key can prevent future direct APK updates.
4. Notify the maintainer when both secrets are configured; no secret values are needed in chat.

## CI

- Analysis and automated tests run for pull requests. Only trusted pushes/workflow dispatches on main or phase-2.1-database build a signed ARM64 test APK; pull-request code never receives the signing secrets.
- CI fails a trusted build if either secret is missing/invalid; no fallback to debug signing. The encrypted keystore is decoded into a private runner temporary file, removed after build, and excluded from artifact uploads.
- The build number is the monotonically increasing GitHub Actions workflow run number. CI verifies the APK signature, records the public certificate SHA-256 fingerprint and manifest version code, checks the same 25 MB APK budget, and uploads only the APK and nonsecret size/signature reports.
- First verify two independently built signed APKs with identical signing certificate fingerprints and increasing version codes. Owner should install baseline A and update using APK B without uninstalling; verify that a test vehicle/odometer survives.
- The initial transition from a disposable debug-signed APK will normally require uninstalling that previous APK once. Do not uninstall if it contains important data; existing backup/recovery limitations apply.
- The stable signing gate does not imply a production release or solve the backup/recovery requirement.
