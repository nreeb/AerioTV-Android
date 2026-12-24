# Start-up crash (parent pull request 217, open)

Phone emulator on the self-hosted runner, Android 14 (API 34), 2026-12-24. One M3U playlist of 40 made-up
channels. The app is force-stopped and opened again, waiting for the Live TV tab or a crash. Both builds go
over the same install, in turns of 20 (`cold-starts.txt`).

| Build | Cold starts | Crashed |
|---|---|---|
| Parent main 75b8ca52 | 40 | 2 (starts 4 and 21) |
| The same with pull request 217 (`fix.patch`) | 40 | 0 |

- Both crashes, and one more seen earlier the same day (`crash-on-parent-main.txt`), are the fault 217 names:
  `bootstrap()` runs on inside the constructor and `trackPlaylistTask` meets a field that is not set yet.
- What this does not prove: at 2 in 40, a clean run of 40 can also happen by luck (about 1 in 8). The case for
  the fix is the cause: with 217 that code cannot run until the constructor has finished.
- Not tried on a TV or a physical phone. The emulator is slow, about 30 s a start; the rate on a real device
  is not known. Nine earlier starts on an Android 16 emulator did not crash.
- "before" in the files is the parent's main, "after" is with 217.
- Seen in the other checks the same day, not part of the count: on the parent's main once more with the M3U playlist,
  and 3 times in 6 starts with a made-up Dispatcharr; and once on the slow movie group build, which does not have 217.
