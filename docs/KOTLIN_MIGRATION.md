# Native Kotlin migration

Phase 6.0 update (2027-01-01): the Kotlin Personal 0.0.5.04 baseline is promoted to main, with migration/kotlin-native retained as the historical branch. Native CI targets main and feature/obd2. [Current scope](PHASE_6_SCOPE.md). The checkpoints below preserve the historical migration record; project location, package ID and schema remain unchanged.

## Decision and scope

Owner chose native Kotlin after the diagnostic APK installed on the head unit (Flutter diagnostic APK failed to install). Owner reported 15 MB RAM/PSS and startup “0.9 ms”; the precise startup unit has not been independently confirmed. Flutter ARM64 compatibility may explain the install failure but the cause is not verified. Phone tests are preferred for now while the owner travels; no immediate head-unit acceptance required.

Flutter .05 source in this branch is the reference for feature parity. Owner chose a fresh independent Kotlin database: do not migrate Flutter data. The owner accepted K3 on phone and requested a parity audit before Phase 2.4. See [feature-by-feature audit](FLUTTER_KOTLIN_PARITY_AUDIT.md); parity is not yet complete; .09 addresses the agreed functional gaps below. The native project remains in `kotlin-prototype/` during migration; historical Flutter and diagnostic branches are retained. Native Views, system SQLite, API 24 minimum, no runtime dependencies beyond Android, no NDK/Flutter in native CI. Existing product specs and data invariants remain applicable.

## Checkpoints

| Step | Scope | Status |
|---|---|---|
| K1 | Native v4 DB and Garage/odometer core; clean initial state, persistent active selection, diagnostics | Accepted by owner on phone; CI passed |
| K2 | Finish Garage parity (photo storage, theme, UI navigation/polish); port full maintenance engine/repository and its tests | Accepted by owner on phone |
| K3 | Port maintenance dashboard/filter, starter/custom schedule creation, editing and initial basis .05 | Accepted by owner on phone |
| K4 | Flutter-to-Kotlin data transfer | Cancelled by owner: Kotlin starts with its own database; no Flutter data import. Synthetic WAL checks remain useful but do not provide backup/restore. |
| Parity .09 | Fix functional gaps; discuss modern native UI | Owner reported installed and safe on phone; CI details not independently checked. |
| UI .10 | Native shared styles, icon navigation, Home | Accepted by owner on phone |
| UI .11 | Garage/forms/history | Accepted by owner on phone |
| UI .12 | Maintenance/Settings | Accepted by owner on phone |
| UI .13 | Adaptive landscape/lifecycle/performance review | Accepted by owner on phone; CI details not inspected |
| Phase 2.4 | Quick Complete and simple correction | .01 accepted on phone; CI not independently inspected |
| Phase 2.5.1 | Service Record foundation | .02 implemented; phone acceptance not explicitly reported |
| Phase 2.5.2 | Maintenance integration | .03 implemented; owner testing |
| Phase 2.5.3 | Service History and UI polish | .04 accepted on owner phone |
| Phase 2.5 UI revision | Full-page Record/Edit Service | .05 implemented; CI and phone acceptance pending |

## K1 implementation

- Fresh test database using SQLiteOpenHelper version 4. Schema comes from `test/schema/drift_schema_v4.json` and exact ten starter template seed rows in the original Dart DB source. `scripts/generate_native_schema.py` generates/validates the SQL asset without Flutter. CI verifies the asset is consistent. No sample vehicles or maintenance history are bundled. SQLite foreign keys are enabled, unsupported upgrades fail without destructive reset.
- Native add/edit/archive/select cars with brand/model/year, optional profile fields (except photos), persisted active selection. Atomic vehicle+initial mileage+selection and archive+selection. Manual odometer history add/edit/delete, explicit car IDs, existing chronological and duplicate validation; last reading cannot be deleted and linked service readings cannot be modified before reconciliation is ported. Archived histories stay readable.
- Retain PSS/startup diagnostics. Maintenance screens, theme and photos are not included in this checkpoint. Do not treat K1 as full Phase 1 or .05 parity.
- Native test ID `com.carousis.carbuddy.kotlintest`, no shared UID, Android backup disabled. Original `com.carousis.carbuddy` and earlier diagnostic IDs unchanged. Native APK is signed with the pinned CarBuddy certificate, ABI-independent, same 25 MB size cap and ZIP compression 6.

## K1 phone acceptance

Install only `car_buddy_kotlin_test_0.0.1.06_universal_release.apk` alongside existing CarBuddy and diagnostics. Use test data. Confirm the garage is empty on first launch. Add Suzuki Aerio and Toyota Avanza with separate readings; switch active cars; restart and verify persistence. Add a backdated valid reading, reject contradictory mileage, duplicate and invalid dates; edit and delete an unlinked manual reading; reject deleting the only remaining reading. Archive one car, verify the other is active, archived history is retained. Open diagnostics, optionally capture PSS/startup. No need to test head unit at this checkpoint. Owner reported the APK works safely on the phone and authorized K2; individual checklist results were not reported.

## K2 implementation — 0.0.1.07-kotlin

- Garage/Home/Settings native navigation, active-car summary, archive/history access, date picker and persistent system/light/dark theme. Diagnostics remain accessible in Settings.
- Optional photo picker uses Android's document picker without storage permissions. Copies to private `filesDir/vehicle_photos/<uuid>.png`, checks a 20 MiB input limit, samples the longest edge to at most 1200 pixels, applies supported EXIF orientation and re-encodes without source metadata. Thumbnails are sampled to 216 pixels. Cancel discards staged photos; replace/remove cleans the previous managed file after database commit only when unreferenced. Originals are never modified. Dialog drafts are not restored across activity recreation; an interrupted process can leave an unreferenced copy. Flutter photo transfer was later cancelled; independent Kotlin backup remains unimplemented.
- Pure maintenance engine now covers date/km/combined intervals, calendar clamps, missing baselines, completion precedence, status priority and one-cycle adjustments. Native SQLite repository adds templates, per-car schedules, schedule edits/enable/disable, current mileage, completion history reads, stale adjustment checks and atomic cycle cleanup. Dashboard filtering/sorting and details are available as data models; K3 implements the visible Maintenance tab and schedule forms. No completion/service writes, adjustment UI, notifications or Phase 2.4 work yet.
- Explicit snapshot reads replace Flutter reactive streams; K3 must refresh on navigation, resume and successful writes.
- No schema, application ID, signing identity, production files, runtime package dependency, or permission changes. System SQLite and existing v4 data remain in place. Robolectric 4.16.1 is a **unit-test-only** dependency for real SQLite repository tests (API 28); it is not included in the release APK.
- Tests added: pure calendar/due/dashboard rules and repository tests for templates/scheduling, car isolation, persistence, stale adjustments, validation and settings/photo references. Local schema generation/validation and Git whitespace checks passed; Android compilation, lint, unit tests and APK size must be verified by CI. No CI polling requested.

## K2 phone acceptance

Install the expected `car_buddy_kotlin_test_0.0.1.07_universal_release.apk` **over K1 without uninstalling**, after the CI build succeeds. Use test data only.

1. Confirm previously entered cars, active selection and odometer history survive the update; original production CarBuddy still opens separately.
2. Switch Home/Garage/Settings; add/edit/select/archive a test car and navigate back from history. Verify date picker and manual date entry.
3. Choose an ordinary photo, save, restart and check both Home and Garage. Replace a photo, cancel an edit and verify the original remains; remove and save. Confirm the gallery source is unchanged. Try invalid/oversized files if available.
4. Select Light, Dark and System; restart and verify theme persists without changing active car or records.
5. Open Settings → Device diagnostics; optionally record PSS and startup with the displayed units. The maintenance UI is not part of K2. No head-unit test required now.

Owner subsequently reported that K2 installed and worked safely on the phone and authorized K3. The complete checklist and CI byte report were not independently inspected.

## K3 implementation — 0.0.1.08-kotlin

- Add Maintenance navigation and Home shortcut. The dashboard reads only the active non-archived car, shows current mileage, total status counts, all five filters and urgency-sorted schedules. It distinguishes empty garage, empty schedules, no filter match, and retryable errors.
- Add schedule from a starter template or custom task. Already-added templates are disabled per car (also when a schedule is disabled). Copy the defaults into a schedule and allow edits without changing the shared template. Template examples are not manufacturer recommendations.
- One form serves new and existing schedules: enter mileage, time (days/months/years), or both by leaving unused intervals blank, and enter warning thresholds. Automatic initial basis is today's date at form opening and the selected car's last recorded mileage. Manual add mileage falls back to the captured reading when blank; blank edit mileage/date remain unknown. Actual completion still overrides initial tracking. Review uses existing due rules and explicitly shows the status and effective dues before Save.
- Detail displays effective and original due, basis, intervals, warning thresholds, and missing values. Edit changes initial basis/name/interval/warnings; enable/disable confirms possible cycle cleanup and retains schedule identity/history. Cycle edits are confirmed at review. No hard delete, completion write, automatic schedules, expense or notifications.
- Refresh the native snapshot on entering Maintenance, successful writes and app resume. Switching car resets the detail/filter; the edit dialog captures the explicit car ID. Dialog drafts are not restored after activity recreation. Native Android Views only; no asset, runtime dependency, schema, signing, permission, application ID or production data changes.
- Tests added for initial basis/defaults, actual completion priority, retained vs cleared adjustment preview, preview/save agreement and absence of synthetic service/odometer records, plus a Robolectric native UI flow for template review/cancel/save and switching cars. Local schema generation and Git whitespace checks passed. Android compile, tests, lint, APK size and owner verification are pending CI; no polling.

## K3 phone acceptance

After successful CI, install `car_buddy_kotlin_test_0.0.1.08_universal_release.apk` over K2 without uninstalling. Use test data only.

1. Check existing cars, photos, theme and readings. Enter Maintenance with an active car; check an empty list, then select a starter template. Review and cancel; no schedule should appear. Add it again and Save; the template is disabled in the picker for that car.
2. Add custom time-only, mileage-only and combined tasks. Try invalid/empty intervals; verify validation, date picker, default/manual tracking basis and review matching the saved due values. No new odometer or service rows should be created.
3. Open detail; verify original/effective dues and basis. Edit an interval or initial basis; cancel before confirming, then save. Disable/re-enable and check the five filters and summary. Update odometer and re-open Maintenance to recalculate.
4. Switch cars and check that schedules do not leak and the starter template is available for the other car. Restart in light/dark theme; test Back from detail and return from background. No head-unit test required.

Owner accepted K3 and chose an independent Kotlin database. Parity audit comes before Phase 2.4; see [audit](FLUTTER_KOTLIN_PARITY_AUDIT.md).

## Historical K4 compatibility investigation — superseded

**Owner decision:** No Flutter data transfer is required. The following records prior exploration, not an active plan or a gate for Flutter-to-Kotlin upgrade. Kotlin update safety and user backup/restore remain separate future needs.

Owner confirmed K3 installed and all functions are safe on the phone and authorized K4. Keep `com.carousis.carbuddy.kotlintest` separate from production, without altering or importing production data.

### Path mismatch — blocker

- Flutter's code uses `driftDatabase(name: 'carbuddy')` and `getApplicationDocumentsDirectory()` for managed photos. The [drift_flutter documentation](https://pub.dev/documentation/drift_flutter/latest/) specifies `carbuddy.sqlite` in the documents directory. On Android the documents API is backed by Flutter's [PathUtils.getDataDirectory](https://pub.dev/documentation/path_provider/latest/path_provider/getApplicationDocumentsDirectory.html). The exact path and sidecars on a device are not yet measured.
- Kotlin uses `SQLiteOpenHelper(context, "carbuddy.sqlite", ...)`, which opens `context.getDatabasePath("carbuddy.sqlite")`, and saves photos relative to `context.filesDir`. These are different roots. Identical schema and app ID alone **do not migrate the file or photos**; a native launch at the production ID could look empty and create another database.
- Do not switch the production application ID, change live paths, delete sidecars, or assume same-signature rollback is safe. Android can reject APK downgrades; schema and file changes can make old code unsafe. No rollback/restore feature exists yet.

### Synthetic verification

- Python/SQLite tests build a disposable v4 fixture using the checked-in Drift-derived SQL. With WAL auto-checkpoint disabled they demonstrate that copying only the main file can omit committed rows, while SQLite's online backup includes committed WAL data. Tests verify vehicle, photo reference, odometer, active car/theme, maintenance/completion, schema version, integrity, foreign keys, failed transaction rollback and snapshot independence. **Host SQLite tests only**: they do not prove an Android/Flutter backup implementation.
- Robolectric tests use synthetic separate directories to demonstrate Kotlin does not automatically find the source, then place a closed v4 synthetic DB at the actual native helper path to check repository reading and unsupported-version non-destructive failure. These tests do not run Flutter, prove the Android path-provider implementation, migrate an active WAL, validate a real photo decode, perform a signed APK upgrade or implement restore.
- `python3 -m unittest discover -s test/kotlin_migration -v`: 3 passed locally. Schema generation/validation passed locally. Android tests, build and signed APK remain for CI; owner requested no polling.
- No live restore code, database path switch, user-facing migration, Android package/signing/schema/permission changes, or new runtime dependencies. The test workflow includes the Python experiments before existing Kotlin tests and signed release verification.

### Historical proposed gates — cancelled for Flutter data transfer

1. Create an isolated **Flutter baseline and Kotlin successor** with the same non-production application ID, same certificate and increasing version codes; ensure they can be installed on the same phone without uninstalling. Current Flutter diagnostic is ARM64 and failed on the head unit; phone testing is acceptable. Do not claim the current .08→.08 Kotlin update validates a Flutter-to-Kotlin transition.
2. Verify exact runtime source database and photo locations on that test app; capture WAL state, including committed data not yet checkpointed. Add representative multi-car, photo, theme, maintenance and legacy records; compare before/after values and constraints.
3. Design and implement an explicit fail-closed migration with a consistent SQLite snapshot, safe file staging, validation and recovery; never overwrite existing data or silently initialize on mismatch/failure. Test interrupted copy, corrupt/unsupported schema, missing photo, insufficient storage and competing destination.
4. Implement and test recovery/rollback with independent validated backup including photos. Validate Android package-manager downgrade restrictions and compatible schema versions rather than assuming the older APK can be reinstalled. Execute synthetic signed update on a phone and record results before considering production ID.

The Flutter data-transfer plan above is cancelled. Do not switch the Kotlin test ID onto Flutter data. Parity gaps and the owner’s UI direction should be reviewed before Phase 2.4; independent backup/restore remains unimplemented.

## Build verification

CI on `migration/kotlin-native` runs only Android SDK + Gradle, checks SQL snapshot and seed, Kotlin unit tests and lint, signs universal release, validates package ID/certificate/launch activity/size and ensures no `.so` or old synthetic fixture is bundled. Current local environment has no Android SDK/Gradle; host SQL validation is available. CI and device status must be reported separately.

### K1 CI result — 2026-12-31 (JKT)

- [Run 52853208138](https://github.com/Carousis/CarBuddy/actions/runs/52853208138) passed at source commit `dea6c927ec6a11fb232381938364ed17036a50b5`. The initial run failed GestureBackNavigation lint; native API 33+ callback and API 24–32 fallback corrected it. SQL verification, Kotlin unit tests, Android lint, signed release and ID/certificate/size checks all passed.
- Signed APK: 669,692 bytes (0.67 MB), outer artifact ZIP: 662,869 bytes. No `.so` files, no new runtime dependencies, no bundled vehicle fixture; +9,911 bytes versus Kotlin diagnostic baseline (659,781 bytes). [Download test APK ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52853208138/artifacts/18282357938); [verification report](https://github.com/Carousis/CarBuddy/actions/runs/52853208138/artifacts/18281928731). Actual package `com.carousis.carbuddy.kotlintest`, versionCode 6, versionName `0.0.1.06-kotlin`.
- Owner reported phone acceptance; detailed runtime SQLite checks were not independently observed; no head-unit test required at this checkpoint. Flutter-to-Kotlin production upgrade is not being pursued.

### K2 CI status

- [Native workflow on migration branch](https://github.com/Carousis/CarBuddy/actions/workflows/kotlin-prototype.yml?query=branch%3Amigration%2Fkotlin-native)
- Expected artifact: `car_buddy_kotlin_test_0.0.1.07_universal_release`. CI verifies the isolated package, certificate and byte budget; actual build result, APK bytes and delta are not yet measured. Owner requested no CI polling.

- [Initial K2 run 52855799949](https://github.com/Carousis/CarBuddy/actions/runs/52855799949) failed in the unit-test runtime dependency resolution: Maven Central returned HTTP 429 for `org.robolectric:nativeruntime-dist-compat:1.0.18`. Schema validation, debug/release Kotlin compilation and test Kotlin compilation completed; unit-test execution, final lint result, signing and APK verification did not complete.
- CI retries the test/lint command up to two times (30/60 seconds) only when the log contains HTTP 429. Other failures and exhausted retries still fail the build. No app source, dependency version, schema, application ID or signing changes; APK remains .07. New CI result pending; no polling.
- [Second K2 run 52857009398](https://github.com/Carousis/CarBuddy/actions/runs/52857009398) hit the same HTTP 429 on all three attempts for the same pinned native-runtime JAR. Change only resolution of `org.robolectric:nativeruntime-dist-compat` to the [Google Cloud hosted Maven Central mirror](https://docs.cloud.google.com/docs/buildpacks/java#google_cloud_hosted_maven_central_mirror) using an exclusive Gradle module filter. Configure [Robolectric runtime SDK downloads](https://robolectric.org/configuring/) to use that same mirror. All other Gradle dependencies still use the original repositories. Retain unit tests, lint, retries, release gates and pinned versions. Mirror accessibility and test results on the CI runner remain unverified; no polling.


### K3 CI status

Owner reported the APK installed and worked safely; CI details were not independently checked. Expected artifact: `car_buddy_kotlin_test_0.0.1.08_universal_release`. [Native workflow](https://github.com/Carousis/CarBuddy/actions/workflows/kotlin-prototype.yml?query=branch%3Amigration%2Fkotlin-native). Same package, certificate and byte cap. APK size and tests not yet verified; owner requested no polling.

- [Initial K3 run 52860811223](https://github.com/Carousis/CarBuddy/actions/runs/52860811223): schema validation and application debug/release Kotlin compilation completed; unit-test compilation failed on a missing RobolectricTestRunner import in MaintenanceScreenTest. Add the import without disabling tests or changing application code. Unit tests, final lint and signed .08 APK still pending the next run; no polling.


## Parity checkpoint — 0.0.1.09-kotlin

- Blank actual odometer, separate last recorded mileage, history source/latest marker, and direct Add car from empty Home.
- Guard dirty vehicle, reading and schedule forms on Cancel/Back; photo changes/preparation are included. No prompt after save or for unchanged input. This does not restore drafts after Activity destruction.
- Schedule mode selector (Mileage/Time/Both), required active thresholds (explicit 0 permitted) and live due/status preview; existing Review/Save and repository validation retained. No new service/completion functionality.
- [Native UI direction](NATIVE_UI_DIRECTION.md) approved by owner; implementation deferred until .09 phone acceptance: no new UI dependency or redesign in this checkpoint. Activity recreation/photo picker and synchronous DB performance remain known risks. No Flutter data transfer, schema change, package/signing change, runtime dependency or new permission. Phase 2.4 remains paused.
- Local checks: `python3 scripts/generate_native_schema.py`, `python3 -m unittest discover -s test/kotlin_migration -v`, `git diff --check`. Android SDK/Gradle unavailable in local workspace; Android compilation, lint, Robolectric tests and signed APK bytes/delta pending CI (no polling).
- Expected APK: `car_buddy_kotlin_test_0.0.1.09_universal_release.apk`. [Native CI](https://github.com/Carousis/CarBuddy/actions/workflows/kotlin-prototype.yml?query=branch%3Amigration%2Fkotlin-native). Install over .08, no uninstall. On phone with test data, verify records retained, blank reading blocks Save, changed Cancel/Back offers Keep editing/Discard, history marks latest and displays source; check photo choose/remove/cancel. Verify template/custom schedule in all three modes, clearing active warning is rejected, entering explicit 0 works, preview matches review and detail, cancellation leaves schedules unchanged. Head-unit testing deferred; no real data before verified recovery.


## UI modernization — 0.0.1.10-kotlin

Owner accepted .09 on phone and authorized .10. Implement [approved UI direction](NATIVE_UI_DIRECTION.md) using Android Views, UiStyle.kt, platform light/dark styles, color/dimension resources and four original vector icons. Home is now card-based with actual mileage, active vehicle photo/fallback, real maintenance summary and existing add reading/history/maintenance/switch car actions. Empty Home retains Add car and Garage. Basic wide Home columns only; other screen layouts and navigation rail remain later work. No Quick Tools, schema, application ID, signing, runtime dependency, permission or business logic changes; no Phase 2.4.

- Local verification: schema generator verified 14 tables, 11 indexes, 10 templates and empty garage (SQL unchanged); 3 host SQLite WAL/rollback tests passed, resource XML/reference/contrast checks and Git whitespace checks passed. Added Robolectric coverage for active-car counts, navigation, empty Home and explicit dark/light preference. Existing tests retained. Gradle/Android SDK not installed locally; Android compilation, lint, Robolectric tests, signed APK size and performance pending CI/device. Do not poll CI.
- Expected artifact: `car_buddy_kotlin_test_0.0.1.10_universal_release.apk`. [Native CI](https://github.com/Carousis/CarBuddy/actions/workflows/kotlin-prototype.yml?query=branch%3Amigration%2Fkotlin-native).
- Phone acceptance: update .09 without uninstall, verify data/photo/theme retained. Confirm empty and populated Home, actual km/date, reading form/dirty guard and history, switch cars and compare summary with Maintenance, schedule edits, archive behavior, all four nav destinations and Back. Toggle explicit Light/Dark/System, rotate phone and test long labels/large fonts. Compare .09 and .10 PSS/startup on same device when possible; head-unit testing can wait. Use synthetic data until backup/recovery exists. No .11 until owner acceptance. Draft recreation, UI-thread DB work and full adaptive navigation remain outstanding.

## UI modernization — .11 and .12

Owner accepted both checkpoints on phone. .11 reused UiStyle for Garage and odometer forms/history, .12 for Maintenance and Settings. Existing validation, dirty guards, preview/review/save, filters and persistence retained. Owner accepted low-resolution thumbnails for memory efficiency. CI results and APK bytes were not independently inspected.

## UI modernization — 0.0.1.13-kotlin

Owner accepted .12 on phone and authorized .13. See [UI direction](NATIVE_UI_DIRECTION.md) for layout rules. Preserve all prior functionality, native Views, unchanged SQLite v4, ID, signing, permissions and zero additional runtime dependencies. No Quick Tools or Phase 2.4.

- Adaptive landscape rail, responsive Home width after rail, rotation/resize keeps dialogs and picker callback in memory. Restore page/history/filter/detail after Activity recreation; show a notice if an open form was lost. Actual process death, other configuration recreation and photo picker with OS eviction can still lose uncommitted drafts; orphan staged photo risk remains on abrupt termination. Saved data is not modified by recreation.
- Home latest reading date uses a single limited SQL query with the same chronological ordering as history. Maintenance detail status uses the semantic status color. No changes to due calculations, photo encoding/thumbnail bounds or database schema. Large list performance and UI-thread DB latency still require measurement.
- Local validation: schema generator, three host SQLite WAL/rollback tests, XML validation, diff check. Added Robolectric regression for wide/narrow navigation, unsaved reading on layout change, history after rotation, latest date with a backdated reading and saved mileage. Android SDK/Gradle unavailable locally: compilation, lint, Android tests, signed APK bytes and RAM/startup not verified. No CI polling.
- Expected APK: `car_buddy_kotlin_test_0.0.1.13_universal_release.apk`. [Native CI](https://github.com/Carousis/CarBuddy/actions/workflows/kotlin-prototype.yml?query=branch%3Amigration%2Fkotlin-native).
- Phone acceptance: install over .12, without uninstalling. Verify all existing test records and photos, rotate Home/Garage/Maintenance/Settings, test large text, rotate while editing a car/reading/schedule and while choosing a photo, verify draft retained on normal rotation and Save/Cancel still correct. Open history and schedule detail/filter before rotation; verify target retained. Try narrow landscape (bottom nav), wider landscape (rail), Light/Dark, background/return. Actual process-death drafts are not supported. Compare settled PSS and cold first-draw timings in Settings on same device/settings/data; report median/range and actual APK size. Head-unit testing deferred until owner is ready; no real data before recovery. Await owner approval before choosing next scope.

Owner subsequently reported .13 installed and safe on phone. See [final migration review](KOTLIN_FINAL_REVIEW.md); individual test cases and CI results were not independently verified.

## Phase 2.4 — 0.0.2.00

Owner accepted .13 and authorized Quick Complete with simple correction; backup/restore now Phase 4, persistent drafts intentionally omitted. See [Phase 2.4 scope and verification](PHASE_2_4_SCOPE.md). Source implemented, Android CI and phone acceptance pending; no CI polling.

Owner installed .00 on phone and requested mandatory odometer for Quick Complete. 0.0.2.01 blocks blank mileage in new completion and correction; see [revised scope](PHASE_2_4_SCOPE.md). Existing nullable records and v4 schema retained. No CI polling.


## Phase 2.5.1 — 0.0.2.02
Owner accepted .01 and authorized standalone Service Record foundation. See [scope and verification](PHASE_2_5_SCOPE.md). Native schema v5 preserves previous v4 records, enables nullable item prices. No change in package ID, signing, runtime dependencies or permissions. CI and owner phone acceptance pending; no polling.


## Phase 2.5.2 — 0.0.2.03
Owner authorized maintenance integration. Implement optional manual task selection, current dashboard recommendations, preview of next regular intervals and atomic service/event correction including Quick Complete compatibility. No SQLite schema or dependency/permission/signing/application ID change. See [scope and test plan](PHASE_2_5_SCOPE.md). CI and owner phone acceptance pending; .04 gated, no polling.


## Phase 2.5.3 — 0.0.2.04
Owner authorized while testing .03. Native Service History and details, bounded 20-card pages, explicit same-car reads including archived read-only, edit/confirmed safe deletion. No new main destination, schema v5/signing/application ID/runtime dependency change. See [scope and verification](PHASE_2_5_SCOPE.md). Phase 2.5 owner acceptance pending; no Phase 2.6 or CI polling.


## 0.0.2.05 — UI-only service editor
Owner accepted .04 on phone and requested full-page Record/Edit Service. Native scrollable editor, fixed actions, guarded Back/Cancel/rotation, existing origin navigation; no storage, dependency, ID/signing or phase changes. CI and phone acceptance pending, no polling.


## Native Phase 2.6.1 — 0.0.2.06-kotlin

Phase 2.6.1 (.06) notification foundation: owner accepted .05 on phone and authorized Phase 2.6. Settings, Android permission/channels and explicit test notification implemented; no automatic scheduling yet. Android CI and owner acceptance pending. See [scope, settings and acceptance tests](PHASE_2_6_SCOPE.md). No runtime dependencies or SQLite schema changes; only POST_NOTIFICATIONS permission plus native platform channels and SharedPreferences. Master switch defaults off; user explicitly enables. The test notification is a single replaceable notification, not an actual maintenance reminder. No scheduler, boot receiver, exact alarm, background service or snooze yet. Four host SQLite tests passed and generated v4 schema matched byte-for-byte. Android SDK/Gradle unavailable locally; CI tests, lint, signed APK bytes/delta and owner phone acceptance pending. Do not poll CI.


## Native Phase 2.6.2/.3 — 0.0.2.07 and 0.0.2.08-kotlin

Owner accepted .06 on phone and authorized .07 automatic reminders and .08 snooze together. Both implemented in combined build 0.0.2.08; no separate .07 APK checkpoint. .08 Android CI tests/lint/build passed ([run 52913073612](https://github.com/Carousis/CarBuddy/actions/runs/52913073612)). Owner reported .08 and .09 safe on phone on 2026-12-31 and authorized .10 final regression; individual device test outcomes were not reported. .09 CI not independently inspected. .10 accepted as safe by owner on 2026-12-31; individual device/CI results not reported. Owner approved Phase 3 and authorized combined 3.1–3.3 (.02), then 3.4–3.6 (.05) while testing .02. See [Phase 2.6 scope and phone checklist](PHASE_2_6_SCOPE.md). One native inexact daily alarm, event-driven reconciliation after writes/resume/settings, actual mileage and date eligibility, odometer reminders and deduplication state in private preferences. Existing maintenance_snoozes table, per-task/cycle-bound snooze until local chosen reminder time, including cancel and expiry. No database migration, dependencies, exact alarm permission, background polling, asset or package/signing change. .09 still owns reboot/time-change restoration, grouped notifications and targeted deep links. CI not polled. Four host SQLite tests and byte-identical schema generation passed; .08 Android CI passed.

## Native Phase 2.6.4 — 0.0.2.09-kotlin

Owner authorized .09 while testing .08. Native per-vehicle groups, targeted Activity intents with stable vehicle/schedule identity and stale-target guards, plus recovery of the one inexact alarm after reboot/time/timezone/package replacement. New normal RECEIVE_BOOT_COMPLETED permission only. Deduplication and snooze metadata remain intact; no schema or dependency changes. See [scope and phone checklist](PHASE_2_6_SCOPE.md). Four host SQLite migration checks and schema generation passed. Android SDK/Gradle absent locally; CI tests/lint/build/size not independently inspected, no polling. Owner reported .08 and .09 safe and authorized .10.

## Native Phase 2.6.5 — 0.0.2.10-kotlin

Owner accepted .08/.09 on phone and authorized final regression. Minimal reconciliation hardening: cancel explicit test notification when master disabled or maintenance channel blocked. Add alarm replacement/cancellation and local DST/midnight regression coverage. No new dependencies/schema/permissions/package/signing/assets. Four host SQLite checks and byte-identical generated schema passed; Android SDK/Gradle absent locally; .10 CI tests/lint/build/size and phone acceptance pending, no polling. Canonical [QAChecklist.md](QAChecklist.md) includes every implemented native feature and future planned cases; keep it current with each checkpoint. Phase 2.6 closure and next phase await owner acceptance.


Native Phase 3.1–3.3: combined 0.0.3.02 candidate, see [phase scope and verification](PHASE_3_SCOPE.md). Owner reported .05 installed and safe on phone on 2026-12-31; separate .02 acceptance and individual cases not reported. Owner authorized Phase 3.7 (.06) final regression. Host checks passed; Android CI/device cases were not independently verified.

Owner reported 0.0.3.06 installed and safe on phone on 2027-01-01; general acceptance of Phase 3.7, not individual QA outcomes or independently verified CI. Owner authorized Phase 4.1 (0.0.4.00) Quick Tools and Inclinometer with disabled entry and explicit explanation if sensors are unavailable. See [Phase 4 scope](PHASE_4_SCOPE.md). .00 implementation pending device and CI verification; do not begin 4.2 without approval.

Owner approved animated Inclinometer revision (0.0.4.01) on 2027-01-01, before Phase 4.2; .00 acceptance/CI not reported. See Phase 4 scope; no backup implementation or phase advancement yet.

Owner approved replacement of the artificial horizon with an off-road dual-vehicle gauge (0.0.4.02) on 2027-01-01. Still Phase 4.1; .01 visual design rejected, individual device/CI results not reported. See [Phase 4 scope](PHASE_4_SCOPE.md) for verification and revised future versions. No Phase 4.2 work.
