# jump (issue 257): a refreshed playlist takes the player back to an earlier channel

Real Chromecast HD, Android 14, 2026-12-30, 13:41 to 14:14 US Mountain, on the TV's own network. Builds from run 52180945414, scripts of `73b20eb6`
with `../script-change-2026-12-30.patch`. Refresh Playlist with a made-up list that takes 60 s, then channel 3, then channel 2 before the list is there.

| | Parent | With the fix |
|---|---|---|
| When the list came, the player went back to channel 3 by itself | 3 of 3 | 0 of 3 |
| How soon after the list | 0.3 to 0.4 s | |

- **The fault of issue 257 happens on a real TV, and is gone with the fix.**
- The names of the channels change in every new list, on purpose: the app only looks for its channel again when the list has changed.
- The pictures of the player show little, see the note on screenshots in `../README.md`. The numbers are from the test server and the app's log.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
