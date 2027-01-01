# Phase 6 — OBD2 incremental scope

Approved on 2027-01-01 WIB. Owner authorized **6.0 only**: consolidate the stable personal Kotlin baseline into main, route CI to Kotlin Native, create a separate experimental branch and update documentation. No OBD implementation authorized. The owner does not currently have an OBD adapter for testing.

## 6.0 — Branch and CI transition

- Baseline: `515002c8e599e62701f2761b0e9871d3655c91f6` (0.0.5.04-kotlin) from `migration/kotlin-native`. Former main tip `76af505cd0207de27a84cc241a58f9baee91ce0b` is an ancestor (83 commits ahead / 0 behind). Prepare the documentation and CI transition on top of the migration tip, then fast-forward main directly to the prepared commit; do not first push a main commit with the legacy Flutter-only CI. No force push, merge conflict resolution or deletion of historical branches needed.
- `main`: stable personal native baseline, version 0.0.5.04-kotlin. `migration/kotlin-native`: retained historical Phase 5 tip. `feature/obd2`: new branch from the updated main commit for future experiments; initially identical content.
- Kotlin Native CI (`.github/workflows/kotlin-prototype.yml`) triggers on pushes to main and feature/obd2; manual dispatch runs only on these branches. Retain native test/lint, schema comparison, signing, package/certificate/versionCode/25 MB checks, ZIP compression 6 and APK basename derived from versionName. No Flutter or NDK setup in native workflow.
- Legacy Flutter workflow is retained and restricted to the historical phase-2.1-database branch (push, PR base, guarded manual dispatch). Old branches keep their original workflows. No historical Flutter source/history removed. Current main is Kotlin Native; legacy project remains for reference and schema generation.
- No package ID, signing identity, application version, runtime dependency, Android permission, schema, source directory or runtime implementation change. Do not install experimental APKs over the working app without owner direction; signed artifacts retain the same package ID and therefore are not side-by-side installs.
- Verification before ref updates: local host tests 13/13 PASS; schema generator 14 base tables/11 indexes/10 templates, unchanged blob c712eaa61e9b610b896149cadad91daaa3b0f6b7. Both YAML workflows parse; 23 shell run blocks pass bash syntax validation (GitHub expressions replaced with placeholders for syntax checking). Static branch trigger/job guard checks PASS. Android SDK/Gradle/ADB absent; real GitHub Actions execution, build, signing, artifact upload and physical acceptance not verified here. No CI polling. No new APK installation required for 6.0. Phase 5 physical-device caveats remain in its final regression report.

## Proposed small steps (6.1+ require separate owner authorization)

| Step | Scope | Hardware gate |
| --- | --- | --- |
| 6.1 | Small transport interface, explicit connection state, cancellation and simulator with deterministic fixtures. | No adapter; simulated data only. |
| 6.2 | ELM327 framing/command sequencing, timeout and response parsing/decoding tests. Start with RPM, speed, coolant, engine load, throttle, intake temperature and control-module voltage if supported. | No adapter for fixture tests; not real ECU validation. |
| 6.3 | Native portrait/landscape live dashboard, efficient bounded refresh, unavailable/stale/error states and explicit SIMULATION label; no records written from simulator. | No adapter; stop development after this step until hardware is available unless owner changes scope. |
| 6.4 | Bluetooth Classic adapter pairing/connection, permissions, supported PID discovery, real ECU readings, disconnect/reconnect and no-adapter behavior. | Actual ELM327 and owner's car required. Indonesian Suzuki Aerio 2004 protocol/PID support unknown until validated. |
| 6.5 | Read-only DTC and supported freeze-frame information; unknown codes/data remain unknown. | Real adapter and ECU validation. No code clearing. |
| 6.6 | Local selected-sensor logging and lightweight graphs/CSV; decide retention, storage/backup and alerts separately before implementation. | Real sample validation first. |
| 6.7 | Relevant regression, hardware acceptance and release review; merge only with owner approval. | Physical evidence and owner signoff. |

Read-only diagnostics; no vehicle commands/ECU coding, DTC clearing, automatic odometer replacement, background tracking, cloud/backend or speculative multi-car scope. Preserve the daily-use app without an adapter. Simulator outputs must never be treated as live readings, saved as genuine vehicle data or used for real-world alerts. Keep native code simple and avoid new dependencies unless explicitly justified. Existing Phase 6 tests in TEST_PLAN.md remain relevant; exact schema/permission changes and supported protocols are deferred until approved.

Phase 6.0 is a repository transition, not an OBD release or claim of hardware support. A stable 1.0 version label/public distribution remains a separate owner decision. Do not advance to 6.1 or merge OBD experiments into main without owner direction.

## Personal baseline maintenance before 6.1

Owner authorized 0.0.5.05 rolling fuel estimates, sample confidence and reset on main with sync to feature/obd2. See [fuel estimate revision](FUEL_ESTIMATION.md). Phase 6.1 remains gated; 6.0 branch history above is unchanged.

## Owner update — 2027-01-01

OBD is deferred; focus on personal core on main. Owner requests removal of feature/obd2, which had no OBD-only commits at baseline .05. No sync or OBD implementation; recreate a feature branch when explicitly authorized. Historical Phase 6.0 notes above are retained.
