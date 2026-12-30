# Native Kotlin migration

## Decision and scope

Owner chose native Kotlin after the diagnostic APK installed on the head unit (Flutter diagnostic APK failed to install). Owner reported 15 MB RAM/PSS and startup “0.9 ms”; the precise startup unit has not been independently confirmed. Flutter ARM64 compatibility may explain the install failure but the cause is not verified. Phone tests are preferred for now while the owner travels; no immediate head-unit acceptance required.

Flutter .05 is the reference for feature parity. Do not advance to Phase 2.4 until parity and data upgrade safety are verified. The native project remains in `kotlin-prototype/` during migration; historical Flutter and diagnostic branches are retained. Native Views, system SQLite, API 24 minimum, no runtime dependencies beyond Android, no NDK/Flutter in native CI. Existing product specs and data invariants remain applicable.

## Checkpoints

| Step | Scope | Status |
|---|---|---|
| K1 | Native v4 DB and Garage/odometer core; clean initial state, persistent active selection, diagnostics | Implemented; CI passed, phone acceptance pending |
| K2 | Finish Garage parity (photo storage, theme, UI navigation/polish); port full maintenance engine/repository and its tests | Pending |
| K3 | Port maintenance dashboard/filter, starter/custom schedule creation, editing and initial basis .05 | Pending |
| K4 | Synthetic same-package signed upgrade test, actual Flutter DB path/photo/WAL verification, backup/recovery and rollback; production ID switch only after owner acceptance | Pending |
| K5 | Resume original roadmap at Phase 2.4 | Blocked by earlier gates |

## K1 implementation

- Fresh test database using SQLiteOpenHelper version 4. Schema comes from `test/schema/drift_schema_v4.json` and exact ten starter template seed rows in the original Dart DB source. `scripts/generate_native_schema.py` generates/validates the SQL asset without Flutter. CI verifies the asset is consistent. No sample vehicles or maintenance history are bundled. SQLite foreign keys are enabled, unsupported upgrades fail without destructive reset.
- Native add/edit/archive/select cars with brand/model/year, optional profile fields (except photos), persisted active selection. Atomic vehicle+initial mileage+selection and archive+selection. Manual odometer history add/edit/delete, explicit car IDs, existing chronological and duplicate validation; last reading cannot be deleted and linked service readings cannot be modified before reconciliation is ported. Archived histories stay readable.
- Retain PSS/startup diagnostics. Maintenance screens, theme and photos are not included in this checkpoint. Do not treat K1 as full Phase 1 or .05 parity.
- Native test ID `com.carousis.carbuddy.kotlintest`, no shared UID, Android backup disabled. Original `com.carousis.carbuddy` and earlier diagnostic IDs unchanged. Native APK is signed with the pinned CarBuddy certificate, ABI-independent, same 25 MB size cap and ZIP compression 6.

## K1 phone acceptance

Install only `car_buddy_kotlin_test_0.0.1.06_universal_release.apk` alongside existing CarBuddy and diagnostics. Use test data. Confirm the garage is empty on first launch. Add Suzuki Aerio and Toyota Avanza with separate readings; switch active cars; restart and verify persistence. Add a backdated valid reading, reject contradictory mileage, duplicate and invalid dates; edit and delete an unlinked manual reading; reject deleting the only remaining reading. Archive one car, verify the other is active, archived history is retained. Open diagnostics, optionally capture PSS/startup. No need to test head unit at this checkpoint. Actual phone acceptance pending.

## Build verification

CI on `migration/kotlin-native` runs only Android SDK + Gradle, checks SQL snapshot and seed, Kotlin unit tests and lint, signs universal release, validates package ID/certificate/launch activity/size and ensures no `.so` or old synthetic fixture is bundled. Current local environment has no Android SDK/Gradle; host SQL validation is available. CI and device status must be reported separately.

### K1 CI result — 2026-12-31 (JKT)

- [Run 52853208138](https://github.com/Carousis/CarBuddy/actions/runs/52853208138) passed at source commit `dea6c927ec6a11fb232381938364ed17036a50b5`. The initial run failed GestureBackNavigation lint; native API 33+ callback and API 24–32 fallback corrected it. SQL verification, Kotlin unit tests, Android lint, signed release and ID/certificate/size checks all passed.
- Signed APK: 669,692 bytes (0.67 MB), outer artifact ZIP: 662,869 bytes. No `.so` files, no new runtime dependencies, no bundled vehicle fixture; +9,911 bytes versus Kotlin diagnostic baseline (659,781 bytes). [Download test APK ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52853208138/artifacts/18282357938); [verification report](https://github.com/Carousis/CarBuddy/actions/runs/52853208138/artifacts/18281928731). Actual package `com.carousis.carbuddy.kotlintest`, versionCode 6, versionName `0.0.1.06-kotlin`.
- Phone acceptance and runtime SQLite round trip remain pending; no head-unit test required at this checkpoint. Production upgrade remains blocked.
