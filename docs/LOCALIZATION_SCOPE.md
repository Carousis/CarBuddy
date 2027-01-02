# Localization and regional settings (owner-approved 2027-01-02)

## Contract
- English fallback, Bahasa Indonesia, System default (including upgrades). Use native Android resources, API 24+ compatibility, no runtime dependency, no online translation or language pack.
- Compact and natural automotive language. Aim near English rendered width (120% is a guideline, not an absolute cap), e.g. Overdue → Terlambat, Due Soon → Segera, Record Fuel → Catat BBM, Engine Oil → Oli Mesin. Keep familiar terms Odometer, Coolant, RPM. No language-specific font shrink or clipping.
- Language, date format, currency, distance, volume and fuel-efficiency settings independent. Number separators follow selected language. Preserve input values and date ISO internally; text dates/month names must follow app language. User text and canonical IDs remain unchanged. Built-in templates/categories must translate at display boundary only; preserve custom and renamed items.
- Currency is display only: IDR 10000 → USD 10000 without conversion. Use ISO 4217 platform currency list; monetary inputs remain whole amounts under existing schema. No currency code per record, exchange rate, network or migration.
- Canonical distance integer km, volume integer mL, fuel calculations km/L. Distance km/mi; volume L/US gal/UK gal; efficiency km/L/L per 100 km/US mpg/UK mpg. US and UK gallons differ. Allow independent selections. Temperature/pressure only when features exist.
- Regional preferences stay on device (no backup import/export). Keep legacy schema compatible. Notifications refresh without duplicates/schedule changes. Recreate Settings after language choice, do not translate or persist auto-generated labels as custom rows.
- RTL, OBD, conversion of money values, new libraries, online services, schema rewrite and unrelated refactors out of scope.

## Audit and checkpoint
Main .14 uses programmatically constructed native Views and numerous literals (including dynamic text in MainActivity, MaintenanceScreen, ServiceScreen, FuelScreen and Expense screens). Additional surfaces: notification channels/body, reminder settings, PDF lines/rendering, validation errors, diagnostic and tool UI, template/category labels and date parser. Several labels also serve as internal selectors: never mass-replace literals without checking their usage. Date needs locale-specific text formatting, not ISO ordering changes. Existing maintenance names and category strings have mixed roles; inspect template IDs and distinguish identity from custom text.

Candidate .15 (first regional checkpoint) implements configured display currency across Home, expense report/manual expenses, service/fuel cost fields and labels, PDF, and makes date preference device-local in backup. No schema change: export neutralizes date_format in a private copy only if needed and restore preserves destination date format even for older v10 archives. The new currency pref lives in private SharedPreferences, not archive. Existing English formatting deliberately remains until the localization stage. Unit conversion functions and tests are prepared but not wired to UI or storage; no active unit setting yet.

## Remaining implementation
1. Resource extraction and language context switching for all activities, background notifications and PDF. Use proper resource placeholders and plurals. Default System; English fallback; local-pref persistence; text-date localization; preserve canonical identifiers and user text. Add debug-only pseudo-locale testing.
2. Complete compact Indonesian translation of all modules, including validation/error messages, empty states and notification body. Audit layout and terminology.
3. Number input/output localization: ungrouped editable values; explicit decimal separator parsing with no ambiguous grouping. Currency formatting uses active app locale.
4. Wire conversions to all odometer/service/fuel/maintenance input and output, warnings, charts, PDF, tank capacity, costs per unit, notification text and previews. Retain integer km/mL, exact round-trip across editing; no algorithm/chronology changes. Independent unit selections. Don't expose unfinished units.
5. Regression and physical device tests; no phase gate claim without CI and device evidence.

See QAChecklist.md for cases. No polling CI.
