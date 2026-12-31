# gone (issue 280): a group without channels for a while, in Manual order

Real Chromecast HD, Android 14, 2026-12-31, 08:38 to 09:42 US Mountain. Builds from run 52963617431, scripts of `ledger/tv-test-7`. A made-up playlist with five groups.
A group's channels leave the playlist, another group is moved up one place, then the channels come back. Three rounds on each build, each with another group.

| Group that was away | Parent | With the fix |
|---|---|---|
| Hockey, AHL | at the bottom | behind News, as before |
| News | at the bottom | behind Films, as before |
| Hockey, NHL | at the bottom | at the top, as before |

- **The fault of issue 280 happens on a real TV, 3 of 3, and is gone with the fix, 0 of 3.** The same as on the emulator.
- On the parent the group is even below All Channels, see `before-gone-1-2-back.png`.
- A moved group was found switched off right after it was put down in 3 of 4 moves with the fix and 0 of 4 on the parent; the script switched it on again. That is issue 270,
  which neither build fixes, and not the work of this fix: it only acts when the window is closed, and the group was off before that. On the emulator it was 2 and 2.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
