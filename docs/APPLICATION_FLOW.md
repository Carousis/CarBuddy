# Application flow

## Record action icons and Expenses overview — .17

Existing record edit/delete routes are now direct pencil/trash icons beside the card identity, rather than text buttons or a two-action overflow. Tap pencil to edit the same record; tap trash then confirm before any record deletion. Read-only linked or archived records remain protected. Car Profile's photo trash only changes the current draft unless Save is pressed. Pause/play remains on schedule detail only. Maintenance, Expenses and Tools overview titles use bold 24 sp and their teal icons; no new navigation actions.

Expenses → one primary Add Expense from the heading, compact period/category dropdowns within Total expenses, All Expenses link opens the report using the same filters, History rows open Fuel Log and Manual Expenses directly. In portrait, History follows the breakdown (before monthly trend); in wide landscape it sits above the existing recent transactions in the right pane. At narrow widths or larger fonts, the heading action and chart legend stack. All record drill-downs and report statistics remain available.

## UI cleanup — approved 2027-01-02

The latest UI pitch supersedes prior button placements below. Subpages use contextual Back/title; root navigation and Home shortcuts remain. Maintenance detail → card pencil to edit, pause/play to disable/enable (confirmation), Snooze settings → preset/custom or cancel existing snooze; Completion history expands on demand and after Quick Complete. Linked completion / Service History / Expense Report cards open the exact original record by tapping their surface. Manual Expense category is one editable input with saved-category picker; Record Service item removal is an icon. Settings → Regional settings contains date, language, distance, volume and currency; appearance keeps theme. Notifications exposes timing controls, with advanced OS/test actions grouped. Odometer History → Update odometer. Service Book options has one Back; PDF export actions remain separate.

English-first minimal Material 3, responsive portrait layouts and dark/light themes. No sign-in or online onboarding. Use straightforward forms with clear labels, optional fields and visible validation. All mock data are conceptual, not production defaults.

## Entry and navigation

Launch -> open local database/migrate -> load settings -> if no active non-archived car, add/select a car -> dashboard. Persist active vehicle ID; if archived, pick another available car or show empty garage. Handle database failure explicitly; never silently recreate user data.

Bottom navigation (available features only):
- Home: dashboard, vehicle switcher/My Garage, odometer readings, upcoming reminders.
- Service: Maintenance Schedule, Service History, Repair To-do, Spare Part Catalog.
- Expenses: overview, Fuel Log, All Expenses, Statistics and add other expense.
- Places: shared workshop/parts directory and filters.
- More: Vehicle Tax, Clinometer, PDF Reports, Backup & Restore, Settings, later OBD2.

Dashboard shows active profile, current odometer/date, due maintenance, estimated fuel efficiency, monthly expenses, annual tax when implemented (Phase 7). No fabricated placeholder values when real data absent. Quick Add offers implemented actions (odometer, service, fuel, other expense, repair, bookmark, tax). Hide deferred features; do not show inert controls. Exception: implemented Quick Tools can be disabled with a clear hardware-unavailability message. Home → Quick Tools → Inclinometer opens a dedicated screen even without a car; unavailable sensors disable entry, Back returns to Home. OBD2 added only in Phase 6.

All vehicle-specific lists observe active vehicle; report supports all vehicles, including archived history as explicitly selected. Directory and catalog are shared, catalog can filter compatible cars. Capture vehicle ID when form opens and show it; do not change saved target on active vehicle switch. If leaving dirty form, offer discard/cancel. Double submit must not create duplicated transactions.

## Main flows

### Add vehicle / update odometer
Add profile -> initial actual km -> optional photo/details -> save -> select new vehicle. Odometer form: today's date, actual reading (last reading as reference, not a new measurement), notes -> validate chronology -> save -> recalculate mileage-based reminders and dashboard. For older readings, insert chronologically; do not replace newer current reading. Archive retains history; if active archived, switch to another or empty state.

### Maintenance
Select car -> maintenance list -> choose editable template/custom item -> enter interval and threshold (default initial basis today/current mileage; expand to enter manual last maintenance date/mileage) -> save. Show original and adjusted due where applicable. Mark completed (date, optional historical km, notes) -> save event -> next interval from actual completion -> refresh and notification reconciliation. Free checks do not create costs. Snooze changes notification only; reschedule overrides current due only; edit interval changes permanent settings. Confirm changes and prevent stale-cycle override from applying to a new cycle.

### Service record
Quick Add -> show captured car and local today -> actual odometer or unknown historical mileage -> choose optional workshop or DIY -> complaint/notes -> add arbitrary line items and optional photos -> select completed maintenance tasks separately -> optionally resolve repair issues -> review costs (including prior purchases separately) -> atomic save -> service history, odometer, reminder, expense and issue views refresh. Linked purchases show cost without charging it again. A workshop package can complete multiple maintenance tasks. Save progress/error state; allow editing/deleting with impact confirmation, regenerate derived data and notifications. If necessary retain historical snapshot of workshop/part.

### Repair and parts
Create issue -> set priority/status, notes, optional estimate/target date -> monitor/schedule/resolve in any reasonable order -> optionally associate valid same-car service -> resolved date. No auto expense from estimate. Shared catalog -> add/edit item, alternatives, supplier and compatible cars -> optionally select catalog entry in service item, capture snapshot. No inventory tracking.

### Fuel / expenses
Quick Add -> select captured car -> date (today, editable), actual odometer, fuel type, volume in L and total IDR, optional notes -> save atomically with odometer -> derived price/volume/estimate and expense update. No full/partial field. In history, edit/delete updates source and calculations. Reports filter local date range/category/car/all cars; select source row to open original record. Other expense form includes date, category, description, amount and applicable vehicle; parts expense may be linked to later service.

### Tax
Vehicle Tax -> annual/five-year due date and reminder inputs -> save. Record payment -> date and amount (optional breakdown) -> select schedules satisfied -> user confirms next due date(s) -> save one payment -> update reminders and expense report. Do not infer official amount or regulatory dates.

### Workshop
Places -> add personal bookmark with name, categories (multiple/custom), region, URL and optional contact/notes/rating -> save -> filter list by location/category -> click link to launch external app; handle missing/invalid link and missing handler. Service history link optional. Removing a shared entry must not remove past service or other data.

### Utilities and release
Clinometer -> explain indicative measurement -> calibrate stationary -> show pitch/roll, orientation handling -> session max/reset. Reports -> select vehicle/date range/inclusions -> preview -> export/print/share; cancellation harmless. Backup -> choose destination -> warn about private contents -> generate validated versioned archive; restore -> select file -> validate format/version/contents -> preview overwrite warning -> confirm -> replace only after safe staging, rebuild settings/notifications -> report success/failure. Never delete active data on invalid backup.

### OBD2 (Phase 6 only)
Open diagnostics -> choose paired adapter/request Bluetooth permission -> connect/init -> discover supported protocol/PIDs -> show supported values or unavailable/disconnected -> select sensors and record -> stop/save session or scan DTC -> link to service if desired -> CSV export. Read-only; never clear DTC or send vehicle-control commands in initial scope. Reconnect/stop gracefully; core app remains usable.

## Phase 2.3 incremental flow

See [Phase 2.3 scope](PHASE_2_3_SCOPE.md) for the read-only dashboard and separately gated creation/management flows. The Maintenance tab opens the active-car dashboard; 2.3.2 adds creation and 2.3.3 adds detail, edit and enable/disable. Micro update .05 adds automatic and editable initial maintenance basis; actual recorded completion takes precedence. One-time adjustment is deferred.

Phase 2.4 native: Maintenance detail → Mark as completed → actual date, required actual odometer (last reading shown separately; .01 owner revision), optional notes → next regular interval preview → complete → refresh detail/history/Home/odometer. Completion creates one simple linked service record; no price/invoice line. In completion history, Correct completion updates the linked simple service/event; confirmed Remove completion removes only that single-task service and event, preserving manual/shared readings. Full service/invoice UI remains Phase 2.5; notifications remain Phase 2.6.


Phase 2.5.2 native .03: Home or Maintenance → Record Service → actual date/km, optional workshop/notes, flexible items → optional maintenance checkboxes (current Overdue/Due/Due Soon recommended but never auto-selected) → preview regular intervals → Save Service atomically. No selection is valid. Edit via Service records or linked completion history; retained links remain the same events, unchecked tasks are removed, and schedules refresh using latest actual completion. Simple Quick Complete still follows its earlier flow. No receipt photos or full history redesign in .03.


Phase 2.5.3 native .04: Home/Maintenance → Service History, or Garage → selected vehicle → Service History (archived read-only) → dated cards → View Service Record → read-only detail with items/costs/completed tasks → Edit Service or confirmed Delete Service where eligible. Linked completion history opens the same detail. Back returns to the originating list/page; newer/older pages and current detail survive layout changes. No new main tab.


Native .05: Record Service and Edit Service now replace main content with a full-height, scrollable editor and fixed Save/Cancel row (no main navigation in editor). Clean Cancel or successful Save returns to entry page; Android Back uses the same dirty-discard guard. Existing date-picker and discard dialogs remain; no changes to business rules.


Native .06: Settings → Notifications → explicitly enable → Android permission if required → configure global preferences → Send test notification, open app on tap. Denied/blocked permissions show status and Android settings link. Settings saved immediately; no actual maintenance reminders until .07.


Native .07/.08: global settings activate date/mileage and optional stale odometer reminders. Local daily alarm + after-write/reopen reconciliation; notification tap opens app. Maintenance detail → Snooze reminders → preset or custom date → see active snooze in details/list; Change snooze or Cancel snooze; due/status unchanged. Cycle changes clear old snooze. Combined .08 checkpoint; group/deep-link/reboot recovery .09.

Native .09: notification shade groups by vehicle. Tap a task to select its vehicle and open schedule detail; stale odometer opens actual reading form; multi-child summary opens vehicle Maintenance. Missing schedule falls back to list; archived/missing vehicle does not change selection. Open form requires confirmation before navigation. Reboot/time/timezone events restore daily inexact reminder scheduling, retaining delivery history.

Native .02: Expenses → Fuel Log or Manual Expenses; Garage options also open explicit vehicle histories (archived read-only). Fuel Record/Edit full page, local today, actual km, type, liters, total IDR and notes; period filters applied to history and statistical estimates. Manual Expense full page: date, category (choose or type new), description, amount and notes; no mileage. Both use fixed Save/Cancel, dirty discard and 20-card pages. No unified report yet.

Native .05: Expenses → All Expenses / Statistics → car or all cars, period preset/custom, source or specific manual category. Select Open record → exact original fuel, manual expense or service; Back returns to refreshed report. Record/Edit Service → Part → optional prior purchase dropdown; show related value, already paid and new expense. Manual Expense edit/delete protects linked purchases. Home shows current month known expenses and estimated fuel efficiency. Charts use native bars.

Native .04: Settings → Backup & Restore → Create backup → select local destination → wait for result. Restore backup → choose file → validate and preview creation time, vehicle/photo counts → Cancel or explicit Replace all data → reload app. Existing records remain until commit; recover interrupted pre-commit restore before opening Store. Archive is unencrypted: choose local storage and keep private.

Native .06: Settings → Reports → Service Book PDF, or Garage car Options → Service Book PDF (archived card also available) → choose car/full history/date range/inclusions → Generate preview → Save PDF (SAF), Open PDF, Share PDF or Print PDF. Change options regenerates; cancelled picker leaves preview available. Warn of private contents.
