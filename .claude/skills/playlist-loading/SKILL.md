---
name: playlist-loading
description: How a Live TV playlist gets from disk and server onto the guide - the cold-launch cached paint, the batched guide build, the background refresh, and where the time goes. Use before changing anything on that path (PlaylistViewModel bootstrap, PlaylistRepository refresh or cache reads, the channel snapshot, the guide catalog, GuideScreen's paint hold), when someone says Live TV or the guide is slow to appear, or when reading [STARTUP], [LAUNCH], [GUIDE] or [PERF-REFRESH] logs.
---
# Live TV playlist loading

Measuring and protecting performance in general: the performance skill and `docs/Performance.md`.
Past measurements and what was tried and rejected: `docs/perf/README.md`. Guide rules (identity,
matching, staleness): `docs/guide-semantics.md`. Read the relevant one before changing anything.

The goal people feel: on a cold launch the guide shows channel rows with programmes at once, from
what is on disk, and the network refresh lands behind it without moving anything.

## 1. The cold-launch timeline (cache present)

All in `PlaylistViewModel` unless named. Every step below is sequential unless it says otherwise.

| # | Step | Where | Cost driver |
|---|---|---|---|
| 1 | Process, `AerioTVApplication.onCreate` on main: about 25 injected singletons, `ProfileManager.restoreSync`, sync, cast and companion start; about 10 IO coroutines (DVR sweep, orphan sweep, playlist prime, guide-selector seed) race the guide for the first Room open | app start | Hilt graph, main-thread starts |
| 1b | `MainActivity`, `SplashGate`: the splash stays until `SplashRelease` fires (the guide's or list's first rows, or a first screen that is not the guide: welcome, player, PIN pad, profile picker, another tab), at most 2.8 s; none when Skip Loading Screen is on | `feature/splash/SplashScreen.kt`, `core/app/SplashRelease.kt` | the guide below |
| 2 | `bootstrap()` starts from `init`, on Main; the view model is created by the first composition of the `BOOTSTRAP` route | `PlaylistViewModel.kt`, `Navigation.kt` | |
| 3 | `sweepOrphanedDownloads` (one cacheDir listing; the Application also runs it) | `PlaylistRepository` | small |
| 4 | `activePlaylist()` (Keystore AES-GCM decrypt of three fields, memoized per DAO instance), `newestChannelFetch` (`MAX(fetchedAt)`, a second pass over the snapshot rows) | Room, `EncryptingPlaylistDao` | first Keystore use |
| 5 | `LaunchWorkHold.awaitPinPad` - waits only while a launch PIN pad is open | `LaunchWorkHold.kt` | the person |
| 6 | `loadCachedChannels`: whole `channel_snapshot` for the playlist, every column, `ORDER BY position`, `toChannel`, `distinctBy { url }`, `stripCatchupIfDenied` | `PlaylistRepository`, `ChannelSnapshotDao` | rows x columns; ~75-140 ms for 7.9k rows on a JVM, 1-2.5 s for 53k-100k |
| 7 | `ChannelSortKeys.of` on Default | `feature/livetv/ChannelSortKeys.kt` | per channel |
| 8 | `landingGroupFor` (DataStore read) | | small |
| 9 | State: `phase = ChannelsReady`, `channels`, `guidePaintPending = true`; `AppLaunchTrace.noteChannels()` | | |
| 10 | Guide composes but HOLDS the rows (shows `GuideLoadingNotice`) while `guidePaintPending`, up to `GUIDE_PAINT_HOLD_MAX_MS` | `GuideScreen.kt` | waits for 11-12 |
| 11 | `loadEpgIfConfigured` -> `doLoadEpg` -> `publishGuideBatches`: identity check over ALL channels (`GuideIdentityHash.entriesOfDistinct` + `judge`, logged as `guide batch: identity`), then programmes for the first 60, then 300 channels (`GUIDE_BATCH_ENDS`) in the quick window (now -2 h .. +8 h), `GuideCatalog.build`, publish with `guideReadyIds` | | identity hash is per channel; reads are indexed |
| 12 | First rows with programmes on screen: `[GUIDE] first paint` / `first paint with programs` | `GuideScreen.kt` | |
| 13 | `loadRestOfGuide` (Dispatcharr): all channels listed, the rest read in `GUIDE_CHUNK` chunks, rows around the viewport first (`GuideLoadQueue`, `onGuideRowsVisible`) | | |
| 14 | Identity judgement again (`CachedEpgPrep` in `doLoadEpg`), reusing the entries step 11 built for the same list; then the age rule decides a guide fetch | | |
| 15 | Channel refresh: after `AppSettleGate.awaitGuidePainted`, `PlaylistRepository.refresh` -> `fetchChannelsFor`; result kept as the same list when `sameChannelsForGuide` | | network |
| 16 | `[LAUNCH]` summary line once settled | `AppLaunchTrace` | |

No cache (first run): steps 6-12 are skipped, the spinner shows until the first network fetch, then
`loadEpgIfConfigured` runs.

## 2. Refresh (network)

`PlaylistRepository.refresh` -> `fetchChannelsFor`. Dispatcharr direct connect overlaps its list
lookups (groups, profile membership, EPG data, sources, channels) and decodes pages straight into
DTOs; M3U is streamed through the hand-rolled `M3UParser`; Xtream uses `XtreamCodesApi`. The result
is written by `saveChannelsToCache` (delete then chunked insert in one transaction). Stages log as
`[PERF-REFRESH]` (`RefreshPerf`). The unattended refresh is `PlaylistRefreshWorker` (conditional GET
for plain M3U URLs).

## 3. Reading the logs on a device

```bash
adb -s SERIAL logcat -d -s AerioTrace AerioTV PlaylistViewModel PerfRefresh | grep -E "\[LAUNCH\]|\[STARTUP\]|\[GUIDE\]|guide batch|guide rest|bootstrap:|\[PERF-REFRESH\]"
```

- `[LAUNCH] channels +Xms, guide programs +Yms` - ms since process start. X is step 9, Y is the
  first programmes in the catalog. Y - X is the guide's own launch cost.
- `guide batch: N of M channels at Tms` - T since `publishGuideBatches` began; the first line is the
  first rows people can use.
- `bootstrap: painted N cached channels` then `[GUIDE] first paint`.
- `[STARTUP] refresh ...` says whether and why a network refresh ran at launch.
Take three or more cold launches (`adb shell am force-stop`, then launch) and use the median. Never
on someone's TV unless they said so.

## 4. Known costs and ideas (keep this current)

Measured or confirmed in code:
- The splash (step 1b) was a fixed 2.8 s until 2026-12-21; it now ends with the first rows. The
  device benchmark's `Aerio.tab.LiveTV` span is timed under the splash and cannot show either.
- Chromecast HD, 7,916 channels, 2026-12-21 (before the hash fix): process start to cached channels
  7.4 s, then 5.8 to 7.8 s to the first 60 guide rows, the identity pass 2.8 to 5.3 s each.
- `GuideScreen` holds every row (loading notice) until the cached catalog installs, up to
  `GUIDE_PAINT_HOLD_MAX_MS` (8 s), so channel names wait for programmes.
- Fixed 2026-12-21: `GuideIdentityHash` hashed two strings per channel with a new SHA-1 digest
  and `String.format` per byte, twice per launch, ahead of the first programme read. It now uses one
  digest per thread and a lookup table, once per launch (`entriesOfDistinct`); same output, pinned
  by `GuideIdentityHashEquivalenceTest`, timed by the `identity.entries` cases of the guide suite.
  JVM: 7,811 channels 35 ms -> 4 ms.
- Fixed 2026-12-21: every launch batch and every `GUIDE_CHUNK` of the rest of the guide rebuilt
  `GuideMatchMaps` for the whole channel list (about twenty passes over 7,916 channels);
  `bridgeChannelIds` and `GuideCatalog.build` now use `GuideMatchMaps.cached`.
- Fixed 2026-12-21: `loadRestOfGuide` published a catalog after every chunk, and each publish
  rebuilt the guide's rows for every channel on the main thread (7,916 rows about once a second for
  15 s, with a 194 MB collection after). Off-screen chunks now publish together, at most every
  `GUIDE_REST_PUBLISH_MS`; chunks read for rows on screen publish at once.
- Chromecast HD true cold launch, 2026-12-21 07:55, before these fixes: first frame +2.1 s, cached
  channels +4.5 s, first 60 rows with programmes +13.1 s (the 8 s paint hold expired first, so bare
  names drew a moment before), 300 rows +16.2 s; the rest of the guide read took about 35 s.
  `guide batch:` lines now carry `read` and `build` times to split what is left.
- Fixed 2026-12-21: the programme read for the launch batches and chunks
  (`EpgProgrammeDao.paintRowsForChannels`) walked each channel's whole saved history on the
  channel+start index (239,354 rows read for 3,557 kept, 30-day guide). It now names the
  channel+END index (`MIGRATION_44_45`); `EpgPaintIndexTest` pins its rows to plain SQL. Building
  the index reads the programme table once on the first launch after the update.
- `channel_snapshot` has only a `playlistId` index, so the launch read sorts in a temp B-tree.
- Steps 6, 7 and 11 run one after another; the programme read for the first rows does not need the
  whole channel list, only the rows that will be on screen.

Open ideas, not yet built or measured (measure before claiming anything, see the performance skill):
- Rejected (2026-12-21, too risky): a "launch frame" file of the first screen drawn before Room.
  A second copy of the guide can disagree with the real data (clock, removed channels, settings,
  profiles). Don't propose it again.
- Application start before the first frame (about 25 singletons and several service starts on the
  main thread in `AerioTVApplication.onCreate`).
- Overlap the identity judgement with the first batch read (publish only when it does not purge).
- Read the landing group's rows first (`playlistId, groupTitle` order) and the rest after.

## 5. Rules for changes here

- Never block the cached paint on the network, auth, settle or a refresh.
- Anything that holds the paint must time out (`GUIDE_PAINT_HOLD_MAX_MS` pattern) and respect
  `LaunchWorkHold.awaitPinPad`.
- A profile's paint must come from that profile's snapshot (`ProfileScope.cacheKey`); a child profile
  must never see another profile's rows, even for one frame.
- Time and count every change with the performance skill: a timing case at two sizes (for example
  8k and 50k channels) and the before/after table in the PR. Use the performance-reviewer agent
  before opening a PR.
- Android, Apple and Roku keep the same guide semantics; a change in the order of what paints first
  should be checked against the other apps.
