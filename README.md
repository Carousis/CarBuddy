# CarBuddy

Tools for monitoring my cars — an offline-first personal vehicle management assistant for Android.

## Status

**Phase 1 accepted by owner; Phase 2.1 - Maintenance database foundation in progress.** Use test data only until stable signing and backup/recovery are established.

CarBuddy is intended for free personal use and sharing as an Android APK. It supports multiple cars, with manual odometer records, customizable maintenance, service history, repair tasks, personal spare-part catalog, fuel and expense reporting, manual tax records/reminders, personal workshop bookmarks, clinometer, PDF service book and local backup/restore. Basic read-only OBD2 diagnostics is deliberately deferred until after the core release.

No account, backend, cloud sync, ads, analytics, AI API, paid map SDK or community features. Core functionality must work offline. External map links may require connectivity in the receiving app.

## Documentation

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

Linux tests require system SQLite (`libsqlite3-dev` on Debian/Ubuntu). Android uses the bundled SQLite configured by the package. Drift generated source is committed; after changing tables run `dart run build_runner build` and export the schema snapshot. GitHub Actions builds and uploads a disposable ARM64 release-mode APK and size analysis. View the [Android CI workflow](.github/workflows/android-ci.yml) and [Actions runs](https://github.com/Carousis/CarBuddy/actions). The 25 MB APK size budget is enforced in CI. Phase 1 ARM64 APK measured 20,090,487 bytes (20.09 MB); ZIP download 9,622,330 bytes. [Download Phase 1 test APK ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52635757818/artifacts/18192518009) or [inspect size report](https://github.com/Carousis/CarBuddy/actions/runs/52635757818/artifacts/18193062210). Release-mode test APKs still use disposable debug signing; ephemeral signing can prevent in-place updates. Do not enter real records.

The existing [license](LICENSE) is retained. No license changes are made by this planning baseline.
