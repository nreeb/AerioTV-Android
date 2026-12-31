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

## Repeat with a new channel for every pair of plays
Same emulator, 2026-12-25, builds in the order parent, fix, fix, parent, parent. Each pair is one channel opened
twice for 310 s: first with nothing learned, then with what that build learned. Output: `repeat.txt`.

| | Parent main (6 plays) | With the fix (4 plays) |
|---|---|---|
| Freezes per play | 3, 2, 1, 2, 3, 1 (2.0 on average) | 1, 1, 1, 1 |
| Picture standing still per play | 5, 7, 7, 9, 6, 8 s (7.0 on average) | 7, 4, 9, 7 s (6.8 on average) |
| Hold skipped as too slow | 8 of 12 freezes | 0 of 4 |
| Learned a start buffer on the first play | 1 of 3 channels | 2 of 2 |

- Fewer freezes, the same time standing still. The first picture came after 5.4 to 8.7 s on parent main and 7.6 to
  10.4 s with the fix, too few plays to call the start slower.
- The sixth pair (the fix, Channel 8) did not run: the check did not scroll down to that channel.
- Parent main crashed once while starting, the known crash (217).

## What the fix can and cannot do
After a freeze the feed catches up, so the player ends up with that much more in hand. Without the hold it pays for
the longest silence in several small freezes; with the hold it pays about the same in one pause early on. So expect
**fewer interruptions, not less time in all**. The other gain is the next time the channel is opened: the fix learns
a start buffer from such a feed every time, parent main only when it held. That buffer has not been shown to help:
the silences here were longer than what it learned, so the first long one still froze the picture.

Issue 240 should not claim less frozen time.

Not tried: a real provider's feed on parent code.

## Follow-up: learning from silences that did not stop the picture
Seen on the fork owner's TV on 2026-12-26 (ledger, "Bursty-feed rate fix"). No code yet. By reading: a silence that does not stop the picture is no
longer than the video in hand, so a larger start buffer cannot help that play, only a later one that starts with less in hand. The check `learn`
does that: a channel with silences of 9 s is opened with 12 s of video in hand, then again with 4 s. It runs on parent main and on
`ready/bursty-feed-rate`, three channels each.

**Result, 2026-12-27** (run 52038185963, phone emulator, `learn.txt`). The same on both builds, 6 of 6 channels:

| | Parent main, 3 channels | `ready/bursty-feed-rate`, 3 channels |
|---|---|---|
| First play, 12 s in hand, 65 s | silences of about 9 s in the log, no freeze, nothing learned | the same |
| Next play, 4 s in hand: start buffer | 1.2 s, "learned 0 ms", 3 of 3 | the same, 3 of 3 |
| Frozen at the first silence | 4.6 to 4.9 s, 3 of 3 | 4.7 to 5.1 s, 3 of 3 |
| Learned from that freeze | 5.0 to 5.5 s | 5.1 to 5.2 s |
| Frozen in the slow spell | 1.8 to 2.4 s, 3 of 3 | 2.1 to 2.4 s, 3 of 3 |

**A second cause in the same log:** even the freeze teaches too little. The app learns at the moment the picture stops, when the silence has lasted 4 to 4.5 s
of its 9, so it keeps about 5 s, still less than the silence that comes next time. By reading, a third play would freeze again; not tried.

**Decision: it stands alone, not in `ready/bursty-feed-rate`.** That branch changes how a slow feed is told from a bursty one, and it neither causes nor
mends this. A fix would learn from the full length of each silence, stopped picture or not, with the 10 s cap and the 0.9 rule as they are. **The price:** such
a channel opens later. With 4 s in hand and a 10 s buffer that is about 6 s more at every opening, to save one freeze of about 5 s. **On hold since
2026-12-27, the fork owner's choice**, so there is no code. The feed is made up, and its slow spell would not be mended.

Apple: `apple-fix.patch`, commit b5fb5010 on the Apple parent's main, kept here because its test branch was deleted.

**Apple TV, 2026-12-31: not needed.** Simulator, tvOS 26.5, parent main `0b82d855` against the fix, 3 channels each, a first play of 245 s and a next play
of 155 s, plus one play each of a feed at 0.7 of real time ([run 52979761647](https://github.com/nreeb/AerioTV/actions/runs/52979761647),
[logs](https://github.com/nreeb/AerioTV/tree/ci-screenshots/evidence-bursty_feed/52979761647)). The run is red because the fault it looks for did not happen.

| | Parent | Fix |
|---|---|---|
| Bursty feed: held after a freeze / skipped as too slow | 15 / 0 | 19 / 0 |
| Bursty feed, first play: freezes and time standing still per play | 2.7, 12.5 s | 3.0, 10.8 s |
| Bursty feed, next play | 1.7, 10.7 s | 2.0, 14.0 s |
| Slow feed: skipped as too slow | 10 | 11 |
| Rate read at the freezes on the bursty feed, both builds | 1.00 to 1.01 | 1.00 to 1.01 |

Why: Android measured up to now, so the silence going on counted. Apple's 30 s end at the last segment that came in. `apple-rate.py` puts 24 other patterns
through both formulas: they agree in 22. The fix changes the answer only for silences of 6 to 10 s every 20 to 40 s followed by a very slow catch-up
(1.2 times real time), 9% and 13% of those freezes, by calculation and not seen in the app. The change stays in Apple EnhancedMain, where it does no harm that
was seen; it is not offered to the Apple parent. The text for the issue is `comment-240-apple.md`.
