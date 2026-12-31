# CarBuddy

Tools for monitoring my cars — an offline-first personal vehicle management assistant for Android.

## Native Kotlin migration

Owner selected Kotlin following successful head-unit installation and reported 15 MB PSS. K1 native Garage and odometer accepted on phone. K2 (photos, theme, navigation, maintenance engine/repository) accepted by owner on phone. K3 maintenance dashboard and schedule management accepted by owner on phone. Owner chose a fresh independent Kotlin database without transferring Flutter data. A source audit identified parity and usability gaps before Phase 2.4. Owner accepted native .09 on phone. [Modern native UI direction](docs/NATIVE_UI_DIRECTION.md) .10 implements the shared styles, icon navigation and Home; build/device verification pending. .11+ and Phase 2.4 have not started. SQLite v4 remains unchanged. [Migration plan and phone acceptance tests](docs/KOTLIN_MIGRATION.md). The Kotlin test application has a separate ID; production Flutter is retained as a reference. The legacy Flutter status and build instructions below describe the previous implementation.

## Status

**Phase 2.3 baseline micro update (.05) implemented; verification pending.** Owner accepted Phase 2.2 and confirmed the .01 in-place update preserves data. Use test data until backup/recovery is established.

CarBuddy is intended for free personal use and sharing as an Android APK. It supports multiple cars, with manual odometer records, customizable maintenance, service history, repair tasks, personal spare-part catalog, fuel and expense reporting, manual tax records/reminders, personal workshop bookmarks, clinometer, PDF service book and local backup/restore. Basic read-only OBD2 diagnostics is deliberately deferred until after the core release.

No account, backend, cloud sync, ads, analytics, AI API, paid map SDK or community features. Core functionality must work offline. External map links may require connectivity in the receiving app.

## Documentation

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

## Development and builds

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


### .11 modernization update

Owner accepted .10 on phone and authorized .11 only. Garage and archived vehicle cards, active indicator, odometer history cards and vehicle/reading form labels reuse UiStyle. Existing actions, validation and dirty guards retained. No database, signing, package or dependency changes. Android compilation, lint, tests, APK size and device acceptance pending; no CI polling. Await .11 phone acceptance before .12; Quick Tools and Phase 2.4 remain paused.


### .12 modernization update

Owner accepted .11 on phone and authorized .12. Maintenance dashboard/status cards, detail, form headings and preview, and Settings appearance/system cards use existing UiStyle. Existing filters, review/save, validation and dirty guards retained. Thumbnail quality unchanged pending .13 review. No schema, signing, application ID or dependency changes. Source checks only; Android build/tests/lint and device acceptance pending. No CI polling. .13, Quick Tools and Phase 2.4 not started.
