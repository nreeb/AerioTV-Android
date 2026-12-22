---
name: live-tv-mocks
description: Write or change Live TV and playback tests without a real provider or server - the fake Dispatcharr and playlist servers, the refresh harness, the synthetic M3U, XMLTV and Dispatcharr fixtures, the device benchmark's fake servers, how the pure playback rules are tested, and what no fake covers yet. Use when adding or changing anything under core/guide, core/parser, core/playback, feature/livetv, feature/player or the playlist refresh, or when one of their tests fails.
---
# Live TV mocks

Nobody is expected to own a provider account or a Dispatcharr server. Tests are in
`app/src/test/java/com/aeriotv/android/` beside the area they cover; the shared fakes and fixtures
are in `app/src/test/java/com/aeriotv/android/perf/`, and the device benchmark's in
`benchmark/src/main/java/com/aeriotv/android/benchmark/`.

## Pick the level
| Testing | Use |
|---|---|
| A playback decision (stalled, wait or walk, hold or play, drop a track, codec plan, 503 kind) | The pure class and plain values: `StallOverlayPolicyTest`, `LiveNoProgressPolicyTest`, `ResumeGatePolicyTest`, `FeedRatePolicyTest`, `AudioOnlyGraceRuleTest`, `CodecChangeRuleTest`, `CodecHalRecoveryTest`, `TileLive503PolicyTest`, `StreamGateTest`, `LiveStreamFailoverStopTest` |
| Timestamps across a stream switch, a damaged audio frame | `ContinuousTsExtractorTest` and `ServerSideSwitchTest`, which feed samples through small fake track outputs written in the test |
| Failure wording | `PlaybackFailureCopyTest`, `PrePlayFailureTest`, `HeldListCopyTest` |
| Guide focus and the timeline | `GuideGridStateTest` (no Compose, no device) |
| Matching, merge, identity, the catalog | `GuideIdentityTest`, `GuideMergeTest`, `GuideCatalogTest`, `GuideIdentityHashEquivalenceTest`, with channels and programs built in the test |
| Parsing | `M3uFixtures` or `XmltvFixtures` written to a temp file, then the parser; `XmltvParserGoldenTest`, `M3UParserEquivalenceTest` |
| What a Dispatcharr refresh asks for and stores | `FakeDispatcharrServer` with bodies from `DispatcharrFixtures`, and `RefreshHarness` (the real `PlaylistRepository` over in-memory Room): `RefreshEndToEndTest` |
| A plain M3U URL over time (ETag, 304, a changed list) | `FakeFeedServer`: `BackgroundRefreshSimulationTest` |
| Query cost and plans on the guide tables | `EpgMergeGuardTest`, `QueryPlanTest` |
| How long parsing, sorting, hashing and saving take | a case in `GuideBenchmarkTest` or `RefreshBenchmarkTest` (the performance skill) |
| The app on a device with no provider | `AerioBenchmarks` with `Catalog` and `FakeHttp`: an Xtream Codes playlist of 1,500 channels and a 12-hour guide, served on the device's loopback |
| The blackout check | the frame fixtures in `app/src/test/resources/blackout/` and `BlackoutRealFramesTest` |

Prefer the lowest level that proves the behavior. A rule that can be a pure class should be one, so
it needs no fake at all.

## What each fake does
- `FakeDispatcharrServer`: loopback HTTP, routes to prepared bodies, 404 for the rest (the client
  reads that as "not supported here"). Counts requests and bytes per path, keeps a request log and
  the peak number answered at once; optional latency, gzip, and routes that depend on the query
  (`DispatcharrFixtures.epgGridWindowHandler` for the grid's start and end). It serves lists, not streams.
- `DispatcharrFixtures`: channel rows with all 35 fields of a real 0.34.1 server (the app reads about
  ten; the rest are the cost a decoder must skip), EPG data rows, a grid body, a VOD page. Fixed
  seed, so the same bytes every run. Keep the unused fields: leaving them out flatters slow code.
- `M3uFixtures`: `plain(channels)` and `xcPanel(scale)` (live plus the whole VOD and series dump an
  Xtream panel sends); `write(..., nonUtf8Tail = true)` for a Latin-1 list.
- `XmltvFixtures`: channels times programs per channel, optional gzip and pretty printing, keys from
  `XmltvFixtures.channelKey`.
- `FakeFeedServer`: one playlist file with an ETag; `publish` swaps it, counters show what was sent.
- `RefreshHarness`: relaxed stand-ins for everything a refresh does not use; pass a query callback
  to count SQL. Close it.
- `FakeHttp` and `Catalog`: run inside the benchmark process on the device. Changing a size in
  `Catalog` changes what the device baselines mean: re-record them in the same change.

## Scenarios every change should pass
Add the ones your change can affect; say in the PR which you ran.
- **Size**: 8,000 and 50,000 channels (the sizes the guide suite's identity cases use), so growth shows. Never
  only a ten-row list.
- **No guide data**: channels with no programs at all, and a guide feed whose programs match nothing
  (must not be committed, must not blank what is shown).
- **Duplicate tvg-id**: two channels declaring one id both get the programs
  (`GuideIdentityTest.sharedTvgIdAttachesToEveryDeclaringChannel`); a numeric tvg-id never matches a
  channel number or integer id.
- **Empty group**, and a search with no matches: the list still holds a focusable node.
- **Profile switch**: a second profile reads its own keys and its own snapshot (`ProfileScopeTest`);
  no row of the last profile for even one frame.
- **Each source kind**: Dispatcharr, Xtream Codes, plain M3U; a list that is not UTF-8.
- **The server misbehaves**: slow (`latencyMs`), a path that 404s, a list that changes between
  refreshes, a refresh that fails with channels already on screen.
- For playback rules: the exact numbers from the log that showed the fault, plus the healthy case
  beside it, so the rule cannot fix one by breaking the other.

## Missing (2026-12-22)
Say so in a PR instead of implying coverage. If you build one of these, move it up and update this list.
- **No fake live stream.** Nothing serves MPEG-TS or HLS to a player in a test, so nothing can make
  a stream stall, go silent after connecting, drop mid-play, end cleanly, answer 503 with either
  meaning ("Channel is stopping" or no stream), answer the 429 or 503 connection-limit texts, or
  switch its source under a kept connection. `Dispatcharr503` and `DispatcharrConnectionLimit` are
  tested from strings; `AerioExoPlayerHolder` and its watchdog are not tested at all.
- **No end-to-end Live TV test**: nothing drives guide to tune to first frame to recovery. The
  device benchmark opens and scrolls the guide and plays an on-demand file, not a live channel.
- No Compose test of `GuideScreen.kt`, the notices in `EmptyGroupNotice.kt`, the failure cards or
  the mini player's picture; no screenshot test.
- No test of `PlaylistViewModel.kt`'s launch path as a whole (the batches are timed by logs on a
  device; see the playlist-loading skill).
- The Dispatcharr fixtures are synthetic, shaped from one server version (0.34.1). No contract test
  checks them against a live Dispatcharr, unlike the media server fixtures.

## Run
```bash
./gradlew :app:testGithubDebugUnitTest --tests 'com.aeriotv.android.core.playback.*' --tests 'com.aeriotv.android.core.guide.*'
./gradlew :app:testGithubDebugUnitTest --tests 'com.aeriotv.android.perf.RefreshEndToEndTest'
./gradlew :app:testGithubDebugUnitTest --tests '*BenchmarkTest' -Pbench      # alone, on a quiet machine
```
Robolectric tests start a plain Application; keep it that way so app startup work does not leak
into other tests. Fixtures hold no real channel lineup, address or key.

## When a test fails
Find which side is wrong before changing anything: the code, the fake, or the fixture. A fixture is
changed only to match what a real server sends, never to make code pass. Say in the PR which it was.
