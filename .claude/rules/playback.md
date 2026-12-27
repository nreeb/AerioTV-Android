---
paths:
  - "app/src/main/java/com/aeriotv/android/core/playback/**"
  - "app/src/main/java/com/aeriotv/android/feature/player/**"
  - "app/src/main/java/com/aeriotv/android/feature/multiview/**"
  - "app/src/main/java/com/aeriotv/android/feature/miniplayer/**"
  - "app/src/main/java/com/aeriotv/android/core/timeshift/**"
  - "app/src/main/java/com/aeriotv/android/feature/channels/**"
  - "app/src/main/java/com/aeriotv/android/feature/playlist/**"
  - "app/src/test/java/com/aeriotv/android/core/playback/**"
  - "app/src/test/java/com/aeriotv/android/feature/player/**"
---
# Playback (Media3 / ExoPlayer)

`docs/LiveTV.md` is the map: the tune path, the one-player model, and which class decides each
recovery.

| Doing | Use |
|---|---|
| Any change or fix, from request to PR | live-tv-change skill |
| Finding the cause of a fault, reading the trace | live-tv-debugging skill |
| Player screens, status lines, failure cards | live-tv-screens skill |
| Tests, and what no fake covers | live-tv-mocks skill |
| Timing a channel change or a session | performance skill |
| Reviewing a diff | live-tv-reviewer agent, and live-tv-parity agent for the other apps |

- One `ExoPlayer` is held by `AerioExoPlayerHolder` so it survives fullscreen, mini player and
  channel changes. Detach surfaces rather than releasing it; only an explicit close destroys it.
- Never open a second GET for a live channel, not even for a few seconds to see if it has video.
  It is a new client to the server: a stream limit then ends the oldest one, which can be another
  person's TV, and it can hit a 503. Close the old connection first (owner's rule, 2026-12-27).
- A Dispatcharr 503 has two meanings, "stopping, retry the same URL" and "no stream, move on". See
  `Dispatcharr503.kt`.
- While a 503 failover walk step runs, the generic reload ladder stands down; the walk's outcome
  or a time bound hands recovery back (`Live503WalkGate`). A reload behind the walk cancels it.
  Every way a step that began on a 503 can end must report an outcome (`ABORTED` when it ended
  before trying), or the viewer waits out the whole time bound.
- A playhead frozen while READY with media buffered is healed by `FrozenPlayheadRule`, not the
  stale reload (which needs an empty buffer). Its thresholds are unmeasured; tune from device logs.
- `playUrl`, `playRetainedLive`, `playCatchup`, `stop` and `destroy` are for callers outside the
  holder and start a new playback session. Inside the holder use `primeUrl`, `stopPipeline` and
  `releasePlayer`, which stay in it. A new way to tune from outside must start a session too.
- A recovery that waits before it re-tunes (a delay, a countdown, a network call) captures
  `PlaybackSessionToken.current` first and gives up when it changed, so an old channel never
  starts under a new one or after a close.
- The card `NoFrameHealLadder` raises has no auto-retry: a retry is a new tune, which runs the
  whole ladder again, forever. It waits for Retry Now or a channel change. The card of
  `NoFirstFrameStallRule` does auto-retry, so a feed the provider repairs comes back.
- Failure text shown to users goes through `PlaybackFailureCopy`. No raw errors, URLs or hosts on
  screen: screenshots must not expose a user's server. One server text is allowed: the sentence in a
  JSON `error` or `detail` field, shown as "Server: ..." by `PlaybackFailureCopy.serverCardText` and
  `PlaybackFailureCopy.statusLine`, and only when `PlaybackFailureCopy.safeServerReason` passes it
  (short, no URL, address, host name or HTML). A raw response body is never shown.
- Every failure ends in a visible status line or card. A button on one takes
  `Modifier.failureCardFocusRing()`, or a TV shows no focus on it.
- The player's chrome never names the engine or the container; that is the PLAYER line of the
  Stream Info sheet.
- A movie frozen at one byte that the server will not send: `VodSessionRenewal` asks for a new
  Dispatcharr session, then `VodSkipPolicy` jumps ahead. Dropping the session id does not work, the
  server hands back the idle session. Log lines: `[RECOVER]`, tag AerioTrace.
- `PlaybackTracer` only observes. Keep its `[TUNE]` and `[RECOVER]` lines whole when changing a tune
  or recovery path, and never log a URL.
- Read the header comment of a class before changing it. Many record a measured failure and an
  approach that was already tried and rejected.
- Keep timing and recovery decisions as pure classes (like `StallOverlayPolicy`) with unit tests.
