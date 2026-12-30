# Device diagnostics experiment

Branch `experiment/device-diagnostics` is based on the Flutter .05 / Kotlin lab baseline. It is a device experiment only, not a production update or phase advancement. Both release APKs use the existing signing certificate but distinct application IDs and disabled Android backup. The new IDs also isolate them from the previous Kotlin lab.

| App | Application ID | Entry point |
|---|---|---|
| Existing CarBuddy | `com.carousis.carbuddy` | Do not uninstall or replace |
| Flutter diagnostics | `com.carousis.carbuddy.flutterdiagnostics` | Top-right info button on any main tab |
| Kotlin diagnostics | `com.carousis.carbuddy.kotlindiagnostics` | Device diagnostics button on dashboard |

The native dialog is identical (CI compares its two source copies). It reports current process proportional set size (PSS, KiB/MiB), process ID/age, and elapsed process-start-to-first-UI-signal milliseconds. `Debug.getMemoryInfo` samples before creating the dialog. `Process.getStartElapsedRealtime` and `SystemClock.elapsedRealtime` share the same monotonic clock. The Flutter signal is its first UI displayed callback; native Android uses its first draw callback, which precedes presentation. These are approximate, framework-specific first-frame timings, not external tap-to-display measurements nor guaranteed data-ready times. The first sample is held for the life of each process; reopening the dialog samples RAM again without changing the startup measurement. No permissions, network, dependencies or production database changes.

## Device test (no ADB)

1. Install both diagnostic APKs alongside existing CarBuddy. Confirm three launcher entries are present. Flutter diagnostic data starts separately; create comparable synthetic cars/schedules (Kotlin lab starts with its Drift v4 fixture). Do not import production data.
2. In Android App info force stop both diagnostic apps if available (otherwise restart head unit and wait for system to settle). Open one from its icon. Wait 30 seconds on dashboard, open diagnostics, record PSS, startup estimate, PID and process age. Close the dialog; repeat after a common interaction (switch vehicles or edit baseline).
3. Force stop the tested app before switching to the other. Repeat 5 times, swapping order and keeping device conditions consistent. If force stop is unavailable and PID/startup does not change, label that sample as a reused process and restart for a fresh one. Report medians and range. Use an external video to compare actual tap-to-ready latency; timing signals are not identical. The Kotlin prototype has less feature coverage, so these are initial observations only.

CI builds both signed APKs and verifies each expected exact application ID, launch activity, signing certificate and 25 MB size cap before uploading. The Flutter build retains ARM64 and bundled SQLite; Kotlin remains ABI-independent. Existing Flutter checks, synthetic fixture validation and Kotlin unit tests/lint remain enabled. No on-device test has been run yet.
