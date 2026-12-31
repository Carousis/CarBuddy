# Phase 2.6 — Notification & Snooze

Owner accepted 0.0.2.05 on phone and authorized Phase 2.6 on 2026-12-31. Native Kotlin/Android Views, offline only, simple code; retain package ID, signing and SQLite v5. Use test data until backup/recovery is verified.

## Scope and checkpoints

| Build | Scope |
|---|---|
| .06 | Native notification channels, permission, local preference UI and explicit test notification |
| .07 | Date/mileage maintenance and optional odometer update reminders, inexact scheduling and reconciliation |
| .08 | Per-schedule cycle-bound snooze and cancel snooze |
| .09 | Grouping per vehicle, maintenance deep links, reboot/time changes and edge cases |
| .10 | Final regression, device acceptance and documentation |

Owner confirmed .06 installed and safe on phone; explicitly authorized .07 and .08 together. Deliver a combined .08 APK; separate .07 artifact is not required. Owner later authorized .09 while .08 phone testing was pending; owner subsequently reported both .08 and .09 safe on phone and authorized .10 on 2026-12-31. No Firebase/server, dependencies, exact alarms, continuous background service, notification history, live OBD, new expense/fuel/tax functionality or backup implementation.

## .06 implemented behavior

Settings → Notifications: master switch off by default (explicit opt-in); request POST_NOTIFICATIONS on Android 13+ only on enabling. On older Android use existing system notification settings. Two native channels (maintenance and odometer). Display permission/channel status, link to Android notification settings if blocked, refresh on return. Denial does not prevent use of any other app feature. A user-initiated test notification replaces the previous test, opens CarBuddy when tapped and is removed when master is disabled. It contains no private vehicle data. No automatic reminders in this checkpoint; screen explains this clearly.

Global preferences saved locally in private SharedPreferences (reminder_settings):
- Upcoming, due, overdue switches default on; notification-only lead 7 days / 500 km; overdue repeat 7 days; configurable choices.
- Reminder time 08:00 local; editable using native time picker.
- Odometer update reminder defaults on when master is enabled; 14 days, configurable to 7/14/30.
- Global lead values are separate from the existing per-schedule dashboard warning thresholds and must not rewrite them. Future notification eligibility uses effective due date/km, the global lead preferences and existing enabled/current-cycle rules. No schedule status changes in .06.
- Master off retains all other settings; test is disabled and canceled. Permission denial retains the user's preference while OS delivery is blocked. Scheduled notifications are not created yet.

## Subsequent behavior

Date reminders work with app backgrounded subject to Android battery restrictions; no exact-time guarantee. Mileage reminder checks actual recorded odometer only. Use date and mileage independently for combined schedules, latest real reading per vehicle, skip archived/disabled/missing-basis cases. Avoid duplicate alerts; reconcile after committed schedule/service/odometer changes and app launch. Overdue repeat is bounded by preference. Odometer stale reminders use last actual update date, no estimates. Future scheduling state and snooze must use existing SQLite cycle/identity rules, preserving original/effective due; cancel or clear snooze on changed/completed cycle. Group per vehicle, no spam, explicit deep link to correct vehicle. Reboot/timezone changes must restore eligibility; retry scheduling failure after successful data commit. No new schema until needed; inspect existing snooze table first.

## Verification .06

Host: python3 -m unittest discover -s test/kotlin_migration -v — 4 passed; python3 scripts/generate_native_schema.py — 14 tables, 11 indexes, 10 templates, byte-identical schema. New Robolectric preference round-trip, validation, channel creation, master-off, replacement and cancellation tests added; Android SDK/Gradle not available locally. Android tests, lint, signed build, size/delta and owner phone test pending. No CI polling. No new packaged artwork, runtime dependencies or native libraries; existing 25 MB limit and ZIP level 6 unchanged.

Expected APK: car_buddy_kotlin_test_0.0.2.06_universal_release.apk. [Native CI](https://github.com/Carousis/CarBuddy/actions/workflows/kotlin-prototype.yml?query=branch%3Amigration%2Fkotlin-native).

Phone checklist (install over .05, do not uninstall):
1. Existing vehicles, readings, schedules and service history still available; ordinary Home/Garage/Maintenance unaffected.
2. Settings → Notifications: default off, enable. Android 13+ permission appears only upon enabling. Allow → Send test notification; inspect notification shade, tap notification and verify CarBuddy opens. Repeated test replaces earlier test.
3. Disable master: test notification disappears; previous individual settings retained when re-enabled. Change lead times, repeat, time and odometer options; restart app and verify persistence.
4. Revoke/deny Android notification permission (or block channel); no crash, clear blocked status, Android settings link works, no test sent; allow again and verify return refreshes. On API 24–32 no runtime permission dialog.
5. Light/dark, landscape and airplane mode; confirm settings usable. No real scheduled reminders expected until .07.

No claim of successful signed build or device behavior until verified. Owner subsequently reported .06 phone acceptance; CI details were not independently checked.

## .07/.08 combined implementation — 0.0.2.08

- AlarmManager schedules one inexact daily RTC_WAKEUP alarm at the user's local reminder time using setAndAllowWhileIdle; an explicit non-exported receiver performs short serialized reconciliation and schedules the next local day before reading database state. No exact alarm, foreground service, per-minute polling or new permission. Date and stale odometer alerts wait until the configured local time; app resume can catch up after it. Mileage threshold crossings are eligible immediately after an actual reading is committed; overdue repeats wait for the configured time and repeat interval.
- Store invokes reconciliation after successful vehicle/reading/maintenance/service transactions (including corrections, deletes, archive and disable); settings changes and app resume/permission return trigger the same serialized operation. SQLite read snapshot uses existing effective due calculation for all non-archived vehicles with real latest mileage. Global notification leads do not rewrite dashboard thresholds; combined schedules use the strongest known date/km status. Respect per-stage toggles, master and OS/channel permission.
- One stable tagged automatic notification per maintenance task or stale odometer vehicle. Delivery metadata (cycle/threshold identity and local notification date) in private reminder_delivery preferences; dismissal does not reset deduplication. Upcoming/Due once per eligible stage/cycle; Overdue repeats after configured calendar days, odometer stale episode repeats after configured odometer interval. Cancel obsolete notifications and remove delivery metadata when no longer eligible (including snooze, completion, disabled/archived, threshold change, master off or permission blocked). A change in eligibility can produce a fresh notification; no notification history UI. Notifications currently open CarBuddy; per-vehicle grouping and targeted deep link are .09.
- .08 Maintenance detail → Snooze reminders → Tomorrow / 3 / 7 / 14 / 30 days / Custom date. Date must be future; snoozed_until is UTC seconds for the selected local date at the configured reminder time. Repository validates vehicle, enabled state and captured cycle; existing maintenance_snoozes table stores the latest completion event ID (NULL for initial cycle). Display active snooze in list/detail; Change snooze or Cancel snooze available. Only reminders are suppressed; original/effective dates/km/status and history remain unchanged. Existing cycle cleanup on completion/correction, interval/basis changes or disable clears the snooze; expired or mismatched snoozes are ignored. Older unrelated completions preserve the latest cycle. Cancellation/expiry resumes ordinary eligibility; after expiry next daily alarm/app resume evaluates again.
- No SQLite migration, runtime dependencies or new assets. OS delays (Doze/battery saver), reboot/force-stop until app launch, and timezone/clock changes before next app resume are limitations; reboot/time-change automatic recovery is .09. Delivery state is not backup/restore (Phase 5). Device notification behavior requires testing.

## Verification .07/.08

Host: python3 -m unittest discover -s test/kotlin_migration -v — 4 passed; python3 scripts/generate_native_schema.py — 14 tables, 11 indexes, 10 templates; schema-v4.sql byte-identical. Android SDK/Gradle absent locally; Android unit/repository/Robolectric tests and lint/build require CI. New tests cover date/mileage lead separation, combined priority, missing/disabled/archived/snoozed cases, repeat/deduplication and local daily timing, stale odometer, real repository snooze/cancel/expiry/cycle cleanup and callback-on-success, scheduler reconciliation after completed/snoozed/canceled tasks and master disable. Subsequent owner-requested one-time verification: [run 52913073612](https://github.com/Carousis/CarBuddy/actions/runs/52913073612) passed Android tests, lint and signed build. Owner subsequently reported .08 safe on phone; individual checklist outcomes not recorded. No CI polling.

Expected APK: car_buddy_kotlin_test_0.0.2.08_universal_release.apk. [Native CI](https://github.com/Carousis/CarBuddy/actions/workflows/kotlin-prototype.yml?query=branch%3Amigration%2Fkotlin-native).

Phone checklist (install over .06 without uninstall; synthetic data):
1. Confirm existing vehicles, service history, schedules and .06 settings persist. Enable notifications, grant Android permission and choose a reminder time a few minutes ahead. Set a date-only schedule due today and a stale odometer record in a test car; leave app in background and wait for inexact notification; may be delayed by Android.
2. Create a mileage schedule and enter an actual odometer reading crossing upcoming/due/overdue thresholds. Confirm immediate eligible notification, different status replaces old tag, no duplicate from repeated resume. Disable a stage/channel and verify it is suppressed. Change or complete a task and verify stale notification disappears. Archive the test car (only test data) and verify notifications removed.
3. Open due/overdue maintenance detail; choose Snooze reminders → Tomorrow; verify list/detail still show unchanged due/status plus snooze date, notification disappears. Restart app and verify snooze persists. Change snooze to a custom future date, cancel it and verify normal eligibility returns.
4. Snooze one of two tasks; verify unrelated task still eligible. Complete/correct latest service or edit interval/disable the snoozed task; check old snooze removed. Repeat overdue and stale odometer intervals across days; no duplicate on app resume.
5. Master off cancels automatic notifications and alarm; app stays usable if permission denied or revoked. Re-enable and verify eligibility rebuilt. Grouping/reboot/time-change and deep links are still .09.

## .09 implementation — 0.0.2.09

- Owner explicitly authorized implementation while .08 phone testing is pending. Android native groups use stable vehicle IDs, one summary per vehicle and individual task/odometer children. Each reconciliation alerts at most once per vehicle for newly eligible deliveries (subject to channel/system settings); changes to visible existing children/summaries are quiet. Reconciliation removes obsolete groups, respects permission/channel/master switches and preserves deduplication even when a child has been dismissed. Existing visible .08 alerts are rebound on reconciliation without a fresh alert.
- Explicit immutable PendingIntents have distinct route data (vehicle and schedule IDs). A maintenance child opens its schedule; a stale-odometer child opens the actual reading form for that vehicle; multi-child summary opens Maintenance for that vehicle. A single-child summary opens that child. Works on cold launch and existing Activity. Verify the non-archived vehicle and same-vehicle schedule before navigating; a missing schedule falls back to that vehicle's Maintenance list, missing/archived vehicle is rejected. If a form is open, ask before discarding it. No new exported deep-link component.
- Receive BOOT_COMPLETED, TIME_SET, TIMEZONE_CHANGED and MY_PACKAGE_REPLACED through the existing non-exported receiver. Normal RECEIVE_BOOT_COMPLETED permission; no runtime prompt. Reinstall the one local daily inexact alarm and reconcile after each event; no polling/service and no exact alarm. A stored delivery date in the future after a backward clock correction is normalized to today for the same identity. Already-delivered alerts need not reappear after reboot; do not reset deduplication. Snoozes retain their stored UTC expiration even if time zone changes.
- Boot recovery is after normal Android boot/unlock; OS restrictions can delay background delivery. Force-stop can prevent broadcasts/alarms until manually launching the app again. Real device tests are required. No schema, dependencies, assets, app ID or signing change.

### .09 verification

Host SQLite migration tests and generated schema validation: passed (4 tests, byte-identical schema). Added Robolectric tests for isolated vehicle groups, individual/summary route, dismissed-child deduplication, archive cleanup, accepted system events, backward-clock delivery metadata and cold/warm cross-vehicle routes. Android SDK/Gradle unavailable locally; .09 unit tests/lint/build and signed APK size pending CI, no polling.

Expected APK: car_buddy_kotlin_test_0.0.2.09_universal_release.apk. Install over .08 without uninstalling, use synthetic data.

1. Repeat .08 checklist. Enable notifications; create two immediately eligible tasks on vehicle A and one on B; expect two vehicle groups with independent children. Check no duplicates on repeated resume, snooze or complete one task and confirm only its child is removed. Dismiss a child then resume; it should not reappear until a normal new delivery is eligible.
2. While B is active, tap A's schedule notification (cold and warm launch): correct vehicle and task detail. Tap A's multi-task summary: correct Maintenance list. Stale odometer child opens blank actual reading for its car. Test a stale link to an archived car or removed task if possible; no cross-car edits. Open an unsaved form, tap a reminder, choose Keep editing; draft remains. Open reminder only after explicit confirmation.
3. Set a reminder time shortly ahead with a date-only task eligible and not yet delivered; reboot, unlock, and leave app closed without force-stopping it. Verify background alert eventually arrives. Repeat with changed time zone/manual clock and test device time restored afterwards; next alarm follows current local configured time, no same-cycle duplicate. Test a future reminder, rather than expecting an already delivered notification to be replayed after reboot.
4. Disable master or block one channel; confirm applicable groups/children removed after reconciliation and core features remain usable. Repeat offline. Owner subsequently reported .09 safe on phone; individual checklist outcomes not recorded. .10 authorized.

## .10 — final regression and stabilization

Owner tested .08/.09 on phone and reported both safe; authorized .10 on 2026-12-31. Keep runtime change minimal: reconciliation now cancels the test notification when master is off or maintenance channel is blocked, even without going through the settings screen. No changes to business logic, SQLite schema, permissions, dependencies, app ID, signing or assets.

Added automated regression for single alarm replacement, zone/clock rescheduling, alarm cancellation and test cleanup on master off or blocked app notifications, retained preference settings, local DST and midnight/year boundary. Existing native rules/repository/Robolectric suites remain active. Host SQLite migration/snapshot checks 4/4 passed, generated schema identical; Android SDK/Gradle absent locally, so .10 test/lint/build and APK size remain pending CI, no polling.

**Canonical QA checklist:** [QAChecklist.md](QAChecklist.md), including every current native feature (foundation, garage/photos/odometer, maintenance, Quick Complete, service history, notifications), smoke/regression steps, future cases and run record. Previous phase checklists retained as historical context. General phone approval is not per-case evidence.

Expected APK: car_buddy_kotlin_test_0.0.2.10_universal_release.apk. Install over .09 without uninstalling. Run QA smoke and applicable regression with synthetic test data, especially existing data retention, test cleanup, one alarm, grouping, deep links, permission/reboot/timezone and prior service/mileage flows. Android background timing inexact; force-stop needs manual recovery launch; no backup/restore yet. Owner subsequently reported .10 safe and authorized Phase 3 on 2026-12-31. Individual device test results and CI were not reported; historical .10 scope remains unchanged.
