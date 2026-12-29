# Upstream ledger

What has been offered to the parent projects, what they said, and what goes next. This file is for
the fork only: never put it in a branch offered to a parent.

Parents: Android `jonzey231/AerioTV-Android`, Apple `jonzey231/AerioTV`, Roku
`EndofLineTech/AerioTV-Roku`. "A", "P" and "R" before a number mean a pull request on the Android,
Apple or Roku parent.

Last full check: 2026-12-23 (afternoon, US Eastern). Every open pull request's description was gone through that day: test results from its own code, what was not checked, and links to closed pull requests corrected.

## The rules

The jonzey231 maintainer set these on 2026-12-23, in a comment on P134 and in `CONTRIBUTING.md` on both
repositories, which wins if the two differ:

- Discuss first, in a GitHub issue or on Discord, and wait for a go-ahead before opening any pull request,
  bug fixes included. One that was not discussed may be closed without review.
- Bug reports and feature requests are welcome as issues at any time.
- One change per pull request, and a bug fix must be for one specific, reproducible bug.
- The pull request answers his template: where it was discussed, what it changes and why, how it was
  tested and on which devices.
- A change to one app comes with a plan for the other.
- No agent guidance files, no `CLAUDE.md`, no CI workflows from outside the project.
- Media server sign-ins must not travel through sync.
- Every change is kept level on both apps and tested on a real device.

The Roku parent has issue forms but no `CONTRIBUTING.md` (2026-12-23). Give it the same care.

Ours, on top of that:

- No work starts, and nothing is sent, without a row here first. Set by the fork owner 2026-12-23.
- Nothing is opened on a parent (issue or pull request) unless the owner of this fork names the item.
- Evidence: every device check leaves screenshots (and the log line that proves it) on the fork's `ledger-evidence` branch, one folder per item, with a line in that branch's README saying device, date and branch. Link the folder from the item's row here. Use those links in the issue or pull request; never commit images to a branch offered to a parent.
- One open ask per parent at a time. The next one waits for an answer, or two weeks of silence. (2026-12-23: two feature requests are open on the Android parent, issues 237 and 238, by the fork owner's choice. No further feature request until one is answered. Six bug reports are also open, issues 239 to 244. No more until the maintainer answers. The 503 and frozen-picture rules were not logged: neither fault has been seen on a device.) (2026-12-25: the fork owner logged every backlog bug, issues 245 to 255, without waiting. Bugs 7 and 9 are left out: no fault was shown. The texts say a real TV is being tested as well and what happens with the Apple app, so those checks and fixes are owed: TV test 4, and Apple fixes for bugs 3, 4, 5, 8 and 10 and the iPhone part of 11 (written, not built).)
- Nothing is sent that has not been built and run on a device, on each app it touches.
- EnhancedMain carries the same fix as the `ready/` branch, in the same files and with the same tests, so that
  using it every day also tests what is offered. Set by the fork owner 2026-12-26. When a ready branch changes,
  EnhancedMain gets the change too. Only what EnhancedMain has on top may differ (see "Where the two differ").
  Every verified fix goes into EnhancedMain, on every fork, without asking again each time (fork owner, 2026-12-28).
- Whoever moves an item updates its row here in the same change.

## States

`open` waiting on the parent · `ask first` the parent wants a feature request · `declined` the
parent said no · `held` waiting on the fork owner · `fork only` not meant for a parent ·
`merged` · `not sent`.

## Backlog: what on EnhancedMain still needs an issue

Made 2026-12-23 from every change merged into EnhancedMain on the three forks. **Needs** says what has
to be opened before a pull request can be: a bug report, a feature request, or nothing because it is
already with the parent. Roku's parent has not asked for issues first; its open pull requests stand.

Nothing here is logged without the fork owner naming it, and the pause in the rules above still holds.

**How the list is worked (fork owner, 2026-12-23):** one item at a time, all of it kept on the fork. Each
gets a ready pack: the fault made to happen on the parent's own code, a fix on a local `ready/` branch,
the same steps on the fix, numbers and screenshots from both, and a draft of the issue. The issue is
logged later, when the fork owner says so, and offers the fix instead of sending it.

### Bug reports still to log

In suggested order. "Read" means found by reading the parent's code, not yet made to happen there.
Reproduce on the CI emulators (`phone_api34`, `tv_api34`); the fork owner's TV is only for what they cannot show, in a
separate test app.

| # | Bug | Apps | On the fork | Before logging |
|---|---|---|---|---|
| 1 | Background refresh never runs while the app is in memory, even if nothing was played. The player is loaded with the first screen, and the refresh takes "loaded" for "playing" | Android. Apple and Roku: no background refresh, so no counterpart (read, 2026-12-24) | `0b72b422`, never offered | **Logged 2026-12-25: [issue 250](https://github.com/jonzey231/AerioTV-Android/issues/250).** **Ready pack, 2026-12-24.** Parent code on an emulator: 0 of 4 refreshes ran, with the fix 4 of 4, still put off while playing. Branch `ready/background-refresh-after-player`; evidence and issue draft in `docs/ready/background-refresh`. **Chromecast HD, 2026-12-27** (TV test 4 part F, interval 1 hour): parent main put it off 2 of 2 times with nothing played; with all fixes it ran, 1 of 1, once the TV was woken. Android holds it while the TV is in deep sleep, on both. A whole night: not tried. Comment to post: `comment-250.md` |
| 2 | A movie group the server does not answer holds up the whole library: three tries of 60 s each, with other groups waiting behind it, and again on the next two launches | Android. Apple already sets a failed group aside; Roku loads a page at a time (read, 2026-12-24) | `b14e764f`, never offered. The part that holds the refresh while playing is left out | **Logged 2026-12-25: [issue 251](https://github.com/jonzey231/AerioTV-Android/issues/251).** **Ready pack, 2026-12-24.** Parent code on an emulator, 2 of 12 groups silent: first movie after 364 s, with the fix 125 s; next launch refreshed for 404 s, with the fix not at all. Branch `ready/slow-movie-group`; evidence and issue draft in `docs/ready/slow-movie-group`. EnhancedMain needs two small parts of it. Not tried on a real server. **Chromecast HD, 2026-12-25 (TV test 4):** first movies after 391 s, with the fix 143 s; the next launch refreshed for 369 s more, with the fix not at all. One run per build. Comment posted 2026-12-26 |
| 3 | Picking a group while the full movie list is being read waits for the old read to end, and shows the previous group's movies until then. Leaving a holiday collection is not part of it: that page is ours, see Recommended for You and collections below | Android, Apple | **Ready pack, 2026-12-24:** `docs/ready/library-scan` (branch `ready/library-scan-stop` on the fork). The `buildLibrary` half of `f96d9c4c` helps only partly, the new fix stops the database read itself, and is in EnhancedMain since 2026-12-25. Apple `fd5a138b`, on code the parent has (one queue for all reads), never offered; branch `ready/library-scan-stop` on the Apple fork, whose second commit stops the read inside SQLite. Apple: built and measured on an iPhone simulator, 2026-12-26 | **Logged 2026-12-25: [issue 253](https://github.com/jonzey231/AerioTV-Android/issues/253).** Seen on parent code on a phone emulator, 133,200 movies: 6.2 s against 2.2 s for the group alone; EnhancedMain's check 3.7 s; new fix 2.5 s (middle of 10 each). **Chromecast HD, 2026-12-25: 14.4 s, with the fix 2.4 s** (alone 3.0 s; middle of 5). Comment posted 2026-12-26. iPhone, 2026-12-26: a group picked just after All took 1.66 s, 0.96 s with the fix (345,600 movies, by title, middle of 10); comment posted the same day. Tied to A239, so it may fit better as a note there |
| 4 | Guide filler is stored for channels with no guide: 862 MB on one TV | Android, Apple | Fork PR 17, inside A226 (closed); Apple inside P163 (closed) | **Logged 2026-12-25: [issue 252](https://github.com/jonzey231/AerioTV-Android/issues/252).** Reproduced alone on parent code, phone emulator, 2026-12-25, one run: 264,000 filler programs stored for 2,000 channels without a guide, about 100 MB; none with the fix, which also removed the old ones. Ready pack without the limits and estimates: `docs/ready/guide-filler`. Pictures of both guides, TV emulator, are in the pack. Branch `ready/guide-filler` on the fork. **Chromecast HD, 2026-12-25 (TV test 4):** four-hour blocks named after the channel, with the fix an empty row with its name. Screen only. Comment posted 2026-12-26. **Apple, 2026-12-26: confirmed on Apple parent code and fixed**, iPhone and Apple TV simulators (Apple run 51957143935): 5,250 and 20,250 made-up programs stored, 0 with the fix. Apple comment posted by the fork owner 2026-12-26 |
| 5 | TV show page: Up from an episode lands on the last season on screen, or skips the seasons, instead of going to the season being shown. Down from Trailer and TMDB goes to other seasons too | Android, Apple, Roku | Android `0d0893d6` (fork PR 58), as a smaller fix for the parent in `docs/ready/show-page-rows`. Apple 18; Roku 12. Inside A216 and P150 (closed), R32 (open) | **Logged 2026-12-25: [issue 249](https://github.com/jonzey231/AerioTV-Android/issues/249).** **Ready pack, 2026-12-25.** Parent code on the TV emulator: the season being shown was reached 3 of 24 times, with the fix 24 of 24. Branch `ready/show-page-rows` on the fork. **Apple TV simulator, 2026-12-27:** 9 of 33 on the Apple parent, 33 of 33 with `ready/show-page-rows` on the Apple fork; comment posted 2026-12-28. Roku not checked on parent code. Up to Play from any column and the next episode to watch stay in feature 8. **Chromecast HD, 2026-12-25 (TV test 4):** the season being shown reached 0 of 12 times, with the fix 12 of 12. Comment posted 2026-12-26 |
| 6 | The app keeps asking for channel status the account cannot read | Android | Fork PR 22, inside A229 (closed) | **Logged 2026-12-25: [issue 254](https://github.com/jonzey231/AerioTV-Android/issues/254).** Reproduced alone on parent code, phone emulator, 2026-12-25: in 150 s of one channel a standard account sent 11 refused requests, 3 with the fix; an administrator 28 and 29. One run per case. Ready pack: `docs/ready/channel-status-refused`. Branch `ready/channel-status-refused` on the fork. **Chromecast HD, 2026-12-25 (TV test 4):** 13 refused requests in 150 s, with the fix 3. One run per build. Comment posted 2026-12-26 |
| 7 | Launch is slower than it needs to be: work on the main thread | Android | Fork PR 62, inside A225 (closed) | Ready branch `ready/launch-main-thread` (on the fork) passes all tests on parent code, 1447 and 1444, 0 failed (https://github.com/nreeb/AerioTV-Android/actions/runs/51716624736). **No gain shown on the Chromecast HD**, 2026-12-24, 10 cold starts per build with 7,800 channels: middle 3.71 s and 3.63 s, average 3.71 s and 3.96 s, and starts of one build differ by far more. **Off the list, 2026-12-25: not to be reported.** TV emulator, 20 and 19 starts, builds taking turns: the main thread did less work with it (6.3 s against 8.1 s), but the channels came later (11.3 s against 8.0 s) (`docs/ready/launch-main-thread/emulator-starts.txt`). Where it came from: PR 62 timed four starts on the TV with fork release 0.5.15-91, on 2026-12-21, a week after the media server code came in. So some of that slowness may be the fork's own. Not shown either way: PR 62 changes no media server code, and its "after" was never timed |
| 8 | Remote focus is slow to reach the player controls: a fixed 100 ms | Android | Fork PR 24, inside A231 (declined) | **Logged 2026-12-25: [issue 255](https://github.com/jonzey231/AerioTV-Android/issues/255).** Ready branch `ready/player-focus-wait` (on the fork) passes all tests on parent code, 1442 and 1439, 0 failed (same run as bug 7). Measured on parent code on the Chromecast HD, 2026-12-24, 20 times each: 101.5 ms when the controls show and 101 ms when they hide, 7 and 14 ms with the fix. Small, and not known to be noticeable. Ready pack: `docs/ready/player-focus-wait`. Offer it alone **Apple TV: not needed,** measured on the simulator 2026-12-28 (run 52168542487, ten openings on each build): focus moves after 62 ms on parent main and 60 ms with the change, 68 and 63 ms when the controls hide. Comment posted 2026-12-28 (`comment-255.md` in the pack) |
| 9 | A frozen picture with a full buffer never recovers, and a 503 during recovery is dropped | Android, Apple, Roku | Fork PR 92; Apple 57; first half of Roku 40 | **Off the list, 2026-12-25: not to be reported.** The 503 half: read in Dispatcharr 0.35.1 (commit 58da2fd, `live_proxy/views.py` and `channel_service.py`), the usual 503 is sent after the server has tried the channel's streams itself, no session is left, and `change_stream` then answers 404 "Channel not found". So the switch the app gives up on would be refused anyway. What is left are short races during channel setup, not seen. A made-up server that accepts the switch would only show something the real one does not do. The frozen half: no way found to cause it, and never seen; bug 22 is a near relative that was seen on 2026-12-25, in the buffering state. Take it up again only with a log that shows either one. The fixes stay in the fork |
| 10 | A channel number above 9999 cannot be typed on the remote. Entry stops at 4 digits and drops the rest, so 12417 plays channel 1241 | Android TV. Apple stops at 4 too, but drops the first digit: 12417 becomes 2417. Roku has no typed channel numbers | In EnhancedMain since 2026-12-25: `docs/ready/channel-number-digits`, branch `ready/channel-number-digits` on the fork | **Logged 2026-12-25: [issue 246](https://github.com/jonzey231/AerioTV-Android/issues/246).** **Ready pack, 2026-12-24.** Reproduced on parent main on the TV emulator, 2026-12-24: 12417 played 1241, 5 of 5 (guide 3, player 2). With the fix 12417, 5 of 5. The fork owner has channels 12417 to 13562.  **Chromecast HD, 2026-12-25 (TV test 4):** 12417 played 1241 6 of 6 times, with the fix 12417, 6 of 6. Comment posted 2026-12-26. **Apple TV simulator, 2026-12-27** (run 52106576797): 12417 went to 2417 and 13562 to 3562, 3 of 3 each, and right with the fix, 3 of 3 each. Fix on the Apple fork, `ready/channel-number-digits`. Comment to post: `comment-246-apple.md` |
| 11 | A TV show opens on season 1 while its Play button names an episode of a later season. The page picks the season before the watch history has arrived and does not correct it | Android. By reading: Apple TV sets it again, so should not have it; iPhone always starts on the first season; Roku has no season picker | In EnhancedMain as part of `422f6682` (feature 8). Alone for the parent: `docs/ready/show-season-on-reopen`, branch `ready/show-season-on-reopen` on the fork | **Logged 2026-12-25: [issue 248](https://github.com/jonzey231/AerioTV-Android/issues/248).** **Ready pack, 2026-12-25.** Parent code on the TV emulator: season 1 shown 12 of 12 times with season 2 being watched, with the fix season 2, 12 of 12. Not tried on a phone or a slow server. **Chromecast HD, 2026-12-25 (TV test 4):** Season 1 shown 5 of 5 times, with the fix Season 2, 5 of 5. Comment posted 2026-12-26. **iPhone simulator, 2026-12-27:** season 1 shown 12 of 12 times on the parent's code, season 2 12 of 12 with `ready/show-season-on-reopen`. Comment ready to post |
| 12 | The TV title page has no room for all its buttons. They share one line of 480 dp, so on a partly watched movie with more than one version the last one is an empty shape | Android TV. Apple TV is not affected: its buttons keep their full width and run past the text column (read again 2026-12-25; corrected in the issue 2026-12-26). Roku has none of these buttons (read) | `8668069e`, never offered. It came with the media server work, but the parent's own five buttons are enough | **Logged 2026-12-25: [issue 247](https://github.com/jonzey231/AerioTV-Android/issues/247).** Found 2026-12-25 while reading the older direct commits. Reproduced on parent code, TV emulator, 2026-12-25: the fifth button is empty 2 of 2 times, 0 of 2 with the fix. Ready pack: `docs/ready/title-page-buttons`. Branch `ready/title-page-buttons` on the fork. **Chromecast HD, 2026-12-25 (TV test 4):** the fifth button is empty 4 of 4 times, with the fix 0 of 4. Comment posted 2026-12-26 |
| 13 | The Channel Preview banner takes an empty guide slot for a program: "1440 h 13 min left" on a slot shown as 10:30 to 10:45. A channel without guide data gets one slot that runs to the end of the guide window, up to 60 days, and the banner counts to there. The guide itself hides those times | Android TV, the banner in the Channel Preview layout only; the info card everywhere. Apple TV should not have it: its banner is only given real programs (read). Roku: no, it says there is no program information (read, 2026-12-28) | Ready branch `ready/guide-empty-slot-time` (on the fork), 2026-12-25 | **Also in the player, seen on a TV emulator, 2026-12-25:** the info card said "6:19 PM to 12:00 AM, 53h 40m" on a channel without a guide (run 51823345153, a build of parent main with only the blackout change). By reading, Record takes its end from the same slot, so a recording would run for days. Both are fixed on the branch, which passes the parent's full tests in both flavors (run 51828783670), and were then checked on parent code, below. Seen once in the owner's own app on a Chromecast HD, 2026-12-25, just after opening; the real program came about a minute later. The cause is read in parent code, the same there. **Made to happen on the parent's build, TV emulator, 2026-12-25 (run 51823345153):** the banner on channels without a guide, 24 of 24 steps, and 0 of 24 with the fix. **The player too (run 51839615511), once on each build:** on the parent's build the card says 48h 36m and Record from Now sets up 24 h 34 min; with the fix the card shows no times and Record offers 59 min. The repeat of the banner with real programs beside it: 9 of 9 and 0 of 9 on channels without a guide, and real programs keep their times 15 of 15. **Logged 2026-12-26, one issue for all three: [issue 266](https://github.com/jonzey231/AerioTV-Android/issues/266).** Pack: `docs/ready/guide-empty-slot-time`. By reading, 2026-12-26: Record from the channel list, Favorites, the cast card and Radio Mode has it too; a third commit covers them. **The channel list seen on parent code, phone emulator, 2026-12-26 (run 51964202901), once on each build:** "23h 59m" on the row and a recording of 24 hours; with the fix no time and one hour. In EnhancedMain since fork PR 130. Comment posted on the issue by the fork owner 2026-12-26 (`comment-266.md`) |
| 14 | A series leaves Continue Watching after an episode is finished, in the app and on the TV home screen, instead of offering the next one | Android. Apple: no, it offers the next episode (Apple TV simulator, 2026-12-28, 3 of 3); its Top Shelf has a fault of its own, bug 30. Roku: no, it offers the next episode already (read, 2026-12-28) | A207 and P142 (closed); fork PRs 27, 28. `ready/series-stays-listed`, Apple `ready/top-shelf-one-card` | **Already on the parent: issue [182](https://github.com/jonzey231/AerioTV-Android/issues/182), open, by another person, so no new issue. Made to happen on parent code, TV emulator, 2026-12-25 (run 51839615511): gone after a finished episode 2 of 2 shows, 0 of 2 with the fix; the same on a phone emulator, 2026-12-26 (run 51861349532).** The home screen half could not be checked: that row stayed empty on both builds. The comment with both results is on 182 since 2026-12-26. Apple issue 104 looks related. Pack: `docs/ready/series-stays-listed` |
| 15 | Manage Groups on a TV: a group moved in Manual order is hidden when it is dropped | Android TV; Apple TV: a grabbed group leaves the screen, same order fault. Roku: in R33 (open) | A230 and P160 (closed); fork PRs 68, 70, 74, Apple 21, 23. `ready/group-move` on both forks | **Logged 2026-12-27: [issue 270](https://github.com/jonzey231/AerioTV-Android/issues/270).** A real TV is next (TV test 6). Seen on parent code, TV emulator, 2026-12-26 (run 51954853053) with keys held as a hand holds them: holding OK picked the group up 4 of 10 times and it was hidden after 3 of 4 moves; with the fix 4 of 4 and 0 of 4. All Channels also drops to the bottom of Groups there. The number order of All Channels is the parent's own choice, not a fault: it left the branch and is feature 9. Pack and draft: `docs/ready/group-move`. The Apple half comes later. **Apple TV, seen on parent code in a simulator, 2026-12-28 (run 52302522491): out of view after 45 of 72 presses, 0 of 72 with the fix.** Posted by the fork owner 2026-12-28: `docs/ready/group-move/comment-270-apple.md` |
| 16 | A waiting retry starts a channel again after its player was closed. Seen for the 429 countdown only; the same after picking another channel is not tried | Android; Apple has a related one, bug 18 | Part of A234 (closed). `ready/stale-retune` | **Logged 2026-12-26: [issue 265](https://github.com/jonzey231/AerioTV-Android/issues/265).** **Made to happen on parent code, TV emulator, 2026-12-26 (run 51861349532): the closed channel was asked for again and its stream was still open 44 s later 3 of 3, and 0 of 3 with the fix.** The first half also in run 51839615511. Draft written. Pack: `docs/ready/stale-retune` |
| 17 | Sound with no picture is retried forever, and never ends in a message with Retry | Android, Apple | Part of A234 and P166 (closed). `ready/no-picture-card` on both forks | **Off the bug list for now, not to be logged: it did not happen on parent code.** TV emulator, 2026-12-25, run 51823345153, one round of 100 s for each of two made-up feeds, on the parent's build and the fix: neither feed kept its sound going over a black picture, which is what the fix is for, and both builds did the same. A feed with one frame of video ended in the card with Retry on both, after about 85 s. The other feed led to bug 22. The fix stays on EnhancedMain. The Apple half comes later |
| 18 | A late step of the search for a working stream acts on the channel opened after it | Apple | Part of P166 (closed). Apple `ready/stream-walk-old-channel` | **Ready to log on the Apple app's own list, 2026-12-28: `docs/ready/stream-walk-old-channel`.** Made to happen on parent main on the Apple TV simulator (run 52358707452): the stream of the channel that was left was switched 3 of 3 times, with the fix 0 of 3. EnhancedMain has the same checks already |
| 19 | Program artwork is lost when guide data is merged | Apple | Half of P158 (closed); Apple fork PR 43. Apple `ready/guide-artwork-kept` | **Not logged. Not built, not made to happen on parent code.** Read again 2026-12-28 on Apple main 0b82d855: hard to reach. The XMLTV reader takes no artwork, Dispatcharr's bulk guide data comes without it, and the preview banner and Program Info get theirs from the program's own details. So nobody may ever have seen it; no Mac time spent on it. Stays not logged. |
| 20 | The channel list misses the guide of a channel whose guide id differs only in upper and lower case | Apple; Roku in R36 (open) | Half of P158 (closed); Apple fork PR 43. Apple `ready/list-schedule-case` | **Not logged. Not built, not made to happen on parent code.** Read again 2026-12-28 on Apple main 0b82d855: the row in the List view falls back to the guide's own data, which already ignores case, so a person could see it only in the seconds before the guide is loaded. The same lines may cause bug 27, which matters more |
| 21 | A failed playlist load, refresh or connection test shows the error's own technical text, with the server's name in it, instead of saying what to do | Android, Apple. Roku: plain sentences already, but see bug 29 | Part of A235 and P170 (closed). `ready/plain-error-text`, on the fork since 2026-12-25 | **Logged 2026-12-26: [issue 267](https://github.com/jonzey231/AerioTV-Android/issues/267).** **Seen on parent code, phone emulator, 2026-12-25 (run 51839615511): technical text with the server's address in 3 of 3 cases, a plain sentence in 3 of 3 with the fix. The same on a TV emulator, 2026-12-27 (run 52131684128).** Pack: `docs/ready/plain-error-text`. The fork owner said yes to taking it out of A235. The parent leaves the server's name in on purpose, by a comment in its code, so say that openly. The parent's full tests pass in both flavors (run 51829598135). Pack: `docs/ready/plain-error-text`. **Apple:** `ready/plain-error-text` on the Apple fork since 2026-12-28, cut from Apple main 0b82d855, the same sentences as Android; its fix is already in the Apple EnhancedMain (`983882db`). An Apple TV check waits for a Mac |
| 22 | A channel whose picture cannot be decoded stops at "Reconnecting..." over black after about 6 s and stays there, with no message, no Retry and no new try | Android, Apple. Roku: not checked | none. Close to bug 9 (fork PR 92), whose fix acts only while the player says READY; here it says BUFFERING, so by reading it does not help | **Logged 2026-12-27: [issue 271](https://github.com/jonzey231/AerioTV-Android/issues/271).** A real TV is next (TV test 6). **Confirmed on parent code, 4 of 4 rounds**, TV emulator, 2026-12-25 (runs 51823345153, one of 100 s, and 51839615511, three of 180 s): still there at the end each time, channel opened once, no recovery line in the log. The same once with `ready/no-picture-card`, which does not touch this path. The feed is made up: good sound, every video frame damaged. Cause, by reading `AerioExoPlayerHolder.kt`: the black-picture check wants the player to be playing, and it is buffering; the reload wants the buffer to be nearly empty, and it holds 5 s. Fix written the same day at the fork owner's wish: `ready/stuck-reconnecting`, one reload, then the card. **First check, 2026-12-26 (run 51861349532): stuck for good 3 of 3 on the parent's build and 0 of 3 with the fix, but its card had not come after 90 s, 3 of 3.** The second commit showed no card either in 150 s, 3 of 3 (run 51954853053; the parent's build stuck again, 3 of 3). **The third shows the card, 3 of 3, after 22 to 37 s (run 51964202901); the parent's build stuck again, 3 of 3.** Once it came 1.1 s after the reload, too soon; a fourth commit corrects that. **Its check passed too, 2026-12-26 (run 51975795186): the card 3 of 3, and Retry works 3 of 3. Text ready to create** (`issue-draft.md`). A fifth commit, from the review for EnhancedMain, gives a slow server its full 12 s and stays out of Live Rewind and catch-up. **Its check passed too, 2026-12-26 (run 52006979544): the card 3 of 3, after 36 to 37 s, and Retry 3 of 3.** In EnhancedMain with fork PR 132, not run there. Pack: `docs/ready/stuck-reconnecting` **Apple, 2026-12-28 (same run): it happens there, and nothing is shown at all.** Good sound, every video frame damaged: black for all 150 s, 2 of 2 rounds, opened once, no message, no Retry, and the app's log says that the first frame was rendered. Whether the sound could be heard was not checked. `ready/no-picture-card` on the Apple fork did not cover it by reading: it waited for a video with no size, and a damaged one has a size. A second commit (57005cb3) asks the display layer: after 8 s of play with no picture, two new tries, then the card with Retry. Its before and after check is in line; not compiled or run yet. |
| 23 | A channel whose video starts arriving more than 15 s after it was opened has its player rebuilt at once. The rebuild drops the connection, so the server's search for a working source starts again and the wait is served twice. `LiveNoProgressPolicy` counts its 15 s for a first picture from the opening of the channel, not from the first byte | Android, TV and phone by reading. Apple, Roku: not the same fault, by reading | `ready/late-first-byte`, the same in EnhancedMain with fork PR 135: `docs/ready/late-first-byte`. The policy is the same on the parent's main (read at `75b8ca52`, 2026-12-26), from its own code | **Logged 2026-12-27: [issue 272](https://github.com/jonzey231/AerioTV-Android/issues/272).** **Chromecast HD, begun and paused 2026-12-27, no result yet** ([folder](https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-6/late)): only the parent build was tried, over a slow link, and it did not drop the channel in any of 5 openings with 20 s of nothing. To be run again from the start; details in the pack. **TV emulator again, 2026-12-27 (run 52156026920), with an HD channel joined while it runs: 3 connections and 67 s to the picture 3 of 3 on the parent, one connection and 23 to 24 s 3 of 3 with the fix.** **Seen once, on the fork owner's Sony TV (Android 9, their installed build, so not parent code), 2026-12-26.** The channel's first source was dead and the server spent about 20 s on it before moving to the next. First byte 20.5 s after the opening, "[NO-DATA] bytes flowing (1028 KB in budget) but no decoded progress; rebuilding player" 0.3 s later. The server saw the viewer leave after 0.7 s and stopped the channel, then spent 20.8 s on the dead source again; picture 43.5 s after the key press. The second time the picture came 0.6 s after the first byte and was left alone. **Idea:** count the 15 s from the first byte of the tune, and keep the rebuild for a decoder that really died (the 2026-11-01 case in the policy's comment). Not the same as bug 22, which gets no new try. **Fix written 2026-12-27**, tests included; the count starts when the feed flows (64 KB). **Ready pack, 2026-12-27.** Reproduced on parent main on the TV emulator (run 52039857736): with 20 s of nothing on every connection the player was rebuilt 4 of 5 times, picture after 43 to 66 s. With the fix 0 of 5, picture after 21.5 to 22.4 s. A feed that cannot be decoded still gets its new player, after 17 s on both. `issue-draft.md` is ready for the fork owner to log. Not tried on a real TV |
| 24 | A multiview tile connects again after 15 s of buffering even when nothing has arrived yet, so a server that needs 20 s to find a working source is asked to start again, and a second time ends in the tile's failure card. The same fault as bug 23, in the tile's own check (`TILE_STALL_REPRIME_MS`) | Android. Apple, by reading: the same kind of fault from 30 s of silence, not from 15 s, in the full player too. Roku: no Multiview | `ready/tile-late-first-byte`, the same in EnhancedMain: `docs/ready/tile-late-first-byte` | **Logged 2026-12-28: [issue 276](https://github.com/jonzey231/AerioTV-Android/issues/276).** A real TV is next (TV test 6). Reproduced on parent main and gone with the fix, TV emulator, 2026-12-27 (run 52106928775, two tiles, a server silent for 20 s on every connection, 3 runs each): "Playback Problem" on 6 of 6 tiles after 35 s and 2 to 5 connections for each, a lasting picture after 40 s once and 76 to 95 s for the others; with the fix no card, one connection each, picture after 21.7 to 23.0 s. A tile that has received nothing now waits 50 s, like the full player, and its 15 s count from when the video flows. The same steps again the same day (run 52108895742): the card on 6 of 6 tiles, 0 of 6 with the fix. The price: a server that never answers is reported after 54 s and not 35 s. The parent's full unit tests pass on the branch. Not for an account that may switch the channel's streams: there the tile waits already. A real TV is next (TV test 6) |
| 25 | A channel that was playing and is cut off waits 50 s on its next connection when that one sends nothing, although a new connection would have video at once. The 50 s (`liveNoDataStartupThresholdMs`) are meant for a first opening, where the server may still be looking for a source | Android. Apple: no. Roku: see "Logged" | none | **Logged 2026-12-28: [issue 277](https://github.com/jonzey231/AerioTV-Android/issues/277).** A real TV is next (TV test 6). **Reproduced on parent main. First seen in the logs of the fork owner's Sony TV (their installed build, so not parent code), 2026-12-26 at 20:22:57 Central, read by the laptop session.** The Dispatcharr server seemed to stop for about 45 s; three channels lost their video. AerioTV reconnected, got 0 bytes on that connection for 50.9 s and gave it up; the next one had video in under a second. Picture out for about 85 s, up to about 30 s of it this wait (an estimate). What stopped the server is not known, and that part is not the app's. **Reproduced 6 of 6 times** on parent main 75b8ca52, TV emulator, 2026-12-27 (`cutoff` in `.github/ledger/drive.py`): a channel plays, is cut off, gets a silent connection and would get video on the one after. The server ended the connection, 3 runs: the app waited 49.2 to 50.2 s on the silent one, picture back after 59.8 to 61.5 s. The server went quiet instead, 3 runs: waited 50.1 s, picture back after 91.3 to 91.6 s. **Fix** on `ready/silent-after-cut` and in EnhancedMain (PR 138): only the first connection after a cut-off is given up sooner, after 28 s (longer on a channel learned to be slow), or 42 s on a Dispatcharr address, whose server can be silent for 20 to 40 s while it moves to another source. Once for each cut-off. Two other versions were written and dropped after review: 28 s for all (makes a Dispatcharr server start over) and asking on a second connection (a stream limit then ends the silent one or another TV's). **Shown on the TV emulator 2026-12-27** (run 52131684128, 8 of 8): picture after 33 to 34 s and not 60 to 62 s, 55 to 65 s and not 84 to 92 s when the server only went quiet, 46 to 47 s and not 60 to 61 s on a Dispatcharr address. **Slow servers, same day** (run 52156026920, twice each): one that needs 20 s and a Dispatcharr address that needs 40 s are left alone. **Cost, measured:** any other server that needs 40 s is asked to start over once, and its picture comes after 69 s and not 41 s. The fork owner chose to keep the 28 s, 2026-12-27. **Still open:** a tune that can walk (Dispatcharr administrator) and is reopened by the stall or error reload gets no walk and waits up to 134 s; found by reading, not reproduced **Apple, 2026-12-28 (Apple TV simulator, parent main 0b82d855, 2 rounds, run 52381084383): not the same fault.** The silent connection is dropped after 30 s and the video is back 32 s after the cut, 54 s when the server first goes quiet. That is what the Android fix gives, so Apple needs nothing. |
| 26 | With a TV remote, the brightness slider of the custom color picker (Settings, Appearance) keeps the focus: Up and Down change the brightness, so the grid and Done cannot be reached | Android. Apple TV: not needed, it has no slider (read). Roku: no slider (read, 2026-12-28) | PR 141 | **Logged 2026-12-28: [issue 278](https://github.com/jonzey231/AerioTV-Android/issues/278).** Reproduced on parent main, TV emulator, 2026-12-28 (run 52289524167, `color` in `.github/ledger/drive.py`): stuck 3 of 3 times on the parent, only Back gets out; with the fix Up and Down leave it 3 of 3 times and Done is reached. One line, the parent's own `dpadFocusEscape`, on `ready/color-slider-focus` and in EnhancedMain. Not tried on a TV. Pack: `docs/ready/color-slider-focus` |
| 27 | An M3U playlist whose channels have a guide id that is not in the guide downloads the whole guide again for each of the first 20 channels, one after another, at every start | Apple. Android: no, by reading, it loads the guide once for each refresh. Roku: a fault of its own, bug 28 | Found 2026-12-28 while reading for bug 20: `prefetchEPGForVisibleChannels` in `ChannelListView.swift`. Apple `ready/guide-download-once`, on the fork since 2026-12-28, with a logic test. The same fix goes into the Apple EnhancedMain with the next pull request there | **Ready to log on the Apple app's own list, 2026-12-29: `docs/ready/guide-download-once`.** Apple TV simulator, run 52399709832, 2 rounds: 22 and 17 downloads (first and second start) on parent main, 2 and 2 with the fix. Ids that differ only in case cost one download more, not twenty |
| 28 | An M3U or Xtream playlist, or a Dispatcharr one with its own XMLTV address: the whole guide file is downloaded again for every three hours of guide, and each of those is used for five minutes only | Roku. Android: no, one download for each refresh (read). Apple: see bug 27 | Roku `ready/guide-one-download`, on the fork since 2026-12-28, with tests. Fork Roku PR 42, open | **Not logged.** In the test runtime, a guide open for one hour with three blocks wanted: 36 whole downloads on the parent's code, 1 with the fix. Not on a device yet: `docs/ready/roku-guide-one-download` |
| 29 | A playlist address that answers 404, 403 or 500, or a server that cannot be reached, is shown as "Playlist download timed out." | Roku, M3U playlists | Roku `ready/playlist-error-reason`, on the fork since 2026-12-28, with a test. Fork Roku PR 42, open | **Not logged.** By reading, and the new texts by test. Not on a device yet: `docs/ready/roku-playlist-error` |
| 30 | Continue Watching on the Apple TV Top Shelf has a card for every started episode of a series, and one for a title where only Play was pressed. Ten cards fit, so one series can push out the rest | Apple TV. Android: the same rule comes with the fix of bug 14 | P142 (closed). Apple `ready/top-shelf-one-card`; in the Apple EnhancedMain | **Ready to log on the Apple app's own list, 2026-12-28: `docs/ready/top-shelf-one-card`.** Apple TV simulator, run 52370148978: 3 of 3 on parent main, 0 of 3 with the fix. The home screen itself was not seen |

The 96 app commits on EnhancedMain that no pull request brought in were read one by one on 2026-12-25. Bugs 1, 2, 3 and 12,
A241 and A242 came from them. The others are features, fixes to those features, or speed changes with no fault to show.

**Android first (decided by the fork owner, 2026-12-25).** There will be no Apple machine of our own. Android items go ahead without waiting for
Apple. Apple follows slowly, only where it is needed, one item at a time, each on its own `ready/*` branch. A build then goes to GitHub's shared
Macs, one run at a time, which can take hours to start or find none. Until an Apple branch has been built, say so wherever it is mentioned.

**Apple, one bug at a time (fork owner, 2026-12-26).** Each run builds the parent's code and the fix on one Mac and compares them against a made-up
server: iPhone on Xcode 27, Apple TV on a regular Mac with Xcode 26 if it can be made to compile there. The workflow lives on `sim/*` branches only.
Done: 252, and 253 on the iPhone (comment posted 2026-12-26). 248 on the iPhone, 2026-12-27 (run 52009245649): season 1 shown 12 of 12 times on the parent's code, season 2 12 of 12 with the fix; comment posted. Apple TV, 2026-12-27: 246 (run 52106576797) and 249 (run 52138300297) done, both comments posted 2026-12-28. 255, 2026-12-28: Apple TV does not have the fault, comment posted.

### Feature requests still to make

| # | Feature | Apps | On the fork | Before asking |
|---|---|---|---|---|
| 1 | Recommended Settings and Search Settings | Android, Apple, Roku | A210, P145 (ask first); R31 open. Android came in with `818accaa` | **Logged 2026-12-25: issue [260](https://github.com/jonzey231/AerioTV-Android/issues/260) (Search Settings) and [261](https://github.com/jonzey231/AerioTV-Android/issues/261) (Recommended Settings).** Prepared 2026-12-25, as two requests, since each is useful alone: `ready/settings-search` (about 570 lines) and `ready/recommended-settings` (800 lines), both on the fork, cut from parent main, tests included. The search list was checked against the parent's pages: it had wrong headings and lacked settings such as Guide Days and Logo Size. Corrected on the branch, and for EnhancedMain in fork PR 124. Apple's shows only page names, so its headings are right, but it lacks the settings on a playlist's own page (read); Roku's not checked. Both run on phone and TV emulators. Search lost the remote's focus on the TV after a result; corrected, 5 of 5 right, and in fork PR 124 too. Recommended Settings had nothing to suggest on the TV emulator. On the Chromecast HD (TV test 5, 2026-12-25, https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-5) its display, sound and memory suggestions were right, the soundbar included, and Apply works. That test found two faults of ours: the page kept its first result until Check Again, and a suggestion that was unticked came back ticked after Apply. Both are corrected on `ready/recommended-settings`; the emulator check (`drive.py choices`) passed on 2026-12-26, and EnhancedMain has the same since fork PR 130. Packs: `docs/ready/settings-search`, `docs/ready/recommended-settings`. **Text ready to create, 2026-12-25** (`issue-draft.md` in the pack) |
| 2 | Catch-up History limit, and what Guide Days costs | Android, Apple | Fork PRs 20, 21; A226 closed, P163 ask first | **Logged 2026-12-25: issue [259](https://github.com/jonzey231/AerioTV-Android/issues/259).** Checked on a phone emulator, 2026-12-25 (run 51839615511): 3 Days of history took the stored guide from 56 to 34 MB with the days ahead untouched, 3 Guide Days as well to 14 MB. A TV emulator, 2026-12-26 (run 51861349532), the same: 55, 34 and 16 MB. Posted there 2026-12-26 |
| 3 | Audio Sync kept per channel, up to 3000 ms | Apple | Not built. Android is A218 (closed) | **Logged 2026-12-25: issue [258](https://github.com/jonzey231/AerioTV-Android/issues/258).** It covers Apple too |
| 4 | Recording hints and a Record button in the player | Android, Apple, Roku | A204 declined, P139 ask first, R29 open | Answered by reading parent code, 2026-12-25: the player hides Record on every M3U and Xtream playlist, because those channels have no server id, and a Dispatcharr account without DVR rights has it hidden everywhere. The guide, channel list and Program Info do offer Record on M3U and Xtream, for a program that is on now, saved to the device. A204 was declined because it showed Record in the player there too. `ready/recording-hints` (on the fork, about 200 lines) leaves Record where it is and names only what a playlist offers. Pack: `docs/ready/recording-hints`. Phone emulator, 2026-12-25: the row, its list and the empty DVR text show; the Record button in the phone player shows too, in the repeat (run 51784726238). TV emulator: the guide strip and the empty DVR text show. Corrected the same day: "Ask your server administrator" on EnhancedMain's empty DVR tab is the parent's own wording, used in a dozen places on Android and on Apple, so it is no fault of the fork. The pack leaves it out. **Logged 2026-12-26: [issue 269](https://github.com/jonzey231/AerioTV-Android/issues/269)** |
| 5 | Mark a whole season as watched | Android, Apple, Roku | Fork PR 67; Apple 20; Roku 11. Inside A216 and P150 (closed), R32 (open) | Prepared 2026-12-25: `ready/mark-season-watched` (on the fork, about 280 lines with tests) from commit `1a4b91c3`, without the media server parts. The wording follows Apple and Roku, "Mark Season 2 as Watched"; EnhancedMain on Android has the number too since fork PR 132. TV emulator: all steps worked. Phone emulator, 2026-12-25: all steps worked too, the last two in a second run. Pack: `docs/ready/mark-season`. The Roku version is still to be chosen. **Logged 2026-12-25: issue [262](https://github.com/jonzey231/AerioTV-Android/issues/262).** |
| 6 | Blackout check | Android, Apple | Fork PRs 32, 50; A208, P143 ask first | **Logged 2026-12-26: [issue 268](https://github.com/jonzey231/AerioTV-Android/issues/268).** **Works on the phone and TV emulator (runs 51839615511 and 51861349532): the button found the program 6 of 6 on the phone and 4 of 4 on the TV, by itself 6 of 6 and 3 of 3, and a normal program was left alone on both.** Three TV presses do not count, covered by the emulator's own window. Not tried: a real notice or server. The fork owner chose to build it and ask later. `ready/blackout-check` (on the fork, about 1,400 lines, 36 tests) has the button and, as the fork owner asked, the automatic switch. No text library: it acts on a picture that stands still, and takes only a stream that moves. It still needs the stream address A208 objected to, and the draft asks about that. Builds, and all tests pass (1478 and 1475, https://github.com/nreeb/AerioTV-Android/actions/runs/51784726140). EnhancedMain has the same version since fork PR 125, in place of the one with the text library (fork PRs 32, 50). Pack: `docs/ready/blackout-check` |
| 7 | Recommended for You and collections | Android, Apple, Roku | Inside A216 and P150 (closed); R38 open. Android came in with `8d30e1b4` and `bd12d134` (2026-12-16). Its fixes must go with it, never as bug reports, since the parent has no such page: `f96d9c4c` (the `buildCollection` half: stop the scan when the page is left), `a585db88` (the X clears a collection, no endless spinner on TV), `91b589fb` (open from the index, not a scan of every movie), `af34df81` (keep a built collection) | Partly answered by issue 238. Ask only after that |
| 8 | TV show page: the remote lands on the item you want. Up goes to Play or Resume from any column; Down into the episodes goes to the one to watch next; coming up from the cast returns to the card you left; the page opens on the season being watched | Android, Apple, Roku | All in EnhancedMain. Android `422f6682` (fork PR 61) and `117c458a` (64), with `TvRowFocus.kt` and its tests; Apple 18; Roku 12, inside R32 (open) | **Logged 2026-12-25: issue [263](https://github.com/jonzey231/AerioTV-Android/issues/263).** Kept apart from bug 5, which only stops Up and Down skipping the season row (`docs/ready/show-page-rows`). Goes on top of that fix, so offer it after. Check first whether the parent opening on season 1 is a bug of its own: fork PR 61 says it happens when the episodes load before the watch history. Prepared 2026-12-25: `ready/show-page-focus` (on the fork), on top of the fixes for bugs 5 and 11. TV emulator: Down reached the next episode 0 of 9 times on the parent and 9 of 9 with it; Up reached Play 6 of 9, then 9 of 9. The same numbers on the Chromecast HD (TV test 5, 2026-12-25, https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-5); an unfinished episode was reached 3 of 3 with it, and Up from the cast went back to the same episode 4 of 4, in the owner's own app, a fork build from 2026-12-22. Those two were not tried on the parent. Pack: `docs/ready/show-page-focus`. Issue 263 has the text of the pack's `issue-draft.md` |
| 9 | All Channels stays in channel-number order when the groups are in Manual or A-Z order | Android, Apple | Part of A230 and P160 (closed). `ready/all-channels-order`, split off `ready/group-move` on 2026-12-25 | **Logged 2026-12-27: [issue 273](https://github.com/jonzey231/AerioTV-Android/issues/273).** A real TV is next (TV test 6). The parent groups the channels there on purpose, by a comment in its code, so it is asked as a feature. **Seen on parent code, TV emulator, 2026-12-26 (run 51968392671):** with Sports moved above News, All Channels starts at Channel 9, 3 of 3; with the change at Channel 1, 3 of 3. Pack: `docs/ready/all-channels-order`. **Apple TV, simulator, 2026-12-28 (run 52302522491):** starts at Channel 02 after a move, 3 of 3, at Channel 01 with the change, 3 of 3. Own Apple branch `ready/all-channels-order` since then. Posted by the fork owner 2026-12-28: `docs/ready/all-channels-order/comment-273-apple.md` |
| 10 | "Play from Beginning" for a catch-up program watched in part | Android, Apple. Roku has it already (read, 2026-12-28) | New, asked for by the fork owner 2026-12-26 | Watch resumes such a program without asking, and only rewinding leads back to its start (read in the parent's code, Android and Apple). `ready/catchup-start-over` (on the fork, one commit with tests) adds the menu item in the guide and the list. **Ready pack, 2026-12-27.** TV emulator: Watch went to the saved position on both builds, Play from Beginning to 0 s (once each). Not tried on a phone. In EnhancedMain (fork PR 133). Apple: missing. Pack: `docs/ready/catchup-start-over`. **Logged 2026-12-27: [issue 274](https://github.com/jonzey231/AerioTV-Android/issues/274).** A real TV is next (TV test 6) |
| 11 | "Watch from Start" for a program that is still on | Android, Apple. Roku has it on Dispatcharr, not on Xtream (read, 2026-12-28) | New, asked for by the fork owner 2026-12-26 | Catch-up is offered only once a program is over (read, Android and Apple). `ready/catchup-watch-from-start`, on top of number 10. Dispatcharr's code allows it; what a real provider sends is not known, and **no real one was tried**. **Ready pack, 2026-12-27.** TV emulator with a made-up server: from the start 6 of 6 times, went on by itself 4 of 4 times when the server sent parts, a message when nothing more came. In EnhancedMain (fork PR 133). Apple: missing. Pack: `docs/ready/catchup-watch-from-start`. **Logged 2026-12-27: [issue 275](https://github.com/jonzey231/AerioTV-Android/issues/275).** A real TV is next (TV test 6) |

### Closed pull requests and their issues

The owner closed all 15 on 2026-12-25 and created issues 256 to 263. Checked the same day through GitHub's search: no pull request of ours is open
on the Android or Apple parent, and the eight texts are the ones prepared here, word for word. Every added line of each closed pull request was
compared with the `ready/*` branches. Only the lines of A190, A235 and P170 are in none; for the others at most a few comments and renamed helpers differ.
EnhancedMain has the code of those three.

| Closed | Issue | Ready branch | Tried on the parent's code |
|---|---|---|---|
| A217 | 245 | `playlist-init-crash` | emulator, crash seen; not on the TV |
| A218 | [258](https://github.com/jonzey231/AerioTV-Android/issues/258) | `audio-sync-per-channel` | feature: emulator and Chromecast HD. 2026-12-27: a TV remote cannot leave the Audio Sync slider, on the parent and in the first version of the branch; fixed in the branch and EnhancedMain (PR 139) and confirmed on the TV emulator (run 52180747568); not on a TV |
| A227 | [256](https://github.com/jonzey231/AerioTV-Android/issues/256) | `movie-silent-part` | TV emulator, 2026-12-27: frozen 3 of 3, with the fix it goes on after 16 s 3 of 3; not on a TV |
| A234 | [257](https://github.com/jonzey231/AerioTV-Android/issues/257) for the jump back | `channel-jump-back` | TV emulator, 2026-12-27: 3 of 3 when the new list differs from the old one, 0 of 3 with the fix (and 0 of 3 on the parent when the list is the same); not on a TV |
| A234, the other two faults | 265 for bug 16; none for bug 17 | `stale-retune`, `no-picture-card` | 16: emulator, happened 3 of 3; 17 did not happen on parent code |
| A226 | 252 for the filler part, [259](https://github.com/jonzey231/AerioTV-Android/issues/259) for the rest | `guide-filler`, `catchup-history`, `guide-days-size` | filler: emulator and TV. 259: phone and TV emulator |
| A226, guide read | none: speed | `guide-read-memory` | no fault shown |
| A229 | 254 for the refused status part | `channel-status-refused` | emulator and TV |
| A229, the rest | none: speed, and a change of behavior | `playback-allocations`, `playing-refresh-hold` | no fault shown |
| A207, P142 | A182 (another person): bug 14 | `series-stays-listed`, Apple `top-shelf-one-card` | emulator, happened; comment on 182 posted 2026-12-26; Apple is a fault of its own, bug 30 |
| A230, P160 | 270 (bug 15), 273 (feature 9) | `group-move` on both forks, `all-channels-order` | both happened on the emulator; Apple later |
| P158 | none yet: bugs 19, 20 | Apple `list-schedule-case`, `guide-artwork-kept` | later |
| P166 | none yet: bugs 17, 18 | Apple `stream-walk-old-channel`, `no-picture-card` | later |
| A190 | none: speed only, the same was declined twice on Apple | none, on purpose | no fault shown |
| A235, P170 | none: many small look changes | none, on purpose | none for the look changes; the plain error sentences are bug 21 |

**Smaller versions of A226, A229 and A234**, asked for by the owner 2026-12-25. Each is cut from the parent's main and is on the fork.
Offering one needs the owner's yes for that one.

| From | Branch | What | Issue |
|---|---|---|---|
| A234 | `ready/channel-jump-back` | the jump back to the old channel | 257 |
| A234 | `ready/stale-retune` | a delayed retry that starts the old channel again | 265 |
| A234 | `ready/no-picture-card` | sound with no picture ends in the "unavailable" card | not to be offered: it did not happen on parent code |
| A226 | `ready/catchup-history` | the Catch-up History setting, 90 lines | 259 |
| A226 | `ready/guide-days-size` | sizes beside Guide Days, on top of `ready/catchup-history` | same text |
| A226 | `ready/guide-read-memory` | the guide is decoded as it arrives | speed, no fault shown |
| A229 | `ready/playback-allocations` | three changes that use less memory while playing | speed, no fault shown |
| A229 | `ready/playing-refresh-hold` | no automatic refresh while playing on a small TV | changes behavior, ask first |

All nine pass the
parent's full unit tests in both flavors, 0 failed (runs 51813357027 and 51814522517), and so do the five made for A207, A217, A218, A227 and A230
(run 51814753644). `guide-read-memory` first held a test the parent has no library for; that is out.

**The owner decided 2026-12-25 to close the open pull requests** on the Android and Apple parents and to open them again, as single changes, only
after an answer. The owner closes them, after creating the issues. Every one is kept as an `upstream/*` branch on the forks, checked by
commit the same day: 190, 207, 217, 218, 226, 227, 229, 230, 234, 235 and Apple 142, 158, 160, 166, 170. **Do not delete or force-push those branches:**
GitHub cannot reopen a pull request after that. That is all `upstream/*` is for. **What is offered next
comes from `ready/*`**, in a new pull request. The ones that had no such branch got one the same day, with the same change as the pull request on the
parent's current main: `playlist-init-crash` (A217), `audio-sync-per-channel` (A218), `movie-silent-part` (A227), `series-stays-listed` (A207) and
`group-move` (A230). On the Apple fork, not built and not tested
until their turn comes: `top-shelf-one-card` (P142, with its test), `group-move` (P160), and P158 as its two single fixes, `list-schedule-case` and
`guide-artwork-kept`. P166 is split by fault into
`stream-walk-old-channel` (a late stream switch acts on the channel that was left) and `no-picture-card` (sound with no picture ends in a card with
Retry; with its test, and without the comments that named an Android rule the parent does not have). P170 has none. Roku stays open, since its parent does not ask for issues first. 139, 169 and Apple 141 have no branch
of ours and are not in the list.

Bug 23 was made to happen on the parent's version on 2026-12-27 and is logged (272). Bug 24 too, logged 2026-12-28 (276). `no-picture-card` (A234) did not happen there
(A234). The first three have a plain trigger. For the last one the feeds may not lead to the fault, which would then not be reported.

They merge with each other and with the other ready branches, but for `guide-days-size` with `guide-filler`, and
`playing-refresh-hold` with `background-refresh-after-player`. Compared line by line with EnhancedMain the same day: it has the code of
every ready branch, in the same or a later form. Compared again 2026-12-27, all 45: the same, with `late-first-byte` coming in through fork PR 135.

### Logged, waiting for an answer

| Item | Issue | Android branch | Apple | Roku |
|---|---|---|---|---|
| Reminders follow a moved program (feature) | 237 | ready | branch cut, build queued | R37 open |
| Media servers (feature) | 238 | on EnhancedMain | on EnhancedMain | R32 open |
| Large movie library is slow | 239 | ready | declined (P162) | not needed |
| Bursty streams stall | 240 | ready | branch cut, build queued | not needed |
| Slow guide save | 241 | ready | not needed | not needed |
| Unchanged playlist downloaded again | 242 | ready | ready, Apple TV simulator 2026-12-29: again 6 of 6 times on parent main, 0 of 6 with the fix. Comment to post: `docs/ready/m3u-unchanged-skip` | possible gap, small |
| Reminders lost on restart | 243 | ready | not needed | not needed |
| Movie search lost on Back | 244 | ready | not found there | not found there |
| Start-up crash | [245](https://github.com/jonzey231/AerioTV-Android/issues/245) | ready | not needed | not the same code (read) |
| Channel numbers above 9999 | [246](https://github.com/jonzey231/AerioTV-Android/issues/246) | ready | `ready/channel-number-digits` | no typed numbers |
| Empty title page button | [247](https://github.com/jonzey231/AerioTV-Android/issues/247) | ready | not needed | not needed |
| Show opens on season 1 | [248](https://github.com/jonzey231/AerioTV-Android/issues/248) | ready | `ready/show-season-on-reopen` (iPhone and iPad) | no season picker |
| Season row focus | [249](https://github.com/jonzey231/AerioTV-Android/issues/249) | ready | `ready/show-page-rows` | has the fix on the fork (Roku 12) |
| Background refresh never runs | [250](https://github.com/jonzey231/AerioTV-Android/issues/250) | ready | not needed | not needed |
| Silent movie group holds up the library | [251](https://github.com/jonzey231/AerioTV-Android/issues/251) | ready | not needed | not needed |
| Guide filler is stored | [252](https://github.com/jonzey231/AerioTV-Android/issues/252) | ready | `ready/guide-filler` | not needed: it keeps a few hours of guide, not days (read) |
| Group pick waits for the old read | [253](https://github.com/jonzey231/AerioTV-Android/issues/253) | ready | `ready/library-scan-stop` | not needed |
| Refused channel status requests | [254](https://github.com/jonzey231/AerioTV-Android/issues/254) | ready | not needed | not needed |
| Player controls focus wait | [255](https://github.com/jonzey231/AerioTV-Android/issues/255) | ready | not needed, measured on the simulator | not needed: focus moves at once (read) |
| Movie frozen on a silent part | [256](https://github.com/jonzey231/AerioTV-Android/issues/256) | ready | not in the same way | cannot do it |
| Jump back to the old channel | [257](https://github.com/jonzey231/AerioTV-Android/issues/257) | ready | not found there | no: the channel is found again by its own id (read) |
| Audio Sync per channel (feature) | [258](https://github.com/jonzey231/AerioTV-Android/issues/258) | ready | not built | missing, no such setting |
| Catch-up History, Guide Days size (feature) | [259](https://github.com/jonzey231/AerioTV-Android/issues/259) | ready | in P163, closed | not needed |
| Search in Settings (feature) | [260](https://github.com/jonzey231/AerioTV-Android/issues/260) | ready | on EnhancedMain | R31 open |
| Recommended Settings (feature) | [261](https://github.com/jonzey231/AerioTV-Android/issues/261) | ready | on EnhancedMain | R31 open |
| Whole season watched (feature) | [262](https://github.com/jonzey231/AerioTV-Android/issues/262) | ready | on EnhancedMain | inside R32 |
| Down to the next episode (feature) | [263](https://github.com/jonzey231/AerioTV-Android/issues/263) | ready | on EnhancedMain | inside R32 |
| Closed channel starts again | [265](https://github.com/jonzey231/AerioTV-Android/issues/265) | ready | a related one, bug 18, later | no: closing the player ends the waiting retry (read) |
| Channels without a guide: 1440 h left, 24 h recording | [266](https://github.com/jonzey231/AerioTV-Android/issues/266) | ready | banner not affected (read) | no: it says there is no program information, and does not record without one (read) |
| Technical error text | [267](https://github.com/jonzey231/AerioTV-Android/issues/267) | ready | happens (names the server for 3 of 7 kinds of failure); `ready/plain-error-text`, one sentence corrected, last check in line | plain sentences already (read), one is wrong: bug 29 |
| Blackout check (feature) | [268](https://github.com/jonzey231/AerioTV-Android/issues/268) | ready | later | not done |
| Recording hints (feature) | [269](https://github.com/jonzey231/AerioTV-Android/issues/269) | ready | same words needed | R29 open |
| Moving a group on a TV hides it | [270](https://github.com/jonzey231/AerioTV-Android/issues/270) | ready | ready, result posted | in R33, open |
| Stuck on "Reconnecting..." with no picture | [271](https://github.com/jonzey231/AerioTV-Android/issues/271) | ready | happens (black, no message); fix written, its check is in line | to be tried on a Roku |
| Slow channel dropped as it starts | [272](https://github.com/jonzey231/AerioTV-Android/issues/272) | ready | not the same fault (read) | not the same fault (read) |
| All Channels in number order (feature) | [273](https://github.com/jonzey231/AerioTV-Android/issues/273) | ready | ready, result posted | has it already (read) |
| Play from Beginning (feature) | [274](https://github.com/jonzey231/AerioTV-Android/issues/274) | ready | later | has it already (read) |
| Watch from Start (feature) | [275](https://github.com/jonzey231/AerioTV-Android/issues/275) | ready | later | has it on Dispatcharr, not on Xtream (read) |
| Multiview and a slow server | [276](https://github.com/jonzey231/AerioTV-Android/issues/276) | ready | a related one from 30 s (read), later | no Multiview |
| 50 s on a silent connection after a cut | [277](https://github.com/jonzey231/AerioTV-Android/issues/277) | ready | not needed: 30 s today (measured) | different by choice: one new connection, 25 s, then a message with Retry (read) |
| Color picker slider keeps the remote | [278](https://github.com/jonzey231/AerioTV-Android/issues/278) | ready | not needed, no slider (read) | no slider (read) |

The fork owner posted the Chromecast HD results on 245 to 249 and 251 to 254, and the emulator results on 182 and 259, on 2026-12-26. Checked the
same day through GitHub's search: each comment is on its own issue, and 265 to 269 have the prepared text. The iPhone result for 248 followed on
2026-12-27. **On 2026-12-28 the fork owner logged 276 to 278 and posted the results on 246, 249, 250, 255, 256, 257, 258, 267 and 272.** Checked the same
day by number, date and count of comments; their text was not read again. All 41 issues are open. Nothing is waiting to be posted. TV test 6 comes next.

The Apple branches for 246, 248, 249, 252, 253 and 255 are on the Apple fork since 2026-12-25, cut from its parent main 0b82d85. The one for 255 is not needed and not offered.
Built together: not yet proven. On a regular Mac with Xcode 26.6 the parent's own code does not compile, in files these fixes do not touch (https://github.com/nreeb/AerioTV/actions/runs/51792127828); the logic tests that run on Linux pass. A run with that worked around waits for a Mac (https://github.com/nreeb/AerioTV/actions/runs/51796584017). Offering them still needs a build on Xcode 27. Focus and season behavior not tried.

### Needs nothing now

- **Closed pull requests with no issue.** See the table above. A190 is speed, A235 and P170 are look changes.
- **Kept on the fork for now.** Worth having, but not something to send as it stands. Any of them becomes
  a bug report once a person can be shown waiting, stuttering or losing something on the parent's code,
  with a number.
  - Already declined: shorter fades, artwork lookups, refresh savings, playlist parsing speed on Apple,
    Guide Style (it overlaps the maintainer's unreleased work).
  - No gain could be measured: guide D-pad work.
  - Too risky to offer: the install profile, which changes the updater.
- **Fork only.** Release, updater, CI, tests, guidance, this ledger.

### Where the two differ

Every `ready/` branch was compared with EnhancedMain on 2026-12-26 (fork PR 132), and all 48 again on 2026-12-28: 31 are the same, 17 differ as listed. Left different on purpose, because
of what only EnhancedMain has:

| Branch | Difference |
|---|---|
| `recording-hints` | The player here offers Record on every playlist, so the help always names it |
| `search-kept-on-back` | Media server and request pages keep the search too |
| `mark-season-watched`, `series-stays-listed` | Marks also go to a media server |
| `library-scan-stop`, `library-last-order` | Both together: the stop works on the separate connection for list reads |
| `library-list-index`, `guide-filler`, `guide-days-size` | Database number, settings key and a shared constant |
| `guide-save-plan` | Uses the newer index on channel and end time instead of the query change |
| `guide-empty-slot-time`, `catchup-history`, `recommended-settings`, `settings-search` | 24-hour clock, labels and entries for features only EnhancedMain has |
| `m3u-unchanged-skip` | The log line; the server version is read at the same time as the channels |
| `slow-movie-group`, `background-refresh-after-player`, `show-season-on-reopen` | Comments only |
| `blackout-check`, `playing-refresh-hold` | How one setting is read; the note that loading is over is taken down in a later place |
| `show-page-rows` | A smaller version of what `show-page-focus` does; EnhancedMain has the second |

**Apple fork, 2026-12-28.** Its verified fixes: 248 (own version), 249 and 252 were in EnhancedMain; 246 and the stronger stop of 253 were not, and came with Apple
PR 62, merged 2026-12-28 (built and opened on an iPhone and an Apple TV simulator, run 52297874665; its iPhone picture of TV Shows still says "Loading TV
shows...", as it did on 2026-12-23 before this change, cause not looked for).
The first check of 242 on Apple TV (run 52358836794, 2026-12-28) showed that its first form was not enough: a guide older than 30 minutes starts a full
refresh of its own, which downloaded the same list 6 of 6 times all the same. The second commit on the ready branch closes it: 0 of 6 (run 52408615590,
2026-12-29). EnhancedMain has the first form (Apple PR 60) and gets the second, with the fix of bug 27, in the next Apple pull request.
`stream-walk-old-channel` (bug 18) is there already, in EnhancedMain's own form. `player-focus-wait` is not needed.

### Where every merged fork pull request belongs

A new merge into EnhancedMain adds its number here.

| Belongs to | Android | Apple | Roku |
|---|---|---|---|
| Media servers (238) | 38, 45, 55, 57, 63, 67, 71, 73, 76, 77, 90, 95, 107 | 14, 16, 25, 28, 31, 35, 45, 48, 52 | 4, 8, 9, 10, 14, 17, 22, 23, 36, 39 |
| Reminders (237, 243) | 97, 116 | 47 | 37 |
| Large library (239) | 53, 65 | 15, 17 | |
| Bursty streams (240) | 29, 30, 31 | | |
| Unchanged playlist (242) | 116 | 60 | |
| Search kept on Back (244) | 33, 34, 35 | | |
| Movies freeze (A227, R35) | 52, 86, 119 | 46 | 33 |
| Live playback guards (A234, P166); recovery rules held | 91; 92 | 56; 57 | 40 (first half) |
| Look and wording (A235, P170, R40) | 101, 105 | 58 | 40 (second half) |
| Group order (A230, P160, R33) | 68, 70, 74 | 21, 23 | 15 |
| Audio Sync (A218) | 49, 51 | | |
| Continue Watching (A207, P142) | 27, 28 | | |
| Live TV opens faster (A190) | 7, 8, 13, 16, 72 | 22 | |
| Stored guide (A226) | 17, 18, 19, 20, 21 | | |
| Low-memory TVs (A229) | 11, 15, 22, 46, 47 | | |
| Guide data (P158, R36) | | 43 | 34 |
| TV show page rows; whole season | 58, 60, 61, 64 | 18; 20 | 12; 11 |
| Recording hints | 25 | | |
| Blackout check | 32, 50 | | |
| Speed or look, kept on the fork (62 and 24 are bugs 7 and 8) | 6, 24, 26, 42, 43, 54, 62, 98 | 11, 12, 41 | 30 |
| Movie groups that do not answer (bug 2) | 123 | | |
| Search in Settings (issue 260) | 124 | | |
| Blackout check without the text library (feature 6) | 125 | | |
| Channel numbers above 9999, group picks (issues 246, 253) | 127 | | |
| Recommended Settings stay current, no false times on channels without a guide (issue 261, bug 13) | 130 | | |
| Ledger and evidence only | 131 | | |
| A live channel that never shows a picture gets one reload, then the card (bug 22). "Mark Season 2 as Watched" names the season (issue 262). The other fixes brought to their `ready/` version | 132 | | |
| Play from Beginning for a catch-up program watched in part, and Watch from Start for a program still on (features 10 and 11), the same as their `ready/` branches | 133 | | |
| Ledger only: bursty streams, the start buffer learns only from a stall | 134 | | |
| Late first byte no longer rebuilds the player (bug 23); the catch-up checks, and a check for the start buffer | 135 | | |
| A Multiview tile gives a slow server time to start (bug 24) | 137 | | |
| Checks for bug 25 and issues 256, 257 and 258, and the Apple TV result for issue 246 | 138 | | |
| Emulator results for issues 257, 258 and 272, and Audio Sync left with a TV remote (258) | 139 | | |
| Ledger: possible bug 26, Apple TV result for issue 255 | 140 | | |
| Color picker slider can be left with a TV remote (bug 26) | 141 | | |
| Issues 276 to 278 and nine results logged | 142 | | |
| Channel numbers above 9999 and the scan stop, for Apple (issues 246, 253) | | 62 | |
| Fork only | 9, 10, 12, 14, 23, 48, 59, 80, 82, 83, 85, 88, 93, 96, 99, 102, 104, 108 to 115, 117, 118, 120, 121, 122, 126, 128, 129 | 33, 37, 38, 40, 49, 53, 61 | 25, 27, 28, 32 |

About 90 older changes landed as direct commits or branch merges. They belong to media servers, Guide
Style, the releases, or a pull request above, except the three commits named in the bug list.

## Every item that has gone to a parent

Only Roku has open ones. Leave them alone, answer review quickly, and split only when asked.

| Item | Android | Apple | Roku | Note |
|---|---|---|---|---|
| Playlist screen start-up crash | A217 closed 2026-12-25, [issue 245](https://github.com/jonzey231/AerioTV-Android/issues/245) | | | 5 lines. Seen on parent main 2026-12-24 and 25: 3 crashes in 60 cold starts, 0 in 60 with A217 (`docs/ready/startup-crash`). The numbers were posted there 2026-12-25 through the laptop session, with the owner's yes: https://github.com/jonzey231/AerioTV-Android/pull/217#issuecomment-8054648418. Not seen on the Chromecast HD: 10 more starts on parent main and 7 with the fixes, 2026-12-25, no crash. Waiting |
| Movies freeze: silent connection, part the server will not send | A227 closed 2026-12-25 | P159 declined | R35 open | Apple: not reported on that platform, opens new server sessions. A227 on a TV emulator 2026-12-23: frozen over 2 min on the parent, 15.5 s with the branch, which gained a third commit (ends the silent request on each jump). Apple stops the player before each jump, so it does not need that; Roku cannot do it. https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/pr-227. The third commit is on EnhancedMain (fork PR 119) |
| Group order: moving groups on TV, All Channels order | A230 closed 2026-12-25 | P160 closed 2026-12-25 | R33 open | |
| Live playback session guards | A234 closed 2026-12-25 | P166 closed 2026-12-25 | | several fixes in one. A234: the jump back to the old channel was reproduced on the parent and gone on the branch; its other two faults not tried on a device. https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/pr-234 |
| Look and wording fixes (time style, now line, focus rings, error sentences) | A235 closed 2026-12-25 | P170 closed 2026-12-25 | R40 open (now line only) | likely to be sent back: part taste, part fix. A235 and P170 seen on emulator and simulators, with gaps listed in each. On Apple the now line still crosses titles. https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/pr-235 |
| Audio Sync per channel, TV remote fix, wider range | A218 closed 2026-12-25 | not started | | one fix plus two feature changes. A218 tried on a TV emulator: saved per channel, kept after a restart. Apple still limits it to 1000 ms and forgets it. https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/pr-218 |
| Series stays in Continue Watching / Top Shelf | A207 closed 2026-12-25 | P142 closed 2026-12-25 | | A207 unit tests run on its own code: 0 failed |
| Live TV opens faster, loading state | A190 closed 2026-12-25 | P155 declined, P167 declined | | Apple reason: no defect shown. Expect the same on Android. A190's unit tests did not compile on the parent until 2026-12-23, when the one test that needs Robolectric was removed |
| Stored guide: smaller, Catch-up History limit, size estimates | A226 closed 2026-12-25 | P163 ask first | | Checked 2026-12-25: the final code of A226 does not change how Guide Days syncs. Smaller versions ready, see below |
| Playback on low-memory TVs | A229 closed 2026-12-25 | P168 declined | | Apple reason: no defect shown |
| Guide data: artwork kept on merge, ids without case | | P158 closed 2026-12-25 | R36 open | |
| XMLTV and M3U parsing speed | | P134 declined | R28 open | |
| Reminders follow a moved program | A232 closed; asked in issue A237 (2026-12-23), waiting | P164 closed; covered by A237 | R37 open | "A good idea: please open a feature request" |
| Recording hints | A204 declined | P139 ask first | R29 open | Android: shows Record where the app hides it on purpose |
| Guide Style: Classic or Broadcast | A209 declined | P144 declined | R30 open | overlaps their unreleased work. The first version merged earlier (A188, P128) |
| Recommended Settings and Search Settings | A210 ask first | P145 ask first | R31 open | |
| Blackout check | A208 ask first | P143 ask first | not done | a stream address the app does not use; a text recognition library |
| Large Movies and TV Shows libraries | A225 closed; logged as bug A239 (2026-12-23), waiting | P162 declined | not needed | performance; A225 also changed the updater |
| Media servers | A216 closed; asked in issue A238 (2026-12-23), waiting | P150 closed; covered by A238 | R32 open | not discussed first; sign-ins in sync; guidance files |
| Agent guidance | A224 declined | P157 declined | R34 open | not accepted from outside |
| CI on pull requests | A233 declined | P165 declined | | not accepted from outside |
| Guide and library loading speed | A189 declined | | | performance, 3,300 lines, no defect shown. Two of its commits logged as bug reports 2026-12-23: A241 (guide save 15.2 s to 1.1 s, commit 37389db6) and A242 (unchanged M3U downloaded again, commit 8cf35038). Confirmed on parent code on a phone emulator 2026-12-23 (https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence): A241 refresh save 14.5 and 15.3 s, with the fix 3.2 and 3.3 s (local branch `ready/guide-save-plan`, no unit test, the parent has no test library for it); A242 four full downloads in four background refreshes, with the fix one (local branch `ready/m3u-unchanged-skip`, 3 tests pass). Neither tried on a TV. Apple counterpart of A242: local branch `ready/m3u-unchanged-skip` on the Apple repository clone, cut from the Apple parent's main 2026-12-23; it builds, opens and passes its logic tests on the iPhone and Apple TV simulators, 2026-12-24 (https://github.com/nreeb/AerioTV/actions/runs/51406131926; its runs marked failed are earlier tries that found no free Mac). The changed behavior itself was not tried on a simulator or a device. It fixes two faults the EnhancedMain version had (an old list could stay up, and what is on now was skipped): Apple fork PR 60 |
| Snappier screens | A231 declined | | | look and feel, no defect shown |
| Guide D-pad work | A236 declined | | | performance; no gain was measured |
| Artwork lookups pause and stop | A228 declined | P161 declined | | the cache limit it works around is gone in their unreleased code |
| Refresh savings | | P168 declined | | performance, no defect shown |
| Guide Days per device | (inside A226) | P169 declined | | that sync rule was decided on purpose |
| Recommended for You list | | | R38 open | |
| Guide: Back jumps to the first channel | | | R39 open | |

Roku, all 13 open pull requests: every step of `npm run verify` passed on each branch on GitHub's Linux machines, 2026-12-23 (https://github.com/nreeb/AerioTV-Roku/actions/runs/51393382281). None has run on a Roku device. The fork owner has a Roku and tests everything in one go: `docs/ready/roku-guide-one-download/roku-test.md`.

## Fixes that only went up inside a larger pull request

Found 2026-12-23 by going through every change merged into EnhancedMain. Each of these is its own
bug or small behavior fix in code the parent already has, but it was never offered alone, so the
closure of the large pull request took it down too. Candidates for single bug reports, one at a time.

| Item | On the fork | Went up inside | Kind |
|---|---|---|---|
| Search stays open when you back out of a title page | fork PRs 33, 34, 35 (39 lines) | A216, closed | bug. Logged by the fork owner: jonzey231/AerioTV-Android issue 244, 2026-12-23. Reproduced on parent code on a phone emulator, Movies only: https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/search-lost-on-back. Local branch `ready/search-kept-on-back` (parent main plus one commit): works on the emulator; playing a title and backing out also keeps the search; not tried on a TV. Since 2026-12-24 it has a unit test for which pages close a search (same behavior, not run on the emulator again); the saved text and tabs cannot be tested without a device there. Apple and Roku read 2026-12-23: the same fault was not found |
| Android TV: Back closes a title page while a channel plays in the corner | fork PR 73 | A216, closed | bug, but the known case is on media server pages the parent does not have: do not log |
| TV show page: Up and Down go one row at a time, and land on the episode to watch next | fork PRs 58, 61, 64 | A216, closed | bug and behavior. The code is in the parent; reproduce it there before logging |
| Launch: avoidable work off the main thread | fork PR 62 | A225, closed | performance, launch time never measured |
| Updates carry the install profile | fork PR 54 | A225, closed | performance; changes the updater, do not offer |
| Stop asking for channel status an account cannot read | fork PR 22 | A229, closed | bug (wasted requests, log noise) |
| Stop allocating on every rendered video frame; small artwork Bitmap; timeshift buffers reused | fork PRs 11, 46, 47 | A229, closed | performance |
| Hold automatic refresh while playing on low-memory TVs | fork PR 15 | A229, closed | behavior |

## Bugs found in the parent's code, not from a fork change

| Item | Issue | Fix |
|---|---|---|
| Reminders are lost when the device restarts | jonzey231/AerioTV-Android issue 243, 2026-12-23. Seen on a phone emulator: two alarms before the restart, none after, both back once the app was opened. https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/reminders-lost-on-restart | Local branch `ready/reminders-after-restart` (parent main plus one commit): works on the emulator, not tried on a TV. No unit test: the parent has only plain JUnit, and a restart, the alarms and the database all need Android. In EnhancedMain since fork PR 116. Apple not needed: iOS keeps scheduled alerts. Roku not needed: it checks while the app is open |

## Queue for feature requests (jonzey231)

What is still to ask, and in what order, is in the backlog above. These rows keep the evidence.

| # | Item | Before asking |
|---|---|---|
| 1 | Large Movies and TV Shows libraries | **Reproduced on parent code on the Chromecast HD 2026-12-23:** 133,000 titles took 169 and 134 s, and over about 190 s on a third start; with the fix the saved list is there at about 5 s and the fresh one at 19 to 39 s. Too fast to see on a phone emulator (5.5 s against 5.1 s) (https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence). The 77 and 89 s came from a fork build with media server code. Logged as a bug report: jonzey231/AerioTV-Android issue 239, 2026-12-23. The fix timed on the TV is "show the last order at once, scans on their own connection" (local branch `ready/library-last-order`, about 470 lines, adds a test library); the index (`ready/library-list-index`, 52 lines) was measured on a PC only. The issue text first named the index as the cause; the fork owner was told to correct it |
| 2 | Reminders follow a moved program | The maintainer invited it; smallest ask. Asked first: jonzey231/AerioTV-Android issue 237, 2026-12-23. Waiting. Clean local branch `ready/reminders-follow-moved` (parent main plus the one commit): 14 rule tests pass; tried on a phone emulator 2026-12-23 with an M3U guide: a 30 minute move was followed and the alarm moved with it, a further 2 hour move was left alone. Not tried on a TV. Screenshots: https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/reminders-follow-moved. Apple: local branch `ready/reminders-follow-moved` on the Apple repository clone, cut from the Apple parent's main 2026-12-23; it builds, opens and passes its logic tests on the iPhone and Apple TV simulators, 2026-12-24 (https://github.com/nreeb/AerioTV/actions/runs/51406131709; its runs marked failed are earlier tries that found no free Mac). The changed behavior itself was not tried on a simulator or a device |
| 3 | Recommended Settings and Search Settings | |
| 4 | Stored guide size, Catch-up History limit | Wait for the answer on A226 |
| 5 | Recording hints | Find out which playlist types hide Record, and why |
| 6 | Blackout check | |
| 7 | Media servers | Asked early at the fork owner's choice: jonzey231/AerioTV-Android issue 238, 2026-12-23. The request promises sign-ins stay on the device, small pieces, Plex first. Plan of the pieces and their sizes, 2026-12-26: `docs/ready/media-servers/plan.md`. No ready branch until he answers |

Do not send again unless the maintainer raises it: everything marked `declined` above that is not
in this queue.

## Held by the fork owner

| Item | Where | Waiting for |
|---|---|---|
| Bursty-feed rate fix | fork PRs 29 to 31; Apple `e565b56b` | Logged as a bug report by the fork owner: jonzey231/AerioTV-Android issue 240, 2026-12-23. No pull request until he asks for one. Local branch `ready/bursty-feed-rate` (parent main plus one commit): compiles, 34 playback rule tests pass, full unit tests 0 failures. On the Chromecast 2026-12-24, one play each: the fault is confirmed on parent code (hold skipped 4 of 4 times on one channel), and the fix gives fewer freezes but not less frozen time; the fairer repeat on the emulator, 2026-12-25, says the same: 2.0 freezes per play against 1.0, 7.0 s standing still against 6.8 s (`docs/ready/bursty-streams`). Issue 240 should not claim less frozen time. Apple: local branch `ready/bursty-feed-rate` on the Apple repository clone, cut from the Apple parent's main 2026-12-23; logic tests pass, 2026-12-24. Builds, opens and passes its logic tests on the iPhone and Apple TV simulators, 2026-12-25 (https://github.com/nreeb/AerioTV/actions/runs/51406151522). The changed behavior itself was not tried on a simulator or a device. **Follow-up found 2026-12-26, reproduced 2026-12-27 on the phone emulator, no code yet: the start buffer is learned only from a stall, never from the gaps before it.** Seen in the log of a Sony TV (Android 9, the fork owner's installed build, so not parent code): one 720p sports channel went silent for 8 to 9 s every 10 to 20 s from the first minute, and the app still started it with 3,968 ms, twice. `learnStartBuffer` runs from `tracer.onStall` only. When the source then really slowed down (server at 0.2 to 0.4 of real time) it stalled at 48 s and 61 s after the tune, for 7.1 s and 5.8 s, and a third time at 92 s. Those stalls taught nothing (media ratio 0.89 and 0.81, under 0.9) and it resumed with about 2 s ahead. Not a fault in `FeedRatePolicy`: the feed was slow by then. **Idea:** raise the learned start buffer from the gaps seen while the feed keeps up, without waiting for a stall; the 10 s cap in `LIVE_START_GATE_MAX_MS` stays. It costs a slower start on such channels. Leave the 0.9 rule alone: holding on a slow feed was tried (0.68, 15.5 s). It hides gaps and short slow spells, not a source that stays slow. **Result (run 52038185963):** after 65 s with silences of 9 s nothing was learned and the next play started with 1.2 s and froze for about 5 s, 6 of 6 channels, the same on parent code and on `ready/bursty-feed-rate`. The freeze itself taught only about 5 s, since the silence was half over. **It stands alone, not in that branch.** **On hold, fork owner 2026-12-27:** a fix makes such a channel open about 6 s later each time (`docs/ready/bursty-streams`). Apple: not checked. Not part of what issue 240 says today, and not to be posted without the fork owner |
| Live playback recovery rules (503 walk hold, frozen playhead) | fork PR 92; Apple fork PR 57 | A few days on the TV |
| Channel snapshot index | branch `hold/livetv-snapshot-index` | A measurement on a spare device |

## Fork only

Release and self-update, show build number, emulator and device benchmark CI, media server
end-to-end and contract checks, agent guidance and its checks, this ledger. The Android launch
first-rows change (fork PR 93) stays here too: it conflicted with A190 and showed no gain on the TV.

## Not sent

| Item | Why |
|---|---|
| Extra tests for A227 and the reminders work | Need a test library the parent does not have |
| Broadcast halves of the look fixes | Their base (A209) was declined |
| Roku season marking, EnhancedMain version | Two versions exist (R32 has the other); the fork owner has not chosen |
