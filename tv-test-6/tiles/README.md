# tiles (issue 276): Multiview with a server that needs a while

Real Chromecast HD, Android 14, 2026-12-30, 12:42 to 13:41 US Mountain, on the TV's own network. Builds from run 52180945414, scripts of `73b20eb6`
with `../script-change-2026-12-30.patch`. Two tiles, a made-up server that sends nothing for a while on every connection.

| | Parent | With the fix |
|---|---|---|
| Silent for 20 s, 3 runs, 6 tiles: "Playback Problem" | 6 of 6, after 33 s | 0 of 6 |
| the same: connections for each tile | 2 | 1 |
| the same: first picture | 37.6 to 37.9 s | 21.5 to 21.8 s, 5 of 6 tiles, see below |
| Silent for 35 s, 1 run | no picture in 110 s, 14 connections, "Playback Problem" | 36.6 and 36.7 s, one connection each |
| Never sends anything, 1 run: "Playback Problem" | 32.8 s | 52.1 s |
| No wait, 2 runs: first picture | 2.0 s | 1.8 to 2.0 s |

- **The fault of issue 276 happens on a real TV, and is gone with the fix.** As on the emulator. Here the parent's tiles have their picture
  sooner after the card than there (38 s, not 40 to 95 s).
- In the third run with the fix the log has no first picture for channel 1. It reached "ready" with channel 2, had one connection, no card, and
  data until the end. Whether it showed a picture is not known.
- **The pictures do not help with that:** with two tiles the video is plain dark grey in all of them but one, on both builds, also without
  a wait. It is the black area of the other items, here over the whole tile. The times above come from the app's log. **The owner looked at the TV on 2026-12-30: the test video looks normal there, so the black area is only in the screenshots.** That was not said of the tile in question.
- The price, known before: a server that never answers is reported after 52 s and not 33 s.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
