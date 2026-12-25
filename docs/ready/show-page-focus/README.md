# TV show page: the remote lands on what comes next (feature request)

Not logged. Offer it after bugs 5 and 11. Branch `ready/show-page-focus`, local: the fixes for those two, then this one.
`change.patch` holds all three against the parent's main at 75b8ca52. Taken from `422f6682` and `117c458a`.

**What it adds to those fixes.**
- Down into the episodes goes to the one after the episode watched last in that season, or to that one while it is
  unfinished. It is scrolled into view first.
- Up from the seasons goes to Play or Resume from any season.
- Up from the cast goes back to the episode that was left.

**Tests.** 3 unit tests for the episode choice and 3 for the season. The parent's full
set with it: 1448 and 1445 tests (GitHub and Play build), 0 failed, 20 skipped in each (run 51721625790).

**Emulator.** The TV steps are written (`drive.py place`), on the parent's build and on this one: Down from three
buttons and Up again, three rounds. Not run yet. The made-up server has no cast, so Up from the cast is not covered. No
real TV tried.

**Other apps.** Apple TV has it on EnhancedMain (`61336d0`, `bbe1160`, `91bb2e9`). On Roku it is inside R32.
