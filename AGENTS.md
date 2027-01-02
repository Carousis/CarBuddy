# CarBuddy agent instructions

## Current authority — owner-approved native UI cleanup (2027-01-02)

Owner approved all twelve UI pitch previews, with explicit revision: schedule edit and pause/play icons must sit alongside the schedule name inside its card, not in navigation header or overflow. Keep local native Views, theme, Home shortcuts, all underlying actions/data and display-only regional rules. Apply compact subpage headers/landscape rail, collapsible completion history and one snooze dialog, tappable service/expense records, item delete icon, editable category with dropdown, no repeated fuel status, consistent odometer wording, distinct regional settings, single Service Book form Back, and notification Advanced grouping. No new functionality, schema, dependencies, app ID or signing. Owner subsequently approved version .16, commit and push to main, and explicitly requests polling this CI run. No further changes to production code or phase advancement. Host 21/21 PASS, native 202/202 PASS (55 historical), release lint 0 errors/38 warnings, generated schema unchanged; see QA checklist. Physical portrait/head-unit acceptance and signed APK remain pending.

## Current authority — .15 final display-only / REG-11 commit (2027-01-02)

Owner explicitly authorized committing and pushing the tested display-only and REG-11 changes to main, retaining version .15. Local verified native 200/200 PASS, host 21/21 PASS and release lint 0 errors/30 warnings; physical acceptance remains pending. Next audit native UI for redundant controls, repeated information and portrait/landscape navigation; recommendations only until owner approves implementation. No CI polling or Phase 5 closure.

## Current authority — .15 REG-11 localization repair (2027-01-02)

Owner authorized separate fix on existing uncommitted display-only workspace. Missing workshop stays null in expense read model; shared resource-backed fallback in Expense Report and Service Book PDF, preserve literal user names. Keep version/schema/business logic and display-only changes; no commit, push, signing or CI polling/Phase 5 closure. Host 21/21 PASS, schema identical; native 200/200 PASS including 55 historical, release lint 0 errors/30 warnings, combined build successful. Actual device/print checks pending. See QA checklist.

## Current authority — display-only regional settings revision (2027-01-02)

Owner clarified all Regional Settings are presentation labels/formats, not physical unit converters. Currency/distance/volume/efficiency numeric values must remain identical across labels, including input and derived values. Retain existing integer distance and thousandths volume storage, existing business calculations and all saved records; do not reverse historic conversions. This supersedes prior conversion instructions below. See docs/LOCALIZATION_SCOPE.md and docs/QAChecklist.md (DO-01–12). Owner subsequently authorized implementation, removing independent Fuel Efficiency and L/100 km choices; derive efficiency label from Distance × Volume, ignore legacy preference. Keep .15, no schema/algorithm changes, no commit, push, CI polling or Phase 5 closure. Local host 21/21, independent JVM 30/30, Android 198/199 (55 historical PASS); only prior REG-11 fallback translation FAIL, release lint 0 errors/30 warnings, schema identical. Physical checks pending; see QA checklist.

## Current authority — .15 main lint repair (2027-01-02)

Owner reported CI #66 failed. Archived XML confirms all 190 Android tests passed; lint reported 50 StringFormatMatches errors (25 format arguments duplicated in EN/ID across 14 strings) and 24 nonblocking warnings. Match integer/Long placeholders to %d; preserve diagnostic font scale via explicit text. Keep lint enabled, .15 and main only, with no schema, signing, workflow or calculation changes. No CI polling.

## Current authority — .15 main CI regression repair (2027-01-02)

Owner merged localization and authorized fixing main CI #65 (run 53232252906). Kotlin compilation succeeded; 187/190 Android tests passed. Use Android legacy Indonesian resource qualifier and a locale-only Context override (original Context for supported System language) to preserve adaptive layout. Keep .15, main only, no schema, business logic, signing, dependency or workflow changes; no CI polling. See QA checklist for verification. Earlier feature-branch restrictions are historical.

## Current authority — .15 localization CI repair (2027-01-02)

Owner approved fixing build #63 (run 53230289872). Shared display units accept BigInteger fuel aggregates while preserving Long calls; print adapter receives localized Context. Host 21/21 PASS, schema unchanged; new overflow regression and Android compile/lint pending. Stay on feature/localization; no merge to main or CI polling. No version, schema, business calculation, dependency, signing or workflow changes.

## Current authority — regional settings/localization (2027-01-02)

Owner approved native en/id localization and regional settings. Currency display-only, never convert amounts. Canonical km/mL and calculations stay metric; no regional preferences in backup. Compact natural translations; preserve user text and stable identifiers. See docs/LOCALIZATION_SCOPE.md. .15 feature/localization second checkpoint: locale resources and independent regional UI wired; host checks pass, Android compile/lint and device acceptance pending. Keep main stable until validation. Feature CI QA only, no signing. New user-facing strings must be extracted into native resources during localization; no hardcoded UI strings in new localized features. No new dependencies, schema, signing or permissions; no CI polling.

## Current authority — .14 CI repair (2027-01-02)

Owner explicitly requested CI fix. Failed run 53220704284: 4 backup exports rejected schema v10 by stale v9 validation; 1 service workflow test expected overview controls while on schedule detail. Fix export validation and explicit Back to schedules in test. Keep .14 version, schema, signing; host 20/20 PASS, Android verification pending. No CI polling.

## Current authority — 0.0.5.13 personal-mode label cleanup (2027-01-02)

Owner approved removing redundant car names in single-car personal mode. Guard repeated labels on service/fuel/manual expense list and detail, full expense transactions, odometer history, maintenance overview and record/schedule/completion forms/review with existing MULTI_VEHICLE_ENABLED flag. Keep Home, Car Profile, Service Book PDF, archived history identification and notification context. No data, navigation, schema, signing, permission or dependency change. Host 19/19 PASS; native UI assertions added but Android/device checks not run locally; no CI polling.

## Current authority — 0.0.5.12 vehicle profile photo clarity (2027-01-02)

Owner requested a fix for blurry profile photos. Use actual view pixels for the square-crop thumbnails in Home, Settings/Garage and profile editor; keep decoded source bounded at 1200 px and retained avatars at 512 px maximum. Existing PNG files, picker/import/EXIF, backup/PDF, schema, app ID, signing, permissions and dependencies unchanged. Host 19/19 PASS, schema unchanged; Android graphics/UI tests added but not run locally, physical acceptance and signed APK pending. See docs/QAChecklist.md. Do not poll CI.

## Current authority — 0.0.5.11 historical linked odometer fix (2027-01-01)

Owner approved fixing the .10 historical record audit. Native Record Service, Record Fuel and Mark as Completed share transactional same-day insertion: give a new linked reading a chronological position by mileage, shifting only the sequence metadata of later readings on that date. Preserve reading IDs, dates, actual km, timestamps, source and linked records; exact observations reused; same-day exclusively owned corrections keep their existing position. Manual odometer entry/correction retains strict behavior. Cross-date contradictions remain blocked with adjacent mileage bounds; no soft override, duplicate-fuel confirmation or extra Quick Complete cost feature. Service history orders date then reading sequence. No schema, permissions, dependency, backup, app-ID/signing change. Local Android tests 176/176 PASS (historical 55/55), Kotlin probe 15/15, Python 19/19, schema unchanged and release lint PASS. Signed APK and device acceptance pending. See docs/QAChecklist.md. Do not poll CI.

## Current authority — 0.0.5.10 branding (2027-01-01)

Owner approved the generated Fuel & Service icon and transparent Glossy Swoosh wordmark on main. Use only optimized local WebP derivatives with original colors; keep the shared Home/header layout, accessible CarBuddy label and Settings shortcut. Android 24–25 use the legacy bitmap launcher; 26+ use adaptive launcher with inset foreground. No business, schema, dependency, permission, app-ID or signing change. Host 19/19 PASS, asset/XML checks PASS; Android tests/build/device and APK size pending. Do not poll CI.

## Current authority — 0.0.5.09 icon consistency (2027-01-01)

Owner approved .09 on main and documentation updates. Use compact native vector icons for Back, Home and Maintenance actions, active maintenance templates, reminders and Quick Tools; retain readable labels. Custom schedules and grouped reminders use generic maintenance icons. Expenses unchanged. Preserve schema, signing and dependencies. Host regression previously reported 19/19 PASS; Android build and device checks pending. Do not poll CI.

## Current authority — dual-window fuel estimation (2027-01-01)

Owner approved .07: independent long-term 20/30 and recent 8/12 interval estimates using .06 method hierarchy, stricter independent confidence, passive noise-aware missing-fill hint, manual shared recalibration, compact Home and dual Fuel Log chart. Main only; no schema, dependency, OBD, signing or backup changes. Host 19/19 PASS; Kotlin/Android/device and signed APK pending. Do not poll CI. See docs/FUEL_ESTIMATION.md and docs/QAChecklist.md.

## Prior authority — adaptive fuel estimation (2027-01-01)

Owner authorized 0.0.5.06 adaptive fuel estimation and additive native schema v9, optional capacity/gauge/full inputs, recalibration and old backup compatibility. Owner now defers OBD and requests deletion of unused feature/obd2; main only, no sync. Preserve migration and legacy Flutter history; no OBD new work or permissions. Host 17/17 PASS; Kotlin/device accuracy unverified; no CI polling. See docs/FUEL_ESTIMATION.md and QAChecklist.md. Earlier directions below are historical.

## Prior authority — Phase 6.0 (2027-01-01)

Owner approved the main-branch consolidation of personal Kotlin .04, Kotlin CI for main and feature/obd2, and a new feature/obd2 branch from updated main. Preserve migration/kotlin-native and legacy Flutter history. No OBD implementation, dependencies, permission, schema, app ID, signing or version change. Phase 6.1+ requires explicit owner authorization and remains experimental; no merge into main before actual hardware validation and owner approval. Owner currently has no ELM327 adapter. Keep simulator clearly labeled and never save simulated samples as real data; planned 6.1–6.3 can be fixture-based, hardware work starts 6.4. See [Phase 6 scope](docs/PHASE_6_SCOPE.md). No CI polling. Existing personal baseline is 0.0.5.04-kotlin on main; past migration instructions below are historical.

## Current personal baseline follow-up — 0.0.5.05

Owner approved weighted rolling fuel estimates, sample confidence and non-destructive reset on main, then fast-forward feature/obd2 to the same commit. No schema, app ID/signing, runtime dependencies or new OBD work. See [fuel scope](docs/FUEL_ESTIMATION.md). Host 15/15 PASS; Android/Kotlin and physical accuracy not verified locally. Phase 6.1 requires separate direction; do not poll CI.

## Prior Phase 5 authority (2027-01-01)

Owner reports 0.0.5.00 installed and generally safe on phone (not individual case evidence). Owner approved all Phase 5.3 personal-mode UI rework in one candidate 0.0.5.01, including launcher icon and wordmark. Target head unit: compact non-scrolling Home where screen fits, forms may scroll; Expenses visual dashboard, Fuel trend and maintenance progress. Garage feature and storage remain, but UI disabled using MULTI_VEHICLE_ENABLED=false; Car Profile in Settings. Do not implement multi-car compatibility, migration, mode switching or backup selection for this prototype; Car Management is deferred. Existing backup/restore remains intact. Preserve app ID/signing/schema and simple code; no runtime dependencies. No CI polling. See [Phase 5.3 scope](docs/PHASE_5_3_SCOPE.md). Phase 5.4 and later require owner direction. Emergency restore for an unopenable active DB remains deferred; no uninstall/clear of working app.

Owner reports 0.0.5.01 installed and safe on phone, requests adaptive Maintenance and Expenses layouts in the same revision 0.0.5.02. Wide landscape gets fixed top/navigation and independent two-column scrolling; portrait and constrained screens remain stacked. Existing details/forms stay scrollable, no new dependencies or business/database changes. Phase 5.4 remains gated.

Owner reports .02 layout did not change on their device. Fix .03 shares Home's wide-layout predicate across all three overview pages: landscape with >=500 dp content width after any rail and font scale <=1.3; no requirement for a nav rail or >=400 dp height. Below 280 dp height retain two columns with a single outer scroll so all actions remain reachable. Actual device dp and .03 acceptance not yet confirmed.

Owner accepted .03 as sufficient for now and authorized Phase 5.4 diagnostics in .04, without ADB. On-demand benchmark only; no polling/monitoring outside the explicit run. Use read-only actual page navigation and disposable synthetic SQLite with existing schema; no user record writes, new dependencies, permissions, schema, app ID/signing or backup changes. Do not optimize without measurements or advance to 5.5 without owner direction. See docs/PHASE_5_4_SCOPE.md.

Owner supplied two .04 head-unit diagnostic reports and accepts present performance. Owner authorized source memory/lifecycle audit only; completed against b7ff907dd998747f69eb71898872c7b750df33ac, with no confirmed leak requiring a runtime fix. Host 13/13 PASS; no heap/soak proof. See docs/PHASE_5_4_MEMORY_AUDIT.md. Keep version .04 and do not add speculative optimization. Phase 5.5 requires owner direction.

Owner approved combining Phase 5.5 and 5.6 final regression and personal release review. Current baseline 825ea2f37388619b213fad02135702899be31899; host 13/13 PASS, archive/schema compatibility and synthetic one-car host parity verified. Fixed CI artifact basename to derive from packaged version; added Android personal-profile round-trip regression, not run locally. No runtime edits or version bump; no CI polling. See docs/PHASE_5_FINAL_REGRESSION.md and docs/QAChecklist.md. Physical acceptance remains with owner; Phase 6 and feature work require explicit direction.

## Scope and authority

- Read README.md and all six documents in docs/ before starting a feature. PRODUCT_SPEC.md defines product behavior; DATA_MODEL.md defines data invariants; ROADMAP.md and TEST_PLAN.md define phase boundaries and gates. docs/QAChecklist.md is the canonical QA test plan and runnable checklist; update it for every new feature/fix and include prior-feature regression, stable case IDs, expected results and honest verification status. Resolve contradictions with the owner before implementation; do not silently expand scope.
- Current state: Phase 0 and Phase 1 accepted by owner on 2026-12-30. Phase 2.1 database and stable signing CI passed; owner reported same-APK reinstall success and explicitly authorized Phase 2.2 maintenance engine. Owner accepted Phase 2.2 and verified .01 in-place update and data retention. Phase 2.3.1 accepted by owner (.02 in-place update, no crash, data retained); Phase 2.3.2 accepted by owner (.03 installed, no crash); Phase 2.3.3 installed successfully by owner (.04, no crash); baseline micro update .05 authorized and implemented, verification pending. Later increments require owner review. See docs/PHASE_2_3_SCOPE.md. Keep bundled SQLite on legacy Flutter only; native uses system SQLite. Keep download ZIP compression level 6. Use test data only until backup/recovery.
- On `migration/kotlin-native`, owner selected native Kotlin + Android Views and system SQLite after head-unit diagnostics. Flutter remains the historical reference, no Flutter setup in native CI. K1, K2 (.07) and K3 (.08) accepted on phone. Owner chose a fresh independent Kotlin database; Flutter data transfer and cross-runtime upgrade are cancelled. Source audit found gaps in docs/FLUTTER_KOTLIN_PARITY_AUDIT.md; owner authorized .09 functional parity fixes and approved the UI direction in docs/NATIVE_UI_DIRECTION.md; owner accepted .09–.13 on phone and authorized .13 adaptive landscape/lifecycle/performance. .13 accepted by owner on phone; CI details were not independently inspected. Retain rotation-safe in-memory drafts; true Activity/process destruction can still lose unsaved drafts and pending photo selections. No Quick Tools or live engine implementation during modernization. Owner authorized Phase 2.4 Quick Complete 0.0.2.00 including simple correction; owner reported .00 installed on phone and requested mandatory actual odometer. Revision .01 blocks blank mileage in Quick Complete and correction; owner accepted .01 on phone on 2026-12-31. Phase 2.4 complete. Owner authorized Phase 2.5.1 .02 service record foundation; see docs/PHASE_2_5_SCOPE.md. Owner explicitly authorized .03 maintenance integration after .02 implementation; .02 phone/CI acceptance was not independently recorded. .03 implemented; owner explicitly authorized .04 Service History while testing .03. .04 accepted by owner on phone; owner requested .05 full-page Record/Edit Service instead of a popup. .05 accepted by owner on phone. Owner authorized Phase 2.6; .06 foundation scope implemented, see docs/PHASE_2_6_SCOPE.md. Owner accepted .06 on phone and authorized .07 automatic reminders and .08 snooze together. Both implemented in combined build 0.0.2.08; no separate .07 APK checkpoint. .08 Android CI tests/lint/build passed ([run 52913073612](https://github.com/Carousis/CarBuddy/actions/runs/52913073612)). Owner reported .08 and .09 safe on phone on 2026-12-31 and authorized .10 final regression; individual device test outcomes were not reported. .09 CI not independently inspected. .10 accepted as safe by owner on 2026-12-31; individual device/CI results not reported. Owner approved Phase 3 and authorized combined 3.1–3.3 (.02), then 3.4–3.6 (.05) while testing .02. Backup/restore stays Phase 4; persistent draft recovery is intentionally out of scope. Kotlin backup/restore was implemented in .04; do not poll CI unless owner requests it. See docs/KOTLIN_MIGRATION.md for incremental scope and gates; use synthetic/test data only and retain separate package ID; no production ID switch without explicit owner decision. Android only, English-first minimalist UI. Multi-car storage/repositories retained; current personal UI is single car as above. No server, accounts, cloud sync, AI integration, paid APIs, analytics, ads, community features, motorcycle support, vehicle document vault or embedded map.
- OBD2 development is restricted to feature/obd2, after owner authorization for each step. No Bluetooth permissions/dependencies or OBD implementation in Phase 6.0; real adapter validation required before integrating into main.

## Engineering rules

- For bug diagnosis, read the project-local [investigate-bug skill](.agents/skills/investigate-bug/SKILL.md). Scale investigation to risk: quick triage for obvious isolated defects, evidence-led reproduction and use-case/cross-feature regression tests for deeper issues. Preserve the owner’s investigate-only/approval boundaries and keep fixes simple.

- Kotlin migration: separate native UI, pure business rules, and SQLite repository; legacy Flutter uses feature-based MVVM with Riverpod; keep UI, state, pure business logic, repository/database and platform adapters separated. Keep handwritten code simple and readable. Avoid unnecessary abstractions, empty scaffolding, dependencies and speculative features.
- Local SQLite is the source of truth; native SQLite starts from the historical Drift v4 schema and upgrades with explicit native migrations; v5 adds nullable service item prices, v6 fuel records, v7 manual expenses/categories, v8 nullable prior-purchase links. Do not alter historical Flutter data. Use explicit vehicle IDs and validated foreign keys; never infer a write target from mutable active-vehicle state.
- Atomic multi-table saves; rollback on failure. Reconcile notifications only after commit, with retry if scheduling fails. Do not duplicate costs or store independently mutable derived totals/statuses. Maintain historical snapshots.
- Use integer IDR, integer km, integer mL, local calendar dates and UTC metadata timestamps. Do not invent missing data. Respect nullable historical odometer.
- Use versioned migrations and test upgrades from prior schemas. No destructive migration, forced reset or deletion of user data to fix a bug. Archive vehicles by default.
- Data remain local. Request only necessary permissions at feature-use time; do not commit user data, backups, signing keys, tokens or credentials. Never store STNK, VIN/chassis/engine numbers or identity documents. Optional vehicle photos are allowed; receipt photos are explicitly out of Phase 2.5 scope. Inform users about privacy.
- Default templates are editable examples, not manufacturer-approved maintenance or safety guidance. Do not claim diagnostics, fuel estimates, tax amounts or phone angles are guaranteed accurate.
- Keep dependencies small, verify compatibility and licenses; pin reproducible versions and commit the application lockfile. Add packages only for the current phase.
- Follow docs/APK_OPTIMIZATION.md: build an ARM64 release-mode APK for Flutter or ABI-independent native Kotlin release APK, enforce the current byte budget, record actual APK size/delta, review assets and dependencies in every phase. Do not silently relax size gates.
- Name signed Flutter APKs `car_buddy_MAJOR.MINOR.PATCH.MICRO_arm64_release.apk`; Kotlin migration APKs `car_buddy_kotlin_test_MAJOR.MINOR.PATCH.MICRO_universal_release.apk`, with two-digit micro; pubspec version `MAJOR.MINOR.PATCH+MICRO`. Keep Android versionCode increasing via the CI run number and signing certificate unchanged.
- Keep changes narrowly scoped; preserve unrelated files and existing LICENSE. Record decisions and changes in the appropriate docs and CHANGELOG.md.

## Verification and handoff

For every implemented phase: run formatting, static analysis, meaningful unit/widget/integration tests, migration tests where applicable, and CI build. Record actual commands/results, artifact link, known limitations and manual test instructions. Never mark unrun tests as passing. Real-device notification, sensor, file sharing and OBD tests require owner participation.

Definition of done: requirements met; validated input; usable loading/empty/error states; offline persistence; critical business rules tested; previous features still pass; docs updated; APK built and manual acceptance completed where required. No release or phase advancement on failed gates. Commit only authorized changes; do not expose secrets. Keep a stable application ID/signing identity before real data is entered.


Native Phase 3.1–3.3: combined 0.0.3.02 candidate, see [phase scope and verification](docs/PHASE_3_SCOPE.md). Owner reported .05 installed and safe on phone on 2026-12-31; separate .02 acceptance and individual cases not reported. Owner authorized Phase 3.7 (.06) final regression. Host checks passed; Android CI/device cases were not independently verified.

Owner reported 0.0.3.06 installed and safe on phone on 2027-01-01; general acceptance of Phase 3.7, not individual QA outcomes or independently verified CI. Owner authorized Phase 4.1 (0.0.4.00) Quick Tools and Inclinometer with disabled entry and explicit explanation if sensors are unavailable. See [Phase 4 scope](docs/PHASE_4_SCOPE.md). .00 implementation pending device and CI verification; do not begin 4.2 without approval.

Owner approved animated Inclinometer revision (0.0.4.01) on 2027-01-01, before Phase 4.2; .00 acceptance/CI not reported. See Phase 4 scope; no backup implementation or phase advancement yet.

Owner approved replacement of the artificial horizon with an off-road dual-vehicle gauge (0.0.4.02) on 2027-01-01. Still Phase 4.1; .01 visual design rejected, individual device/CI results not reported. See [Phase 4 scope](docs/PHASE_4_SCOPE.md) for verification and revised future versions. No Phase 4.2 work.

Owner accepted .02 off-road Inclinometer visual design on 2027-01-01 and authorized combined Phase 4.2/4.3 backup and restore; build .04. Individual device/CI cases not recorded. PDF remains gated; use synthetic data until backup and restore are verified.

Owner authorized combined Phase 4.4 PDF service book and Phase 4.5 final regression on 2027-01-01 after reviewing .04 automated QA. No separate .05 APK; combined candidate 0.0.4.06. .04 automated CI passed but actual phone/head-unit backup/restore acceptance not reported; do not claim release or advance next phase until accepted.
