# Manage Groups on a TV: a moved group is hidden

Bug 15. Branch `ready/group-move` on the fork, cut from parent main 75b8ca52, three commits. From A230 (closed).

**Checked again with keys held as a hand holds them, 2026-12-26, run 51954853053** (TV emulator, Android 14; `before.txt`, `after.txt`, pictures of
the first move). Four groups, each On before its move; OK held for 0.9 s or a little longer, with key repeats:

| | Parent's build | With the fix |
|---|---|---|
| Holds of OK that picked the group up | 4 of 10; 4 others turned it Off, 2 did nothing | 4 of 4 |
| Off after it was put down with OK | 2 of 2 | 0 of 2 |
| Off after it was put down with Back | 1 of 2 | 0 of 2 |
| Gone from Groups | 3 of 4 | 0 of 4 |

**Cause, from reading the code.** While OK is held every key repeat starts or ends the move, and each event acts on what the row last drew, so the result
depends on when the key is let go. The release can switch the group Off while it says Moving, which fits the one that was Off after Back. After a
put-down with OK, the release of that press switches it Off.

**The first check** pressed keys with `input keyevent`, down and up in the same instant:

| TV emulator, Android 14, 2026-12-25, run 51839615511, one run of three moves | Parent's build | With the fix |
|---|---|---|
| Group is Off after it is put down with OK | 3 of 3 | 0 of 3 |
| Group is gone from Groups | 3 of 3 | 0 of 3 |
| All Channels after the first move | at the bottom of Groups | at the top |

The first try (run 51823345153) stopped in the test script.

**Also in the branch, not shown by this check:** a row moved past the edge of the list is scrolled into view; All Channels has its checkbox in
Manual order.

**The order of All Channels** is no longer here. It is the parent's own choice, so it has a branch and a request of its own:
`docs/ready/all-channels-order` (split off on 2026-12-25, at the fork owner's wish). The check above ran with both changes in the build; the one
that left only touches the order of the channels on the guide.

**Unit tests.** Run 51853333537, 2026-12-25, parent's full unit tests on the branch by itself: 1449 (github) and 1446 (play), 0 failed, 20 skipped in each.

**Not tried:** a real TV.

**Other apps.** Apple TV: a group being moved leaves the panel, seen on Apple main 0b82d855, simulator, 2026-12-28 (run 52302522491):
out of view after 45 of 72 presses, 3 rounds; 0 of 72 with `ready/group-move`. The fix is in the Apple EnhancedMain. Text: `comment-270-apple.md`. Roku: in R33.
