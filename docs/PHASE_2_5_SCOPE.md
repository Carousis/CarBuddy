# Phase 2.5 — Flexible Service Invoice

Status: scope discussion only; no implementation authorized. Owner accepted 0.0.2.01 on phone on 2026-12-31. Phase 2.4 complete. CI not independently inspected.

## Approved revision
Use one flexible list of invoice items, not separate mandatory parts and labor sections. Each item has description, category PART / LABOR / COMBINED, quantity (default 1), and optional unit price. Support detailed invoices, aggregated parts, aggregated labor, combined packages and mixed invoices. Do not infer a parts/labor split. Unknown price is null; explicit zero means free. Unknown subtotals remain unknown; show known subtotal and clearly mark incomplete totals, never report unknown as zero. A service record may have no priced items. Maintenance selection is independent of invoice items: a combined package can complete multiple explicitly selected schedules, or none for repairs. Actual odometer is mandatory. Preserve existing Quick Complete records and behavior.

## Proposed remaining scope
Service header: vehicle, date, actual odometer, optional workshop name, receipt number and notes. Create/edit invoice, service history per vehicle, detail, quantity and unit price, automatic totals, selected maintenance completion and next schedule. Use integer minor units for money; verify quantity precision and existing schema before implementation. Reuse existing service records and item tables where possible; avoid duplicate tables. Atomic writes and corrections must preserve shared/manual odometer readings and unrelated maintenance. No runtime dependencies, native Views, simple readable Kotlin, existing signing/application ID, migration preserves .01 data.

Proposed checkpoints: .02 invoice foundation; .03 maintenance integration; .04 history and polish. Pending owner decisions: receipt photos now or later; manual selection versus due suggestions (explicit confirmation required in either case); entry point Home/Maintenance or separate navigation. No inventory, OCR, workshop directory or expense analytics in this scope. Backup/restore Phase 5; no persistent draft recovery. Do not implement until explicitly authorized. Update docs and changelog per checkpoint; do not poll CI.

## Acceptance cases
Detailed, aggregated, combined and mixed invoices; quantity defaults to one; unknown versus zero cost; partial known totals; mandatory actual odometer; no maintenance selected; multiple selected schedules; edit and rollback; per-vehicle isolation; upgrade from .01 without data loss. Owner phone test required.
