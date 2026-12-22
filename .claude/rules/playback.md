---
paths:
  - "app/src/main/java/com/aeriotv/android/core/playback/**"
  - "app/src/main/java/com/aeriotv/android/feature/player/**"
  - "app/src/main/java/com/aeriotv/android/feature/multiview/**"
  - "app/src/main/java/com/aeriotv/android/feature/miniplayer/**"
---
# Playback (Media3 / ExoPlayer)

- One `ExoPlayer` is held by `AerioExoPlayerHolder` so it survives fullscreen, mini player and
  channel changes. Detach surfaces rather than releasing it; only an explicit close destroys it.
- Avoid opening a second GET for a live channel already playing. It creates a new Dispatcharr
  client and can hit stream limits or a 503.
- A Dispatcharr 503 has two meanings, "stopping, retry the same URL" and "no stream, move on". See
  `Dispatcharr503.kt`.
- `playUrl`, `playRetainedLive`, `playCatchup`, `stop` and `destroy` are for callers outside the
  holder and start a new playback session. Inside the holder use `primeUrl`, `stopPipeline` and
  `releasePlayer`, which stay in it. A new way to tune from outside must start a session too.
- A recovery that waits before it re-tunes (a delay, a countdown, a network call) captures
  `PlaybackSessionToken.current` first and gives up when it changed, so an old channel never
  starts under a new one or after a close.
- The card `NoFrameHealLadder` raises has no auto-retry: a retry is a new tune, which runs the
  whole ladder again, forever. It waits for Retry Now or a channel change.
- Failure text shown to users goes through `PlaybackFailureCopy`. No raw errors, URLs, hosts or
  server messages on screen: screenshots must not expose a user's server.
- A movie frozen at one byte that the server will not send: `VodSessionRenewal` asks for a new
  Dispatcharr session, then `VodSkipPolicy` jumps ahead. Dropping the session id does not work, the
  server hands back the idle session. Log lines: `[RECOVER]`, tag AerioTrace.
- Read the header comment of a class before changing it. Many record a measured failure and an
  approach that was already tried and rejected.
- Keep timing and recovery decisions as pure classes (like `StallOverlayPolicy`) with unit tests.
