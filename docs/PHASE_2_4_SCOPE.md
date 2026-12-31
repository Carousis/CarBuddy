# Phase 2.4 — Quick Complete (0.0.2.00)

Owner authorized 2026-12-31 after accepting Kotlin .13 on phone. Flutter migration scope is complete by source review, with remaining device verification limits. Backup/restore stays Phase 5; no persisted drafts (short forms can be re-entered after process death). Use test data until recovery is verified. Do not poll CI.

## Scope

- From an enabled maintenance schedule detail, complete one actual task. Show captured car and task, editable date defaulting to today, blank actual odometer (last recorded for reference), optional notes, and preview of the next regular interval from this completion. Historical mileage may be unknown; never substitute the last reading. A historical completion may not become the latest.
- Save a simple service record and linked maintenance event; if actual mileage is known, reuse the exact same-date/km reading when available or insert a validated service reading. No cost item, fabricated cost, invoice or expense. All related writes and cycle reconciliation in one SQLite transaction.
- Show chronological completion history (latest first); allow correction and confirmed removal of a simple single-task completion created in this workflow. Do not modify shared/complex service records. Preserve unrelated/manual readings; only remove an orphan service reading if safe. Recalculate current mileage and due status from saved history, with initial basis fallback only when there are no actual completions. Clear obsolete adjustment/snooze when latest basis changes; preserve active cycle on unrelated historical changes.
- Keep native Views, UiStyle, existing v4 schema, signing and isolated package ID. No new runtime dependencies, permissions, background service, draft persistence, multi-task invoice, expense, attachment, notification, Quick Tools or Phase 2.5 work.

## Acceptance

Test create, cancel, identical mileage reuse, blank mileage, historical insertion, wrong car, archived/disabled schedule, invalid date/km, duplicate and atomic failure, latest vs older history, correction/removal, shared/manual reading retention, and cycle recomputation. Verify update .13 → .00 without uninstalling, Home/odometer/maintenance/history refresh, restart, rotation and normal dirty-form guards. Android CI checks existing tests/lint/signing/size; no polling. Owner phone acceptance required before any next phase.
