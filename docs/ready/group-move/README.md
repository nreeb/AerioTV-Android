# Manage Groups on a TV: a moved group is hidden

Bug 15. Branch `ready/group-move` on the fork, cut from parent main 75b8ca52, three commits. From A230 (closed).

**On hold since 2026-12-26.** The script pressed keys with `input keyevent`, whose down and up come in the same instant. In run 51861349532 a group
put down with Back was Off on the parent's build too, which the cause in the draft does not explain. The release of the press that picks a group up
may be what turned it Off. The check is repeated with keys held as a hand holds them, two groups put down with OK and two with Back. Until then the
"Off" lines below show that a group ends up hidden, not why or how often it does for a person.

| TV emulator, Android 14, 2026-12-25, run 51839615511, one run of three moves | Parent's build | With the fix |
|---|---|---|
| Group is Off after it is put down with OK | 3 of 3 | 0 of 3 |
| Group is gone from Groups | 3 of 3 | 0 of 3 |
| All Channels after the first move | at the bottom of Groups | at the top |

Pictures and all words: `before-*`, `after-*`. The first try (run 51823345153) stopped in the test script.

**Also in the branch, not shown by this check:** a row moved past the edge of the list is scrolled into view; All Channels has its checkbox in
Manual order.

**The order of All Channels** is no longer here. It is the parent's own choice, so it has a branch and a request of its own:
`docs/ready/all-channels-order` (split off on 2026-12-25, at the fork owner's wish). The check above ran with both changes in the build; the one
that left only touches the order of the channels on the guide.

**Unit tests.** Run 51853333537, 2026-12-25, parent's full unit tests on the branch by itself: 1449 (github) and 1446 (play), 0 failed, 20 skipped in each.

**Not tried:** a real TV; putting a group down with Back.

**Other apps.** Apple TV: a group being moved leaves the screen (read, `ready/group-move` there, not built). Roku: in R33.
