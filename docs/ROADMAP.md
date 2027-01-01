# Development roadmap

**Kotlin migration decision:** owner selected Android-native Kotlin. Before Phase 2.4, review the existing .05 feature baseline against native Kotlin and resolve agreed parity gaps. Owner approved the [native UI direction](NATIVE_UI_DIRECTION.md) and accepted .09–.13 on phone. .13 adaptive landscape/lifecycle/performance is accepted by owner on phone; CI details were not independently inspected. Owner reviewed remaining risks and authorized [Phase 2.4 Quick Complete](PHASE_2_4_SCOPE.md), including simple completion correction. Owner installed 0.0.2.00 on phone and requested mandatory actual odometer. 0.0.2.01 implements this revision and was accepted by owner on phone on 2026-12-31; Android CI not independently inspected. Phase 2.4 complete. Phase 2.5.1 .02 implemented; owner explicitly authorized Phase 2.5.2 .03 maintenance integration. .03 implemented; owner authorized .04 Service History while testing .03. .04 accepted on owner phone; .05 full-page Service editor UI revision accepted on owner phone. Phase 2.6.1 (.06) notification foundation: owner accepted .05 on phone and authorized Phase 2.6. Settings, Android permission/channels and explicit test notification implemented; no automatic scheduling yet. Owner accepted .06 on phone and authorized .07 automatic reminders and .08 snooze together. Both implemented in combined build 0.0.2.08; no separate .07 APK checkpoint. .08 Android CI tests/lint/build passed ([run 52913073612](https://github.com/Carousis/CarBuddy/actions/runs/52913073612)). Owner reported .08 and .09 safe on phone on 2026-12-31 and authorized .10 final regression; individual device test outcomes were not reported. .09 CI not independently inspected. .10 accepted as safe by owner on 2026-12-31; individual device/CI results not reported. Owner approved Phase 3 and authorized combined 3.1–3.3 (.02), then 3.4–3.6 (.05) while testing .02. Backup/restore stays Phase 4; no persistent draft recovery. Quick Tools starts in Phase 4.1 (see scope below). Owner chose a fresh Kotlin database and does not want Flutter data transferred. Safe Kotlin updates and eventual backup/restore remain separate requirements. Owner reordered the future phases: Utilities/Quick Tools (4), core finalization (5), OBD2 (6), Tax & Workshop (7). No extra feature implementation authorized. See [native migration plan](KOTLIN_MIGRATION.md).

Status: Phase 0 and Phase 1 accepted by owner on 2026-12-30; Phase 2.1 database and signing CI passed. Phase 2.2 accepted by owner; Phase 2.3.1 accepted by owner (.02); Phase 2.3.2 accepted by owner (.03 installed, no crash); Phase 2.3.3 installed successfully by owner (.04, no crash); baseline micro update .05 authorized and implemented, verification pending. Owner authorizes each phase individually. Each phase ends with a tested APK, actual test report, changelog and review. No dates/effort commitments yet. Deliver incrementally and never expose unfinished controls.

| Phase | Outcome | Dependencies |
|---|---|---|
| 0 | Technical prototype | Approved docs and explicit owner authorization |
| 1 | Garage prototype | Phase 0 accepted |
| 2 | Maintenance alpha | Phase 1 accepted |
| 3 | Ownership alpha | Phase 2 accepted |
| 4 | Quick Tools, utilities & recovery | Phase 3 accepted |
| 5 | Personal-use core stabilization | Phase 4 general phone acceptance; targeted cases continue in Phase 5 |
| 6 | OBD2 diagnostic update | Phase 5 accepted |
| 7 | Deferred Tax & Workshop | Phase 6 accepted |

## 0 — Project Foundation
Flutter Android bootstrap (no existing source assumed), application ID, compatible/pinned SDK/package versions, folder conventions, theme/navigation shell, Riverpod, SQLite/Drift database/migration foundation/settings, basic validation and error patterns, GitHub Actions format/analyze/test/build/artifact; ARM64 release-mode APK with enforced 25 MB Phase 0 size budget and size analysis. Configure signing continuity and basic safe backup/recovery approach before real data entry; test owner-device installation. No OBD work.

Gate: CI builds APK, artifact accessible, installed/launched offline on owner Android, theme and basic navigation usable, local DB round-trip, tests and analysis pass; documentation records versions and actual build commands; APK size budget and ABI verified. No production data in unsigned/disposable prototype.

## 1 — Garage & Odometer
Multi-car CRUD (archive only), active selector, current/historical manual odometer with validation, dashboard and Quick Add foundation, photo optional. Data partitioned per car, shared app settings persist. Basic safe recovery before real records.

Gate: two cars created/edited/switched/archived, correct historical chronology/current reading after backdating, no cross-car leakage, restart persistence, primary flows usable offline and tests pass.

## 2 — Maintenance & Service
Editable default/custom time/mileage/both templates, due and warning thresholds, completion, snooze, one-time adjustment, recurring interval edits; service record and flexible invoice/custom items, snapshots, free task completion, linked repair issues; shared spare-part catalog/compatibilities and optional receipt images. Use transaction coordinator; notifications: permission/denial, reconciliation, reboot test. Introduce prior-purchase/workshop minimal reference schema if needed; full expense linking UI Phase 3 and workshop UI Phase 7.

Gate: schedule statuses and combined basis correct; service completes only selected tasks; no-cost completion no expense; historical no mileage valid; edits/deletes recompute; snooze/adjustment distinct; repair and catalog references function; owner tests actual notification; rollback verified.

Phase 2.2 scope: seed editable starter examples, implement schedule/template repository with explicit vehicle ownership and pure calendar/mileage due calculation, including override-cycle checks. No new screens, completion writes, service invoice UI, attachment handling or notifications in this substep. These remain gated for later substeps.

See [Phase 2.3 scope, flow, acceptance criteria and incremental roadmap](PHASE_2_3_SCOPE.md).

See [Phase 2.5 Service Record scope](PHASE_2_5_SCOPE.md) for the approved flexible item and unknown-cost rules; .02 provides standalone records; .03 manual maintenance selection with recommendations and atomic multi-task corrections implemented. .04 Service History/detail/edit/delete accepted on phone; .05 full-page form revision accepted on phone. See [Phase 2.6 Notification & Snooze](PHASE_2_6_SCOPE.md) for .06 foundation and later gated reminders/snooze. .06 accepted on phone; .07/.08 authorized, combined .08 implemented; .08 and .09 accepted on phone; .10 final regression candidate accepted as safe by owner; individual device/CI results not reported. New service completion requires actual odometer; legacy historical records without mileage remain readable.

## 3 — Fuel & Expense
Manual fuel log (no full/partial), local date, actual odometer, price/volume and clearly labeled approximate efficiency/cost per km; manual expense categories; unified service/fuel/manual aggregation and query filters, prior-purchase references and double-count prevention; charts/statistics. Tax expense deferred to Phase 7.

Gate: create/edit/delete fuel, correct price/liter/estimation/insufficient-data handling and mileage update, aggregate totals correct, no duplicated payment, all-car/date/category reports, previous phases pass.

## 4 — Quick Tools, Utilities & Reports
Quick Tools entry points only for implemented utilities. See [approved 4.1 and planned checkpoints](PHASE_4_SCOPE.md). Clinometer with zero calibration and pitch/roll, orientation and sensor absence handling; local PDF service book, range filter, print/share; full versioned .carbuddy backup/restore with DB/settings/photos, integrity and invalid archive protection.

Gate: sensor verified on real device stationary, PDF opens/prints/shares, complete backup restores on another device or fresh test installation, corrupt/incompatible archive rejected without touching active data, settings/photos/notifications consistent.

## 5 — Personal-use stabilization

Owner selected personal use, approved the six-step breakdown and requested audit/documentation only in 5.1; subsequently authorized 5.2 integration and calculation testing plus evidenced fixes. Candidate 0.0.5.00 implemented; see [5.2 report](PHASE_5_2_REPORT.md). Owner installed .00 and reported safe on phone. Owner approved combined Phase 5.3 UI rework, single-car personal mode and branding; candidate 0.0.5.01 implemented (see [scope and QA](PHASE_5_3_SCOPE.md)). Owner reported .01 installed safely on phone; requested adaptive Maintenance and Expenses overview revision .02. Owner reports .02 looked unchanged; .03 fixes landscape activation to share Home’s content-width rule. Owner accepted .03 for now and authorized .04 on-demand head-unit diagnostics, see [Phase 5.4 scope](PHASE_5_4_SCOPE.md). .04 CI succeeded and owner supplied two head-unit reports and accepted practical performance. Phase 5.4 source memory/lifecycle audit completed with no confirmed leak requiring a fix; see [memory audit](PHASE_5_4_MEMORY_AUDIT.md). No new APK or optimization; heap/soak verification remains unperformed. Owner approved combined Phase 5.5 + 5.6 final regression; local verification completed, see [final regression report](PHASE_5_FINAL_REGRESSION.md). Fixed CI artifact label only; added Android restore regression pending CI execution. No runtime or APK version change; physical acceptance remains owner-gated. See [Phase 5.1 audit and 5.2–5.6 plan](PHASE_5_AUDIT.md). Preserve existing Kotlin application ID/signing. A 1.0 label or public distribution is not an automatic phase outcome.

5.1 audit; 5.2 integration/correctness; 5.3 personal-mode UI rework and compact dashboards; 5.4 measured performance and stability; 5.5 + 5.6 combined normal backup/restore and update compatibility, relevant final regression and personal release review. Address evidenced daily-use problems first. Emergency restore when active DB cannot open is deferred by owner, not a Phase 5 implementation gate. OBD remains Phase 6; Tax/Workshop Phase 7, repair/catalog remain deferred pending review.

Gate: relevant automated and practical owner-device checks reported honestly; individual case outcomes are not inferred from general .06 acceptance. Backup/restore normal workflow verified with disposable data, updates preserve records, real-device/head-unit measurements recorded when available. No public-release or app-ID migration requirement.

### Personal baseline follow-up — 0.0.5.05

Owner authorized weighted rolling fuel estimates, sample confidence and non-destructive reset on main, then sync to feature/obd2. See [fuel estimate revision](FUEL_ESTIMATION.md). Host 15/15 PASS; Kotlin/device accuracy remains unverified. No OBD work or runtime schema change.

## 6 — OBD2 diagnostics (experimental branch)

Owner approved Phase 6.0 repository transition only: fast-forward main to the stabilized Kotlin Personal .04 baseline plus CI/docs transition, retain migration history and create feature/obd2. Kotlin Native CI runs on main and feature/obd2; legacy Flutter CI restricted to historical branch. No runtime/permission/schema/version change or OBD implementation. See [Phase 6 scope and verification](PHASE_6_SCOPE.md).

6.1 foundation and simulator; 6.2 ELM327 parser and PID decoder fixtures; 6.3 adaptive live-dashboard prototype; pause until an adapter is available. 6.4 physical Bluetooth/ECU validation; 6.5 read-only DTC/freeze frame; 6.6 local logging/charts/CSV; 6.7 hardware regression and owner review. Each implementation step requires owner authorization. No assumed ECU support, no code clearing, no simulated data in genuine vehicle history, no commands altering vehicle state. Keep main safe for personal use and require hardware validation and owner approval before merging OBD. No automatic 1.0/1.1 version label.

Gate: real adapter connected and verified ECU data, stale/unsupported states, DTC/freeze frame supported or explicitly unavailable, selected sample logging/export if authorized, reconnect/error/permission handling and offline core regression. If hardware is unavailable or incompatible, retain main and report honestly.

## 7 — Tax & Workshop (deferred)
Manual annual/five-year due dates and payment/breakdown, confirmation of next dates, tax reminders and report integration; shared personal workshop directory, categories/location filters, hyperlink external launch, optional service association.

Gate: one payment can update two obligations without duplicate expense; reminder tests pass; manual tax amounts only; workshop save/edit/archive or safe removal and multi-category filters; external map link works or shows graceful failure; offline bookmarks; links survive appropriately in service history.

## Exit-gate process
Run relevant tests in TEST_PLAN.md, format/analyze, CI build and owner manual tests. Document pass/fail/not-run with evidence and artifact, known limitations, migration notes and next phase proposal. Review APK size and asset changes per [APK optimization](APK_OPTIMIZATION.md). Update changelog; tag accepted milestone. Never mark tests passed based solely on code inspection; obtain approval before advancing.

Maintain [QAChecklist.md](QAChecklist.md) as the canonical QA checklist for every implemented feature and future phase test plan. Record each run's actual outcome, device, APK/commit and owner decision; general past acceptance is not proof of individual cases. Owner accepted .10 as safe and authorized Phase 3. Continue to record actual regression outcomes rather than implying all cases passed.


Native Phase 3.1–3.3: combined 0.0.3.02 candidate, see [phase scope and verification](PHASE_3_SCOPE.md). Owner reported .05 installed and safe on phone on 2026-12-31; separate .02 acceptance and individual cases not reported. Owner authorized Phase 3.7 (.06) final regression. Host checks passed; Android CI/device cases were not independently verified.

Owner reported 0.0.3.06 installed and safe on phone on 2027-01-01; general acceptance of Phase 3.7, not individual QA outcomes or independently verified CI. Owner authorized Phase 4.1 (0.0.4.00) Quick Tools and Inclinometer with disabled entry and explicit explanation if sensors are unavailable. See [Phase 4 scope](PHASE_4_SCOPE.md). .00 implementation pending device and CI verification; do not begin 4.2 without approval.

Owner approved animated Inclinometer revision (0.0.4.01) on 2027-01-01, before Phase 4.2; .00 acceptance/CI not reported. See Phase 4 scope; no backup implementation or phase advancement yet.

Owner approved replacement of the artificial horizon with an off-road dual-vehicle gauge (0.0.4.02) on 2027-01-01. Still Phase 4.1; .01 visual design rejected, individual device/CI results not reported. See [Phase 4 scope](PHASE_4_SCOPE.md) for verification and revised future versions. No Phase 4.2 work.

Owner accepted .02 visual design and authorized combined Phase 4.2/4.3 (.04). Backup and restore implemented, verification/acceptance pending. Phase 4.4 PDF (.05) remains gated.

Owner authorized combined Phase 4.4 PDF service book and Phase 4.5 final regression on 2027-01-01 after reviewing .04 automated QA. No separate .05 APK; combined candidate 0.0.4.06. .04 automated CI passed but actual phone/head-unit backup/restore acceptance not reported; do not claim release or advance next phase until accepted.

### Current personal core — 0.0.5.07

Dual-window adaptive fuel estimation, confidence and passive anomaly hints approved on main. Owner defers OBD and requests removal of unused feature/obd2 branch. Revisit Phase 6 only after owner approval and hardware availability. See [fuel estimation](FUEL_ESTIMATION.md).
