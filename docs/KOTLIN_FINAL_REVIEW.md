# Kotlin migration final review — 0.0.1.13

Source review of the Flutter .05 baseline and Kotlin .13, building on the [feature audit](FLUTTER_KOTLIN_PARITY_AUDIT.md). Owner reports .13 installed and safe on phone; individual scenarios and data retention were not independently observed. No CI polling or head-unit test in this review.

## Conclusion

The visible core features of the Flutter .05 baseline have Kotlin counterparts by source inspection: Home and navigation, multiple vehicles and archive, photos, odometer/history, maintenance schedule management and due calculations, theme and diagnostics. The .09 follow-up addressed blank mileage, source/latest labels, dirty-form confirmation, schedule mode and preview. The .10–.13 checkpoints modernized the UI and owner accepted them on phone. This is feature coverage, not proof of identical behavior or full release readiness. Flutter data import was intentionally cancelled by owner.

## Open items

- **Recovery:** Kotlin backup/restore is not implemented and Android automatic backup is disabled. Use test data until recovery is designed and verified. This is separate from Flutter import.
- **Unsaved drafts:** ordinary orientation/size changes retain the running Activity and dialogs; Activity or process destruction can lose inputs and pending photo selection. A warning depends on saved-state restoration and does not recover the draft. Interrupted photo preparation may leave an unreferenced private file.
- **Performance and compatibility:** database reads and history rendering are synchronous; the latest-date query is bounded but large histories need measurement. .13 RAM, startup, APK size and head-unit landscape behavior are unmeasured. Earlier 15 MB is not evidence for .13. Detailed rotation, picker, theme, large text and update-retention results are not documented.
- **Verification:** local .13 schema and host SQLite tests were reported passing; Android build, lint, Robolectric results, signing verification and artifact size were not independently checked. Owner reports an APK installed on a phone; this does not establish every CI gate or artifact provenance.
- **Deliberate differences:** isolated application ID `com.carousis.carbuddy.kotlintest`, fresh database, native Views/system SQLite, and no Flutter data transfer. Diagnostics are in Settings. No production ID switch is authorized.

Quick Complete, service creation, notifications, fuel, inclinometer and OBD were not part of the Flutter .05 UI baseline; they are future work, not evidence of omitted existing functionality. Phase 2.4 remains paused.

## Suggested next discussion

Consider recovery and draft durability before entering real data, and agree on a small phone regression checklist and measured performance comparison. Head-unit verification can wait until owner is ready. No further implementation is authorized by this review.

Subsequent owner decision: backup/restore stays Phase 5, persistent draft recovery is not needed for short forms, and Phase 2.4 is authorized with scope in [PHASE_2_4_SCOPE.md](PHASE_2_4_SCOPE.md). The above review remains the historical .13 assessment.
