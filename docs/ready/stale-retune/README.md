# A closed channel is started again by a waiting retry

Bug 16. Branch `ready/stale-retune` on the fork, cut from parent main 75b8ca52, two commits with a test. Part of A234 (closed). The parent's full
unit tests pass on it (run 51813357027, both flavors).

**What happens.** When Dispatcharr answers a channel with 429, the app shows a countdown with Retry and tries again when it is over. Closing the player does
not end the countdown, so the channel is asked for again with no player on screen.

| TV emulator, Android 14, made-up Dispatcharr, 45 s lockout, 2026-12-26, run 51861349532 | Parent's build | With the fix |
|---|---|---|
| Closed 8 to 9 s after picking the channel; asked for again when the 45 s are over | 3 of 3 | 0 of 3 |
| That stream still open 44 s after it started, when the check looked, with nothing on screen | 3 of 3 | 0 of 3 |

An earlier run (51839615511, 2026-12-25) had the same first line, 3 of 3 and 0 of 3, and did not look at the stream.

The player is really closed: the log has "TV mini close via hold-right" and the small player is gone. The parent then logs "pause over; retrying
once". All words: `before.txt`, `after.txt`.

**Not known:** how long the stream stays open after those 44 s. Issue text: `issue-draft.md`.

**Not tried:** the other waiting steps the branch guards (decoder retry, address probe, player rebuild), so nothing here shows a fault in those.
Picking another channel while one waits, a phone, a real TV: not tried either.

**Other apps.** Apple has a related one, bug 18. Roku: not checked.
