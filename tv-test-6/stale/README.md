# stale (issue 265): a closed channel that starts again

Real Chromecast HD, Android 14, 2026-12-30, 11:42 to 12:12 US Mountain, on the TV's own network. Builds from run 52180945414, scripts of `73b20eb6`.
A made-up Dispatcharr server puts the channel off for 45 s. While the app counts down, Back makes the player small and a held Right closes it.

| | Parent | With the fix |
|---|---|---|
| The closed channel was asked for again when the wait was over | 3 of 3 | 0 of 3 |
| Its stream was still open at the end, about 50 s later, with only the guide on screen | 3 of 3 | 0 of 3 |

- **The fault of issue 265 happens on a real TV, and is gone with the fix.** The same as on the emulator.
- The parent's log shows it: "TV mini close via hold-right", and about 35 s later "pause over; retrying once" and "first video frame rendered".
- The made-up channel has no sound, so whether a real one would be heard was not checked.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
