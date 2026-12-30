# Phase 2.2 - Maintenance rules and repository

Owner authorized Phase 2.2 after reporting same-APK reinstall success. Owner subsequently confirmed .01 installs over the older APK without uninstall, no crash and data retained.

## Scope

- Ten editable examples seeded via stable IDs with insert-or-ignore on database open, including existing v3 installations. No auto-created vehicle schedules; examples are not manufacturer recommendations. Schema remains v3.
- Schedule and template create/edit and per-vehicle reads; reject writes to archived cars or schedules belonging to another car. Clear stale overrides and snoozes when interval or baseline changes.
- Pure calendar/mileage due calculations with date clamp, status precedence, missing mileage, disabled plans and original versus adjusted due. Latest completion is chosen by date, not insertion order. Stale overrides are ignored.
- Version 0.0.1.00, Android versionCode derived from CI; exact versioned signed APK filename enforced by workflow.
- No new UI, dependencies, permissions, assets or schema changes. Actual completion/service saves, override/snooze editing, notifications, backup and other features are deferred. The maintenance engine is tested through automated tests; owner APK check is upgrade/garage regression only.

## Verification

- Handwritten Dart formatted using standalone Dart 3.14.4; Flutter SDK not installed for this task on owner's PC.
- CI .00 baseline passed 24 tests; signed ARM64 APK measured 20,221,567 bytes, versionCode 2019, certificate stable. .01 owner-device acceptance reported; exact .01 APK size not reverified here.
- Device check accepted by owner for .01: in-place installation, launch and data retention. Do not uninstall if existing data matters.
