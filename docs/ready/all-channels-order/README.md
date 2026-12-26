# All Channels in channel-number order (feature request)

Branch `ready/all-channels-order` on the fork, cut from parent main 75b8ca52, one commit with 3 tests. From A230 (closed), split off
`ready/group-move` on 2026-12-25. EnhancedMain has it.

**What the parent does.** With the groups in Manual or A-Z order, All Channels shows the channels group by group in that order. This is on purpose: a
comment in `DisplayChannels.kt` says so. So it is a request, not a bug.

**Why change it.** A whole group can sit far from its numbers, and a channel then looks missing. That is how the fork owner came to it.

**The change.** All Channels always follows the chosen sort (number, name, favorites first). The group order arranges the groups only.
Somebody who likes All Channels group by group loses that. A setting would keep both; say so in the request.

**Not shown yet.** Emulator run 51954853053, 2026-12-26, read Channel 1 first in both builds after Sports was moved above News, 3 starts each. The check
read the guide as it opened and did not scroll up, so a group above the screen would have been missed. It scrolls to the top now and is queued again.

**Unit tests.** Run 51853333537, 2026-12-25, parent's full unit tests on the branch by itself: 1445 (github) and 1442 (play),
0 failed, 20 skipped in each.

**Other apps.** Apple: P160 (closed) has the same change. Roku: not checked.
