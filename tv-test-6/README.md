# TV test 6: results as they come in

**Part of it runs over Tailscale since 2026-12-29, with the owner's OK, while the owner is away.** Only the items that do not depend on smooth video:
groups, order, banner, hints, season, search, errors, blackout. The connection: 30 of 30 pings answered, 197 ms on average, 20 MB in 78 s.
It paused from 10:41 to 11:28 US Mountain, because the TV was off and the Chromecast asleep. The owner agreed to going on.
**This round ended 2026-12-29, 14:43: all eight items are done**, but for the player part of hints, which has no result. No connection drop.
**TV test 6 is over, 2026-12-30, 17:54: all 17 items have run.**
**The others ran on the TV's own network, 2026-12-30**, with a new OK from the owner: late, stuck, startover, stale, tiles, jump, silentpart, sync, cutoff.
Scripts of `73b20eb6` with `script-change-2026-12-30.patch`: a channel tested with the 20 s silence broke the made-up playlist for the next build. The app had no part in it.

**The black or dark grey area in pictures with video is only in the screenshots.** The owner looked at the TV while a test video played, 2026-12-30, and it
looks normal there. So the pictures of this TV do not show whether video plays; the logs do.

Builds since 2026-12-29: run 52180945414, scripts of `aa783c30`. The first try of `late` below is older.

Real Chromecast HD, Android 14, 2026-12-27. Builds from run 52108895659, plan in `docs/ready/tv-test-6.md`.
Separate test app; the owner's own app is not touched. This page is updated after each item.
Each finished item has its own folder here with its pictures, logs and result.

| Order | Item | Issue | Status | Result |
|---|---|---|---|---|
| 1 | late | 272 | done 2026-12-30, on the TV's own network | a server silent for 20 s: the joined channel's connection is dropped twice 3 of 3 times on the parent, picture after 70 to 75 s; never with the change, 23 s; see `late/README.md` |
| 2 | groups | 270 | done 2026-12-29, over Tailscale | put down with OK, the group is hidden 2 of 2 times on the parent, 0 of 2 with the fix; see `groups/README.md` |
| 3 | order | 273 | done 2026-12-29, over Tailscale | with Sports moved above News, All Channels starts with Channel 9 on the parent, 3 of 3 starts, and with Channel 1 with the fix, 3 of 3; see `order/README.md` |
| 4 | stuck | 271 | done 2026-12-30, on the TV's own network | the fault does not happen on this TV, 0 of 3 on both builds, so the change is not tested by it; no message is shown for the damaged picture; see `stuck/README.md` |
| 5 | startover | 274, 275 | done 2026-12-30, on the TV's own network | Watch from Start opens a program that is on at its start 11 of 11 times and goes on by itself; Play from Beginning goes to 0 s (once); neither is on the parent; see `startover/README.md` |
| 6 | stale | 265 | done 2026-12-30, on the TV's own network | a channel closed during the server's wait starts again unseen 3 of 3 times on the parent, 0 of 3 with the fix; see `stale/README.md` |
| 7 | banner | 266 | done 2026-12-29, over Tailscale | "1440 h left" on a channel without a guide 9 of 9 times on the parent, no times 9 of 9 with the fix; see `banner/README.md` |
| 8 | blackout | 268 | done 2026-12-29, over Tailscale | changed build only: the button and the automatic check both reach the good stream, 3 of 3 each; a channel with the program on both streams is left alone; see `blackout/README.md` |
| 9 | hints | 269 | done 2026-12-29 and 30 | guide line and empty DVR tab say how to record with the change, not on the parent; the player has a Record button on both; see `hints/README.md` |
| 10 | season | 262 | done 2026-12-29, over Tailscale | changed build only: marking, unmarking and Cancel all work, and it is kept after a restart; see `season/README.md` |
| 11 | search | 260 | done 2026-12-29, over Tailscale | changed build only: 6 of 6 searches as expected, 5 of 5 results open their page with the remote in it; see `search/README.md` |
| 12 | tiles | 276 | done 2026-12-30, on the TV's own network | a server silent for 20 s: "Playback Problem" on 6 of 6 tiles on the parent, 0 of 6 with the fix; the pictures show no video on either build, the times are from the log; see `tiles/README.md` |
| - | errors | 267 | done 2026-12-29, over Tailscale | the parent shows the technical text with the server's address 3 of 3 times, the change a plain sentence without it 3 of 3; see `errors/README.md` |
| 13 | jump | 257 | done 2026-12-30, on the TV's own network | when a slow list arrives the player goes back to the earlier channel 3 of 3 times on the parent, 0 of 3 with the fix; see `jump/README.md` |
| 14 | silentpart | 256 | done 2026-12-30, on the TV's own network | the movie stays frozen at the silent part 3 of 3 times on the parent; with the fix it goes on after about 16 s, 3 of 3; see `silentpart/README.md` |
| 15 | sync | 258 | done 2026-12-30, on the TV's own network | with a remote Audio Sync cannot be changed on the parent; with the change it can, and channel 1 keeps +1500 ms after a restart while channel 2 stays at 0; see `sync/README.md` |
| 16 | cutoff | 277 | done 2026-12-30, on the TV's own network | the picture is back after 60 s on the parent and 33 s with the fix, 3 of 3 each; a server that needs 40 s takes 73 s and not 44 s, but not on a Dispatcharr address; see `cutoff/README.md` |

Also done today: the background refresh test (issue 250), in `tv-test-4/part-f`.
