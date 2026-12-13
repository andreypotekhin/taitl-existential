# Sprint 10: V2 Hardening and Closeout

Status: planned. Dates/capacity: unassigned. Epic: [V2 Hardening and Closeout](../Backlog.md#v2-hardening-and-closeout).
Release: [V2](../V2.md).
Design readiness: Sprint 09 admitted contracts are complete; select a feature-free V2 hardening plan from actual
release-wide evidence. Verification: pending for the release audit; functional sprint evidence is not release closeout.

## Goal and user outcome

Close broader standard usage while retaining the V1 workflow, consumption, and quality evidence.

## Dependencies and readiness

Review [Sprint 09](Sprint09_V2IndexesAndOperationalCoverage.md) for actual dependencies and evidence. Allow independent
investigation and design ahead of later sprints. Implementation waits only for its actual behavioral and technical
dependencies. Select a ready capability using [Process](../../auto/Process.md).

## Governing designs and specifications

- [LibraryAndConfiguration.spec.md] and [LibraryAndConfiguration.design.md].
- [TransactionsAndEvaluation.spec.md] and [TransactionsAndEvaluation.design.md].
- [EventsAndConstraints.spec.md] and [EventsAndConstraints.design.md].
- [QuantifiersAndIndexes.spec.md] and [QuantifiersAndIndexes.design.md].
- [IntentsAndEffects.spec.md] and [IntentsAndEffects.design.md].
- [Housekeeping.spec.md] and [Housekeeping.design.md].
- [Distribution.spec.md] and [Distribution.design.md].

Link the exact requirement sections and acceptance evidence for the selected slice in the existing plan/traceability
entry.

## Remaining work

- Run full regression, V2 combination/negative tests, and the independent Night City consumer.
- Verify all five quality requirements, actual coverage collection, runtime claims, and artifact contents.
- Review matching/index/lifecycle scaling and resource stress evidence.
- Reconcile V2 capabilities, remaining V3 custom-event decisions, actual publication status, and release evidence.

## Discussion decisions (2026-12-12)

Java 11 remains the library target. JDK 17 is installed on the development machine and remains suitable for performance
evaluations. Keep compiler targeting and actual runtime verification distinct in the evidence.

Improve coverage to at least 80% of lines and 75% of branches using meaningful behavioral tests, and enforce both minimums.
The target may be raised later. The [coverage assessment](../reviews/Sprint10_CoverageAssessment.md#outcome-2026-12-13)
records the baseline, passing gates and full-build evidence; Sprint 10 release closeout remains open.

Custom `Transaction` mutation, definition reuse, and snapshot semantics require a separate discussion. No contract is
selected here. Performance acceptance thresholds also remain a separate discussion and must not block release;
expected richer-error construction/rendering overhead is accepted. Preserve the measurements and their limitations.

The root, reactor, and Night City project versions are now `0.0.2`; the consumer's library dependency must resolve that
same version during verification. The version change is not evidence of remote publication or V2 release completion.

## Acceptance

- Admitted built-in combinations and retained V1 behavior meet documented acceptance and design obligations.
- No release blocker or required missing evidence remains.
- Publication statements match the chosen distribution channel and actual evidence.

## Quality and performance

The design must explicitly address correctness, actionable errors, failure recovery, resource hygiene, and performance.
Link decisions and proof obligations for each concern, or justify inapplicability; quality is required in every release.
Review comparable topic baselines and resource results; investigate material regressions. Use
[performance records](../../performance/Readme.md), naming workloads and comparable evidence.

## Demo and validation

Coding-task closure requires `mvn clean install` and inspection of actual test/coverage/check outputs. The independent
consumer command is planned as `mvn -f examples/night_city/pom.xml verify` after library installation. The independent
consumer and managed demo are already runnable and verified by Sprint 09. Run relevant
benchmark/resource scenarios and record retained-regression, artifact, and consumer evidence.

## Non-goals

All new features and silent extension of compatibility/distribution claims.

## Plan and review

No feature-delivery execution plan is finalized yet. Follow [Plans](../../auto/Plans.md) when the work is selected.
Review pending: record completed requirements, actual commands/versions, passed/skipped totals, five quality
obligations, consumer/benchmark evidence where relevant, blockers, and deferrals. Use the [review template].

[LibraryAndConfiguration.spec.md]: ../../specifications/LibraryAndConfiguration.spec.md
[LibraryAndConfiguration.design.md]: ../../design/LibraryAndConfiguration.design.md
[TransactionsAndEvaluation.spec.md]: ../../specifications/TransactionsAndEvaluation.spec.md
[TransactionsAndEvaluation.design.md]: ../../design/TransactionsAndEvaluation.design.md
[EventsAndConstraints.spec.md]: ../../specifications/EventsAndConstraints.spec.md
[EventsAndConstraints.design.md]: ../../design/EventsAndConstraints.design.md
[QuantifiersAndIndexes.spec.md]: ../../specifications/QuantifiersAndIndexes.spec.md
[QuantifiersAndIndexes.design.md]: ../../design/QuantifiersAndIndexes.design.md
[IntentsAndEffects.spec.md]: ../../specifications/IntentsAndEffects.spec.md
[IntentsAndEffects.design.md]: ../../design/IntentsAndEffects.design.md
[Housekeeping.spec.md]: ../../specifications/Housekeeping.spec.md
[Housekeeping.design.md]: ../../design/Housekeeping.design.md
[Distribution.spec.md]: ../../specifications/Distribution.spec.md
[Distribution.design.md]: ../../design/Distribution.design.md

[review template]: ../templates/SprintReview.md
