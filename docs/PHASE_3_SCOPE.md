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

Ship .00–.02 as one signed .02 candidate (no separate .00/.01 APKs). Ship .03–.05 as the second separately committed .05 candidate at owner's request; .02 separate acceptance not reported. No CI polling.

## .02 scope
Expenses hub → Fuel Log / Manual Expenses. Garage opens each vehicle's own logs including archived read-only. Both histories are paged (20 per page); date defaults to local today; full-page native editors with fixed Save/Cancel and dirty Back/discard; in-memory rotation only, committed data persist. No new runtime dependencies, permissions, package, certificate or background worker.

Fuel: mandatory actual date/km (blank on create), editable type (defaults to last chronological fuel type or vehicle preference), decimal liters up to 3 digits after decimal, whole IDR total, optional notes, automatic rounded price/liter. No full/partial flag. Save and correction/delete atomic, exact date/km observations reused, manual/shared observations retained and only unused fuel/service-owned observations removed. Manual reading directly linked to fuel cannot be edited/deleted. Same-car chronology checked; new reading updates mileage reminders after commit. No automatic OBD mileage. Fuel statistics for All time, This month, Last month, This year share filters with history. Sum purchased volume and cost, weighted price/L; approximate km/L and IDR/km use distance and purchases after first entry through last, requiring positive distance/volume and >=2 entries; insufficient data otherwise. No tank-level inference or chart dependency.

Manual expense: car, local date, category, description, whole IDR amount (0 valid), optional notes; no odometer. Initial categories Parking, Toll, Car Wash, Spare Parts, Accessories, Insurance, Other. Pick existing or type a new reusable shared category; ASCII case-insensitive uniqueness, trim whitespace. Category creation and record save atomic; no rename/delete of shared categories. Expenses are separate source rows, not a duplicated unified ledger; linking to services is deferred 3.5. Users must avoid entering the same cost twice in .02; no unified total displayed yet.

## Verification .02
- Host: python3 -m unittest discover -s test/kotlin_migration -v — 7 tests passed, covering v4→v5, v5→v6, v6→v7, constraints, transaction rollback and WAL snapshot.
- Generated v4 SQL identical: 14 baseline tables, 11 baseline indexes, 10 templates; v6 adds fuel table + two indexes; v7 adds two expense tables + two indexes and seven categories.
- Kotlin/Robolectric tests added for CRUD, backdated corrections, rollback/shared mileage, fuel reminder eligibility, stats, period boundaries, manual expenses and form guard; **not run** (no Gradle/Android SDK/ADB).
- CI workflow configured for signed car_buddy_kotlin_test_0.0.3.02_universal_release.apk, unchanged 25 MB budget; tests/lint/build/APK bytes and owner device acceptance pending. See QAChecklist.md. No polling.
- Install over .10 in place; use synthetic data only until backup/restore now in Phase 4. No phase 3.4 features in .02.

## .05 scope (3.4–3.6 combined)
- All Expenses read model queries fuel, payable service items, and manual expenses directly. Filter one car/all (including archived), All time/month/last month/year/custom inclusive dates, Fuel/Service/Manual or specific manual category. Rows page in groups of 20 with source ID drill-down; editing source changes report on return. No ledger copy, vehicle purchase price or tax. No expense for zero-item linked maintenance shortcut; a standalone zero-item service is unknown. Existing zero-item linked service cannot be distinguished from Quick Complete so is omitted; no fabricated cost. Unknown priced lines display known subtotal and total incomplete.
- Additive v7→v8 nullable prior_expense_id FK on service_items, with index. Priced Part line may link to a same-car manual purchase dated on/before service; whole line treated as previously paid, split a partly paid item into separate lines. The sum of rounded linked line subtotals across all services must not exceed purchase amount. Editing service revalidates allocations; reducing purchase amount below allocation, moving purchase date after service or deleting linked purchase blocked with an explicit message. Deleting service frees allocation but retains purchase. Service value / Previously paid / New expense distinct. No inventory/catalog UI, no automated matching.
- Statistics use report filters, source/manual-category breakdown and monthly bars with labeled known costs (latest 12 months with entries when longer); no chart dependency or empty-month fabrication. Home shows current month's known expense and estimated fuel efficiency, shortcut to report. Report materializes selected source records for aggregation and pages only UI; very large histories need performance testing. Service part picker lists same-car manual purchases.
- Version 0.0.3.05-kotlin, sequential native v4/v5/v6/v7 upgrades to v8; unchanged package/signing, 25 MB gate, no new permissions/runtime dependencies.
- Host 8 SQLite tests passed, including v7→v8 preservation, nullable link FK, linked delete protection and independent purchase retention, plus existing regression; generated v4 schema identical. Kotlin/Robolectric report, allocation, date/car/category, drill-down and UI tests added but NOT RUN (no SDK/Gradle/ADB). CI and phone .02/.05 acceptance pending at implementation, APK bytes/delta unknown, no polling.
- Owner subsequently reported .05 installed and safe on phone; separate .02 acceptance and individual device cases not reported.

## .06 scope (3.7 final regression)
- Owner authorized final regression on 2026-12-31. No new runtime feature or behavior: version/artifact bump only, SQLite v8 unchanged, no new dependencies/permissions/assets/signing changes.
- On .05 baseline commit `29e76166bd228b509988a7f109247be2208d4e97`, verified 41 local file blobs against GitHub including changed files, schema/migrations and host tests. Host SQL regression: 10 tests passed (8 existing + 2 new direct upgrade/late-failure rollback tests). v4 schema regenerated byte-identically.
- Android Gradle/SDK/ADB absent, so native tests, lint, signed APK/size and real-device regression/performance NOT RUN; CI workflow runs after push, no polling. No measured performance or full QA pass claimed. Report still materializes selected records; test large history on target.
- Install .06 over .05 without uninstall, use synthetic data and record actual individual QA results. Final acceptance remains pending; no Phase 4 implementation until expressly approved. Future roadmap reordered: 4 Quick Tools/utilities/backup, 5 core finalization, 6 OBD2, 7 deferred tax/workshop.

Owner subsequently reported .06 installed and safe on phone on 2027-01-01 and authorized Phase 4.1. No individual device cases or independent CI results were supplied; preserve the QA limitations above.
