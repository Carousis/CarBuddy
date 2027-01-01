# QA — CarBuddy 0.0.5.09 icon refresh

## Verification

- PASS: `python3 -m unittest discover -s test/kotlin_migration -v` (19/19).
- PASS: `python3 scripts/generate_native_schema.py` (14 tables, 11 indexes, 10 templates; unchanged v4 blob).
- PASS: 35 drawable XML parsed, Kotlin drawable references exist, 10 seed IDs mapped to 10 distinct icons and generic fallback verified.
- NOT RUN: Kotlin/Robolectric, Android lint/build, signed APK size, phone/head-unit notification and visual tests (no SDK/Gradle/ADB). CI not polled.

## Device and CI checklist

- [ ] UI-ICON-001: Home — Update odometer, Odometer history, Record Fuel, Record Service, Add Expense, Service History show readable labels/icons; each opens its original flow.
- [ ] UI-ICON-002: Maintenance — Record Service, Service History, Add schedule, Filter, each schedule and both Back buttons have icons. Verify all ten seeded types and a custom schedule, status colors and renamed template association.
- [ ] UI-ICON-003: On narrow portrait, wide/short landscape, larger text, and light/dark themes, compact icon buttons wrap without clipped text; actions remain >=48 dp and reachable. Expenses compact shortcuts remain unchanged.
- [ ] UI-ICON-004: Tools — Inclinometer icon is distinct; if hardware is unsupported the button remains disabled with the existing explanation.
- [ ] UI-ICON-005: Individual maintenance and stale odometer notifications use the matching icon; one-child summary uses its icon, mixed/multi-child summary uses maintenance. Existing visible child rebind is silent; dismissed children stay dismissed; snooze, completion, deduplication and tap routing unchanged. Android may display the group icon until expanded.
- [ ] UI-ICON-006: In-place .08 → .09 upgrade preserves vehicle, odometer, schedules, service, fuel, expenses, settings and backup. Expected artifact: `car_buddy_kotlin_test_0.0.5.09_universal_release.apk`.

Automated tests added/updated: UiStyleTest, PersonalDashboardTest, MaintenanceScreenTest, ReminderRulesTest, ReminderSchedulerTest. Do not mark device cases passed until actually tested.
