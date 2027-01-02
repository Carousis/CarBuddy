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

## Candidate .15 — second checkpoint
- Android resource sets EN and ID, language selector (System / English / Bahasa Indonesia), locale context for Main, Inclinometer, Service Book, notification generation and PDF. Independent date format, currency, distance, volume and fuel-efficiency settings.
- Unit conversion boundaries cover editable odometer, service and fuel mileage, maintenance intervals/warnings, tank capacity, volume, charts, prices per unit and PDF. Inputs are ungrouped; dot/comma decimal input supported. Existing canonical integer km/mL and fuel algorithm unchanged.
- Default template labels translate only if template ID and original name match; renamed/custom schedules remain intact. Built-in expense category chooser retains canonical names. Regional settings do not enter backup; date format neutralized/preserved by previous checkpoint.
- Common user-facing validation errors translated; unrecognized domain/diagnostic errors retain original detail. Existing delivered notifications may keep old wording until next delivery (no reminder state reset).
- English and Indonesian resource parity and placeholders checked by host test. Robolectric locale/independence and canonical roundtrip regression added. No schema, signing, dependencies or permissions changed.

## Build #63 compilation follow-up
- Fuel Log totals and estimate sample volumes are BigInteger; shared display conversion now accepts them directly via BigDecimal, retaining the existing Long input overload and rounding. No narrowing, aggregation or storage change.
- The top-level PDF print adapter now receives the localized Context explicitly, with resource-backed EN/ID print failure fallback.
- Host regression 21/21 PASS; schema unchanged. Boundary regression added; Kotlin compile/test/lint and print device validation pending.

## Main build #65 regression follow-up
- Localization has been merged into main by owner authorization. Debug/release Kotlin compilation passed; Android tests 187/190 passed. The failed resource test found English instead of Indonesian; use the Android legacy `values-in` qualifier while keeping app preference/locale tag `id`.
- Two existing rotation tests failed because the locale Context copied screen qualifiers. Override locale only and retain the original Context when following a supported system locale. Keep existing regression assertions.
- Host 21/21 PASS; native rerun, lint, signed APK and device checks pending. No version, storage or workflow change.

## Main build #66 lint follow-up
- Archived native tests 190/190 PASS, including localization and both rotation regressions. Release lint failed on 50 StringFormatMatches errors, 24 warnings.
- Correct 24 integer/Long placeholder positions in 14 resources across EN/ID; explicitly format the font-scale float as text to preserve previous precision. Keep already formatted amounts and dimensions as strings. Host format guard and native regression assertions extended; no lint suppression, schema or version changes.
- Host 21/21 PASS; Android lint rerun and signed APK pending; no CI polling.

## Remaining validation
1. Main CI regression, lint and signed release. Do not poll CI.
2. Review residual English in special errors, diagnostics, generated descriptions and stored legacy values. Pseudo-locale and complete device UI visual pass not yet performed; review actual rendered widths, including landscape head unit and enlarged text.
3. Real device form edit and language/unit switching; reminders and PDF; backup/restore across regional settings; signed upgrade from .14. Keep device acceptance pending until owner verifies the signed build.

See QAChecklist.md for cases.
