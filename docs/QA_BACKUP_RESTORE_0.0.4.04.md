# QA report — CarBuddy 0.0.4.04 backup and restore

Date: 2027-01-01 (WIB). Tested commit: `f2a9d986219527b13af08552f812757f94e3e6f5` on `migration/kotlin-native`. Scope: Phase 4.2–4.3 only. No user data or physical devices were modified.

## Verdict

**Automated CI PASS; physical-device acceptance pending.** Ready for synthetic-data device testing, not certified as a sole backup for real user data.

## Evidence

- [GitHub Actions run #35](https://github.com/Carousis/CarBuddy/actions/runs/53031933420) completed successfully; job 164210221567.
- CI log: Kotlin compile and unit-test compile succeeded; `:app:testDebugUnitTest` executed (not cached/skipped); `:app:lintRelease` succeeded; 43 actionable tasks executed, build successful. No individual test XML or method status was archived. The six test methods below exist in the tested commit and have no exclusion in app Gradle configuration; their result is inferred from the successful suite, not separately observed method logs.
- Local host rerun: `python -m unittest discover -s test/kotlin_migration -v` — 10/10 passed; `python scripts/generate_native_schema.py` and byte comparison — identical v4 schema (14 tables, 11 indexes, 10 templates). CI also passed these checks.
- Signed release compile, certificate, package identity and APK size gate all PASS. Package `com.carousis.carbuddy.kotlintest`, versionName `0.0.4.04-kotlin`, versionCode 35. SHA-256 APK `3c6d881c65619309d41eca766b01edb80c0cd2760da320c547a0420282b064f9`. [APK ZIP](https://github.com/Carousis/CarBuddy/actions/runs/53031933420/artifacts/18356628188), 832,833 bytes compressed artifact (not raw APK size). [Build report](https://github.com/Carousis/CarBuddy/actions/runs/53031933420/artifacts/18357870665).

## Automated backup/restore cases

| Case | Test method / scope | Result |
|---|---|---|
| Round-trip | One synthetic car, odometer, PNG byte equality, remapped path, reminder settings; modified DB restored | PASS (suite) |
| Rollback | Inject exception after DB/settings replacement, before commit marker removal; original brand/settings/photo intact | PASS (suite) |
| Interrupted recovery | Simulate a pending journal, change DB/settings, open Store; restore original values | PASS (suite) |
| Invalid archive | Truncated ZIP and traversal path; original data remains, no escaped file | PASS (suite) |
| Missing file | Referenced photo deleted before export; backup rejected, DB unchanged | PASS (suite) |
| Unsupported schema | Manifest schema 99 rejected; active database unchanged | PASS (suite) |

## Additional independent host experiment

Created a disposable v8 SQLite fixture from `test/kotlin_migration/test_full_upgrade.py`. Added an archived second car, prior-purchase link, modified committed WAL odometer value, active-vehicle/theme setting and a synthetic photo. Checkpointed and closed database, packaged database/manifest/photo into temporary ZIP, reopened extracted database, compared all tables/rows and checked integrity/foreign keys/version. Simulated file replacement and rollback using same-directory atomic rename and verified exact initial bytes.

- 17 tables, 31 rows, 2 cars (one archived): **PASS**, exact row equality.
- Maintenance/snooze, service items and prior expense links, fuel, manual expenses, odometer, theme and active vehicle: retained.
- Photo bytes and manifest parity: **PASS**.
- SQLite integrity, foreign keys, v8 version: **PASS**.
- Replacement/rollback byte equality: **PASS**.

This experiment verifies the data format and host file-operation assumptions independently. It does **not** run the Kotlin archive parser, Android preference handling, SAF or actual startup recovery. Those are covered only to the extent described by the CI suite.

## Remaining risk and acceptance gates

| Canonical case | Automated evidence | Remaining |
|---|---|---|
| BKP-001 invalid files | Partial PASS: truncated/traversal/unsupported schema | CRC, duplicates, size limits, bad PNG, invalid FK/schema shape/preferences, and real file-picker path not independently exercised |
| BKP-002 parity | Partial PASS: one-car Android suite; multi-table host experiment | Actual Android two-car/full records and fresh install/device transfer |
| BKP-003 atomic restore | Partial PASS: injected failure and pending-journal recovery | Real process kill, disk-full, hard power-loss, retry after storage failure |
| BKP-004 SAF/cancel/error | Partial PASS: missing photo export rejected | File picker, cancellation, permissions/provider failures, actual destination write |
| BKP-005 lifecycle and performance | NOT RUN | Rotation/background, no duplicates, PSS, elapsed time, notification reconciliation on device |
| BKP-006 upgrade/regression | Partial PASS: CI sign/package/size, host migration and Kotlin regression | Actual in-place upgrade and device acceptance |

Known design limitation: Settings currently requires the live database to open, so recovery from a corrupted/unopenable active DB is not supported via the normal restore entry. Restore into a fresh install is intended but not device-verified. The archive is unencrypted. Interrupted staging can leave private unreferenced files. Document-provider failure may leave a partial destination archive; validation must reject it. Hard-power-loss durability not proved.

Recommendation: perform remaining device checks with disposable data first; do not treat this test build as sole backup for irreplaceable records. No full BKP checklist item is marked passed because physical/end-to-end portions remain untested. Do not start Phase 4.4 PDF until owner accepts backup/restore.
