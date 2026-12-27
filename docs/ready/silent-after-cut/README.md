# A channel that is cut off waits 50 s on a silent connection (bug 25)

Not logged. Branch `ready/silent-after-cut`, cut from parent main 75b8ca52. Check: `cutoff` in `.github/ledger/drive.py`, TV emulator.
A channel plays, the made-up server cuts it off, the next connection stays silent and the one after it has video at once.

**Before, 2026-12-27, 6 of 6 runs:** the app waits 49 to 50 s on the silent connection. Picture back after 60 to 62 s when the server
ended the connection (3 runs), after 91 to 92 s when it went quiet (3 runs).
First seen on a real TV, on the fork's build: 50.9 s on a connection that sent nothing.

**The fix:** the silent connection stays open, and after 15, 26 and 37 s the app asks for the same channel on a second connection for
up to 8 s. With video there, the channel is opened again. **After: not run yet.**

Not tried: a real Dispatcharr server, an account that allows only one connection.
