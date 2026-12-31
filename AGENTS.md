# CarBuddy agent instructions

## Scope and authority

- Read README.md and all six documents in docs/ before starting a feature. PRODUCT_SPEC.md defines product behavior; DATA_MODEL.md defines data invariants; ROADMAP.md and TEST_PLAN.md define phase boundaries and gates. Resolve contradictions with the owner before implementation; do not silently expand scope.
- Current state: Phase 0 and Phase 1 accepted by owner on 2026-12-30. Phase 2.1 database and stable signing CI passed; owner reported same-APK reinstall success and explicitly authorized Phase 2.2 maintenance engine. Owner accepted Phase 2.2 and verified .01 in-place update and data retention. Phase 2.3.1 accepted by owner (.02 in-place update, no crash, data retained); Phase 2.3.2 accepted by owner (.03 installed, no crash); Phase 2.3.3 installed successfully by owner (.04, no crash); baseline micro update .05 authorized and implemented, verification pending. Later increments require owner review. See docs/PHASE_2_3_SCOPE.md. Keep bundled SQLite on legacy Flutter only; native uses system SQLite. Keep download ZIP compression level 6. Use test data only until backup/recovery.
- On `migration/kotlin-native`, owner selected native Kotlin + Android Views and system SQLite after head-unit diagnostics. Flutter remains the historical reference, no Flutter setup in native CI. K1, K2 (.07) and K3 (.08) accepted on phone. Owner chose a fresh independent Kotlin database; Flutter data transfer and cross-runtime upgrade are cancelled. Source audit found gaps in docs/FLUTTER_KOTLIN_PARITY_AUDIT.md; owner authorized .09 functional parity fixes and approved the UI direction in docs/NATIVE_UI_DIRECTION.md; owner accepted .09–.12 on phone and authorized .13 adaptive landscape/lifecycle/performance. .13 source implemented; Android CI and owner phone acceptance pending. Retain rotation-safe in-memory drafts; true Activity/process destruction can still lose unsaved drafts and pending photo selections. After .13 acceptance review remaining risks with owner; no automatic further phase. No Quick Tools or live engine implementation during modernization. Phase 2.4 remains paused pending explicit approval. Kotlin backup/restore remains unimplemented; do not poll CI unless owner requests it. See docs/KOTLIN_MIGRATION.md for incremental scope and gates; use synthetic/test data only and retain separate package ID; no production ID switch without explicit owner decision. Android only, English-first minimalist UI. Support multiple cars. No server, accounts, cloud sync, AI integration, paid APIs, analytics, ads, community features, motorcycle support, vehicle document vault or embedded map.
- OBD2 is Phase 7 only; no Bluetooth permissions/dependencies or hardware work in earlier phases.

## Engineering rules

- Kotlin migration: separate native UI, pure business rules, and SQLite repository; legacy Flutter uses feature-based MVVM with Riverpod; keep UI, state, pure business logic, repository/database and platform adapters separated. Keep handwritten code simple and readable. Avoid unnecessary abstractions, empty scaffolding, dependencies and speculative features.
- Local SQLite is the source of truth; preserve Drift v4 schema compatibility. Use explicit vehicle IDs and validated foreign keys; never infer a write target from mutable active-vehicle state.
- Atomic multi-table saves; rollback on failure. Reconcile notifications only after commit, with retry if scheduling fails. Do not duplicate costs or store independently mutable derived totals/statuses. Maintain historical snapshots.
- Use integer IDR, integer km, integer mL, local calendar dates and UTC metadata timestamps. Do not invent missing data. Respect nullable historical odometer.
- Use versioned migrations and test upgrades from prior schemas. No destructive migration, forced reset or deletion of user data to fix a bug. Archive vehicles by default.
- Data remain local. Request only necessary permissions at feature-use time; do not commit user data, backups, signing keys, tokens or credentials. Never store STNK, VIN/chassis/engine numbers or identity documents. Optional vehicle photos and service receipt images are allowed; inform users about privacy.
- Default templates are editable examples, not manufacturer-approved maintenance or safety guidance. Do not claim diagnostics, fuel estimates, tax amounts or phone angles are guaranteed accurate.
- Keep dependencies small, verify compatibility and licenses; pin reproducible versions and commit the application lockfile. Add packages only for the current phase.
- Follow docs/APK_OPTIMIZATION.md: build an ARM64 release-mode APK for Flutter or ABI-independent native Kotlin release APK, enforce the current byte budget, record actual APK size/delta, review assets and dependencies in every phase. Do not silently relax size gates.
- Name signed Flutter APKs `car_buddy_MAJOR.MINOR.PATCH.MICRO_arm64_release.apk`; Kotlin migration APKs `car_buddy_kotlin_test_MAJOR.MINOR.PATCH.MICRO_universal_release.apk`, with two-digit micro; pubspec version `MAJOR.MINOR.PATCH+MICRO`. Keep Android versionCode increasing via the CI run number and signing certificate unchanged.
- Keep changes narrowly scoped; preserve unrelated files and existing LICENSE. Record decisions and changes in the appropriate docs and CHANGELOG.md.

## Verification and handoff

For every implemented phase: run formatting, static analysis, meaningful unit/widget/integration tests, migration tests where applicable, and CI build. Record actual commands/results, artifact link, known limitations and manual test instructions. Never mark unrun tests as passing. Real-device notification, sensor, file sharing and OBD tests require owner participation.

Definition of done: requirements met; validated input; usable loading/empty/error states; offline persistence; critical business rules tested; previous features still pass; docs updated; APK built and manual acceptance completed where required. No release or phase advancement on failed gates. Commit only authorized changes; do not expose secrets. Keep a stable application ID/signing identity before real data is entered.


### .11 modernization update

Owner accepted .10 on phone and authorized .11 only. Garage and archived vehicle cards, active indicator, odometer history cards and vehicle/reading form labels reuse UiStyle. Existing actions, validation and dirty guards retained. No database, signing, package or dependency changes. Android compilation, lint, tests, APK size and device acceptance pending; no CI polling. Await .11 phone acceptance before .12; Quick Tools and Phase 2.4 remain paused.


### .12 modernization update

Owner accepted .11 on phone and authorized .12. Maintenance dashboard/status cards, detail, form headings and preview, and Settings appearance/system cards use existing UiStyle. Existing filters, review/save, validation and dirty guards retained. Thumbnail quality unchanged pending .13 review. No schema, signing, application ID or dependency changes. Source checks only; Android build/tests/lint and device acceptance pending. No CI polling. .13, Quick Tools and Phase 2.4 not started.
