# Acceptance criteria and test plan

**Canonical active QA plan:** [QAChecklist.md](QAChecklist.md) consolidates all implemented native features, runnable checks, future case planning and reporting. Keep this document as historical design/test-plan context (including Flutter-only cases); use the QA checklist for all new runs and updates.

Phase 0 implementation and test results are tracked in PHASE_0_REPORT.md. Phase 1 verification is tracked in PHASE_1_REPORT.md. Phase 2 onward tests are Not run. Use synthetic data, deterministic clock and DB fixtures, real Android owner tests where specified. Unit tests for pure rules; widgets for forms/states; integration tests for atomic transactions, migrations and backup; manual/device tests for OS/hardware. Report actual result, build SHA/APK, environment and steps for failures. Every phase also runs previous regression suite, format check, static analysis and CI APK build. Owner approval required before next phase. Review actual APK size growth and asset/dependency changes according to [APK optimization](APK_OPTIMIZATION.md) for each phase.

## Foundation (P0)
| ID | Scenario | Expected |
|---|---|---|
| FND-001 | CI from clean checkout | Pinned toolchain, format/analyze/tests pass, APK artifact available |
| FND-002 | Install APK on Android, airplane mode, launch/restart | Core shell opens without network/account |
| FND-003 | Light/dark + navigation | Consistent readable UI, usable routes/back |
| FND-004 | SQLite round trip and reopen | Stored fixture persists |
| FND-005 | Review signing/recovery before real records | Stable identity/backup plan, no secrets in repo |
| FND-006 | Build ARM64 release APK and inspect size | Single arm64-v8a, AOT library, no debug kernel, actual APK <= 25,000,000 bytes; size report and analysis artifact |

## Garage & mileage (P1)
| ID | Scenario | Expected |
|---|---|---|
| VEH-001 | Add Aerio and Avanza fixtures, switch active | All vehicle views isolate records; active selection persists |
| VEH-002 | Edit profile and archive car | Historical data retained, shared directory/catalog unaffected, reminders inactive |
| VEH-003 | Switch vehicle while form is open | Captured target unambiguous; no cross-car writes |
| VEH-004 | Invalid required/negative data | Clear validation; no record created |
| ODO-001 | Current 185000 km; insert older 170000 km record | Current stays 185000 |
| ODO-002 | Negative or conflicting chronological reading | Reject/require correction; no silent reset |
| ODO-003 | Edit/delete reading used by record | Dependent data reconciled or deletion blocked; no orphan |
| ODO-004 | Same-day observations/duplicate submission | Stable chronological order and no accidental duplicate |

## Maintenance & service (P2)
| ID | Scenario | Expected |
|---|---|---|
| MNT-001 | Completed at 180000 km with interval 5000 | Next due 185000 |
| MNT-002 | One-time reschedule +1000 km | Adjusted due 186000; original due visible; interval unchanged |
| MNT-003 | Actual completion 186000 km | Next regular due 191000; previous override ends |
| MNT-004 | Delete latest linked service | Recompute from previous valid baseline; cancel obsolete notification/override |
| MNT-005 | Date-only, mileage-only, combined, configured threshold | Correct due soon/due/overdue; combined earliest threshold wins |
| MNT-006 | No baseline, disabled schedule, unknown last km | Not scheduled/disabled or explicit missing basis, no invented mileage |
| MNT-007 | Snooze | Only notification deferred; original/adjusted due unchanged |
| MNT-008 | Calendar month-end/leap year; local date changes | Defined consistent calendar calculation, no drift |
| MNT-009 | Mark free tire check completed | Completion saved, next due updated, no expense |
| SVC-001 | Single package with three selected tasks | One cost line, exactly three completions |
| SVC-002 | Custom labor/parts/own parts, DIY, optional workshop | Arbitrary lines accepted, exact totals |
| SVC-003 | Historical service without mileage | Saved date/notes; no fabricated reading or mileage baseline |
| SVC-004 | Force error midway through multi-table save | DB transaction rolls back; no partial history or notifications |
| SVC-005 | Edit/delete service | Linked events and odometer recalculated; unaffected history retained |
| SVC-006 | Edit/delete shared catalog item after service | Historical snapshots and prices unchanged |
| SVC-007 | Double tap save | One record/transaction |
| RPR-001 | Open -> monitoring -> resolved with service | Correct issue status/link; estimate not treated as expense |
| NTF-001 | Grant notification permission, schedule near-term date reminder; background app | Reminder appears subject to Android scheduling; no exact-second guarantee (device) |
| NTF-002 | Deny/revoke permission | No crash; in-app due status still available (device) |
| NTF-003 | Edit schedule, snooze, complete, reopen/reboot | Obsolete notifications cancelled/reconciled, no duplicate (device) |
| NTF-004 | Mileage crossing after actual manual odometer update | Due status and eligible alert evaluated immediately; no assumed automatic tracking |
| NTF-005 | Failure scheduling after successful service save | Service retained, reconciliation can retry |

## Fuel & expenses (P3)
| ID | Scenario | Expected |
|---|---|---|
| FUEL-001 | 20 L for Rp200000 | Rp10000/L; integer money, mL conversion |
| FUEL-002 | Form open local today, backdate | Correct default and editable historical date; no full/partial option |
| FUEL-003 | 1000 km reading then 1200 km reading with 20 L second purchase | Estimated 10 km/L (not actual); first purchase excluded from interval estimate, included in total purchases |
| FUEL-004 | One reading, zero distance/volume, invalid history | No division by zero or fake efficiency; invalid volume rejected |
| FUEL-005 | Edit/delete fuel | Odometer and calculations recomputed |
| EXP-001 | Parts Rp320000 + labor Rp50000 | Total Rp370000 |
| EXP-002 | Prior manual purchase Rp320000 linked as own part, service labor Rp50000 | Rp370000 across dates; Rp50000 paid at service; no duplicate |
| EXP-003 | Link purchase to multiple lines beyond amount / different car | Invalid allocation/link rejected |
| EXP-004 | Delete linked purchase | Require unlink/reclassification or block; no silent loss |
| EXP-005 | Dates/category/vehicle filters and all-car report | Exact sums matched to source, historical edits reflect without duplicated ledger |
| EXP-006 | Repair estimated cost or free maintenance | Not expense |

## Tax & places (P7)
| ID | Scenario | Expected |
|---|---|---|
| TAX-001 | One manually entered payment linked to annual and five-year schedules | One expense; user-confirmed next dates for both |
| TAX-002 | Optional breakdown | Sum matches manual total; no automatic regulatory estimate |
| TAX-003 | Edit due/payment, revoke permissions | Notification reconciliation and dashboard correct |
| TAX-004 | Historical payment edit with later confirmed date | No unintended overwrite of later schedule |
| PLC-001 | Workshop multiple categories and custom city/category | Filter and shared list work offline |
| PLC-002 | Tap Google Maps link, offline/no handler/invalid URL | External launch if available, graceful error otherwise (device) |
| PLC-003 | Link workshop to service, then archive/remove | Service history retained; no unintended cascade |

## Utilities and release (P4/5)
| ID | Scenario | Expected |
|---|---|---|
| CLN-001 | Stationary zero calibration, known orientation/tilt | Pitch/roll direction and calibration consistent (device) |
| CLN-002 | Portrait/landscape, unsupported sensor | Correct axes or disabled tool + hardware message; no misleading safety claim (device) |
| CLN-003 | Registration failure, missing/invalid/stale sample | No fabricated values; calibration disabled until valid data |
| CLN-004 | Open/Back/background/resume | Listener active only while tool resumed; no sensor polling on Home |
| CLN-005 | Home with/without vehicle, light/dark, upgrade | Quick Tools available independent of selected car; no change to saved data |
| CLN-006 | Dual vehicle gauges pitch/roll, combined and calibration | Independent correct sign, fixed scale, smooth convergence, no false wrap sweep, numerical angles unchanged |
| CLN-007 | Portrait/landscape, no data, background, stable angle, head-unit performance | Stacked/side-by-side as appropriate, no fake car, stop callbacks, measured FPS/PSS on device |
| PDF-001 | Export selected car/range and full service book | Accurate profile/items/costs/dates; PDF opens with readable pages, no other car leakage |
| PDF-002 | Share/print/cancel and optional photo/receipts | System integration works, cancellation harmless (device) |
| BKP-001 | Corrupt/truncated backup | Rejected without changing active DB/files |
| BKP-002 | Export/restore all vehicles, photos, settings | Data parity on fresh test install/other device; user confirmation; notifications rebuilt |
| BKP-003 | Unsupported newer schema, path traversal, oversize, interrupted restore | Reject safely, preserve old data; no partial overwrite |
| MIG-001 | Upgrade prior signed APK with real-like fixture | Same app/signing identity; migration succeeds, all history retained (device/integration) |
| MIG-002 | Migration failure | Clearly reported, no destructive reset |
| REL-001 | Airplane mode, principal end-to-end workflows | All core features operate offline; external map availability documented |
| REL-002 | Permission denial, restart, small screen, light/dark | No blocking crash, usable error/empty states and no clipped critical labels |
| REL-003 | Signed APK CI and owner acceptance | Installable/update-compatible APK with artifact/tag/known limitations; owner explicitly approves |

## Deferred OBD2 (P6)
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

## Reporting
For each test record ID, status (Pass/Fail/Not run/Blocked), commit/build, fixture/device/OS, observations or evidence, defect link and owner signoff if manual. Automated test failure blocks gate. Do not claim device tests passed without actual testing. Review compatibility, privacy and backups before sharing APK. Keep test data synthetic and secrets/private documents out of public repository.

## Phase 2.3 acceptance

See [Phase 2.3 scope and acceptance criteria](PHASE_2_3_SCOPE.md). Run dashboard status/filter/sort, repository watch/isolation and widget navigation/filter tests plus all existing quality gates. On-device upgrade from .01 without uninstall, retained data, active car/mileage, empty state and theme; populated schedule fixtures are automated until form UI is delivered.


Phase 2.3.2: verify v3→v4 upgrade with retained schedules and linked history, prior v1/v2 upgrades, valid FK, duplicate template across enabled/disabled schedules per car, NULL custom schedules, copy independence, unknown baseline despite current odometer, form save/preview/cancel, invalid input and car isolation. Manual .02→.03 signed upgrade without uninstall; verify restart/persistence. Existing gates and 25 MB limit unchanged.

Phase 2.3.3: verify detail uses current engine status and actual basis, edit preserves ID/template/baseline/history and enabled state, disable/re-enable updates dashboard, rejects cross-car and archived writes, cancel retains values. Manual .03→.04 signed upgrade; verify edits persist after restart. One-time adjustment UI deferred; prior engine tests remain.


0.0.1.05: automatic baseline preview and persistence, manual date/mileage overrides, blank add mileage fallback, edit initial basis, actual completion precedence, no synthetic completion or odometer rows, .04→.05 signed upgrade and retained records. Existing gates unchanged.

## Native UI .13 acceptance (before Phase 2.4)

| ID | Scenario | Expected |
|---|---|---|
| UI-013-01 | Wide landscape (>=720 dp), narrow portrait/landscape, large text | Scrollable rail only at supported width/font scale; bottom nav otherwise; Home columns fit remaining width |
| UI-013-02 | Rotate while vehicle, reading or maintenance form/review is open | In-memory form values preserved; Save/Cancel/dirty guard remain correct |
| UI-013-03 | Rotate while choosing vehicle photo; return from picker or cancel | Callback and form survive ordinary layout changes; original gallery image untouched |
| UI-013-04 | Rotate history and filtered schedule/detail; recreate without open form | Same saved selection; no cross-car writes |
| UI-013-05 | Force Activity/process destruction with unsaved form | No unintended writes; draft can be lost, notice on state restoration. Full draft recovery is deferred. |
| UI-013-06 | Repeat cold launch and settled PSS with identical data/device/settings | Record actual median/range and units; no assumed improvement; compare .12/.13 |
| UI-013-07 | Same-ID signed update .12 to .13, no uninstall | Data, photos and theme retained; existing CI checks pass |

Phone first; head-unit testing deferred. CI not polled. .13 owner acceptance required.

## Phase 2.4 native — 0.0.2.00

Repository tests cover MNT-001/003/004/005/009, SVC-003/004/005/007 as applicable to simple linked completion; same-date/km reuse, unknown/backdated completion, guards, duplicate rejection, correction and removal, shared reading preservation, cycle retention/cleanup and rollback on insert/correction failure. Native UI regression covers opening, cancelling, saving, correcting and removing a completion. Tests added, Android execution pending CI. Full invoice, notifications and multi-task service cases remain future phases. See PHASE_2_4_SCOPE.md for manual phone checks and actual host verification.

0.0.2.01: new completion and correction must reject blank actual odometer without changing completed history, service records or readings. Old nullable records still readable. Verify inline error and form retention, then save valid mileage; Android tests pending CI.


## Phase 2.5.1 native — 0.0.2.02
See [scope and acceptance](PHASE_2_5_SCOPE.md). Upgrade .01→.02 in-place (synthetic data), inspect existing Quick Complete and mileage, create/edit standalone services from both entry points with no items, mixed Part/Labor/Combined items, quantity 1 and fractional, unknown/zero price and incomplete total. Verify blank mileage blocks saving; invalid chronology rolls back; manual/shared readings preserved; cross-vehicle and archived writes blocked; dirty form protection. Host migration tests passed; Android tests/lint/build and APK size pending CI, not polled.


## Phase 2.5.2 native — 0.0.2.03
Use the .03 phone checklist in [scope](PHASE_2_5_SCOPE.md). Test zero/multiple manual task selections, recommendations not checked, schedule previews, one shared odometer, independent cost rows, correction including retained event IDs and unchecking, duplicate/disabled/foreign task blocking, archived car checks, rollback after a forced event insert failure, current-cycle reconciliation and unchanged older/unrelated cycles. Quick Complete and existing data must remain intact. Host schema/snapshot tests passed; Android repository/UI tests, lint/build and phone acceptance pending CI, not polled.


## Phase 2.5.3 native — 0.0.2.04
See [scope](PHASE_2_5_SCOPE.md). Verify service list/detail by vehicle including archived read-only, deterministic ordering and page boundaries; known/unknown/zero costs and quantity/subtotals, linked tasks, edit refresh/back, cancel and confirm deletion; deletion restores previous due and preserves manual/shared readings or rolls back on forced failure. Protect legacy Other/extra metadata and cross-car access. Test rotation and .03 in-place upgrade. Four host migration/snapshot tests, schema validation and history SQL smoke passed; Android tests/lint/build and owner acceptance pending CI, not polled.


## Native .05 — full-page Service editor
Owner accepted .04 and requested full-page Record/Edit Service. Test no modal form/no underlying main navigation, long form/keyboard and fixed actions, entry from Home/Maintenance/Service History/detail, clean Cancel and successful Save return to origin, dirty Cancel/Back keep/discard, date picker, rotation retaining same input Views, invalid mileage/save errors keeping form open, and unchanged task/cost/odometer behavior. Host tests/schema verification passed; updated Android UI regression/lint/build and phone acceptance pending, no CI polling.


## Native .06 — notification foundation
See [Phase 2.6 scope](PHASE_2_6_SCOPE.md). Verify opt-in, native channels and permission/denial/device settings, test notification (replacement and cancellation), local preference persistence, offline access to existing records, theme and landscape. Host SQLite checks passed. New Robolectric tests added; Android test/lint/build and phone acceptance pending. No automatic scheduling or snooze until subsequent checkpoints; no CI polling.


## Native .07/.08 — combined reminder scheduling and snooze
See [Phase 2.6 scope and phone checklist](PHASE_2_6_SCOPE.md). Test date/mileage independently and combined, status switches, reminder time and deduplication/overdue repeat, stale odometer, permission, master off, edits/archives/completion/correction and per-cycle snooze/change/cancel/expiry. Existing maintenance status and data unchanged by snooze. Real devices verify inexact background delivery; reboot/time-change/grouping/deep links remain .09. .08 Android tests, lint and build passed in owner-requested one-time CI verification; owner phone acceptance reported for .08 on 2026-12-31; no polling.

## Native .09 — notification grouping, routing and recovery

See [Phase 2.6 phone checklist](PHASE_2_6_SCOPE.md#09-verification). New Robolectric cases cover two vehicle groups, distinct child/summary PendingIntents, dismissal and archive cleanup, accepted receiver actions, clock rollback, cold/warm Activity routing and same-car schedule validation. On-device test reboot/unlock without launching app, time and timezone changes, channel/master switches, stale routes and unsaved-form confirmation. Inexact OS delivery may be delayed; force-stop recovery requires app launch. Android tests/lint/build not independently inspected; owner reported .09 safe on phone on 2026-12-31; no CI polling.

## Native .10 — final regression

Owner accepted .08 and .09 on phone and authorized .10. Added alarm replacement/local-clock/DST/master-off cancellation regression and centralized test-notification cleanup. All new and historical native cases, run records and future scope are in [QAChecklist.md](QAChecklist.md). .10 Android tests/lint/build, APK size and owner acceptance pending; no CI polling.

Native .04 implements BKP-001–006 in the canonical QAChecklist (ZIP validation and bounds; complete round-trip; rollback/startup recovery; SAF cancellation/errors; layout/lifecycle/low-RAM; upgrade/regression). Android tests and device acceptance pending.

Native .06 PDF-001–005 and final regression: single-car isolation, accurate unknown/prior-paid costs, inclusive range, optional sections, readable pages/wrapped text, archive car, SAF/share/print/cancel, cache URI security and low-RAM limits. See QAChecklist.md; all actual device cases pending.

Adaptive Fuel Estimation: see QAChecklist.md FUEL-A01–A07 for method, migration, recalibration, UI and backup tests. Validate with synthetic data before real use; no physical accuracy claim.
