# A Multiview tile gives a slow server no time to start

Bug 24. Branch `ready/tile-late-first-byte` on the fork, cut from parent main 75b8ca52, one commit with its test. The same fault as bug 23, in the tile's own check.

**On the parent's code** (TV emulator, Android 14, 2026-12-27, run 52045217330, `before-first-run.txt`): two tiles, a made-up server that sends nothing for 20 s on every
connection. In 3 of 3 runs each tile dropped its connection at 15 s, showed "Playback Problem" ("The server isn't sending any video for this channel") after 35 s and connected 4 to
6 times in 110 s. Pictures that lasted came after 76 to 108 s. Without the wait both tiles play after 5 to 6 s on one connection, 2 of 2.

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
