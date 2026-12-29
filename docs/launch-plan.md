# Launch work: a plan

Status, 2026-12-28: the fork owner chose to take turns first (step 3) with the log lines of step 1, both on
`feature/launch-queue`, then the changed-only channel list. Steps 4 and 5 and the rest of step 2 are not approved.
No step starts without the fork owner's yes and a ledger row.

Not on the queue yet: the first library sweep of an empty library, the DVR list, Dispatcharr Sync, the server probe
and the on-screen artwork passes. The movie and show refreshes still run beside each other. The pauses for playback stay,
now asked by the queue.

## Why

Aerio does most of its heavy work right after it opens, all at once, which is also when somebody
opens a channel. Until now each job got a pause of its own when it was caught slowing playback. That
leaves two problems: the next job is only found when it hurts, and paused work may never finish.

## What the fork owner's Sony TV did (Android 9, 2 GB; 7,800 channels, 127,500 movies, 33,300 shows)

From its logs of 2026-12-28, 0.5.15-145 and 0.5.15-147. One launch each, so these are not averages.

| Work after a launch | Took | Needed? |
|---|---|---|
| Download the channel list | 75 to 192 s with the store | The stored list was 12 and 107 minutes old at two launches. Always refreshing was chosen on purpose (GH #124) so that changes at the provider show |
| Store the channel list | 12 to 13 s of that | No: the list had not changed |
| Read the stored guide | 42 s, about 3 min at another launch; a channel was opened during both | Only the rows on screen at first |
| Download the guide and compare | about 75 s | 2,498 of 33,644 programmes were new |
| Read all movie titles | 49 s | No: same count as the saved list |
| Read all show titles | 4 to 14 s | The same |
| Read 60,000 artwork rows | not timed | Only what is on screen |
| Home screen row | reads 7,800 channels each time, 2 to 4 times in the first minutes | 6 are used |

Pausing alone starves work. Library refresh, groups left: shows 294 at 16:10 and 293 at 18:28 (TV
clock, which was reset in between), movies 418 at both, with channels playing much of that time. The guide's background refresh stood at day 1 of 31.

## The plan

Each step is a change of its own, measured before and after, and can be taken back alone.

1. **Measure first.** One log line for each job: name, start, end, whether a channel was playing.
   Then the same start on the TV, three times each: open Aerio, open the same channel after 60 s, watch 3 minutes.
   Counted: time to picture, stalls, incoming speed. Without this no later step can be judged.
2. **Do less.** Smallest changes, most gain.
   - Do not store a channel list that has not changed; only its age moves.
   - Do not download the channel list again when it is younger than a limit (to be chosen, 30 minutes proposed). Refresh by hand always does.
   - The home row reads its few channels, not all.
   - Read all titles only when the library changed.
3. **Take turns.** One queue for everything that starts by itself, one job at a time, in this order: what is on
   screen, channel list, guide, library, artwork, home row. A job joins the queue instead of having its own pause,
   and the pauses of PRs 15, 144, 150 and `fix/launch-jobs-wait` go away.
   **Use the idle time.** The queue also runs when Aerio is open with nothing playing, and when the TV is on standby
   with the network up. `PlaylistRefreshWorker` does the second already for channels and guide, every 6 hours, but not
   the library, and it gives up its turn when something plays. Android holds it in deep sleep (seen on the Chromecast HD,
   TV test 4), so standby alone is not enough. Not known: how the Sony behaves on standby.
   **Only what changed.** The guide and the library ask the server first today; the channel list does not, and is
   downloaded in full each time. Dispatcharr's channel rows carry no
   time of change (looked at on the owner's server, 2026-12-28), only a total. So: ask for the total at launch, which
   shows most added and removed channels; read the list in pages while idle to find renamed or moved ones; write only
   the rows that differ.
4. **Never starve.** A job that waited longer than its limit (channel list and guide 6 hours, library 24 hours, to be
   chosen) runs in small steps beside playback, and stops at once when the player's buffer gets short.
5. **Check it holds.** A test that fails when a new job starts by itself outside the queue.

Not in the plan: a refresh asked for by hand, a first load, and a change of Channel Profiles always run at once.

## Open

- Which of the three suspects slowed the video (bugs 32 and 33): step 1 answers it.
- Steps 2 to 4 for the parent: only what can be shown on its own code, as single bugs, by the ledger's process.
- Apple and Roku: not looked at.
