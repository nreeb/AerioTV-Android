# Mark a whole season as watched (feature request)

Logged: [issue 262](https://github.com/jonzey231/AerioTV-Android/issues/262). Branch `ready/mark-season-watched`, on the fork, cut from the parent's main at 75b8ca52; the change is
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

**Emulator, TV** (Android 14, runs 51723985478 and 51764270088, this build only: the parent has nothing to compare).
All steps were done in the second run, up to Cancel also in the first.
- Holding Season 1 offered "Mark Season 1 as Watched" (`tv-menu.png`). After it the episodes on screen had a check mark
  and Play went from S1 E1 to S2 E1 (`tv-marked.png`). Play still said S2 E1 after the app was closed and opened again.
- Marking it as unwatched asked first, with the remote on Cancel (`tv-asked.png`). Cancel changed nothing. Going through
  with it took the check marks away and Play back to S1 E1.
- A show with one season had "Mark Season 1 as Watched" in its episode's menu (`tv-one-season-menu.png`), and it worked.

**Emulator, phone** (Android 14, run 51764270088; run 51784726238 repeated it and every step worked).
- The same menu on a held season (`phone-menu.png`). The episodes on screen then said "Watched" (`phone-marked.png`), and
  the page opened on season 2 after the app was closed and opened again. The question and Cancel were there too.
- Run again the same day with corrected steps (run 51779272108, once): Mark as Unwatched took the marks away
  (`phone-unmarked.png`), and a show with one season has "Mark Season 1 as Watched" in its episode's menu
  (`phone-one-season-menu.png`), which worked. No crash in that run.

In the first checks on each device the app crashed once while starting. It is the parent's known start-up crash
(`docs/ready/startup-crash`), not this change. No real device tried.

**Other apps.** The wording follows ours on Apple and Roku; EnhancedMain on Android leaves the season number out.
Apple has it on EnhancedMain (`2bd6ce8`), tied to media servers. Roku's version is still to be chosen.
