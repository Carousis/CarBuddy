# Dual-window Adaptive Fuel Estimation — 0.0.5.07-kotlin

Owner approved 2027-01-01 after Monte Carlo exploration. Preserve the .06 input fields, method selection, schema v9, backup format and manual recalibration. Core app on main; OBD deferred.

## Two estimates, no switching

- Long-term: latest 20 intervals (21 rows) for full-to-full and gauge balance; latest 30 intervals (31 rows) for purchase regression.
- Recent: latest 8 intervals (9 rows) for full-to-full and gauge balance; latest 12 intervals (13 rows) for purchase regression. Same minimum method thresholds as .06, including newest full at most 5 observations old. Each estimate independently selects its method and sample. Neither replaces or averages with the other.
- Home shows both values and confidence alongside monthly costs; Fuel Log shows both methods, samples and confidence plus shared-scale dual-line trend (up to 12 points, reset gap in both). Long-term purchase cost/km keeps its existing meaning. Period filters constrain both estimates and chart; Home uses eligible all-time data up to today.
- Latest 80 eligible records bound anomaly replay and estimate calculations; period spending still includes all rows and never uses derived fuel estimates. No new schema, dependency, background worker, permission or stored derived values.

## Confidence and possible anomaly

- Collecting data when no valid estimate; otherwise Low by default. Medium requires full-to-full or gauge method, ≥400 km, and agreement with other window within 3% or own estimate two entries earlier within 8%.
- High additionally requires full-to-full, ≥600 km, latest fill confirmed full, both agreement and stability, ≥4 independent full-to-full segments within that window, every segment ≥100 km, and every segment efficiency within 8% of their median. Confidence is a qualitative data-quality label, not an accuracy percentage or proof of data completeness.
- Passive hint only: compare observed fuel balance between measured anchors with expected liters from prior long-term estimate (≥6 earlier rows, ≥400 km). Require ≥3 prior residuals in the previous 12 rows; candidate positive shortfall > max(8 L + gauge margin, 40% of expected, 3.5 × median absolute prior residual). Margin = tank capacity / 8 per approximate gauge endpoint, zero for confirmed full. Require next eligible non-stationary measured segment within 5 rows to match frozen baseline within max(3 L + margin, 20% expected); keep confirmed hint for 20 rows including confirmation. Warning lowers available confidence to Low but does not alter the calculated values. A real driving-condition change or omitted fill can be indistinguishable; many missed entries cannot be detected, especially without measured anchors. No automatic recalibration, automatic correction, or notifications.
- Reset Fuel Estimation uses existing shared cutoff and clears both estimates and warning evidence; all history/expense totals retained. Successful restore retains .06 behavior (local cutoff cleared); no change to backup format.

## Verification

- Host: `python -m unittest discover -s test/kotlin_migration -v` — 19/19 PASS including actual SELECT and independent oracle for 11.75 km/L, long/recent divergence and 200 seeded simulated mixed-fill histories (both within 0.15 km/L at final sample, idealized constant consumption with periodic full anchors). Schema generator PASS; no schema changes.
- Android tests cover independent windows/confidence, missing fill with confirmation, recovery and reset, mixed-refill seeded simulation, dual chart values and UI reset. .06 CI run 53089896301 exposed stale dashboard test expecting obsolete .05 ratios (corrected here). Kotlin/Android tests, lint, signed build and real-car accuracy NOT RUN locally (no toolchain). No .07 CI polling. Expected APK: car_buddy_kotlin_test_0.0.5.07_universal_release.apk.
- Prior Monte Carlo research informed the windows and evidence thresholds; final implementation uses two displayed estimates, not the experimental adaptive switching scheme. Randomized host oracle tests calculations only, not production Kotlin or warning accuracy. Real-world accuracy must be assessed by the owner.

---

## Previous .06 implementation (historical)

Owner approved on 2027-01-01: improve accuracy for mixed partial/full fills, optional additional observations, and manual recalibration. Core personal app only on main; OBD development deferred and owner requests removal of feature/obd2 (no OBD-only commits existed at the .05 baseline). No new runtime dependencies, permissions, application ID or signing changes.

## Input and algorithm

- Optional tank capacity in Settings → Car Profile, liters stored as integer mL (1–1000 L). Record/Edit Fuel: optional gauge level **before** filling (Unknown/E/¼/½/¾/F) and checkbox confirming tank filled full **after** filling. Leave unknown if unsure. Never require a full fill or infer missing observations. All purchases still count toward expense totals.
- Prefer full-to-full: use earliest/latest confirmed full among latest 21 rows, newest full at most 5 intervals old, at least 50 km apart. Exclude first purchase; divide distance by all subsequent liters in span, including partial fills. High confidence is heuristic, not guaranteed accuracy.
- Otherwise use fuel balance regression with capacity: in latest 21 rows, accumulate purchased liters S through each event (including unknown gauge entries). For gauge anchor subtract current purchase q and estimated pre-fill tank G×capacity from S; for confirmed full use S−capacity. Fit least-squares slope liters/km against relative odometer, invert to km/L. Require ≥5 anchors spanning ≥400 km; medium confidence.
- Otherwise regress cumulative purchases against mileage across latest 31 rows. Require ≥6 observations, ≥500 km and ≥45 L after baseline. Low confidence; variable tank levels and omissions may distort result. No valid finite positive slope → collecting data; no invented numbers.
- Display km/L to 2 decimals. IDR/km represents purchased cost over selected span (excluding first purchase), not metered engine consumption. Home uses latest eligible rows; Fuel Log period constrains both estimate and chart. Up to 12 chart points; bounded accumulator, no unbounded list. Latest reset separates historical and current trend with a blank point; older historical points are recomputed, not persisted snapshots. Only latest reset boundary is retained.
- Confidence is method/sample quality, **not** a measured accuracy percentage. Actual gauge shape, parking slope, omissions, fuel slosh and changing driving conditions limit accuracy. Previously simulated target 11.75 km/L is not a guaranteed real-car result.

## Recalibration and persistence

Confirm Reset Fuel Estimation if a fill was missed. Same device-local date/time cutoff as .05, first later eligible entry becomes baseline and estimator waits for method thresholds. Older/backdated entries and corrections remain expense/history data but cannot affect new estimate. Successful restore clears local cutoff as before; reset again if needed. No purchase deletion or retroactive invented fuel. Editing tank capacity recomputes estimates; historical actual tank capacity is not tracked.

Additive native SQLite v8→v9: nullable vehicles.fuel_tank_capacity_ml, nullable fuel_records.fuel_level_before_percent and filled_full default 0 (not asserted). Existing rows remain identical, no backfill. New backups v1/schema v9, old v1/schema v8 accepted only after verifying its exact schema and integrity, then migrated in staged copy and revalidated before restore. Original archive unchanged; .05 cannot read newly written v9 archives.

## Verification

Host `python -m unittest discover -s test/kotlin_migration -v` — 17/17 PASS: v4–v8 upgrades preserve existing columns/rows, v9 constraints/defaults, actual native SQL and independent estimator oracle (11.75 km/L exact full-to-full, approximate gauge anchors, fallback and missed-fill recovery, reset isolation). Android/Kotlin unit and Robolectric tests updated/added for method selection, thresholds, correction, reset, history and old/new backup restore; NOT RUN locally (no Kotlin compiler, Gradle or Android SDK). No signed APK/actual vehicle accuracy verification; no CI polling. Expected APK car_buddy_kotlin_test_0.0.5.06_universal_release.apk after successful CI.

## Historical .05 scope

# Fuel estimation revision — 0.0.5.05-kotlin

Owner approved a small personal-mode correction before Phase 6.1 on 2027-01-01. Implement on main, sync the same commit to feature/obd2. Baseline 3083783624e6d61acb7c0444677765133ea38c2a. No OBD work, full-tank flag, tank-level input, dependencies, permission, schema, application ID or signing change.

## Calculation

- Latest **10 recorded intervals** at most (11 chronological purchases, same vehicle). The first is a baseline; subtract its liters and cost. Sum subsequent purchased mL and IDR. Divide odometer difference by purchased liters (one decimal, HALF_UP); divide interval cost by km (whole IDR, HALF_UP). This weights by actual combined distance/volume, not the arithmetic mean of individual km/L. Stationary refills contribute their volume and cost; no estimate with less than two eligible entries or zero/invalid distance. No guessed missing purchase, tank state or actual engine consumption.
- Fuel Log purchase totals, weighted price/L, history and expense report still include **all** records in selected period. Fuel Log rolling estimate and chart are within selected period; use All time for a continuous latest window across months. Chart each point uses the same rolling algorithm, up to 12 points; bounded 22 samples, not per-fill ratio. Home displays latest rolling estimate across recorded dates up to today, independent of month expense totals, with confidence label. Home reads at most 11 eligible rows.
- Sample confidence is an explicit heuristic, not measured accuracy: Insufficient if no valid estimate; Low for other valid samples; Medium with at least 3 intervals and 50 L; High with at least 6 intervals and 150 L. These thresholds are owner-verifiable defaults, not calibrated probabilities. Fuel Log shows interval count, distance, liters and text explaining tank-level and unrecorded-fill uncertainty. High confidence cannot establish data completeness.
- Missing fill raises apparent km/L if distance is recorded but liters aren't. Example constant true 10 km/L with ten 200 km/20 L intervals; one missed 20 L purchase leads to one 400 km/20 L recorded interval and estimate 11.0 km/L. After ten new normal recorded intervals the affected interval leaves the window and result returns to 10.0. Actual driving conditions or changing tank level may prevent exact recovery.

## Reset Fuel Estimation

Confirmation action in Fuel Log for the active profile. Saved device-local per-vehicle cutoff in SharedPreferences (calendar date and creation timestamp); no deletion or alteration of existing mileage, purchases, costs or expense totals. Old entries and later records backdated before the reset date remain part of spending but not the new estimate. First eligible fill after reset is the new baseline; a second usable fill can produce an estimate. Edits to existing excluded rows preserve original creation timestamp. New entries made in the same second as reset receive a creation timestamp at least one second beyond the cutoff, preserving eligibility. Reset persists across ordinary restart/update. This is local display state, not portable backup content: successful restore clears local estimate cutoffs to avoid stale state on restored history; original v1/schema v8 backup format unchanged. If restored history contains a known missed fill, reset again. No background process, automatic data fabrication or confidence percentage.

## Verification

- Host: `python -m unittest discover -s test/kotlin_migration -v` — 15/15 PASS. Two new tests run actual native SELECTs on a disposable SQLite fixture and an independent Python arithmetic oracle: bounded omitted-fill recovery and reset date/time/vehicle restriction, preserved all-period totals and foreign keys. Existing 13 tests still pass. These are not execution of production Kotlin arithmetic or Android preferences.
- Schema generator PASS; v4 asset blob c712eaa61e9b610b896149cadad91daaa3b0f6b7 unchanged; all four migrations unchanged. Package and signing unchanged.
- Kotlin tests added/updated: weighted average, thresholds, window rollover/recovery, trend alignment, zero-distance/invalid and excluded-row behavior, persistent reset, same-second insertion, edited/backdated history, independent vehicle, UI cancel/confirm and backup restore clearing device-local cutoff. Android SDK, Gradle, Kotlin compiler and ADB unavailable locally, so actual Kotlin unit/Robolectric execution, lint/build/signed APK and physical accuracy NOT RUN. Prior baseline tests are not proof for this change. No CI polling.
- Expected signed APK: car_buddy_kotlin_test_0.0.5.05_universal_release.apk (after successful CI). Install in place; verify Fuel Log data/expenses preserved and optionally test reset on disposable data. No OBD implementation or start of Phase 6.1.
