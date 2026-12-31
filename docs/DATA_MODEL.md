# Logical data model

This is a logical schema, not executable SQL. Introduce tables/migrations only when needed. All IDs UUID text. Money integer IDR, km integer, mL integer (display liters); quantity decimal/fixed precision with deterministic rounding to integer IDR. Nonnegative amounts/mileage, positive fuel quantities. Calendar dates ISO local date, timestamps UTC; record date defaults today and is editable. Nullable fields mean unknown, not zero. FK constraints and same-vehicle checks; index vehicle+date, frequently queried parent IDs and categories. No independently mutable derived totals, status, current odometer, km/L or due totals. Preserve historical snapshots. Use explicit transactions; no destructive migrations.

## Entities and relations

| Table | Key fields (besides id/metadata as appropriate) |
|---|---|
| app_settings | active_vehicle_id, theme, reminder preferences, units/settings |
| vehicles | brand, model, year, nickname?, plate?, transmission?, engine_capacity?, fuel_type?, photo_path?, purchase_date?, purchase_price?, archived_at? |
| odometer_readings | vehicle_id, reading_km, reading_date, source (manual/service/fuel/maintenance), notes?, stable ordering metadata |
| maintenance_templates | name, suggested time/mileage intervals, example reminder thresholds |
| maintenance_schedules | vehicle_id, name, interval_km?, interval_value?, interval_unit? (day/month/year), initial_date?, initial_km?, thresholds, enabled |
| maintenance_events | schedule_id, service_record_id?, completed_date, odometer_reading_id?, notes |
| maintenance_adjustments | schedule_id, cycle reference (baseline event or initial cycle), original due date/km, adjusted due date/km?, reason?, created_at; separate snooze-until state |
| service_records | vehicle_id, service_date, odometer_reading_id?, workshop_id?, workshop name snapshot?, complaint?, notes? |
| service_items | service_record_id, name snapshot, category, quantity, unit_price?, brand?, part_number?, supplier?, spare_part_id?, prior_expense_id?, notes |
| service_attachments | service_record_id, managed relative path, type, metadata |
| repair_issues | vehicle_id, title, description, identified_date, priority, status, estimated_cost?, target_date?, resolved_date?, service_record_id? |
| spare_parts | name, OEM/part_number?, brand?, alternatives?, last_price?, supplier?, notes? |
| part_compatibilities | spare_part_id, vehicle_id, notes?; unique pair |
| fuel_records | vehicle_id, date, odometer_reading_id, fuel_type, volume_ml, total_price_idr, notes? |
| expense_categories | name, builtin/custom |
| manual_expenses | vehicle_id, date, category_id, description, amount_idr, notes? |
| tax_schedules | vehicle_id, type (annual/five_year), due_date, reminder thresholds, enabled; unique vehicle/type |
| tax_payments | vehicle_id, date, total_amount_idr, notes? |
| tax_payment_items | tax_payment_id, label, amount_idr (optional breakdown; sum matches payment total) |
| tax_payment_schedule_links | tax_payment_id, tax_schedule_id, prior due date, confirmed next due date |
| workshops | name, city/regency, province, address?, map_url?, phone/WhatsApp?, rating?, notes?, archived_at? |
| workshop_categories | name, builtin/custom |
| workshop_category_links | workshop_id, category_id; unique pair |
| notification_state | schedule identity, cycle/threshold identity, platform ID, planned/snoozed metadata as needed |
| report/backup settings | local preferences, format metadata if required |

No full_tank field. No VIN, engine number, STNK or generic document storage. Optional vehicle and receipt photos only. Workshops/catalog shared; all transactional rows scoped to vehicle directly or via parent. Later Phase 6: obd_profiles, diagnostic_sessions, dtc_records, sensor_samples/logs (timestamp, PID, units/value, validity); optional service linkage, local file storage if appropriate; exact schema deferred.

## Key invariants
- Vehicle archive preserves service, expense, tax, and other history and shared directory/catalog; disable its reminders, offer historical reports. No destructive vehicle deletion. Delete shared workshop/category/catalog only when safe or archive/detach reference while retaining snapshot; do not cascade service history. Parent-owned subordinate lines/attachments may cascade with explicit parent deletion. Recalculate linked completion and reading records; never delete unrelated manual readings or independent purchases.
- Manual odometer, fuel and service/maintenance references point to actual observations with same car. Capture once per event when applicable; no double insertion. Current reading selected by chronological reading date with deterministic same-day ordering (request confirmation for ambiguity/inconsistent history). Reject negative readings, warn/block conflicts against surrounding chronological readings and request correction; odometer rollover/replacement is not automatically inferred. When a historical reading is unknown, leave null. Fuel requires actual mileage. Edits/deletes update dependent references safely and recompute current reading.
- Maintenance event selects concrete schedule and optional same-car service. Baseline from latest chronological actual completion, or explicit initial baseline if no event. A missing latest mileage is unknown; do not use older mileage as if current completion happened there. Combined schedule due when either known due threshold reached; show missing basis if applicable. Status order: disabled/not scheduled otherwise overdue after due, due at threshold, due soon within custom lead, up to date before; show original and adjusted due separately. Adjustments are bound to the current cycle; snooze only affects notification. Changes to prior records recompute cycle; stale overrides not silently applied.
- Service cost line vs task completion independent. Service items have captured price/name; use prior_expense_id to represent an already booked purchase of the same car, not another payable cost. For one expense linked to multiple lines, tracked allocations must not exceed that expense's amount; decide exact schema during implementation, enforce at save. Previously paid line shown in service-related cost, excluded from payable service subtotal and unified ledger. If linked expense would be deleted, require unlink/reclassification (or block) to avoid silently losing cost or double counting. A manual purchase and service cost count once at actual recorded payment date; a part not previously logged can be included at service date. Repair estimate excluded.
- Unified Expense Report is a query/view combining service payable lines (service_date), fuel total (date), tax total once (date), manual expenses (date). Stable source IDs/types enable drill-down. Filter by local date range, category, vehicle/all. Tax breakdown not extra expenses; one payment may link both schedules, with explicit confirmed next due dates. Tax edits/deletes reconcile history and reminder; avoid silently overwriting later confirmed due dates.
- Fuel price per liter = total IDR * 1000 / mL, rounded for display. Use weighted average cost/volume. Period fuel estimates only when adequate chronologically ordered valid mileage readings and recorded purchases exist: distance between first and last fuel observations, sum purchases after first observation through last as an approximation, not consumption. Show estimated km/L and IDR/km with positive distance/volume; exclude first observation purchase from interval estimate, keep it in actual period totals. If missing/inconsistent/zero data, show unavailable. No assumption of full tank; tank-level/missing-fill uncertainty remains.
- Keep category custom labels and historical names stable. Use case-insensitive category/location filter where practical. Use optional relative attachment paths, staging on writes and cleanup only when safely unreferenced. No absolute device paths in backups.

## Migration plan
Phase 0: DB framework/settings, migration test infrastructure. Phase 1: vehicles/readings. Phase 2: maintenance, service, repair, parts, attachments; introduce only minimal shared workshop/expense reference support early or add nullable FK via later migration; phase gate does not require future module UI. Phase 3: fuel/manual expense/categories and prior-purchase linking/report. Phase 4: full backup/report preferences. Phase 5: upgrade/recovery verification. Phase 6: diagnostics only. Phase 7: tax/workshops and tax integration into unified report. Store schema versions and export test fixtures; no data loss on updates.

## Implemented schema v2 (Phase 1)
`vehicles` and `odometer_readings` are introduced; `app_settings.active_vehicle_id` is nullable and references `vehicles`. Manual observations have `sequence` for stable same-day ordering, unique `(vehicle_id, reading_date, reading_km)` and an index on `(vehicle_id, reading_date)`. The current reading is derived, never stored on the vehicle. Archive preserves rows and prevents new edits; selection moves to another car or null. Photos use an app-private relative filename, not an external gallery URI. Migration v1→v2 preserves theme settings; snapshots v1 and v2 are checked in.

## Schema v3 (Phase 2.1)
Additive migration from v2 (also supports v1 through v2 steps). No changes to existing vehicle, odometer or settings columns. Eleven tables:
- MaintenanceTemplates: user-editable interval examples; seeding is deferred to Phase 2.2. MaintenanceSchedules copy the interval, baseline and lead thresholds so edits to a template do not rewrite car history.
- MaintenanceEvents: actual completion, independently or linked to a service; optional odometer reference; one completion per schedule per service.
- MaintenanceAdjustments and MaintenanceSnoozes: one row per schedule, tied to a nullable baseline event (null = initial cycle). Original/adjusted due are stored only for the adjustment, not as mutable derived schedule status. A repository must clear stale overrides/snoozes on baseline or interval edits and completion.
- ServiceRecords, ServiceItems and ServiceAttachments: own invoice snapshots and receipt references. Service quantity is stored in thousandths (1000 = 1 unit) and price in whole IDR; line total is computed (round half-up to IDR) later. Historical mileage is nullable. Workshop name is an optional snapshot; workshop FK in Phase 7, prior expense FK/allocation in Phase 3.
- SpareParts and PartCompatibilities: shared catalog, unique part/car pair; deletion detaches service item references but preserves snapshots.
- RepairIssues: priority low/normal/high; status open/monitoring/scheduled/resolved; resolved date present only for resolved issues. An optional service reference detaches if the service is deleted; application logic must confirm how to reconcile the issue.

Database CHECKs enforce positive intervals/quantity, nonnegative money and mileage, valid enum values and complete time interval units. Foreign keys prevent orphan references; service deletion cascades its owned lines, attachments and linked completion events, not independent readings or repair issues. Catalog deletion cascades compatibilities only. Vehicle/history deletion is restricted by references. Application repositories in subsequent substeps must validate dates and same-vehicle links, archived state, chronology, actual odometer ownership, safe managed file paths and all compound write semantics. Notification scheduling/state is deferred to Phase 2.6. No default data, new dependencies, assets, UI or platform changes in 2.1.


## Schema v4 (Phase 2.3.2)

`maintenance_schedules.template_id` is a nullable FK to `maintenance_templates.id`. A unique index on `(vehicle_id, template_id)` enforces one schedule per template per vehicle, including disabled schedules. SQLite permits multiple NULL template IDs for custom schedules. Template edits never change existing schedule snapshots. Upgrade v3→v4 adds only the nullable column and index; old schedules remain NULL (no guessing template identity by name), and all other records are preserved. Fresh/v1/v2 databases create the v4 tables. No new tables or dependencies. No new baseline entry: actual linked completion events provide the basis; absent data remains unknown. Existing initial fields are retained for older records.


Micro update 0.0.1.05: schedule creation populates existing `initial_date` and `initial_km` from the accepted default or manual values. These are tracking assumptions, not actual service/odometer records. Edit can change the initial basis; latest actual completion still overrides it. No migration or backfill of existing schedules.

Phase 2.4 native Quick Complete uses the existing v4 tables: one service record and one linked event per selected task; actual odometer is shared between both, with exact same-date/km reuse or a validated new service-source reading. Since .01 Quick Complete and correction require actual mileage; existing unknown mileage stays NULL and the schema remains nullable for historical records. No service items are synthesized. Edit and removal are limited to simple single-task service records without invoice items, attachments, linked repairs or workshop/complaint fields. Edit detaches/relinks both references atomically and removes unused service readings only when safe; manual and shared readings are preserved. The latest completion determines the cycle, and changes to its identity/date/km clear existing overrides/snooze. No migration or backfill.


Phase 2.5.1 native v5: migrate only service_items (retain IDs, columns, constraints, relationships and parent index); nullable unit_price distinguishes unknown from zero. Fresh installs apply the same migration to the v4 baseline. Quantity is integer thousandths; line price is rounded half-up to whole IDR, totals derived with overflow protection. No items or any unknown price means unknown full total; known subtotal remains visible. Standalone records have mandatory actual mileage; edits preserve manual/shared readings and remove only unreferenced service-source readings, atomically. Existing Quick Complete and richer linked records are not editable through the new standalone form.


Phase 2.5.2 native .03: no schema change (v5). An atomic service save links zero or more existing same-vehicle schedules via maintenance_events; each event shares service date, odometer reference and notes, with the existing unique (schedule_id, service_record_id) constraint. Retained links keep their event IDs; unchecked links are deleted, and a changed latest completion ID/date/km clears its adjustment and snooze. Unchanged/older cycles, unrelated readings and independent services remain intact. Reject duplicate same-task/date/km and new disabled links, while allowing correction of an already-linked disabled task. Protected legacy rows with inconsistent relationships or extra metadata remain unmodified. No automatic task selection or cost duplication.


Phase 2.5.3 native .04: read history by explicit vehicle ID, deterministic date/creation/ID descending, bounded 20-card pages and single-record detail. Protected legacy item cost fields remain readable (including Other), but creation/edit does not accept Other or unsupported metadata. Confirmed delete checks active/non-archived same-car ownership and compatibility, cascades only owned item/event rows, clears changed latest completion cycles using the existing rule, and removes only safe unreferenced service-source odometer readings. No native schema v5 change.


Native .06 reminder global preferences are stored in private SharedPreferences (reminder_settings), not independently mutable schedule status or due fields; SQLite remains v5. The existing cycle-bound snooze table is unchanged. Persist notification delivery state only when actual scheduling is implemented; backup/restore will need to include local preferences in Phase 4.


Native .07/.08: private reminder_delivery preferences contain tag → current cycle/status identity and last successful local notification date (delivery state, not calculated due/status source); remove obsolete metadata during reconciliation. Existing SQLite maintenance_snoozes row (schedule_id, baseline_event_id nullable, snoozed_until UTC seconds) supports snooze/change/cancel. Expired or stale baseline ignored; existing transactional cycle cleanup clears on relevant edits/completion. No schema migration or destructive reset; SQLite v5 stays unchanged.

Native .09: grouping/routes use existing stable vehicle/schedule IDs, not new database fields. The same delivery metadata is retained across reboot/update; if a same-identity delivery date is in the future after clock rollback, normalize it to current local date. Snooze UTC expiration is unchanged. No migration; SQLite v5 remains unchanged.

Native .02: v6 adds fuel_records and vehicle/date + reading indexes, v7 adds expense_categories and manual_expenses with vehicle/date and category indexes; sequential upgrades from v4/v5/v6 preserve data. Seed seven built-ins once. Manual amounts integer IDR; description/category required; category creation atomic with save, shared NOCASE name uniqueness, no category rename/delete. Fuel volume integer mL; date/km must match same-car reading. Cleanup only unreferenced fuel/service-source readings, manual/shared retained; direct edits to linked manual readings blocked. Fuel price and statistics derived, not persisted. No prior expense link yet.

Native .05 v8 adds nullable service_items.prior_expense_id REFERENCES manual_expenses(id) ON DELETE RESTRICT and index; no backfill. Allocation derived from rounded priced part subtotal, same car and purchase date <= service date. Sum across linked lines <= purchase amount, checked transactionally before service writes and manual expense edits. Unlink/edit service before deleting an allocated purchase; service deletion retains source. Report query groups service lines by record, excludes linked payable lines, includes manual and fuel at actual transaction date; no copied ledger or persisted totals. No purchase price or tax expense yet.

Native .04 backup/restore keeps schema v8. SQLite includes active vehicle/theme and full business records; archive separately stores validated reminder preferences and referenced PNGs. Restore remaps only photo_path to new UUID filenames, retaining record IDs. Device-specific permission and reminder delivery state are not exported; reconcile after commit. No database migration.

Native .06 service book is read-only snapshot of selected vehicle v8 data using existing queries; no persisted PDF records, database writes or migration. Prior purchase links preserve existing expense semantics; profile/maintenance are as-of generation, historical sections use inclusive date range.

Native 0.0.5.00 Phase 5.2: same-day maintenance completion ordering now follows the linked valid odometer sequence before creation time/ID, consistently for history and current due/snooze basis. For same-day legacy unknown mileage, sequenced observations take precedence; where neither has a valid reading, creation time/ID remain the fallback. A later calendar date always takes precedence even with unknown mileage. Corrections of an exclusively owned service/fuel observation on the same date reuse its previous sequence only when that original observation is safely removed; exact date/km reuse and manual/shared retention continue unchanged. A new observation or a changed date follows the normal append/chronology checks. No schema or data migration.
