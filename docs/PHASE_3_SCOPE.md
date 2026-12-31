# Native Phase 3 — Fuel & Expense

Owner reported 0.0.2.10 safe and approved Phase 3 planning, then explicitly authorized implementation through 3.3 together on 2026-12-31. No individual .10 phone case results or Android CI inspection were reported. Owner subsequently authorized 3.4–3.6 together while testing .02; final regression remains a separate checkpoint.

| Step | Version | Scope / status |
|---|---|---|
| 3.1 | .00 | Fuel CRUD, actual odometer, native v6 |
| 3.2 | .01 | Fuel history and period statistics |
| 3.3 | .02 | Manual expenses, reusable custom categories, native v7 |
| 3.4 | .03 | Unified expense query, drill-down and filters |
| 3.5 | .04 | Previously paid part links, no duplicate expense |
| 3.6 | .05 | Expense statistics and Home integration |
| 3.7 | .06 | Final regression, performance and owner acceptance |

Ship .00–.02 as one signed .02 candidate (no separate .00/.01 APKs). .03–.05 will be a second separately committed candidate at owner's request. No CI polling.

## .02 scope
Expenses hub → Fuel Log / Manual Expenses. Garage opens each vehicle's own logs including archived read-only. Both histories are paged (20 per page); date defaults to local today; full-page native editors with fixed Save/Cancel and dirty Back/discard; in-memory rotation only, committed data persist. No new runtime dependencies, permissions, package, certificate or background worker.

Fuel: mandatory actual date/km (blank on create), editable type (defaults to last chronological fuel type or vehicle preference), decimal liters up to 3 digits after decimal, whole IDR total, optional notes, automatic rounded price/liter. No full/partial flag. Save and correction/delete atomic, exact date/km observations reused, manual/shared observations retained and only unused fuel/service-owned observations removed. Manual reading directly linked to fuel cannot be edited/deleted. Same-car chronology checked; new reading updates mileage reminders after commit. No automatic OBD mileage. Fuel statistics for All time, This month, Last month, This year share filters with history. Sum purchased volume and cost, weighted price/L; approximate km/L and IDR/km use distance and purchases after first entry through last, requiring positive distance/volume and >=2 entries; insufficient data otherwise. No tank-level inference or chart dependency.

Manual expense: car, local date, category, description, whole IDR amount (0 valid), optional notes; no odometer. Initial categories Parking, Toll, Car Wash, Spare Parts, Accessories, Insurance, Other. Pick existing or type a new reusable shared category; ASCII case-insensitive uniqueness, trim whitespace. Category creation and record save atomic; no rename/delete of shared categories. Expenses are separate source rows, not a duplicated unified ledger; linking to services is deferred 3.5. Users must avoid entering the same cost twice in .02; no unified total displayed yet.

## Verification .02
- Host: python3 -m unittest discover -s test/kotlin_migration -v — 7 tests passed, covering v4→v5, v5→v6, v6→v7, constraints, transaction rollback and WAL snapshot.
- Generated v4 SQL identical: 14 baseline tables, 11 baseline indexes, 10 templates; v6 adds fuel table + two indexes; v7 adds two expense tables + two indexes and seven categories.
- Kotlin/Robolectric tests added for CRUD, backdated corrections, rollback/shared mileage, fuel reminder eligibility, stats, period boundaries, manual expenses and form guard; **not run** (no Gradle/Android SDK/ADB).
- CI workflow configured for signed car_buddy_kotlin_test_0.0.3.02_universal_release.apk, unchanged 25 MB budget; tests/lint/build/APK bytes and owner device acceptance pending. See QAChecklist.md. No polling.
- Install over .10 in place; use synthetic data only until backup/restore in Phase 5. No phase 3.4 features in .02.
