# Mark a whole season as watched (feature request)

Not logged. Branch `ready/mark-season-watched`, local, cut from the parent's main at 75b8ca52; the change is
`change.patch`. Taken from `1a4b91c3` without its media server parts.

**What it does.**
- A long press on a season offers "Mark Season 2 as Watched", or "as Unwatched" once every episode is watched.
- Unwatched asks "Clear all Season 2 progress?" first, because it clears where every episode was left off.
- A show with one season has no season button, so the row is in its episodes' menu.
- Phones get an episode menu, which only the TV had. The parent's iPhone app already has one.
- Play goes on after the last marked episode. Continue Watching counts a marked season as one title, so the others stay.

**What the parent has today** (read): each episode is marked by hand on a TV. A phone has no way.

**Tests.** 4 unit tests of the rules. The database writes have no unit test, because the parent has no test set-up for
them; the emulator check covers them. The parent's full
set with it: 1446 and 1443 tests (GitHub and Play build), 0 failed, 20 skipped in each (run 51721390431).

**Emulator.** Phone and TV steps are written (`drive.py season`), not run yet. No real device tried.

**Other apps.** The wording follows ours on Apple and Roku; EnhancedMain on Android leaves the season number out.
Apple has it on EnhancedMain (`2bd6ce8`), tied to media servers. Roku's version is still to be chosen.
