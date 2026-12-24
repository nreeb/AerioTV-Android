# A live feed that goes silent and catches up is read as too slow (parent issue 240)

Branch `ready/bursty-feed-rate`, one commit on parent main 75b8ca52. Logged by the fork owner as issue 240.

## On a TV: the fault is real, less frozen time is not shown
Chromecast HD, Android 14, 2026-12-24, one play per build and channel, made-up feeds. Logs and notes: branch
`ledger-evidence`, folder `bursty-streams-tv`. Output: `tv-feeds.txt`.

- Channel 3 (silences of 4 to 10 s, keeps up overall): parent main measured 0.87, 0.81, 0.73 and 0.62, skipped its
  hold all four times and froze 4 times, 11 s in all. With the fix: 1 freeze, 9 s with its hold.
- Channel 2 (same feed): parent main measured 0.90, just on the limit, and held: 1 freeze, 9 s. With the fix 3
  freezes, 16 s. This play did not start equal: the fix had a start buffer learned by the other build.
- Channel 4 (truly too slow): skipped by both builds, as it should be.

## On the emulator: same picture
Phone emulator, Android 14 (API 34), 2026-12-24, the app freshly installed for each build, so nothing carried over.
Output: `before.txt`, `after.txt`.

| Feed | Parent main | With the fix |
|---|---|---|
| Silences, first play, 600 s | 4 freezes, 7 s in all, hold skipped 4 times | 1 freeze, 6 s |
| Silences, second play, 600 s | 2 freezes, 9 s in all, hold skipped once | 1 freeze, 9 s |
| Truly too slow, 180 s | 16 freezes, 48 s, skipped 15 times | 16 freezes, 49 s, skipped 15 times |

Times include the pause the hold adds. The app also crashed twice while starting in the run with the fix, the known
start-up crash (parent pull request 217), not this change.

## What the fix can and cannot do
After a freeze the feed catches up, so the player ends up with that much more in hand. Without the hold it pays for
the longest silence in several small freezes; with the hold it pays about the same in one pause early on. So expect
**fewer interruptions, not less time in all**. The other gain is the next time the channel is opened: the fix learns
a start buffer from such a feed and parent main does not. The price is a slower start on that channel.

Issue 240 should not claim less frozen time.

## Next
A repeat on the emulator, queued: a channel of its own for every pair of plays, so nothing carries over, three pairs per
build with the order swapped, and each channel opened a second time to see what was learned.
Not tried: a real provider's feed on parent code.
