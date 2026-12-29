# banner (issue 266): "1440 h left" on channels without a guide

Real Chromecast HD, Android 14, 2026-12-29, 09:26 to 09:59 US Mountain. Builds from run 52180945414, scripts of `aa783c30` with
the port change in `../order/script-change.patch`. **It ran over Tailscale**: ping about 200 ms, no drop. No video in this item.

Channel Preview is on. Channels with an odd number have a guide, those with an even number have none. Down the guide 3 times, 8 steps
each. No program in the guide is longer than 1 hour.

| Banner | Parent | With the fix |
|---|---|---|
| On a channel without a guide | "8:30 - 8:45" and "1440 h 3 min left" to "1440 h 7 min left", 9 of 9 | the channel's name and no times, 9 of 9 |
| On a channel with a guide | the program with its times, 15 of 15 | the same, 15 of 15 |
| Crashes while starting | 0 | 0 |

- Steps 1 and 2 are both Channel 1, in every round and on both builds: the first Down only goes from the tabs into the guide. It is not
  a lost press.
- With the fix, a program in its last minute shows its times without "min left" (round 1, step 8).
- One run per build. The owner's app was the same before and after, and the test app was removed.
