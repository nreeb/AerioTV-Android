# Manage Groups on a TV: a moved group is hidden

Bug 15. Branch `ready/group-move` on the fork, cut from parent main 75b8ca52, four commits. From A230 (closed).

| TV emulator, Android 14, 2026-12-25, run 51839615511, one run of three moves | Parent's build | With the fix |
|---|---|---|
| Group is Off after it is put down with OK | 3 of 3 | 0 of 3 |
| Group is gone from Groups | 3 of 3 | 0 of 3 |
| All Channels after the first move | at the bottom of Groups | at the top |

Pictures and all words: `before-*`, `after-*`. The first try (run 51823345153) stopped in the test script.

**Also in the branch, not shown by this check:** a row moved past the edge of the list is scrolled into view; All Channels has its checkbox in
Manual order.

**The last commit is another matter.** `aba8c7f5` makes All Channels keep channel-number order. The parent groups the channels there on purpose:
the comment in `DisplayChannels.kt` says so. That is a wish, not part of this bug, and needs its own request. It should leave this branch
before the branch is offered. This check did not show the difference: on the parent's build the moved group was hidden each time.

**Not tried:** a real TV; putting a group down with Back.

**Other apps.** Apple TV: a group being moved leaves the screen (read, `ready/group-move` there, not built). Roku: in R33.
