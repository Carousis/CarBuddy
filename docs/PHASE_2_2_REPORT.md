# Phase 2.2 - Maintenance rules and repository

Owner authorized Phase 2.2 after reporting same-APK reinstall success. A-to-B data-retention testing remains unconfirmed.

## Scope

- Ten editable examples seeded via stable IDs with insert-or-ignore on database open, including existing v3 installations. No auto-created vehicle schedules; examples are not manufacturer recommendations. Schema remains v3.
- Schedule and template create/edit and per-vehicle reads; reject writes to archived cars or schedules belonging to another car. Clear stale overrides and snoozes when interval or baseline changes.
- Pure calendar/mileage due calculations with date clamp, status precedence, missing mileage, disabled plans and original versus adjusted due. Latest completion is chosen by date, not insertion order. Stale overrides are ignored.
- Version 0.0.1.00, Android versionCode derived from CI; exact versioned signed APK filename enforced by workflow.
- No new UI, dependencies, permissions, assets or schema changes. Actual completion/service saves, override/snooze editing, notifications, backup and other features are deferred. The maintenance engine is tested through automated tests; owner APK check is upgrade/garage regression only.

## Verification

- Handwritten Dart formatted using standalone Dart 3.14.4; Flutter SDK not installed for this task on owner's PC.
- CI formatting, analyze, tests, signed ARM64 build, certificate/version verification and 25 MB budget: pending.
- Device check pending: install new APK over last permanently signed APK, verify launch and retained synthetic car/odometer data. Do not uninstall if existing data matters.
