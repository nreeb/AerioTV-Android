# stuck (issue 271): a channel whose picture cannot be decoded

Real Chromecast HD, Android 14, 2026-12-30, 09:47 to 10:27 US Mountain, on the TV's own network. Builds from run 52180945414, scripts of `73b20eb6`.
Made-up feed: good sound, every video frame damaged. Three rounds of 150 s on each build, and the same feed undamaged for 60 s.

| | Parent | With the change |
|---|---|---|
| Still on "Reconnecting..." after 150 s | 0 of 3 | 0 of 3 |
| Card with Retry | 0 of 3 | 0 of 3 |
| Channel opened | once, 3 of 3 | once, 3 of 3 |
| Undamaged feed | plays, opened once | plays, opened once |

- **The fault of issue 271 does not happen on this TV, so the change could not be tested here.** On the emulator the player waits for ever on
  such a feed. Here the time of playback goes on (`pos=` in the log) and pictures are drawn: green garbage in one end picture, plain dark
  grey in the others. Probably the TV's own video chip hands out damaged frames where the emulator's decoder gives up; that is read from the
  logs and pictures, not proven.
- **What a person sees is still a broken picture without a word**, on both builds. That is not what 271 describes and the change does not cover it.
- The change did no harm: the undamaged feed was left alone.
- "Reconnecting" was logged for about 1 s twice with the change, when the feed itself paused for 2 to 4 s, and went away by itself.
- The plain dark grey has the color of the black area in all video pictures from this TV, so those two or three pictures say little by themselves.
- Not looked at: whether the sound could be heard.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
