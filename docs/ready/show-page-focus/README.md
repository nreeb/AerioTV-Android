# TV show page: the remote lands on what comes next (feature request)

Logged: [issue 263](https://github.com/jonzey231/AerioTV-Android/issues/263). Offer it after bugs 5 and 11. Branch `ready/show-page-focus`, on the fork: the fixes for those two, then this one.
`change.patch` holds all three against the parent's main at 75b8ca52. Taken from `422f6682` and `117c458a`.

**What it adds to those fixes.**
- Down into the episodes goes to the one after the episode watched last in that season, or to that one while it is
  unfinished. It is scrolled into view first.
- Up from the seasons goes to Play or Resume from any season.
- Up from the cast goes back to the episode that was left.

**Tests.** 3 unit tests for the episode choice and 3 for the season. The parent's full
set with it: 1448 and 1445 tests (GitHub and Play build), 0 failed, 20 skipped in each (run 51721625790).

**Emulator** (Android 14 TV, run 51723985478, `drive.py place`). Episodes 1 to 10, episode 6 marked as watched, so
episode 7 is next and Play says "Play S1 E7". Down from each of three buttons to the episodes, then Up, three rounds:

| | Parent's build | With this change |
|---|---|---|
| Down reached episode 7 | 0 of 9 (episode 1 six times, episode 2 three times) | 9 of 9 |
| Up came back to Play | 6 of 9 (from the third button it came back to TMDB) | 9 of 9 |

`before.txt` and `after.txt` have every step; `before-down.png` and `after-down.png` show the row after Down from TMDB.
The second column includes the fixes for bugs 5 and 11, which this sits on.

**Real TV** (Chromecast HD, TV test 5, 2026-12-25, https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-5). The same numbers as above
on both builds. With this change Down reached an unfinished episode 3 of 3 times. Up from the cast went back to the episode that was left 4
of 4 times, in the owner's own app (a fork build from 2026-12-22 with this feature and real TMDB data).

**Not tried.** The unfinished episode and Up from the cast on the parent's build.

**Other apps.** Apple TV has it on EnhancedMain (`61336d0`, `bbe1160`, `91bb2e9`). On Roku it is inside R32.
