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

Later checkpoints require owner review. No Firebase/server, dependencies, exact alarms, continuous background service, notification history, live OBD, new expense/fuel/tax functionality or backup implementation.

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

No claim of successful signed build or device behavior until verified.
