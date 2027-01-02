# Changelog

All notable project changes are documented here. This is an unreleased technical prototype, not a stable software release.

## 0.0.5.17 — Consistent record icons and Expenses overview revision (candidate)

- Owner-approved direct pencil/trash icons in Fuel Log and focused Fuel Record, Manual Expenses and focused Expense Record, Service Record detail, manual Odometer History and correctable maintenance completion cards. Reuse one shared card header and existing accessible 48 dp native icons.
- Photo removal icon beside photo status; hide when no photo is selected. Save/cancel draft, deletion confirmation, protected records, regional display-only, schema, package and signing unchanged. Schedule edit/pause/play stay unchanged.
- Maintenance, Expenses, and Tools overview title: 24 sp bold with matching teal icon. .16 CI #69 succeeded and owner reports safe install on HP. See QA checklist.
- Expenses overview: one primary Add Expense beside heading; localized compact dropdowns and All Expenses link in total card, Fuel Log/Manual Expenses in a History card, donut with side legend when space allows; landscape recent transactions kept. Narrow/large-font views stack where needed. No change to filters, calculations, data or original destinations. Owner approved full regression, lint, commit/push and CI polling. Local native 205/205 PASS (55 historical), host 21/21 PASS, release lint 0 errors/40 warnings, schema identical. Signed CI and physical device acceptance pending.

## 0.0.5.16 — Owner-approved UI cleanup (candidate)

- Compact contextual Back/title for subpages and Settings; keep Home shortcuts, tabs/landscape rail and dashboard panes.
- Schedule card pencil and pause/play; snooze unified, history expandable. Tappable Service History, linked completions and expense report transaction cards replace secondary open buttons. Service item trash icon and editable category dropdown.
- Consolidate no-data fuel status, use Update odometer consistently, split regional settings from appearance, remove redundant Service Book form Back, group advanced notification options. Keep EN/ID labels, display-only numeric behavior, schema and business logic unchanged.
- Verification: host 21/21, native 202/202 (55 historical), release lint 0 errors/38 warnings, schema unchanged. Physical acceptance/signed APK pending; see QA checklist. Owner authorized .16, commit/push to main and CI polling. Signed build and physical acceptance pending.

## 0.0.5.15 — Regional settings checkpoint (candidate)

- CI #66: all 190 Android tests pass, including previous locale and rotation regressions. Fix 25 mismatched format arguments in 14 EN/ID resources; integer/Long use %d, diagnostic font scale remains text. Lint stays enabled; rerun pending.
- CI #65 main regression fix: use Android Indonesian resource qualifier `values-in` and override only the locale, keeping normal system resources when appropriate. Retain all three failed-test assertions; host checks pass, native rerun pending.
- CI #63 compilation fix: format BigInteger fuel aggregates without narrowing to Long; pass localized Context to the PDF print adapter. Add overflow/locale regression and localized print failure fallback; host 21/21 PASS, Android rerun pending.

- English/Indonesian native strings, System default and language selector, compact status/button labels, localized dates, notification text and PDF. Preserve stored custom names.
- Final owner-approved display-only regional behavior supersedes the initial conversion checkpoint: independent date, currency, distance and volume labels, no numeric conversion; efficiency label derived from distance and volume. Canonical values, calculations and backup contract unchanged. REG-11 fallback uses localized resources in Expense Report and Service Book PDF; 200/200 regression PASS.
- Export neutralizes date preference in staged DB; restore preserves destination regional preferences and supports v8/v9/v10. No schema change.
- Host suite 21/21 PASS, including resource parity. Native compilation passed in #65; regression rerun, lint, signed main release and device acceptance pending. Residual technical errors and legacy labels need device review.

## 0.0.5.14 — UI cleanup and configurable date format (test)

- CI follow-up: validate exported backups against schema v10 and return from schedule detail before accessing Service History in the native regression test. Host 20/20 PASS; Android rerun pending.

- Compact Back/title rows, history overflow actions, no redundant profile/model or Tools heading, shorter expense category labels and quantity-one service items. Maintenance detail keeps status/due/basis/history, original due only when changed, and omits unconfigured dimensions and overview shortcuts.
- Keep both adaptive fuel estimates and confidence visible; expandable methods/samples, disclaimer and non-destructive reset. Collapse notification options while retaining the master switch and Android permission status. Inline calendar action keeps manual date entry available.
- Settings → Appearance → Date format: dd/MM/yyyy (default), MM/dd/yyyy, yyyy-MM-dd, dd MMM yyyy. One shared parser/formatter across editable dates, histories, previews, custom filter, reminders and Service Book PDF. ISO remains canonical for all storage/logic; ISO paste remains supported. English month names pending language localization.
- Additive SQLite v9→v10 preference; backups include preference and continue to accept v8/v9 archives, migrating staged copies. No runtime dependency, package/signing or business calculation change.
- Host 20/20 PASS, generated v4 schema unchanged, XML and diff checks PASS. Android UI/unit tests, lint, signed APK and physical-device checks pending; no CI polling. See QA checklist.

## 0.0.5.13 — Cleaner personal-mode screens (test)

- Hide repeated vehicle names in Service History/Record, Fuel Log/record, Manual Expenses/record, All Expenses transaction cards, Odometer History, Maintenance overview/detail, and record/edit and maintenance schedule/completion forms and review. Keep car identification on Home, Settings/Car Profile, Service Book PDF, archived history and notifications. Preserve labels in multi-vehicle mode and leave data, navigation, signing, permissions and dependencies unchanged.
- Host regression 19/19 PASS; generated schema unchanged. Added assertions to existing native UI workflow tests; Android tests/lint, signed APK/size and device checks not run locally. No CI polling. See QA checklist.

## 0.0.5.12 — Sharp vehicle profile photos (test)

- Home (64 dp), Settings/Garage (72 dp) and Edit Car Profile (96 dp) now load thumbnails at physical screen pixel size and account for the shorter side when center-cropping; retain at most a 512 px square per view. The old 216 px longest-edge decode could produce a 150×100 px bitmap from a 1200×800 px stored photo.
- Existing stored photos automatically benefit; no re-import required unless the stored source itself lacks detail. PNG storage, EXIF handling, backup contract, PDF photo behavior, schema, signing and runtime dependencies unchanged.
- Host 19/19 PASS, schema unchanged; five native graphics/UI regressions added, Android tests/lint, signed APK and device checks pending (SDK/Gradle not available locally). No CI polling.

## 0.0.5.11 — Historical linked odometer fix (test)

- Allow forgotten same-day Service, Fuel and Quick Complete entries at an earlier recorded mileage when consistent with adjacent dates. Shift only later same-day sequence metadata during the same SQLite transaction. Keep the highest valid same-day mileage current; preserve reading IDs, timestamps, records and shared references.
- Keep strict adjacent-date and established correction checks; show allowed mileage bounds when available. Service History follows date and reading sequence rather than entry time alone.
- Existing fuel estimation, reset, reminders, costs and schema unchanged. Four original red historical cases now pass, plus rollback, snooze and isolation regressions. Android tests 176/176 (historical 55/55), Kotlin probe 15/15, host 19/19 and release lint PASS. Signed APK/device pending; no CI polling. See QA checklist.

## 0.0.5.10 — CarBuddy branding (test)

- Replace launcher artwork with the approved left-facing car, fuel nozzle, wrench and gauge; Android 24–25 legacy bitmap and 26+ adaptive icon share one optimized image.
- Replace the shared Home/header wordmark with the transparent white/lime/cyan artwork, without a theme tint. Preserve the accessible label, Settings shortcut, action icons and existing layout.
- Optimized WebP assets: icon 288×288 (19,292 bytes), wordmark 576×133 (74,978 bytes); 94,270 bytes total instead of 2,513,651 source bytes. No runtime dependencies or database/signing/permission changes.
- Host 19/19 PASS and XML/asset checks PASS; Android resource/UI tests added, lint, signed APK size and device checks pending. No CI polling.

## 0.0.5.09 — Home, Maintenance and reminder icons (test)

- Home: Update odometer (renamed), Odometer history, Record Fuel, Record Service, Add Expense and Service History get native icons. Maintenance: service actions, Add schedule, Filter, list/detail Back and schedule review Back get icons. Expenses overview unchanged.
- Ten existing maintenance templates get distinct icons by stable template ID, including renamed schedules; custom schedules use generic maintenance. Individual notification and single-child summary use the task icon; multiple-child summaries use maintenance. Stale odometer uses the odometer icon. Existing visible notifications refresh without changing delivery identity or reviving dismissed children.
- Tools: Inclinometer has its own icon. Compact icon buttons keep at least 48 dp and expand for wrapped text; no new dependency, schema, permissions, signing or business-rule changes.
- Host 19/19 PASS; schema unchanged; all 35 drawable XML and references checked, ten template IDs verified. Android tests/build/device pending, no CI polling. [UI QA](docs/QA_UI_ICONS_0.0.5.09.md).

## 0.0.5.08 — Native action affordances (test)

- Settings is now a 48 dp gear icon with accessibility label, tooltip on API 26+, and selected state. Secondary actions use themed rounded outlines; primary actions remain filled; disabled actions use muted styling.
- Add lightweight native icons to common full-width actions (record, edit, delete, history, save, backup, PDF, calibration and navigation). Keep labels for meaningful/destructive actions and keep narrow compact dashboard rows text-only.
- 19/19 host regression tests PASS; regenerated schema unchanged. Added and updated Robolectric UI tests, not run locally (no Android SDK/Gradle/ADB). No application logic, database, backup, dependency, permissions, app ID or signing changes; no CI polling.

## 0.0.5.07 — Dual-window Adaptive Fuel Estimation (test)

- Distinct long-term (20/30 intervals) and recent (8/12) estimates; independent evidence-based confidence, compact Home and dual-line Fuel Log trend. No automatic switching or resetting.
- Read-only noise-aware missing-fill hint; confirmation on the next measured segment, bounded history, shared manual reset; retain all spending and history.
- Corrected stale .05 dashboard trend test identified in .06 CI. Host 19/19 PASS including seeded 200-history mixed-fill oracle; Kotlin unit/Robolectric tests added/updated but not run locally. CI not polled. No DB, backup, dependency, permission, app ID or signing changes.

## 0.0.5.06 — Adaptive Fuel Estimation (test)

- Optional tank capacity, pre-fill gauge and full confirmation. Automatically select full-to-full, fuel-balance regression, or bounded purchase regression; calibrated sample thresholds and non-destructive reset.
- Additive SQLite v9 migration preserves prior records; backup v1/schema v8 import validated and migrated in staging, new archives schema v9.
- Host 17/17 PASS; Android tests/build and actual accuracy NOT RUN locally. No dependencies, permissions, signing changes or CI polling.
- Owner defers OBD and requests removing unused feature/obd2; core work on main.

## 0.0.5.05 — Rolling fuel estimation (test)

- Weighted rolling estimate over at most 10 intervals, rolling chart, bounded current Home query and heuristic sample confidence. Complete period purchases and expense totals unaffected.
- Per-profile confirmed reset only changes device-local display state, persists across restart, excludes older/backdated records and starts with the next recorded fill. Successful restore clears local cutoffs; backup format/schema unchanged.
- Host 15/15 PASS, including actual SELECTs plus independent omitted-fill recovery and reset-filter oracle. Kotlin/Android tests added, not run locally; actual vehicle accuracy unverified. No new dependency, permission, schema, app ID/signing change or CI polling.
- [Scope and QA](docs/FUEL_ESTIMATION.md); implement on main and sync feature/obd2 before any OBD work.

## Phase 6.0 — Repository and CI transition (no APK version change)

- Owner approved stable native personal baseline on main, preserving migration/kotlin-native and Flutter history; feature/obd2 branches from updated main for isolated experiments.
- Kotlin CI targets main and feature/obd2; legacy Flutter workflow restricted to the old phase-2.1-database branch. Existing compiled APK version, signing, package, schema, build and size gates retained.
- Phase 6.1–6.7 scope documented; no OBD implementation or Bluetooth permissions. Host 13/13 PASS; generated schema identical; workflow YAML and 23 shell blocks checked. Actual CI/build/device tests not performed locally; no CI polling.

## 0.0.5.04 — Phase 5.4 on-demand performance diagnostics (test)
- Owner accepted .03 UI for now and requested a benchmark usable on an Android head unit without ADB.
- Settings → Device diagnostics: process-start-to-first-draw estimate, PSS/Java and native heap, device/app dimensions/RAM and active profile row counts (no IDs or values). Explicit run cycles Home, Maintenance, Expenses, Settings and Fuel Log (when a profile exists) three times, measuring navigation to first draw, sampled PSS and window frame metrics. Back, pause, configuration change and incoming reminder cancel and restore Settings. No continuous monitoring.
- Background SQLite benchmark runs 100/1,000/10,000 incremental dummy manual expenses in a separate cache database using actual schema and report/history queries, verifies counts/totals, closes/deletes temporary files. Text export via Android document picker; clipboard fallback if picker unavailable. No live records written or schema/dependency/permission/signing/app-ID changes.
- Host 13/13 SQLite tests PASS incl. benchmark SQL fixture; v4 schema unchanged. Added Android tests for benchmark isolation and cancellation. Android build/tests/lint/APK size/device measurement NOT RUN locally. No CI polling. Frame metrics and memory are samples, not leak proof; warm launch, continuous scrolling and PDF generation timings are not automated by this benchmark.

- CI run #44: production/test Kotlin compiled; 105/106 Android tests PASS. `syntheticSqlUsesRealSchemaAndLeavesExistingDataUnchanged` failed with ClassCastException at the benchmark call (short exception log). Replaced SQLiteOpenHelper `.use` with explicit try/finally close, matching the established backup schema initializer; close compiled statement explicitly and initialize schema transactionally. Enabled full test exception logging. Version remains .04; no tests skipped and no schema changes. Host 13/13 PASS; retry not polled.

- Follow-up: prior CI run #45 succeeded; owner supplied two .04 head-unit reports and accepted practical performance. Static memory/lifecycle audit across 43 native production Kotlin files found no confirmed leak requiring a fix; 13/13 host tests PASS. [Audit report](docs/PHASE_5_4_MEMORY_AUDIT.md) documents bounded retention, blocked I/O and dynamic GC/heap limitations. Documentation only, no runtime change, version bump or CI polling.

- Combined Phase 5.5 + 5.6 final regression: Phase 4 archive and schema code unchanged; host 13/13 PASS, synthetic one-car archive/reopen parity PASS. Added a single-car backup/restore regression (Android execution pending). Fixed CI artifact naming to derive from packaged versionName instead of hardcoded .04.06. Six shell fixtures PASS. No runtime version/schema/signing/dependency change, no new local APK or CI polling. See [final regression report](docs/PHASE_5_FINAL_REGRESSION.md).

## 0.0.5.03 — Phase 5.3 landscape activation fix (test)
- Owner reports .02 overview layout did not change. Source inspection found Maintenance/Expenses required a navigation rail, >=400 dp height and font scale <=1.15, unlike Home.
- Share Home's existing landscape predicate: >=500 dp available content width (subtract rail only when present), font scale <=1.3. Use independent panes at >=280 dp height; very short windows keep columns with one outer scroll. Portrait and child screens remain unchanged.
- Extend adaptive dashboard regression with 780×360 and 640×360 dp landscape (with/without rail), 640×240 dp short-window fallback. Host SQLite 12/12 PASS, schema unchanged; Android tests/build/lint and device results NOT RUN locally. No CI polling, dependency/schema/ID/signing changes.

## 0.0.5.02 — Phase 5.3 adaptive Maintenance and Expenses (test)
- Owner reports .01 installed safely on phone; requests both overview menus adapt to portrait/landscape like Home.
- Landscape at >=720×400 dp and normal font (<=1.15): fixed navigation/header, Maintenance vehicle/status/actions/filter on left and schedule cards on right; Expenses fixed shortcuts, filters/total/charts on left and five latest filtered transactions with source drill-down/full report on right. Each pane scrolls independently only as needed; no outer page scroll. Smaller displays, large fonts, portrait and detail/history/forms retain scrollable stacked layouts.
- Removed redundant maintenance card status label; status remains in the colored schedule action. Existing calculations, chart time context, filter state, due/snooze, service/fuel/manual history and database unchanged. No new dependencies, permissions, schema, app ID or signing changes.
- Added adaptive dashboard regression for pane hierarchy, rotation, filter retention, source/detail access and unchanged records. Host tests 12/12 PASS; generated schema unchanged. Android compilation/tests/lint/APK size and real-device layout/performance NOT RUN locally; no CI polling.

## 0.0.5.01 — Kotlin Phase 5.3 personal mode & UI rework (test)
- Owner accepted .00 on phone and approved combined scope in one APK, single-car head-unit personal mode, Garage hidden through flag (implementation/data remain for future Car Management), Car Profile in Settings, Home/Maintenance/Expenses/Tools navigation. No multi-vehicle compatibility/migration work; unchanged backup archive.
- Compact Home with direct odometer/fuel/service/expense entry, current mileage and monthly data, maintenance summary, landscape columns and scroll fallback for constrained layouts. Existing forms/history may scroll.
- Expenses default dashboard with native static donut and monthly bar charts, date/category filters and source drill-down; existing report amounts retain paid-part and incomplete semantics. Fuel recent chronological interval estimated trend and maintenance real interval progress. No new runtime dependencies or animation loop.
- Original vector launcher icon, CarBuddy wordmark, app display label CarBuddy; unchanged application ID, signing, schema v8/permissions.
- 12/12 host SQLite tests PASS, schema generated unchanged, 12 resource/manifest XML files parse; Kotlin/Android, resource build, lint, size and actual head-unit fit/performance NOT RUN locally. Added chart/profile/nav regression tests. No CI polling. See PHASE_5_3_SCOPE.md and QAChecklist.md.

- CI compile-test fix: run #39 failed at compileDebugUnitTestKotlin because PersonalDashboardTest omitted the RobolectricTestRunner import. Production debug/release Kotlin compilation and host SQL checks succeeded; unit tests, lint completion and signed APK were not confirmed. Added the missing import, no runtime change or version bump; retry pending, no polling.

- CI run #40: 102 of 103 Android tests passed (including new chart and PersonalDashboard tests). One legacy reminder route test still required auto-switching cars, incompatible with approved personal mode. Updated it to verify active-car route, reject hidden-car route without switching, foreign task fallback, and active-car odometer dialog. No runtime or version change. Lint completion/signed APK unconfirmed; retry not polled.

## 0.0.5.00 — Kotlin Phase 5.2 integration and calculations (test)
- Fix same-date maintenance completion selection: valid linked odometer sequence before creation time, consistently for due/history/cycle cleanup, with legacy unknown-mileage fallback. Preserve earlier position for same-date correction of an exclusively owned service/fuel/Quick Complete observation; shared/manual and exact-date/km reuse remain protected.
- Added host query regression (baseline FAIL, fixed PASS) and integration read-query fixture; three Robolectric end-to-end/correction/cycle tests added. Host 12/12 passed; generated v4 schema unchanged. Android/Kotlin tests, lint, signed APK size and device acceptance not run locally; no CI polling.
- No new runtime dependencies, permissions, schema, application ID or signing changes. Phase 5.3 remains gated.

## Phase 5.1 — personal-use audit (documentation only)
- Owner reported .06 installed/tried safely on phone, selected personal-use stabilization and authorized audit/documentation only. Added Phase 5.1–5.6 scope and evidence-based findings; deferred special corrupt-database recovery entry. No app code, APK version or dependency changes.
- Host: 14 fixture/script/asset blobs matched baseline, 10 SQLite tests passed and generated v4 schema unchanged. Android/.06 CI and device-specific results not independently verified; no CI polling.

## 0.0.4.06 — Kotlin Phase 4.4–4.5 PDF service book & final regression (test)
- Owner authorized combined Phase 4.4 PDF service book and Phase 4.5 final regression on 2027-01-01 after reviewing .04 automated QA. No separate .05 APK; combined candidate 0.0.4.06. .04 automated CI passed but actual phone/head-unit backup/restore acceptance not reported; do not claim release or advance next phase until accepted.
- Settings and Garage PDF report for explicitly selected car (including archived), full history/range, optional sections/photo, native A4 paginated preview, save/open/share/print. Current profile/maintenance snapshot and existing service/expense calculations without double counting or false known costs.
- No new runtime dependencies, permissions, schema or signing changes; private read-only PDF provider and cache cleanup. Host regression: `python -m unittest discover -s test/kotlin_migration -v` — 10/10 PASS; `python scripts/generate_native_schema.py` and byte comparison — PASS, unchanged v4 schema. Added 5 service-book tests (cost semantics/unknown prices, date bounds, wrapping, selected/archived vehicle isolation and optional sections, read-only PDF path/provider). Full Kotlin/Robolectric, lint, signed APK/size, actual rendered PDF, SAF/share/print, device/head-unit and backup/restore physical acceptance NOT RUN locally (SDK/Gradle/Kotlin/ADB unavailable). CI configured for full regression and per-test result artifact; no polling.

- CI compile-test fix (no runtime change): explicitly capture test application context when attaching the PDF provider; run #36 failed before any APK was produced. Rebuild .06 pending.

## 0.0.4.04 — Kotlin Phase 4.2–4.3 backup and restore (test)
- Owner accepted off-road visual and authorized combined backup/restore. Settings, Android document picker, unencrypted versioned .carbuddy ZIP, native v8 records/photos/theme/active vehicle and reminder settings; preview with explicit full replacement.
- Strict archive validation, bounded streaming, SQLite checkpoint and recovery journal, fresh photo paths and synchronous reminder settings. Original database and photos retained until commit, pending recovery before Store opens. No new schema/dependency/permissions or signing changes. Current database must be openable; process-death and power-loss/device cases require verification.
- Host: `python -m unittest discover -s test/kotlin_migration -v` — 10/10 PASS; `python scripts/generate_native_schema.py` + byte comparison — PASS, unchanged schema snapshot. Added BackupRestoreTest for actual Android archive round-trip with photo/reminder settings, injected failure rollback, pending-journal startup recovery, truncated/traversal archives, missing photo and unsupported schema. Android/Kotlin/Robolectric, lint, APK size, SAF and real-device interruption/power-loss cases NOT RUN locally (SDK, Gradle, Kotlin compiler and ADB missing); CI not polled. No separate .03 build; PDF .05 remains gated.

## 0.0.4.02 — Kotlin Phase 4.1 off-road Inclinometer (test)
- Owner-approved replacement for the artificial horizon: native Canvas front-view roll and right-facing side-view pitch, fixed gauge ticks and level reference; animated only while changing, independent signed angles and immediate numeric readings. Portrait stacked, wide landscape side-by-side, narrow/large-font fallback stacked.
- Existing sensor selection, calibration, reset, lifecycle and stale/unavailable states retained. No new assets, dependencies, permissions, schema, signing or package changes.
- Host regression: `python -m unittest discover -s test/kotlin_migration -v` — 10/10 PASS; `python scripts/generate_native_schema.py` and byte comparison — PASS, unchanged v4 baseline (14 tables, 11 indexes, 10 templates). Kotlin/Robolectric, lint, signed APK/size, physical orientation, animation FPS/PSS and phone/head-unit tests NOT RUN (no Gradle, Kotlin compiler, SDK or ADB). CI not polled. Future version slots shift: backup .03, restore .04, PDF .05, regression .06; no Phase 4.2 work.

## 0.0.4.01 — Kotlin Phase 4.1 animated Inclinometer (test)
- Owner approved animated horizon visual; .00 individual phone/CI acceptance not reported. Native Canvas ball with sky/ground, pitch ladder, roll ticks, fixed marker, numeric values, calibration retained. Positive top/right-raised angle conventions preserved.
- Event-driven smooth motion, nominal 34 ms steps; stop when settled or paused/detached/invalid/stale. Immediate first reading/calibration/reset, neutral dial without sensor reading. Adaptive screen size; no assets/dependencies/permissions/schema or signing changes.
- Ten host SQLite tests and unchanged schema passed; new Android/Kotlin tests, lint, APK size and physical FPS/direction not run locally; CI not polled. Future micro versions shift: backup .02, restore .03, PDF .04, regression .05. No Phase 4.2 work.

## 0.0.4.00 — Kotlin Phase 4.1 Quick Tools & Inclinometer (test)
- Owner reported 0.0.3.06 installed and safe; authorized 4.1 and explicit disabled-tool hardware message. Quick Tools Home card works without active vehicle.
- Native dedicated Inclinometer screen: gravity preferred or filtered accelerometer fallback; display-relative pitch/roll, stationary zero/reset calibration, portrait/landscape, unavailable/invalid/stale state. No listener on Home or while paused; no new permissions, runtime dependencies, assets, database schema or signing/package changes.
- Ten host SQLite checks passed, generated baseline schema unchanged. Tilt/UI/lifecycle tests added, Kotlin/Robolectric/lint/build/APK size and actual sensor tests not run locally. No CI polling. 4.2 not started.

## 0.0.3.06 — Kotlin Phase 3.7 final regression (test)
- Owner reported .05 installed and safe, then authorized .06. Separate .02 acceptance and individual phone test results not reported.
- Add host regression for direct v4/v5/v6/v7→v8 upgrade and late migration rollback. Ten host SQLite tests pass, generated schema unchanged. No runtime behavior, SQLite schema, permission, signing or dependency changes; bump version and artifact name only.
- Android tests/lint/signed APK size/device performance NOT RUN locally; no SDK/Gradle/ADB or CI polling. Updated canonical QA checklist; final acceptance pending.
- Record owner-approved future roadmap reorder: Phase 4 Quick Tools/utilities/backup, 5 core finalization, 6 OBD2, 7 deferred Tax & Workshop. No future feature implementation.

## 0.0.3.05 — Kotlin Phase 3.4–3.6 (combined test)
- Owner authorized while .02 testing pending; unified expense report with direct source query, car/all-car, period/custom dates and source/manual category filters; drill-down to source. Unknown service costs remain incomplete, no duplicate ledger.
- Add native v7→v8 nullable prior-expense FK/index to service items. Price-backed Part links count payment once at manual purchase date; allocated line costs cannot exceed purchase, same-car/date validation, linked purchase deletion or invalid edits blocked. Service value vs already paid vs payable.
- Expense statistics show monthly and category bars with native Views; active-car Home monthly known costs and estimated fuel efficiency. No new runtime dependency/permissions/signing/app ID change.
- Eight host SQLite checks and byte-identical v4 schema passed; Kotlin tests/lint/build/size/owner device acceptance not verified, no CI polling. Phase 3.7 pending.

## 0.0.3.02 — Kotlin Phase 3.1–3.3 (combined test)
- Owner reported .10 safe and approved Phase 3, authorizing .00–.02 together; individual .10 cases/CI not independently inspected. Expenses hub, full-page Fuel and Manual Expense CRUD, paged per-car history/archived read-only.
- Additive native v5→v6 fuel and v6→v7 expense/category migrations; all existing tables preserved. Fuel actual odometer, exact date/km reuse, safe shared reading cleanup and post-commit reminder reconciliation. Fuel period statistics and weighted price, approximate km/L and IDR/km; no full tank field.
- Manual expenses with seven seeded and custom reusable categories, no mileage requirement. No unified ledger/report or prior-purchase links in this build.
- Seven host SQLite checks passed, generated baseline schema identical; Kotlin tests/lint/build/APK size/phone acceptance pending, no polling. No runtime dependencies, permissions, app ID or signing change.

## 0.0.2.10 — Kotlin Phase 2.6.5 final regression (test)
- Owner reported .08 and .09 safe on phone; authorized .10. Harden master-off/blocked-maintenance-channel reconciliation to also clear the manual test notification. Single-alarm replacement, timezone/clock, disable cleanup and DST/year boundary regression tests added.
- Add canonical docs/QAChecklist.md covering all implemented native features, smoke/full regression, run record and separate future test plan; update it for each release. Prior general phone acceptance retained without inventing individual PASS results.
- No schema, signing, app ID, assets, permission or runtime dependency changes. Four host SQLite checks and byte-identical schema passed; Android test/lint/build/size and .10 phone acceptance pending; CI not polled.

## 0.0.2.09 — Kotlin Phase 2.6.4 grouping and recovery (test)
- Owner authorized .09 while testing .08. Add native vehicle groups, targeted schedule/odometer and summary navigation with vehicle validation and unsaved-form confirmation. Preserve stable tags and delivery deduplication.
- Reconcile/reinstall inexact local alarm on reboot, manual time/timezone changes and package replacement; normalize future delivery dates after backward clock correction. New normal boot permission only. No database, app ID, signing, assets or dependency change.
- .08 CI passed; owner subsequently reported .08 and .09 safe on phone. Four host SQLite tests and byte-identical schema validation passed; new Android regression tests not run locally. .09 lint/tests/build/size not independently inspected; no CI polling. .10 subsequently authorized.

## 0.0.2.08 — Kotlin Phase 2.6.2/.3 scheduling and snooze (test)
- Owner accepted .06 and authorized .07/.08 together. Combined .08 release candidate: inexact daily date/odometer check, immediate mileage eligibility after committed changes, deduplication/repeat/cancellation, per-task cycle-bound snooze/change/cancel with list/detail indicators.
- No runtime dependency, assets, exact alarm permission, database schema, package ID or signing change. Grouping/deep link and reboot/time-change handling still .09. Four host SQLite tests and byte-identical schema validation passed. Subsequent one-time CI verification passed Android tests/lint/build; phone acceptance pending; no polling.

## 0.0.2.06 — Kotlin Phase 2.6.1 notification foundation (test)
- Owner accepted .05 on phone and authorized Phase 2.6. Add local notification preferences, permission opt-in/status, Android channels, system settings link and manual replaceable test notification. Master defaults off; no actual scheduled alarms/reminders or snooze yet.
- No new runtime dependencies/assets, SQLite v5 schema/signing/application ID unchanged. Four host SQLite tests and identical schema generation passed; Robolectric tests added, Android SDK/Gradle unavailable locally. CI lint/build/tests, signed APK size and phone acceptance pending; no polling.

## 0.0.2.05 — Full-page Service editor (UI micro update)

- Owner installed .04 on phone and confirmed it is safe; requested Record Service and Edit Service as a page rather than a popup.
- Dedicated native scrollable form, fixed Save Service/Cancel action row, no main navigation while editing. Save/Cancel return to the originating Home, Maintenance or Service History/detail. Cancel and Android Back share dirty-discard confirmation. Same in-memory Views survive layout-only configuration changes; true recreation still closes unsaved form with existing warning, no persistent draft recovery. Date picker and discard confirmation remain modal.
- No repository/business logic, SQLite v5, signing, application ID, permissions or runtime dependency changes. Four host SQLite migration/snapshot tests and schema verification passed. Updated Android UI regression tests, not run locally (no Gradle/Android SDK). CI and owner phone acceptance pending; no polling. No Phase 2.6.

## 0.0.2.04 — Service History and UI polish (Phase 2.5.3)

- Owner authorized .04 while testing .03. Replace basic record picker with native per-vehicle Service History cards, newest first, 20 records per page with older/newer navigation. Open detail from history or linked Maintenance completion, showing date, odometer, workshop, notes, item category/quantity/unit price/subtotal, known or unknown total, and linked maintenance names.
- Edit from detail; confirmed Delete Service atomically removes only its items and linked events, preserves manual/shared readings, recalculates only affected latest cycles. Archived cars and protected legacy records are read-only; no new Other category in native form. No priced items are explicitly unknown; zero is free. Existing Quick Complete unchanged.
- Restore history/detail vehicle, page and back navigation across configuration changes. Home/Maintenance/Garage entry points without new main tab, zero runtime dependencies; schema v5, application ID, signing and permissions unchanged.
- Four host SQLite migration/snapshot tests, generated schema verification and native history SQL smoke passed. Android repository/UI tests added/updated; local SDK/Gradle unavailable. CI build/lint/tests/APK size and owner acceptance pending, no polling. Phase 2.6 not started.

## 0.0.2.03 — Service Record maintenance integration (Phase 2.5.2)

- Owner authorized .03; .02 phone acceptance was not explicitly recorded. Optional manual selection of multiple same-car maintenance schedules in Record Service, with Overdue/Due/Due Soon recommendations first, never automatically checked. Selected tasks show next regular intervals from actual date/km; backdated completions may leave the current cycle unchanged.
- Save one service and its items, one shared actual odometer observation and exactly one event per selected schedule atomically. Edit selected tasks/date/km/notes, retain existing event IDs, remove only unchecked links, preserve independent/shared readings and unaffected cycles. Guard duplicate, foreign-car, disabled-new and incompatible linked records. Simple Quick Complete remains intact; richer linked records can open the service form from completion history.
- Native SQLite v5, app ID, signing, permissions and runtime dependencies unchanged. Host schema verification and four SQLite migration/snapshot tests passed; added Android repository and UI regressions, not run locally. CI/build/APK size and phone acceptance pending; no polling. .04 not started.

## 0.0.2.02 — Service Record foundation (Phase 2.5.1)

- Owner accepted .01 and authorized .02. Record/edit standalone services with date, mandatory actual odometer, optional workshop and notes, and one flexible item list (Part/Labor/Combined, quantity and optional IDR unit price). Show known subtotal and incomplete total when a price is missing or no items exist; explicit zero remains valid.
- Home and Maintenance entry points, basic record picker, atomic saves and corrections with shared/manual odometer preservation. Linked Quick Complete remains unchanged; maintenance selection/recommendations and full history/polish are deferred to .03/.04.
- Native schema v5 migrates v4 service items to nullable unit price; signing, app ID and runtime dependencies unchanged. Host SQLite migration and snapshot tests passed (4); Android unit tests/lint/build and phone acceptance pending. No CI polling.

## 0.0.2.01 — Quick Complete requires odometer

- Owner installed .00 and requested that a blank odometer block Quick Complete. Mandatory actual mileage for completion/correction, inline error and repository validation. Last reading remains only a reference; existing unknown history retained. No schema, runtime dependency, signing or package changes.
- Host schema/WAL checks passed; Android regression tests updated, CI and phone acceptance pending. No CI polling. Phase 2.5 remains paused.

## 0.0.2.00 — Native Quick Complete (Phase 2.4 test)

- Complete a single actual maintenance task with date, optional actual mileage and notes; preview next regular interval, store linked simple service/event atomically, reuse exact odometer observation or create service reading. Show completion history, correct and confirm removal of simple service records; retain manual/shared readings and reconcile current due/cycle. No cost items, schema/signing/package/runtime dependency changes.
- Host schema/SQLite tests and SQL smoke passed; Android repository/UI tests added but not run locally, CI and owner device acceptance pending. Backup/restore Phase 5; no persistent drafts or Phase 2.5 implementation. No CI polling.

## 0.0.1.13 — Kotlin UI modernization: adaptive navigation and lifecycle (test)

- Owner accepted .12 on phone. Scrollable landscape navigation rail for wide layouts; adjust Home columns to remaining width; preserve form inputs and picker callback on layout-only configuration changes. Restore page/history/maintenance selection on recreation; warn if an unsaved form was closed. Process-death drafts remain unsupported.
- Home latest reading date uses a limited query; maintenance detail status colors consistent. No changes to thumbnail size, schema, signing, application ID or runtime dependencies.
- Host SQL/SQLite and source checks; Owner accepted .13 on phone; Android CI details and signed APK bytes not independently checked. No polling; Quick Tools and Phase 2.4 paused.

## 0.0.1.12 — Kotlin UI modernization: Maintenance and Settings (test)

- Owner accepted .11 with thumbnail trade-off. Style maintenance status, schedule cards, detail and form preview, plus Settings sections using existing UiStyle. No business rule or dependency changes.
- Owner subsequently accepted .12 on phone; CI details not inspected. No CI polling; Phase 2.4 gated.

## 0.0.1.11 — Kotlin UI modernization: Garage and odometer (test)

- Owner accepted .10 on phone. Reuse UiStyle for garage cards, active vehicle indicator, archived cars, odometer history and form labels. Preserve existing validation, photo handling, dirty guards and persistence.
- No schema, signing, package or dependency changes. Owner subsequently accepted .11 on phone; CI details not inspected. Phase 2.4 gated.

## 0.0.1.10 — Kotlin UI modernization: Home (test)

- Owner accepted .09 on phone and approved Modern Automotive Minimalist. Add native UiStyle helper, explicit light/dark resource themes, flat cards, vector icon navigation and responsive Home cards.
- Show actual active-car mileage/date/photo and maintenance summary via existing repository, preserve existing actions and empty states. No Quick Tools, Phase 2.4, schema, signing, package ID or runtime dependency changes.
- Added native Home regression tests; host schema/SQLite checks passed. Owner subsequently accepted .10 on phone; CI details not inspected.

## 0.0.1.09 — Kotlin functional parity (test)

- Blank actual odometer and separate reference, latest/source in history, direct Add car on empty Home. Guard dirty vehicle/reading/schedule forms, including photo changes, on Cancel/Back.
- Explicit maintenance interval mode, validation of active warnings and live due preview with existing Review/Save. Add native regression tests; schema v4, isolated application ID, signing and runtime dependencies unchanged.
- Document proposed modern head-unit-friendly native UI; owner approved the direction; owner subsequently accepted .09 on phone; CI details not independently checked. Draft recreation and database performance remain pending. Phase 2.4 unstarted; CI build/test/size not independently checked, no CI polling.

## Unreleased — Flutter/Kotlin parity audit

- Owner confirmed K3 works on phone and selected a fresh Kotlin database; cancel Flutter-to-Kotlin data transfer. Source audit records functional and UI differences, risks and pending verification. No application changes; Phase 2.4 remains unstarted.
- Proposed discussion: blank odometer input, unsaved-form protection, lifecycle handling and modern native UI. Kotlin backup/restore remains separate and unimplemented.

## Unreleased — Kotlin migration checkpoint 4 investigation (superseded)

- Owner accepted K3 on phone. Identified different Flutter and Kotlin database/photo roots: direct production package switch is unsafe.
- Add test-only disposable SQLite/WAL/transaction experiments and Android synthetic v4 compatibility/path/unsupported-version tests; run host tests in Kotlin CI. No production migration, restore, package or app-data changes. Signed cross-runtime upgrade, device path and recovery tests remain pending.

## 0.0.1.08 — Kotlin migration checkpoint 3 (test)

- Owner accepted K2 on phone. Add Maintenance dashboard/tab, counts, filters and active-car isolation, starter/custom schedule picker, review/save form, editable initial tracking basis, detail and enable/disable.
- Reuse K2 repository and due engine; actual completion takes priority, history preserved, no synthetic service/odometer entries. Add basis/preview/DB and native UI tests.
- Same schema v4, isolated package and signing, no runtime dependency or new permission. Owner accepted on phone; CI result and APK byte count not independently checked; no CI polling.

## 0.0.1.07 — Kotlin migration checkpoint 2 (test)

- K1 accepted by owner on phone. Add native Home/Garage/Settings navigation, persisted theme, photo selection/local storage and date picker. Keep archived history and diagnostics accessible.
- Port maintenance due calculations, template/schedule repository, dashboard models and validation tests; visible maintenance UI remains K3.
- Unchanged v4 schema, test application ID and signing. No new runtime dependency; Robolectric is test-only. CI build, APK byte count and device acceptance pending; no CI polling.
- Initial K2 CI failed on Maven Central HTTP 429 during Robolectric dependency resolution; add bounded retries for 429 only, keeping the test/lint gates mandatory. Subsequent retries exhausted; route the affected native-runtime module and Robolectric runtime SDK downloads to Google Cloud’s Maven Central mirror without changing dependency versions.

## 0.0.1.06 — Kotlin migration checkpoint 1 (test)

- Owner selected native Kotlin + Android Views after head-unit diagnostic results. Native build and CI use Android system SQLite and no Flutter toolchain. Test package `com.carousis.carbuddy.kotlintest` remains separate from production and both diagnostics APKs.
- Initialize a clean database from the existing Drift v4 schema and template seeds, no synthetic cars embedded. Implement garage add/edit/select/archive and manual mileage add/edit/delete/history, chronology checks and existing diagnostics. Photos/theme and maintenance feature parity are subsequent checkpoints; Flutter data transfer later cancelled by owner; owner subsequently accepted the phone build. CI passed ([run 52853208138](https://github.com/Carousis/CarBuddy/actions/runs/52853208138)); signed APK 669,692 bytes.

## Device diagnostics experiment (branch only)

- Added identical native process PSS and first-UI startup estimate dialogs to the Flutter and Kotlin lab. Separate launcher labels and package IDs isolate both labs from production and the earlier prototype. CI verifies IDs, signing and APK size before uploading both signed APKs. Device measurements pending. See `docs/DEVICE_DIAGNOSTICS.md`.

## 0.0.1.05 - Initial maintenance basis (test)
- Default new schedules to today's date and the selected car's latest recorded mileage, with optional manual inputs. Existing schedules can edit initial date and mileage.
- Preserve actual completion precedence and existing rows; no fabricated completion/odometer records, migration, dependency, permission or signing changes.
- Update widget tests and acceptance criteria. CI and APK size pending.

## 0.0.1.04 - Phase 2.3.3 (test)
- Add schedule detail, edit name/interval/warnings using existing form, enable/disable with retained history and template identity.
- Preserve existing initial basis and actual completion history. One-time adjustment UI deferred by owner.
- Add repository and widget tests; CI and APK size pending. No new database schema, dependency, asset, permission or signing change.

## 0.0.1.03 - Phase 2.3.2 (test)
- Add schedule picker and shared template/custom configuration form, interval and advanced warning thresholds, engine preview without Last Maintenance input.
- Add nullable template FK and per-car unique index (v4 additive migration); preserve legacy schedules and history. No new runtime dependency, asset or permission.
- Add migration, repository and widget regression tests. CI will generate the Drift source and schema snapshot with the pinned SDK, then run all existing gates. Results and APK size pending; owner device verification required.

## 0.0.1.02 - Phase 2.3.1 (test)

- Add read-only Maintenance tab, active car/mileage, status summary, filters, deterministic sorting and explicit missing bases.
- Reuse existing due engine and observe related database changes; add dashboard tests.
- Finalize Phase 2.3 scope and roadmap. No schema, dependencies, signing or CI changes. CI and device verification pending.

## 0.0.1.01 - Phase 2.2 micro update

- Owner confirmed signed APK upgrade without uninstall, no crash and retained data.
- Cache Flutter/Pub/Gradle build inputs; owner reported about 25 seconds improvement.

## 0.0.1.00 - Phase 2.2 (test)

- Seed ten editable maintenance examples in schema v3 without replacing existing templates or garage records.
- Add maintenance schedule/template repository and pure due rules: date, mileage, combined, unknown baseline, archived/disabled, month-end and leap-year clamps, stale adjustment checks.
- Version APK and ZIP names using the owner-requested `car_buddy_0.0.1.00_arm64_release.apk` format. Keep Android versionCode increasing independently via CI.
- No new screens, schema version, dependency, asset, permission or notification changes. Completion/service writes deferred.

## Unreleased - Android signing setup

- Prepare permanent PKCS12 signing via GitHub Actions secrets, trusted-branch builds, monotonically increasing CI build numbers and public APK certificate checks. Owner secret setup and upgrade verification pending.

## Unreleased - 2026-12-30 (Phase 2.1)

### Added
- Drift schema v3 for maintenance templates, schedules, completion events, adjustments/snoozes, service history/items/receipt references, repair issues and shared spare parts/compatibilities.
- Additive v2-to-v3 and v1-to-v3 migration and database integrity tests.

### Decisions
- Owner accepted Phase 1 device test and authorized database foundation only. No UI, notification dependencies, future expense/workshop tables or assets added. Existing APK/signing restrictions remain.

## Unreleased — 2026-12-30 (Phase 1)

### Added
- Garage: add, edit, select and archive multiple cars; optional private photo and profile fields.
- Manual odometer history, quick add, date and mileage validation, stable same-day ordering, edit/delete and duplicate protection.
- Per-car dashboard, persisted active vehicle, schema v2 migration and automated repository/widget tests.

### Decisions
- Keep bundled SQLite and level 6 download ZIP compression. Use test data only; Phase 1 subsequently accepted by owner.

## Unreleased — 2026-12-30 (Phase 0)

### Added
- Android-only Flutter project with Material 3 Home and Settings, light/dark/system preference, application router and Riverpod provider setup.
- Drift SQLite app_settings v1, generated code, schema snapshot and safe migration guard.
- Automated widget and database tests, pinned SDK/dependency lockfile, GitHub Actions debug APK build and artifact workflow.
- App-private local storage and Android automatic backup disabled; no OBD or garage CRUD.
- Phase 0 verification report and manual device test checklist. CI successful on Ubuntu 24.04, artifact available; stable signing, owner device acceptance, and Phase 1 remain pending.

### Changed
- Default CI artifact changed from universal debug to disposable ARM64 release mode; added an actual 25 MB APK size gate, ZIP-entry breakdown and Flutter code-size analysis artifact, plus asset optimization guidelines. CI passed all checks and produced a 19,199,435-byte ARM64 release-mode APK (19.20 MB; 25 MB budget passed). Owner physical-device acceptance and stable signing remain pending.

- Changed APK artifact ZIP compression to level 6 without modifying the signed APK. Owner reported successful device smoke test; separate SQLite experiment authorized, Phase 1 remains gated.

## Planning baseline — 2026-12-29

### Added
- Product scope and business rules, application flow, logical data model, Flutter architecture, phased roadmap and acceptance test plan.
- AI coding agent guardrails and project documentation index.

### Decisions
- Offline-first Android Flutter app, multiple cars, English-first minimalist UI, manual odometer and tax amounts, personal workshop links.
- Quick Add, repair tasks and shared spare-part catalog included; fuel records do not distinguish full tank/partial refill.
- No vehicle document storage, accounts, backend or AI APIs.
- Core release precedes OBD2. No application source, CI workflow, APK or software tests have been created yet.
