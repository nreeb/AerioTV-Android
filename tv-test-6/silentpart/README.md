# silentpart (issue 256): a movie whose server goes silent on one part

Real Chromecast HD, Android 14, 2026-12-30, 15:01 to 15:51 US Mountain, on the TV's own network. Builds from run 52180945414, scripts of `73b20eb6`
with `../script-change-2026-12-30.patch`. A made-up server accepts requests for second 60 to 75 of a movie and never answers them. Three rounds of 230 s.

| | Parent | With the fix |
|---|---|---|
| The movie went on past the silent part | 0 of 3 | 3 of 3 |
| Picture stood still for | until the end of the round | 15.8, 16.1, 15.4 s |
| "Playback Problem" on screen | 3 of 3, seen at 170 s and not yet at 120 s; its retries stop at the same place | never |
| It goes on from | | 1:30 |

- **The fault of issue 256 happens on a real TV, and is gone with the fix.** As on the emulator (16 s there).
- The jumps are 10 s and then 20 s, so 30 s of the movie are left out, although only 15 s are missing.
- A first try at 14:14 is not counted: the TV's home screen came in front after one round. That round was the same as these. The script now makes
  sure that the test app is in front, and opened it once more four times in this run.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
