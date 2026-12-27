# The player goes back to an earlier channel after a refresh (issue 257)

Branch `ready/channel-jump-back`, cut from parent main 75b8ca52; `fix.patch` is its diff.
Seen once on parent main before, 2026-12, and in 0 of 2 runs with the fix (`ledger-evidence`, `pr-234`).
Check: `jump` in `.github/ledger/drive.py`.

**TV emulator, 2026-12-27** (run 52131684128): with a new list that is the same as the old one, the parent stayed on the new channel in 3 of 3
(`same-list-before.txt`), and so did the fix. By reading, the parent looks for its channel again only when something in the list has changed: `remember(channels)`
compares the contents. So the steps in issue 257 miss that the new list has to differ, for example in one channel name. 

**With a changed list, same day** (run 52156026920, 3 rounds each; `before.txt`, `after.txt`): the parent went back to channel 3 by itself 3 of 3 times,
2.7 to 4.4 s after the list was sent. With the fix 0 of 3. Text to post, with the correction to the steps: `comment-257.md`. Not tried: a real TV, a real server.
