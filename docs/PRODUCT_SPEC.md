# CarBuddy product specification

Status: agreed planning baseline, 2026-12-29. Phase 0 and Phase 1 accepted on 2026-12-30; Phase 2.1 schema/migration authorized. Remaining substeps are gated.

## Purpose and constraints

A free personal vehicle ownership and maintenance assistant, useful without OBD2. Android only; Flutter/Dart; multiple cars; English-first labels with user-entered text in any language; minimalist Material 3 light/dark themes. Initial units: km, liters, °C and IDR. Distribution through APK/GitHub Releases (after signing and testing). No backend, login, synchronization, monetization or recurring API costs. No AI, community, motorcycle support, GPS trip tracking, embedded map, vehicle document vault, performance dyno or advanced ECU coding. External URLs are the only intended network-dependent interaction in core features.

## Functional requirements

### Garage and odometer
- Add/edit/select/archive multiple cars; archived profiles retain their history. No permanent deletion by default. Required brand, model, year and initial odometer; optional nickname, plate, transmission, capacity, fuel type, photo, purchase date and price. Do not store VIN/chassis or engine number, STNK images or identity documents.
- Each car has time-ordered manual odometer readings, with date, source and notes. Current reading is the latest valid chronological observation, not latest inserted record or unconditional maximum. Historical service may omit odometer; never invent one. Validate impossible/negative/inconsistent readings; allow correcting historical data. Do not automatically substitute a current reading for an unknown historical reading.
- Dashboard: active car, current mileage and last recorded date, upcoming maintenance/tax, estimated fuel efficiency and monthly expenses when data exist. Empty states for unavailable figures. Quick Add from primary navigation: odometer, service, fuel, other expense, repair issue, workshop and tax where implemented.

### Maintenance and service
- Editable starter templates (engine oil, oil filter, air filter, tire pressure, transmission oil, coolant, brake fluid, belt, battery, tire rotation, etc.) and custom tasks. Templates are examples, never universal OEM recommendations. Owner enters intervals; last completed date/mileage comes from recorded maintenance when available (no separate baseline input).
- Time-only, mileage-only or combined interval; combined triggers when either applicable threshold is reached. Each threshold customizable. Display Not scheduled/Up to date/Due soon/Due/Overdue, with due and adjusted values and unavailable-basis states. User may disable reminders.
- Complete an actual task from a service record or independently (e.g., no-cost tire pressure check). Completion history drives next cycle, not merely creation of an invoice. Preserve original schedule, use actual completion for next interval, and avoid resetting unselected tasks. If completion mileage absent, mark mileage basis unknown until supplied, while date-based tracking remains possible.
- Snooze suppresses notifications temporarily without altering due date. One-time reschedule overrides only selected due dimension(s) for current cycle, preserves original due, and ends on actual completion. Permanent interval edit changes regular interval. Preserve history, distinguish adjusted vs original overdue, and do not imply deferring service is safe.
- Service visit supports optional workshop, complaint, date (today by default), actual mileage (can be unknown for historical records), notes and optional service receipt photos. Support DIY work. Each visit has arbitrary custom items: Parts, Labor, Package, Other; quantity, unit price, name, optional brand, part number, supplier, notes and catalog reference. User can itemize labor per task, record a combined package or bring own parts.
- Invoice line items are distinct from completed tasks. A package can complete multiple tasks; no forced one-to-one relationship. Link previously paid parts to prior expenses without double-counting; distinguish related cost from payment at service. If not previously recorded, enter it as a service cost or record the original purchase separately. Edit/delete records with confirmation where destructive and recompute dependent schedules/totals, linked mileage and reminders. Keep snapshots even if catalog details change.
- Repair To-do: title, description, issue date, priority, estimated cost optional, target date optional, status Open/Monitoring/Scheduled/Resolved, resolution date and optional service link. Flexible transitions. Estimates are never expenses.
- Shared personal spare-part catalog, filter by compatible vehicles: name, brand, OEM/other part number, alternative compatibility, last purchase price, supplier and notes. No global catalog or inventory/stock tracking. Optional link service item; history must not change when catalog is edited.

### Fuel and expenses
- Fuel record: local date defaults to today, manual odometer, fuel type (last selection may be default), liters, total cost, calculated price/liter, notes. No full-tank/partial-refill field or prompt.
- Display purchased liters, spending, average purchase price, and estimated km/L / estimated cost per km only with sufficient chronological readings and positive distance/volume. Fuel purchased is not necessarily fuel consumed: do not claim exact consumption; show estimates/insufficient-data labels and explain limitation.
- Expense report is a read model of service costs, fuel purchases, tax payments, and other manual expenses, not a duplicated ledger. Other expenses may be added for toll, parking, wash, accessories, insurance, parts, custom categories. Filter by period/category/vehicle or all vehicles; monthly/annual totals, trends. Editing a source updates reports. No double counting linked purchase.
- All transaction dates default to local today at form open; editable for historical data.

### Tax and places
- Manual annual tax due date and five-year registration renewal date, customizable reminders and payment history. User manually enters amounts and confirms next dates; optional user-entered breakdown summed locally. No automatic legal/regulatory, penalty or official Samsat calculation/integration. One payment can satisfy both schedules while contributing one actual expense.
- Personal workshop directory shared across vehicles; name, multiple editable service categories, city/regency, province, optional address, Google Maps URL, phone/WhatsApp, personal rating, notes. Include spare-part stores. Filter by category and location; link visits to entries; open stored hyperlink externally. No map SDK or location permission. All saved details work offline; map availability/navigation depends on external app. No sharing/community directory.

### Utilities
- Clinometer: phone-derived pitch/roll, stationary zero calibration, smoothing, portrait/landscape, fullscreen and max angle within current session as practical. Indicative only, not a vehicle safety/rollover threshold; movement affects readings.
- Service book PDF generated locally: vehicle profile, odometer history, service records and items, expenses and upcoming maintenance; range filter or full history. Optional vehicle photo and service receipt attachments. Print/share using Android platform. No document vault; user controls exported private information.
- Local versioned backup/restore of database, settings, vehicle photos, receipts and later OBD logs. Proposed .carbuddy ZIP archive, manifest/schema version; user selects destination. Validate before replacement, preserve existing data on failure. Warn of sensitive contents; no automatic cloud backup. Basic recoverability must be established before entering real data; full UI Phase 5.

### Deferred diagnostic update (Phase 7)
- Target ELM327 Bluetooth Classic inexpensive adapter and actual ECU test (Suzuki Aerio 2004 as initial test target); support cannot be claimed until tested. No Bluetooth change before Phase 7.
- Pair/connect/disconnect/reconnect, protocol and supported PID discovery; read-only live values (RPM, coolant, speed, voltage, load, throttle, intake air, fuel trim where supported); selected sensors, session graphs/statistics, user-configured warnings, stored diagnostics, DTC descriptions from local appropriately licensed data, freeze frame if available, CSV export and optional linkage to service history. Simulator/fixtures for tests. No fabricated values for unavailable PIDs, ECU write/reset/clear DTC in initial scope; no automatic odometer sourcing.
