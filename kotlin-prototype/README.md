# CarBuddy Kotlin lab — decision experiment only

Base: Flutter 0.0.1.05, schema v4, commit 80a20224701eca235ed1ee93ae329d6ba66b22e1.
Do not merge or replace the production app. Existing Flutter source, migrations, CI,
version and signing configuration remain unchanged. This branch adds an isolated Android
project and comparison workflow.

## Scope

Native Kotlin Activity + Android Views (no Compose or Flutter), Android system SQLite,
same API 24 minimum / 36 compile and target. No new runtime dependencies, NDK, networking
or permissions. JUnit is test-only. The app displays two synthetic cars, latest mileage,
per-car schedules, latest actual completion precedence, date/km due calculation, and edits
to initial basis and enabled flag with persistence. This is NOT feature parity:
no create/archive vehicles, schedule creation, theme, photos, complete service, adjustments
or snooze UI, or full existing engine/repository parity. Status and date handling are a
small sample, not a replacement engine. The lab opens a private copy of synthetic data.

CI builds the production Flutter control from the unchanged source, with all existing
format/analyze/test gates and ARM64 size/signature checks. It never distributes that
control APK. Also creates a SQLite fixture using the actual Drift database class (all
14 tables and seed templates), checks SQLite integrity and FK constraints, then builds
the native lab with unit tests and Android lint. Kotlin APK is ABI-independent;
no .so files, system SQLite instead of bundled SQLite. Both APKs must match the pinned
CarBuddy certificate and both obey the same 25 MB size cap. The native job summary
records actual signed APK bytes and release build seconds; use job timestamps for total
CI duration. Compare cache states across runs; the first run may be cold.
No claim of full feature-parity size/speed: the lab is smaller in scope.

## Readability comparison

| Area | Flutter production | Kotlin lab |
|---|---|---|
| UI | Feature widgets, Riverpod, GoRouter | MainActivity.kt, native Views |
| DB | Drift models/generated code and repositories | Store.kt, direct SQL/Cursor/ContentValues |
| Due rules | Existing full engine | Due.kt, pure Kotlin sample |
| Test | Existing automated suite | DueTest.kt, real Drift-generated fixture validation |

Direct Kotlin SQL is easy to debug and avoids code generation, but requires manual
mapping and careful transactional/migration testing. Native Views are lean; richer UI
can become verbose, so keep composable helpers/XML if the prototype succeeds.
Avoid declaring Kotlin easier solely from line count: functionality differs.

## Database and signing migration risk

- Production ID: com.carousis.carbuddy. **Lab ID: com.carousis.carbuddy.prototype.**
  The same permanent PKCS12 key and pinned public SHA-256 certificate are used on this
  explicitly scoped trusted push workflow. The lab will coexist, not overwrite or read
  production data. No real user records are copied, no key material is uploaded.
- SQLite format is portable; Drift's actual schema stores UUID-format text IDs, SQL
  snake_case, INTEGER booleans, Unix seconds for DateTime and local ISO dates for date
  fields. The lab uses the exact v4 schema, not a parallel schema or Room reset.
- On an eventual migration, discover and verify the actual Drift file path (typically
  app_flutter/carbuddy.sqlite, not Android's default databases directory), including WAL
  handling and private photo paths. Reuse same ID and certificate, use versionCode
  greater than the installed Flutter split APK (2000 + Flutter workflow run number),
  never delete/recreate schema. Confirm system SQLite supports all production queries.
- Sign and test a separate **synthetic-only** Flutter-to-Kotlin upgrade in an
  emulator/disposable device, then verify round-trip edits and re-open by Flutter if
  rollback is needed. A switch/rollback on the owner's real phone is not authorized.
  Backup/recovery and migration from v1-v3 remain unverified by the lab. Android's
  app-private storage is not shared just because signature matches.

## Manual acceptance

Install the APK named car_buddy_kotlin_lab_0.0.1.05_universal_release.apk
without uninstalling CarBuddy. Verify both icons are present, open lab, check Aerio
104500 km and Avanza 80000 km, switch cars, edit a baseline and disable/enable,
close/reopen to verify persistence. Lab's oil completion must override initial basis.
If the SQLite check fails, the lab displays an error; no production data touched.
Device test and production migration are pending.

## Results

Known historical Flutter signed APK: 20,221,559 bytes (Phase 2.1),
20,221,567 bytes (Phase 2.2 .00). Owner reported ~5 minutes optimized CI.
These are historical reference points, not the current .05 measurement.
See [comparison CI](https://github.com/Carousis/CarBuddy/actions/workflows/kotlin-prototype.yml)
for exact run measurements. No local Kotlin/Android or Flutter SDK in the current
workspace; no claim that the new CI gates have passed until the run reports success.
