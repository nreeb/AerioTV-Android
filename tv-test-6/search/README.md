# search (issue 260): Search Settings

Real Chromecast HD, Android 14, 2026-12-29, 11:58 to 12:31 US Mountain. Build from run 52180945414, scripts of `aa783c30` with the
changes in `../season/script-change.patch`. **It ran over Tailscale**: ping about 400 ms before the round, no drop. No video in this item.
The changed build only: the parent has no search to compare with.

| Searched | Found | Opens | The remote is then on |
|---|---|---|---|
| buffer | Buffer Size, End Late, Start Early | Player | the page's first setting |
| dolby | Surround Sound Passthrough | Player | the page's first setting |
| dark mode | Mode | Appearance | the page's first setting |
| padding | Padding Between Tiles, End Late, Start Early | Player | the page's first setting |
| frame | Match Frame Rate | Player | the page's first setting |
| zzz | "No settings match" | | |

- All six as expected, once each, and the same as on the emulator. The fault seen there earlier, the remote falling to the Settings tab,
  did not happen in 5 of 5.
- A result opens its page at the top, not at the setting itself: Buffer Size is still a scroll away. That is how the change is made.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
