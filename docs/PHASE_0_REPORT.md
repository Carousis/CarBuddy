# Phase 0 — Foundation verification

Authorized 2026-12-30. Status: ARM64 release CI successful and size budget passed; owner confirmed APK works and authorized Phase 1.

## Implemented
- Android-only Flutter 3.50.4, Dart 3.14.4 (official archive SHA-256 checked); application ID com.carousis.carbuddy; Flutter defaults min API 24, compile/target 36, NDK 28.2.13676358. App version 0.0.1+1. Android scaffold generated with flutter create.
- Minimal Home and Settings navigation, empty garage state (no fake vehicles), database readiness/error state, persisted system/light/dark selection. English, no sign-in.
- Drift v1 app_settings with UUID singleton, theme and update timestamp; generated source, exported schema snapshot, explicit migration guard, FK enforcement, repository/provider/controller. Active vehicle and vehicle schema deferred to Phase 1.
- Pinned direct dependencies and resolved lockfile. Direct package licenses reviewed: Riverpod/Drift/Drift Flutter/Drift dev MIT, Material UI/go_router/build_runner/flutter_lints BSD-style. Existing repository license retained.
- Android app-private data, allowBackup false, no release Internet permission/no Bluetooth. Standard debug/profile manifests include development Internet permission for Flutter tooling only. No analytics or runtime network calls; CLI telemetry suppressed.
- CI checks lockfile, formatting, analysis, automated tests and debug APK artifact; First runner failed at SDK setup; pinned ubuntu-24.04 and explicit SDK manager location for retry. Second run passed all CI checks and successfully uploaded the APK. No production signing material or backup UI.

## Local verification
Toolchain downloaded into scratch since no Flutter/Android SDK preinstalled. Ordinary online dependency resolution stalled; cached required public package archives with SHA-256 validation and resolved with `flutter pub get --offline --enforce-lockfile`. SQLite's default native binary download for Linux failed due environment TLS certificate; the package's documented Linux system-library configuration was used (local libsqlite3.so.0 linked in scratch; Ubuntu CI installs libsqlite3-dev). Android still uses bundled SQLite; no TLS verification disabled.

| Test / command | Result |
|---|---|
| flutter create --offline --platforms=android --org com.carousis --project-name carbuddy --no-pub carbuddy | Pass |
| flutter pub get --offline --enforce-lockfile | Pass |
| dart run build_runner build | Pass |
| dart run drift_dev schema dump lib/core/database/app_database.dart test/schema | Pass |
| dart format --output=none --set-exit-if-changed lib test | Pass |
| flutter analyze --no-pub | Pass (no issues after switching to material_ui) |
| flutter test --no-pub | 5 tests pass (3 SQLite tests, 2 widget tests); Linux system SQLite |
| GitHub Actions run 52615732959 | Failed at SDK setup: ubuntu-latest (26.04) lacks sdkmanager in PATH; no APK; local code checks were not reached |
| GitHub Actions run 52615992942 | Success: dependency lockfile, formatting, static analysis, all automated tests, Gradle assembleDebug and APK upload passed; Ubuntu 24.04, Java 21, Flutter 3.50.4 |
| Install/open/restart on owner Android | Not run |
| Update-compatible signing/backup recovery | Planned, not configured; disposable test data only |

## Acceptance status
FND-001 pass: CI clean checkout, analyze/test/build and artifact upload succeeded.
FND-002 not run: physical Android offline launch.
FND-003 automated widget navigation/theme pass; device visual check pending.
FND-004 pass locally: SQLite round trip, reopen, singleton upsert and unsupported schema rejection; Android DB persistence pending device verification.
FND-005 approach documented; release key and recoverability not configured. Do not enter real vehicle data or advance until approved continuity/recovery setup. User may test only disposable settings in this prototype.
FND-006 pass: ARM64 release-mode APK 19,199,435 bytes, only arm64-v8a, Flutter AOT library present, no debug kernel; 25,000,000-byte gate passed.

## Owner manual test
1. Download [CarBuddy-android-arm64-release-test](https://github.com/Carousis/CarBuddy/actions/runs/52622566579/artifacts/18188311655) from [successful Android CI run 52622566579](https://github.com/Carousis/CarBuddy/actions/runs/52622566579) (ZIP 19,199,599 bytes; expires 2027-01-13 05:02 WIB). Extract app-arm64-v8a-release.apk (19,199,435 bytes, ARM64 only), install via Android's usual unknown-app confirmation. Release mode still uses ephemeral debug signing; the previous prototype may not update in place. Do not uninstall if it contains any important data; only disposable settings are intended. No real records.
2. Enable airplane mode; launch CarBuddy. Check Home displays empty garage and Database ready, no login/account request.
3. Open Settings, choose Dark, confirm dark theme; choose Light, confirm light theme; System follows device.
4. Close app fully and reopen while offline. Chosen preference should persist. Home/Settings navigation and Android back work without crash.
5. Report Android version/device, any failures or screenshot, and confirm acceptance. Do not begin Phase 1 until CI and owner tests pass and owner explicitly authorizes it.

## Verified build evidence

- Build source: a361c98ad2b5d2dc9dbeec163d0a83f822ec5c9e.
- [Successful CI run](https://github.com/Carousis/CarBuddy/actions/runs/52615992942), job 162818053665.
- [APK artifact ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52615992942/artifacts/18185376036), ID 18185376036, 87,895,638 bytes, artifact ZIP SHA-256 c6e66eac120986886ce776fa098bdeed73c7c7d59e52f164500073176ffdb046. GitHub confirmed upload success. Physical installation not tested yet.


## Phase 0 APK optimization — 2026-12-30

Owner requested optimized ARM64 release APK before Phase 1. No changes to Dart application code, dependencies, database schema or Android permissions. Original debug artifact above retained as historical evidence; report of approximately 169 MB for extracted debug APK supplied by owner, not independently measured. Earlier artifact ZIP 87,895,638 bytes is not the same metric.

- Source commit: 41c621fc403540c52fbd78cd4a90f7c7ebe839a4
- Build: `flutter --suppress-analytics --no-version-check build apk --release --target-platform android-arm64 --split-per-abi --analyze-size --no-pub`
- CI: [run 52622566579](https://github.com/Carousis/CarBuddy/actions/runs/52622566579), job 162840547142; formatting, analysis, five automated tests, release build, APK check and artifact uploads succeeded.
- Size script tested locally using synthetic APK ZIPs: valid single ABI passes; wrong ABI, debug kernel and oversize cases fail.
- Actual APK: **19,199,435 bytes (19.20 MB; 18.31 MiB)**; exact size from CI filesystem, not artifact ZIP. Budget 25,000,000 bytes: PASS, 5,800,565 bytes headroom.
- APK SHA-256: `bfe9ef3aafce6daf1f8caa47b877544f51eb8ddb2ae5f560030698033583d000`
- APK artifact: [download ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52622566579/artifacts/18188311655), ID 18188311655, 19,199,599 bytes.
- [Size report and Flutter DevTools JSON](https://github.com/Carousis/CarBuddy/actions/runs/52622566579/artifacts/18187163000), ID 18187163000, 610,472 bytes.
- Native ABI arm64-v8a only; release AOT verified from library presence and no debug kernel. Material icon font tree-shaking reduced 1,645,184 to 2,952 uncompressed bytes (99.8%). No Flutter build features disabled for size.

| APK entry / group | Actual compressed bytes |
|---|---:|
| Flutter engine (libflutter.so) | 11,346,608 |
| Dart AOT (libapp.so, framework + app/dependencies) | 5,506,008 |
| SQLite (libsqlite3.so) | 1,762,768 |
| Dart JNI (libdartjni.so) | 131,248 |
| Android DEX | 244,390 |
| Flutter assets (app + package) | 127,978 |
| Resources, metadata, other and ZIP/signing overhead | 80,435 |
| Total APK | 19,199,435 |

The approximately 88.6% reduction relative to the owner-reported ~169 MB is illustrative rather than exact; the original APK was not independently measured. CI baseline is 19,199,435 bytes for future identical ABI/release comparisons. See [APK and asset optimization](APK_OPTIMIZATION.md). Owner physical device check and stable signing/recovery remain pending; Phase 1 not started.

## Owner test and artifact compression

Owner reported the ARM64 release APK installed and worked safely on their phone. Specific device/Android version, airplane-mode and persistence checklist details were not supplied. Owner authorized ZIP level 6 and separate Android system SQLite experiment before Phase 1; no feature development authorized. Keep bundled SQLite on main until experimental results and owner decision. ZIP simulation: 8,907,847 bytes (level 6) from the 19,199,435-byte signed APK; Actual CI run [52628585638](https://github.com/Carousis/CarBuddy/actions/runs/52628585638) passed all checks. APK 19,199,435 bytes; [compressed ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52628585638/artifacts/18190038987) 9,238,121 bytes (51.88% smaller than previous ZIP 19,199,599 bytes). Source commit c66303e80faf4b91cad21566bec16c969a4fa0d5; APK SHA-256 b4fe4ab3fbbafb0269d02c80cabb1b2d84b1603cb051ab9560c98b18790285b9. Android package itself is unchanged in size; regenerated signing key causes differing hash.

## SQLite experiment outcome (separate branch)

[Experiment report](https://github.com/Carousis/CarBuddy/blob/experiment/android-system-sqlite/docs/SQLITE_EXPERIMENT.md): ARM64 system SQLite APK 17,183,870 bytes; level-6 ZIP 8,238,673 bytes, vs main ZIP 9,238,121 bytes. Android API 35 x86_64 [benchmark retry](https://github.com/Carousis/CarBuddy/actions/runs/52631497445) passed rollback/FK/reopen checks on both executors; system median 4.65x batch insert latency, 2.61x read latency and 1.09x transaction latency relative to bundled. Different SQLite versions and journal modes; emulator only, no ARM64 device timing or cross-backend upgrade tested. Recommendation retain bundled SQLite; owner decision pending; no merge and no Phase 1.

## Owner decision (2026-12-30)
Owner confirmed the test APK works, chose bundled SQLite over the native Android system-SQLite experiment, and approved keeping download ZIP compression level 6. Retain experiment branch for comparison; do not merge. Exact device test matrix was not reported. Stable signing and backup/recovery remain prerequisites to real data; Phase 1 is authorized as a disposable test-data prototype.
