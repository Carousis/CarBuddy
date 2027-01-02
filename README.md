# CarBuddy

Tools for monitoring my cars — an offline-first personal vehicle management assistant for Android.

## Current project

CarBuddy Personal **0.0.5.16-kotlin** (Kotlin Native, Android Views, system SQLite) is the owner-approved UI cleanup candidate on `main`: all twelve pitch changes, 202/202 local native regression and release lint PASS before the version-only bump. .15 is the previous candidate with display-only regional settings and REG-11 localized fallback. .14 compacts history and detail screens, collapses advanced fuel/notification options, and adds Settings → Appearance → Date format (default dd/MM/yyyy). .13 removes redundant vehicle labels from personal-mode screens and forms. .12 fixes soft vehicle profile thumbnails by decoding to the actual display density and square crop. .11 fixes valid same-day historical Service/Fuel/Quick Complete entries without decreasing current mileage. .10 replaces the launcher icon and shared header wordmark with the approved optimized artwork. .09 expands icons to compact Home/Maintenance actions, schedule reminders and Quick Tools; see [native UI direction](docs/NATIVE_UI_DIRECTION.md). [Fuel estimation revision](docs/FUEL_ESTIMATION.md) describes parallel long-term and recent adaptive fuel estimates, quality confidence, passive anomaly hints and non-destructive recalibration; see [final Phase 5 regression](docs/PHASE_5_FINAL_REGRESSION.md) for remaining physical-device verification. The legacy Flutter files and `migration/kotlin-native` history are preserved. Kotlin CI builds `main`; Flutter CI is limited to the historical branch. The native project stays in `kotlin-prototype/`. Do not change the package ID/signing or uninstall the working app.

[Phase 6.0 and OBD2 roadmap](docs/PHASE_6_SCOPE.md): OBD is deferred while the personal core matures; the owner requested removal of the unused experimental branch. No OBD code or Bluetooth permissions have been added. The owner has no adapter yet; each later subphase requires authorization.

## Native Kotlin migration (historical)

Owner selected Kotlin following successful head-unit installation and reported 15 MB PSS. K1 native Garage and odometer accepted on phone. K2 (photos, theme, navigation, maintenance engine/repository) accepted by owner on phone. K3 maintenance dashboard and schedule management accepted by owner on phone. Owner chose a fresh independent Kotlin database without transferring Flutter data. A source audit identified parity and usability gaps before Phase 2.4. Owner accepted native .09–.13 on phone. [Modern native UI direction](docs/NATIVE_UI_DIRECTION.md): .10 Home/navigation, .11 Garage/odometer and .12 Maintenance/Settings are accepted. .13 implements adaptive landscape navigation, rotation-safe in-memory forms, restored navigation state and a smaller Home reading query; owner accepted .13 on phone; CI details were not independently inspected. True Activity/process destruction can still lose uncommitted drafts. Phase 2.4 Quick Complete (0.0.2.00) installed on owner phone; requested .01 revision makes actual odometer mandatory in Quick Complete and correction. .01 accepted on phone; Android CI not independently inspected. Phase 2.5.1 .02 adds standalone Service Records from Home and Maintenance, editable flexible items and unknown costs, with a non-destructive native SQLite v4→v5 migration. Phase 2.5.2 .03 adds optional manual selection of multiple maintenance tasks, current Due/Due Soon/Overdue recommendations and next regular interval previews. Linked services can be edited atomically in the service form; simple Quick Complete retains its original shortcut. Phase 2.5.3 .04 implements per-vehicle Service History, paged cards and read-only detail, edit/confirmed deletion with maintenance reconciliation, and archived-vehicle history (read-only). Owner accepted .04 on phone and requested .05 full-page Record/Edit Service (scrollable native form, fixed Save/Cancel, dirty-back protection); .05 accepted by owner on phone. Phase 2.6.1 (.06) notification foundation: owner accepted .05 on phone and authorized Phase 2.6. Settings, Android permission/channels and explicit test notification implemented; no automatic scheduling yet. Owner accepted .06 on phone and authorized .07 automatic reminders and .08 snooze together. Both implemented in combined build 0.0.2.08; no separate .07 APK checkpoint. .08 Android CI tests/lint/build passed ([run 52913073612](https://github.com/Carousis/CarBuddy/actions/runs/52913073612)). Owner reported .08 and .09 safe on phone on 2026-12-31 and authorized .10 final regression; individual device test outcomes were not reported. .09 CI not independently inspected. .10 accepted as safe by owner on 2026-12-31; individual device/CI results not reported. Owner approved Phase 3 and authorized combined 3.1–3.3 (.02), then 3.4–3.6 (.05) while testing .02. Quick Tools now starts in Phase 4.1. [Migration plan and phone acceptance tests](docs/KOTLIN_MIGRATION.md). The Kotlin test application has a separate ID; production Flutter is retained as a reference. The legacy Flutter status and build instructions below describe the previous implementation.

See the [QA checklist for every implemented feature](docs/QAChecklist.md) and the [Phase 2.6 scope and verification](docs/PHASE_2_6_SCOPE.md), [Phase 2.5 scope and verification](docs/PHASE_2_5_SCOPE.md), [Phase 2.4 scope and verification](docs/PHASE_2_4_SCOPE.md) and the [final Kotlin migration review](docs/KOTLIN_FINAL_REVIEW.md) for remaining risks and verification limits.

**Phase 5 native baseline: 0.0.5.04 (Phase 5.4–5.6).** Single-car personal dashboard, Car Profile in Settings, compact Home, native expense/fuel charts, maintenance interval bars and CarBuddy launcher icon/wordmark. Garage UI is disabled; underlying data remains. [Phase 5.3 scope](docs/PHASE_5_3_SCOPE.md). Owner accepted .03 UI for now. .04 adds on-demand Settings → Device diagnostics and a text report with real device memory/startup, page transitions and synthetic SQL benchmark; [Phase 5.4 scope](docs/PHASE_5_4_SCOPE.md). No ADB required. [Audit](docs/PHASE_5_AUDIT.md) · [Integration and calculation report](docs/PHASE_5_2_REPORT.md). Prior .04 CI succeeded and the owner supplied head-unit diagnostics. Current CI reruns and case-specific physical verification remain unverified; no reinstall needed for Phase 6.0.

## Legacy Flutter status

**Phase 2.3 baseline micro update (.05) implemented; verification pending.** Owner accepted Phase 2.2 and confirmed the .01 in-place update preserves data. Use test data until backup/recovery is established.

CarBuddy is intended for free personal use and sharing as an Android APK. It supports multiple cars, with manual odometer records, customizable maintenance, service history, repair tasks, personal spare-part catalog, fuel and expense reporting, manual tax records/reminders, personal workshop bookmarks, clinometer, PDF service book and local backup/restore. Basic read-only OBD2 diagnostics is deliberately deferred until after the core release.

No account, backend, cloud sync, ads, analytics, AI API, paid map SDK or community features. Core functionality must work offline. External map links may require connectivity in the receiving app.

## Documentation

- [Localization and regional settings](docs/LOCALIZATION_SCOPE.md) — approved scope, audit, incremental checkpoint and remaining implementation.

- [Flutter–Kotlin parity audit](docs/FLUTTER_KOTLIN_PARITY_AUDIT.md) — source comparison, gaps and UI discussion.
- [Product specification](docs/PRODUCT_SPEC.md) — requirements and business rules.
- [Application flow](docs/APPLICATION_FLOW.md) — navigation and workflows.
- [Architecture](docs/ARCHITECTURE.md) — technical approach and proposed dependencies.
- [Data model](docs/DATA_MODEL.md) — logical schema, relationships and invariants.
- [Roadmap](docs/ROADMAP.md) — phase boundaries and exit gates.
- [Test plan](docs/TEST_PLAN.md) — acceptance and regression tests.
- [Agent instructions](AGENTS.md) — mandatory working rules.
- [APK and asset optimization](docs/APK_OPTIMIZATION.md) — size budget, measurement and asset guidelines.
- [Android signing](docs/SIGNING.md) - owner-only signing secret setup and update checks.

- [Phase 1 verification](docs/PHASE_1_REPORT.md) - implementation and verification status.
- [Phase 2.1 database verification](docs/PHASE_2_1_REPORT.md) - schema and test status.
- [Phase 2.2 verification](docs/PHASE_2_2_REPORT.md) - maintenance engine and APK versioning.
- [Phase 2.3 scope and verification](docs/PHASE_2_3_SCOPE.md) — incremental roadmap and acceptance criteria.
- [Changelog](CHANGELOG.md) — project changes.

## Legacy Flutter development and builds

Flutter 3.50.4 / Dart 3.14.4, Android application ID `com.carousis.carbuddy`, Android API 24 minimum / 36 compile and target (Flutter defaults). Pinned dependencies and lockfile are committed. See [Phase 0 verification](docs/PHASE_0_REPORT.md) for results and manual test steps.

```sh
flutter pub get --enforce-lockfile
dart format --output=none --set-exit-if-changed lib test
flutter analyze --no-pub
flutter test --no-pub
flutter build apk --release --target-platform android-arm64 --split-per-abi --analyze-size --no-pub
```

Linux tests require system SQLite (`libsqlite3-dev` on Debian/Ubuntu). Android uses bundled SQLite. Drift generated source is committed; after changing tables run `dart run build_runner build` and export the schema snapshot. [Android CI](.github/workflows/android-ci.yml) builds a permanently signed ARM64 test APK and size analysis (25 MB budget). Download from [Actions runs](https://github.com/Carousis/CarBuddy/actions); APK and artifact names follow `car_buddy_0.0.1.00_arm64_release.apk`. In `pubspec.yaml`, `0.0.1+0` means version 0.0.1, micro 00; use `+1` for micro 01. CI uses its increasing run number as the Android versionCode, independent of that display version. Do not enter real records before backup/recovery is verified.

The existing [license](LICENSE) is retained. No license changes are made by this planning baseline.


Native Phase 3.1–3.3: combined 0.0.3.02 candidate, see [phase scope and verification](docs/PHASE_3_SCOPE.md). Owner reported .05 installed and safe on phone on 2026-12-31; separate .02 acceptance and individual cases not reported. Owner authorized Phase 3.7 (.06) final regression. Host checks passed; Android CI/device cases were not independently verified.

Owner reported 0.0.3.06 installed and safe on phone on 2027-01-01; general acceptance of Phase 3.7, not individual QA outcomes or independently verified CI. Owner authorized Phase 4.1 (0.0.4.00) Quick Tools and Inclinometer with disabled entry and explicit explanation if sensors are unavailable. See [Phase 4 scope](docs/PHASE_4_SCOPE.md). .00 implementation pending device and CI verification; do not begin 4.2 without approval.

Owner approved animated Inclinometer revision (0.0.4.01) on 2027-01-01, before Phase 4.2; .00 acceptance/CI not reported. See Phase 4 scope; no backup implementation or phase advancement yet.

Owner approved replacement of the artificial horizon with an off-road dual-vehicle gauge (0.0.4.02) on 2027-01-01. Still Phase 4.1; .01 visual design rejected, individual device/CI results not reported. See [Phase 4 scope](docs/PHASE_4_SCOPE.md) for verification and revised future versions. No Phase 4.2 work.

Native .04 combines Phase 4.2/4.3: Settings → Backup & Restore, versioned unencrypted .carbuddy ZIP through Android document picker, current schema v8, records/photos/reminder settings. Restore validates before explicit replacement and uses a rollback journal. See [Phase 4 scope](docs/PHASE_4_SCOPE.md) and QA; acceptance pending.

Owner authorized combined Phase 4.4 PDF service book and Phase 4.5 final regression on 2027-01-01 after reviewing .04 automated QA. No separate .05 APK; combined candidate 0.0.4.06. .04 automated CI passed but actual phone/head-unit backup/restore acceptance not reported; do not claim release or advance next phase until accepted.
