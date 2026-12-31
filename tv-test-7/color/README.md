# color (issue 278): the brightness slider of the custom color

Real Chromecast HD, Android 14, 2026-12-31, 07:45 to 08:37 US Mountain. Builds from run 52963617431, scripts of `ledger/tv-test-7`. Remote keys only, three rounds on each build.

| | Parent | With the fix |
|---|---|---|
| Up from the slider, 5 presses | stays on it, 3 of 3; the color gets lighter | in the color grid after 1 press, 3 of 3 |
| Down from the slider, 5 presses | stays on it, 3 of 3; the color gets darker | in the hex field after 1 press, 3 of 3 |
| Done with the remote | 0 of 3, only Back closes the window | 3 of 3, after Back closed the TV's keyboard |

- **The fault of issue 278 happens on a real TV, and is gone with the fix.** The same as on the emulator.
- The hex field opens the TV's own keyboard on the way to Done, on this TV too. Back closes it.
- Not part of the fix: from the first color, Down takes the color out in 16 presses before it reaches the slider.
- A first try at 07:34 stopped before its first step: somebody was using the TV. Nothing of it was kept.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
