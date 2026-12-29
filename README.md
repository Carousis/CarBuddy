# CarBuddy

Tools for monitoring my cars — an offline-first personal vehicle management assistant for Android.

## Status

**Phase 0 — CI build successful; owner device acceptance pending.** Only the technical prototype is implemented. Phase 1 is not authorized. Use test data only until stable signing and backup/recovery are established.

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
- [Changelog](CHANGELOG.md) — project changes.

## Development and builds

Flutter 3.50.4 / Dart 3.14.4, Android application ID `com.carousis.carbuddy`, Android API 24 minimum / 36 compile and target (Flutter defaults). Pinned dependencies and lockfile are committed. See [Phase 0 verification](docs/PHASE_0_REPORT.md) for results and manual test steps.

```sh
flutter pub get --enforce-lockfile
dart format --output=none --set-exit-if-changed lib test
flutter analyze --no-pub
flutter test --no-pub
flutter build apk --debug --no-pub
```

Linux tests require system SQLite (`libsqlite3-dev` on Debian/Ubuntu). Android uses the bundled SQLite configured by the package. Drift generated source is committed; after changing tables run `dart run build_runner build` and export the schema snapshot. GitHub Actions builds and uploads the disposable debug APK. View the [Android CI workflow](.github/workflows/android-ci.yml) and [Actions runs](https://github.com/Carousis/CarBuddy/actions). The [first successful Phase 0 APK artifact](https://github.com/Carousis/CarBuddy/actions/runs/52615992942/artifacts/18185376036) is available from [run 52615992942](https://github.com/Carousis/CarBuddy/actions/runs/52615992942) (artifact retention 14 days). Debug artifacts are not stable releases: ephemeral signing can prevent in-place updates.

The existing [license](LICENSE) is retained. No license changes are made by this planning baseline.
