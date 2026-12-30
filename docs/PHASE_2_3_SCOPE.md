# Phase 2.3 — Maintenance UI

Owner accepted Phase 2.2 and the 0.0.1.01 in-place APK update: no uninstall, no crash, existing data retained. Phase 2.3.1 accepted by owner (.02 installed over .01 without crash or data loss). Phase 2.3.2 and the additive v4 migration are authorized; later increments require review. English UI, offline, active car only, reuse the existing engine. No new dependencies or migrations without explicit approval.

## Scope and flow

Home / Garage / Maintenance / Settings → Maintenance → active car and current mileage → summary → filter → urgency-sorted schedules. Garage remains the active-car selector. No active car: open Garage. An empty list is valid; starter templates do not automatically create schedules. Loading, retryable errors and no matches are distinct states. No unfinished controls.

Status from engine, earliest applicable trigger wins: Overdue, Due, Due soon, Up to date, Not scheduled. Disabled is a separate display state. Missing date/mileage bases are disclosed even when the other dimension determines status. Show effective due date/km, never invent values. Order by urgency as listed, disabled last; case-insensitive name and ID tiebreak. Summary counts all active-car schedules regardless of filters: overdue, due/due soon, up to date. Filters: All, Needs attention (overdue/due/due soon), Up to date, Not scheduled, Disabled. Read-only; update on underlying data changes, entering page and app resume (local date recalculation).

## Incremental roadmap

| Step | Scope | Proposed version |
|---|---|---|
| 2.3.1 | Read-only maintenance dashboard, status summary, filter, sorting, active car | 0.0.1.02 |
| 2.3.2 | Add schedule from editable starter template or custom form, time/mileage/both, advanced warning thresholds, validated preview without baseline input | 0.0.1.03 |
| 2.3.3 | Schedule detail, edit interval, one-time adjustment/reset, enable/disable, no hard delete | 0.0.1.04 |
| 2.4 | Quick Complete: option C, atomically create linked simple service record with selected completion; no fabricated cost or mileage | 0.0.2.00 (proposed) |
| 2.5 | Full service invoice, cost, spare parts and repair linkage | Later |
| 2.6 | Snooze and local notification flows | Later |

2.3.2 flow: Dashboard → Add schedule → template or custom → interval/threshold form → preview → save for explicit active vehicle → refreshed dashboard. Templates are editable starter examples, not manufacturer recommendations. Single selection (Template A); existing ten starter examples or custom. Each template can be added once per car, including disabled schedules. Schema v4 adds nullable template_id FK plus a unique (vehicle_id, template_id) index. Custom schedules use NULL and may repeat. Copy template defaults into a schedule; subsequent edits are independent. No Last Maintenance field; use actual linked completion history, if present; otherwise the corresponding due dimension stays unknown. Existing initial_date and initial_km fields remain for compatibility.

2.3.3 flow: select schedule → detail showing original/effective due, interval, baseline and status → edit, one-time adjustment/reset, or disable/enable → refreshed dashboard. Permanent interval changes and one-time adjustments have distinct semantics; no completion, snooze, notifications or hard deletion in this step.

## Acceptance criteria

### 2.3.1
- Maintenance navigation works and respects active vehicle; no cross-car leakage.
- Current mileage uses existing chronology, unknown displayed explicitly. No active car, no schedules, no filter match, loading and retryable error states work.
- Engine statuses and disabled display, combined basis, effective date/km, unknown dimensions, deterministic sort and all five filters work. Summary is independent of filters; disabled and not scheduled are excluded from attention counts.
- Update on odometer/schedule/event/adjustment changes; date recomputed on entering/resuming. No writes or automatic schedules; light/dark theme and offline behavior remain usable.
- Automated status/filter/sort, repository watch/isolation, widget navigation/filter tests; existing tests, format/analyze, signed ARM64 APK, 25 MB gate and in-place upgrade/data-retention check pass before acceptance.

### 2.3.2
- Template/custom forms validate required name, positive interval, nonnegative warning thresholds. Date-only, mileage-only and combined supported; no baseline entry. Preview engine result, no fabricated date/mileage.
- Save only for explicit active vehicle, prevent duplicate submission, cancel without writing; templates remain editable examples. Already-added templates are disabled in picker; database and repository enforce template identity per car.
- Verify persistence, switch cars, invalid input, preview/save accuracy and regression. No completion or notification.

### 2.3.3
- Detail reflects current and original due and known baselines; permanent edit and one-time adjustment/reset are distinct. Preserve completion history; clear stale overrides as required by engine, support disable/re-enable without deletion.
- Confirm destructive-in-effect edits, handle errors, cancel safely and refresh list. Validate car ownership, adjusted values, archive protection, cycle integrity and regression.
- Gate each subphase on CI and physical-device review.

## 2.3.2 verification status

Owner authorized v4 and creation UI. Added tests for v3 upgrade/history, FK/duplicate protection, custom schedules, per-car independence, copied defaults and UI creation. SDK unavailable in current workspace; CI will generate Drift code, export snapshot, format, commit generated output, and run all existing gates. No polling per owner request. APK size and results pending. On device, install .03 over .02 without uninstall; verify retained data, add a starter and a custom task, cancel without saving, check duplicate disabled per car, preview Not scheduled, restart and switch cars. Do not advance to .04 until accepted.

## 2.3.1 verification status

Owner confirmed successful .02 installation, no crash and data retained.

Owner test: install car_buddy_0.0.1.02_arm64_release.apk over .01 without uninstall, check retained garage/odometer data, switch cars, open Maintenance, check active car/mileage and empty schedules, filters and theme. A populated dashboard is exercised via synthetic test fixtures; schedule creation UI is deferred to 2.3.2. Do not manually manipulate the production database to seed tasks.
