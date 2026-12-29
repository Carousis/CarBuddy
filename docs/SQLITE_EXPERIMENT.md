# Android system SQLite experiment (not merged)

Owner authorized 2026-12-30. Main remains on Drift Flutter/bundled SQLite. Branch replaces only default query executor with drift_sqflite 2.0.1, path_provider 2.1.6, same schema and file path. Host tests still use injected NativeDatabase; Android FFI is not used (sqlite3 process hook avoids packaging its library). No private Android native API is loaded. Check actual APK contains no libsqlite3.so/libsqlcipher.so. The drift_sqflite package declares a 20 KB test database asset; review if adopting. Its license is MIT, verified from package archive. First valid CI run resolved sqflite 2.4.8 and sqflite_android 2.4.8; downloaded exact resolved lockfile and committed it. Existing common dependency versions unchanged. Subsequent CI enforces lockfile.

Compare ARM64 release file bytes and GitHub artifact ZIP against main, same SDK/toolchain and level 6. Performance benchmark uses standalone entrypoint only for disposable emulator builds: same x86_64 release code on a single API 35 emulator, one warmup + five timed trials for each backend, open, 1000 batched inserts, 100 reads, 50 two-statement transactions, FK checks, intentional rollback, aggregate integrity and reopen persistence. Report SQLite version, journal mode/synchronous and median microseconds, all samples. Emulator measurements are indicative, not ARM64 device timings; device smoke tests and cross-version upgrade checks still required. No user data; app cleared ONLY on CI emulator. No merging or Phase 1 until owner reviews results. Baseline commit c66303e80faf4b91cad21566bec16c969a4fa0d5.

## Actual build evidence

Main baseline: [run 52628585638](https://github.com/Carousis/CarBuddy/actions/runs/52628585638), ARM64 APK 19,199,435 bytes, ZIP level 6 9,238,121 bytes. Experimental run [52629331175](https://github.com/Carousis/CarBuddy/actions/runs/52629331175), source c2a7b50d004877e25374597cef70e3c88199ea45: format, analysis, five host tests, ARM64 release build, size/ABI and no-bundled-SQLite check passed. Exact lockfile resolved in that run committed in subsequent branch commit.

| Metric | Bundled | System |
|---|---:|---:|
| ARM64 APK bytes | 19,199,435 | 17,183,870 |
| ZIP bytes | 9,238,121 | 8,238,673 |
| Native SQLite bytes | 1,762,768 | 0 |
| Dart AOT bytes | 5,506,008 | 5,243,864 |
| Android DEX bytes | 244,390 | 255,457 |

APK saving 2,015,565 bytes (10.50%), ZIP saving 999,448 bytes (10.82%). [Experiment APK ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52629331175/artifacts/18190746479); [size report](https://github.com/Carousis/CarBuddy/actions/runs/52629331175/artifacts/18191085904); SHA256 f3a0923f69bccf99e9510010a8143eefc45dbddfd9ae216b2ba4e31cd2f79e11. Test-only APK signed with ephemeral debug key; do not use real records.

## Benchmark initial attempt

Both x86_64 release benchmark APKs compiled successfully. API 35 emulator failed to find the newly created AVD in its search path, resulting in adb wait timeout (124); no database runtime tests or timings from that attempt. [Emulator log](https://github.com/Carousis/CarBuddy/actions/runs/52629331175/artifacts/18191905535). Retry separated into sqlite-benchmark.yml with explicit AVD/user home and early emulator process check. No architecture adoption yet.
