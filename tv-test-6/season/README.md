# season (issue 262): mark a whole season as watched

Real Chromecast HD, Android 14, 2026-12-29, 11:28 to 11:57 US Mountain. Build from run 52180945414, scripts of `aa783c30` with the
changes in `script-change.patch`. **It ran over Tailscale**: ping about 400 ms, no drop. No video in this item.
The changed build only: the parent has no such button to compare with.

| Step | On the TV |
|---|---|
| Hold OK on Season 1 of a show with 3 seasons | "Mark Season 1 as Watched", Cancel |
| Mark it | check marks on the season's episodes on screen, Play goes from S1 E1 to S2 E1 |
| Close and open the app | still marked, Play still says S2 E1 |
| Mark it as unwatched | asks "Clear all Season 1 progress?", with the remote on Cancel |
| Cancel | nothing changes |
| Mark as Unwatched | the check marks are gone, Play says S1 E1 |
| A show with one season, hold OK on an episode | "Mark as Watched", "Mark Season 1 as Watched", Cancel |
| Mark its season there | check marks on its episodes on screen, Play stays on S1 E1 |

- The same as on the emulator, where it was compared (Show 1).
- After the app is opened again the page shows season 1 while Play says S2 E1. That is issue 248, which this build does not fix.
- One run, no crash while starting. The owner's app was the same before and after, and the test app was removed.

## A first try that does not count
At 10:24 the build did not install in 3 tries of up to 400 s (`first-try-console.txt`), and the app was never opened. The TV had been turned
off or put on another input, and the Chromecast was asleep: asleep it answered pings in 550 to 800 ms on average, while another
machine in the same house took 79 ms. The owner then agreed to waking it. The scripts now wait up to 900 s for an install.
