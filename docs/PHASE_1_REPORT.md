# Phase 1 — Garage & Odometer verification

Authorized 2026-12-30. App version 0.1.0+2. Prototype only; CI and physical device review pending. Phase 2 is not authorized.

## Implemented
- Garage: add/edit/select/archive cars; optional nickname, plate, transmission, engine capacity, fuel type, purchase date/price and photo. Required brand/model/year and initial odometer.
- Home: active vehicle and current manual mileage, Quick Add and history; empty state when no active car.
- Manual reading: date defaults to today, notes, add/edit/delete; enforce chronology, reject duplicates/future dates/negative readings; scope writes to captured vehicle ID. Archive retains history read-only. Last reading cannot be deleted.
- Database v2: migration preserves app settings; active vehicle persists; date and sequence order; foreign keys on; v1/v2 schema snapshots committed.
- Bundled SQLite and compression level 6 unchanged. Direct UUID and path_provider dependencies already existed transitively; image_picker added for optional photo (no bundled photo resources).

## Local verification
- Flutter 3.50.4 / Dart 3.14.4: locked dependency resolution offline, Drift code generation and v2 schema export completed.
- Dart format: 24 files, zero changed. Dart analyze lib test: no issues.
- Automated suite includes multi-car isolation, archive and theme persistence, chronology, invalid input, duplicates, stale/cross-car target, last reading guard, actual v1 file migration/reopen and dashboard switching/quick add. All 10 local Flutter tests passed (Linux host SQLite; fresh v2, v1 migration, widget navigation and actual DB-backed Quick Add). The initial CI test run hung during widget database teardown; fixed by advancing the Flutter test clock before closing the database. CI restarted on the fixed commit. Android release build remains pending.

## Manual Android checks
1. Install the ARM64 test APK and enable airplane mode. Add two test cars (e.g. Aerio and Avanza). Switch, close and reopen; verify selection and correct mileage.
2. Edit profile, optionally choose a photo from gallery, reopen. Archive the selected car; confirm fallback and archived history read-only.
3. Quick Add defaults to today, edit and delete an observation. Try duplicate, decreasing/future or negative readings and an older valid reading; verify current mileage and other car unaffected.
4. Verify light/dark settings survive switching vehicles, and test v1→v2 in-place update only if both APKs share signing identity.

## Limitations
- Test data only: stable signing and backup/recovery not yet implemented. Disposable CI signing may require uninstall/reinstall, which deletes local data. No real records yet.
- Device photo selection, offline smoke test and physical upgrade not yet verified. If the OS kills the app during gallery selection, reselect the photo. Photos are resized and re-encoded to strip metadata; image storage cleanup on abrupt termination is not guaranteed.
- No maintenance, service, repair, catalog, fuel, tax, PDF or OBD implemented in this phase.
