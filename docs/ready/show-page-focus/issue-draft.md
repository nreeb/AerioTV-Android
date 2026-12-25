<!-- Draft for the parent's feature form. Not logged. Offer after the bug in docs/ready/show-page-rows. -->
**Title:** [Feature]: On a TV show page, Down goes to the next episode to watch

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV, Dispatcharr playlist

**Detailed Description**

**Problem / use case:** Going down to the episodes lands on whichever card is below, usually the first ones. Halfway
through a season that means moving right past everything already watched, each time.

**Proposed solution:** Down goes to the episode after the one watched last, or to that one if it is unfinished. Up from
the seasons goes to Play, and up from the cast returns to the episode that was left.

**Alternatives considered:** Play already starts the next episode. This is for picking it from the row, to read about it
or to choose the one after.

**What I saw:** On an Android TV emulator with episode 6 watched, Down reached episode 7 in 0 of 9 tries on 0.5.15 and
in 9 of 9 with the change. Up came back to Play in 6 of 9 and then 9 of 9.

**Additional context:** It builds on the fixes for issues 248 and 249, so it only makes sense after those. I have it ready with tests if you want it.

On a Chromecast HD the numbers were the same: Down 0 of 9 and then 9 of 9, Up 6 of 9 and then 9 of 9. With the change, Down also reached an unfinished episode in 3 of 3, and Up from the cast went back to the same episode in 4 of 4.

**Not tried:** the unfinished episode and Up from the cast on 0.5.15.

**Apple and Roku:** Apple TV and Roku need the same. I have a version for each.

![Down lands on episode 7](https://raw.githubusercontent.com/nreeb/AerioTV-Android/6eadeef1/docs/ready/show-page-focus/after-down.png)
