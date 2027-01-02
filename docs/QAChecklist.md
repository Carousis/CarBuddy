# CarBuddy QA Checklist

## QA run — 2027-01-02, 0.0.5.17 record action icons and Expenses overview

Baseline: .16 `584b6f1`, [CI #69](https://github.com/Carousis/CarBuddy/actions/runs/53291125331) SUCCESS with signed APK, package/certificate/size checks PASS; owner reports .16 installed safely on HP. This is general acceptance, not individual case or head-unit evidence. Owner approved the eight audit items and .17 version. Subsequently cancelled push and CI polling and approved bold 24 sp overview titles with page-specific teal icons for Maintenance, Expenses, Tools. Owner subsequently approved the Expenses overview pitch and authorized commit/push to main and CI polling once the combined regression and lint pass.

| ID | Expected | Status |
|---|---|---|
| ICON-17-01 | Fuel Log list: direct pencil/trash on each editable record; no overflow | PASS (automated); physical pending |
| ICON-17-02 | Focused Fuel Record: same icons; exact edit target, delete cancel preserves data | PASS (automated); physical pending |
| ICON-17-03 | Manual Expense list: direct pencil/trash on each editable record | PASS (automated); physical pending |
| ICON-17-04 | Focused Expense Record: same icons; canonical category/edit and delete cancel preserved | PASS (automated); physical pending |
| ICON-17-05 | Service Record detail: icons beside record date; edit/cancel/confirmed deletion preserved; protected/archived no actions | PASS (automated); physical pending |
| ICON-17-06 | Odometer History: manual records pencil/trash; linked/service/fuel/archived read-only, correction/delete behavior unchanged | PASS (automated); physical pending |
| ICON-17-07 | Completion History: correctable records pencil/trash; linked service card still links; confirmation and due recalculation retained | PASS (automated); physical pending |
| ICON-17-08 | Car Profile: remove-photo icon beside photo status, hidden with no selected photo; draft cancel preserves stored photo | PASS (automated); physical pending |
| ICON-17-09 | Shared card header: 48 dp touch controls, localized action descriptions, both themes, no extra icons on read-only card; portrait/landscape manual checks | PASS (automated); physical pending |
| ICON-17-10 | Maintenance, Expenses, Tools overview titles: bold 24 sp, matching teal icon, original EN/ID text, no new navigation action; portrait/landscape | PASS (automated); physical pending |
| EXP-17-01 | One primary Add Expense beside heading; narrow/large-font fallback; existing add/cancel behavior | PASS (automated); physical pending |
| EXP-17-02 | Period/category dropdowns inside summary; shared filtered values and full-report drill-down | PASS (automated); physical pending |
| EXP-17-03 | One All Expenses link; both layouts retain selected filters and exact source navigation | PASS (automated); physical pending |
| EXP-17-04 | History card opens Fuel Log and Manual Expenses; wide right pane retains five recent transactions | PASS (automated); physical pending |
| EXP-17-05 | Adaptive donut legend; both charts retain totals; portrait/landscape reachability, localization, theme | PASS (automated); physical pending |

Interim local run (record icon revision, before the overview-title edits): native regression **PASS 203/203**, release lint **PASS** (Gradle BUILD SUCCESSFUL), host regression **PASS 21/21**, schema comparison unchanged. First combined run: 203/205 native PASS; two title assertions FAILED at `Typeface.DEFAULT_BOLD.isBold` in Robolectric (UiStyleTest and PersonalDashboardTest). Explicit sans-serif Typeface.BOLD still reproduced the two failures: SDK 28 isBold() reads mStyle directly, while Robolectric ShadowLegacyTypeface implements getStyle() from FontDesc. Verified by javap of the installed SDK and shadow. Test the BOLD bit of typeface.style instead; the bold requirement remains unchanged. Final full retry **PASS 205/205** (55 historical, 0 failed/skipped); release lint **PASS 0 errors / 40 warnings**; host **PASS 21/21**; generated schema identical; git diff --check PASS. Commands: `python3 scripts/generate_native_schema.py`, `python3 -m unittest discover -s test/kotlin_migration -v`, `gradle -p kotlin-prototype --offline --continue :app:testDebugUnitTest :app:lintRelease` (JDK 21, Gradle 9.5.0, Android SDK 36). Physical-device checks remain pending, including actual rendered title, large fonts, light/dark, portrait/head-unit navigation and touch reachability. The automated status covers asserted behavior, not physical readability.

Expected artifact: `car_buddy_kotlin_test_0.0.5.17_universal_release.apk`. No repository/data/storage rules changed; no schema/signing/dependency changes. Phase 5 remains open, physical HP/head unit .17 pending. Owner has approved push and polling for this candidate; final physical acceptance remains open.

## QA run — 2027-01-02, owner-approved UI cleanup pitch

Baseline: main 6570b3d, previous .15 display-only/REG-11 200/200 native PASS. Owner approved all twelve previews, with edit/pause icons inside schedule card. Local implementation and regression were completed at .15; owner now authorizes version-only bump to .16, commit/push to main and CI polling. No schema or calculation changes.

| ID | Scenario / expected | Verification |
|---|---|---|
| UI-P01 | Root branding/settings preserved; child header has only Back/title; Settings no self-link; Back returns to appropriate page; Home shortcuts retained | Automated PASS (navigation); physical BLOCKED |
| UI-P02 | Schedule card edit and pause/play targeted to same schedule; confirm/cancel; snooze preset/custom/cancel from one entry; history expand and correct/remove/open service | Automated PASS; physical BLOCKED |
| UI-P03 | Service History card opens exact original record; no separate View Service Record; archived/protected records remain read-only | Automated PASS for exercised paths; physical BLOCKED |
| UI-P04 | Item delete icon removes only selected row; add, category, price, linked purchase, total, Save/Cancel and dirty guard unchanged | Automated PASS for exercised paths; physical BLOCKED |
| UI-P05 | Expense report transaction card opens correct original source; paging/filter/statistics and incomplete costs retained | Automated PASS for exercised paths; physical BLOCKED |
| UI-P06 | Category editable; dropdown selects stored canonical category, also allow custom type; Save/Cancel | Automated PASS for exercised paths; physical BLOCKED |
| UI-P07 | Both estimates unavailable: single Collecting data status, no empty chart heading; samples/reset retained; valid estimates unchanged | Automated PASS for exercised paths; physical BLOCKED |
| UI-P08 | Odometer History action labelled Update odometer; same form/save, correction protection | Automated PASS for exercised paths; physical BLOCKED |
| UI-P09 | Settings distinct Appearance/Regional groups, localized labels; car profile edit icon/create; display-only numbers, backup/restore unchanged | Automated PASS for exercised paths; physical BLOCKED |
| UI-P10 | Service Book options single Back; preview/save/open/share/print still reachable | PDF regression PASS; visual BLOCKED |
| UI-P11 | Enabled notification controls visible; permission remedy visible; Advanced OS/test remains reachable; scheduling unaffected | Reminder regression PASS; visual BLOCKED |
| UI-P12 | Portrait bottom nav, landscape rail and existing adaptive overview panes; compact contextual heading, no clipping at narrow/large fonts | Rotation regression PASS; physical HP/head unit BLOCKED |

Actual results (2027-01-02):
- Host: `python3 -m unittest discover -s test/kotlin_migration -v` — 21/21 PASS. `python3 scripts/generate_native_schema.py` — 14 tables, 11 indexes, 10 templates; generated schema-v4.sql identical. `git diff --check` PASS.
- First native run: 201/202 PASS; one UI test `MaintenanceScreenTest.recordServiceFromHomeRequiresMileageAndKeepsUnknownCost` failed with NoSuchElementException because it attempted to open a linked service before expanding newly collapsed completion history. Updated the test to assert collapsed state, expand history and open the same exact original record; retained all repository/record assertions. Added assertions for category picker/custom category, service item removal and Settings/odometer labels.
- Final native: `gradle -p kotlin-prototype --no-daemon --offline :app:testDebugUnitTest :app:lintRelease --continue` — BUILD SUCCESSFUL (3m 29s), 202/202 PASS across 34 XML suites, 0 failures, errors or skipped; all 55 historical record tests PASS. New tests: schedule icon grouping/edit, confirmed disable/enable/snooze/cancel; linked-card accessible click in both themes. Existing portrait/landscape rotation, report drill-down, service form, regional/REG-11, backup/restore and reminder regression also PASS. Debug/release/test compilation PASS.
- Release lint PASS — 0 errors, 38 warnings (30 prior warning count; additional unused legacy UI resources). Raw evidence: `app/build/test-results/testDebugUnitTest/TEST-*.xml` and `app/build/reports/lint-results-release.txt` under kotlin-prototype.
- Automated UI assertions: UI-P01–09 and UI-P12 partial/covered as described above, PASS for exercised paths. UI-P10 and UI-P11 PDF/reminder repository regressions PASS; their visual/control acceptance is BLOCKED pending physical device. All 12 physical portrait/landscape checks, APK signing/size and installation remain BLOCKED/pending owner testing. Owner authorized commit/push of .16 and polling this CI run; expected signed APK `car_buddy_kotlin_test_0.0.5.16_universal_release.apk`. CI results and physical acceptance pending; Phase 5 remains open.

Canonical QA test plan and runnable checklist for **native Kotlin / Android Views**, branch `main` (personal core; OBD deferred). Historical Phase 1–5 runs used `migration/kotlin-native`. Baseline candidate: 0.0.5.17-kotlin. This retrospectively consolidates the implemented feature checkpoints from foundation through Phase 2.6 and preserves the future product test plan separately below. English matches app labels.

## QA run — 2027-01-02, .15 main lint repair

Baseline: [main CI #66](https://github.com/Carousis/CarBuddy/actions/runs/53232832985), commit `d5732015972f0d0725fc21b00e767db75d755fb5`. Archived 33 test XML files confirm 190/190 PASS (0 failed/errors/skipped), including all three #65 failures. Lint: 50 errors, 24 warnings; signed APK skipped.

| Case | Expected | Repair / verification |
|---|---|---|
| LOC-003 | Format argument types match EN/ID resources; expenses, fuel samples, backup preview, diagnostics, notifications and PDF format counts without exceptions or numeric narrowing | Full archived lint report: 25 mismatches in 14 resources, reported once per locale. Correct 24 integer/Long positions to %d and explicitly stringify font scale (preserves precision). Host resource guard expanded to cover all 24 numeric positions. Android regression includes EN/ID page counts, Long.MAX_VALUE and exact font-scale text. |
| LOC-001 / UI-009 / UI-010 | Indonesian text and both adaptive rotation workflows | PASS in #66 archived XML; rerun pending after lint repair. |

Host 21/21 PASS; schema unchanged; all 50 reported errors addressed in source, lint rerun NOT RUN locally. Nonblocking warnings retained; no suppression or lint configuration edits. Android tests, signed APK, physical acceptance pending. No CI polling.

## QA run — 2027-01-02, .15 main CI regression repair

Baseline: [main CI #65](https://github.com/Carousis/CarBuddy/actions/runs/53232252906), commit `cd1e1cc854eafb490aa5349011e6f1de27924917`: debug/release Kotlin compilation PASS; host 21/21 PASS; Android tests 187/190 PASS; signed APK skipped.

| Case | Expected vs observed in #65 | Repair and verification |
|---|---|---|
| LOC-001 | Indonesian overdue label Terlambat; actual Overdue | Legacy Android `values-in` qualifier replaces `values-id`; original resource assertions retained, locale and inherited configuration assertions added. Native rerun pending. |
| UI-009 | Wide maintenance returns horizontal layout after rotation; actual vertical | Override locale only; supported System selection keeps original Context. Existing test unchanged; native rerun pending. |
| UI-010 | Portrait adaptive dashboards use one scroll container after rotation; actual two panes | Same configuration fix; existing test unchanged; native rerun pending. |

Host regression 21/21 PASS, resource parity and generated schema check PASS. Native rerun, lint, signing and device acceptance NOT RUN locally; no CI polling. Version and canonical data unchanged. Expected APK: `car_buddy_kotlin_test_0.0.5.15_universal_release.apk`.

## Historical QA plan — regional localization .15 checkpoint (conversion expectations superseded)

| Case | Expected | Verification |
|---|---|---|
| REGIONAL-001 | Choose IDR, USD; 10000 nominal unchanged, same currency on Home, expenses, service, fuel, PDF, persists after reopen; default IDR. | Kotlin pure and native UI regression added, NOT RUN |
| REGIONAL-002 | Source date TEXT, destination MDY and USD; export neutral default date slot, source untouched, restore destination date and currency unchanged; historical records, photos/reminders and integrity unchanged; old archives still accepted. | Native backup regression updated, NOT RUN |
| REGIONAL-003 | km↔mi and mL↔L/US/UK gal round trip including boundary Long values; distinct gallons; efficiency 10 km/L equals 10 L/100 km, 23.52 US mpg and 28.25 UK mpg; zero no inverse. | Pure Kotlin tests added, NOT RUN; no unit UI |
| LOC-001 | System default, en, id; language survives restart, English fallback, no duplicates or untranslated UI; device-only preferences. | PLANNED |
| LOC-002 | Compact translation in portrait/landscape, standard/large font; no unintended wrapping, clipping or icon movement; debug pseudo-locale. | PLANNED |
| LOC-003 | App locale number/date presentation and decimal parsing, stable ISO dates, user-entered/custom names unchanged, default category IDs stable. | PLANNED |
| LOC-004 | Notification refresh no duplicate, stable scheduling, PDF localized, backup cross-language. | PLANNED |
| UNIT-001 | All mileage/fuel/maintenance forms and edits, history, adaptive estimator, changes in unit never mutate stored quantity or totals; chart, PDF, reminder, tank and unit-cost consistent. | PLANNED |

Host regression 20/20 PASS; native SDK/Gradle/Kotlin/ADB not available locally. Android, lint, signed build/APK size and device verification NOT RUN. .15 is a development checkpoint, not completion of localization.

The original REGIONAL-003 and UNIT-001 conversion assumptions are superseded by the display-only QA section at the end; historical results are not acceptance of the revised contract.

## QA run — 2027-01-02, .14 CI repair

- CI baseline: [run 53220704284](https://github.com/Carousis/CarBuddy/actions/runs/53220704284), commit 8df71c1dbe1b4e39a35c083b9825d43b7e77fab3: 179/184 passed, 5 failed.
- Four backup tests failed on schema validation: the archive writer still required v9 although live SQLite and manifest are v10. Require v10 before export; retain strict schema/integrity/reference validation and legacy v8/v9 import.
- Service workflow failed when looking for Service History while still on schedule detail. Use Back to schedules first, reflecting approved compact detail navigation; retain all record and data assertions.
- Host regression: 20/20 PASS. Exact failed Android tests, lint, signed APK and device verification pending a fresh CI run; no polling.

## QA run — 2027-01-02, UI cleanup/date format (.14)

Baseline: main `f4cd7559ed1997c4f19e724cd4bcfc3bc925d3a0` (.13, owner accepted). Existing records are not rewritten.

| Case | Expected | Verification |
|---|---|---|
| UI-010 (A/D) | Service History/Record, Odometer History, Fuel Log, Manual Expenses, All Expenses/Statistics and Schedule details have a compact accessible Back/title row. Rotation and Back preserve navigation. | Native workflow assertions updated; NOT RUN |
| UI-011 (A/D) | History overflow opens Edit/Delete or Correct/Remove; cancel/delete confirmation and focused record actions still work; archived/shared records remain protected. | Native maintenance/fuel workflow assertions updated; NOT RUN |
| UI-012 (A/D) | Maintenance mileage-only/time-only/both display actual configured targets; original due appears only when different. Warning/initial fields remain in Edit Schedule; status/progress/completion history and snooze remain. | Source checked; native/device NOT RUN |
| UI-013 (A/D) | Fuel stats visible; both estimates/confidence and anomaly hint retained; expand/collapse reveals methods, samples and reset; reset cancellation/purchases intact. No duplicate insufficient trend message. | Native fuel regression updated; host fuel calculations PASS; native/device NOT RUN |
| UI-014 (D) | Profile nickname/no nickname, Home with/without plate/fuel, Tools, manual category collision and service item quantity 1/multiple/unknown price are readable and not redundant. Notification controls expand when enabled; blocked permissions obvious. | Source checked; device NOT RUN |
| DATE-001 (A/D) | Default dd/MM/yyyy; choose each of four formats, confirm preview, restart, change format without changing stored values; ambiguity 01/02 resolved by selected format. | Host SQLite preference/constraint PASS; native date parser and UI test added, NOT RUN |
| DATE-002 (A/D) | Manual entry/calendar icon and existing edit values in odometer, profile purchase, fuel, service, quick completion, schedule initial basis, manual expense, custom date range and PDF. Invalid dates/future restrictions remain. | Native parser/expense UI tests added; other native/device paths NOT RUN |
| DATE-003 (A/D) | Histories, Home latest date, due/original/preview, snooze, filter range, chart, reminder body, Service Book PDF use format; ISO comparisons/identities/totals unchanged. | Native PDF assertion updated; host cross-feature regression PASS; native/device NOT RUN |
| DATE-004 (A/D) | In-place database 4–9→10 preserves all prior columns/rows and defaults preference; backup v8/v9 import defaults preference, v10 restore retains preference. Invalid format rejected. | Direct migration, integrity, SQL constraints PASS (host); native backup round-trip and legacy test updated, NOT RUN |

- PASS host: `python3 -m unittest discover -s test/kotlin_migration -v` (20/20); `python3 scripts/generate_native_schema.py` (unchanged v4 schema); resource XML parse and `git diff --check`.
- BLOCKED locally: Android SDK/Gradle/ADB unavailable. New/updated Kotlin/Robolectric tests, Android lint/build, signed APK size and phone/head-unit layout not executed. No CI polling. Expected APK: `car_buddy_kotlin_test_0.0.5.14_universal_release.apk`. Install over .13, do not uninstall, and verify above cases.

## QA run — 2027-01-02, personal-mode label cleanup (.13)

Baseline: main `22a8920cb34ef1ea30d1f0ac09615a12c9418e5d` (.12), local tree verified identical. Source audit found repeated unguarded vehicle labels; active single-car views now omit them. No APK/device reproduction in this environment.

| Case | Expected | Verification |
|---|---|---|
| UI-007 (A/D) | Service History/Record, Fuel Log/focused record, Manual Expenses/focused record, Maintenance overview/detail, Odometer History and full expense transaction cards omit the active car name; Back, navigation, dates, amounts and maintenance status remain. | Source verified; native workflow assertions added, NOT RUN |
| UI-008 (A/D) | Record/edit service, fuel, expense and odometer; schedule picker/form/review, completion/correction omit redundant name. Required inputs, prior mileage, preview, dirty guard and save/cancel remain. | Source verified; native workflow assertions added, NOT RUN |
| UI-009 (A/D) | Home and Settings profile retain name/photo; PDF options/report, archived history identification and notification context retained. Portrait/landscape and multi-vehicle labels remain consistent; in-place update preserves records. | Source verified; Home/Settings and rotation assertions added, Android/device NOT RUN |

- PASS host: `python3 -m unittest discover -s test/kotlin_migration -v` (19/19); `python3 scripts/generate_native_schema.py` (unchanged schema); `git diff --check`.
- BLOCKED locally: native UI tests, lint, signed APK/size and physical device checks (no Android SDK/Gradle/ADB available). No CI polling. Expected APK: `car_buddy_kotlin_test_0.0.5.13_universal_release.apk`; install in place and verify UI-007–009 and existing relevant regression cases. No full-device cases marked passed.

## QA run — 2027-01-02, sharp profile photos (.12)

Baseline: main `06c0fe227a4831caac6d931320378b20d7e16d0e` (.11 plus investigation skill). Source trace: 216 px longest-edge power-of-two sampling of 1200×800 yields 150×100, while a square 96 dp view at 3× requires 288×288. Center crop therefore enlarges 100 px to 288 px. Real-device reproduction not available.

| Case | Expected | Verification |
|---|---|---|
| PHOTO-003 (A/D) | Home/Settings/Edit on 1×–4× density use physical-pixel thumbnails, including 192/216/288 px at 3×; square center crop without stretch. | Source fix; native graphics/UI tests added, NOT RUN |
| PHOTO-004 (A/D) | Portrait and landscape/wide source keep center crop; small existing photo not artificially enlarged in storage; output capped at 512 px. | Native graphics tests added, NOT RUN |
| PHOTO-005 (A/D) | Existing PNG bytes unchanged, missing/corrupt photo falls back; restart/replace/cancel/remove and backup round-trip preserve PHOTO-001/002 and BKP-002. PDF photo unchanged (PDF-002). | Native graphics tests added; host data regression 19/19 PASS; Android/device NOT RUN |

- PASS host: `python3 -m unittest discover -s test/kotlin_migration -v` (19/19); `python3 scripts/generate_native_schema.py` (unchanged schema); `git diff --check`.
- BLOCKED locally: Android SDK/Gradle unavailable; native `PhotoStoreTest` (five cases), existing Android suite, lint, signed APK/size and actual phone/head-unit sharpness not run. No CI polling. Expected APK: `car_buddy_kotlin_test_0.0.5.12_universal_release.apk`; install in place, check same photo on Home, Settings, editor and after restart. Re-select original only if current stored photo itself is low-resolution.

## QA run — 2026-12-31, host regression

- Tested commit: `444dbfa5627847e4001f34112ab1cf6ad60b0d7a` (0.0.2.10 source); synthetic SQLite fixtures on host.
- **PASS — REG-002, host portion only:** four tests passed: v4→v5 migration preserves history/unknown prices; failed transaction rolls back; online snapshot includes committed WAL; snapshot remains independent of later changes.
- **PASS — schema portion of REG-002 / FND-001:** generator verified 14 tables, 11 indexes and 10 templates. Generated schema Git blob `c712eaa61e9b610b896149cadad91daaa3b0f6b7` matches the .10 repository tree.
- **NOT RUN — remaining FND-001 / REG-002:** Kotlin/Robolectric, Android compatibility, lint and signed build require Android SDK and Gradle, unavailable in this environment.
- **NOT RUN — device cases:** no ADB or Android emulator/device available. At that run no claim of .10 phone acceptance, reboot behavior, performance or notification delivery. Owner subsequently reported .10 safe; individual outcomes remain unverified. Owner previously reported .08/.09 safe, without individual case results.
- CI was not polled. Full-case checkboxes remain unchecked because the host checks cover only portions of those cases.

## QA run — 2026-12-31, combined .02 host regression
- PASS host portions: 7 SQLite tests, v4 schema byte-identical, v5→v6 and v6→v7 migrations preserve existing tables; constraints, rollback, WAL checks. Android SDK/Gradle/ADB absent; Kotlin/Robolectric, lint, signed build/bytes, real device tests NOT RUN; no CI polling. Owner accepted .10 as safe and approved 3.1–3.3, individual .10 cases not verified.
- .02 expected APK: car_buddy_kotlin_test_0.0.3.02_universal_release.apk; install over .10 without uninstall. All device checkboxes below remain unmarked.

## QA run — 2026-12-31, combined .05 host regression
- PASS host portions: 8 SQLite tests including v7→v8 nullable link preservation/FK/delete protection; byte-identical generated v4 schema. All previously implemented host regression passes. Android tests (including new report/link/drill-down), lint, signed build/bytes, and real device NOT RUN: no SDK/Gradle/ADB. .02/.05 owner acceptance pending at implementation; no CI polling. Owner subsequently reported .05 installed and safe; separate .02 and individual device results not reported.
- Expected APK: car_buddy_kotlin_test_0.0.3.05_universal_release.apk; install after .02 without uninstall. Also verify direct upgrade from .10 in a separate synthetic fixture; do not clear user's device. All real-device checkboxes remain unchecked.

## QA run — 2026-12-31, .06 final regression candidate
- Baseline GitHub commit `29e76166bd228b509988a7f109247be2208d4e97`; 41 source/schema/test/document blobs matched the local files before edits. No app behavior change in .06.
- **PASS (host only):** `python3 -m unittest discover -s test/kotlin_migration -v` — 10 tests, including all existing checks and two new tests covering direct v4/v5/v6/v7→v8 preserving original rows (including two cars, photo path, settings, mileage, service, maintenance and snooze; fuel/manual expenses where present) and atomic rollback of a late migration failure (REG-007). Photo files and Android SharedPreferences not exercised by SQL tests.
- **PASS (schema only):** `python3 scripts/generate_native_schema.py` — 14 tables, 11 indexes, 10 templates; regenerated v4 blob `c712eaa61e9b610b896149cadad91daaa3b0f6b7` unchanged.
- **NOT RUN:** Kotlin/Robolectric, lint, signed APK, APK bytes/delta, Android device/head-unit, notification timing and report performance (no Gradle/SDK/ADB). No CI polling. No full-case checkboxes marked on partial evidence.
- Owner reported .05 installed and safe on phone; not per-case acceptance. .06 gate remains open pending CI and owner device verification. Expected artifact: car_buddy_kotlin_test_0.0.3.06_universal_release.apk. Install in-place over .05.

## QA run — 2027-01-01, .00 Quick Tools / Inclinometer
- Owner reported 0.0.3.06 installed and safe on phone; Phase 3.7 general acceptance only. Individual device outcomes and independent CI verification not reported.
- Verified baseline GitHub commit `af3b3d2b62ba71b09a57f044e2ea2f150951a222`; 31 relevant local files matched GitHub blobs before editing.
- **PASS (host only):** `python3 -m unittest discover -s test/kotlin_migration -v` — 10 SQLite regression tests. **PASS (schema only):** generated v4 schema unchanged; 14 tables, 11 indexes, 10 templates. No v8 schema changes.
- **NOT RUN:** InclinometerTest / InclinometerScreenTest, full Kotlin/Robolectric, Android lint/build, signed APK bytes/delta, device/head-unit tilt and lifecycle/performance; Gradle, SDK, Kotlin compiler and ADB absent. CI not polled.
- Expected artifact: car_buddy_kotlin_test_0.0.4.00_universal_release.apk. Install in place over 0.0.3.06; use synthetic data until backup/restore accepted.

## QA run — 2027-01-01, .01 animated Inclinometer
- Baseline `8953ab5be2a149e6863e503e31f1d66c79d226bf`; 27 local source/document/schema blobs matched. Owner approved animated revision; .00 separate phone acceptance/CI not reported.
- **PASS (host only):** 10 SQLite regression tests; v4 generated schema unchanged (14 tables, 11 indexes, 10 templates). No schema, permission, signing or dependency change.
- **NOT RUN:** new pure Kotlin easing/wrap and Robolectric animated gauge tests, lint, signed APK/size, actual tilt direction/rendered FPS/head-unit performance. No local Android SDK, Gradle, Kotlin compiler or ADB; no CI polling. No full cases marked pass.
- Expected artifact car_buddy_kotlin_test_0.0.4.01_universal_release.apk; install in place over .00 or .06. Still Phase 4.1; backup now .02.

## QA run — 2027-01-01, .02 off-road Inclinometer
- Baseline `f86c636ca89b373e748ef440640fdda4e6b3f0f1`. Owner approved dual gauges after rejecting .01 visual design; no independent .01 CI/device results.
- **PASS (host only):** Host regression: `python -m unittest discover -s test/kotlin_migration -v` — 10/10 PASS; `python scripts/generate_native_schema.py` and byte comparison — PASS, unchanged v4 baseline (14 tables, 11 indexes, 10 templates).
- **NOT RUN:** Kotlin/Robolectric tests (gauge easing, sign, two-axis lifecycle and portrait/landscape layout), lint, signed APK/size, actual tilt direction/FPS/PSS and device checks. SDK/Gradle/Kotlin compiler/ADB unavailable; no CI polling. No full cases marked pass.
- Expected APK: car_buddy_kotlin_test_0.0.4.02_universal_release.apk. Install in place, verify CLN-001–007 plus applicable prior regression. Backup remains gated, now .03.

## QA run — 2027-01-01, .04 backup and restore
- Baseline `ea4a5ff86fbe15faed2367c2b11305e817f72f73`. Owner approved combined scope after .02 visual acceptance.
- Host: `python -m unittest discover -s test/kotlin_migration -v` — 10/10 PASS; `python scripts/generate_native_schema.py` + byte comparison — PASS, unchanged schema snapshot. Added BackupRestoreTest for actual Android archive round-trip with photo/reminder settings, injected failure rollback, pending-journal startup recovery, truncated/traversal archives, missing photo and unsupported schema. Android/Kotlin/Robolectric, lint, APK size, SAF and real-device interruption/power-loss cases NOT RUN locally (SDK, Gradle, Kotlin compiler and ADB missing); CI not polled.
- Expected artifact car_buddy_kotlin_test_0.0.4.04_universal_release.apk; verify in-place upgrade and restore only with disposable fixture data. No full BKP case recorded PASS yet.

## QA follow-up — 2027-01-01, .04 backup/restore CI and host evidence
- Tested code commit `f2a9d986219527b13af08552f812757f94e3e6f5`; [GitHub Actions run #35](https://github.com/Carousis/CarBuddy/actions/runs/53031933420), job 164210221567 completed SUCCESS. Kotlin compilation, `:app:testDebugUnitTest` (executed, not skipped/cached), `:app:lintRelease`, signed release build, certificate/package/version and 25 MB APK gate passed. Logs report 43 actionable tasks executed; test XML/per-method output not archived, so individual method status is inferred from the successful unfiltered suite and no full QA case is marked PASS.
- **PASS (automated suite):** BackupRestoreTest covers one-car + odometer/photo/preferences round-trip, injected pre-commit failure rollback, pending-journal recovery before Store open, truncated ZIP and path traversal rejection, missing photo export rejection, unsupported schema rejection. Native SQLite host tests: 10/10 PASS locally and CI; regenerated v4 schema byte-identical.
- **PASS (independent host experiment, not app implementation):** two vehicles including archived; 17 tables, 31 rows, odometer, service, prior-purchase link, maintenance/snooze, fuel, manual expense, theme/active ID, photo bytes and manifest retained through ZIP/SQLite round-trip. Atomic file replacement/rollback returned exact original bytes. Synthetic temporary files only.
- **NOT RUN:** full Android multi-vehicle end-to-end/fresh install transfer, full invalid file matrix (CRC/duplicate/oversize/FK/PNG), actual SAF cancellation/provider/disk-full, process kill/power-loss, head-unit RAM/FPS and in-place device upgrade. Current DB must be openable for Settings backup/restore. Do not treat automated suite as physical-device acceptance.
- Signed APK ZIP artifact [18356628188](https://github.com/Carousis/CarBuddy/actions/runs/53031933420/artifacts/18356628188) (832,833 bytes ZIP; APK size guard passed, exact raw APK bytes not in logs), versionCode 35, SHA-256 APK `3c6d881c65619309d41eca766b01edb80c0cd2760da320c547a0420282b064f9`.
- Details: [Backup/restore QA report](QA_BACKUP_RESTORE_0.0.4.04.md). Use synthetic data until device acceptance. PDF remains gated.

## QA run — 2027-01-01, .06 PDF service book and final regression
- Baseline `9c8cc59f7692edba5554b6713744dece5601749c`. Owner authorized combined Phase 4.4 PDF service book and Phase 4.5 final regression on 2027-01-01 after reviewing .04 automated QA. No separate .05 APK; combined candidate 0.0.4.06. .04 automated CI passed but actual phone/head-unit backup/restore acceptance not reported; do not claim release or advance next phase until accepted.
- Host regression: `python -m unittest discover -s test/kotlin_migration -v` — 10/10 PASS; `python scripts/generate_native_schema.py` and byte comparison — PASS, unchanged v4 schema. Added 5 service-book tests (cost semantics/unknown prices, date bounds, wrapping, selected/archived vehicle isolation and optional sections, read-only PDF path/provider). Full Kotlin/Robolectric, lint, signed APK/size, actual rendered PDF, SAF/share/print, device/head-unit and backup/restore physical acceptance NOT RUN locally (SDK/Gradle/Kotlin/ADB unavailable). CI configured for full regression and per-test result artifact; no polling.
- Expected signed APK car_buddy_kotlin_test_0.0.4.06_universal_release.apk. Prior .04 automated QA recorded above; no physical-device acceptance inferred. All applicable PDF/BKP/CLN/REG and prior regression cases remain unchecked until executed.

## QA follow-up — .06 CI fix
- CI attempt #36 ([run 53044734403](https://github.com/Carousis/CarBuddy/actions/runs/53044734403)) failed at `:app:compileDebugUnitTestKotlin`: provider test nested `apply` shadowed the non-null test context with nullable ContentProvider.context. Fixed by explicitly capturing the test application context and setting ProviderInfo; read-only test checks actual fixture bytes. No runtime code or versionName change; original .06 signed APK was never built. Synthetic SQL fixture verified locally (integrity OK, no FK violations, Rp150,000 selected-car total); full Android tests/build pending next CI.

## QA audit — 2027-01-01, Phase 5.1
- Source baseline `0c25afadb03e463550b90ca4383757714292bc64`; 0.0.4.06 installed and tried by owner on phone, generally safe; no individual case outcomes or device details supplied. Owner approved personal-use 5.1 audit/documentation only.
- **PASS (host only):** 14 fixture/script/asset blobs matched exact baseline; `python3 -m unittest discover -s test/kotlin_migration -v` 10/10; `python3 scripts/generate_native_schema.py` generated v4 blob `c712eaa61e9b610b896149cadad91daaa3b0f6b7`, unchanged.
- **NOT RUN in this audit:** Kotlin/Robolectric, Android lint/build, current .06 CI verification, signed APK size, backup/restore/PDF/inclinometer case-by-case and head-unit measurements. No CI polling. Prior .04 CI and earlier user general acceptance are not current per-case proof.
- See [Phase 5 audit](PHASE_5_AUDIT.md) A5-01–06; print-page handling is an investigation, not a confirmed bug. Existing REG/BKP/PDF/CLN cases retain their checkboxes.

## QA run — 2027-01-01, Phase 5.2 / 0.0.5.00

- Source baseline `f4d8a5a2018ddbb260ee968cd08b39b3cbdbca35`; owner authorized integration and calculation testing, evidenced fixes, documentation, commit/push. No separate feature scope.
- **FAIL → PASS (host SQL, P52-001):** same-day completion recorded out of order previously selected the earlier reading; native history and due-selection SQL now agree on the later odometer sequence. **PASS (host SQL, P52-003):** two-car/date query isolation and known totals, including a prior purchase counted once, using an independent Decimal oracle. The host does not execute Kotlin arithmetic or repository transactions.
- **PASS (host):** 12/12 SQLite tests (10 existing + 2 integration); generated v4 schema blob `c712eaa61e9b610b896149cadad91daaa3b0f6b7` unchanged.
- **NOT RUN:** three new `Phase5IntegrationTest` Robolectric tests, remaining Kotlin suite/lint/build/signed APK size, physical notification and UI/PDF checks. No Android SDK, Gradle, Kotlin compiler or ADB. No CI polling. No complete QA cases marked passed.
- Expected APK: `car_buddy_kotlin_test_0.0.5.00_universal_release.apk`; install in place over .06 only after CI succeeds. Use disposable cars for the following tests; do not clear personal data.

| Case | Scenario / expected | Verification |
|---|---|---|
| P52-001 (A/D) | Record same-task completion at later odometer then enter earlier same-day completion using an existing reading; next due uses later mileage, snooze remains; deleting latest falls back and clears snooze. | PASS native SQL portion; Android/device NOT RUN |
| P52-002 (A/D) | Same-date fuel, service and Quick Complete corrections between surrounding readings retain position; invalid correction rolls back; manual/shared observations retained. | Code path reviewed; Kotlin/device NOT RUN |
| P52-003 (A/D) | Two cars, shared service/fuel mileage, two tasks, paid part Rp320000, fractional labor Rp50000, unknown/free lines, two fills: car A Rp650000 known/1 incomplete, car B Rp50000, all Rp700000; 10.0 km/L, Rp1000/km; date/source and car filters, PDF snapshot, reminder eligibility and archived isolation. | PASS native SQL/independent arithmetic subset; combined Kotlin/device NOT RUN |

Cross-reference prior ODO-004, QCK-003/005, SVC-004, FUEL-005, REM-005, SNZ-003 and relevant expense/PDF cases. See [Phase 5.2 report](PHASE_5_2_REPORT.md).

## QA run — 2027-01-01, Phase 5.3 / 0.0.5.01

Baseline `e9bb695a2ec62433cf8e84bd65961e3f0a2daed6`; owner installed .00 and reported safe on phone. 106 relevant baseline file hashes matched before editing. Owner authorized combined scope and brand assets. See [Phase 5.3 scope](PHASE_5_3_SCOPE.md).

- **PASS (host portion):** 12/12 Python SQLite migration/integration/snapshot tests; regenerated schema v4 Git blob `c712eaa61e9b610b896149cadad91daaa3b0f6b7` unchanged. All 12 manifest/resource XML files parse. Host checks do not execute the new UI or Kotlin chart rules.
- **NOT RUN:** Gradle/Kotlin/Robolectric, lint, resource compilation, signed APK size, actual layout fit, charts, theme, head-unit FPS/PSS and device regression. SDK/Gradle/Kotlin compiler/ADB unavailable. No CI polling. No complete device case checked off.

| ID | Test / expected | Evidence |
|---|---|---|
| P53-001 (A/D/S) | Empty personal Home → Create Car Profile → Save required data → Home; Settings edits same car; no Garage/Select/Archive UI; Back and rotation work. | Android test added, NOT RUN |
| P53-002 (A/D/S) | 1024×600 dp landscape and 800×480 dp target; normal font; Home no scrolling when content fits, 4 nav tabs and all actions visible; portrait ≥340×700 dp and small/font fallback remain reachable; keyboard/forms scroll. | Source implementation; Android/device NOT RUN |
| P53-003 (A/D) | Expenses default breakdown donut, monthly bars, date/category filters, zero values, empty state, unknown subtotal, paid part counted once, transaction drill-down refresh. Check exact values and no fictitious points. | Prior SQL host portions PASS; new Android tests NOT RUN |
| P53-004 (A/D) | Fuel interval line based on consecutive chronological fills, gaps for zero distance or unknown, latest ≤12 intervals in chosen period; summary still existing estimates. | Kotlin tests added, NOT RUN |
| P53-005 (A/D) | Maintenance max known time/km interval percentage clamped 0–100; disabled/unknown omit unavailable bars, existing status/due/snooze unchanged. | Kotlin tests added, NOT RUN |
| P53-006 (D) | Launcher icon and CarBuddy graphic wordmark, dark/light, contrast, 48dp shortcut touch targets, no duplicate Save, validation retains input, open/close Tools sensor absent/present. | XML parse PASS only, APK/device NOT RUN |
| P53-007 (A/D) | Profile, odometer history, direct Fuel/Service/Expense forms, maintenance completion, reminders, PDF, backup/restore (disposable only), install in place and reopen. | Host existing 12 tests PASS only; Android/device NOT RUN |

Garage multi-car UI cases (including switching/add-other/archive) are **N/A for personal mode**, deferred to Car Management; preserve historic checkboxes and storage/repository tests. No special multi-car upgrade/restore handling added. Expected APK `car_buddy_kotlin_test_0.0.5.01_universal_release.apk`; install after CI passes. Actual resolution/density and performance measurements are still required; Phase 5.4 not started.

### CI follow-up — run #39

- [Run 53060272790](https://github.com/Carousis/CarBuddy/actions/runs/53060272790), job 164303317630: SQL schema/12 host tests and production Kotlin debug/release compilation succeeded. Unit-test compilation failed at PersonalDashboardTest.kt:21, missing RobolectricTestRunner import; signed APK build skipped. Lint completion and Android test execution not confirmed. Corrected the import only; version remains 0.0.5.01. Local host tests rerun, no CI polling. P53 device cases still NOT RUN.

### CI follow-up — run #40

- [Run 53060661811](https://github.com/Carousis/CarBuddy/actions/runs/53060661811), job 164304616536: schema and 12 host tests PASS; Android unit tests executed, 102/103 PASS, including four DashboardVisualsTest methods, PersonalDashboardTest and all ReminderSchedulerTest methods. Sole failure MaintenanceScreenTest.notificationRoutesSelectTheCorrectVehicleAndRejectCrossVehicleSchedule (line 524) expected implicit car switching from a hidden-car reminder, contrary to Personal Mode. Adapted the assertion and fixture to verify correct active car route, hidden-car rejection, foreign task fallback, and odometer action. No runtime change; final lint/signed build not confirmed. New test not yet executed; next CI not polled. Physical head-unit/device checks remain NOT RUN.

## QA run — 2027-01-01, Phase 5.3 / 0.0.5.02

Owner reports .01 installed and safe on phone (general acceptance only). Base cd318f23c25ddb340a5df7d983a4c34a2099424f. Host 12/12 SQLite tests PASS, v4 schema unchanged. Android tests, lint, signed APK/size and device checks NOT RUN locally (SDK/Gradle/Kotlin/ADB unavailable). No CI polling.

| ID | Test / expected | Evidence |
|---|---|---|
| P53-008 (A/D/S) | Maintenance 1024×600 and 800×480 dp landscape, normal font: fixed header/nav; left profile/odometer, status, Record Service, Service History, add/filter; right schedule cards, no outer page scroll; scroll independently when long. Rotate portrait: stacked list, retained filter/status; detail/completion/snooze and back work; empty profile, no schedules, empty filter, short/narrow/font fallback reachable. | New adaptive dashboard Android test added, NOT RUN; physical fit NOT RUN |
| P53-009 (A/D/S) | Expenses in the same orientations: fixed shortcuts in wide landscape, left filters/total/donut/monthly, right at most five latest matching transactions; All Expenses opens full filtered report with existing pagination and drill-down; empty, unknown cost and zero data handled. Rotate portrait/back: retain filters and totals; no phantom rows or record changes, full histories/edit forms scroll. | New adaptive dashboard Android test added, NOT RUN; physical fit NOT RUN |

Repeat applicable P53-001–007 and prior regression. Expected APK `car_buddy_kotlin_test_0.0.5.02_universal_release.apk` after CI succeeds; install in place. No performance claim before physical head-unit measurement.

## QA run — 2027-01-01, Phase 5.3 / 0.0.5.03

Owner reports .02 looked unchanged; actual device dimensions not measured. Baseline b2165c7aa2473bba25a1141dba04faaf01fd78bc. Shared Home landscape predicate for both overview pages; height now determines scroll strategy rather than layout. P53-008/009 still apply; add the following regression.

| ID | Test / expected | Evidence |
|---|---|---|
| P53-010 (A/D/S) | Rotate Home, Maintenance and Expenses at 780×360 dp (rail), 640×360 dp (bottom navigation), 1024×600 dp: all three show two columns when available content width >=500 dp and font scale <=1.3; dashboard panes scroll independently. At 640×240 dp keep columns under one outer scroll. Portrait and insufficient width/large font remain stacked; details and forms reachable, filters/data intact. | Extended Android adaptive dashboard test for both menus, NOT RUN; real-device checks NOT RUN |

Host 12/12 SQLite tests PASS; regenerated schema v4 unchanged. Android SDK/Gradle/compiler/ADB unavailable; Android test/compile/lint/build/size not run locally. Expected APK `car_buddy_kotlin_test_0.0.5.03_universal_release.apk`. Install in place after successful CI; check version and both landscape overview screens. No CI polling.

## QA run — 2027-01-01, Phase 5.4 / 0.0.5.04

Owner accepted .03 as sufficient for now and authorized diagnostics for head unit without ADB. Base ca0ed8c9eeae6a1b607a76609bb1f517569db3a4. Host 13/13 PASS, including benchmark fixture/queries; generated schema unchanged. Android tests, build, lint, APK size, actual timings and export NOT RUN locally (SDK/Gradle/compiler/ADB unavailable). No CI polling.

| ID | Test / expected | Evidence |
|---|---|---|
| P54-001 (A/D/S) | Settings → Device diagnostics after cold process, capture PSS, heap, startup, device dimensions/model and row counts; no vehicle names, plate, dates, records, IDs or amounts in exported text. Open/close/reopen, dark/light, portrait/landscape, no monitoring when closed. | Source; Android/device NOT RUN |
| P54-002 (A/D/S) | Parked Run benchmark with profile: three rounds of Home/Maintenance/Expenses/Settings/Fuel Log, first draw median and individual samples, PSS before/after/peak sampled, frame metrics or unavailable; return to Settings and show report. Empty profile skips Fuel Log; no records modified. Record actual data counts and verify prior totals. | Android/device NOT RUN |
| P54-003 (A/D) | Isolated temporary database with 100/1,000/10,000 dummy rows; exact total, first-20 page, nonnegative timing, cleanup after completion/failure/cancellation; unchanged production rows and active profile. | Host query/fixture PASS; Android isolation test added NOT RUN |
| P54-004 (A/D/S) | Back while rendering or SQL running, rotate, background/resume, incoming reminder; no stale listener/callback, return to usable Settings, repeat run after worker stops. Export current/last report as .txt through picker, cancel picker or clipboard fallback when absent. No crashes / data changes. | Android start/cancel test added NOT RUN; device export/lifecycle NOT RUN |
| P54-005 (D) | Compare three real runs on phone/head unit under same orientation/font, workload and conditions; note missing frame data, refresh budget and startup semantics. Manually test scrolling, PDF generation and normal background/resume as applicable; do not assume leak-free from snapshots. | NOT RUN |

Repeat applicable prior regression, including P53-008–010 and backup/restore on disposable fixtures. Expected APK `car_buddy_kotlin_test_0.0.5.04_universal_release.apk`. Follow [Phase 5.4 procedure](PHASE_5_4_SCOPE.md). Actual device timings and acceptance required before optimization or Phase 5.5.

### .04 CI follow-up — run #44

[Run 53065412618](https://github.com/Carousis/CarBuddy/actions/runs/53065412618): host 13/13 PASS and Android Kotlin compilation completed. Android 105/106 PASS; P54-004 start/cancel test PASS; P54-003 synthetic SQLite isolation test FAIL (ClassCastException at PerformanceDiagnosticsTest.kt:34, short stack log). Replaced SQLiteOpenHelper.use with explicit close matching existing backup initialization; explicitly close SQLiteStatement; initialize schema transactionally. Full exception logging enabled. Host 13/13 PASS after fix. Android retry, lint/build/size and physical QA not confirmed; no CI polling. No test disabled or version bump.

### Phase 5.4 source memory/lifecycle audit — 2027-01-01

Baseline b7ff907dd998747f69eb71898872c7b750df33ac (.04). Prior CI [run #45](https://github.com/Carousis/CarBuddy/actions/runs/53067536534) succeeded. Owner supplied two actual head-unit diagnostic runs (different profile states); present performance acceptable. See [full source audit](PHASE_5_4_MEMORY_AUDIT.md). Host 13/13 PASS on rerun; runtime code unchanged. These static results are not equivalent to Android heap testing.

| ID | Case / expected result | Result |
| --- | --- | --- |
| P54-006 (S) | Review Activity/View lifetime, sensor register/unregister, gauge frame callbacks, diagnostics listeners and Handler cleanup; no evidenced unbounded retention. | PASS (source review only) |
| P54-007 (S) | Review database/cursor/statement, ZIP/streams, bitmap/PDF and worker resource ownership and cleanup. | PASS (source review only; bounded retention and blocked I/O caveats recorded) |
| P54-008 (D) | Repeated navigation, rotation, background/resume, sensor and PDF use under the same workload; confirm old Activities/bitmaps become collectible and retained heap does not grow without bound. | NOT RUN (no heap instrumentation or soak evidence; only investigate further if needed) |

P54-005 remains incomplete: two non-equivalent device runs are evidence, not the three comparable runs or all manual checks specified. Phase 5.4 source audit complete for owner-selected scope; no rebuild or version bump, no CI polling. Phase 5.5 requires owner direction.

### Combined Phase 5.5 + 5.6 — final personal regression (2027-01-01)

Baseline 825ea2f37388619b213fad02135702899be31899 (0.0.5.04-kotlin). Owner approved combining backup/update and final regression. See [final regression report](PHASE_5_FINAL_REGRESSION.md). No runtime/version/schema change. The CI artifact naming bug is fixed; new Android test and full CI rerun not locally executed.

| ID | Case / expected result | Result |
| --- | --- | --- |
| P55-001 (S/A) | Phase 4 format/schema compatible with current app; archived data and settings reopen with unchanged records. | PASS (11 identical baseline files; synthetic host archive/reopen parity, 17 tables/29 rows; real Android old-APK archive restore NOT RUN) |
| P55-002 (A/D) | Personal-mode active car, theme, reminders, odometer, maintenance, linked expenses, service and fuel survive normal backup → restore into an empty disposable test DB. | Host simulation PASS; added Kotlin BackupRestoreTest method NOT RUN; physical SAF workflow NOT RUN |
| P55-003 (S/A/D) | Update in place retains records/settings; identical schema, valid app ID and signing, no destructive migration. | PASS (source and host migration/SQLite reopen only; prior general owner installation reports; current physical before/after update NOT RUN) |
| P56-001 (A) | Re-run all available host regression and regenerate native SQL; totals/chronology, ownership, migration, rollback, prior purchase, snapshot and large synthetic data correct. | 13/13 PASS; generated v4 schema identical |
| P56-002 (A/S) | Downloadable APK artifact name matches packaged version, bad version rejected; signature/package/size gates retained. | PASS for 6 shell fixtures and output wiring; actual signed APK/upload NOT RUN |
| P56-003 (A/D) | Current Android suite, UI/navigation, sensor, reminders, PDF and device workflow regression. | Prior .04 CI succeeded; current Android suite and new physical checks NOT RUN; carry existing case-specific evidence, do not blanket-pass |

No CI polling. Keep installed .04; changes are QA/docs/CI only. Physical release acceptance remains owner-gated; no uninstall or clear of real data. No disaster recovery or Phase 6 implementation.

### Phase 6.0 — repository and CI transition (2027-01-01)

Baseline native source 515002c8e599e62701f2761b0e9871d3655c91f6. Owner authorized branch/CI/documentation only; no OBD functionality or APK version change. [Scope and verification](PHASE_6_SCOPE.md).

| ID | Case / expected result | Result |
| --- | --- | --- |
| P60-001 (S) | Main is an ancestor of native baseline; preserve history, prepare CI/docs before moving main, derive experimental branch from updated main without changes to runtime. | PASS (ancestry and source tree checked; ref operations verified separately at publication) |
| P60-002 (S/A) | Kotlin CI push/manual targeting main and feature/obd2; no legacy Flutter jobs on active branches; existing native verification steps unchanged. | PASS (YAML parse, trigger/guard inspection, 23 shell run blocks pass bash syntax) |
| P60-003 (A) | Native SQL generator and existing host tests pass with unchanged schema. | 13/13 PASS; generated v4 blob unchanged |
| P60-004 (A/D) | Actual CI tests/lint/signed artifact and physical acceptance. | NOT RUN locally; no CI polling; no new installation needed for CI/docs-only transition |
| P60-005 (D) | OBD hardware and feature testing. | N/A for 6.0; no adapter or OBD implementation |

Remaining Phase 5 case-specific physical checks are unchanged; keep current APK and data. Future Phase 6.1+ work only on feature/obd2 after owner direction.

### 0.0.5.05 — rolling fuel estimate regression (2027-01-01)

Baseline 3083783624e6d61acb7c0444677765133ea38c2a. Owner authorized main revision and sync to feature/obd2 before OBD development. See [scope, formula and thresholds](FUEL_ESTIMATION.md).

| ID | Case / expected result | Result |
| --- | --- | --- |
| FUEL-R01 (A) | Weighted km/L and IDR/km with at most 10 intervals; insufficient for 0/1 entry or invalid distance. Missing fill exits rolling window; no fictitious data. | Host SQL/oracle PASS (10 → 11 → 10 km/L); Kotlin tests NOT RUN |
| FUEL-R02 (A/D) | Low/Medium/High based on interval count and liters, not calibrated accuracy; trend matches rolling summary; Home current across months. | Host oracle/query PASS; Kotlin/UI and physical checks NOT RUN |
| FUEL-R03 (A/D) | Cancel reset leaves readings; confirm persists per profile; first post-reset fill baseline, second valid fill estimate; old/backdated and same-second cases; totals/history unaffected. | Host cutoff/filter/parity PASS; added repository/UI tests NOT RUN |
| FUEL-R04 (A/D) | Backup/restore retains all records/settings, clears only device-local estimate cutoff after successful restore; no new schema. | Static schema identical; Android restore regression NOT RUN |
| FUEL-R05 (A/D) | All prior host regression, APK in-place update and actual car efficiency verification. | 15/15 host PASS; Android suite/build and real device NOT RUN |

No CI polling. Same APK ID/signing; expected .05 artifact after CI. Do not clear working data. Phase 6.1 not started.

## How to run and report

- Copy this checklist for each build or record a separate QA run; keep permanent IDs and expected results unchanged unless requirements change. Mark only cases actually executed and passed. Record **PASS / FAIL / BLOCKED / NOT RUN / N/A**, observed result, reproduction steps, build/commit and device. A general owner approval is not an individual case result.
- Use fake vehicles, notes and service data. Never uninstall or clear the user's working app to test clean install; use a separate test device/emulator/profile. No real data until Phase 4 backup/restore is implemented and verified. Consent to destructive actions only on disposable fixtures.
- Run smoke first (S); run the full applicable regression before accepting .10 and subsequent phase checkpoints. A = automated/host or Android regression; D = manual real-device; S = priority smoke. Automated fixtures are not substitutes for actual notification delivery, compatibility, performance and Android lifecycle tests.
- Record phone OS/API, device model, orientation, font scale, notification permissions/channels, battery saver, local timezone, build/versionCode, signed APK bytes and CI run URL. Use airplane mode for offline tests (local media only). Record head-unit separately: Android API >=24, orientation, available memory, startup/PSS; owner currently prefers phone first.
- Defects: record ID, severity (blocker/data loss, major, minor), steps, actual vs expected, screenshot/log (no personal data). Stop on data loss, cross-car mutation, unexpected schema reset, crash preventing use, signing/upgrade failure, or repeated notification spam. No CI polling; inspect when explicitly requested or review user-provided result.
- Install signed APK over the last accepted version (no uninstall). Owner acceptance required before next phase; .10 closes Phase 2.6 only after acceptance.

### Run record (copy for each build)

| Field | Value |
|---|---|
| Version / commit / APK hash | |
| Upgrade from / clean fixture | |
| Device / Android API / orientation / font scale | |
| Date / tester / local timezone | |
| Notification permission / channels / battery restrictions | |
| CI test/lint/build result and APK size | |
| PASS / FAIL / BLOCKED / NOT RUN / N/A counts | |
| Defects / acceptance decision | |

### Standard fixture

- Vehicle A: Suzuki Aerio 2004, 185000 km (today); vehicle B: Toyota Avanza 2015, 92000 km (today). Use earlier valid readings where needed; adjust dates relative to test date.
- A: mileage Oil 5000 km interval, initial 180000 km; date-only Filter 30 days with initial date 30 days ago; combined Brake check with one known earlier threshold. A second identical starter template is allowed on B, not twice on A.
- Service fixture: one combined package Rp300000, labor Rp50000, unknown-price item and optionally a free (0) item; actual mileage 185100. Start independent cases from a clean fixture or record the changed state; don't assume all cases share one linear sequence.
- For reminders, enable master and required channels; use date-only tasks with no previous delivery before chosen local time and mileage cases crossing an actual threshold. To test stale odometer, use a separate vehicle with last actual reading at least configured days ago. Device alarms are inexact; don't mark fail solely because an alert is not exact to the minute.

## 1. Foundation, build, navigation and performance

- [ ] **FND-001 (A/S)** Clean checkout native CI: generated SQL identical, host SQLite tests, Kotlin unit/repository/Robolectric tests, release lint and signed build pass. No Flutter/NDK build in native pipeline.
- [ ] **FND-002 (D/S)** Install .02 in place over accepted .10, launch/relaunch offline; same independent Kotlin package, cars, photos, selected car, readings, schedules, service history, prefs and snoozes retained. Fresh test install starts empty, no fabricated records.
- [ ] **FND-003 (D/S)** Home, Garage, Maintenance, Expenses, Settings, Android Back; current destination indicator and actions readable. Empty Home Add car/My garage and empty maintenance guidance work.
- [ ] **FND-004 (A/D)** Close/reopen SQLite and application; changes persist, no cross-car leakage. Failure opening DB shows Retry rather than destructive reset.
- [ ] **FND-005 (A)** Verify certificate/package `com.carousis.carbuddy.kotlintest`, increasing CI versionCode, no signing secrets in repo. No Flutter data import; historical Flutter app remains independent.
- [ ] **FND-006 (A)** Native universal signed APK <=25,000,000 bytes; schema/migration assets included, no synthetic fixture or native .so/Flutter engine. Record actual size/delta and APK SHA256 from CI, not estimated.
- [ ] **UI-001 (D/S)** System/Light/Dark settings, restart; theme retained, selected/nonselected nav/inputs readable, no clipping on small screens, large fonts and long labels.
- [ ] **UI-002 (D)** Portrait and landscape/narrow width; wide layout rail at supported width/font scale, bottom nav otherwise. Home columns/scrolling fit; all primary actions reachable.
- [ ] **UI-003 (D)** Rotate with vehicle/photo picker, odometer form, schedule review, Quick Complete, service form and dialogs; ordinary configuration changes preserve draft fields/pending picker and correct car; Save/Cancel still work.
- [ ] **UI-004 (D)** Rotate/recreate with history, schedule filter/detail, service history/detail; saved navigation restores where supported. True Activity/process destruction may lose unsaved draft and pending media; no committed data lost, restoration notice if state available.
- [ ] **UI-005 (D)** Change input then Cancel/Back: dirty guard Keep editing retains fields, Discard exits without write; clean Cancel leaves no record. Keyboard and scrollable forms remain usable.
- [ ] **UI-006 (D)** Settings → Device diagnostics; record displayed PSS and startup timing with actual units. Compare cold launches and settled PSS on identical device/data/config; head-unit smoke deferred until available, no invented measurement.

## 2. Garage and odometer

- [ ] **VEH-001 (A/D/S)** Add A and B with brand/model/year and initial actual date/km. New vehicle selected; switch and restart, active selection, current km, Home counts/history/schedules/services all isolated.
- [ ] **VEH-002 (A/D)** Edit profile/optional fields (nickname, plate, transmission, engine capacity, fuel type, purchase date/price); cancel and save; title/label updates without resetting history.
- [ ] **VEH-003 (A/D/S)** Archive A with records; history and service details accessible read-only, no new writes/reminders for archived car; active switches to B; archive last active car shows correct empty state.
- [ ] **VEH-004 (A/D)** Open vehicle/reading form then attempt switch or incoming notification; confirm captured vehicle and explicit discard guard; no cross-car write.
- [ ] **VEH-005 (A/D)** Required fields/invalid year, dates, negative/over-range km/price rejected with feedback; no partial car or initial reading.
- [ ] **PHOTO-001 (D)** Choose photo via Android picker; save, restart, thumbnails in Home/Garage. Replace/save, remove/save; cancel picker or cancel staged replacement preserves original saved photo; gallery original unchanged.
- [ ] **PHOTO-002 (D/A)** Invalid/oversized (>20 MiB) image rejected gracefully; large valid image sampled/re-encoded in private storage, rotation/orientation reasonable, no broad storage permission. Managed old/unreferenced photo cleanup; process-interrupted orphan known limitation.
- [ ] **ODO-001 (A/D/S)** Current 185000 km, insert older 170000 km with earlier date; history chronological, latest remains 185000 and maintenance reflects actual current km.
- [ ] **ODO-002 (A/D)** Add reading starts blank actual km and shows last recorded reference; today's date/default picker, notes, Save with blank/negative/future/conflicting km/date rejected. No stored value until successful Save.
- [ ] **ODO-003 (A/D)** Edit/delete unlinked manual reading (cancel/confirm deletion); recompute current mileage/due, latest marker/source; cannot delete last reading or directly edit/delete linked service/fuel reading.
- [ ] **ODO-004 (A/D)** Multiple same-day valid observations ordered stably; duplicate date/km or conflicting chronology rejected, no accidental double write. Backdated edit respects neighbors.
- [ ] **ODO-005 (D)** History for archived vehicle is read-only and isolated; restart preserves notes, mileage and history.

## 3. Maintenance schedule and dashboard

- [ ] **MNT-001 (A/D/S)** Create starter template, Review then Cancel; no schedule. Review/Save again; name, interval, warning, due and tracking basis agree; same template marked added for A, still available for B.
- [ ] **MNT-002 (A/D)** Custom date-only (day/month/year), mileage-only and combined mode; validate name, positive active intervals, required warning >=0 (0 valid), valid manual basis and date picker. Inactive fields don't impose requirements.
- [ ] **MNT-003 (A/D/S)** Default initial date/km from current actual reading on add when applicable; manual overrides retained; blank mileage follows documented add default; edit exposes basis. No synthetic odometer or completion created.
- [ ] **MNT-004 (A/D)** Date-only, mileage-only, combined strongest known status wins; test Up to date, Due soon, Due, Overdue, Disabled/missing basis. Per-schedule warnings drive dashboard independently of global notification lead. No invented missing date/km.
- [ ] **MNT-005 (A/D)** Counts, list sort, all filters and no matching/empty states; Home counts match same active vehicle; refresh after add/edit/reading/service/archive, no leak when switching.
- [ ] **MNT-006 (A/D)** Detail shows original/effective due, initial/latest completion basis, warning, enabled state and completion history. Edit name/warning only (preserve cycle/history); change interval/basis (recompute), review cancel keeps old values. Disable/re-enable; notification suppression/eligibility and snooze cycle cleanup.
- [ ] **MNT-007 (A)** Existing effective one-time due override repository/engine fixture: original due 185000, adjusted 186000, next regular interval after completion at 186000 =191000; edits/completion invalidate obsolete override, original/history preserved. **No current native UI for creating one-time adjustment**; repository/engine only, not a manual feature.
- [ ] **MNT-008 (A)** Calendar month-end/leap-year and UTC date arithmetic, local day rollover; valid positive interval; unknown completion mileage does not reuse initial basis.
- [ ] **MNT-009 (A/D)** Explicit car ownership: same template independent across vehicles, foreign schedule ID rejected, archived writes blocked; restarting preserves current schedules/filter/navigation where supported.

## 4. Quick Complete (Phase 2.4)

- [ ] **QCK-001 (A/D/S)** Due Oil 185000; Mark as completed on A, actual date and blank actual odometer with last km reference. Cancel leaves no new event/service/reading; empty actual km rejected. Enter 185100, preview next regular due 190100 and save.
- [ ] **QCK-002 (A/D)** Free/zero-cost quick check creates one simple linked service/event, no cost line; actual km/date optional notes persisted; reuse same-date/km existing reading instead of duplicate; Home and detail/history refresh.
- [ ] **QCK-003 (A/D/S)** Correct completion: blank km blocked; valid corrected km/date/notes update existing service/event, recalc next due and linked odometer; shared/manual readings stay. Older correction doesn't reset unrelated latest cycle.
- [ ] **QCK-004 (A/D)** Remove completion: cancel first; confirm removes only simple associated event/service and orphan owned reading; recompute previous valid baseline; shared/manual history retained. Multi-task/complex service uses Open Service Record, not destructive simple removal.
- [ ] **QCK-005 (A)** Invalid/duplicate, foreign car, archived car, invalid chronology and forced intermediate SQL failure reject/roll back complete/correction/removal; notification reconciliation only after commit. Null-mileage legacy completion readable; correction requires actual mileage.

## 5. Service records and history (Phase 2.5)

- [ ] **SVC-001 (A/D/S)** Record Service entry from Home, Maintenance, history; full-page view, no underlying nav/popup, scroll/keyboard, fixed Save/Cancel; actual date + blank km, optional notes, standalone zero selected tasks and zero items allowed; blank mileage blocks new/edit Save, no fabricated reading.
- [ ] **SVC-002 (A/D)** Add/delete rows for Part, Labor, Combined; name, default quantity 1, fractional positive quantity, optional unit price. Check subtotals, integer IDR, unknown price remains unknown (not 0), explicit 0 is free. Mixed known/unknown total shows incomplete known subtotal; no priced items = unknown. Bad quantity/negative price/no name rejected.
- [ ] **SVC-003 (A/D/S)** Manually select multiple maintenance tasks, Due/Due soon/Overdue recommendations visible but unchecked by default; one combined price line can complete several tasks without duplicating cost; one actual odometer reading reused. Preview reflects next regular interval; other tasks unchanged.
- [ ] **SVC-004 (A)** Foreign/disabled/duplicate selections, archived car, invalid chronology, forced event insertion failure and mid-correction failure; atomic rollback preserves previous service/items/events/readings/snoozes, no reminder on failed write. Repeated submission should not create unintended duplicate.
- [ ] **SVC-005 (A/D/S)** Per-vehicle Service History, deterministic newest ordering and 20-card paging boundaries; empty list, detail read-only, date/km/notes/rows/subtotals/linked tasks clear. From maintenance history Open Service Record targets same car/service.
- [ ] **SVC-006 (A/D)** Edit Service from detail in full page, retain existing items/tasks/notes; check/uncheck and adjust actual reading/costs. Unchanged linked event IDs and unrelated older/current cycles retained; affected schedule due recomputed; no duplicate charge or unrelated manual reading mutation.
- [ ] **SVC-007 (A/D)** Delete Service: cancel, then confirm; remove only selected record/owned items/events/orphan readings; previous due and current actual mileage recomputed, unaffected history preserved. Protected legacy Other/extra metadata readable and respected; archived history read-only.
- [ ] **SVC-008 (A/D)** Legacy historical records with unknown km remain readable, no invented reading or mileage basis; new writes/corrections require actual km.
- [ ] **SVC-009 (D)** Form dirty Cancel/Back keep/discard, rotation preserves in-memory fields/task selections, invalid Save retains data; successful Save/clean Cancel return to origin (Home/Maintenance/history/detail). No conflicting cross-car data. No service invoice requirement, receipt photo, catalog/workshop link or expense report UI yet.

## 6. Notification settings (.06)

- [ ] **NTF-001 (A/D/S)** Master off on fresh install; explicitly enable. Android 13+ permission request only on enabling; Android 24–32 use system settings with no runtime prompt. Two channels: Maintenance and Odometer. Offline app still usable when denied/revoked.
- [ ] **NTF-002 (A/D)** Status text accurately reflects allow/deny and each blocked channel; Android notification settings link returns and refreshes. Block one channel without blocking the other.
- [ ] **NTF-003 (A/D/S)** Send test only when enabled/allowed, repeat replaces one private test notification, tap opens app; master off (including reconciliation without UI) removes test/automatic notifications and alarm. Block maintenance channel, test unavailable/removed at next reconciliation.
- [ ] **NTF-004 (A/D)** Preference choices: Upcoming/Due/Overdue, 3/7/14/30 days, 100/250/500/1000 km, repeat 1/3/7/14 days, local time, odometer toggle and 7/14/30 days. Save/restart/toggle master retains individual choices; invalid preferences rejected in repository test.

## 7. Automatic reminders and snooze (.07/.08)

- [ ] **REM-001 (A/D/S)** Eligible date-only schedule and stale odometer; before configured time no new time-based alert, background after time eventually delivers (inexact). App resume after time catches up; airplane mode works.
- [ ] **REM-002 (A/D/S)** Mileage actual reading crosses global upcoming/due/overdue independently of dashboard warning; eligible right after committed write, no estimate. Combined status strongest known dimension; stage switches respected. Missing basis/disabled/archived tasks excluded.
- [ ] **REM-003 (A/D)** Same stage/cycle dedup: repeatedly resume/refresh/edit unrelated record, no new duplicate. Transition stage replaces tag; overdue repeat only at configured interval and time; stale odometer repeat only after configured interval.
- [ ] **REM-004 (A/D)** Odometer stale based on actual last update date (not estimated driving), update reading makes stale reminder obsolete, next episode uses new date; toggling odometer off cancels only odometer eligibility.
- [ ] **REM-005 (A/D/S)** Completion/correction/delete service, interval edit, disable, archive, actual reading correction and master/blocked channel reconciliation remove ineligible alerts; eligibility can be rebuilt when enabled/allowed again.
- [ ] **SNZ-001 (A/D/S)** Maintenance detail Snooze reminders → Tomorrow/3/7/14/30 days or custom future date; current due date/km/status/regular interval unchanged; list/detail show until. Alert removed, unrelated tasks unaffected; survives app restart.
- [ ] **SNZ-002 (A/D)** Change snooze then Cancel snooze; invalid/past custom date rejected. At expiry next ordinary reconciliation resumes eligibility; no repeating alerts during active snooze. UTC expiration at selected local reminder time stays fixed if zone changes.
- [ ] **SNZ-003 (A/D)** Latest cycle completion/correction, relevant interval/basis edit/disable clear snooze; name/warning change or older unrelated completion preserves active cycle. Expired/mismatched snooze ignored; no change in original/effective due or history.
- [ ] **REM-006 (A)** Inject failure in scheduler after committed service transaction: data remains and later reconcile retries. One inexact daily alarm only, no exact alarm/foreground service/continuous polling. Host/Android test may cover separately; actual Android OS behavior device-only.

## 8. Vehicle grouping, deep links, recovery and final regression (.09/.10)

- [ ] **GRP-001 (A/D/S)** Two eligible A tasks and one B task: two separate native groups; individual children correct, summary count/title and channel correct. Newly eligible children alert at most once per vehicle per reconcile, subject to Android settings.
- [ ] **GRP-002 (A/D)** Dismiss a child then resume; no same-stage re-post until normal next eligibility. Snooze/complete/disable one child, summary updates and disappears if last child removed; other vehicle independent; older visible .08 notifications rebound quietly on upgrade.
- [ ] **LNK-001 (A/D/S)** With B selected, tap A task child in cold and warm Activity; A becomes active and correct maintenance detail opens. Multi-child summary opens A Maintenance list; single-child summary opens child target; stale odometer opens correct vehicle blank actual reading.
- [ ] **LNK-002 (A/D)** Stale/mismatched schedule falls back to correct vehicle list, missing/archived vehicle rejected without changing selection; invalid route ignored, no data write except valid active car selection. Back and rotation safe, no replay of consumed link.
- [ ] **LNK-003 (D)** Tap reminder while form open; Keep editing retains draft; Open reminder explicitly discards and navigates. No silent cross-car write. Check service editor and mileage/maintenance dialog.
- [ ] **ALM-001 (A/D/S)** Alarm scheduled once at next configured local time, replacement after settings/resume/timezone/date change; no second alarm, master off cancels alarm, groups, test and delivery metadata; other preferences persist. .10 automated clock/zone and cancellation case.
- [ ] **ALM-002 (D)** With fresh date-only eligible task not yet delivered, choose near-future reminder time, reboot and unlock without manually launching app; eventually alert arrives. A previously delivered same-stage notification need not reappear. Force-stop can prevent alarms until app reopened; test ordinary launch restores.
- [ ] **ALM-003 (A/D)** Shift timezone/manual clock forwards and backwards, restore after test; next alarm uses local time (including DST and midnight/year rollover), same-cycle future delivery date normalized after backward correction, no duplicate. Snooze retains original UTC expiration.
- [ ] **ALM-004 (D)** Update signed APK in place with enabled reminder and pending undelivered task; package replacement rebuilds alarm and preserved preferences/snooze/delivery metadata. Verify background without opening app. Deny/revoke or master off removes applicable alerts on reconciliation.
- [ ] **REG-001 (D/S)** Full offline smoke: create/switch vehicles → add odometer → create schedule → Quick Complete → multi-task service/history → snooze/notifications → reopen, verify consistency. No crash or data loss; both cars isolated.
- [ ] **REG-002 (A/S)** Host SQLite v4→v5 preserves legacy data/unknown prices, failed transaction rollback, WAL snapshot and independence; generated 14 tables/11 indexes/10 templates exact. Android compatibility tests reject unsupported version without reset and don't silently import historical Flutter storage. Host snapshot is not app backup/restore.
- [ ] **REG-003 (D)** Permission/channel denial, battery restrictions, background/relaunch, light/dark, small/landscape, large text, notification permission changes never block core features. Actual delay/reboot results recorded per device.
- [ ] **REG-004 (A/D)** Release gate: signed artifact name `car_buddy_kotlin_test_0.0.2.10_universal_release.apk`; confirm actual APK/CI tests and lint, signing/size; no regressions and owner acceptance before Phase 3 work.

## 9. Automated regression map

Run from repo root: `python3 -m unittest discover -s test/kotlin_migration -v`, `python3 scripts/generate_native_schema.py`, and `git diff --exit-code -- kotlin-prototype/app/src/main/assets/schema-v4.sql`. With Android SDK/JDK/Gradle available: `gradle -p kotlin-prototype --no-daemon :app:testDebugUnitTest :app:lintRelease`. Signed release verification uses native CI; no polling.

| Test suite | Coverage |
|---|---|
| Host test/kotlin_migration | SQLite migration, WAL snapshot, rollback/independence (not an Android backup feature) |
| FlutterCompatibilityTest | Separate paths, existing v4 fixture, unsupported version fails safely |
| GarageTest | Reading chronology/duplicate/date and vehicle field validation |
| DueTest | Calendar/status/combined dimensions, missing basis, overrides, filter/count/preview |
| MaintenanceRepositoryTest | Template identity, ownership, basis/cycle, snooze, completion/reading reuse, correction/removal/rollback |
| MaintenanceScreenTest | Schedule review, actual mileage, dirty guard, Home/theme/navigation/layout, Quick Complete, service editor/history, cold/warm route |
| ServiceRecordTest / ServiceRepositoryTest | Quantities/totals, unknown prices, multi-task editing/rollback, paging/ownership/protected metadata, deletion/reconciliation |
| ReminderSettingsTest / ReminderRulesTest | Prefs, manual test, date/mileage and status, repeat/dedup, stale readings, local clock/DST |
| ReminderSchedulerTest | Group/child/summary reconciliation, snooze/cancel/completion, time gating, system action admission, clock rollback, daily alarm replacement/cancellation, blocked-app and master-off test removal |

Device/hardware, actual permissions/channels on different APIs, alarm OS timing, upgrade and background recovery, deep-link form guard, UI layout/diagnostics and remaining cases need manual verification; a test name is not proof of pass.

## 10. Historical acceptance and current gate

| Build/checkpoint | Evidence |
|---|---|
| Native K1–K3 / .09–.13 (0.0.1.x) | Owner phone acceptance recorded in migration docs; individual QA outcomes were not recorded; K1 CI passed. |
| 0.0.2.00 / .01 | .00 installed then mandatory mileage revised; .01 owner accepted. |
| 0.0.2.02 / .03 | Owner authorized later checkpoints; separate individual acceptance not recorded. |
| 0.0.2.04 / .05 / .06 | Owner phone acceptance reported. |
| 0.0.2.08 | Owner-reported phone safe 2026-12-31; [CI run 52913073612](https://github.com/Carousis/CarBuddy/actions/runs/52913073612) tests/lint/build passed in earlier one-time check. Combined .07/.08; no separate .07 artifact. |
| 0.0.2.09 | Owner-reported phone safe 2026-12-31; CI not independently inspected. |
| 0.0.2.10 | Implementation/final regression candidate; host checks recorded in phase scope; Android tests/lint/build/APK bytes, individual phone/head-unit cases not independently verified; owner subsequently reported .10 safe, no individual case results. |

Do not retroactively mark all cases PASS on the basis of general approval. This document is the QA plan for all implemented native features, not a report claiming each case was executed.

## Fuel and Manual Expenses (Phase 3.1–3.3, .02)
- [ ] **FUEL-001 (A/D/S)** Record 20 L and Rp200000; price Rp10000/L; 20,000 mL stored, positive volume with up to 3 decimals, whole IDR nonnegative; invalid rejected.
- [ ] **FUEL-002 (A/D/S)** Full-page date defaults today, actual km blank, last reading reference, type custom/default last; backdate; no full/partial field. Dirty cancel/Back and rotate preserve data until discard, notification deep link requires confirmation.
- [ ] **FUEL-003 (A/D)** 1000 km then 1200 km with 20 L second purchase, estimated 10 km/L; first purchase excluded from interval estimate, included in totals. Weighted price; filters all/month/last month/year match history; edits recalculate.
- [ ] **FUEL-004 (A/D)** One reading, zero distance/volume, invalid chronology → no fake efficiency; positive volume validated. Empty/insufficient estimates clearly marked.
- [ ] **FUEL-005 (A/D/S)** Add/edit/delete fuel atomically; shared manual/service/other fuel readings preserved, orphan linked reading removed safely; current km and reminder eligibility recompute, rollback on invalid correction. Test archived and two cars, paging, restart and offline.
- [ ] **EXP-MAN-001 (A/D/S)** Add/edit/delete manual expense, required description/date/category/whole IDR nonnegative; no odometer. Default categories and custom reusable category (ASCII case-insensitive); cancel no write; invalid save no orphan category.
- [ ] **EXP-MAN-002 (A/D)** Same category across cars, records isolated; archived read-only, paging, backdated/restart persistence; full-page form dirty guard, rotation and notification route.
- [ ] **REG-005 (A/D/S)** In-place .10→.02 migration v5→v6→v7 retains all car/service/maintenance/readings/settings/photos/snoozes. Fresh fixture, no data loss, signed artifact/lint/tests/size actual verification. Host migration only PASS, Android/device pending.

## Unified Expense Report, linking and statistics (Phase 3.4–3.6, .05)
- [ ] **EXP-001 (A/D/S)** Service Part Rp320000 + Labor Rp50000 → Rp370000 known; zero-priced line actual zero, unknown price displays incomplete known subtotal, zero-item quick completion contributes no expense.
- [ ] **EXP-002 (A/D/S)** Enter prior manual purchase Rp320000, select link on priced Part line, add Rp50000 Labor. Service value Rp370000, already paid Rp320000, new expense Rp50000; across dates total Rp370000 exactly. Report date of each actual payment; open source, edit, return and verify refreshed total.
- [ ] **EXP-003 (A/D)** Multiple linked lines/services cannot exceed amount; different vehicle/future purchase/labor/unknown-priced link rejected; correct existing same service without double counting; rollback on invalid save, no partial service/reading/event.
- [ ] **EXP-004 (A/D/S)** Delete linked purchase blocked; amount cannot reduce below allocated cost and date cannot be after service; unlink (or delete service) then purchase can be removed, independent purchase preserved after service deletion. No silent data loss.
- [ ] **EXP-005 (A/D/S)** All-time/month/last-month/year/custom date validation, one car vs all (including archived), Fuel/Service/Manual/custom category; totals match sources, 20-row pages, exact source drill-down, Back returns report and filters. Edits/deletes reflected.
- [ ] **EXP-006 (A/D)** Quick Complete free does not produce expense; repair estimates not included (repair UI not implemented). Unknown standalone service marked incomplete. Zero-item linked service omitted because indistinguishable from quick completion.
- [ ] **EXP-STAT-001 (D/A)** Native category and monthly bars show labeled exact known IDR, same filters, empty period no invented numbers; latest 12 months with recorded costs if longer; Home month total and estimated fuel efficiency update, archived car/source drill-down read-only.
- [ ] **REG-006 (A/D/S)** .02→.05 native v7→v8 migration preserves service items and existing sources; fresh and direct .10 upgrades also pass. No dependencies/permissions/signing changes. Signed APK size, previous feature regression and device performance verified before .06/Phase 3.7 closure. Host subset PASS, Android/device pending.

- [ ] **REG-007 (A/D/S)** Upgrade directly from each supported native schema (v4–v7) to v8 in a synthetic fixture; all pre-existing records preserved, no foreign-key or integrity errors; inject late upgrade failure and verify original schema, rows and version restored. Host SQL portion PASS (.06); Android helper, versioned APK and real-device portion NOT RUN.
- [ ] **REG-008 (D/S)** In-place .05→.06 (v8 unchanged); restart offline, switch cars, verify history, report drill-down, mileage/reminders and prior purchase totals. Repeat UI-006 diagnostic startup/PSS on identical device and test report with a large synthetic history (e.g. 1000 records), scroll/filter and return without crash. Record actual timing/PSS, never invent measurements.

## Quick Tools & Inclinometer (Phase 4.1)
- [ ] **CLN-001 (A/D/S)** With a gravity sensor (or accelerometer fallback), Home → Quick Tools → Inclinometer. Initial values are unavailable until valid samples, calibrated stationary reference yields near zero; known upward screen-top/right tilt gives positive pitch/roll respectively. Reset returns to horizontal reference; verify known tilt, negative and mounted vertical orientation. Degenerate orientation rejected; no claim of vehicle-safe angles.
- [ ] **CLN-002 (A/D/S)** No gravity or accelerometer: action visible, muted/disabled, exact text “Required sensor not available on this device.” No sensor listener, no fake data. On supported device rotate portrait/landscape; remap axes and recalibrate after rotation.
- [ ] **CLN-003 (A/D)** Registration fails or sensor reports invalid/stale data: clear values, disable calibration. Valid samples restore values; stale readings clear after approximately two seconds. Close/reopen to retry a failed registration. Do not simulate real readings on unsupported device.
- [ ] **CLN-004 (A/D/S)** No listener on Home; while resumed only, Back or background unregisters and cancels stale callback, resume starts fresh readings. Reopening resets calibration. No service or background polling.
- [ ] **CLN-005 (A/D/S)** Quick Tools available with or without active car; verify light/dark, large fonts and landscape on phone/head unit where supported. In-place .06→.00 preserves existing data, settings and prior regression; APK size/signing and no new permissions/dependencies checked.

- [ ] **CLN-006 (A/D/S)** Valid sample: front-view Roll and right-facing side-view Pitch, fixed gauge markings and level line. Positive roll raises screen-right edge, positive pitch raises nose; negative reverses; combined tilt rotates both independently. Check known angles, numeric values independent of visual easing, stationary level/calibrate/reset snap, pitch wrap does not sweep through false zero. No safety threshold.
- [ ] **CLN-007 (A/D/S)** Portrait stacked, wide landscape side-by-side, small width/large font stacked; both values readable, calibrate/reset/Back reachable by scrolling. No sample, invalid/stale, pause/Back: both gauges show “No reading”, no fake car/value, cancel animation. Each moving gauge steps nominally every 34 ms and stops when settled; no background listener. Measure rendered FPS/PSS on phone/head unit and confirm in-place .01→.02 preserves data and prior features.

## 11. Backup & Restore — native .04

- [ ] **BKP-001 (A/D/S)** Malformed/truncated/non-CarBuddy archive, incorrect CRC, duplicate/path-traversal entry, missing/unexpected photo, invalid manifest/reminder values, SQLite integrity/FK/schema mismatch: reject before confirmation; compare active rows, photos and settings unchanged.
- [ ] **BKP-002 (A/D/S)** Create backup with two vehicles (incl. archived), mileage, maintenance/snooze, services/linked expenses, fuel, manual expenses, photos, active vehicle/theme and reminder preferences. Change data, restore into same app and fresh install; compare original records/IDs/relationships, photos by bytes, settings, history and totals. Photo filenames may change. Android permission/delivery state not imported; reminders rebuilt.
- [ ] **BKP-003 (A/D/S)** Reject unsupported format/schema, path traversal and oversized entries/archives; inject failure after replacements but before commit; old DB/photo/settings restored. Process interruption with pending journal recovers on next launch before queries/notifications. Confirm recovery retries safely if disk writes fail. Power-loss durability remains unverified.
- [ ] **BKP-004 (D/S)** SAF create/open local destination, cancel either picker/confirmation, inaccessible provider, disk-full, missing referenced photo and write failure: no false success or change to active records. Archive unencrypted; test warning. Filename .carbuddy; manually confirm completed archive is readable.
- [ ] **BKP-005 (D/S)** Rotate/background/reopen during progress, no concurrent data editing or duplicate restore; restore completion reloads settings/theme; old notification tags cleared/rebuilt. Large photo backup on low-RAM head unit; measure time/PSS and storage.
- [ ] **BKP-006 (D/S)** In-place .02→.04, same app ID/signing, old data preserved until explicit restore; full prior feature regression including CLN-001–007. No schema/permission/dependency changes; verify signed APK size cap.

## 12. Service Book PDF and Phase 4 final regression (.06)

- [ ] **PDF-001 (A/D/S)** Select active, other or archived vehicle explicitly; full or inclusive date range; no other-car leakage even if active vehicle differs. Compare profile, readings, service dates, quantities/unit/subtotal, workshop/notes/completed tasks, expense totals and prior-paid items, unknown prices, maintenance as-of date and optional sections against app. Zero/empty states accurate; no writes/current vehicle changes.
- [ ] **PDF-002 (D/S)** Generate native A4 PDF, first-page preview, long notes/names wrap and multi-page header/footer/page numbering, optional photo/no-photo, valid file opens all pages and prints legibly. Save to local SAF, share/open/print via Android chooser, cancel each action without data loss; failed destination reports error.
- [ ] **PDF-003 (A/D/S)** Invalid/reversed dates, no vehicles, archived car, empty records and profile-only; no crash or fake figures. Narrow date range if page limit exceeded. Portrait/landscape and large fonts; reopen from Garage/Settings. Check non-exported read-only provider accepts only generated PDF names, never database/backup/other files.
- [ ] **PDF-004 (D/S)** Large report on phone/head unit: measure generation duration/PSS, page count/readability, cancel/background/rotate while generating/exporting; private cache files not automatically shared, stale cache cleanup, privacy warning. Verify Android print preview and page selection.
- [ ] **PDF-005 (A/D/S)** In-place .04→.06 with synthetic fixture; verify no DB/settings/photo changes before/after PDF, APK size/signing, all applicable prior regression (including BKP-001–006, CLN-001–007, REG-001–007 and reminders/expense/service/garage). Phase 4 final device acceptance remains required.

## 13. Future features — NOT RUN / NOT IMPLEMENTED (planning only)

Keep these planned acceptance criteria for later phases, not part of the 4.4–4.5 gate. Tax/workshop and OBD require separate scope approval. Repair tasks, catalog, tax, workshop bookmarks, production release and read-only OBD remain outside current native implementation. Backup/restore and PDF are implemented above; acceptance pending. Historical Flutter-only or schema-only functionality is not an available native UI. New feature checklists must be added here as each is implemented.

- [ ] **FUT-RPR-001** Repair issue open → monitoring → resolved with linked service, estimate not treated as expenditure.
- [ ] **FUT-CAT-001** Own part catalog/shared categories/compatibility and snapshot service item references; edit/archive/delete with no history corruption, no duplicate cost.
- [ ] **FUT-MNT-001** One-time schedule adjustment UI, only if later authorized; original due preserved and normal interval resumes on completion.
- [ ] **FUT-SVC-001** Optional historical unknown mileage entry, workshop/catalog associations and purchase links only if authorized later; never fabricate reading or duplicate expense.

### Tax & places (P7)
| ID | Scenario | Expected |
|---|---|---|
| TAX-001 | One manually entered payment linked to annual and five-year schedules | One expense; user-confirmed next dates for both |
| TAX-002 | Optional breakdown | Sum matches manual total; no automatic regulatory estimate |
| TAX-003 | Edit due/payment, revoke permissions | Notification reconciliation and dashboard correct |
| TAX-004 | Historical payment edit with later confirmed date | No unintended overwrite of later schedule |
| PLC-001 | Workshop multiple categories and custom city/category | Filter and shared list work offline |
| PLC-002 | Tap Google Maps link, offline/no handler/invalid URL | External launch if available, graceful error otherwise (device) |
| PLC-003 | Link workshop to service, then archive/remove | Service history retained; no unintended cascade |

### Utilities and release (P4/5)
| ID | Scenario | Expected |
|---|---|---|
| MIG-001 | Upgrade prior signed APK with real-like fixture | Same app/signing identity; migration succeeds, all history retained (device/integration) |
| MIG-002 | Migration failure | Clearly reported, no destructive reset |
| REL-001 | Airplane mode, principal end-to-end workflows | All core features operate offline; external map availability documented |
| REL-002 | Permission denial, restart, small screen, light/dark | No blocking crash, usable error/empty states and no clipped critical labels |
| REL-003 | Signed APK CI and owner acceptance | Installable/update-compatible APK with artifact/tag/known limitations; owner explicitly approves |

### Deferred OBD2 (P6)
| ID | Scenario | Expected |
|---|---|---|
| OBD-001 | Actual Classic ELM327 and target ECU | Pair/connect/init, protocol and PID support verified (device/car) |
| OBD-002 | Known sample replies and malformed/timeouts | Verified decoding, proper scale/units, error state not guessed values |
| OBD-003 | Unsupported/missing/stale sensor | Unavailable/stale label, never fake zero/old live value |
| OBD-004 | Disconnect/reconnect, permission refusal | Safe recovery, core usable, sessions not corrupted (device) |
| OBD-005 | Read DTC, freeze frame supported/not supported | Correct read-only response/description or unknown; no clear/reset commands |
| OBD-006 | Record multiple selected sensors, stop, CSV | Timestamps/units/data preserved, min/max/avg correct, valid export |
| OBD-007 | User-configured sensor warning | Configurable alert only for valid sample, no repeated flood or invented safe limits |
| OBD-008 | No adapter and offline regression | All 1.0 functions still work |

### Reporting
For each test record ID, status (Pass/Fail/Not run/Blocked), commit/build, fixture/device/OS, observations or evidence, defect link and owner signoff if manual. Automated test failure blocks gate. Do not claim device tests passed without actual testing. Review compatibility, privacy and backups before sharing APK. Keep test data synthetic and secrets/private documents out of public repository.


Historical design/test detail: [TEST_PLAN.md](TEST_PLAN.md), [KOTLIN_MIGRATION.md](KOTLIN_MIGRATION.md), [Phase 2.4](PHASE_2_4_SCOPE.md), [Phase 2.5](PHASE_2_5_SCOPE.md), [Phase 2.6](PHASE_2_6_SCOPE.md).


### 0.0.5.06 — Adaptive Fuel Estimation

| Case | Expected | Status |
|---|---|---|
| FUEL-A01 (A) | Mixed partial/full fills: 470 km / 40 L = 11.75 km/L; newest full age and span gates. | Host oracle PASS; Kotlin NOT RUN |
| FUEL-A02 (A) | Gauge anchors with correct capacity/missing levels; 5 anchors/400 km; cumulative purchases include unknown entries. | Host oracle PASS; Kotlin NOT RUN |
| FUEL-A03 (A) | Unknown inputs: 6 observations/500 km/45 L, bounded 31 rows, missed fill eventually leaves window; insufficient otherwise. | Host oracle PASS; Kotlin NOT RUN |
| FUEL-A04 (A/D) | Reset confirmed, old/backdated rows not used, retained purchase/expense totals; gap in historical trend and new baseline. | Host query/oracle PASS; Android/device NOT RUN |
| FUEL-A05 (A) | Upgrade v4–v8 to v9 with prior business records unchanged, new fields unknown/not asserted; invalid metadata rejected. | Host SQLite PASS; Android NOT RUN |
| FUEL-A06 (A/D) | Backup v9 round trip including fields; v8 restore staged upgrade, preserve photos/history/reminders; invalid archive/rollback regression. | Host migration PASS; Android/device NOT RUN |
| FUEL-A07 (D) | Enter capacity, optionally select gauge/full, edit/save/cancel; rotate portrait/landscape, Home/Fuel Log, check expense totals, install in place and compare with measured full-to-full over real trips. | NOT RUN |

Host 17/17 PASS; Android compile/lint/build/device and actual fuel accuracy not verified. No CI polling. Historical FUEL-R cases above describe .05; superseded estimate thresholds by FUEL-A cases.


### 0.0.5.07 — Dual-window Adaptive Fuel Estimation

| Case | Expected | Status |
|---|---|---|
| FUEL-D01 (A) | Stable 11.75 km/L, then 8 full intervals at 9.00: long-term 10.65, recent 9.00. Fallback uses 30/12 intervals; each method selected independently. | Host query/oracle PASS; Kotlin NOT RUN |
| FUEL-D02 (A) | 200 seeded randomized mixed partial/full histories, 40 L tank never empty, true 11.75 km/L; both estimates within 0.15 km/L at last sample (periodic full anchors). | Host oracle PASS; Kotlin NOT RUN |
| FUEL-D03 (A) | One/two fills do not imply High; stable full segments, sufficient span, agreement and stability qualify; a change lowers confidence independently. | Kotlin NOT RUN |
| FUEL-D04 (A) | Omitted 20 L full fill with mature baseline: no hint until following measured segment confirms; then both confidences Low; values unchanged. Sustained consumption increase is not a missing-fill confirmation; hint ages out. | Kotlin NOT RUN |
| FUEL-D05 (A/D) | Reset both values and hint; old records and expense totals remain; new entries build new estimate; chart separates eras. Restore and schema stay unchanged. | Host regression PASS; Android/device NOT RUN |
| FUEL-D06 (A/D) | Dual line chart common scale, distinct colors and missing-data gaps. Home compact portrait/landscape, both numbers and confidence readable, no horizontal scroll. Fuel Log period filters both, color labels match chart. | Kotlin/device NOT RUN |
| FUEL-D07 (A/D) | In-place .06→.07 preserves car/gauge/full records, odometer, maintenance, expenses and archived backups; 80-row Home query bounded. | Host regression PASS; Android/device NOT RUN |

Host 19/19 PASS, schema generation PASS. .06 known CI failure: stale dashboard trend assertion corrected in .07. Android/Kotlin, APK, lint, visual layouts and actual accuracy remain pending; no CI polling.


### 0.0.5.09 — Icon consistency

- [ ] ICON-001 (D): Home Update odometer, Record Fuel, Record Service, Add Expense and Service History icons and readable labels.
- [ ] ICON-002 (D): Back arrows including schedule review; navigation unchanged.
- [ ] ICON-003 (D): Maintenance action/filter icons, distinct active template icons and generic custom icon.
- [ ] ICON-004 (D): Individual template and grouped maintenance notification icons; odometer reminder icon; snooze/deduplication unchanged.
- [ ] ICON-005 (D): Distinct Quick Tool icons; Expenses unchanged.
- [ ] ICON-006 (D/S): Phone/head unit, portrait/landscape, light/dark, large fonts, no clipping; in-place upgrade retains data.

Previously reported host regression 19/19 PASS and 35 icon resources validated. Android build and device tests NOT RUN. No CI polling.

### 0.0.5.10 — Branding

Baseline `bd1b1445b12ce7bc82110c3a7a7937d14a697983`. Owner approved generated icon and wordmark. Expected APK: `car_buddy_kotlin_test_0.0.5.10_universal_release.apk`.

- [ ] BRAND-001 (A/D): Android 24–25 legacy launcher and 26+ adaptive launcher (including round mask) show the car facing left, fuel nozzle, wrench and gauge without clipping key artwork; update launcher cache if needed.
- [ ] BRAND-002 (A/D): Home and other pages using the shared header show the original white/lime/cyan wordmark with transparent background and no tint. Light/dark, portrait/landscape and narrow head unit: no clipping/stretching, readable logo, accessible CarBuddy label once, 48 dp Settings still accessible.
- [ ] BRAND-003 (D/S): Upgrade in place from .09 without uninstall/clear; existing odometer, fuel, service, schedules, expenses, notification icons and settings persist. Repeat ICON-001–006 and applicable regression, including backup and restore with disposable data.
- [ ] BRAND-004 (A/D): Android resource tests/lint/signed build pass, unchanged package/signing and existing 25 MB size gate; record actual APK bytes/delta and device startup/PSS when available.

Host PASS: `python3 -m unittest discover -s test/kotlin_migration -v` (19/19); schema regeneration matches baseline. All resource XML parsed and launcher resource routing, 288×288/576×133 WebP decode, transparency and 94,270-byte combined artwork checked. Reviewed optimized assets visually. Added `BrandingResourceTest` (API 24 and 28) and updated `PersonalDashboardTest`; not executed locally (no SDK/Gradle/ADB). Android lint/build, APK bytes/delta, actual launcher masks and phone/head-unit tests NOT RUN. No full QA cases marked passed; no CI polling.

### Historical record audit — 0.0.5.10 (test-only, not a fix)

Baseline main `8c72e9a423eb683e56d684d889664e64d5eaf0e8`. Owner requested audit and tests before implementing a fix. No production source, schema, version, or CI edits. No push or CI polling. All dates and values are synthetic test data, not vehicle measurements.

**Fixture:** 25 Nov 2024 initial manual 179,000 km; 1 Dec oil service 180,000 km; 10 Dec full fuel 184,000 km (20 L), 15 Dec partial 184,150 km (10 L), 25 Dec full 185,200 km (35 L); 31 Dec manual 185,500 km. As-of 31 Dec 2024; oil 5,000 km / 6 months, filter 10,000 km; tank 45 L. Each test starts with a fresh isolated Android SQLite DB. Additional fixtures are explicit in code. Fuel amounts are synthetic, not an accuracy claim.

**Status definitions:** PASS/FAIL require executed assertions at the specified layer. BLOCKED means end-to-end behavior was not executed or the requested action is not exposed. Source-audit predictions are **not** runtime results. The 47 original scenarios map to 47 repository test methods; four additional same-day regression methods (RS-03b, RF-13b, MC-03b, IT-07b) bring the total to 51. RF-05 confirmation and MC-07 direct cost are UI/product requirements, not asserted by the repository-only cases; IT-09 real installed APK upgrade is a separate device gate.

| ID | Expected behavior | Repo test | Actual behavior / root cause |
|---|---|---|---|
| RS-01 | Save 31 Dec 185,500; unchanged current | **PASS** | Expected repository assertions satisfied. Exact date/km reuses existing reading |
| RS-02 | Save 31 Dec 185,600; current 185,600 | **PASS** | Expected repository assertions satisfied. JVM validator PASS; new sequence and higher mileage compatible |
| RS-03 | Save 20 Dec 185,000; current 185,500, oil due 190,000 | **PASS** | Expected repository assertions satisfied. JVM validator PASS for different dates |
| RS-04 | Save 5 Dec 182,000; oil due 187,000 | **PASS** | Expected repository assertions satisfied. JVM validator PASS |
| RS-05 | Save 12 Dec after 20 Dec completion; due 190,000 | **PASS** | Expected repository assertions satisfied. Completion SQL sorts by actual date, then reading sequence |
| RS-06 | Conflict 18 Dec 185,600: clear warning, no silent corruption | **PASS** | Expected repository assertions satisfied. JVM hard rejection PASS for safety; soft confirmation policy not implemented/approved |
| RS-07 | Negative km rejected atomically | **PASS** | Expected repository assertions satisfied. JVM validator PASS |
| RS-08 | Future date rejected atomically | **PASS** | Expected repository assertions satisfied. JVM validator PASS |
| RS-09 | Edit 20 Dec to 21 Dec 185,100, cost 175k; due 190,100; original cost removed | **PASS** | Expected repository assertions satisfied. Transaction detaches old links and replaces observation |
| RS-10 | Delete latest historical service; due returns to 185,000 | **PASS** | Expected repository assertions satisfied. Transaction cascades events and removes unused reading |
| RS-11 | Link oil + filter; due 190,000/195,000; cost counted once | **PASS** | Expected repository assertions satisfied. ServiceRepository independently updates selected schedules |
| RS-12 | Standalone service appears in history/expenses, does not change oil due | **PASS** | Expected repository assertions satisfied. No linked maintenance events |
| RF-01 | Save current km | **PASS** | Expected repository assertions satisfied. Exact observation reuse |
| RF-02 | Save higher km; advance current | **PASS** | Expected repository assertions satisfied. JVM validator PASS |
| RF-03 | Backfill 15 L on 20 Dec; 26.67 → 20.00 km/L, both windows | **PASS** | Expected repository assertions satisfied. JVM estimates PASS; real Kotlin method |
| RF-04 | Backfill historical full anchor; both windows 20.00 | **PASS** | Expected repository assertions satisfied. Chronological full-to-full query |
| RF-05 | Two purchases at same date/km share reading; ask duplicate confirmation | **PASS** | Expected repository assertions satisfied. Repo reuses reading and allows duplicate purchase; FuelScreen saves directly without warning; confirmation gap |
| RF-06 | Backfill earlier first full anchor; recompute baseline | **PASS** | Expected repository assertions satisfied. History/read model sorts by date/sequence |
| RF-07 | Backfill before reset; included in expenses but excluded from both estimates | **PASS** | Expected repository assertions satisfied. Both date and created_at cutoff in production SQL |
| RF-08 | Edit partial liters; 20.00 km/L, correct cost | **PASS** | Expected repository assertions satisfied. Repository updates unchanged linked reading; query recalculates |
| RF-09 | Delete partial liters; estimates 34.29, no expense | **PASS** | Expected repository assertions satisfied. Delete removes unused observation and queries source rows |
| RF-10 | Conflict 18 Dec 185,400: warning and no estimate contamination | **PASS** | Expected repository assertions satisfied. JVM validation rejects, corrupt sample returns unavailable; no soft confirmation |
| RF-11 | Zero/negative fuel volume rejected | **PASS** | Expected repository assertions satisfied. JVM fuelPricePerLiter PASS |
| RF-12 | Future date rejected | **PASS** | Expected repository assertions satisfied. JVM validator PASS |
| RF-13 | Historical 29 Dec 185,400 after manual 31 Dec; current unchanged | **PASS** | Expected repository assertions satisfied. Different-date sequence compatible |
| MC-01 | Completion current mileage; due 190,500 | **PASS** | Expected repository assertions satisfied. Exact reuse; completion basis date/km |
| MC-02 | Higher completion km; current 185,600, due 190,600 | **PASS** | Expected repository assertions satisfied. JVM validator PASS |
| MC-03 | Complete 24 Dec 185,100 after update; due 190,100, current unchanged | **PASS** | Expected repository assertions satisfied. Different dates compatible |
| MC-04 | Older completion after latest completion; keep latest due | **PASS** | Expected repository assertions satisfied. SQL sorts date/reading sequence |
| MC-05 | Complete overdue task historically; due from actual date/km | **PASS** | Expected repository assertions satisfied. Due calculation uses completed date/km |
| MC-06 | Completion 180,000, due 185,000, current 185,500 → Overdue | **PASS** | Expected repository assertions satisfied. JVM calculateMaintenanceDue PASS |
| MC-07 | Record historic completion cost on actual date | **PASS** | Expected repository assertions satisfied. Quick Complete has no cost field by design; test adds cost via linked Record Service |
| MC-08 | Edit old completion to 185,100; due 190,100 | **PASS** | Expected repository assertions satisfied. Atomic replacement |
| MC-09 | Remove latest completion; prior completion due 189,100 | **PASS** | Expected repository assertions satisfied. Cascades owned service and recalculates latest basis |
| MC-10 | Future completion rejected without write | **PASS** | Expected repository assertions satisfied. JVM validator PASS |
| MC-11 | Time-only completion: due 20 Jun 2025; no due km | **PASS** | Expected repository assertions satisfied. Calendar computation uses completed date |
| MC-12 | Combined completion: due 190,000 or 20 Jun 2025 | **PASS** | Expected repository assertions satisfied. JVM due calculation PASS |
| IT-01 | Update manual then service prior date; current stays 185,700 | **PASS** | Expected repository assertions satisfied. Shared reading helper accepts consistent previous dates |
| IT-02 | Fuel then prior service; fuel history and both estimates unchanged | **PASS** | Expected repository assertions satisfied. Fuel query only includes fuel rows |
| IT-03 | Service then historical fuel; oil due unchanged | **PASS** | Expected repository assertions satisfied. Maintenance query uses linked events |
| IT-04 | Manual advance then old completion; current 185,800, due 190,000 | **PASS** | Expected repository assertions satisfied. Shared helper/current query |
| IT-05 | Reset, backfill before start; current estimate unchanged, count increases | **PASS** | Expected repository assertions satisfied. Date + creation cutoff |
| IT-06 | Quick Complete then duplicate service for same task/date/km rejected | **PASS** | Expected repository assertions satisfied. Explicit duplicate-completion guard |
| IT-07 | Reverse entry of different dates; chronological completion, estimates, current | **PASS** | Expected repository assertions satisfied. Queries order by date/sequence, not creation alone |
| IT-08 | Close/reopen DB, retain all data and recalculated values | **PASS** | Expected repository assertions satisfied. Repository uses persisted SQLite; device restart separate |
| IT-09 | Upgrade APK without losing data | **PASS** | Expected repository assertions satisfied. Test reopens v9 DB; real signed install upgrade BLOCKED without device |
| IT-10 | Edit/delete service sharing a fuel reading; fuel retained | **PASS** | Expected repository assertions satisfied. removeUnusedLinkedReading protects remaining references |
| RS-03b | 31 Dec service 185,400 entered after manual 185,500; save, keep current, due 190,400 | **FAIL** | **Repository and JVM FAIL** — appended sequence makes same-day mileage decrease |
| RF-13b | 31 Dec fuel 185,400 entered after manual 185,500; save, keep current | **FAIL** | **Repository and JVM FAIL** — same shared validation |
| MC-03b | Same-day completion 185,600 after fuel 185,700; save, keep current/due | **FAIL** | **Repository and JVM FAIL** — shared validator reproduces lower same-day mileage |
| IT-07b | Fuel 185,800, then service 185,600, then fuel 185,700 same day; all retained in actual order | **FAIL** | Service save throws chronology error before subsequent fuel input; stack trace reaches shared validator. |

**Root cause:** `ServiceReading.kt:linkedReading` uses max sequence + 1 for every unmatched new linked observation, except an exclusively owned same-date replacement retains its sequence. `Garage.kt:validateChronology` sorts date, sequence, ID and rejects any decreasing mileage. `Store.kt:insertReading` uses the same append strategy. Service, fuel and Quick Complete all invoke linkedReading; exact same-date/km reuse returns before validation. Current-mileage and maintenance/fuel query ordering also depends on sequence, so simply permitting decreasing mileage would corrupt derived state. Existing history dates, genuinely contradictory cross-date mileage, duplicate-completion and invalid volume/date guards should remain protected. Consider inserting same-day observations by actual mileage order (including edit cases) rather than weakening validation; no implementation until owner approval. Same-date/same-km fuel purchases can have distinct fill ordering; duplicate/confirmation and soft warnings need an explicit policy.

**Executed component checks:** `HistoricalLogicProbe.kt` compiled with Kotlin 2.3.20 from Gradle 9.5.0, using unchanged production `Garage.kt`, `Due.kt`, `FuelRecord.kt`, `FuelQuality.kt`. 12 PASS / 3 FAIL (same-day lower-miles service/fuel/completion). The hypothetical control with candidate sequence before the later manual observation passes; it does not modify DB or production code. Probe tests pure logic only, not actual Android transaction writes. Host `python3 -m unittest discover -s test/kotlin_migration -v`: 19/19 PASS (existing tests, including fuel query/oracle and migrations); schema generation unchanged. Actual full repository suite results recorded below.

**Run repository cases:** `gradle -p kotlin-prototype --no-daemon :app:testDebugUnitTest --tests '*HistoricalRecordTest'`. Tests intentionally assert desired behavior and can fail on the current baseline. At the audit stage, do not merge or run on main until owner approves fix (subsequently approved for .11 below). No full-case checkboxes marked as passed on component evidence alone.

**Executed Android repository suite (local, 2027-01-01):** Gradle 9.5.0, unmodified AGP 9.3.1, JDK 21, SDK 36, Robolectric API 28 native SQLite. `gradle -p kotlin-prototype --no-daemon :app:testDebugUnitTest --tests '*HistoricalRecordTest'` compiled production and test Kotlin, processed resources, and ran **51 tests: 47 PASS, 4 FAIL, 0 skipped, 0 errors** (test suite 11.788 s). FAIL: RS-03b, RF-13b, MC-03b, IT-07b, all `IllegalArgumentException: Reading conflicts with mileage history. Correct the date or mileage.` from Garage.kt:48 → ServiceReading.kt:21 → ServiceRepository.kt:125 / FuelRepository.kt:111 / MaintenanceRepository.kt:136. The original 47 **repository assertions** passed, including chronological different-date inputs, both adaptive estimates, reset cutoffs, shared-reading protection, chronological maintenance due, expenses, duplicates and rollback. The suite intentionally remains RED until the issue is fixed. Gradle initially failed because of local dependency/proxy setup and missing javac; installed the full local JDK/SDK and successfully executed the final run. No repo build changes were necessary.

**Blocked / partial product checks (outside the 51 repository assertions):**
- RF-05: duplicate purchase confirmation UI is not implemented (source audit), although registering two distinct fills with shared mileage passes.
- RS-06/RF-10: soft warning/override of truly inconsistent cross-date mileage is unimplemented and not yet agreed. Repository rejection and no mutation/estimate contamination pass; do not weaken these safeguards silently.
- MC-07: direct cost input in Quick Complete is unavailable by design; existing linked-service edit path with historical expense passes.
- IT-09: v9 DB reopen with preserved records passes, previous migration suite 19/19 passes; actual signed APK in-place upgrade on device BLOCKED (not run). UI/end-to-end device tests not run.

Raw results: local Gradle XML `kotlin-prototype/app/build/test-results/testDebugUnitTest/TEST-com.carousis.carbuddy.prototype.HistoricalRecordTest.xml`. No CI polling or push. Test sources and this checklist only; local audit branch, production unchanged.

### 0.0.5.11 — Historical linked odometer fix

Owner approved implementation after .10 baseline audit (47 PASS / 4 FAIL). Preserve the .10 audit results above as historical evidence. Implement same-day insertion in the shared linked reading helper; no schema/backup/business calculation changes. Strict cross-date and exclusive correction checks remain; no soft override. Manual Update Odometer retains its existing behavior. Service History now uses reading sequence for known same-date observations.

- [ ] **HIST-001 (A/D):** Repeat RS-03b, RF-13b, MC-03b and IT-07b, including mixed Service/Fuel/Quick Complete. Current odometer remains highest, same-day histories chronological, due based on latest actual completion, both fuel windows correct (30.00 km/L in synthetic IT-07b).
- [ ] **HIST-002 (A/D):** RS-03c: earlier same-day reading below prior date rejected, message includes mileage bounds, no mutation.
- [ ] **HIST-003 (A/D):** MC-03c: historical same-day completion does not reset latest maintenance cycle or remove its snooze.
- [ ] **HIST-004 (A):** IT-07c: force a service INSERT failure after resequencing; original read IDs, sequence, km, due and all rows restored.
- [ ] **HIST-005 (A/D):** IT-07d: confirm later shared Fuel/Service reading retains identity & metadata other than sequence; other car and other dates unaffected; same-day Service History ordered by actual mileage.
- [ ] **HIST-006 (A/D):** All 47 original scenarios, including dates, cost, reset cutoff, due, undo/edit, shared reading and schema checks, plus prior native regression. No automatic loss of current mileage due to adding older reading.
- [ ] **HIST-007 (D):** In-place signed .10→.11 upgrade on phone and head unit; enter actual forgotten earlier same-day service/fuel/completion and inspect histories, Home, maintenance, expenses, estimates and backup. Do not uninstall/clear data. Actual device acceptance pending.

Scope exclusions: duplicate-fuel confirmation, Quick Complete direct cost, and soft override for genuinely contradictory mileage remain unchanged. Same-date/same-km fuel fills retain existing creation tie-break; no clock/time input added.

**Automated verification detail:** One pre-existing MaintenanceRepositoryTest expected lower same-day quick completion to be rejected. This expectation is superseded by the approved historical insertion policy; the invalid-input assertion now tests an earlier date with mileage greater than a later observation. Future date, wrong vehicle, exclusive correction, injected failure and no-partial-write assertions remain. The valid lower same-day case is independently covered by MC-03b.

**Local automated results (2027-01-01):** Android test suite using Gradle 9.5.0, AGP 9.3.1, JDK 21, SDK 36 and Robolectric native SQLite: 176 PASS / 0 FAIL / 0 skipped (29 test classes), including HistoricalRecordTest 55/55: 47 original, four previously failing cases, four added cases. Pure production Kotlin historical probe 15/15 PASS; existing host Python tests 19/19 PASS; regenerated schema byte-identical. HIST-001–006 automated portions PASS; real-device portions and HIST-007 remain open.

Release lint PASS: `gradle -p kotlin-prototype --no-daemon :app:testDebugUnitTest :app:lintRelease` BUILD SUCCESSFUL (1m 32s); lint report: 0 errors, 17 warnings. Signed APK, actual APK size and device upgrade remain pending; expected artifact `car_buddy_kotlin_test_0.0.5.11_universal_release.apk`. CI not polled.


### 0.0.5.15 — Regional settings and localization (historical feature branch; LOC-004/005 superseded by DO-01–DO-12)

- [x] LOC-001 Host: all 21 Python regression tests pass, including EN/ID resource keys, plural forms, placeholder parity and source resource references; native schema regenerated unchanged.
- [ ] LOC-002 Android: system / English / Indonesian, persistence, independent currency/date/unit preferences; native resources and common errors; default fallback (Robolectric test added, not run locally).
- [ ] LOC-003 Android/device: compact labels on Home, Garage, Maintenance, Expense, Fuel, Service, Tools, Settings, dialogs; portrait, landscape head unit and enlarged text. Check no truncation/overlap; include long custom user text.
- [ ] LOC-004 Android/device: enter/edit canonical odometer km and mi, maintenance interval and warning, historical service/fuel mileage; untouched edit roundtrip does not change readings or chronology. Check both decimal separators, invalid/mixed input, boundary rounding.
- [ ] LOC-005 Android/device: L, US gal, UK gal and all four efficiencies; fuel log charts, both adaptive windows, tank capacity, price/volume and price/distance. Compare stored km/mL and estimates before/after switches. Test expense values unchanged across IDR/USD; no FX.
- [ ] LOC-006 Android/device: Indonesian text dates, all configured date patterns; default and custom schedule names, built-in expense categories and user-entered strings retained.
- [ ] LOC-007 Android/device: notification text, channels, snooze dates and thresholds, no duplicated deliveries; PDF in selected locale and units with unchanged values.
- [ ] LOC-008 Android/device: backup from one regional setting and restore into another preserves destination preferences and source records, including older v10 backups; signed .14 upgrade.
- [ ] LOC-009 Android: full Kotlin tests, release lint, APK size on main after approval; native SDK and Gradle unavailable locally, so no Android result claimed.

Feature CI runs test/lint with no signing secrets and read-only main cache. Main release job still signs only main. No CI polling. Residual technical/unknown error detail and stored legacy labels may remain English; final device language audit and pseudo-locale checks pending.


### .15 — CI build #63 compilation repair

- Baseline: GitHub Actions run 53230289872, commit ce8a036: 21/21 host checks PASS; resource processing succeeded; debug/release Kotlin compilation failed at FuelScreen.kt:122/132 (BigInteger vs Long) and ServiceBookActivity.kt:330 (unresolved Activity label). No APK generated.
- [x] LOC-CI-001 Host regression: 21/21 PASS after repair, including EN/ID resource parity; schema regenerated unchanged.
- [ ] LOC-CI-002 Kotlin regression added: aggregate fuel volume Long.MAX_VALUE + 1 mL formats exactly in L, US gal and UK gal with prescribed rounding, including Indonesian decimal separator; ordinary Long/BigInteger displays match. Test not run locally (Kotlin/Gradle/Android SDK unavailable).
- [ ] LOC-CI-003 Compile debug/release, run Kotlin regression and lint in feature CI; both Fuel Log statistics and estimate sample display consume BigInteger without narrowing, print adapter receives localized Context and EN/ID error fallback. Device PDF print success/cancellation/failure still pending.

No database, business calculation, version, signing or CI workflow changes. No merge to main or CI polling.

### 0.0.5.15 — Owner localization acceptance and original regional audit (2027-01-02 WIB)

Historical execution against then-assumed conversion semantics. Preserve actual results; see the revised display-only audit below. REG-02/03/04/06/07/08 and the converted-mileage assertion in REG-11 are not acceptance tests for the revised contract.

Baseline: main `44bcd03b2efe9a5b074072280a45c91f78f24ac5`, version `0.0.5.15-kotlin`. Owner reports localization testing complete; record general acceptance only, not evidence of every unit, device, backup, or PDF scenario. Audit uses disposable synthetic data. No production changes, version bump, commit, push, or CI polling. Phase 5 closure requires owner review.

Targeted test matrix (local, source unchanged):

| ID | Scenario and expected result | Result |
|---|---|---|
| REG-01 | Existing Python migration, schema, integration and resource regression | PASS — 21/21; regenerated schema byte-identical |
| REG-02 | EN/ID localized ungrouped mileage and volume edit roundtrips, 2,008 seeded original values including Long.MAX_VALUE; repeat three cycles through each unit | PASS — actual production Kotlin/JUnit |
| REG-03 | Both decimal separators, reject mixed/excess precision, zero-rounded volume and overflowing input | PASS — actual production Kotlin/JUnit |
| REG-04 | Fuel and distance prices in ordinary metric/US/UK units, same canonical cost | PASS — actual production Kotlin/JUnit |
| REG-05 | All date formats in EN/ID, leap date, ISO paste, invalid date | PASS — actual production Kotlin/JUnit |
| REG-06 | Valid canonical fuel price remains representable after display unit switch even if price/gallon exceeds Long | FAIL — actual production Kotlin: ArithmeticException: Overflow for both US and UK gallons; valid metric control passes |
| REG-07 | Fuel/Service/Quick Complete with imperial localized values, historic insert/correction/delete, both fuel estimates, due and expenses remain canonical across preference change | PASS — real native SQLite; historical records, no-op edits, 20 km/L both windows, due 190200/195300 km, expense 560000 then 360000 after latest fuel deletion |
| REG-08 | Actual Indonesian Fuel form, comma decimal miles and UK gallons, canonical saved km/mL/cost | PASS — Robolectric form; 100,125 mi → 161 km, 4,4 UK gal → 20003 mL, unchanged cost 200000 and user fuel type |
| REG-09 | Backup source ID/mi/UK gal/UK mpg, destination EN/km/L/L per 100 km/USD/MDY; source records restored, destination preferences unchanged | PASS — native backup/restore, exact snapshot equality, all destination preferences preserved |
| REG-10 | Changing language/distance during existing maintenance reminder reconciliation preserves delivery identity and notification count | PASS — native reminder delivery identity unchanged; two active notifications incl. summary; snooze/completion still reconcile |
| REG-11 | Service Book lines in Bahasa Indonesia/mi, total unchanged, generated service fallback translated and custom text retained | FAIL — native report lines: assertions for Indonesian headings, amount Rp250.000, 124,274 mi, user labels and canonical total passed; generated fallback "Catatan Servis" missing at line 216 |
| REG-13 | Restore older v10 archive containing source TEXT date preference into MDY device, preserving destination language and units | PASS — legacy v10 archive preserves destination MDY, language, units and 123456 km |
| REG-12 | Actual signed upgrade, physical device notifications and PDF print/share, cross-device archive roundtrip | BLOCKED — no physical Android devices or signed APK regression in this audit; owner general language acceptance recorded separately |

REG-06 root cause: `RegionalUnits.kt:91-94` narrows a converted display-only price to Long with `longValueExact()`. Example 1,000 mL and total 4,611,686,018,427,387,903 (valid under `FuelRecord.kt:12-18`), expected US-gallon rounded display price 17,457,130,598,263,075,316; UK-gallon 20,965,139,691,512,563,872. Both exceed Long.MAX_VALUE. `FuelScreen.kt:196` invokes the conversion in history/detail rendering without guarding locally. The display helper failure is reproduced; whole-screen behavior needs Android verification. No evidence of data mutation or ordinary-use failure. Original proposed fix (superseded): widen converted display price. Under the revised contract remove the gallon multiplier instead; keep ordinary price bounds and existing calculation rounding.

REG-11 reproduced; related source audit observation: `ExpenseReport.kt:64-65` generated fallback "Service record" is passed verbatim by ExpenseReportScreen.kt:223 and ServiceBook.kt:96; `ServiceBook.kt:60` and MainActivity.kt:825 show raw reading source identifiers. Do not translate user-entered workshops/descriptions or persist translated labels. Treat residual UI/PDF labels as separate presentation issues, not data loss; REG-11 targets the fallback.

Test-only changes: RegionalIntegrityTest.kt, Phase5IntegrationTest.kt, FuelScreenTest.kt, BackupRestoreTest.kt and ReminderSchedulerTest.kt. Android test suite executed; see results below. Release lint passed on separate local run (see below). No production fixes authorized.

Independent JVM regression: Kotlin compiler 2.3.20 from Gradle 9.5.0, JUnit 4.13.2, Android SDK jar for type references only; 30 tests across RegionalSettingsTest, DateDisplayFormatTest, GarageTest, FuelStatsTest, FuelQualityTest, InclinometerTest and RegionalIntegrityTest. 25/25 pre-existing pure tests PASS; 4/5 targeted pure tests PASS; REG-06 FAIL with both US and UK gal ArithmeticException. No Robolectric or SQLite execution in this independent subset.

Full local native regression (Gradle 9.5.0, AGP 9.3.1, JDK 21.0.8, SDK 36, Robolectric/native SQLite): debug/release production and test compilation PASS; `gradle -p kotlin-prototype --no-daemon :app:testDebugUnitTest :app:lintRelease` executed **199 tests: 197 PASS, 2 FAIL, 0 skipped, 0 errors** across 32 test classes. All 190 existing tests (including 55 historical records) PASS; 9 newly added tests: 7 PASS, 2 FAIL (REG-06, REG-11). Two existing tests extended for cross-regional backup/restore and reminder deduplication also PASS. Full raw XML: `kotlin-prototype/app/build/test-results/testDebugUnitTest/TEST-*.xml`. No product fix performed.

Release lint: combined test/lint run exited nonzero on the two expected audit assertions before publishing the lint report. Independent `gradle -p kotlin-prototype --no-daemon --offline :app:lintRelease` **BUILD SUCCESSFUL** in 3m 10s. SARIF: 0 errors, 30 warnings. Report: `kotlin-prototype/app/build/reports/lint-results-release.sarif`. No lint suppression or project configuration changes. No signed APK built. Owner review required before Phase 5 closure.


### 0.0.5.15 — Display-only Regional Settings contract revision (2027-01-02 WIB)

Owner confirms Regional Settings are labels/formatting, not a converter: 10000/L becomes 10000/gal, not a recalculated price. This supersedes assumptions in the earlier regional tests; owner acceptance of localization remains recorded and does not accept the conversion logic. See [LOCALIZATION_SCOPE.md](LOCALIZATION_SCOPE.md). Baseline main `44bcd03b2efe9a5b074072280a45c91f78f24ac5`, production unchanged. Source audit of native code plus direct Java/JVM probe against previously compiled debug production `DisplayUnits` (JDK 21, Kotlin stdlib 2.3.20, EN locale). Existing 199-test results above remain unchanged; no full suite rerun or new test-code changes in this documentation-only revision.

**Root cause and impact map (source audit):**

| Files / symbols | Current conversion and affected areas |
|---|---|
| RegionalUnits.kt:10–21, 80, 82, 85 | DistanceUnit MI uses 1.609344; display divides, input multiplies and rounds to integer. Input precision differs (0 metric vs 3 mi decimals). |
| RegionalUnits.kt:23–39, 81, 83–86 | VolumeUnit uses 3.785411784/4.54609 for US/UK gal in both directions. Gallons allow 4 decimals versus 3 for L. Distinguish this from required existing thousandths storage encoding. |
| RegionalUnits.kt:41–54, 87–88 | EfficiencyUnit scales km/L to mpg or inverts to L/100 km; both efficiency windows and charts affected. |
| RegionalUnits.kt:89–95 | pricePerVolume, pricePerDistance and unitPrice multiply by regional factors; preview/history/summary can change even though total expense is unchanged; potential Long overflow (REG-06). |
| MainActivity.kt:448,468–469,525,817,881–901,942–957 | Home/Garage current reading, fuel estimates and odometer history display; car creation, profile tank capacity, odometer add/edit and shared distance input/parser. |
| MaintenanceScreen.kt:258–310,372–419,505–517 | Quick Complete/correction and due preview, schedule interval/baseline/warning input and save, history, summary and original/due targets. These can persist converted input and change due/status versus owner intent. |
| ServiceScreen.kt:209,300–305,347,369 | Service mileage add/edit, link/next-due review, service save and history; ordinary item quantity formatting (173,244) does not use regional factors. |
| FuelScreen.kt:122–168,182–196,215–226,271–277 | Purchase volume/average unit price, both adaptive estimates and samples, cost/distance, graph points and accessibility, history/detail, form odometer/volume and price preview/save. |
| ReminderSettingsScreen.kt:105–110; ReminderRules.kt:44; Store.kt:138–140 | Reminder distance preset labels and notification target convert; selected preset integer and identity/schedule rules themselves do not convert. |
| ServiceBook.kt:39,51,60,68,106–108; ServiceBookPdf.kt:122 | PDF current/history/service mileage and due/original target display converts via shared helper. |
| Garage.kt:53–55 | Related label-only gap (not a conversion): chronology conflict error hardcodes km next to unmodified bounds. Audit presentation of these errors with mi; retain validation itself. |
| RegionalPreferences.kt:50–59; MainActivity.kt:630–647 | Settings writes only device prefs then refreshes/reminder reconcile. No direct vehicle data rewrite. CurrencyDisplay formats existing nominal values; no FX. |
| FuelRecord.kt and existing SQLite/repositories, expenses, backup/restore | Core calculations and stored data do not read regional preferences to convert quantities independently. Existing formulas operate on stored fields; wrong converted inputs can propagate downstream. Backup preserves stored numbers and destination preferences (REG-09/13). Date and language formatting not part of this numeric defect. |

**Revised targeted QA matrix.** FAIL (probe) means actual production helper result contradicts the revised expected value; UI integration not rerun. FAIL (source) means traced code path conflicts, not runtime assertion. BLOCKED means required new executable/device scenario not executed, with evidence cited when available. PASS on prior evidence is explicitly limited to the unchanged invariant.

| ID | Expected with any unit labels | Actual baseline / status |
|---|---|---|
| DO-01 | 125000 km → 125000 mi; edit field same integer; switch back unchanged | FAIL (probe): 77,671.399 mi; source distanceInput uses same conversion. |
| DO-02 | Input 100000 saves 100000 under km and mi; same integer validation (reject 2.5), chronology and IDs | FAIL (probe): km 100000, mi 160934; source accepts fractional mi. Earlier REG-07/08 confirms converted input flow; revised UI/DB regression pending. |
| DO-03 | 20000 stored thousandths displays 20 L / 20 US gal / 20 UK gal; 40000 tank displays 40 | FAIL (probe): 5.2834 / 4.3994 gal; tank 10.5669 / 8.7988. |
| DO-04 | Enter 20 or 1.001 (also 1,001): store 20000 or 1001 in any volume label; reject >3 decimal places, zero/negative/overflow | FAIL (probe): 20 → 75708 / 90922; 1.001 → 3789 / 4551; source gallon parser allows 4 digits. New invalid/boundary tests pending. |
| DO-05 | 20 units for 200000 → price and weighted average 10000 per volume; cost/distance 1000 in all labels | FAIL (probe): record price 37854 / 45461; average 37854.12 / 45460.9; cost/distance 1609.34 in mi. Total/currency unchanged in earlier tests. |
| DO-06 | Both adaptive windows, sample distances/volumes, graph points and accessibility retain same values and precision; 12.00 stays 12.00 across choices | FAIL (probe): 28.23 US mpg, 33.90 UK mpg, 8.33 L/100 km. Chart uses efficiencyValue (source). L/100 km option retention/removal pending owner decision. |
| DO-07 | Maintenance interval 5000, baseline, warning 500, due target and progress unchanged on label switch; new inputs store entered integers; Quick Complete and service review agree; chronology bounds retain numbers and selected label | FAIL (source): common distance formatter/parser converts values; REG-07 previously tested old semantics, not new expectations. |
| DO-08 | Reminder option 500 and due-target numbers unchanged, no duplicate/re-schedule from label switch; actual lead value unchanged | FAIL (source) for displayed distance; unchanged identity/count PASS in old REG-10. |
| DO-09 | PDF and history retain numeric values, totals, custom text and translated generated labels | FAIL (source): PDF uses units.km; prior REG-11 confirms converted mileage and separate untranslated fallback. PDF physical printing BLOCKED. |
| DO-10 | Preferences-only switch repeatedly, reopen, backup/restore into different labels with unchanged original records and destination prefs (including legacy v10); no migration or inverse conversion | PASS for database snapshots/preferences in prior REG-07/09/13; new display-only cross-device/upgrade regression BLOCKED pending implementation/device. |
| DO-11 | No setting-induced rounding/overflow at integer bounds, aggregate volumes > Long.MAX_VALUE format with existing fixed-point scale, unit price Long.MAX_VALUE/2 at 1 volume unit stays identical | FAIL for REG-06 overflow (previous executed result), gallons aggregate/rounding expectations obsolete. New display-only boundary regression pending. |
| DO-12 | English/Indonesian/system language, separators, date ISO roundtrip, currency nominal, prior history/expenses and reminders unchanged; localize generated fallback without touching user text | PASS for prior date/nominal/identity/backup invariants (REG-05/07/09/10); FAIL for generated fallback REG-11; complete UI/device acceptance BLOCKED. |

**Later executable regression plan (not implemented):** replace conversion-specific assertions in RegionalSettingsTest and RegionalIntegrityTest with DO-01–06/11; update imperial input fixtures and expected labels in FuelScreenTest, Phase5IntegrationTest, BackupRestoreTest, ReminderSchedulerTest and any remaining unit assertions (including Service Book). Preserve all prior chronology, no-op edit, snapshot/backup, scheduling, huge aggregate, error validation, date/locale and custom-text safety assertions. Test identical entered values under all choices with separate disposable fixtures, verify stored fields/foreign keys/derived totals, then switch labels repeatedly including restart and legacy restore. Run full existing host/native regression and release lint after approval; use synthetic data and verify signed device update/PDF separately. No retroactive PASS claims from conversion-era tests.

**Decision at audit checkpoint:** preserve existing storage and records, no automatic inverse conversion. Owner subsequently approved removing independent Fuel Efficiency and deriving labels from Distance × Volume (see implementation checkpoint below). No production/test-code changes were made during the audit itself.


### 0.0.5.15 — Display-only implementation checkpoint (2027-01-02 WIB)

Owner approved implementation after the above audit, including removal of independent Fuel Efficiency and L/100 km. Local candidate on main baseline `44bcd03`; same version/schema, no commit/push/CI polling. No inverse conversion of historical input. Legacy preference ignored. RegionalUnits supplies same numeric formatting/parsing for all settings, derives six efficiency labels; Fuel Screen reuses domain price/average/cost, and mileage fields always use integer keyboard. Chronology bounds use selected label. Prior independently generated translation fallback REG-11 is separate and remains in the regression suite.

Regression changes: all six distance/volume combinations, exact whole/thousandths inputs and roundtrip (2,008 seeded values), invalid input/overflow, huge aggregate and valid extreme unit price, estimates and chart numeric helper, legacy efficiency pref ignored, cross-feature historical save/edit/delete and due/expense totals, real Indonesian Fuel form and price preview, PDF mileage, backup snapshots and reminder message/identity. Prior conversion expectations replaced explicitly, other assertions retained.

- Host regression: 21/21 PASS, generated schema byte-identical.
- Direct JVM probe against newly compiled production debug Kotlin classes: PASS for all six Distance × Volume combinations, preserved 125000, 20, 40, 10000/unit and 12.00; exact 20000/1001 storage encoding; BigInteger aggregate `Long.MAX_VALUE + 1` and unit price `Long.MAX_VALUE / 2` at 1 unit also PASS. Debug/release compilation and test compilation completed. Independent JUnit subset (compiled production and test classes, same 7 classes as previous audit): 30/30 PASS, including 9/9 regional tests. Full Gradle native regression: 199 executed, 198 PASS, 1 FAIL, 0 errors/skipped (34 XML files); all 55 historical cases PASS. Only failure is pre-existing REG-11 at Phase5IntegrationTest.kt:216, generated "Catatan Servis" missing; the prior assertions for identical 200 mi, cost, user text and localized headings passed. Release lint PASS (0 errors, 30 warnings; report return value 0); combined Gradle command exited 1 solely due to known REG-11. Command: `gradle -p kotlin-prototype --no-daemon --offline :app:testDebugUnitTest :app:lintRelease --continue`, 5m 24s. No signed APK built.
- Signed APK / physical upgrade / cross-device restore / print share: BLOCKED (not run here).


| Revised case | Local implementation result |
|---|---|
| DO-01–04 | PASS — exact numbers across all 6 label combinations, 2,008 roundtrips, integer/decimal precision and actual Indonesian Fuel form (125 mi, 20,001 UK gal stores 125/20001). |
| DO-05 | PASS — existing price function, stats and UI price preview retain nominal 10000 per unit; derived cost 1000 per distance. |
| DO-06 | PASS — all 6 automatically derived labels with unchanged values, old preference ignored; Settings screen shows only distance/volume selectors; helper rounds equally for chart. |
| DO-07 | PASS — historical native SQLite integration direct entered numbers, 55 historical cases, existing maintenance/Quick Complete/Service UI regression; selected chronology label and numeric bounds verified. Physical device unit switches not run. |
| DO-08 | PASS — generated candidate retains 1000 mi and existing delivery identity, count, snooze and reconciliation. |
| DO-09 | PASS for 200 mi and unchanged total/custom text in Service Book lines; FAIL for unrelated generated fallback (REG-11), actual PDF print/share BLOCKED. |
| DO-10 | PASS — native backup/restore and legacy v10, destination label settings persistent, source snapshot equal; real cross-device and signed upgrade BLOCKED. |
| DO-11 | PASS — exact aggregate BigInteger, overflow-boundary valid fuel price in all labels, uniform validation/rounding. |
| DO-12 | PASS for regional/date/currency/resource/regression invariants; FAIL only for known REG-11 generated label; physical localization review was accepted by owner previously, not re-run. |

Full XML: `kotlin-prototype/app/build/test-results/testDebugUnitTest/TEST-*.xml`. No signed build or release authorization.

### 0.0.5.15 — REG-11 localization repair (2027-01-02 WIB)

Owner authorized fix on the uncommitted display-only workspace, baseline `44bcd03`. Prior full run 198/199: failure reproduced at `Phase5IntegrationTest.kt:216` for missing "Catatan Servis". Root cause: `ExpenseReport.entries` substituted an English literal for a null workshop, losing the distinction from an actual same-named workshop. Preserve null in the read model; resolve the label only through a shared EN/ID resource at presentation boundaries (`ExpenseReportScreen.transactionCard`, `serviceBookLines`). No schema, stored source, calculated amount, version, dependency, signing, permissions or regional behavior changes.

| Case | Expected | Result |
|---|---|---|
| REG-11 / DO-09 / DO-12 | Service Book line for null workshop localized to Catatan Servis in ID, Service record in EN; named workshop "Service record" stays literal in both; mileage, totals, user strings and expense snapshots unchanged | PASS — existing REG-11 extended for both locales and literal workshop; snapshots and totals equal |
| REG-11-UI | Recent and full Expense Report (landscape): generated label follows ID/EN, named workshops remain literal; source workshop values unchanged after reopening | PASS — Robolectric recent and full transaction screens in ID/EN; source records unchanged |
| REG-11-HOST | Host regression and resource parity; generated schema byte-identical | PASS — 21/21 |
| REG-11-FULL | Entire native suite including 55 historical cases and display-only coverage; release lint | Native 200/200 PASS, 0 errors/skipped (34 XML files); all 55 historical PASS; release lint PASS (0 errors, 30 warnings) |
| REG-11-DEVICE | Signed upgrade, actual PDF print/share and physical device verification | BLOCKED — no device or signed APK in this local run |

No commit, push, CI polling or Phase 5 closure.

Full local command: `gradle -p kotlin-prototype --no-daemon --offline :app:testDebugUnitTest :app:lintRelease --continue` — BUILD SUCCESSFUL, exit 0, 4m 40s. Debug/release production and test compilation PASS. Final native XML: `kotlin-prototype/app/build/test-results/testDebugUnitTest/TEST-*.xml`; release lint SARIF: `kotlin-prototype/app/build/reports/lint-results-release.sarif`. The previous REG-11 and DO-09/12 fallback failures are resolved; no previous acceptance claims changed. All 200 automated tests pass; remaining signed/physical checks are not waived.
