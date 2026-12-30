# blackout (issue 268): "Blackout detected" and Auto-Detect Blackouts

Real Chromecast HD, Android 14, 2026-12-29, 13:34 to 14:11 US Mountain. Build from run 52180945414, scripts of `aa783c30` with the
changes in `../season/script-change.patch`. **It ran over Tailscale**: ping 340 to 800 ms while it ran, no drop.
The changed build only: the parent has no such button to compare with. Made-up channels; the account is not an admin.

| Channel | Result |
|---|---|
| Button, a notice on this stream and the next (5) | skips Feed 2 and plays Feed 3, 3 of 3 |
| Button, a notice on every stream (6) | both others tried, "All streams are blacked out for this channel.", back on the channel |
| Button, a second notice that looks different (7) | first press plays Feed 2, which is another notice; second press goes on to Feed 3 |
| Button, one stream only (3) | not in the menu |
| By itself, a notice on this stream and the next (5) | skips Feed 2 and plays Feed 3, 3 of 3 |
| By itself, a notice on every stream (6) | "No other feed is playing either.", back on the channel |
| By itself, the program on both streams (8) | left alone for the 2 minutes it was watched |

- The messages and the streams opened are the same as on the emulator in `docs/ready/blackout-check`.
- In rounds 1 and 2 of "by itself" the script did not catch "Playing Feed 3" in time. The app's log and the end pictures show Feed 3 playing.
- **Not a speed test.** The seconds in the log include the slow link, and the video came over it too ("Buffering..." in some pictures).
- Every picture with video has a black area, mostly at the upper left, on notices and program alike. It was in the player pictures of
  `../hints` too, on both builds. **The owner looked at the TV on 2026-12-30: the test video looks normal there, so the black area is only in the screenshots.**
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
