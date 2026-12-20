# Performance

AerioTV must feel instant on a low-end TV box, and it must not get slower over time. Nothing here
relies on someone remembering to measure: every layer below runs in the build, and a regression
fails it.

Read this before changing anything on a path people wait on: app start, opening a tab or a
screen, scrolling a grid or the guide, opening a title, pressing Play, a playlist or library
refresh.

## 1. The layers

| Layer | What it catches | Runs | Same on any machine |
|---|---|---|---|
| Budgets | More server requests or database queries for the same action | Every build | Yes |
| Query plans | An index no longer used, a new full scan, a temporary sort | Every build | Yes |
| Timing baselines (JVM) | Code that got slower or allocates more | `-Pbench`; CI on every push | Normalized |
| Device benchmarks | Start-up, first content on a screen, scroll smoothness, press to first frame | Emulator runner | Within tolerance |
| Guidance guard | Docs, rules, skills or agents that no longer match the code | Every build | Yes |

The first two are the strongest: they give the same answer everywhere, so they can never be
"just noise". Prefer adding one of those over a timing case whenever an exact count can express
the rule.

## 2. Budgets

A budget is an exact count asserted in a unit test: requests to a server, queries to a DAO,
rows written. Fakes count every call: `FakeSession.calls`, `FakeMediaServerDao.queries` and
`FakeMediaServerDao.log`.

Rules every feature keeps:

- Nothing runs before sign-in or setup: no request, no query, no worker.
- A screen opened twice reads what the first open already has; it does not ask the server again.
- Work grows with the data in pages or bind-sized chunks, never per row and never faster than
  the data.
- An unchanged refresh rewrites nothing.

Media server budgets: `MediaServerBudgetsTest`. When a budget must change, change the number in
the test in the same PR and say why.

## 3. Query plans

`QueryPlanTest` reads every `@Query` from the DAO sources, runs SQLite's `EXPLAIN QUERY PLAN` on the
real schema, and compares the result with `perf/query-plans/<Dao>.txt`. Any change in a plan fails.

- An intended change: run with `-PbenchRecord` and commit the new plan file.
- Recording refuses a new full scan of a large table (`vod_title`, `epg_programme`,
  `channel_snapshot`, `media_server_item`, `media_server_link`, `tmdb_art`, `watch_progress`). Add an
  index, or, if the scan is truly fine, record with `-PbenchAllowSlower` and say why in the PR.
- A reviewer reads every plan file diff. A new `SCAN` or `USE TEMP B-TREE` needs a reason.

## 4. Timing baselines (JVM)

`Bench` measures thread CPU time and bytes allocated (median of several runs after warm-up). CPU
is divided by a fixed calibration workload measured in the same run, so a faster or slower
machine does not change the result. Each suite compares with `perf/baselines/jvm/<suite>.json`.

- A case more than 15% slower or heavier than its baseline fails, after one re-measure.
- Recording (`-PbenchRecord`) keeps the lower of the old and new numbers for every case, so a
  baseline only moves down. Raising one needs `-PbenchAllowSlower` and a reason in the PR.
- A case that stops running fails its suite; a suite with no baseline fails
  `AgentGuidanceTest`. Benchmarks cannot quietly disappear.
- Build the inputs outside the timed block; time only the work.

Suites: `MediaServerBenchmarkTest` (`media-server`: title matching, key parsing, library refresh).

## 5. Device benchmarks

The numbers people feel: cold start, time to first content on each main screen, frame timing
while scrolling (p50, p90, p99, dropped frames), opening a title page, and press to first frame on
Play. They run against fake servers on the emulator runner and compare with stored baselines.
Not built yet; this section names the module and baselines once they exist.

## 6. Running

```bash
./gradlew :app:testGithubDebugUnitTest --tests '*BudgetsTest' --tests '*QueryPlanTest' --tests '*AgentGuidanceTest'
./gradlew :app:testGithubDebugUnitTest --tests '*BenchmarkTest' -Pbench     # timing, against baselines
./gradlew :app:testGithubDebugUnitTest --tests '*BenchmarkTest' -PbenchRecord
```

Reports land in build/reports/bench. Put the before and after table in the PR for any change to
a path listed at the top of this file.

## 7. When you add or change a path people wait on

1. Add or extend a budget for it (requests, queries, writes).
2. If it reads the database, its queries are in the plan snapshots automatically; check the diff.
3. If it does real work on many items, add a timing case at two sizes (for example 5k and 20k), so
   growth faster than the data shows.
4. Run the reviewer: the performance-reviewer agent.

## 8. Keeping guidance current

`AgentGuidanceTest` runs in every build. It fails when a doc, rule, skill or agent names a file,
class, member, skill or agent that no longer exists, when a media server package has no coverage
area, or when a timing suite and its baseline do not match. A change that renames or moves code
fixes the guidance in the same PR. Names for code that is about to exist go in its `planned` list
and come out when the code lands.
