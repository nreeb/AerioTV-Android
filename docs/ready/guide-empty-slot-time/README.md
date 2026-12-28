# The Channel Preview banner counts down an empty guide slot

**Bug 13.** Branch `ready/guide-empty-slot-time`, cut from the parent's main 75b8ca52, three commits with their tests. Logged: [issue 266](https://github.com/jonzey231/AerioTV-Android/issues/266).

**What was seen.** In the owner's own app (a fork build) on a Chromecast HD, once, 2026-12-25, just after opening: "1440 h 13 min left" on a slot
shown as 10:30 to 10:45. The real program came about a minute later. Not reproduced since, and no picture.

**Cause, from the parent's code.** A channel without guide data gets one empty slot that covers the whole guide window
(`GuideIndex.nameCells`), up to 60 days ahead when Guide Days is All. `GuidePreviewBanner` prints the start and end of any slot and counts
down to the end. 1440 hours is 60 days. `EPGProgramme.isPlaceholder` says that such a slot's times mean nothing and are hidden, and the
guide does that; the banner does not look at it. By this, a channel that never has a guide should show it all the time.

**The change.** The banner shows no times for an empty slot. The rest stays.

**Emulator.** `drive.py banner`: every other channel has no guide, Channel Preview layout, 24 steps on each build.

| TV emulator, Android 14, 2026-12-25, run 51823345153 | Parent's build | With the fix |
|---|---|---|
| Steps where the banner counts down more than 3 hours | 24 of 24 ("1440 h 2 min left" beside "7:30 - 7:45") | 0 of 24, no times shown |

No channel had a guide in that run, by a gap in the test. The repeat has a guide on every other channel:

| TV emulator, 2026-12-25, run 51839615511, 24 steps on each build | Parent's build | With the fix |
|---|---|---|
| Steps on a channel without a guide that count down 1440 hours | 9 of 9 | 0 of 9, no times shown |
| Steps on a channel with a guide that show its times | 15 of 15 | 15 of 15 |

Pictures `before-banner.png`, `after-banner.png`. All words `before-banner.txt`, `after-banner.txt`. The issue text is ready: `issue-draft.md`.

**Found in review, 2026-12-26, by reading the parent's code.** The channel list, Favorites, the cast card, Radio Mode and a half-folded phone take the
same slot for a program, so Record from Now there can run for days too. A third commit on the branch covers them: no times, and Record takes one hour.
The list keeps the slot's text, because a channel named after an event shows "Starts Sat 7:00 PM" there. `listrow` in `drive.py` checks the list on a
phone emulator. **Seen and fixed there, 2026-12-26, run 51964202901**, once on each build (`before-listrow.txt`, `after-listrow.txt`): the row of a
channel without a guide said "23h 59m" and Record ran from 3:50 PM to 3:50 PM; with the fix no time is left and Record takes one hour. The cast card, Radio Mode and the half-folded phone are only read.

**Other apps.** Apple TV should not have it: an empty row there is not a program, and the banner is only given real ones (read, not run). Roku: not checked.

**The same slot in the player.** Seen on a TV emulator on 2026-12-25 (run 51823345153, parent main with only the blackout change): on a channel without
a guide the info card said "6:19 PM to 12:00 AM, 53h 40m". Record takes its end from the same slot, so a recording would run for days: read
then, seen since, below. A second commit on the branch treats the slot as no program in the player: the card shows the channel, and Record offers its usual hour.


| `infobar`, TV emulator, Android 14, 2026-12-25, run 51839615511, once on each build, nothing was recorded | Parent's build | With the fix |
|---|---|---|
| Info card on a channel without a guide | "11:23 PM to 12:00 AM, 48h 36m" | the channel only, no times |
| Record from Now on it | "Records 11:25 PM to 12:00 AM, 24 h 34 min" | "Records 11:29 PM to 12:29 AM, 59 min" |

Pictures: `before-record.png`, `after-record.png`. All words: `before-player.txt`, `after-player.txt`.
