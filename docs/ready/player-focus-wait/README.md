# The remote waits 100 ms before it can use the player's controls

Patch `fix.patch`, one commit on parent main 75b8ca52 (branch `ready/player-focus-wait`, on the fork). Logged 2026-12-25: [issue 255](https://github.com/jonzey231/AerioTV-Android/issues/255). Backlog bug 8. It was one small part of A231 (declined), and is offered alone here.

When the player's controls show or hide, the code waits a fixed 100 ms before it moves the remote's focus. The fix moves
it on the first frame the target exists, and tries again for up to 12 frames.

**Chromecast HD, Android 14, 2026-12-24** (TV test 2, part 2). Release-like builds of parent main and of the fix, each
with one added log line (`measure-before.patch`, `measure-after.patch`). OK, then the controls hide by themselves. 20
rounds per build, in blocks of ten taking turns. Every time is in `tv-times.txt`.

| Until the focus has moved, middle (lowest to highest) | Parent main | With the fix |
|---|---|---|
| Controls show | 101.5 ms (100 to 108) | 7 ms (5 to 21) |
| Controls hide | 101 ms (100 to 112) | 14 ms (7 to 16) |

- Focus is on Pause in the one screenshot taken of each build.
- **It is a small thing.** 0.1 s on each opening and closing, seen in the log. Whether a person notices, or whether a key
  pressed inside the 100 ms goes to the wrong place, was not tried.
- **The emulator adds nothing here.** Runs 51717597903 and 51764270088 do not count: the steps pressed Back to close the
  controls, which opens the mini player instead. The one opening each that was right took 294 and 222 ms, and a busy
  emulator varies by more than the fix saves. The TV has the answer, so it is not run again.
- Full unit tests, both flavors: 0 failures (1442 and 1439). The change has no test of its own: it is Compose focus, and
  the parent has no test set-up for that.
- The same change is in the movie player, which was not timed.
- **Apple TV: not needed.** Simulator (Xcode 26, debug builds), 2026-12-28, run 52168542487 on the Apple fork, ten openings on each build (`apple-tv-times.txt`).
  Focus moved, middle value: controls open 62 ms on parent main, 60 ms with the change; controls hide 68 and 63 ms. Its 0.1 s wait
  (`PlaybackBottomChrome_tvOS.onAppear`) runs only when that row is first built and was opened by Select; later openings go through
  `.onChange(of: chromeState.isVisible)` in `MultiviewContainerView`, which has no wait (read). The Apple branch `ready/player-focus-wait` is not offered.
  One round of three: the script then stopped on its own mistake. Its marks inside the row were lost in the build, so the times rest on UIKit's focus reports alone.
  Text to post: `comment-255.md`.
- Roku: not checked.
