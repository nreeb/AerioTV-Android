# A Multiview tile gives a slow server no time to start

Bug 24, logged 2026-12-28: [issue 276](https://github.com/jonzey231/AerioTV-Android/issues/276). Branch `ready/tile-late-first-byte` on the fork, cut from parent main 75b8ca52, one commit with its test. The same fault as bug 23, in the tile's own check.

**Before and after** (TV emulator, Android 14, 2026-12-27, run 52106928775, `before.txt` and `after.txt`). Two tiles, a made-up server:

| | Parent main | With the fix |
|---|---|---|
| Silent for 20 s, 3 runs, 6 tiles: "Playback Problem" | 6 of 6, after 34 to 35 s | 0 of 6 |
| Connections for each tile in 110 s | 2 to 5 | 1 |
| A picture that lasts | one tile after 40 s, the others after 76 to 95 s | 21.7 to 23.0 s |
| Silent for 35 s, 1 run | no picture in 110 s, 13 connections | 37.0 and 37.8 s, one connection each |
| Never sends anything, 1 run: "Playback Problem" | 34.8 s | 53.8 s |
| No wait, 2 runs | 5.5 to 6.1 s | 5.5 to 6.7 s |

The first run on the parent's code (52045217330, `before-first-run.txt`) says the same: the card on 6 of 6 tiles after 35 s, pictures that lasted after 76 to 108 s.
The parent's full unit tests pass on the branch, both flavors (run 52106950639).

**Cause.** The tile opens its channel again after 15 s of buffering without growth, whether or not anything has come. After the second time it shows the card, whose retries come
5, 10 and 20 s apart and each drop the connection that is still waiting.

**The fix.** `TileStallClock`: a tile that has received under 64 KB waits 50 s, the full player's limit for a silent channel, and then shows the card at once. When the video flows, the
15 s start. A tile that stops getting data while it plays is opened again after 15 s, as today (the case the check was written for).

A review of the first version, 2026-12-27, found two gaps, both closed: the tile's connection itself ended after 30 s without data (8 s after Change Channel), so the real
limit was 30 s; it is 55 s now, as in the full player, and the time to connect is unchanged. And a change from one silent channel to another left the new one only the rest of
the wait; each opening now has its own.

**The price:** a server that never answers is reported after 50 s and not 35 s. A server that goes silent for good while the tile plays: opened again after 15 s as today, and the
card after about 66 s and not 31 s, by reading.

**Not changed:** the card's own retries, so a server that needs more than 50 s still meets them. A tile whose account may switch streams: that one waits already.

**Also seen in review, left as it is.** After Change Channel an HLS tile (`.m3u8`) whose request hangs now waits up to 55 s before it asks again, not 8 s; the full player does
the same. And with a server that never answers, the read timeout falls in the card's first 5 s, so one more short connection can be opened there.

**The other apps, by reading only.** Apple has a fault of the same kind on another timer, in the full player and in tiles: a channel that cannot switch streams keeps its
connection for 30 s of silence and then opens it again, so a server that needs 20 s is fine and one that needs 35 s is not. A channel given as `.m3u8` may be given up after about
12 s. Roku has no Multiview.
