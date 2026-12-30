# Phase 2.1 - Maintenance database foundation

Authorized by owner 2026-12-30 after accepting the Phase 1 device checks.

## Changes
- Drift schema v3 adds 11 tables and related indexes for maintenance, completion history, adjustments, snoozes, service visits/items/attachments, spare parts/compatibilities and repair issues.
- Additive transaction-based upgrades from v2 and v1; existing garage, reading and settings rows are not overwritten.
- No UI or new dependency/asset/permission. No change to bundled SQLite, APK budget, ZIP compression or signing.
- Database-level integrity checks and tests cover v2 on-disk migration/reopen, missing historic odometer, independent free completion, duplicate completion, foreign keys, catalog snapshot preservation, owned row deletion and rollback.

## Verification
- Dart 3.14.4 Windows SDK archive verified against official SHA-256. Handwritten Dart changes formatted.
- Drift 2.36.0 / drift_dev 2.36.0 / build_runner 2.17.2 generated app_database.g.dart successfully in a standalone Dart harness containing the same database definitions (only the default Flutter executor removed in the harness). No generated source edited manually.
- Drift schema dump succeeded: schema v3 snapshot saved in the local project; the four v2 table/index definitions compare byte-equivalent when serialized, and a host SQLite smoke run reconstructed DDL from the snapshot, created all added entities and verified retained data, constraints, cascades and catalog snapshot retention. This is not a replacement for actual Drift migration tests.
- First Android CI run [52695631982](https://github.com/Carousis/CarBuddy/actions/runs/52695631982) failed static analysis because Dart inferred the migration table list as `Table` instead of `TableInfo`. Replaced the loop with direct createTable calls; schema unchanged.
- Second Android CI run [52695986376](https://github.com/Carousis/CarBuddy/actions/runs/52695986376), build commit `0cdfa9a55b4093d2d96c3f43ffc25e530d7f755e`: pinned Flutter 3.50.4 / Dart 3.14.4; dependency resolution, formatting, static analysis (no issues), all 15 automated tests including v1/v2 migration and rollback, ARM64 release build, size guard and artifact uploads passed.
- [APK download ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52695986376/artifacts/18218771494) (14-day retention; GitHub login may be required); [size report and Dart AOT analysis](https://github.com/Carousis/CarBuddy/actions/runs/52695986376/artifacts/18219010511).
- APK SHA-256: `326b233fa8f05b8175f8622b7a8a339db9afb07f1db4b5f2f3025ee03926f193`.

| Measurement | Phase 1 | Phase 2.1 | Change |
|---|---:|---:|---:|
| ARM64 APK | 20,090,487 B | 20,221,559 B | +131,072 B (+0.65%) |
| Download ZIP, level 6 | 9,622,330 B | 9,653,334 B | +31,004 B (+0.32%) |

APK gate: PASS (25,000,000 B). Dart AOT increased from 6,357,976 to 6,489,048 B; engine (11,346,608 B), SQLite (1,762,768 B), DEX (273,971 B), Flutter app assets (123,731 B), and package assets (5,262 B) unchanged. No new runtime dependencies, assets or permissions. Installed size not measured.

Phase 2.1 CI gate passed; awaiting owner review. No stable production signing or backup/recovery yet: test data only. The test APK has no new UI; verify launch and existing Garage/Odometer flows on Android. In-place upgrade depends on matching signing identity. Do not uninstall an app containing important data. Branch `main` remains unchanged.

## Deferred within Phase 2
Default template seeding, repositories with same-vehicle and archive validation, calendar/mileage computation, stale-cycle invalidation, service transaction coordinator, receipt file lifecycle, UI and notification scheduling. Workshop and prior expense reference FKs are later phase migrations.
