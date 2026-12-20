---
name: performance
description: Measure, budget and protect performance - request and query budgets, query-plan snapshots, timing baselines, and the before/after table for a PR. Use for any change to start-up, a screen, scrolling, a title page, playback start or a refresh, when a perf test fails, or when adding a benchmark or budget.
---
# Performance

Background and rules: `docs/Performance.md`. The build enforces everything here; this skill is how
to work with it.

## Before you change anything
Run the checks once on the untouched code, so you have the "before" numbers:
```bash
./gradlew :app:testGithubDebugUnitTest --tests '*BudgetsTest' --tests '*QueryPlanTest' --tests '*AgentGuidanceTest'
./gradlew :app:testGithubDebugUnitTest --tests '*BenchmarkTest' -Pbench
```
Keep the tables printed by the benchmark run (also under build/reports/bench).

## After
Run the same commands. Then:
- **Budget failed**: the change asks the server or database more often. Find the extra calls in the
  failure message. Cache, batch or move them off the path. Change a budget number only when the
  extra work is the point of the change, and say why in the PR.
- **Query plan failed**: read the was/now lines. A lost index or new `SCAN` on a large table is a
  regression: add or fix the index (with a Room migration). A plan that is equal or better: record
  it with `-PbenchRecord` and commit the file under `perf/query-plans`.
- **Timing failed**: profile the case. The report shows CPU (in calibration units) and allocation.
  Allocation growth usually points at the cause (boxing, copies, per-item objects).
- **Guidance failed**: a doc, rule, skill or agent names something that moved. Fix the guidance.

## Adding protection for a new path
1. **Budget**: in a test, count calls with the fakes (`FakeSession.calls`,
   `FakeMediaServerDao.queries` and `log`, or a recording transport) and assert exact numbers.
   Test two sizes when the work depends on data size, so growth shows.
2. **Timing**: add a case to a `Bench.Suite` (or a new suite in a test that calls
   `Bench.requireRun()`). Build the inputs outside the case; time only the work. Use two sizes.
   Record with `-PbenchRecord` and commit the baseline under `perf/baselines/jvm`.
3. **Queries**: nothing to add; every DAO query is in the plan snapshot. Check its plan.

## Recording rules
- `-PbenchRecord` only lowers baselines. Raising one needs `-PbenchAllowSlower`, the before/after
  numbers in the PR, and a maintainer's agreement.
- Record on a quiet machine (no other build running). Run twice; the numbers should agree within a
  few percent before you commit them.
- Never edit a baseline or plan file by hand.

## PR table
| Path | Before | After |
|---|---:|---:|
| case or budget | number | number |

Say what was not measured (for example, device frame timing) rather than leaving it out.
