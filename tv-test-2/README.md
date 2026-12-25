# TV test 2 on a Chromecast HD, 2026-12-24

Plan: `docs/ready/tv-test-2.md` at f15749f7. Builds: run 51716624893, minified, from parent main 75b8ca52. Android 14.
Test app only, made-up servers over adb reverse.

| Part | Result |
|---|---|
| 1. Start-up time (bug 7) | Done, 20 starts. **No gain shown.** |
| 2. Remote focus (bug 8) | Done. **100 ms or more before, 5 to 21 ms after.** |
| 3. Very large library (bug 3) | **Not run.** The TV was switched off with its power button before it began. |

## 1. Start-up time
Ten cold starts per build, blocks of five taking turns. Every start: `startup.txt`. No crashes.

| | Parent main, middle (lowest to highest) | launch-main-thread |
|---|---|---|
| TotalTime | 3711 ms (3036 to 4546) | 3634 ms (2659 to 6146) |
| TotalTime, average | 3708 ms | 3964 ms |
| Channels ready | 4907 ms (4087 to 6070) | 4722 ms (3546 to 8244) |
| Skipped frames, all in one start | 157 (95 to 195) | 127 (84 to 325) |

- The middle values lean one way and the averages the other. The spread within a build is far larger than either gap.
- The first counted start after an install was the slowest of its block in three of four blocks, and second slowest in the other.
- No guide data and no DVR in this setup ("guide programs n/a, dvr n/a"). A start with a filled guide was not measured.

## 2. Remote focus
Time from the controls showing or hiding until the remote's focus has moved. Ten rounds per block, two blocks per build,
in `focus-ok-wait.txt`. Middle value, then lowest and highest:

| | focus-before | focus-after |
|---|---|---|
| Controls show | 101.5 ms (100 to 108) | 7 ms (5 to 21) |
| Controls hide | 101 ms (100 to 112) | 14 ms (7 to 16) |

**Changed from the plan.** The plan's OK, 2 s, Back, 2 s does not open and close the controls here: Back goes to the
guide with the mini player, also while the controls show, and the next OK opens the player again. So the controls were
timed once per block. That run is in `focus-ok-back.txt`: opening the player took 100 to 116 ms before and 23 to 38 ms
after (18 each); the controls 282 and 101 ms before, 22 and 20 ms after. The repeat was OK, then 7 s in which the
controls hide by themselves. Its order was after, before, after, before, to save an install.

- Before, the wait is the fixed 100 ms in the code, so it is about the same on any device.
- Both builds end with focus on Pause: `controls-before.png`, `controls-after.png`.
- Whether a key pressed inside the 100 ms gets lost was not tried.
- The black area in the pictures was there in TV test 1 too, in all builds. Cause unknown; no evidence of picture quality.

## 3. Very large library
Nothing measured. The test app was reset and parent main installed and compiled, then the TV was switched off and was not
woken. Still to do, about an hour. For exact times use the app's own line `library published kind=movies n=<count>`, as
`drive.py scan` does, instead of screenshots.

## Other differences from the plan
- The TV's log was not cleared; each step was read from its own start time.
- Afterwards the test app and both port forwards were removed. The installed AerioTV app was not touched.
