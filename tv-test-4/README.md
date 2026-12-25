# TV test 4: the backlog bugs on a Chromecast HD, 2026-12-25

Android 14. Builds from run 51784726154, minified: `tv-parent-main` (parent main 75b8ca52) and `tv-all-fixes`. Test app
only, made-up servers over adb reverse, test app data cleared between the parts. The parent build ran first in every part.

**Every bug that was tried shows on this TV, and is gone with the fixes.**

| Part | Parent main | With the fixes |
|---|---|---|
| A1, bug 12: fifth button on a partly watched movie | **empty**, 4 of 4 looks | "TMDB", 4 of 4 |
| A2, bug 5: one press reaches the season being shown | **0 of 12** | 12 of 12 |
| A3, bug 11: season shown when the show is opened again | **Season 1** with "Play S2 E2", 5 of 5 | Season 2, 5 of 5 |
| B, bug 10: 12417 typed on the remote, guide and player | **plays 1241**, 6 of 6 | plays 12417, 6 of 6 |
| C, bug 6: status requests in 150 s, standard account, one run | **13**, all refused | 3, all refused |
| D, bug 2: first movies shown, 2 of 12 groups silent, one run | **391 s** | 143 s |
| D: first load over | about 410 s, 2 groups left open | 161 s |
| D: next launch | movies at 6 s, but the refresh **ran 369 s** more | movies at 5 s, no movie refresh |
| E, bug 4: channels without a guide | **four-hour blocks named after the channel** | empty row with the channel's name |

A2 in detail, 3 of 3 each on parent main: Up from episode 1 goes to Play, Up from episode 3 to Season 3, Down from Trailer
to Season 2, Down from TMDB to Season 3.

**Parent pull request 217:** 17 cold starts over all parts (10 parent, 7 with the fixes), no crash while starting.
`starts.txt`, the first ten lines are the parent build.

## Limits
- C and D were run once per build. D times count from Test Connection and include about 20 s of set-up questions.
- D: with the fixes the first load asked the silent groups 2 times in all, parent main 6 times, and 6 more at the next launch.
- E shows the screen only. What is stored was not counted.
- A3: the episode was marked as watched from its menu, not played.
- Pages were opened and the menu held with taps. The presses that count in A2 and B were remote keys.
- **Not tried: part F (bug 1, background refresh).** It needs 6.5 hours of idle TV. A real server was not tried either.

## What went differently
- B needed three tries on parent main. In the guide the first OK only goes to the channel and the second one plays it. The
  first try pressed it once, and in the second the channel was already playing. Both are kept as `b-parent-try-*.txt`.
- C stopped once at "Who is this profile for?", which a standard account is asked. Answered with Standard and started again.
- D: the script did not know the line "left open" and waited on, so the parent text says "not ended in 700 s". The times above
  are from the log lines under it. The same words for the next launch with the fixes mean that no movie load began.
- `a-fixes.txt` says "Right 4 times" where it was 5. One press short, the parent picture has the focus on Trailer, next to
  the empty button.
- The movie file was packed from `clip.h264` with a script, since the laptop has no ffmpeg.
- The black area in the player pictures was there in every earlier test too. Cause unknown.
- `drive.py` uses the package `com.aeriotv.android`. **Never run it against this TV**, that is the owner's own app.

Afterwards the test app was removed, the owner's app was checked and is unchanged, and the TV was turned off.
