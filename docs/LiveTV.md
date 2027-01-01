# Live TV and live playback: a map

For agents and people changing the guide, a channel change, or what the player does when a stream
misbehaves. It says where things are and which class decides what; the code and each class's header
comment hold the detail and the measurements. Rules: `.claude/rules/guide.md`,
`.claude/rules/playback.md`. Guide rules shared with the Apple app: `docs/guide-semantics.md`.
How to work: the live-tv-change, live-tv-debugging, live-tv-screens and live-tv-mocks skills.

Paths are under `app/src/main/java/com/aeriotv/android/`.

## 1. From a key press to the first frame

1. **Press.** A zap (D-pad Up or Down, number entry), a pick in the channel list or recents
   (`feature/player/PlayerScreen.kt`), or Select in the guide (`Navigation.kt`, when the tune starts in the
   mini player). Each calls `AerioExoPlayerHolder.markTunePress` first, so the
   trace starts at the real key event: `[TUNE] press`.
2. **Skip or tune.** If the holder already plays that channel and is not idle, nothing is opened
   (`[TUNE] prime skipped`). With Keep Recent Channels Live, a kept buffer is adopted with no new
   request (`AerioExoPlayerHolder.playRetainedLive`).
3. **`AerioExoPlayerHolder.playUrl`.** Starts a new playback session (`PlaybackSessionToken`, as
   do `playRetainedLive`, `playCatchup`, `stop` and `destroy` from outside the holder; the holder's
   own recoveries use the private `primeUrl`, `stopPipeline` and `releasePlayer` and stay in the
   session), bumps `primeGeneration` (every delayed job of the old tune is now stale), resets the watchdog, picks the start buffer for the channel (`StartWaitPolicy`: at once, unless it stalled in 3 plays in a row)
   (`GateSwitchingLoadControl` swaps it on the running player, no rebuild), builds the source and
   prepares. `[TUNE] playUrl`.
4. **The source.** A live raw-TS URL becomes a progressive source over the holder's own HTTP stack
   with a custom extractor chain: `safeTsExtractor` (survives corrupt audio headers), inside
   `SpliceResetTsExtractor` (a server-side switch handled as a fresh start, no new GET), inside
   `AudioOnlyTrackGuard` (a declared video track that never sends a picture), inside
   `ContinuousTsExtractor` (one timeline across the switch). HLS
   and DASH take Media3's own sources. Load errors go through `Live503LoadErrorPolicy`, so Media3
   never retries a 503 by itself.
5. **Open.** `LiveConnectionRegistry` holds the request (at most 3 s) until no other connection to
   the same channel is open; `StreamGate` refuses it while the server is rate-limiting. `[TUNE] open`.
6. **First byte.** `[TUNE] firstByte`. Until it arrives `LiveStreamFailover` counts the silence.
7. **Ready, first frame.** `[TUNE] ready`, then `[TUNE] press->firstFrame` with the whole
   breakdown. An audio-only channel counts its first audio as the first frame.

`PlaybackTracer` (`core/playback/PlaybackTrace.kt`) writes all of this in release builds and never
changes playback. Reading it, and what healthy numbers look like: the live-tv-debugging skill.

## 2. One player

- `AerioExoPlayerHolder` is a process singleton holding the one `ExoPlayer` for the main picture. It
  survives the player screen, the mini player and channel changes: screens detach the surface
  (`AerioExoPlayerHolder.detach`), and only an explicit close destroys it.
- The picture is one view for the activity's lifetime, `PersistentExoWindow`, mounted above the
  navigation host. `ExoWindowState` says hidden, fullscreen or mini; only size and position change.
  `MiniPlayerSession` remembers what the mini player shows.
- One connection per playing channel. A second GET makes a new client on the server and can hit a
  stream limit or a 503. Everything that could be solved by reopening is solved on the kept
  connection where possible (a stream switch, a re-tune to a kept channel).
- Multiview is the exception: each tile owns a player and its own `LiveStreamFailover`
  (`feature/multiview/MultiviewScreen.kt`), registered in `MultiviewTilePlayers`, with tile rules in
  `TileLive503Policy` and `TileLiveCalls`.
- Live Rewind tees the same bytes to disk (`TimeshiftController`); it never opens its own stream.
  The thread that receives the video never waits for that disk (`LiveAdmission`): when the write queue
  is full, one stretch is left out of the rewind buffer, with a gap marker, and the picture goes on.

## 3. The recovery ladder

The holder's watchdog ticks once a second (`startWatchdog`); error callbacks arrive in its player
listener. The holder acts; a pure, unit-tested class decides. Every action logs `[RECOVER]`.

| Situation | Decided by | What happens |
|---|---|---|
| Connected but no bytes at the start | `LiveStreamFailover` (silence, not elapsed time; 28 s on a first tune, 12 s per later step, longer on a channel learned to start slowly) | Dispatcharr admin account: walk the channel's streams with change_stream on the kept connection. Others: "Reconnecting" status, then the rows below |
| Nothing decoded after a tune | `LiveNoProgressPolicy` | Bytes flowing for 15 s, counted from when they began and not from the opening: a local decoder fault, rebuild the player. True silence: walk, or one reload, then unavailable |
| Nothing at all from the first connection after a cut-off | `CutOffReconnect` | The channel was playing, lost its stream, and the new connection has sent no byte for 28 s (up to 45 s on a channel learned to be slow; 42 s on `/proxy/ts/`, because Dispatcharr can be silent for 20 to 40 s while it moves to another source): one reload in place, once for each cut-off. After that the full 50 s again. Any byte, a first opening or a tune that can walk: not used. Never ask on a second connection instead: a stream limit ends the oldest one for it |
| A Multiview tile buffers without getting anywhere | `TileStallClock` | Nothing came yet: 50 s from this opening, then the tile's card; the connection's read timeout must stay above that. Video flows but the buffer does not grow for 15 s: open the channel again once, then the card. A tile whose account may switch streams walks instead |
| No video frame, sound playing | the watchdog's no-frame steps, `NoFrameHealLadder` | reload, then recreate the player, then the decode failure card, which does not auto-retry (a retry would run the whole ladder again); a dead surface rebuilds player and surface |
| Never a first frame, player back in BUFFERING with media ahead (raw TS live) | `NoFirstFrameStallRule` | After 12 s: one reload of the same url, then after 12 s more the unavailable card, which does auto-retry so a repaired feed comes back. The 12 s count from when 1.5 s of media is ahead. Runs before the no-progress net, which would hold the tick while bytes flow. Not HLS, Live Rewind, catch-up or multiview tiles |
| Catch-up of a program still on ends where the archive was written to | `AiringCatchup.Continuation`, `CatchupNextPart` | Asks for the program again from there, a minute apart, three times without anything new, then a message. A program over before it was opened is left alone |
| Should "Reconnecting" show | `StallOverlayPolicy` | Status only; never by itself a reload |
| Buffer ran dry mid-play | `ResumeGatePolicy`, with `FeedRatePolicy` telling bursty from starved | Hold until a cushion is back, or play on at once when the feed is below real time; the stall teaches the next tune's start buffer |
| Playhead and ingest both stale | the watchdog's stale check | In-place reload, at most three in a row |
| Playhead frozen while ready with media buffered (raw TS live) | `FrozenPlayheadRule` | After 12 s: reload, then rebuild player and surface. Stands back during a channel switch. Thresholds unmeasured |
| 503 | `Dispatcharr503`, `Live503WalkGate` | "Channel is stopping": wait and retry the same URL within a budget. Anything else: walk or the standing retry. While a walk step is pending the reload ladder stands down; every step that began on a 503 reports an outcome, and the ladder runs when it does or after a time bound |
| Connection limit (the server's exact 429 or 503 text) | `DispatcharrConnectionLimit` | A notice with Retry. No automatic retry, no walk |
| Rate limit, API key lockout, rejected key | `StreamGate`, `StreamAuth` | A countdown and one retry, or a notice |
| Stream ended cleanly | `StreamEndVerifier` | Reconnect on a growing backoff; stop only when the account is proved to be at its limit |
| Server switched the stream under the connection | `ContinuousTsExtractor`, `SpliceControl`, `ResumeGatePolicy.SwitchWindow` | Timestamps rebased, old buffer skipped, reloads suppressed while the switch settles |
| Video codec type changed across a switch | `CodecChangeRule` | Never in place: stop, wait for the decoder to release, settle, prepare again |
| Vendor codec process died | `CodecHalRecovery` | Settle, rebuild in the same mode, at most twice in 30 s |
| Declared video never arrives | `AudioOnlyGraceRule`, `AudioOnlyChannelMemory` | Drop the silent track and play audio; restart as video if a picture appears |
| A multiview tile's 503 | `TileLive503Policy` | The tile's own ladder |
| A feed is a blackout slate | `BlackoutCheck` and `core/playback/blackout/` | Walk to another feed of the channel |
| A feed picked by the blackout check stops | `PinnedFeedWatch`, `BlackoutPin` | Recoveries stay on that feed. After 20 s, or at once when it failed, look at the channel's other feeds; after a minute, back to the normal channel |

Every rung ends somewhere a person can see: a status line (`AerioExoPlayerHolder.liveStatusText`,
drawn by `LiveFailoverStatusOverlay`), the connection notice, or `markStreamUnavailable`, which
stops the player and shows Channel Unavailable with a 5 s auto-retry owned by the holder (so it
runs in the background too) and a manual Retry. Words come from `PlaybackFailureCopy`.

Invariants across the ladder:
- A delayed action checks it still belongs to the same tune (`PlaybackSessionToken`,
  `primeGeneration`, the channel id, a retry generation) before acting. A zap or close must leave nothing that can fire later.
- Budgets are counted (reloads, rebuilds, walk steps, 503 retries). Nothing retries without end
  except the visible unavailable retry.
- Two recoveries do not overlap: reloads are suppressed inside a switch window, a notice blocks
  re-priming until Retry.
- A bursty feed is normal on some proxies (seconds without bytes, then a burst). Only falling
  behind real time over minutes is starvation.

## 4. Launch

On a cold launch the guide paints channel rows with programs from what is on disk, and the network
refresh lands behind it without moving anything. `PlaylistViewModel.kt` does it in steps: cached
channel snapshot, a paint hold with a timeout, the first 60 then 300 channels' programs in a quick
window, the rest in chunks around the viewport, then the refresh. The timeline, its costs, the log
lines and the rules for changing it are the playlist-loading skill; read it before touching
anything on that path.

## 5. Where the guide's data comes from

- **Channels**: `PlaylistRepository.kt` fetches by source kind (Dispatcharr lists, Xtream Codes API,
  a streamed M3U through `M3UParser`), stores a snapshot per playlist and profile scope
  (`ChannelSnapshotDao`), and the view model holds the list. Order and groups:
  `feature/livetv/ChannelSortKeys.kt`, `feature/livetv/DisplayChannels.kt`.
- **Programs**: for Dispatcharr the server's grid plus XMLTV sources, merged in the order of
  `docs/guide-semantics.md` section 3; otherwise the playlist's XMLTV. Parsed as a stream
  (`core/parser/`), matched to channels once at ingest (`GuideMatchMaps`), deduplicated
  (`GuideMerge`), saved (`EpgProgrammeDao`).
- **Identity**: every channel has one canonical id; `GuideIdentityHash` over the loaded ids decides
  whether the stored guide still belongs to this channel list.
- **Reading**: `GuideCatalog` holds a `GuideIndex` per channel; the grid reads cells and holes from
  it and never sorts or groups on the main thread. `GuideLoadQueue` orders what is read next.
- **Drawing and focus**: `GuideGridState` owns focus and the timeline; `GuideGrid.kt` draws visible
  rows in one pass each; `GuideScreen.kt` decides loading, empty and error states. A key press
  recomposes only what shows focus (the Channel Preview banner) and redraws the rows it
  touches; the screen and the app shell (`ScaffoldPlaylistState`) stay out of it.
- **Words for a failed load**: `PlaylistErrorCopy` turns a failed load, refresh, test or switch into
  a fixed sentence. The thrown error's text goes to the log only; it names the person's server.

## 6. Known gaps

- No test plays a stream: the holder and its watchdog are covered only by the pure rules they call
  and by device sessions (the live-tv-mocks skill, "Missing").
- Rough edges in what people see: the live-tv-screens skill keeps the dated list.
