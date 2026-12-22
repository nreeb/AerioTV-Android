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
- Avoid opening a second GET for a live channel already playing. It creates a new Dispatcharr
  client and can hit stream limits or a 503.
- A Dispatcharr 503 has two meanings, "stopping, retry the same URL" and "no stream, move on". See
  `Dispatcharr503.kt`.
- Failure text shown to users goes through `PlaybackFailureCopy`. No raw errors, URLs or hosts on
  screen: screenshots must not expose a user's server. One server text is allowed: the sentence in a
  JSON `error` or `detail` field, shown as "Server: ..." by `PlaybackFailureCopy.serverCardText` and
  `PlaybackFailureCopy.statusLine`, and only when `PlaybackFailureCopy.safeServerReason` passes it
  (short, no URL, address, host name or HTML). A raw response body is never shown.
- Every delayed recovery job checks it still belongs to the same tune before acting
  (`primeGeneration`, the channel id), and every failure ends in a visible status line or card.
- `PlaybackTracer` only observes. Keep its `[TUNE]` and `[RECOVER]` lines whole when changing a tune
  or recovery path, and never log a URL.
- Read the header comment of a class before changing it. Many record a measured failure and an
  approach that was already tried and rejected.
- Keep timing and recovery decisions as pure classes (like `StallOverlayPolicy`) with unit tests.
