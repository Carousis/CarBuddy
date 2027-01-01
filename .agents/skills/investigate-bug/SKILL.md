---
name: investigate-bug
description: Investigate software bugs with evidence before changing production code. Use for elusive or recurring defects, unclear regressions, state or data integrity issues, timing/order-dependent failures, surprising business rules, and bugs that may affect multiple features or platforms. Also use when explicitly asked to audit, reproduce, diagnose, find the root cause, or design test cases before fixing. Scale the investigation to the issue; obvious isolated bugs need only quick triage, not exhaustive use-case analysis.
---

# Evidence-driven bug investigation

Find what actually breaks, under which conditions, and why. Do not mistake the reported symptom for its cause. Prefer the smallest sufficient investigation and simple, well-tested fixes over speculative changes.

## 1. Choose a proportionate path

- **Quick triage:** For an obvious isolated defect with clear expected behavior (typo, missing null check with clear contract, localized layout mistake), inspect the cause and affected call sites, reproduce or check the smallest relevant behavior, then fix and verify if authorized. Do not manufacture a large test matrix.
- **Focused investigation:** For unclear cause, a regression, intermittent failure, or multiple plausible explanations, identify the failing boundary, build a minimal reproduction, compare a passing control, test hypotheses, and add targeted regressions.
- **Use-case investigation:** For stateful workflows, persistent data, changes to shared rules, ordering/timing, multiple interacting features, or high-impact defects, map real user journeys and invariants, test existing behavior before fixing, trace the common failure, then retest the affected system.
- Escalate when evidence contradicts the initial diagnosis, another feature is affected, or the issue could cause data loss. De-escalate when the cause is proven and the scope is understood. Do not use an arbitrary number of tests or spend resources on breadth unrelated to risk.
- Respect the user’s requested scope: investigation-only and tests-before-fix requests prohibit production changes until authorized. An explicit fix request permits a narrowly scoped fix once evidence supports it, unless a product decision or material risk needs clarification.

## 2. Establish the actual contract and baseline

1. Read applicable repository instructions, product requirements, existing tests, QA notes, relevant logs, and source. Record the tested baseline (revision, version, configuration, platform) when it matters.
2. Translate the report into the user's intent, preconditions, actions, expected result, actual result, and impact. Distinguish a valid use case from invalid input, a missing feature, or an ambiguous requirement.
3. Identify what must remain true throughout the workflow: persistence, state ownership, ordering, identity, authorization, totals, calculation semantics, callbacks, compatibility, etc. Use the project's actual rules; do not presume a proposed behavior is approved.
4. Ask only questions that materially change expected behavior or investigation direction. If a plausible assumption is safe for investigation, state it and test it. Use synthetic/disposable data; never experiment destructively on live or personal data.

## 3. Reproduce before changing behavior

- Construct the smallest realistic fixture and steps that reproduce the symptom on the current implementation. Capture inputs, outputs, errors, state before/after, traces or logs as appropriate.
- Isolate the distinguishing variable with an equivalent passing control. Vary one meaningful factor at a time where practical: fewer events, reversed order, same vs different date, cold vs warm start, success vs failure, one vs multiple owners, online vs offline, or normal vs edge values.
- For complicated issues, trace the complete affected path: user action/event → validation → state/business rules → persistence/network/platform → derived values/UI. Find where expected and actual behavior first diverge; do not automatically blame whichever layer shows the error.
- Follow shared helpers, state transitions, lifecycle and call sites. Inspect other features that rely on the same invariant. Distinguish event time from entry time, source data from derived state, and correlation from causation.
- Test competing hypotheses with targeted observations or experiments. Label a cause **confirmed** only when evidence supports the causal link. Label unverified explanations as hypotheses and note what would confirm them. Avoid speculative edits or repeatedly changing code until symptoms disappear.
- If reproduction is blocked, document what was tried and the missing environment, data, timing, permissions, device, or instrumentation. Propose the cheapest next experiment. A source audit alone is not proof of runtime behavior.

## 4. Build a risk-based test matrix where warranted

For focused or use-case investigation, choose applicable scenarios rather than applying every category mechanically:

| Dimension | Examples |
|---|---|
| Normal and failing paths | Reported journey, passing equivalent, first/last/boundary case |
| State and order | Historical or out-of-order inputs, duplicates, retries, concurrent events, lifecycle/restart |
| Data integrity | Insert/edit/delete, rollback on failure, ownership/isolation, shared references, old data |
| Cross-feature impact | Other callers of shared logic, downstream calculations, notifications, UI and persisted state |
| Compatibility | Relevant device/platform/version, migration or upgrade where affected |

- Give cases stable IDs if the project tracks QA. Include preconditions, actions/input, expected output and relevant postconditions; keep expected results independent of the current implementation.
- Prefer executable tests against real production functions, repositories or integration boundaries using existing test infrastructure. Use mocks only where necessary. Do not reimplement production logic as the purported test. Assert both intended behavior and protected invariants (e.g. current value unchanged, no partial write, no duplicate callback).
- Run against the unmodified production baseline. Capture the failing regression and passing controls. A baseline-red test may intentionally express the desired behavior; do not make it pass by weakening assertions or skipping it.
- Do not equate repository tests with full UI/device coverage. If an environment is unavailable, use the strongest available layer and state its limits rather than inventing execution results.

## 5. Report findings and decide whether to fix

Keep the report proportional to the issue. For substantial investigations, include:

- Symptom, actual use case, expected behavior, tested baseline and reproduction steps.
- **PASS / FAIL / BLOCKED** per meaningful case, with expected vs actual and evidence; distinguish executed assertions from source observations, and list untested layers.
- Confirmed root cause, file/symbol or relevant evidence, causal explanation, affected and unaffected paths, and remaining uncertainties.
- Smallest safe fix approach, invariants to preserve, alternative approaches only if they matter, and regression plan.

Save tests and update the existing QA checklist/test plan if requested or required by the project. Do not generate redundant documents by default. Stop at findings if the user asked to discuss before implementation. Pause for a product decision when multiple reasonable business rules would materially change the result. Do not change production code, versions, or remote branches merely to complete an audit.

## 6. Fix and verify when authorized

1. Make the narrowest change at the proven cause; prefer the shared invariant boundary over duplicate caller-specific patches. Keep code simple and avoid unrelated refactors, dependency changes, migrations, or destructive resets.
2. Re-run the exact baseline-red tests and passing controls on the corrected implementation, then relevant cross-feature and existing regression suites. Verify persistence, rollback, derived state, compatibility and no unintended data loss where applicable.
3. If an older test conflicts with an explicitly approved new rule, explain why it is obsolete, preserve its still-valid safety assertions, and add independent coverage of the new behavior. Never weaken a test merely to get green.
4. Report before/after counts and commands or evidence, known limitations, remaining device/manual or CI checks, and any decisions made without explicit guidance. Update existing project docs/QA as required; respect versioning, commit/push and CI constraints separately.

## Calibration examples

- **Vehicle record arrives late:** A service save fails after fuel or mileage was already recorded. Compare a prior day vs earlier mileage on the same day; test service, fuel and maintenance completion together. Trace shared chronology and derived current mileage, due dates and fuel estimates. Preserve legitimate cross-date validation and transaction integrity. Do not assume late entry should override contradictory data.
- **Occasional missing game callback:** Reproduce the lifecycle/event order with logs; compare healthy and failing sequences; inspect registration, cancellation, re-entry and duplicate dispatch. Test a deterministic minimal sequence, then related transitions. Do not add arbitrary delays or retries without evidence.
- **Wrong button label:** Inspect the resource and call site, correct it if authorized, then verify the label and affected layout. No multi-feature test matrix needed.
