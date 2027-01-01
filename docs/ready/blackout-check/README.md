# Blackout check (feature request)

Built for the parent, not asked for yet: the fork owner chose "build it, ask later" on 2026-12-25. The parent answered
A208 and P143 "ask first", with two objections: a text recognition library, and a stream address the app does not use.

**What it does.** The player menu gets "Blackout detected" on Dispatcharr channels with two or more streams. One press
plays the other streams in turn, compares each picture with the notice on screen, and stops at the first that differs.
If all show the notice, it goes back and says so. It works without administrator rights and does not switch other viewers.

**By itself.** With Auto-Detect Blackouts on (Player settings, off by default) the player looks at the picture every ten
seconds. A picture that stays the same for about 20 seconds, or about a minute if its background drifts, starts the same
check. It then switches only to a stream whose picture moves, else it returns to the one before. The fork owner asked for
this on 2026-12-25.

**Branch.** `ready/blackout-check`, one commit on parent main 75b8ca52, about 1,800 lines with 55 tests. The fork owner agreed on 2026-12-25 that it
is pushed to the fork once its tests and emulator runs pass.

**Left out, compared with the fork's first version (PRs 32 and 50).** EnhancedMain has this version since fork PR 125, at the
fork owner's wish:

| | Why |
|---|---|
| Text recognition library | The parent objected. Without it a notice looks like any other still picture, so the automatic check waits longer and takes only a moving stream |
| The test with real broadcaster pictures | Not ours to hand over |

**What stays open.** It still needs `/proxy/ts/stream/<stream hash>`, the second objection. There is no other way without
administrator rights: `change_stream` and `next_stream` are administrator only (read in Dispatcharr 0.35.1).

**Limits, by reading**

- A second notice that looks different counts as a program. Pressing again goes on from there.
- The automatic check also starts on a still picture that is no notice, such as a card before a program. If nothing
  moves on the other streams, it comes back, and looks again after ten minutes.
- Each stream tried is a new connection to the provider. With only one allowed, a stream can be refused and is skipped.
- The stream list is read each time a Dispatcharr channel starts: two small requests more per channel change.

**Corrected on the way.** The first version assumed a channel plays its first stream. If the server had already moved to
another one, the first was ruled out without being tried. Now it is tried last.

**Emulator** (run 51839615511, 2026-12-25, Android 14, an account that is not an admin, made-up channels and notices, one run on each device):

| Step | Phone | TV |
|---|---|---|
| Button, two notices and then a program | found the program 3 of 3, 27 to 28 s | 3 of 3, 26 to 41 s |
| Button, a notice on both streams | "All streams are blacked out for this channel.", back on the channel | the same |
| Button, two different notices, then a program | the first press stops on the other notice, as in Limits; the second finds the program | first press the same; second not reached |
| A channel with one stream | no button | not reached |
| By itself, two notices and then a program | found the program 3 of 3, about 65 s after the watch began | not reached |
| By itself, a notice on both streams | "No other feed is playing either.", back on the channel | not reached |
| By itself, a program on both streams: must be left alone | not reached | not reached |

GitHub shows both as failed: each stopped in the test script. On the phone channel 8 was below the edge of the screen. On the TV the script
taps the screen, after which Android drops the next key; the log shows the same before the check was used, so it is not the feature. The
whole check ran again with both corrected, below. No real broadcaster's notice and no real server was tried.

**The whole check again** (run 51861349532, 2026-12-26, the same set-up, one run on each device, every step reached, both passed):

| Step | Phone | TV |
|---|---|---|
| Button, two notices and then a program | 3 of 3 | 1 of 1; two presses do not count |
| Button, a notice on both streams | "All streams are blacked out for this channel.", back on the channel | does not count; worked in the run above |
| Button, two different notices, then a program | the second press finds the program | the same |
| A channel with one stream | no button | no button |
| By itself, two notices and then a program | 3 of 3, about 65 s after the watch began | 3 of 3, about 60 s |
| By itself, a notice on both streams | "No other feed is playing either.", back on the channel | the same |
| By itself, a program on both streams, 2 minutes | left alone, no stream opened | the same |

The three TV presses that do not count: the emulator's "Set up Google TV" window covered the app during the check, no stream was tried and the
log has no line. The app crashed 3 times while starting on the phone, which is issue 245 and is in the parent's build too. Some steps have no final
message in the script's words; the log line and the picture show the switch. Pictures: `tv-*.png`. Words: `phone.txt`, `tv.txt`.

**Earlier tries without a result. First** (run 51784726238, 2026-12-25). The phone check stopped on the parent's build, before the feature was used: the test could not
open the player's menu. `uiautomator dump` waits until nothing on screen moves, and by then the controls are hidden again. So nothing is
known about the feature from it. The test now reads the screen at once (`.github/ledger/reader`), and runs again on phone and TV.

**Second try, phone** (run 51823345153, the same day). GitHub shows it as passed, but it is no result: the screenshots show that the menu did not open, so
the missing button says nothing. The controls had hidden before the tap. The test now shows them and presses the button in one command, checks
that the menu is open, and fails if the button is missing.
The TV check of that run stopped at the same step, so it is no result either.

**Apple TV, 2026-12-31: works.** `ready/blackout-check` on the Apple fork (`654daaa2`, cut from the Apple parent's main `0b82d855`), Apple TV simulator,
tvOS 26.5 ([run 52997446017](https://github.com/nreeb/AerioTV/actions/runs/52997446017),
[logs and pictures](https://github.com/nreeb/AerioTV/tree/ci-screenshots/evidence-blackout_tv/52997446017)): 12 of 12, six cases twice. The table is in
`comment-268-apple.md`. The longest time with two streams open was 0.4 s, and nothing asked the server to switch the channel for everybody.
In an earlier run (52978637740) the six tries by itself passed too; its six tries with the button do not count, the test pressed Right with the controls hidden.
P143 has the same two objections as A208. Not tried: a real notice, a real Apple TV, an iPhone.

## When the picked feed stops (bug 46, corrected 2027-01-01)

A picked feed is played by its own address, so the server has no other stream to move it to. The first version had no answer when such a
feed stopped. Now, on both apps: after 20 s without a picture (on Android at once when the feed failed) the check looks at the channel's other
feeds, and after a minute without any picture the normal channel comes back with "This feed stopped. Back to the channel." A feed that will not
start is passed over but not remembered as blacked out.

**Apple TV simulator**, tvOS 26.5, 2027-01-01, old version against new, two rounds each
([run 53159288468](https://github.com/nreeb/AerioTV/actions/runs/53159288468),
[logs and pictures](https://github.com/nreeb/AerioTV/tree/ci-screenshots/evidence-feedstop_tv/53159288468)):

| The picked feed | Old | New |
|---|---|---|
| Away for 30 s | opened again 2 of 2 | opened again 2 of 2 |
| Gone for good | "Reconnecting" to the end, 2 of 2 | back to the channel, with the message, 2 of 2 |
| Open but silent | the same feed again and again, 2 of 2 | another feed plays, 2 of 2 |

Two streams were open at once for 0.4 s at most, in either version.

**Android TV emulator**, Android 14, 2027-01-01, old version against new, three runs together
([53148302450](https://github.com/nreeb/AerioTV-Android/actions/runs/53148302450),
[53157636693](https://github.com/nreeb/AerioTV-Android/actions/runs/53157636693),
[53165067955](https://github.com/nreeb/AerioTV-Android/actions/runs/53165067955)):

| The picked feed | Old | New |
|---|---|---|
| Away for 30 s | back at the blackout notice after 8 to 10 s, 4 of 6 | the feed plays again, 5 of 5 |
| Gone for good | back at the blackout notice after 9 s, 2 of 2 | looks at the other feed, then back to the channel with the message after 91 to 96 s, 3 of 3 |
| Open but silent | "Buffering..." to the end, 3 of 3 | another feed plays, 2 of 2 |

While the feed is away the new version can show "No other feed is playing either." and "Channel Unavailable" for a few seconds.
The emulator's own setup window came over the app in some rounds. Those are not counted and were done again. The last two runs are
marked failed: the second because the test missed a short message, the third because that window kept the player menu from opening in
the last round of the new version. The new version crashed twice while starting in the third run. That is the parent's own crash
(issue 245), which this branch does not touch.

Limit, by reading, Android: in the mini player a dead picked feed is only tried again; the way back runs when the player is opened.
