---
paths:
  - "app/src/main/java/com/aeriotv/android/core/guide/**"
  - "app/src/main/java/com/aeriotv/android/core/parser/**"
  - "app/src/main/java/com/aeriotv/android/feature/livetv/**"
  - "app/src/main/java/com/aeriotv/android/feature/channels/**"
  - "app/src/main/java/com/aeriotv/android/feature/playlist/**"
  - "app/src/main/java/com/aeriotv/android/feature/splash/**"
  - "app/src/test/java/com/aeriotv/android/core/guide/**"
  - "app/src/test/java/com/aeriotv/android/core/parser/**"
  - "app/src/test/java/com/aeriotv/android/feature/livetv/**"
---
# Live TV guide

`docs/LiveTV.md` is the map: where channels and programs come from, and the launch path.

| Doing | Use |
|---|---|
| Any change or fix, from request to PR | live-tv-change skill |
| Finding the cause of a fault | live-tv-debugging skill |
| Anything people see, TV focus | live-tv-screens skill |
| Tests, fixtures, fakes | live-tv-mocks skill |
| The launch of the Live TV tab, a refresh | playlist-loading skill |
| Reviewing a diff | live-tv-reviewer agent, and live-tv-parity agent for the other apps |

- `docs/guide-semantics.md` defines channel identity, EPG matching, merge order, staleness, parsing
  and TV focus behavior for both platforms. Read the relevant section before changing any of them,
  and change the rule in that document first.
- A channel has one canonical id. It is never a tvg-id, a channel number or a bare integer.
- Programs are attached to channels once, at ingest. Nothing downstream guesses or re-derives.
- Do not group or sort program lists on the main thread; read `GuideIndex`.
- Parsing is streaming, never whole-file.
- The grid UI is under `feature/livetv/grid/`. `GuideGridState` is the only focus owner there. Check
  D-pad and touch behavior, in the Classic and Broadcast styles and with Channel Preview on.
- A D-pad press must not recompose `GuideScreen.kt`, `MainScaffold.kt` or the grid. Read the focus
  and viewport of `GuideGridState` in the draw pass, a snapshotFlow, a key handler, or the child that
  shows them (`GuidePreviewBanner` takes them as lambdas), never in the screen's own composition.
- Loading, empty and error states come from `feature/livetv/EmptyGroupNotice.kt`, the same in the
  guide and the channel list. An empty list keeps a focusable node.
- New work that starts by itself and reads or downloads a whole list goes through `LaunchQueue.run`
  (`EpgSweepGate.outsideViewing` when it also waits for playback): one piece at a time on TVs with under 3 GB. It must leave nothing half done when stopped. What the user asked for never waits.
- On TVs with under 3 GB, reading the stored guide waits while something plays (`EpgSweepGate.heldForViewing`).
  Rows somebody is looking at are still read: `onGuideOnScreen` for the guide, `GuideRowRequests` for
  a list over the player. A new list over the player must ask there too.
- Never block the cached launch paint on the network, and never show one profile's rows to another.
- Errors on screen never carry an exception's message or a host. `LogSanitizer.redact` removes
  credentials only. A failed load, refresh, test or switch is worded by `PlaylistErrorCopy`.
- Time text comes from `ClockFormat.short` and `ClockFormat.range` only, and a flag chip's shape
  from `EpgBadgeStyle`, in canvas code too.
