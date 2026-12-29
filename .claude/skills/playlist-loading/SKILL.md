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
| 3 | (gone since 2026-12-22: `sweepOrphanedDownloads` runs once per launch, from the Application in step 1, not here) | | |
| 4 | `activePlaylist()` (Keystore AES-GCM decrypt of three fields, memoized per DAO instance) | Room, `EncryptingPlaylistDao` | first Keystore use |
| 5 | `LaunchWorkHold.awaitPinPad` - waits only while a launch PIN pad is open | `LaunchWorkHold.kt` | the person |
| 6 | `loadCachedChannelsStamped`: whole `channel_snapshot` for the playlist, every column, `ORDER BY position` (sorted in a temp B-tree: the table has only a playlist index), then `SnapshotChannels.read` (one pass: `toChannel`, duplicate urls dropped, and the newest `fetchedAt` the refresh decision needs), `stripCatchupIfDenied` | `PlaylistRepository`, `ChannelSnapshotDao`, `core/data/SnapshotChannels.kt` | rows x columns; ~75-140 ms for 7.9k rows on a JVM, 1-2.5 s for 53k-100k; 1.2-1.7 s for 7.8k on a Chromecast HD |
| 7 | `ChannelSortKeys.of` on Default | `feature/livetv/ChannelSortKeys.kt` | per channel |
| 8 | `landingGroupFor` (DataStore read) | | small |
| 9 | State: `phase = ChannelsReady`, `channels`, `guidePaintPending = true`; `AppLaunchTrace.noteChannels()` | | |
| 10 | Guide composes but HOLDS the rows (shows `GuideLoadingNotice`) while `guidePaintPending`, up to `GUIDE_PAINT_HOLD_MAX_MS` (8 s); after that the channel rows draw as names until programmes land | `GuideScreen.kt` | waits for 11-12 |
| 11 | `loadEpgIfConfigured` -> `doLoadEpg` -> `publishGuideBatches`. Side by side: the identity check over ALL channels (`GuideIdentityHash.entriesOfDistinct` + `judge`, on Default, logged as `guide batch: identity`) and the programme read for the first 60 channels in the quick window (now -2 h .. +8 h) with `GuideCatalog.build`. The batch is published (with `guideReadyIds`) only once the check says the cache is not purged; then the same for 300 (`GUIDE_BATCH_ENDS`). Which channels are "first" comes from `GuideFirstRows.order`: the guide's own `computeDisplayChannels` with the sort, hidden groups, favorites, collections and recents | `feature/livetv/GuideFirstRows.kt` | identity hash is per channel; reads are indexed |
| 12 | First rows with programmes on screen: `[GUIDE] first paint` / `first paint with programs` | `GuideScreen.kt` | |
| 13 | `loadRestOfGuide` (Dispatcharr): all channels listed, the rest read in `GUIDE_CHUNK` chunks, rows around the viewport first (`GuideLoadQueue`, `onGuideRowsVisible`) | | |
| 14 | Identity judgement again (`CachedEpgPrep` in `doLoadEpg`), reusing the entries step 11 built for the same list; then the age rule decides a guide fetch | | |
| 15 | Channel refresh: after `AppSettleGate.awaitGuidePainted`, `PlaylistRepository.refresh` -> `fetchChannelsFor`; result kept as the same list when `sameChannelsForGuide` (compared on Default by `GuideChannelsSame`; `refreshPlaylist` does the same) | | network |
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
- `bootstrap: painted N cached channels in Tms (playlist, pin wait, read, sort keys, landing+publish)`
  then `[GUIDE] first paint`. Builds before 2026-12-22 also list `sweep` and `newest`.
- `guide batch: ... identity wait Wms` - how long a batch that was read and built waited for the
  identity check before it could be shown. `[GUIDE] first paint: catalog=none` means the paint hold
  ran out and bare names drew first.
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
  `GUIDE_PAINT_HOLD_MAX_MS`, so channel names wait for programmes (see 2026-12-22 below).
- Fixed 2026-12-21: `GuideIdentityHash` hashed two strings per channel with a new SHA-1 digest
  and `String.format` per byte, twice per launch, ahead of the first programme read. It now uses one
  digest per thread and a lookup table, once per launch (`entriesOfDistinct`); same output, pinned
  by `GuideIdentityHashEquivalenceTest`, timed by the `identity.entries` cases of the guide suite.
  JVM: 7,811 channels 35 ms -> 4 ms.
- Fixed 2026-12-21: every launch batch and every `GUIDE_CHUNK` of the rest of the guide rebuilt
  `GuideMatchMaps` for the whole channel list (about twenty passes over 7,916 channels);
  `bridgeChannelIds` and `GuideCatalog.build` now use `GuideMatchMaps.cached`.
- Since 2026-12-28 `loadRestOfGuide` waits on TVs with under 3 GB while something plays, and a read
  that has begun stops. "[VIEWING] holding the rest of the guide" in the log is that wait, not a hang.
- Since 2026-12-28 the launch channel refresh, `silentChannelRefresh`, the guide download and the TV home
  row wait the same way (`EpgSweepGate.outsideViewing`); a running download stops and starts over after.
  A refresh by hand, a first load and a Channel Profiles change never wait.
- Since 2026-12-28 launch work takes turns on those TVs (`core/app/LaunchQueue.kt`; the order is the enum
  `Work`), and work in small steps calls `awaitIdle` between two steps. Every device logs "[LAUNCH-JOB]
  <piece> started/ended" with the time it waited and ran, and what ran beside it: read those lines first.
  Do not wait for the queue inside a piece that holds a turn.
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
- Chromecast HD, release build, 7,799 channels, three cold launches, 2026-12-22, before the fixes
  below: `application onCreate` 386-1,250 ms on main; `bootstrap: painted` in 1,833-3,445 ms
  (sweep 74-189, playlist 49-78, newest 433-1,354, read 1,200-1,732, sort keys 32-93); then
  identity 570-908 ms, then the first 60 rows at 1,207-2,942 ms into the batches (read 454-1,734,
  build 133-234). Channels were in state 1.2-1.5 s before the first 60 rows drew. First 60 rows at
  +5.4 to +6.8 s from process start, 300 rows about 2.7 s later, every row about 1.3 s after that,
  then four more installs of every row up to +19 s.
- Changed 2026-12-22. Measured on the Chromecast HD the same day (same 7,799 channels, both builds
  made locally from the same commit bar these changes, installed in turn, two rounds, warm launches
  only): process start to the first 60 rows was 4.1 to 4.5 s before and 4.0 to 4.7 s after, first
  frame 1.2 to 1.6 s before and 1.3 to 1.8 s after. **No gain a viewer would see.** These are kept
  for what else they do, not for speed:
  - `newestChannelFetch` (`MAX(fetchedAt)`, 433-1,354 ms) ran as its own query ahead of the cached
    paint though only the refresh decision after the paint uses it. The value now comes from the
    rows the paint reads (`SnapshotChannels.read`). Measured: it had been warming the page cache for
    the read that followed. `newest` (308-384 ms) went and `read` grew from 910-940 ms to
    1,218-1,435 ms, so `bootstrap: painted` stayed at 1.4 to 1.6 s. One query fewer, no time saved.
  - `sweepOrphanedDownloads` (74-189 ms) ran ahead of the paint and again from the Application. It
    runs once, from the Application.
  - The identity judgement (570-908 ms) finished before the first programme read began. They now
    overlap; a purged cache is still never shown. Measured: `identity wait` 0 to 1 ms, the first batch
    lands 1,180-1,250 ms into the batches against 1,340-1,385 ms, but its read slowed from
    530-640 ms to 740-890 ms beside the hashing. About 0.1 to 0.2 s, inside the run to run spread.
  - The first 60 channels read were the first 60 of the playlist whenever the selection was All,
    Favorites, Recently Watched, a collection, or a group saved in another case, which need not be
    the rows on screen. `GuideFirstRows.order` uses the guide's own sort and filter.
  - `sameChannelsForGuide` walked and copied every channel on the main thread after the launch
    refresh; it runs on Default. A manual `refreshPlaylist` always installed a new list instance,
    which re-sorted the list and reinstalled every row even when nothing changed; it now keeps the
    instance when the list is the same.
- Not yet protected by a timing baseline: `SnapshotChannels.read` and `GuideFirstRows.order` need
  cases at 8k and 50k channels in `GuideBenchmarkTest`. They were written on 2026-12-22 but the
  machine was too busy to record a baseline (two runs differed by 2 to 4 times, and unchanged
  cases read 22 to 76% slow), so they are not in the suite. Add and record them on a quiet machine.
  Unit tests pin both to the code they replaced.
- Tried and held back, 2026-12-22 (a holding branch on the fork named hold/livetv-snapshot-index, no PR):
  - An index on playlist + position for `channel_snapshot`, so the launch read does not sort (DB
    version bump and a migration). Not measured on a device: a TV with the newer database cannot go
    back to the released build without losing the viewer's data, so it needs a spare device or an
    emulator with a large playlist. The read is the largest single step left (0.9 to 1.4 s).
  - The paint hold cap cut from 8 s to 1.5 s. The first rows land 1.2 to 1.4 s after the channels,
    so the cap would expire on slower launches and bare names would draw first.
- Still sequential: steps 6 and 7 (the channel read, then sort keys) come before step 11 starts.
- After the first rows the guide still installs every row several more times as the rest loads
  (four more full installs up to +19 s in the launches above). Not changed here.

Open ideas, not yet built or measured (measure before claiming anything, see the performance skill):
- Rejected (2026-12-21, too risky): a "launch frame" file of the first screen drawn before Room.
  A second copy of the guide can disagree with the real data (clock, removed channels, settings,
  profiles). Don't propose it again.
- Application start before the first frame (about 25 singletons and several service starts on the
  main thread in `AerioTVApplication.onCreate`).
- Read the landing group's rows first (`playlistId, groupTitle` order) and the rest after.
- Draw the first screen of channel rows as names (`GuideIndex.nameCells`) the moment the channels
  are in memory and fill programmes in when the first batch lands, instead of the paint hold.
  Needs: the guide's settings loaded first (hidden groups must never flash), and a TV check that
  focus and scroll do not move when the rows are swapped.
- The quick window's widening read (+1 day) and the chunked rest-of-guide load for M3U and Xtream
  sources (only Dispatcharr reads the rest in chunks).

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
