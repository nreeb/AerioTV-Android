# TV test 7: the Android issues that no real TV has seen with the fix

**State, 2027-01-01: groups A and B are finished, on the Chromecast HD. Results: https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-7. C, D and E each wait for a yes of their own.** The builds are on the parent's main at da8ce45f, which differs from the 75b8ca52 of TV test 6 only in its README. It comes after TV test 6 (`tv-test-6.md`).

Made by going through the ledger on 2026-12-30: 19 logged Android issues have no result from a real TV with the change in it. Three more were tried on a
TV and are not settled. For several, the fault itself was first seen on the fork owner's Sony, but in their own installed build and without the fix.

## Safety, as in TV test 6
- The Chromecast HD only, except group D. Never the Sony without a yes that names it.
- Only `com.aeriotv.android.ledger`, removed after every item. The owner's app is compared before and after. No clock change, no reboot, no setting.
- Made-up servers on the laptop. Not over a slow link: the laptop has to be on the TV's own network.
- Not while someone is watching. The TV is not woken without the owner's word.
- Pictures are looked at before anything is pushed. Pictures of this TV do not show its video, so whether a channel plays is read from the log.

## Before any run
1. **Builds.** "Ledger TV builds" has no build for these yet. New entries: one for each item below, all from one run, on the parent's main as it is then.
   No patch file exists yet for 237, 242 and 243; take it from their `ready/` branches.
2. **A second kind of build for items marked "db".** Their scripts read the app's database with `run-as`, which Android refuses for the perf build
   (`isDebuggable = false`). So these need the same build with it switched on, under a name of its own. Android does not use its compiled code for such
   a build, so it is good for counting and not for timing.
3. **Every script passes on the TV emulator first**, with the build that goes to the TV.
4. The script changes of TV test 6 have to be in EnhancedMain: the app is opened again when the TV's home screen comes in front of it.

## A. Chromecast, the script exists

| Item | Issue | What it shows | Before it can run |
|---|---|---|---|
| `color` | 278 | can the remote leave the brightness slider of the custom color | nothing |
| `gone` | 280 | does a group without channels keep its place in Manual order | nothing |
| `similar` | 281 | does a new group go behind the similar ones, option on and off | nothing |
| `back` | 282 | time from Back to the guide having focus, other tabs opened and not | check that both builds log it |
| `logos` | 284 | do logos come back after their server was down | it empties the cache with `run-as`: use a new logo address each round instead |
| `save` | 283 | how many stored channels a refresh writes again | db |
| `history` | 259 | how much guide is stored with a 3 day limit | db |
| `watchnext` | 182 | does a series stay in Continue Watching | db. Its home screen row is in group C |

## B. Chromecast, a new or changed script

| Item | Issue | What it shows | What has to be made |
|---|---|---|---|
| `backsearch` | 244 | is a movie search still there after Back from a title | a short script; the fault is known from a phone emulator |
| `moved` | 237 | does a reminder follow a program that moves 30 minutes, and is left alone at 2 hours | a guide that can move a program, and the alarm read from `dumpsys alarm` |
| `guidesave` | 241 | how long the guide of 7,900 channels takes to save | that guide in `disp.py`, with program times that line up as in a real one. The time is in the app's log |
| `relearn` | 279 | does an expired start wait come back after a short stall | it moves the clock 40 minutes; here it has to wait them, so about an hour a round. One round for each build, more at night |
| `unchanged` | 242 | is a playlist that did not change downloaded again | two background refreshes, 6 hours apart, for each build. Overnight, two nights |

## C. Chromecast, only with a yes for the thing named

| Issue | What it needs |
|---|---|
| 243, reminders lost on a restart | **a reboot of the TV**, one for each build |
| 286, the stored guide is read again for each program passed | a logging property, `log.tag.SQLiteTime`, set until the next reboot. "db" build |
| 287, artwork search reads the whole library | the same property, and a way to keep the made-up TMDB key from reaching TMDB. The emulator's way, Wi-Fi off, would cut off the test itself. "db" build |
| 288, 289, the updater | **the test app allowed to install apps**, the GitHub build under the test name, and a made-up release to update to. Compiled or not is read afterwards |
| 182, the home screen's own row | a look at the TV by the owner. That row has their own shows in it, so no picture is taken |

## D. The Sony, only with a yes that names it

It is slower, has Android 9 and is where these were seen: 282 (Back to the guide), 283 (writing the channel list), 286, 287 and 289 (compiling on Android 9 to 11).
The same scripts and the same test app. The question there is time, and the "db" build is no good for timing, so 283, 286 and 287 need times from the
app's own log. Decide this group after A.

## E. Tried on a TV and not settled

| Issue | Now | Proposal |
|---|---|---|
| 271, stuck on "Reconnecting..." | the made-up feed does not stop this TV's decoder, 0 of 3 on both builds | one try with a video format the TV cannot decode at all. If that does not do it either, the issue says so |
| 245, start-up crash | never on the Chromecast | no run of its own: every item of TV tests 6 and 7 counts its starts. Add them up |
| 240, uneven streams | fault confirmed; fewer freezes with the fix, not less frozen time | the owner decides whether it is offered as it is |

## Not in this test
- **285**, saved posters missing after an interrupted read: shown in a test of the parent's class. No steps in the app are known that bring it about, so a TV run would prove nothing.
- Bugs 30, 32, 33, 35 and 46: not logged. They are about the first minutes after a start, on the Sony, and need a plan of their own.
- A real provider. Nothing here replaces that.

## Order and time
A, then B, each item on its own and reported when it is done. In TV test 6 an item took 15 to 60 minutes for both builds, about 9 minutes of it for each build before
the first step. So A is about a day beside the TV's normal use; `unchanged` needs two nights. C, D and E when the owner has said yes to them.

## Report
As in TV test 6: `ledger-evidence`, folder `tv-test-7/<item>/`, each when it is done, then the rows in the ledger. Nothing is posted on a parent repository.
