# A channel without a usable picture stays on "Reconnecting..."

Bug 22. Branch `ready/stuck-reconnecting` on the fork, cut from parent main 75b8ca52, one commit with a test. The fork owner asked for it on
2026-12-25. Its unit tests and the emulator check are running or queued; no text for the parent before that.

| TV emulator, Android 14, parent main 75b8ca52, 2026-12-25 | Result |
|---|---|
| Run 51823345153, one round of 100 s | "Reconnecting..." from about 6 s to the end |
| Run 51839615511, three rounds of 180 s | "Reconnecting..." from about 8 s to the end, 3 of 3 |
| Channel opened again by the app | never, in all 4 rounds |
| Message or Retry button | never, in all 4 rounds |

The log says "playback stalled: state=2 ... buffered ahead 4529 to 5465 ms, ingest quiet 0ms; showing Reconnecting" and nothing after that.

**The feed is made up:** good sound, and every video frame damaged on purpose. How often a real channel does this is not known, and an issue must say so.

**A real case that looks alike:** closed issue 157 on the parent (Shield, 0.5.13). After a stream switch to another codec the app stayed on
"Reconnecting" for over 13 minutes while the server kept sending. That one is closed; its way in was different. It asked for the same thing: open the
channel again when nothing moves while bytes keep arriving. An issue for this bug should link to it.

**Cause.** From the log of the first run: READY at 19:22:36.2, back to BUFFERING at 19:22:41.1. Media3 calls the video renderer ready for 5 s
without a frame, then waits for one forever. The app's black-picture check also needs 5 s, and only counts while the player is playing, so it is always
just too late. The cold-start checks need a channel that never played, and the reload needs an empty buffer; about 5 s is ahead.

**The fix** (`NoFirstFrameStallRule`): after 12 s of that, open the channel again once. If there is still no picture, show the "Channel Unavailable" card
with "This device couldn't decode this stream." and Retry. The card does not retry by itself, like the one in `ready/no-picture-card`: such a feed fails
the same way each time. It follows the setting for recovering frozen streams.

**Not covered:** HLS channels, Multiview tiles.

**Not tried:** a real TV, a phone, a real channel. Apple and Roku: not checked.
