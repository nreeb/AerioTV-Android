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

**Additional context:** It builds on the fix that makes Up and Down stop at the season row. Apple TV and Roku would need
the same. I have it ready with tests if you want it.
