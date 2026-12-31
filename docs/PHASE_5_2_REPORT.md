# Phase 5.2 — Integration and calculation verification

2027-01-01 WIB. Owner authorized integration/correctness testing and fixes, simple code, docs, commit/push and no CI polling. Baseline: `f4d8a5a2018ddbb260ee968cd08b39b3cbdbca35` (0.0.4.06-kotlin plus Phase 5.1 documentation). New candidate: 0.0.5.00-kotlin; native schema v8, same app ID, signing, permissions and dependencies. No personal data used.

## Findings and changes

| ID | Finding | Change / evidence |
|---|---|---|
| P52-001 | Two completions of the same task on the same calendar date at different already-recorded readings: entering the earlier visit last previously made it the current cycle. E.g. 185200 km actual later, 185100 earlier; next interval 5000 km should be 190200, not 190100. Could clear the latest snooze/adjustment incorrectly. | Native SQL host test reproduced the history failure before edits. Both history and latest due SQL now sort date, valid reading sequence, creation time, ID descending. Regression passes on host. For legacy mixed known/unknown same-day records, known sequenced observations take precedence; all-unknown rows keep creation/ID order. Different calendar dates always take precedence. Actual Android snooze behavior remains to be run. |
| P52-002 | Source inspection found that editing an earlier exclusively owned service/fuel reading on the same date removed it and always assigned a new last sequence. E.g. 200 → 210 before a later 300 reading was rejected as a decreasing odometer. | Keep the removed observation's original sequence for same-day corrections through the shared linked-reading helper (Service, Fuel, Quick Complete). Only reuse sequence when the old reading was safely deleted. Manual/shared readings are unchanged, exact observations reused, new observations/changed dates follow normal validation; ambiguous corrections involving retained shared readings still use existing validation. Transactional boundary stays unchanged. Added regression for all three paths and invalid rollback, not run on Android. |

These are targeted corrections rather than new features. No attempt to change entry-time history ordering for the service/expense cards, infer unknown mileage, or alter existing records.

## Verification

- **Host SQL:** `python3 -m unittest discover -s test/kotlin_migration -v` — **12/12 PASS** (10 existing migrations, snapshot/rollback tests and two new integration checks). New tests execute actual native query text against disposable v8 SQLite fixtures: completion order and expense/fuel scoping. On baseline, new completion-history assertion failed (earlier returned rather than later); after fix both history and detail queries return later. Financial oracle Python Decimal checks Rp570000 (Rp320000 prior purchase + Rp50000 rounded payable + Rp200000 fuel), date/car restriction, and FK integrity; it does not execute production Kotlin calculations.
- **Schema:** `python3 scripts/generate_native_schema.py` — PASS; 14 tables, 11 indexes, 10 templates, same v4 Git blob `c712eaa61e9b610b896149cadad91daaa3b0f6b7`.
- **Added Android tests (NOT RUN locally):** `Phase5IntegrationTest` has three cases for end-to-end two-car repository/report/Service Book/reminder consistency; correction on the same day in all three paths and rejected rollback; same-day older completion leaves latest due and snooze intact. Existing Android tests for period boundaries, unknown/zero price, prior purchase allocation and ownership, reminder cycle and archive remain in suite.
- **NOT RUN:** local Kotlin/Robolectric, Android lint/build, signed APK/byte budget, UI/device/head-unit, delivered notifications or rendered PDF (Gradle, Android SDK, Kotlin compiler and ADB unavailable). No CI polling. No full-device acceptance or APK claim.

## Combined Android fixture expectations

| Quantity | Expected |
|---|---:|
| Car A: fuel 20 L + 10 L | 30 L / Rp280000 |
| Weighted price / efficiency / cost per km | Rp9333/L / estimated 10.0 km/L / Rp1000/km |
| Service known total / already paid / new payable | Rp370000 / Rp320000 / Rp50000 (one unpriced item) |
| Car A / B / all known expenses | Rp650000 / Rp50000 / Rp700000 (one incomplete record) |
| Due for two tasks after actual service at 200 km | 300 km / 500 km |
| After deleting last fuel at 300 km | Current 200 km; due reminder ineligible; A expenses Rp550000 |

The part purchase is on its own date, not double-counted in service. Shared fuel/service reading stays; PDF snapshot agrees with selected car/date report, archived expenses remain included. These combined expected values are encoded in Android tests, not reported as executed results.

## Owner acceptance

Install the signed expected `car_buddy_kotlin_test_0.0.5.00_universal_release.apk` over .06 after CI succeeds, without uninstalling or clearing data. Use disposable cars (P52-001–003 in [QAChecklist](QAChecklist.md)), check existing records and a valid earlier same-day correction. Phase 5.3 usability remains gated by owner review; normal backup/update checks stay Phase 5.5; emergency restore not added.
