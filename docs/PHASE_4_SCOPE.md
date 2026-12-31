# Phase 4 — Quick Tools & Utilities

Owner reported 0.0.3.06 installed and safe on phone on 2027-01-01 and authorized Phase 4.1. General phone acceptance only; individual QA cases and independent CI results were not reported. No CI polling.

| Step | Version | Scope |
|---|---|---|
| 4.1 | 0.0.4.00 | Quick Tools and Inclinometer (authorized and implemented; acceptance pending) |
| 4.1 revision | 0.0.4.01 | Animated artificial horizon (authorized; acceptance pending) |
| 4.2 | 0.0.4.02 | Local backup (planned) |
| 4.3 | 0.0.4.03 | Validated atomic restore (planned) |
| 4.4 | 0.0.4.04 | Local PDF service book (planned) |
| 4.5 | 0.0.4.05 | Final regression (planned) |

## 4.1 behavior
- Home Quick Tools card with Inclinometer, independent of vehicle selection. Native gravity sensor preferred; fallback to accelerometer with low-pass filtering. If neither is available, visible muted action disabled, message “Required sensor not available on this device.” No subscription on Home.
- Dedicated scrollable screen, same theme, Back returns to Home. Pitch and roll are device-relative degrees, positive towards the raised screen-top/right. Uncalibrated reference is horizontal (screen facing up); for mounted phone/head unit, zero at stationary position. Calibration creates a local reference plane, cannot reliably measure a degenerate orientation, reset returns horizontal. Calibration is in-memory only, resets on reopen and rotation/recreation; recalibrate after rotating. No vehicle safety/rollover guidance; acceleration, vibration and mounting affect estimates. No maximum-angle logging.
- Register listener only on Activity resume; unregister and remove stale callback on pause. Registration failure clear message, no fake values. Until valid sample or after invalid/stale (~2 s without event) values show dashes; calibration disabled. No background sensor service.
- No new permissions, dependency, asset, schema or signing/application ID changes. SQLite remains v8. Backup/restore, PDF, all other tools and OBD out of scope.

## Verification
- Baseline `af3b3d2b62ba71b09a57f044e2ea2f150951a222`: checked 31 relevant local file blobs against remote. Ten host SQLite tests passed; generated v4 schema identical (14 tables, 11 indexes, 10 templates).
- Added pure Kotlin known-angle/rotation/mounted-reference/invalid tests and Robolectric sensor-absent/present, registration failure and foreground lifecycle tests. NOT RUN because Gradle, Android SDK, Kotlin compiler and ADB unavailable. Signed APK, lint, actual device tilt, RAM/startup and size/delta not verified. CI configured with existing 25 MB budget and stable signing; no polling.
- See QAChecklist.md CLN-001–005 and all applicable prior regression. Install .00 over .06 without uninstall after artifact available. Use synthetic data until backup and restore verified. Do not begin 4.2 without owner approval.

## 4.1 animated revision (.01)
- Owner requested an animated artificial-horizon ball and approved the prototype on 2027-01-01. Separate .00 installation/acceptance and CI outcomes were not reported. This is a UI revision, not Phase 4.2; subsequent micro versions shift by one.
- One native Canvas View, blue sky/brown ground, pitch ladder, roll ticks and fixed reference marker; no images, animation library, permission or dependency. Positive top-raised pitch moves horizon down; positive right-raised roll slopes horizon down to the right, consistent with the existing measurement sign convention (corrects the mockup's inverse roll transform). Visual pitch saturates at ±90°; numeric device-angle readings remain unchanged. No safety/rollover claim.
- Smooth toward latest valid sample at nominal 34 ms motion steps (target ~29 FPS, not measured). Cancel when settled, stale/invalid, paused/detached; no self-running animation outside the foreground screen. First sample and calibration/reset snap to measured reference, angular wrap avoids false movement. Neutral dial “No reading” when data unavailable. No change to SensorManager acquisition or calibration rules. Adaptive dial size; side-by-side numeric readouts except on compact/large-font screens.
- Verified 27 local files against .00 baseline `8953ab5be2a149e6863e503e31f1d66c79d226bf`. Ten host SQLite tests pass; generated v4 schema identical. Added smoothing/settle/wrap and simulated UI animation/stale/pause/calibration tests; Kotlin/Robolectric, lint, APK, physical visual direction/FPS/performance NOT RUN (no SDK/Gradle/Kotlin compiler/ADB). No polling CI.
- Expected artifact car_buddy_kotlin_test_0.0.4.01_universal_release.apk. Test in-place over .00 or .06, no uninstall. See CLN-001–007 and prior regression. Phase 4.2 remains gated.
