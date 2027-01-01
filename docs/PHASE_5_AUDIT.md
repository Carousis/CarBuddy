# Phase 5.1 — Personal-use stabilization audit

Audit date: 2027-01-01 WIB. Source baseline: [`0c25afadb03e463550b90ca4383757714292bc64`](https://github.com/Carousis/CarBuddy/commit/0c25afadb03e463550b90ca4383757714292bc64) on `migration/kotlin-native`; versionName `0.0.4.06-kotlin`, applicationId `com.carousis.carbuddy.kotlintest`, native SQLite schema v8. Audit is read-only with respect to app source. Owner reports .06 installed and tried on phone and generally safe; individual checklist case outcomes, device model and detailed scope were not supplied. Owner approved Phase 5.1 audit and documentation, not implementation or feature changes.

## Goal and boundaries

Stabilize CarBuddy for the owner's personal offline phone/head-unit use; prioritize observed daily-use problems, correctness, data retention, backup/restore normal workflows and measured performance. Native Android Views/Kotlin, system SQLite, simple code and minimal dependencies remain. This is not a public distribution project. App ID/signing stay unchanged; an eventual 1.0 label is a later decision. No feature development in 5.1, no emergency restore entry for an unopenable DB (owner explicitly deferred), and no OBD, Tax/Workshop, repair to-do or parts catalog implementation.

## Current capabilities and evidence

| Area | Baseline source / evidence | Remaining evidence |
|---|---|---|
| Garage, odometer, multi-car/archived | Store/Garage, source-linked validation, existing GarageTest/MaintenanceScreenTest | Owner's .06 general acceptance does not establish every multi-car/upgrade case |
| Maintenance/service/reminders | Repositories and notification rules, scheduler, screen tests exist | Cross-feature scenarios and actual device reminder timing/reboot remain unrecorded |
| Fuel, expenses, paid part links | FuelRepository, ExpenseReport, PriorPurchase and tests; paid part excluded from service payable and recognized on original manual expense date | Full multi-car/source/date regression and large-history performance on device |
| Quick Tools | Inclinometer activity, native gauges and sensor availability tests present; user previously approved visual design | .06 detailed axis/calibration and head-unit cases not individually reported |
| Backup/restore | Native archive validation, normal Settings restore, scoped tests. .04 CI [run #35](https://github.com/Carousis/CarBuddy/actions/runs/53031933420) success; [previous QA report](QA_BACKUP_RESTORE_0.0.4.04.md) | .06 normal backup/restore with a disposable fixture and fresh test install/second device not separately reported. Current implementation requires live DB to open; no special disaster-recovery work in Phase 5 |
| PDF | Native service book, renderer, selection/scoping/format tests in source; 5 tests exist | PDF creation/open/save/share/print including page selection and actual device render not separately reported |
| Build | `compileSdk=36`, `minSdk=24`; native runtime uses platform APIs, test-only JUnit/Robolectric; CI retains 25 MB cap and signing | .06 raw APK bytes, exact signed artifact/source hash and CI job results not independently checked in this audit; no CI polling |

## Audit findings and proposed work (no implementation)

- **A5-01 — Personal acceptance evidence.** User's general .06 phone test is positive, but no case-by-case data was supplied. Test existing IDs REG-001/003/007/008, BKP-001/002/004/006, PDF-001/002/004/005 and CLN-001/006/007 in proportion to actual personal use. Capture PASS/FAIL/NOT RUN per portion; do not infer a fresh install or head-unit result. Map to 5.2, 5.5, 5.6. Tests of hypothetical catastrophic device failure are not a new milestone or feature.
- **A5-02 — PDF print page selection, investigate.** `ServiceBookActivity.kt:308–323` writes the existing complete PDF and reports `ALL_PAGES`, without using its `pages` argument. Android print handling may apply the selection; source alone does **not** prove a bug. Test single/multiple page selection on a multi-page document and inspect output; only fix if behavior actually fails. Map to 5.3 / PDF-004.
- **A5-03 — Size-dependent responsiveness, measurement needed.** `ExpenseReport.kt:27–77` builds a list of all matches; `ExpenseReportScreen.kt` pages after loading it. `Store.kt:116–125` reads/filter histories into memory for PDF. These are code observations, not measured slowdown or a request to rewrite. Measure startup, PSS and report/filter/PDF time with realistic and larger synthetic histories on available phone/head unit; optimize only demonstrated bottlenecks. Map to 5.4 / UI-006, REG-008, PDF-004.
- **A5-04 — Service Book lifecycle needs verification.** `ServiceBookActivity.kt:258–292` performs generation in a raw worker and drops callbacks when an Activity is destroyed; portrait/landscape config is handled by manifest but process recreation and background behavior need real-device checking. Potential UX gap, no reproduced data loss or crash. Map to 5.3–5.4 / PDF-004.
- **A5-05 — Outdated documentation.** AGENTS and older scope notes describe backup/restore as unimplemented or still gated; source and .04 build show it exists. This audit updates the current authority/roadmap while preserving dated historical notes. Canonical status must distinguish .06 general phone acceptance, old .04 CI evidence and unverified individual .06 test cases.
- **A5-06 — Backup boundary is known and deferred.** `BackupRestore.kt:26–30,96–99` opens/checkpoints the current DB before restore; if it cannot be opened the normal flow cannot proceed. This is a documented limitation, not a new Phase 5 requirement. Backup .carbuddy is unencrypted. If the owner later reports a concrete problem, discuss it separately.

There is no confirmed new product bug in this audit. A5-02–04 are inspection findings or risks for targeted validation, not failures. Do not label item PASS solely from source/test existence.

## Verification performed in 5.1

- Local 14 fixture/script/asset files were checked with Git blob hashes against the exact source baseline above; all 14 matched. No personal data used.
- `python3 -m unittest discover -s test/kotlin_migration -v`: **10/10 PASS**, synthetic host SQLite migration/WAL/rollback tests.
- `python3 scripts/generate_native_schema.py`: **PASS**, 14 tables, 11 indexes, 10 starter templates; generated v4 blob `c712eaa61e9b610b896149cadad91daaa3b0f6b7` matched baseline.
- Host checks do not run app restore/PDF/UI, Android SDK or signed APK. Gradle, Android SDK, Kotlin compiler and ADB were unavailable locally; Kotlin/Robolectric, lint and device tests were **NOT RUN** in this audit. Existing .04 CI run was recorded in prior QA; post-fix .06 CI is not independently verified here. No CI polling and no new APK; actual .06 APK size/PSS/startup unknown.
- Prior accepted 15 MB PSS / ~0.9 s startup were historical user measurements for earlier native migration, not a .06 measurement or comparable benchmark.

## Agreed small steps

| Step | Work | Output / boundary |
|---|---|---|
| 5.1 | This audit and documentation | Findings and test map; no app edits/version bump/APK |
| 5.2 | Integration and calculations: two cars, chronology, maintenance/service, fuel, manual expense, already-paid part, filtering and reminders | Reproduce relevant existing cases and fix only evidenced issues after scope approval |
| 5.3 | Readability and usability on phone/head unit; PDF print/selection and normal navigation | Targeted checks; no full redesign |
| 5.4 | Baseline startup/PSS and response with recorded data sizes; consider large synthetic history | Compare on same device/settings; optimize measured bottlenecks only |
| 5.5 | Normal backup/restore, validation, update with data retention; separate test profile/device for fresh install | Use disposable fixtures; never uninstall/clear working data. No special corrupt-active-DB restore entry |
| 5.6 | Applicable regression, document real evidence and owner acceptance for personal use | Personal-use candidate; no public distribution or automatic ID/signing change |

Version `0.0.5.00` is tentative for the first later app change; do not increment version for this audit. Next step 5.2 requires the owner's direction before implementation. Continue no CI polling unless explicitly requested.

## Device test priorities

1. With disposable data, create two cars and verify odometer → service/completion → maintenance and fuel → expense totals; include a separately purchased part once.
2. Create and restore backup with records and photo, then compare; test update in place without clearing data. Use a separate test profile/device for fresh installation, only if available.
3. Generate/open a multi-page PDF, check dates, values and selected car; if printer is available, test page selection.
4. Capture Settings diagnostics (cold startup and settled PSS with date, device, OS, app version, orientation/data size), then repeat same on head unit when convenient.

## Final scope decision (2027-01-01)

Owner combined 5.5 and 5.6 to avoid redoing Phase 4 backup work or adding speculative features. See [final regression report](PHASE_5_FINAL_REGRESSION.md) for current evidence and remaining physical acceptance. Earlier rows above preserve the original plan.
