# Phase 5.4 — On-demand performance diagnostics (.04)

Owner accepted .03 UI for now and authorized the following diagnostics without ADB on 2027-01-01. Baseline ca0ed8c9eeae6a1b607a76609bb1f517569db3a4. No speculative performance optimization or Phase 5.5 work.

## Implementation

- Settings → Device diagnostics replaces the earlier sample-only dialog. Report process-start-to-first-draw estimate (one sample per process), process PSS KiB, Java used/native allocated heap, device total/available RAM, Android version/model, viewport px/dp/font scale, and active profile table counts only. No vehicle names, values, dates, identifiers or database contents exported. Unavailable PSS/frame metrics are not a performance pass.
- Run benchmark: three sequential rounds of Home, Maintenance, Expenses, Settings and Fuel Log when a profile exists. Uses current active profile read-only; report filters reset to defaults for reproducibility and previous screen state is restored. No fake input/clicks or business writes. Navigation-to-next-draw samples include query/view construction and wait until first draw begins, not actual display presentation. FrameMetrics window listener active only during UI rounds; aggregate observed duration over the current display refresh budget, longest duration, and explicitly separate dropped metric reports. PSS sampled before, after and after each navigation, not a true high-water mark. Back, pause, configuration change, state save and incoming reminder cancel and return to Settings; destroy cancels without rendering. No periodic sampling/background service. Input is blocked during the run except Back; accessibility visibility restored afterward.
- After UI rounds, isolated SQLite file in app cache on worker thread, initialized from existing native schema/migrations using its explicit database handle (never opens Store). Incrementally insert synthetic manual expenses up to 100, 1,000 and 10,000 rows; time insert batch and median of three full ExpenseReport/summary and first-20 ExpenseRepository.history reads at each size. Assert exact count, total and no incomplete cost; close/delete disposable DB in finally. Cancel interrupts the worker; no production DB writes, backup or reminders from fixture. A process kill may leave disposable cache files; OS may clear cache. No disaster recovery added.
- Export report as text/plain through ACTION_CREATE_DOCUMENT, clipboard option if no picker; no storage permission. Report remains in Activity state, not logged/telemetry. No new dependency, permissions, app ID, signing or schema changes. No changes to legacy Flutter diagnostics copy.
- Limitations: no external tap-to-ready/cold launch measurement, warm launch, continuous scrolling or PDF generation time automation; no leak proof or true peak RAM from samples. FrameMetrics can be unsupported or have zero reports. Synthetic SQL workload uses manual expenses (not mixed service/fuel), times include cache effects and are not whole app or device storage throughput benchmarks. Do not claim speed improvement until measured. Existing PDF/lifecycle/manual scrolling checks remain manual.

## Device procedure (parked)

1. Install signed .04 APK over .03, no uninstall. Force stop through Android App info or reboot head unit for fresh process-start sample if possible. Wait consistently after launch (e.g. 30 seconds).
2. Settings → Device diagnostics → Run benchmark. Wait until report dialog appears; no ADB, network, extra permissions or changes to actual car data. The UI navigates automatically; Back stops.
3. Export report → choose local folder/USB if supported by the document picker. If picker missing, use clipboard fallback. Share resulting text manually. Capture phone and head-unit runs separately; repeat 3 times under comparable conditions, including data counts, orientation and font.
4. Reopen Home/Maintenance/Expenses, verify unchanged car and totals. Test cancellation and rotation. Review exported report and actual symptoms before changing code. Do not advance to 5.5 without owner approval.

## Verification

- Host: 13/13 Python SQLite tests PASS, including exact extracted fixture/production query validation at all three sizes. Generated schema-v4.sql blob c712eaa61e9b610b896149cadad91daaa3b0f6b7 unchanged. Host tests do not execute Kotlin/Android runtime or measure device performance.
- Added PerformanceDiagnosticsTest for synthetic DB cleanup/existing-record isolation and diagnostics start/cancel. Not run locally; SDK/Gradle/Kotlin compiler/ADB unavailable. Android compilation/unit tests/lint/signed APK/size/device timing/export not independently verified. No CI polling. See QAChecklist.md P54-001–005.
- Expected car_buddy_kotlin_test_0.0.5.04_universal_release.apk after successful CI.


## CI follow-up — run #44
[Run 53065412618](https://github.com/Carousis/CarBuddy/actions/runs/53065412618): 13 host tests PASS, Android Kotlin production/test compilation completed; 105/106 Android tests PASS, including benchmark start/cancel. Synthetic SQL isolation test failed with ClassCastException at PerformanceDiagnosticsTest.kt:34. Short CI logging omitted the underlying stack. A likely older-API compatibility issue is SQLiteOpenHelper.use requiring AutoCloseable; use the same explicit try/finally close pattern already exercised by BackupArchive, and explicitly close the compiled statement. Initialize disposable schema within a transaction. Enable full test exception format to make any remaining issue actionable. No behavior changes to production data/schema and no version bump. Host 13/13 PASS; Android retest/build/physical measurement not run locally; no CI polling.

## Owner device review and final source audit — 2027-01-01

Owner provided two .04 head-unit diagnostic exports and accepts current practical performance. Static memory/lifecycle audit completed against b7ff907dd998747f69eb71898872c7b750df33ac; no confirmed unbounded memory retention identified. Host 13/13 PASS. See [audit findings and limitations](PHASE_5_4_MEMORY_AUDIT.md). No runtime change or new APK; further profiling not requested. Phase 5.5 remains gated by owner direction.
