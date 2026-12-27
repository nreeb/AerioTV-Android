# A channel that is cut off waits 50 s on a silent connection (bug 25)

Not logged. Branch `ready/silent-after-cut`, cut from parent main 75b8ca52. Check: `cutoff` in `.github/ledger/drive.py`, TV emulator.
A channel plays, the made-up server cuts it off, the next connection stays silent and the one after it has video at once.

**Before, 2026-12-27, 6 of 6 runs:** the app waits 49 to 50 s on the silent connection. Picture back after 60 to 62 s when the server
ended the connection (3 runs), after 91 to 92 s when it went quiet (3 runs).
First seen on a real TV, on the fork's build: 50.9 s on a connection that sent nothing.

**The fix:** only the first connection after a cut-off is given up sooner: after 28 s, longer on a channel known to start slowly, and
after 42 s on a Dispatcharr address, whose server can be silent for 20 to 40 s while it moves to another source. Once for each cut-off.
**After: not run yet.**

Cost: any other server that needs 28 to 50 s after a cut is asked to start over once.
Not covered, still up to 50 s: a channel reopened after a "Channel is stopping" answer or on a changed address.
Not tried: a real Dispatcharr server.
