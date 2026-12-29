# CarBuddy

Tools for monitoring my cars — an offline-first personal vehicle management assistant for Android.

## Status

**Planning complete; implementation not started.** The product owner must explicitly authorize Phase 0 after reviewing the documentation. No APK or working application is available yet.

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

Flutter/Dart, Android, SQLite/Drift, Riverpod and Material 3 are planned. Phase 0 will establish the exact SDK versions, application ID, dependencies and GitHub Actions workflow. Once the project exists, the intended workflow is dependency resolution, formatting, static analysis, automated tests, APK build and artifact upload. The owner tests APKs on a physical Android device. Do not treat the intended build steps as currently available commands.

The existing [license](LICENSE) is retained. No license changes are made by this planning baseline.
