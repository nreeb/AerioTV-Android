# All Channels in channel-number order (feature request)

Branch `ready/all-channels-order` on the fork, cut from parent main 75b8ca52, one commit with 3 tests. From A230 (closed), split off
`ready/group-move` on 2026-12-25. EnhancedMain has it.

**What the parent does.** With the groups in Manual or A-Z order, All Channels shows the channels group by group in that order. This is on purpose: a
comment in `DisplayChannels.kt` says so. So it is a request, not a bug.

**Why change it.** A whole group can sit far from its numbers, and a channel then looks missing. That is how the fork owner came to it.

**The change.** All Channels always follows the chosen sort (number, name, favorites first). The group order arranges the groups only.
Somebody who likes All Channels group by group loses that. A setting would keep both; say so in the request.

**Seen on the TV emulator, 2026-12-26, run 51968392671**, Sports (9 and up) moved above News (1 to 8) in Manual order, app started 3 times on each build,
scrolled to the top (`before.txt`, `after.txt`, `before.png`, `after.png`):

| First channel of All Channels | Parent's build | With the change |
|---|---|---|
| Groups in the playlist's order | 1 | 1 |
| Sports moved above News | 9, 3 of 3 | 1, 3 of 3 |

The guide opens on Channel 1 in both, so on the parent's build the Sports channels are above the screen. Run 51954853053 had missed them for that reason.

**Unit tests.** Run 51853333537, 2026-12-25, parent's full unit tests on the branch by itself: 1445 (github) and 1442 (play),
0 failed, 20 skipped in each.

**Other apps.** Apple: seen on Apple main 0b82d855, Apple TV simulator, 2026-12-28 (run 52302522491): starts at Channel 02 after a move, 3 of 3; at Channel 01 with
the change, 3 of 3. `ready/all-channels-order` on the Apple fork, split off its `ready/group-move` the same day; in the Apple EnhancedMain. Text: `comment-273-apple.md`. Roku: not checked.
