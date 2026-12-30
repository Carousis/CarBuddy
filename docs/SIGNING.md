# Permanent Android test APK signing

Status: owner configured both secrets; two independent permanent signed builds passed CI with identical signing certificates and increasing version codes. Owner reported same-APK reinstall success and authorized Phase 2.2; independent A-to-B upgrade/data retention not explicitly confirmed.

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
- The build number is the monotonically increasing GitHub Actions workflow run number. CI verifies the APK signature against the public certificate fingerprint in android/signing-certificate.sha256, records the manifest version code, checks the same 25 MB APK budget, and uploads only the APK and nonsecret size/signature reports. A changed certificate blocks APK upload.
- First verify two independently built signed APKs with identical signing certificate fingerprints and increasing version codes. Owner should install baseline A and update using APK B without uninstalling; verify that a test vehicle/odometer survives.
- The initial transition from a disposable debug-signed APK will normally require uninstalling that previous APK once. Do not uninstall if it contains important data; existing backup/recovery limitations apply.
- The stable signing gate does not imply a production release or solve the backup/recovery requirement.

## Signing baseline A (2026-12-30)

- Build commit: 91c1b54ae736a7105b431ddbad84fc823fc4af52; [CI run](https://github.com/Carousis/CarBuddy/actions/runs/52701155589). All 15 tests, analysis, signature verification, ARM64 size gate and upload passed.
- [APK A ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52701155589/artifacts/18219964322) (9,653,764 bytes; APK 20,221,559 bytes); [size/signature report](https://github.com/Carousis/CarBuddy/actions/runs/52701155589/artifacts/18220183578).
- Certificate SHA-256 (public): 526913815795e4d0ae06fe3b6066992ec48872727aff9a568a65bdc912ea144a.
- Application ID com.carousis.carbuddy; versionCode 2011, versionName 0.1.0; APK SHA-256 af3f29f75c8966c2dff5c2168d9abd36608fa29d54d4b5f2f3025ee03926f193.
- Second build must use the same certificate and a larger versionCode; never publish a different signing identity by accident.

## Signed update B (2026-12-30)

- Build commit: 34d9229d1384db4e563463ce1a748eaba99c7f54; [CI run](https://github.com/Carousis/CarBuddy/actions/runs/52702066399). All 15 tests, analysis, pinned certificate verification, ARM64 size gate and upload passed.
- [APK B ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52702066399/artifacts/18220980954) (9,653,764 bytes; APK 20,221,559 bytes); [size/signature report](https://github.com/Carousis/CarBuddy/actions/runs/52702066399/artifacts/18220541924).
- Same public certificate SHA-256 and application ID as baseline A; versionCode 2013 > 2011; versionName 0.1.0; APK SHA-256 e584e8d2cd03f08f90c3caddeb586733396c5de1004de80854fb9913dbdc63ae.
- Both independent signed CI builds succeeded. Owner reported same-APK reinstall success and authorized Phase 2.2. On the next version, verify in-place update and test-data persistence.

## Versioned artifacts (Phase 2.2 onward)

- `pubspec.yaml` is the source of the display version; `0.0.1+0` becomes `0.0.1.00` (two-digit micro version, 00-99). CI sets and checks Android versionName and names the APK `car_buddy_0.0.1.00_arm64_release.apk` without modifying its signed contents. The ZIP artifact uses the same base name.
- Android versionCode continues to use the CI run number; do not lower it or use the display version to derive it. Keep the same app ID and certificate.
