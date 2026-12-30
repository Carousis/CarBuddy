# Phase 1 — Garage & Odometer verification

Authorized 2026-12-30. App version 0.1.0+2. Prototype only; Android CI passed; owner reported physical device checks safe on 2026-12-30 and explicitly authorized Phase 2.1.

## Implemented
- Garage: add/edit/select/archive cars; optional nickname, plate, transmission, engine capacity, fuel type, purchase date/price and photo. Required brand/model/year and initial odometer.
- Home: active vehicle and current manual mileage, Quick Add and history; empty state when no active car.
- Manual reading: date defaults to today, notes, add/edit/delete; enforce chronology, reject duplicates/future dates/negative readings; scope writes to captured vehicle ID. Archive retains history read-only. Last reading cannot be deleted.
- Database v2: migration preserves app settings; active vehicle persists; date and sequence order; foreign keys on; v1/v2 schema snapshots committed.
- Bundled SQLite and compression level 6 unchanged. Direct UUID and path_provider dependencies already existed transitively; image_picker added for optional photo (no bundled photo resources).

## Local verification
- Flutter 3.50.4 / Dart 3.14.4: locked dependency resolution offline, Drift code generation and v2 schema export completed.
- Dart format: 24 files, zero changed. Dart analyze lib test: no issues.
- Automated suite includes multi-car isolation, archive and theme persistence, chronology, invalid input, duplicates, stale/cross-car target, last reading guard, actual v1 file migration/reopen and dashboard switching/quick add. All 10 local Flutter tests passed (Linux host SQLite; fresh v2, v1 migration, widget navigation and actual DB-backed Quick Add). The initial CI test run hung during widget database teardown; fixed by advancing the Flutter test clock before closing the database. CI passed on the fixed commit.

## Manual Android checks
1. Install the ARM64 test APK and enable airplane mode. Add two test cars (e.g. Aerio and Avanza). Switch, close and reopen; verify selection and correct mileage.
2. Edit profile, optionally choose a photo from gallery, reopen. Archive the selected car; confirm fallback and archived history read-only.
3. Quick Add defaults to today, edit and delete an observation. Try duplicate, decreasing/future or negative readings and an older valid reading; verify current mileage and other car unaffected.
4. Verify light/dark settings survive switching vehicles, and test v1→v2 in-place update only if both APKs share signing identity.

## Limitations
- Test data only: stable signing and backup/recovery not yet implemented. Disposable CI signing may require uninstall/reinstall, which deletes local data. No real records yet.
- Device photo selection, offline smoke test and physical upgrade not yet verified. If the OS kills the app during gallery selection, reselect the photo. Photos are resized and re-encoded to strip metadata; image storage cleanup on abrupt termination is not guaranteed.
- No maintenance, service, repair, catalog, fuel, tax, PDF or OBD implemented in this phase.

## Android CI result (2026-12-30)
- Build commit: `1b40b693d75a3ee74de189fc5cde31b691d77ff4`; [workflow run](https://github.com/Carousis/CarBuddy/actions/runs/52635757818). Formatting, analysis, automated tests, ARM64 release build, size guard and artifact uploads all passed.
- [Test APK ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52635757818/artifacts/18192518009) (14-day retention, GitHub login may be required); [size report and Dart AOT analysis](https://github.com/Carousis/CarBuddy/actions/runs/52635757818/artifacts/18193062210).
- APK SHA-256: `f7b656b07d55f964e5475f8a65f01e0ad53b7c4a07050f1e7b1ef17b2cd81341`.

| Measurement | Phase 0 | Phase 1 | Change |
|---|---:|---:|---:|
| ARM64 APK | 19,199,435 B | 20,090,487 B | +891,052 B (+4.64%) |
| Download artifact ZIP, level 6 | 9,238,121 B | 9,622,330 B | +384,209 B (+4.16%) |

APK gate: PASS (25,000,000 B). Flutter engine 11,346,608 B unchanged; Dart AOT 6,357,976 B; bundled SQLite 1,762,768 B; other native libraries 131,248 B; DEX 273,971 B; Flutter app assets 123,731 B and package assets 5,262 B. No bundled vehicle photos. No prior dependency versions changed. The ZIP is transport compression, not installed size; installed size not measured. No claim of device performance or gallery support until owner test.

## Owner acceptance (2026-12-30)
Owner confirmed the Phase 1 APK was tested and safe after being asked about vehicle add/switch, odometer and photo storage. No device model, individual results or signed in-place upgrade evidence supplied. Phase 1 accepted; stable signing and data recovery restrictions remain.
