# An expired start wait comes back whole with the next short gap (bug 31)

Logged 2026-12-29: https://github.com/jonzey231/AerioTV-Android/issues/279. The text was `issue-draft.md`.

Branch `ready/start-wait-expired` on the fork, cut from parent main 75b8ca52. One statement in `AerioExoPlayerHolder.learnStartBuffer`.

**Made to happen on the parent's code, 2026-12-28**, phone emulator (Android 14), `drive.py relearn`, [run 52427683762](https://github.com/nreeb/AerioTV-Android/actions/runs/52427683762).
A channel goes silent for 9 s and the app learns a longer start for it. 40 minutes later that has expired. Then one silence of 3 s.
Three rounds, a channel of its own for each:

| | Parent's code | With the fix |
|---|---|---|
| Start buffer learned from the 9 s silence | 5.1, 4.7, 4.7 s | 5.1, 4.8, 4.8 s |
| Start buffer 40 minutes later | 1.2 s (expired) | 1.2 s (expired) |
| Start buffer after the 3 s silence | 5.1, 4.7, 4.7 s | 2.9, 2.7, 2.9 s |
| Press to the video moving, the start after that | 3.3, 2.9, 3.0 s | 2.1, 2.5, 1.9 s |

The last row is `ready=` in the app's `[TUNE]` line, which is in the logs of the run and not in the texts here. `press->firstFrame` does not
show the wait: the first frame is drawn while the player still waits.

`before-relearn.txt` and `after-relearn.txt` are the script's own output. The parent's full unit tests pass on the branch in both flavors
([run 52427683770](https://github.com/nreeb/AerioTV-Android/actions/runs/52427683770)); there is no unit test for the change itself.

**Not a fault:** the 30 minutes start again each time the channel is opened. The parent's comments say that this is meant.

**Chromecast HD, 2027-01-01**, one round on each build, parent main da8ce45f, with a real wait of 40 minutes: the wait goes 6.4, 1.2 and back to 6.4 s on the parent, and
6.1, 1.2 and 3.5 s with the fix. The start after the short silence is ready after 4.6 s against 1.8 s. Evidence: `tv-test-7/relearn` on `ledger-evidence`. Comment to post: `comment-279-tv.md`.

**Not tried:** a real channel, and a wait of the full 10 s.

**Other apps:** Apple forgets an expired value (read, 2026-12-28). Roku has no such wait (read).
