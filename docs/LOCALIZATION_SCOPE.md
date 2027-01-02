# Localization and regional settings (owner-approved display-only revision 2027-01-02)

Owner-approved UI cleanup (2027-01-02): the existing date, language, distance, volume and currency controls are grouped under Settings → Regional settings. Appearance contains theme. All display-only semantics and canonical-value guarantees below remain unchanged; independent Fuel Efficiency remains removed.

**Current contract:** revised by owner on 2027-01-02 after .15 localization acceptance. The historical .15 checkpoints below describe the implementation at that time, not the desired unit behavior. Owner subsequently approved implementation and automatic efficiency labels from Distance and Volume; local .15 candidate only, no commit/push/CI polling.

## Contract
- English fallback, Bahasa Indonesia, System default (including upgrades). Use native Android resources, API 24+ compatibility, no runtime dependency, no online translation or language pack.
- Compact and natural automotive language. Aim near English rendered width (120% is a guideline, not an absolute cap), e.g. Overdue → Terlambat, Due Soon → Segera, Record Fuel → Catat BBM, Engine Oil → Oli Mesin. Keep familiar terms Odometer, Coolant, RPM. No language-specific font shrink or clipping.
- Language, date format, currency, distance and volume settings independent; fuel-efficiency label derived automatically. Number separators follow selected language. Preserve input values and date ISO internally; text dates/month names must follow app language. User text and canonical IDs remain unchanged. Built-in templates/categories must translate at display boundary only; preserve custom and renamed items.
- Currency is display only: IDR 10000 → USD 10000 without conversion. Use ISO 4217 platform currency list; monetary inputs remain whole amounts under existing schema. No currency code per record, exchange rate, network or migration.
- All regional unit choices are **display labels only**, not physical-unit converters. Keep numeric values identical across distance (km/mi), volume (L/US gal/UK gal), and fuel-efficiency label changes, including inputs, histories, previews, totals, charts, prices, maintenance thresholds and PDFs. No multiplication/division by mile or gallon factors and no reciprocal calculation on a preference change. US/UK gallon labels do not imply arithmetic. No reinterpretation or rewriting of saved records when switching preferences. Users must enter consistent numeric units across their dataset. Default maintenance intervals, reminder presets and adaptive-estimation thresholds retain their numeric values; they are not physically equivalent across labels. No automatic retuning.
- Preserve storage schema and calculations: the existing integer distance field stores the entered whole distance number; the existing integer mL field continues as fixed-point thousandths of the entered volume number (20 → 20000, 1.001 → 1001), regardless of label. This encoding is not a regional conversion. Legacy column/function names (km, mL, km/L, IDR) remain; no schema/data migration. Integer distance, three fractional digits for volume, positive/finite values and existing bounds/validation apply identically in all preferences. Keep existing fuel price, weighted average, cost/distance, due/chronology, adaptive fuel algorithms, rounding and unavailable-data behavior. No preference-dependent rounding or precision; existing calculation and locale display rounding remains allowed.
- Independent preference values remain device-local, not per-record units. Changing preferences must not change business data, due status, reminder lead distance/identity, calculations or chart numeric points. Decimal/grouping separators and date format may change as presentation only.
- **Owner-approved efficiency labels:** remove the independent Fuel Efficiency setting and L/100 km reciprocal option. Derive label from Distance × Volume: km/L, km/US gal, km/UK gal, mi/L, US mpg, UK mpg. Value, two-decimal display precision, graph points and unavailable state remain unchanged. Ignore any old device-only `efficiency` preference (no migration required).
- Regional preferences stay on device (no backup import/export). Keep legacy schema compatible. Notifications refresh without duplicates/schedule changes. Recreate Settings after language choice, do not translate or persist auto-generated labels as custom rows.
- RTL, OBD, physical unit/currency conversion, new libraries, online services, schema rewrite and unrelated refactors out of scope.

## Display-only examples

| Quantity | Metric | US labels | UK labels |
|---|---|---|---|
| Odometer | 125000 km | 125000 mi | 125000 mi |
| Fuel purchase | 20 L | 20 US gal | 20 UK gal |
| Tank | 40 L | 40 US gal | 40 UK gal |
| Total price | Rp200000 | Rp200000 | Rp200000 |
| Price/volume | Rp10000/L | Rp10000/US gal | Rp10000/UK gal |
| Cost/distance | Rp1000/km | Rp1000/mi | Rp1000/mi |
| Estimate | 12.00 km/L | 12.00 US mpg | 12.00 UK mpg |

Existing records: changing the setting alone in .15 does not rewrite records. However, .15 inputs previously entered with nonmetric preferences were converted and rounded before saving. Without stored original text/unit per record it is not safe to infer or reverse those values. Preserve all existing stored values; no blanket inverse conversion or automated repair. If owner has affected records, discuss manual correction using original evidence before any data action.

## Historical .15 audit and checkpoints (superseded unit semantics)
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

## Local .15 display-only implementation (2027-01-02)

- `RegionalUnits.kt`: label enums only, fixed integer / thousandths parsing and formatting for all choices, derived efficiency label. Preserve exact BigInteger aggregate volume, existing two-decimal efficiency presentation and positive/unknown behavior.
- Remove independent efficiency preference API, Settings action and EN/ID resource; ignore previously persisted efficiency keys. Distance forms always whole-number input. Fuel Log uses existing domain price function and calculated average/cost directly, with selected labels; no new business formula.
- Existing stored records, maintenance intervals and algorithm thresholds remain untouched. Chronology error bounds display selected distance label at UI boundary without changing validation. No schema, version, dependency, signing, permission or CI changes.
- Updated pure and Android regression assertions for the new contract while retaining historical-record, backup, locale, reminder and rounding coverage. Local results: host 21/21, independent JVM 30/30, Android 198/199 (55 historical PASS), release lint PASS with 0 errors/30 warnings, schema identical. The only failure is pre-existing generated Service Book fallback translation (REG-11), outside this display-only change. Actual signed device upgrade/print/cross-device restore remain pending.

## Local .15 REG-11 repair (2027-01-02)

Owner authorized this separate localization fix on top of the uncommitted display-only implementation. The expense report read model retains a nullable description for missing workshop names instead of manufacturing an English value. Shared `ResourceText.expenseDescription` resolves only null to the dedicated EN/ID resource ("Service record"/"Catatan Servis"); the recent/full Expense Report and Service Book PDF lines use the same helper. Literal user-entered names (including "Service record"), data, amounts, sorting, schema and version remain unchanged. Existing REG-11 and added report-screen tests cover both languages, generated versus literal names, and snapshot/source preservation. Host 21/21 PASS and schema identical; full native regression 200/200 PASS (55 historical, no failures/errors/skips), release lint PASS with 0 errors and 30 warnings. Combined Gradle command BUILD SUCCESSFUL (4m 40s). REG-11 resolved. Physical PDF output/printing remains pending.

## Remaining validation (revised contract)
1. Main CI regression, lint and signed release. Do not poll CI.
2. Review residual English in special errors, diagnostics, generated descriptions and stored legacy values. Pseudo-locale and complete device UI visual pass not yet performed; review actual rendered widths, including landscape head unit and enlarged text.
3. Real device form edit and label-only unit switching (same numeric values and storage across choices); reminders and PDF; backup/restore across regional settings; signed upgrade from .14. Keep device acceptance pending until owner verifies the signed build.

See [QAChecklist.md](QAChecklist.md) for the display-only audit, actual baseline evidence, revised cases and remaining gates. Phase 5 remains open.
