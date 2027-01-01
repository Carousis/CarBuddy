# Technical architecture

**Current native baseline (main):** Kotlin, Android Views and system SQLite, API 24 minimum / compile and target 36, native schema v8 derived from v4. Retain existing data contracts and pure domain/repository separation. Native CI on main and feature/obd2 runs without Flutter, NDK or new runtime dependencies. OBD development remains isolated and unimplemented at Phase 6.0; see [Phase 6 scope](PHASE_6_SCOPE.md). The Flutter architecture below is the historical baseline reference. See [Kotlin migration](KOTLIN_MIGRATION.md).

Status: Phase 0 and Phase 1 accepted; Phase 2.1 database foundation underway. Flutter 3.50.4 / Dart 3.14.4; application ID com.carousis.carbuddy; min API 24, compile/target 36, NDK 28.2.13676358 and Java 21 CI (Java 17 bytecode), Flutter-generated Android template. Direct versions in pubspec.yaml, transitive lock in pubspec.lock. Material UI is the separate material_ui package on this Flutter version. Phase 0 and Phase 1 test APKs use disposable debug signing only; stable signing and recovery gate before real data.

## Architecture
Feature-based MVVM plus repository pattern and selective domain layer. Avoid overengineering. Presentation renders state and collects input; Riverpod application controllers/view models orchestrate actions; pure domain rules/calculators handle complex behavior; repositories wrap Drift queries and platform adapters. No widgets importing database or invoking native APIs directly. Repositories do not call one another; multi-source domain/application coordinators handle transactions. Inject clock, database and platform adapters for tests. Read reactive streams for list/report/dashboard state. Use typed validation/error results and explicit loading/empty/error UI.

Planned folder structure:
- lib/app: app, router, theme
- lib/core: database, migrations, notification adapter, local storage, errors, utilities
- lib/shared: genuinely reusable widgets/models/providers
- lib/features/{dashboard,garage,odometer,maintenance,service_history,repair_todo,spare_parts,fuel_log,expenses,tax,workshops,clinometer,reports,backup,settings,obd2}: presentation/application/domain/data as needed
- test/ and integration_test/: unit, widget, DB/migration and integration tests
- android/, assets/, .github/workflows/ and docs/

Create directories/packages only as necessary; no premature OBD module, dependencies or permissions.

## Proposed stack
| Concern | Candidate |
|---|---|
| UI | Flutter/Dart, Material 3 |
| State/DI | flutter_riverpod |
| Routing | go_router |
| DB | SQLite/Drift (and compatible native SQLite integration/code generation) |
| Notifications | flutter_local_notifications, timezone |
| Formatting | intl |
| Charts | fl_chart |
| Images/files | image_picker, path_provider, Android file picker/share integration as needed |
| Links | url_launcher |
| Sensors | sensors_plus or a verified native rotation/orientation adapter |
| PDF | pdf, printing |
| Backup | archive |
| IDs | uuid |
| Build | GitHub Actions |

Check actual package compatibility and license before adding; pin SDK/dependency versions and lockfile. Bluetooth Classic transport/package deferred to Phase 6; distinguish Bluetooth Classic vs BLE, verify adapter and platform permissions.

## Critical systems
- Active vehicle provider persists selected ID; all reads are scoped explicitly except shared lists or all-car report. Before commits validate relationships' vehicle IDs; the captured form ID is immutable. Disable double-submit.
- Domain services: maintenance date/mileage calculation and status, odometer validator, fuel estimation, expense read-model aggregation, service coordinator, tax schedule manager, reminder reconciliation, backup manager. Pure rules have unit tests with injected clock. Calendar intervals use local calendar (clamp month-end as needed); tests include leap/time boundaries.
- One database transaction for each compound service/fuel/tax update; foreign keys enabled; errors roll back, not partial saves. Derived statuses/totals/efficiency are query/calculation results. File operations cannot be SQLite-atomic; stage files, commit DB references only to valid files, clean orphan staging safely.
- Schedule/cancel notifications after DB commit; use deterministic IDs mapping to schedule/cycle and threshold, reconcile idempotently on edits, completion, snooze, app launch, restore, time/timezone changes and Android reboot where supported. Inexact timing preferred; date reminders should work while app is backgrounded, subject to OS restrictions. Mileage reminder evaluates only when actual odometer recorded. Request runtime permission as required, no notification duplication; permission denial/OS delays never block data access. Archived cars no longer send reminders. Test actual device/reboot and not claim precise timing.
- Local storage app-private database and relative managed photo paths; no network/analytics/cloud or unnecessary permissions. Configure Android OS auto cloud backup to match offline privacy. No documents/VIN/engine identifiers; optional plates/receipt photos/exports may be sensitive; warn before export. Do not include personal data in logs/test fixtures/public commits.
- Backup uses a consistent SQLite snapshot (checkpoint/close or SQLite backup API as appropriate), manifest, app/schema/format versions, validated relative entries and managed files; safe size/path limits, integrity checks, transaction/staging, fail without mutating active data. Restore is explicit whole replacement in v1 (no merge); rebind relative paths/settings and recreate notification schedules. Handle newer unsupported schema safely. File sharing through Android system; no broad storage access if scoped picker suffices.
- Clinometer: validate physical sensor availability/calibration, map device orientation to vehicle axes, smoothing and stationary calibration; no dynamic safety claims.
- OBD: adapter abstraction, serialized command queue/framing/timeouts, connection state machine with cancellation/reconnect, read-only supported PID discovery, verified decoders and local DTC data (licensed), bounded sampling/storage, distinguish stale/unsupported data, simulator. No unsupported protocol claims. No background tracking prior to specification review.

## CI and release
GitHub-hosted runner: checkout, pinned Flutter/SDK setup, dependency resolve, formatting check, flutter analyze, unit/widget tests, integration/migration tests on suitable runner, build APK, upload artifact. Run on authorized push/PR as configured. Owner downloads and validates on real Android. Install-compatible application ID and signing identity before real data entry; protected secret storage only (never commit keys/passwords). Debug builds acceptable for initial disposable prototype; confirm upgrade-compatible signing before real data. Preserve prior releases, tags and changelog; no production release until acceptance. Keep APK out of source history; attach artifact/release separately. The workflow is .github/workflows/android-ci.yml. Linux host tests load system SQLite; Android uses a bundled SQLite binary. See PHASE_0_REPORT.md for actual status.

## References
- Flutter architecture guide: https://docs.flutter.dev/app-architecture/guide
- Flutter build/release: https://docs.flutter.dev/deployment/android
- Android notification permission: https://developer.android.com/develop/ui/views/notifications/notification-permission
- Android alarms: https://developer.android.com/develop/background-work/services/alarms
- GitHub Actions artifacts: https://docs.github.com/en/actions/concepts/workflows-and-actions/workflow-artifacts

## Phase 1 implementation
Garage and odometer use one straightforward Drift repository, Riverpod providers, immutable domain models and ordinary Material forms. Selection is stored separately from the theme. Android retains bundled SQLite; the system-SQLite experiment is not merged. Photo selection uses the platform gallery; a resized, re-encoded image is stored in the app-private directory. No network or Bluetooth dependency is added for app functionality.

Native Phase 2.5.2: ServiceRepository coordinates service header/items and selected maintenance events in a single SQLite transaction; MaintenanceRepository provides current recommendations and latest-basis cycle cleanup. The ServiceScreen uses native Views and existing due calculation for previews. No new framework, storage schema or runtime dependency.


Native Phase 2.5.3: ServiceScreen provides history/detail subnavigation with a 20-card bounded query (+1 lookahead) and targeted record lookup. MainActivity restores the vehicle/detail/page in saved navigation state. ServiceRepository handles protected/archived read-only behavior and atomic confirmed deletion with existing cycle reconciliation; no new schema/runtime framework.


Native Phase 2.6.1: ReminderPreferences stores global settings in app-private SharedPreferences, ReminderNotifications wraps Android NotificationManager/channels and explicit test notification, ReminderSettingsScreen uses native Views. No background scheduler, extra runtime dependency, SQLite schema change or Flutter plugin. Android 13+ permission requested only by explicit opt-in; Android 24–32 handled by platform notification settings. Future inexact scheduling/reconciliation remains gated.


Native .07/.08: ReminderRules derives eligibility from existing effective due values and notification settings; ReminderScheduler uses a single inexact daily Android alarm and serial background reconciliation after committed write callbacks/settings/resume. ReminderNotifications stable tags and private reminder_delivery preference records control deduplication. Existing SQLite maintenance_snoozes stores cycle-bound UTC expiration, read as active only if matching baseline and unexpired. No foreground service, runtime dependency or schema migration; reboot/time changes/grouping/deep links .09.

Native .09: ReminderNotifications groups stable tagged children by vehicle ID and maintains a native summary from visible children, alerting only on new deliveries; ReminderRoute encodes distinct explicit immutable Activity intents. MainActivity validates vehicle/schedule association before selecting and navigating. Existing ReminderReceiver handles boot, time/timezone and package replacement through the same serialized reconciliation, with normal boot permission only. No persistent worker/service, exact alarm, schema or dependency change.

Native .02: FuelRepository and ExpenseRepository on system SQLite, separate simple native screens; FuelStatsAccumulator streams chronological fuel records for the selected period, integer/decimal computations, no persistent aggregates or chart library. Fuel shared reading transaction and post-commit reminder callback reuse existing logic.

Native .05: ExpenseReport read model derives source totals (BigInteger aggregate, half-up per service line), no persisted transactions/summary. Report materializes filtered entries, then groups/pages Views; Home uses only current month. Native bars use weighted layout, labels with actual IDR. PriorPurchase validation runs inside service/manual expense transaction alongside v8 FK; no external dependencies.

### Native Quick Tools (Phase 4.1)
A non-exported InclinometerActivity owns the SensorManager listener; Home only checks sensor presence and never subscribes. Gravity is preferred, accelerometer fallback is low-pass filtered, orientation and calibration are pure math in Inclinometer.kt. Listener registration on resume, unregistration and stale callback cancellation on pause. No database writes, permission, dependency, sensor service or persisted calibration.

Animated 4.1 revision: HorizonView holds only current/target tilt, reusable Canvas drawing objects and at most one scheduled motion step (~34 ms). Stops when settled, cleared or detached. Activity owns acquisition and clears the view with invalid/stale readings and pause. No new dependencies/assets or sensor pipeline changes.

.02 supersedes HorizonView with two VehicleGaugeView instances (roll front profile, pitch side profile). Each has its own scalar target, reusable Canvas paths/paint and at most one 34 ms motion callback; callbacks stop when settled, cleared or detached. Activity still owns sensor acquisition and reference calibration; no new dependencies or assets.

Native .04 BackupArchive streams a bounded ZIP with v1 manifest, checkpointed SQLite v8 and referenced vehicle photos; BackupRestore serializes closed-store snapshot/restore with ReminderScheduler using a process-local lock. Restore remaps photos to new UUIDs before a same-directory DB rename; synced original DB and reminder preferences plus a pending marker enable rollback before Store opens. The marker is removed after database and synchronous settings commit; old photos removed only after commit. No schema or dependency change. Process interruption recovery is designed, not a proven hard-power-loss guarantee.

Native .06: Store.serviceBook creates a single-car read-only SQLite snapshot using existing repositories/expense aggregation; pure ServiceBook text model and native PdfDocument A4 renderer with bounded pages. ServiceBookActivity owns options, worker and first-page preview; non-exported ServiceBookProvider grants only generated PDF cache files, SAF/PrintManager handle export/print. No schema/dependency change.
