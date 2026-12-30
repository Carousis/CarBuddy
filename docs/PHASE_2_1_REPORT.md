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
- Full Flutter analyze and tests, actual runtime migration verification, and ARM64 release compilation are pending CI. The available Windows Flutter 3.13 is incompatible with this project; the new standalone SDK CLI intermittently disappeared and native SQLite asset hooks could not be run through the CLI. Do not mark these tests passed or advance to Phase 2.2 on this evidence alone.
- The Phase 1 baseline remains 20,090,487 bytes APK and 9,622,330 bytes ZIP. No new APK measurement yet. Owner authorized upload to phase-2.1-database and full CI verification; main remains unchanged.

## Deferred within Phase 2
Default template seeding, repositories with same-vehicle and archive validation, calendar/mileage computation, stale-cycle invalidation, service transaction coordinator, receipt file lifecycle, UI and notification scheduling. Workshop and prior expense reference FKs are later phase migrations.
