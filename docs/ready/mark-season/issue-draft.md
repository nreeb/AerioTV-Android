<!-- Draft for the parent's feature form. Not logged. The fork owner decides when. -->
**Title:** [Feature]: Mark a whole season as watched

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android phone and Android TV, Dispatcharr playlist

**Detailed Description**

**Problem / use case:** After watching a show somewhere else, every episode has to be marked by hand. On a phone there
is no way to mark one at all.

**Proposed solution:** Hold a season to mark all of it as watched or unwatched. Unwatched asks first, since it clears
where every episode was left off. For a show with one season the choice is in the episode menu, which phones would get
too, as on iPhone.

**Alternatives considered:** A button on the page. Holding matches how an episode is marked today and takes no room.

**Additional context:** Play then goes on with the next season, and a marked season counts as one title in Continue
Watching. I have the Android part ready with tests if you want it.

**Testing:** Phone and TV emulators: marking, unmarking with its question, Cancel, opening the app again and a show with one season all worked. Not tried on a real device.

**Apple and Roku:** Both need the same. I have it for Apple and Roku on my forks, not yet as a change of its own.

![The menu on a held season](https://raw.githubusercontent.com/nreeb/AerioTV-Android/6eadeef1/docs/ready/mark-season/tv-menu.png)
