# CarBuddy native Kotlin migration

The prototype was accepted as the technology direction after the owner tested it on a head unit. This branch is the isolated migration project; historical diagnostic experiments remain on their original branches.

- Native Kotlin Android Views, API 24 minimum, compile/target 36.
- System SQLite, original schema v4 generated from Drift snapshot and template seeds; native v5 migration makes service item price nullable, v6 fuel and v7 manual expenses (no Flutter SDK needed).
- Test package `com.carousis.carbuddy.kotlintest`, stable certificate, ABI-independent APK. No production DB import or overwrite.
- Checkpoint 3: maintenance dashboard and schedule management; K1 and K2 accepted on phone. K3 CI and device verification pending. Robolectric runs test-only repository and screen tests; no release runtime dependency. See [migration plan](../docs/KOTLIN_MIGRATION.md) for scope, acceptance and next checkpoints.

Local build with Java 21, Gradle 9.5.0 and Android SDK:

```sh
python3 scripts/generate_native_schema.py
gradle -p kotlin-prototype :app:testDebugUnitTest :app:lintRelease
gradle -p kotlin-prototype assembleRelease
```

CI supplies release signing and verifies the actual APK package ID, certificate, native-library absence and size budget before publishing the test artifact.
