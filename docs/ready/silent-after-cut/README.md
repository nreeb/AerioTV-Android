# A channel that is cut off waits 50 s on a silent connection (bug 25)

Logged 2026-12-28: [issue 277](https://github.com/jonzey231/AerioTV-Android/issues/277). Branch `ready/silent-after-cut`, cut from parent main 75b8ca52. Check: `cutoff` in `.github/ledger/drive.py`, TV emulator.
A channel plays, the made-up server cuts it off, the next connection stays silent and the one after it has video at once.

**Before, 2026-12-27, 6 of 6 runs:** the app waits 49 to 50 s on the silent connection. Picture back after 60 to 62 s when the server
ended the connection (3 runs), after 91 to 92 s when it went quiet (3 runs).
First seen on a real TV, on the fork's build: 50.9 s on a connection that sent nothing.

**The fix:** only the first connection after a cut-off is given up sooner: after 28 s, longer on a channel known to start slowly, and
after 42 s on a Dispatcharr address, whose server can be silent for 20 to 40 s while it moves to another source. Once for each cut-off.

**Before and after in one run, 2026-12-27** (run 52131684128, Android 14; `before.txt`, `after.txt`). Seconds from the cut:

| The channel is cut off, then | Parent main: waits / picture after | With the fix: waits / picture after |
|---|---|---|
| connection ended, next one silent, 3 times | 50.5, 50.4, 50.5 / 61.7, 60.3, 60.4 | 27.7, 27.3, 28.2 / 33.6, 32.6, 33.8 |
| server goes quiet, next one silent, 3 times | 50.1, 50.2, 50.1 / 91.9, 92.0, 83.7 | 28.1, 28.1, 28.1 / 54.6, 64.6, 63.4 |
| Dispatcharr address, next one silent, 2 times | 50.0, 50.1 / 60.3, 61.0 | 41.6, 42.2 / 46.0, 46.6 |
| next connection good, ended / quiet, once each | picture after 4.7 / 35.4 | picture after 4.8 / 36.0 |

The connections opened after the cut never overlapped, on either build.

**Servers that are slow after the cut, 2026-12-27** (run 52156026920, twice each; `slow-before.txt`, `slow-after.txt`). Seconds from the end of the
old connection to the picture:

| The server needs | Parent main | With the fix |
|---|---|---|
| 20 s | 21.0; 41.6 (the player was rebuilt on the first bytes, issue 272) | 21.4, 20.9: left alone |
| 40 s, Dispatcharr address | 41.0, 40.6 | 40.7, 40.7: left alone |
| 40 s, any other address | 41.9, 40.8 | **69.4, 69.5: asked to start over once, so about 28 s later** |

So the cost is measured: a server that is not Dispatcharr and needs 28 to 50 s after a cut gives its picture about 28 s later than before.
The old connection is closed before the new one opens in all of these. The fork owner chose to keep the 28 s, 2026-12-27.
Not covered, still up to 50 s: a channel reopened after a "Channel is stopping" answer or on a changed address.
Not tried: a real Dispatcharr server.

**Apple TV, 2026-12-28, run 52381084383:** not the same fault. Parent main 0b82d855, simulator, 2 rounds: the silent connection is dropped after 30 s, the
video is back 32 s after the cut and 54 s when the server first goes quiet. Nothing to change there. Posted on issue 277, 2026-12-29: `comment-277-apple.md`.
