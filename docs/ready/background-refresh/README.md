# Background refresh is put off while nothing is playing

Branch `ready/background-refresh-after-player`, one commit on parent main 75b8ca52. Logged 2026-12-25: [issue 250](https://github.com/jonzey231/AerioTV-Android/issues/250).

Phone emulator on the self-hosted runner, Android 14 (API 34), 2026-12-24, one made-up M3U playlist of 40
channels. The clock is moved on 6 hours and 5 minutes four times, and each time the system is told to run the
refresh job that is due. Same steps on both builds. Full output: `before.txt`, `after.txt`.

| Case | Refreshes due | Parent main ran | With the fix ran |
|---|---|---|---|
| App opened, nothing played, Home pressed | 4 | 0 | 4 |
| Channel watched, player closed, Home pressed | 4 | 0 | 4 |
| Channel still playing (must be put off) | 4 | not run | 0 |

- Reopening after that day: parent main shows the old channel names first (`before-reopened-1-at-once.png`),
  then the new ones (`before-reopened-2-later.png`). With the fix the new ones are there at once
  (`after-reopened-1-at-once.png`).
- Control, app process killed by the system: parent main then refreshes. It was not a clean control here: the
  first kill did not take and one refresh is missing from the log, so 2 of 4 ran. On an Android 16 emulator
  on 2026-12-23 it was 4 of 4, and the first two cases were 0 of 4 there too.
- "Background refresh threw ... Job was cancelled" in the killed case, on both builds, is followed by a refresh
  that worked two seconds later. Not looked into.
- Full unit tests, both flavors: 0 failures with the fix, 0 without.
- The issue says it is being tested on a real TV. It is not yet: that needs 6.5 hours of idle TV.
- Not tried: a TV, a physical phone, or waiting a real 6 hours.
- Apple and Roku: no counterpart, by reading their code. Neither has a background playlist refresh.
