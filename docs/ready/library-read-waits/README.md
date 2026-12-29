# The library read waits while something plays (bug 30)

**Not ready to log: the fault was not made to happen on the parent's code.**

- Branch `ready/library-read-waits`. It needs `ready/background-refresh-after-player` and `ready/library-scan-stop` first.
- The parent's own unit tests pass with it, Github and Play (run 52396793416).
- Phone emulator, Android 14, 133,200 movies, 2026-12-28 (run 52396793615), 13 starts on each build:

| Channel opened | Starts with a stall, parent | Starts with a stall, fix |
|---|---|---|
| During launch | 0 of 5 | 3 of 5 |
| Later | 2 of 5 | 2 of 5 |
| During launch, uneven feed | 3 of 3 | 1 of 3 |

The read did not end beside a channel in any start on either build, and the emulator drew about 5
frames a second on both. So this says little about playback, and shows no gain. It does show that a
running read is stopped when a channel opens. Every start is in `before.txt` and `after.txt`.

The crashes while starting are a known fault of the parent's code: `docs/ready/startup-crash`.
