# A channel without a usable picture stays on "Reconnecting..."

Bug 22. Branch `ready/stuck-reconnecting` on the fork, cut from parent main 75b8ca52, five commits with a test. The fork owner asked for it on
2026-12-25. The parent's full unit tests passed on the first commit (run 51860210209, second try, at a9c9b3b9): 1452 (github)
and 1449 (play), 0 failed, 20 skipped in each, and on the second (run 51952791313). The third passed them too (run 51964202887), and the fourth (run 51975795235). The text for the parent is `issue-draft.md`.

| TV emulator, Android 14, parent main 75b8ca52, 2026-12-25 | Result |
|---|---|
| Run 51823345153, one round of 100 s | "Reconnecting..." from about 6 s to the end |
| Run 51839615511, three rounds of 180 s | "Reconnecting..." from about 8 s to the end, 3 of 3 |
| Channel opened again by the app | never, in all 4 rounds |
| Message or Retry button | never, in all 4 rounds |

The log says "playback stalled: state=2 ... buffered ahead 4529 to 5465 ms, ingest quiet 0ms; showing Reconnecting" and nothing after that.

**The feed is made up:** good sound, and every video frame damaged on purpose. How often a real channel does this is not known, and an issue must say so.

**A real case that looks alike:** closed issue 157 on the parent (Shield, 0.5.13). After a stream switch to another codec the app stayed on
"Reconnecting" for over 13 minutes while the server kept sending. That one is closed; its way in was different. It asked for the same thing: open the
channel again when nothing moves while bytes keep arriving. An issue for this bug should link to it.

**Cause.** From the log of the first run: READY at 19:22:36.2, back to BUFFERING at 19:22:41.1. Media3 calls the video renderer ready for 5 s
without a frame, then waits for one forever. The app's black-picture check also needs 5 s, and only counts while the player is playing, so it is always
just too late. The cold-start checks need a channel that never played, and the reload needs an empty buffer; about 5 s is ahead.

**The fix** (`NoFirstFrameStallRule`): after 12 s of that, open the channel again once. If there is still no picture, show the usual "Channel
Unavailable" card, with its countdown of 5 s and Retry. It follows the setting for recovering frozen streams.

**Review, 2026-12-25.** A first version had a card without a countdown. The mini player and the Radio Mode sheet read "no countdown" as "Reconnecting...",
and Radio Mode chosen from that card would have stayed silent, so the usual card is used. Also changed then: a pause no longer counts as waiting, a
rebuilt player does not get a second reload, and the card no longer says that the device is at fault, which the app cannot know.

**First emulator check of the fix, 2026-12-26, run 51861349532, three rounds of 90 s** (`after-first-version.txt`):

| | Parent's build | First version of the fix |
|---|---|---|
| Still on "Reconnecting...", never tried again | 3 of 3 | 0 of 3 |
| Opened in 90 s | 1 time, 3 of 3 | 4, 4 and 5 times |
| Card with Retry within 90 s | 0 of 3 | 0 of 3 |
| The undamaged feed opened, 60 s | 1 time | 1 time |

So the app no longer gives up, but the card did not come as this file had said. After the reload the player mostly never got back to READY, the parent's own
no-progress check rebuilt it twice, and that check waits up to 50 s more before its card. In round 3 the rebuild also cleared the mark of the one reload,
which ran again. The second commit ends in the card at the next wait after a rebuild. The check now watches for 150 s.

**Second emulator check, 2026-12-26, run 51954853053, three rounds of 150 s** (`after-second-version.txt`): **still no card.** The parent's build
was stuck again 3 of 3 times, never opened again. With the second version the channel was opened 4, 4 and 3 times and "Reconnecting..." turned into
"Buffering..." for the rest of the time in two rounds; in the third the rebuilt player had no picture area, all black. The no-progress check ends its
pass before the new step, so that step never ran. The third commit puts the step first and ends in the card 12 s after the one reload, before any rebuild.

**Third emulator check, 2026-12-26, run 51964202901, three rounds of 150 s** (`after-third-version.txt`): **the card comes.**

| | Parent's build | Third version of the fix |
|---|---|---|
| Still on "Reconnecting...", never tried again | 3 of 3 | 0 of 3 |
| "Channel Unavailable" card with a countdown and Retry | 0 of 3 | 3 of 3, after 23, 37 and 22 s |
| Opened in 150 s | 1 time, 3 of 3 | 9, 8 and 9 times |
| The undamaged feed opened, 60 s | 1 time | 1 time |

The card tries again every 5 s, and each try takes about 13 s, so a repaired channel comes back by itself. Two things were not right yet:
- In round 1 the card came 1.1 s after the reload, because the wait from before the reload went on counting. The fourth commit starts it again.
- OK on Retry was pressed too late, after the card had tried again by itself, so it says nothing about the button. The check is quicker now.

**Last emulator check, 2026-12-26, run 51975795186, the fourth commit, three rounds of 150 s** (`after-card.png`): the card came 3 of 3 times,
after 36, 30 and 34 s, and in round 1 it came 12.3 s after the reload. OK on Retry opened the channel at once, 3 of 3, before the countdown did. The
undamaged feed was opened once in 60 s. Crashes: 0. Only the fixed build ran; the parent's build had been stuck 13 of 13 times by then.

**Review for EnhancedMain, 2026-12-26, the fifth commit (48cbed4b).** Found by reading, not seen happen: a server that needs over 12 s to send
anything after the reload would have had its channel stopped as the first media arrived, so the wait now starts when there is enough media to show a
picture. The rule also stays out of Live Rewind and catch-up now. The parent's full tests passed on it (run 52006979470).
Emulator check, run 52006979544, three rounds of 150 s (`after.txt`): the card 3 of 3, after 37, 36 and 36 s; OK on Retry opened the channel at once, 3 of 3;
the undamaged feed was opened once in 60 s. Crashes: 0.

**The card tries again for good, every 5 s, like the app's other cards.** That is on purpose, so a repaired channel comes back by itself. On a device that can
never decode the channel it means a new try about every 17 s until the viewer leaves. The fork's own card for a black picture (bug 9) does not try again.

**Not covered:** Live Rewind, catch-up, HLS channels, Multiview tiles.

**Not tried:** a real TV, a phone, a real channel. Roku: not checked.

**Apple TV, 2026-12-28, run 52381084383:** it happens there in another form. Parent main 0b82d855, simulator, 2 rounds of 150 s: black all the time, no
message, no Retry, the channel opened once. The app counts a video with a size and a moving clock as playing; a damaged track has both. The fix is the second
commit on `ready/no-picture-card` of the Apple fork (57005cb3): after 8 s of play with no picture on the screen layer, two new tries, then the card.

**Before and after on Apple TV, 2026-12-29 (UTC), run 52419660913, three rounds** (`apple-tv.txt`, text to post: `comment-271-apple.md`):

| | Parent's main | With the fix |
|---|---|---|
| Damaged picture: "Unable to Play" with Retry | 0 of 3 in 120 s | 3 of 3, after 55, 55 and 57 s |
| Damaged picture: opened | 1 time | 3 times, the old one closed first (log) |
| Whole channel, 60 s | not run | no message, opened once, 3 of 3 |
| Cut after 20 s, the next connection is good | not run | plays on, no message, 3 of 3 |

Not tried: Retry, Multiview, an iPhone, a real Apple TV or channel, and whether the sound could be heard. EnhancedMain had the first commit only and gets
the rest with the next Apple pull request. A third commit (16ead953), after that check, leaves a channel sent with AirPlay alone: found by reading, not tried
and not built on the ready branch by itself.
