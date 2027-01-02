# Native UI direction — Modern Automotive Minimalist

## Record action consistency and Expenses overview — 0.0.5.17

Owner accepted .16 on phone and approved a consistent record-card action pattern: pencil/edit and trash/delete at the right of the card title, using the existing 48 dp iconAction with localized content descriptions and tooltips. Fuel and Manual Expense history/focused records, Service Record detail, manual odometer history, and correctable completion history use shared recordHeader. Archived/protected and linked read-only data retain no edit/delete icons; linked service is opened through its existing card. Car Profile photo removal uses a trash icon beside photo status (visible only when a photo is selected); actual removal still depends on saving the form. Schedule pause/play remains schedule-only, not a delete action. No new actions are introduced; preserve confirmation, forms, layout, theme, data and repository logic. Owner also approved a 24 sp bold overview title with existing page-specific teal icon for Maintenance, Expenses and Tools (English/Indonesian existing resources), with subpage title/back and navigation unchanged.

The approved Expenses overview pitch prioritizes financial summary rather than a dense toolbar: Add Expense is the only primary action beside the heading (stacked at narrow widths or large fonts); period and category display their selected values with dropdown chevrons inside the total card; All Expenses is a single low-emphasis navigation row in that card in either orientation. History uses two clear icon/chevron rows for Fuel Log and Manual Expenses. Put History after breakdown and before trend in portrait, or in the right pane with recent transactions in wide landscape. Donut and legend sit side by side when width and font scale permit. Preserve all filter state, warning/empty states, totals, chart values, recent transactions, full-report controls, native scroll and navigation. No new dependencies/assets. Real phone and head-unit readability remain owner verification.

## Owner-approved UI cleanup pitch — 0.0.5.16 (2027-01-02)

- Root pages retain branding and Settings access; subordinate pages use one Back/title row and retain the existing portrait bottom navigation or landscape rail where already present. Settings uses its own Back/title instead of a gear shortcut to itself. Home recording shortcuts and wide overview panes remain unchanged.
- Schedule detail: pencil and pause/play controls beside the schedule name within its card, with localized accessible labels and existing confirmation. Last completion/basis stays in the card; expand completion history when needed (also expands after successful Quick Complete). Snooze dialog includes cancel snooze when applicable. Linked completion cards open the original Service Record.
- Service History and Expense Report: entire card opens the original record with a trailing chevron. Preserve details, paging, filtering and statistics. Service editor uses an accessible trash icon in each item heading; keep Save/Cancel and all fields.
- Manual Expense: editable category field with adjacent dropdown icon (choose saved category or type a custom value, retaining canonical category identity).
- Fuel Log: show a single collecting-data status when both estimates are unavailable, retain useful samples/reset, and render trend title only when chart data exists.
- Odometer History uses Update odometer, matching Home. Settings separates regional settings from appearance and makes existing Car Profile edit an icon; preserve create, backup, restore and report actions.
- Service Book form has one contextual Back. Notification timing/toggles remain available while OS settings and test notification are grouped under Advanced; permission remediation stays visible immediately.
- No new theme, data, calculation, localization semantics or dependencies. Physical display/large-font, tap targets, accessibility and head-unit acceptance still require device verification.

Owner approved the modern automotive minimalist direction on 2026-12-31, reported .09 installed and safe on the phone, approved the UI pitch and authorized .10. Phase 2.4 stays paused. Use the existing Android Views, system SQLite and minimum Android API 24; no Compose, Flutter, WebView or Material Components dependency is proposed.

## Recommended: modern automotive, not a tablet-sized phone UI

- A restrained dark charcoal / light neutral surface theme with one teal accent; semantic overdue/due soon colors always paired with text. Follow existing System/Light/Dark preference. Use the approved charcoal/neutral and teal palette, with darker teal and muted text in light mode for legibility.
- System sans-serif, large mileage numerals, clear visual hierarchy, generous spacing, flat surfaces with modest rounded corners, consistent primary and secondary actions. Avoid shadows, gradients, background images and motion that add cost without helping the driver.
- Keep four destinations: Home, Garage, Maintenance, Settings. Compact icon + label bar in portrait; labeled rail in sufficiently wide landscape. Use native vector drawables for small icons, not a font pack or large bitmap assets.
- Layout for usable available width (dp), not device model or physical pixels. Keep controls at least 48 dp; aim for 56–64 dp on head unit when space permits. Use scroll rather than clipping, support large system font sizes and long vehicle/task names. No fixed landscape orientation for phones.
- Forms: visible labels and error messages, numeric keyboards, mode selector, sparse advanced fields, one clear Save action, guarded cancel. Long forms can scroll. No unnecessary prompts for unchanged forms.

| Screen | Portrait phone | Wider landscape/head unit |
|---|---|---|
| Home | Active vehicle, odometer, primary Add reading, maintenance summary/shortcut | Vehicle and mileage on left, maintenance and quick actions on right |
| Garage | Compact car cards; clear active car and Options | List or two-column cards if width permits, no duplicate details |
| Maintenance | Status summary, filter, urgency-sorted tasks | Status strip above a task list; detail can occupy its own pane if needed |
| Settings | Plain sections: appearance, diagnostics | Same sections with constrained reading width |

Home summary and basic two-column layout were implemented in .10, with the landscape navigation rail added in .13. Garage and Maintenance remain scrolling single-column lists; no extra panes or placeholders. Preserve all existing workflows and labels necessary for operation. Avoid distracting visuals; interact with forms when parked.

## Keep the implementation small

- Centralize colors/text styles/dimensions in resource values and a small shared style helper, using standard Views. Use runtime density and width qualifiers when needed; no layout framework migration.
- Simple native ripple and shape drawables; reuse bounded thumbnails, no remote images; no always-running animation or background UI task. Prefer existing scroll layouts for short lists; consider a recycling list only when measurement shows it matters at realistic history sizes.
- The current repository performs synchronous reads on the UI thread. Measure slow navigation with larger synthetic data, then move the offending reads to a small worker with lifecycle-safe result delivery if justified. Do not add layers or claim smoothness without measuring.
- Do not add or increase a RAM budget based on a prototype measurement. Compare .09 and the styled build with the existing diagnostics on the same phone/head unit, same light/dark setting, data and screen: repeat cold starts, settled PSS and navigation; note diagnostic startup units (first-draw estimate), report median/range and APK size/delta. PSS is process memory, not peak heap. Head-unit verification deferred until the owner is ready.

## UI review gate

Owner approved the general look and accepted .09 on phone; evaluate each styled checkpoint separately. Compare phone portrait and head-unit landscape; verify light/dark contrast, large text, tap targets, navigation and long forms. Keep schema, package ID, signing and current feature acceptance intact. Revisit outstanding lifecycle and performance risks listed in the parity audit. No Phase 2.4 implementation until separate owner approval.


## UI modernization checkpoints

| APK | Scope | Status |
|---|---|---|
| .10 | Shared UiStyle, dark/light themes, icons, bottom navigation, Home | Accepted by owner on phone |
| .11 | Garage, vehicle and odometer forms/history | Accepted by owner on phone |
| .12 | Maintenance dashboard/detail/form and Settings | Accepted by owner on phone |
| .13 | Adaptive landscape navigation, lifecycle and performance review | Accepted by owner on phone; CI details not inspected |

### .10 implementation decisions

- Explicit native theme resources respect the existing persisted System/Light/Dark choice, including user overrides of the device mode. Base theme colors apply to existing screens; their detailed layout is not redesigned yet. Palette: charcoal #121619 / #1E252B, teal #2DD4BF; light #F4F6F8 / #FFFFFF, teal #0D9488. The stronger #0F766E is used for light-mode button fill/text for contrast with white, and muted text is #526277. Use system sans-serif, rounded flat cards, native ripple and four small vector drawables (no bundled car picture, icon font or new runtime dependency). Keep actions at least 48 dp; navigation at least 60 dp with label and selected state.
- Home shows the active vehicle (private thumbnail or car vector), actual mileage with grouping, latest reading date, original .09 actions, and real maintenance counts for that car. DUE and DUE_SOON are combined; disabled/not scheduled are shown separately when present. No future feature placeholders, notification badge or invented data. Missing schedule/vehicle states remain actionable, and a summary failure does not remove odometer actions. Schedule calculations use the same repository as Maintenance; no persisted totals or business-rule changes. Home refreshes on navigation and resume when no form/history is open.
- Home stacks on small widths; at available width >= 720 dp with fontScale <= 1.3, it uses two columns for vehicle and maintenance/actions. Bottom navigation remains on all widths in .10; full landscape rail and larger-screen refinements are deferred to .13.
- The existing Home screen is organized into separate cards/columns; future optional Quick Tools can be inserted when their features exist. No sensor discovery, permission, polling, GPS, OBD or tool-manager code in .10. Inclinometer was deferred at .10; now Phase 4.1 is authorized (subject to supported sensors/calibration), and live engine is deferred to Phase 6 OBD2 (supported ECU PIDs). GPS trip feature remains outside current product scope; other ideas are not commitments.
- Keep .09 as performance reference. Actual RAM, startup and signed APK delta remain unmeasured. The aspirational APK size is below 1 MB; existing enforced 25 MB CI limit remains unchanged. New Home maintenance snapshot is synchronous and adds repository work; benchmark on low-RAM head unit before claiming it is as fast as .09. No lifecycle/draft changes in this checkpoint.

### .11–.13 implementation decisions

- .11 and .12 reuse UiStyle for Garage, archived cars, vehicle/reading forms, history, Maintenance dashboard/detail/form preview and Settings. Owner accepted both on phone, including the existing low-memory thumbnail quality trade-off.
- .13 uses a 120 dp scrollable left navigation rail for landscape widths of at least 720 dp and font scale up to 1.3. Home uses two columns only when the remaining content width is at least 720 dp (840 dp total with rail); otherwise stack. Below the rail threshold or at larger font scale, retain bottom navigation. No new runtime dependency.
- Layout configuration changes (orientation, window size/layout, keyboard visibility) keep the same Activity and open dialogs, including form values, review and pending photo callback. Saved instance state restores page, history vehicle and maintenance filter/detail. Full Activity/process destruction (e.g. system theme change, process eviction) still loses drafts and pending photo picker; show a notice on recreation when a form was open. No silently saved drafts. Test rotation, picker return and backgrounding on phone before acceptance.
- Home retrieves only the latest reading date, not the entire history. Keep current synchronous repository and photo bounds (1200 px saved, 216 px thumbnail); no unmeasured cache, worker or higher-resolution asset. Actual signed APK size, PSS and startup delta need CI/device measurement.
- No Phase 2.4 or Quick Tools until separately approved. See [migration verification](KOTLIN_MIGRATION.md).

Native 4.1: Home displays a Quick Tools card with Inclinometer even without a selected vehicle. With no gravity or accelerometer sensor, the action is disabled, muted, and shows the hardware message. A separate scrollable Activity follows the selected theme, supports portrait/landscape and returns to Home.

4.1 .01 owner-approved revision: circular artificial horizon, sky/ground with pitch ladder and roll markers, fixed reference; retain readable numerical angles and calibration. Compact landscape dial, neutral unavailable display, no animation on Home/background.

4.1 .02 replaces the artificial horizon with approved off-road gauges: front view for roll, right-facing side view for pitch, dark instrument panels with fixed scale/reference and independent rotating vehicle drawings. Stack in portrait, side-by-side in landscape >=480dp with normal fonts; compact/large-font landscape stacks. Signed numeric values remain accessible native text. No car graphic without valid sample.

## 0.0.5.08 — Action affordance refresh

Settings in the header is an icon-only gear with a 48 dp target, accessibility description, API 26+ tooltip and selected state. Secondary native actions have a rounded outlined background in both themes, primary actions retain teal fill, and disabled controls use muted text/icons. Important and destructive actions retain explicit labels and existing confirmation behavior. Common full-width actions get 20 dp native vector icons; compact Home/overview rows stay text-only to preserve space. No external icon package, bitmap or font, no navigation/workflow or business/storage change. Verify narrow portrait, head-unit landscape, large font, both themes and all editor footers before acceptance.

## 0.0.5.09 — Compact icons and reminder consistency

Home and Maintenance use 16 dp leading icons with a 4 dp gap, existing text, minimum 48 dp and adaptive height for wrapping. Expenses compact actions remain as .08. Back to schedules and the review dialog Back get arrows. Inclinometer has a dedicated gauge icon. Ten seeded schedules select task icons from their existing stable template ID; custom or unknown template uses the maintenance icon. Icon styling follows schedule status, while Android renders notification small icons in monochrome. One visible child uses its icon in the summary; multiple children use generic Maintenance. Delivery identity, schedule, snooze, grouping and storage are unchanged. See [incremental QA](QA_UI_ICONS_0.0.5.09.md).

## 0.0.5.10 — Approved CarBuddy branding

Use the generated Fuel & Service icon (left-facing car, nozzle, wrench and gauge) and the transparent Glossy Swoosh wordmark in their original colors. The shared header retains a 32 dp icon, 32 dp aspect-preserving wordmark and weighted layout, a single accessible CarBuddy label, and existing 48 dp Settings action. Old devices use the legacy bitmap launcher while API 26+ use a dark-background adaptive icon with inset foreground. No other UI or feature changes; verify light/dark, compact phone and head-unit layouts in BRAND-001–004.


## Personal-mode cleanup — 0.0.5.13

In single-car mode, display the vehicle's identity on Home and Car Profile (Settings), in the Service Book PDF and its options, and when identifying an archived vehicle or notification. Omit repeated car-name subtitles in list/detail pages (Service, Fuel, Manual Expenses, Odometer), Maintenance overview, full expense transaction cards, record/edit forms and maintenance schedule/completion dialogs. Keep page titles, Back buttons, record data, current odometer, warning/archived states and actions unchanged. The existing multi-vehicle flag retains names when vehicle selection is relevant. See UI-007–009 in QAChecklist.md.


### 0.0.5.14 cleanup

- History/detail pages: Back icon and title in one row; list record options use an accessible overflow menu, focused detail retains explicit edit/delete actions and confirmation.
- Maintenance detail: no overview shortcuts or duplicate original due; omit unused time/mileage dimensions; initial tracking basis and warning settings live in Edit Schedule. Snooze selection title explains that due status is unchanged.
- Fuel: compact totals, visible long-term/recent estimates and confidence, expandable method/sample/reset details. Trend and anomaly detection remain unchanged. Settings notification options collapse by default; permission status and master toggle stay visible.
- Car Profile secondary text uses year only if model is already the title, otherwise model and year. Home omits placeholder “Vehicle”; Tools omits repeated header. Date input uses manual field and calendar icon in one row.
- Date format preference is independent of future language localization. English text/month abbreviations remain; data stays ISO. Selected presentation format applies across dates in histories, maintenance, report ranges, reminders and PDF. Filenames and backup manifest metadata retain machine-safe ISO dates.
