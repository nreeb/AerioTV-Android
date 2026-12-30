# hints (issue 269): how to record

Real Chromecast HD, Android 14, 2026-12-29, 10:00 to 10:24 US Mountain. Builds from run 52180945414, scripts of `aa783c30` with
the port change in `../order/script-change.patch`. **It ran over Tailscale**: ping about 200 ms, no drop.
A made-up Dispatcharr account that may record.

| | Parent | With the change |
|---|---|---|
| Line under the tabs on the guide | "Hold Left Groups, Back Top channel" | "Hold OK Record, Hold Left Groups, Back Top channel" |
| Empty DVR tab | "Record a program from the guide or Live TV." | "To record, hold OK on a channel or guide program and choose Record, or use the Record button in the player." |
| DVR tab with one recording | no hint | no hint, the same page |
| Player controls | **no result** | **no result** |
| Crashes while starting | 0 | 0 |

**The player part has no result.** On both builds the picture and the words were taken with no controls on screen, so whether they
show a Record button was not seen. The same step missed on the emulator too (`docs/ready/recording-hints`), so it is probably the
step in the script and not only this link: being at home alone may not settle it. The change's Record button is for the phone player;
on a TV it changes the words, not the player.

Both player pictures have black blocks in the top left, over the made-up video. The same was seen in TV test 4 and in `../late`. It is on
the parent and on the changed build alike; the cause is still not known. The owner looked at the TV on 2026-12-30: the test video looks normal there, so this is only in the screenshots.

One run per build. The owner's app was the same before and after, and the test app was removed.
