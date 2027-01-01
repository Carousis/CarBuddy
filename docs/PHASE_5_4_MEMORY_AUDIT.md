# Phase 5.4 — Native memory/lifecycle audit

Date: 2027-01-01. Reviewed baseline `b7ff907dd998747f69eb71898872c7b750df33ac` (0.0.5.04-kotlin), branch `migration/kotlin-native`. Owner accepts current practical performance and requested a source audit of memory leaks rather than further optimization. Scope: 43 production Kotlin files, native Android Views, resource acquisition/release and long-lived ownership. Reviewed the main source tree against the baseline Git blob hashes. No runtime changes recommended: no evidenced unbounded retention or missing release on the reviewed normal lifecycle paths.

## Findings

| Area / source | Static review result |
| --- | --- |
| Activities and views (`MainActivity`, screen classes, `FormDialog`, `ServiceBookActivity`) | Activity-owned screen helpers and view listeners; no process-wide Activity/View cache identified. Editor/discard/form cleanup on dismissal or teardown; render replaces view groups. Listener cycles on otherwise unreachable views are collectable. |
| Sensor and Canvas (`InclinometerActivity`, `VehicleGaugeView`) | Register on resume, unregister and cancel stale callbacks on pause; ignore events when not listening. Gauge uses a single scheduled frame, stops on detach and at convergence. No continuously accumulating animation callbacks. |
| SQLite (`Store`, repositories, `NativeDatabase`, `DiagnosticsSql`) | 45 rawQuery call sites accounted for with scoped cursor closure; model values copied out, no cursor retained by screens. Store closes on Activity teardown, failed open and scoped background usage; transactions end in finally. Synthetic DB helper, compiled statement and temporary DB are released. |
| Diagnostics (`PerformanceDiagnostics`) | Instance-owned Handler; bounded UI rounds. Draw and frame metric listeners removed, queued messages cleared and SQL worker interrupted on cancel. Generation check rejects obsolete completions. Main startup static value is a scalar, not a view/context. |
| Reminders (`ReminderScheduler`, notifications/receiver) | One intended process-lifetime executor; work uses application context and scoped Store. Broadcast completion in finally; no Activity reference retained by scheduler. |
| Backup/restore (`BackupArchive`, `BackupRestore`, `MainActivity`) | Scoped streams/ZIP/database handles and explicit helper closure; temporary previews cleaned on dismissal/teardown. Shared lock and open-store counter do not hold Activities. |
| Images/PDF (`PhotoStore`, `ServiceBookPdf`, `ServiceBookActivity`, `ServiceBookProvider`) | Subsampled images, bounded thumbnails, temporary bitmap recycling; PDF document/renderer/page/descriptor closure and preview bitmap disposal. Provider intentionally transfers returned cursor/descriptor ownership; print adapter owns document metadata rather than Activity. No global bitmap cache. |
| Dashboards and reports (`DashboardVisuals`, repositories, screen classes) | View-owned chart state; bounded chart series and paged history. Full report may allocate record-dependent working data; allocation is not by itself a leak. |

## Residual limitations (not diagnosed leaks)

- MainActivity's history screen can temporarily retain the previous dashboard through its body field; ServiceBookActivity can retain the previous options widgets while showing preview. Each is bounded to one previous hierarchy, reachable only through its Activity, not an accumulation across repeated navigation or Activity recreation. No speculative refactor.
- One-shot backup/photo/PDF workers can retain their Activity until their work returns. Completion handlers avoid rendering to destroyed Activities. Diagnostics worker is interruptible and stale completions are guarded. A blocked external document provider or I/O path can prolong retention; no such hang was evidenced. Individual dialog/window teardown failure paths still require runtime validation.
- Source inspection cannot prove absence of all leaks, including platform/OEM behavior, failure paths and actual GC reachability. No heap dumps, lifecycle soak test or device leak instrumentation were performed. No new dependency, forced GC, monitoring, or extra benchmark added.

## Existing device evidence

Owner supplied two .04 diagnostic reports from an Allwinner T3 P1, Android 10/API 29, 2,047 MiB RAM head unit. Data below are aggregate measurements only; raw personal diagnostic reports are not committed.

| Metric | No profile | Active profile (1 odometer reading, 1 maintenance schedule) |
| --- | ---: | ---: |
| Process start to first draw | 901 ms | 586 ms |
| Baseline process PSS | 22,726 KiB | 18,169 KiB |
| Navigation before / after PSS | 23,994 / 29,893 KiB | 19,486 / 35,405 KiB |
| Post-benchmark report PSS | 54,696 KiB | 61,773 KiB |
| Synthetic 10,000 manual expenses, first 20 history | 4 ms | 4 ms |
| Synthetic 10,000 manual expenses, full report | 597 ms | 576 ms |

These are short runs under different profile states, not repeated identical workloads; post-benchmark PSS includes the synthetic workload and any retained allocator/cache capacity. Neither growth nor the small baseline proves a leak or its absence. The 10,000-row test measures isolated SQL/report work, not all real app screens with a large mixed database. Owner considers present device performance acceptable; no optimization justified by this evidence.

## Verification and decision

- Host regression: `python -m unittest discover -s test/kotlin_migration -v` — 13/13 PASS, including synthetic fixture and migration/snapshot tests. This does not exercise Android heap or lifecycle.
- Prior successful .04 CI [run #45](https://github.com/Carousis/CarBuddy/actions/runs/53067536534); owner ran installed .04 on the head unit. No new CI polling, Android rebuild, or instrumented heap test in this audit.
- Static review completed; no confirmed memory leak requiring a runtime fix found. Keep the existing .04 APK, application ID, signing, schema and dependencies unchanged.
- Phase 5.4 audit complete within approved scope. Further performance investigation only if a reproducible daily-use symptom appears. Device soak/heap verification remains NOT RUN. Phase 5.5 requires owner direction.
