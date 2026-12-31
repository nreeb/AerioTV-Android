# save (issue 283): how many stored channels a refresh writes again

Real Chromecast HD, Android 14, 2026-12-31, 14:18 to 14:50 US Mountain. Debuggable builds from run 52963617431 (parent main da8ce45f, and the same with only the fix),
scripts of `ledger/tv-test-7`. A made-up Dispatcharr with 7,800 channels; Refresh Playlist four times. A row written from scratch gets a new number, so the numbers in the
app's `channel_snapshot` table tell.

| Refresh | Parent | With the fix |
|---|---|---|
| First, nothing changed | 7,800 | 0 |
| Again, nothing changed | 7,800 | 0 |
| One channel added in the middle | 7,801 | 1 |
| That channel gone again | 7,800 | 0 |

- **The fault of issue 283 happens on a real TV at 4 of 4 refreshes and is gone with the fix.** The same as on the emulator.
- Not measured: the time saved. This build can be read but Android does not run it at full speed.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
