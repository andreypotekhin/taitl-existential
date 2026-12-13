# Sprint 10 coverage assessment

Original assessment date: 2026-12-12. Scope: identify meaningful work toward 89% line and branch coverage, preserving the current
production-source denominator. This is an assessment, not a completed coverage improvement or V2 release review.

## Outcome (2026-12-13)

The user selected 80% line and 75% branch coverage. The clean build now enforces both against the full 320-class
bundle and reports 7,869/9,735 lines (80.83%) and 2,454/3,268 branches (75.09%). It passed 777 tests with no
failures or skips; Checkstyle and PMD reported zero violations. The independent 0.0.2 consumer passed seven tests.
The [completed plan](../../past/planning/P12122601.Sprint10-coverage.plan.md) records the work and limitations.
The historical 89% assessment below explains the original priorities.

## Baseline and required improvement

The clean `mvn clean install` on 2026-12-12 reports the following whole-library counters in
`target/site/jacoco/jacoco.xml`. No production code or tests were changed for this assessment.

| Counter | Covered / total | Coverage | Additional coverage needed for 89% |
| --- | --- | --- | --- |
| Lines | 7,503 / 9,735 | 77.07% | 1,162 lines |
| Branches | 2,346 / 3,268 | 71.79% | 563 branches |

The required additions use `ceil(0.89 * total) - covered`. Source changes can alter these totals. The current Maven
coverage rule does not enforce either target. Do not raise the gates before the tests and full-build evidence support
them. Keep all production classes in the report during this investigation.

## Candidate work

| Area | Missed lines | Missed branches | Useful behavior to exercise |
| --- | --- | --- | --- |
| Builders | 581 | 61 | Event overloads, context/transaction ownership, descriptions, conditional callbacks and freezing |
| Constraints | 178 | 4 | Rule declarations execute the expected callbacks and preserve descriptions |
| Quantifiers | 71 | 4 | Collection/map predicates, membership and nonmembership, conditional outcomes |
| Concrete implementations | 261 | 145 | Index/join cardinalities and removal, quantifier outcomes, transaction guards |

Even complete coverage of these four areas would leave another 71 lines and 349 branches to cover at the current
denominator. Builder and declaration coverage can substantially improve lines, but cannot alone reach the branch target.
Prioritize coherent behavioral cases rather than invoking each forwarding method solely to increase the count.

Branch-heavy candidates include `ConcreteExists` (33 missed branches), `ConcreteTransaction` (32), `ToMemo` (21),
`ConcreteSingleJoin` (20), `ListMap` (20), `BuildContexts` (20), `RequireMemoForBiEvents` (17), `ConcreteSingleIndex`
(17), `IntentLogic` (17), and lifecycle/transaction execution (16 each). Inspect each branch against the authoritative
topic specification before selecting its test. Transaction cases must not silently decide the deferred custom-definition
mutation/reuse/snapshot contract.

Some uncovered code needs reachability review first. `com.taitl.ex.logic.unused` and its subpackages contribute 194
missed lines and 56 missed branches. `OrderApplicableIntents` and `ToIntentHandlers` contribute another 49 lines and
38 branches, with no call sites found by the initial source search. Confirm extension/reflection use before proposing
removal. Do not add synthetic tests of dormant implementation or exclude it solely to obtain 89%.

## Delivery and verification

The assessment supports a substantive coverage effort; it does not yet prove that 89% branch coverage is attainable
through supported caller scenarios alone. Start with builder/constraint/quantifier behavior, then index/join and
failure/recovery branches. Recompute both counters after each coherent group and report branches that require
unreachable states or a separate design decision.

Before test implementation, finalize a focused execution plan under `docs/dev/planning/` against the existing topic
specifications and [testing guidance](../../Style.md#testing). No product behavior change is selected by this assessment.
Coding-task closeout requires `mvn clean install`, actual JaCoCo counters, static checks, disabled/skipped test inspection,
and the independent `0.0.2` Night City consumer. Record any production fixes separately with their behavioral evidence.
Performance thresholds are nonblocking by the Sprint 10 discussion decision; these proposed tests introduce no measured
production-path change. Retain the [Sprint 09 performance evidence](../../performance/topics/Sprint09Closeout.md).

The assessment's verification passed on Amazon Corretto 17.0.15 and Maven 3.9.10, with compiler release 11:

- `mvn clean install`: 760 tests, zero failures/errors/skips; Checkstyle and PMD report zero violations.
- `mvn -f examples/night_city/pom.xml clean verify dependency:tree -Dscope=compile`: seven tests, zero failures/errors/skips.
  The independent consumer resolves `com.taitl:existential:0.0.2`; its only transitive compile dependencies are
  `aspectjrt` and `aspectjweaver` 1.9.21.
- Failsafe reports no integration tests; acceptance cases run through Surefire. No `@Disabled` or `@Ignore` annotations
  were found in `src/test/java`.

The initial sandboxed installation was denied access to the local Maven repository. The complete clean build was
rerun with approved local repository access and passed. This is local build/consumer evidence, not Java 11 runtime
verification or remote publication evidence.

See the [Sprint 10 decisions](../sprints/Sprint10_V2HardeningAndCloseout.md#discussion-decisions-2026-12-12) for the retained
Java 11 target, use of the installed JDK 17, and separate contract discussions.
