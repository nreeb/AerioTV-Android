# Start-up crash (parent pull request 217, open)

Logged 2026-12-25: [issue 245](https://github.com/jonzey231/AerioTV-Android/issues/245).

Phone emulator on the self-hosted runner, Android 14 (API 34), 2026-12-24. One M3U playlist of 40 made-up
channels. The app is force-stopped and opened again, waiting for the Live TV tab or a crash. Both builds go
over the same install, in turns of 20 (`cold-starts.txt`).

| Build | M3U playlist, 2026-12-24 | Made-up Dispatcharr, 2026-12-25 | Together |
|---|---|---|---|
| Parent main 75b8ca52 | 2 of 40 crashed (starts 4 and 21) | 1 of 20 (start 15) | **3 of 60** |
| The same with pull request 217 (`fix.patch`) | 0 of 40 | 0 of 20 | **0 of 60** |

The Dispatcharr starts went in turns of 10 (`cold-starts-dispatcharr.txt`).

- All three crashes (`crash-1.txt` to `crash-3.txt`), and one more seen before them
  (`crash-on-parent-main.txt`), are the fault 217 names: `bootstrap()` runs on inside the constructor and `trackPlaylistTask` meets a field that is not set yet.
- What this does not prove: at 3 in 60, a clean run of 60 can also happen by luck (about 1 in 20). The case for
  the fix is the cause: with 217 that code cannot run until the constructor has finished.
- Chromecast HD, 2026-12-25: 17 more cold starts, 10 on parent main and 7 with all fixes, no crash (`tv-test-4/starts.txt`
  on the `ledger-evidence` branch). The fault has not been seen on the TV. Not tried on a physical phone. The emulator is slow, about 30 s a start; the rate on a real device
  is not known. Nine earlier starts on an Android 16 emulator did not crash.
- "before" in the files is the parent's main, "after" is with 217.
- Seen in the other checks the same day, not part of the count: on the parent's main once more with the M3U playlist,
  and 3 times in 6 starts with a made-up Dispatcharr; and once on the slow movie group build, which does not have 217.
- The 3 in 6 made Dispatcharr look worse than M3U. The 20 starts here do not bear that out. Why it
  came so often in those six is not known.
- Seen 3 more times in the bursty feed checks: twice on the build with that fix, which does not have 217, once on parent main.
- Seen 2 more times, 2026-12-25, on the parent's code with the Recommended Settings page, which does not have 217.
- Seen 2 more times, 2026-12-25, on the parent's code with the season marking change, which does not have 217 either.
