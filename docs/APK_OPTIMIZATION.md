# APK and asset optimization

Applies from Phase 0 onward. CarBuddy is an offline-first personal utility: avoid unnecessary code, native libraries and bundled assets.

## Distribution and measurement

- Owner test builds use a single-ABI ARM64 (`arm64-v8a`) optimized release APK, not a universal debug APK. Debug remains available for developers locally. Other ABIs may be built separately when needed; do not bundle every ABI in the default download.
- Command: `flutter build apk --release --target-platform android-arm64 --split-per-abi --analyze-size --no-pub`. Flutter output: `build/app/outputs/flutter-apk/app-arm64-v8a-release.apk`. CI uses permanent signing and renames the verified APK to `car_buddy_MAJOR.MINOR.PATCH.MICRO_arm64_release.apk`; micro has two digits. This is still a test release; use test data until recovery is verified.
- GitHub artifact ZIP uses compression level 6; native libraries remain uncompressed in the signed APK for direct loading. Local simulation of the exact 19,199,435-byte Phase 0 APK produced a 8,907,847-byte outer ZIP at level 6; actual CI ZIP size may differ. Do not alter the APK after signing.
- CI measures the actual APK file in bytes, verifies the ABI and AOT library, reports compressed/uncompressed ZIP entry groups, largest entries and SHA-256, and attaches the Flutter DevTools size analysis JSON. The APK, GitHub artifact ZIP and installed size are different metrics; do not compare them interchangeably.
- Initial Phase 0 budget: <= 25,000,000 bytes (25 MB decimal). Future provisional targets: MVP <= 30 MB, feature-complete <= 40 MB; revise only with measured evidence and owner approval. Current CI budget stays in force until explicitly revised. Investigate unexpected growth, review the largest entries and Dart analysis diff before accepting each phase; never remove needed functionality just to meet a number.
- Inspect size reports with Dart DevTools (`dart devtools --appSizeBase=path/to/apk-code-size-analysis.json`); record measured baselines, deltas, and reasons for new dependencies in phase reports. Preserve icon tree shaking and default release optimizations. Test shrink/obfuscation changes and native plugin compatibility before enabling additional rules; no size-driven changes to signing, privacy, backup or data safety.

## Phase 0 measured baseline (2026-12-30)

19,199,435 bytes (19.20 MB / 18.31 MiB), ARM64 release mode, passed 25 MB budget. [Successful CI run](https://github.com/Carousis/CarBuddy/actions/runs/52622566579); [Hash/entry report and DevTools analysis archive](https://github.com/Carousis/CarBuddy/actions/runs/52622566579/artifacts/18187163000) (report only); [APK ZIP](https://github.com/Carousis/CarBuddy/actions/runs/52622566579/artifacts/18188311655). See [Phase 0 report](PHASE_0_REPORT.md) for build SHA and breakdown. Use this exact-byte baseline in subsequent phase comparisons. Owner device acceptance still pending.

## Bundled asset rules

- Prefer Material icons (constant references for tree shaking), native UI shapes and existing Flutter widgets; use simple vector artwork only when useful. No duplicate icon packs, unused font weights, full icon fonts or decorative stock-photo libraries. Avoid adding a rendering library solely for an SVG or single icon; prefer native widgets or appropriately exported assets.
- Use WebP for photographic/illustrative raster assets when quality permits; PNG for crisp transparency or exact pixel graphics when appropriate. Resize to actual rendered physical pixels including needed density variants, do not bundle full-resolution originals or redundant variants; inspect on representative devices/light/dark. Keep editable source artwork outside the runtime asset set. For each asset record purpose, license, file size, dimensions; exclude unused files, design sources, debug fixtures and unnecessary fonts from pubspec asset declarations.
- Provisional review thresholds: investigate bundled images over 250 KB and cumulative new bundled artwork/fonts over 1 MB per phase (not automatic rejection). Limit supported local fonts/weights to required scripts; preserve readability and offline coverage. Prefer system fonts where adequate.
- Future user photos (vehicles, receipts) are local data, not APK assets. Resize/compress managed copies to a sensible display resolution (starting point longest edge 1600 px, quality ~80 for lossy encoding; receipt legibility checked, allow higher quality where needed), remove unnecessary location/EXIF metadata, generate thumbnails on demand, avoid duplicate copies and decode at display size. Never modify the source file, silently discard needed receipt detail, or delete referenced data. Apply managed-file lifecycle and backup rules; validate quality, storage and recovery before implementation. No network image fetch required.
- Do not bundle sample cars, receipt images, OBD datasets, map SDKs, or other feature assets before their authorized phase. Use small synthetic test fixtures outside runtime assets. Audit licenses for any packaged assets.
- No asset optimization may compromise accessibility, user data, offline operation or PDF legibility.

## Reviewer checklist

- [ ] Single ABI and release build verified; APK byte count and hash recorded.
- [ ] Compare APK and asset groups against last accepted baseline; justify growth.
- [ ] Audit new dependency, native libraries, images/fonts and asset declarations; remove unused items.
- [ ] Verify visual quality/readability and local storage/backup behavior where applicable.
- [ ] Run prior regression tests and owner device tests; size alone is not acceptance.

## Phase 1 measurement (2026-12-30)
ARM64 APK 20,090,487 bytes (+891,052 / 4.64% vs Phase 0); level-6 artifact ZIP 9,622,330 bytes (+384,209 / 4.16%). 25 MB byte gate passed. Engine and SQLite unchanged; Dart AOT 6,357,976 bytes; Flutter app assets 123,731 bytes, package assets 5,262 bytes. No bundled images; user photo selected from device and resized/re-encoded before private storage. Existing package versions unchanged; gallery picker introduced with platform transitives. [CI run](https://github.com/Carousis/CarBuddy/actions/runs/52635757818); [full size report](https://github.com/Carousis/CarBuddy/actions/runs/52635757818/artifacts/18193062210). Installed size was not measured. Retain bundled SQLite and download ZIP level 6.


## Native Kotlin migration

K1 signed ABI-independent APK: 669,692 bytes; level-6 ZIP: 662,869 bytes. K2 retains the same 25 MB cap, no native libraries or runtime dependencies. User photos are private local files, not packaged assets; input capped at 20 MiB and decoded at sampled dimensions before PNG storage. Robolectric is test-only. K2 actual release APK size and delta pending CI; see [migration report](KOTLIN_MIGRATION.md).


K3: add only native Views and small Kotlin screen/form logic; no bundled artwork, native libraries or dependency changes. K2 owner confirmed successful phone install; measured K2 and K3 APK sizes/delta are not independently recorded. Keep the existing 25 MB cap and ZIP compression 6.


Native .06: platform NotificationManager and SharedPreferences, no new assets, native libraries or runtime dependencies; existing vector small icon reused. 25 MB cap, universal APK, signing and ZIP compression 6 unchanged. Actual APK size/delta pending CI; no polling.


Native combined .08: one inexact AlarmManager alarm, short serialized reconciliation, existing SQLite snooze table and preference-only delivery metadata. No assets/native libraries/dependencies or schema change, no foreground service or polling. Existing 25 MB cap and ZIP compression 6 remain; actual size/delta pending CI.

Native .09: reuse the daily alarm/receiver; native Notification groups and explicit Activity routes, no assets or runtime dependencies. Normal boot permission only; actual signed APK bytes/delta pending CI.

Native 0.0.4.02: two native Canvas gauges replace the horizon; no bundled artwork, new dependencies or native libraries. 25 MB signed APK cap and level-6 artifact compression unchanged; actual APK bytes/delta not measured locally, CI not polled.

Native .04: Android Storage Access Framework, SQLite, standard ZIP/JSON streams; no runtime dependencies, assets, native libraries or new permissions. Streaming copy, bounded archive (512 MiB total, 256 MiB DB, 16 MiB/photo, 1000 referenced photos), private staging; APK byte/delta pending CI. 25 MB cap and ZIP level 6 unchanged.

Native .06 PDF uses platform PdfDocument/PdfRenderer, read-only non-exported ContentProvider, SAF and PrintManager; no added assets/runtime libraries/permissions. Optional existing 216px photo thumbnail, first-page preview 420px bitmap, cap 200 pages; raw APK bytes/delta not measured locally, existing 25 MB budget and compression level 6 retained.

Native 0.0.5.10 branding: owner-approved generated artwork (no external third-party assets). Only two local drawable-nodpi WebP derivatives are bundled: `ic_carbuddy.webp` (288×288, lossy quality 90, 19,292 bytes) shared by header/legacy launcher/adaptive foreground; `carbuddy_wordmark.webp` (576×133, lossless alpha, 74,978 bytes) for shared header. Total 94,270 bytes (~96.25% smaller than the 2,513,651-byte original PNGs, not the actual APK delta). Trim source margins; preserve original Library artwork outside the runtime bundle. Approximate maximum decoded 32-bit pixel storage for both: 638,208 bytes, excluding platform overhead; no full-resolution assets, additional density copies, native libraries or dependencies. Existing 25 MB signed APK cap and level-6 ZIP unchanged. Actual APK size/delta and PSS pending Android build/device; no CI polling.
