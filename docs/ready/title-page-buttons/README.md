# The last button on the TV title page is an empty shape

Patch `fix.patch`, one commit on parent main 75b8ca52 (branch `ready/title-page-buttons`, on the fork). Logged 2026-12-25: [issue 247](https://github.com/jonzey231/AerioTV-Android/issues/247). Backlog bug 12.

TV emulator on the self-hosted runner, Android 14 (API 34), 1920x1080, 2026-12-25, run 51723985478. A made-up movie
with two versions, a trailer and a TMDB number, played for a minute and opened again. Each build was looked at three
times: before playing, partly watched, and after the app was opened again.

| Partly watched movie | Parent main | With this fix |
|---|---|---|
| Fifth button | **empty, no icon or words**, 100 px wide | "TMDB", 156 px wide |
| Seen | 2 of 2 times | 2 of 2 times |

- `before.png` and `after.png`: the remote is on that button.
- Before playing there are four buttons and they fit on both builds, so the fault needs a movie that was started.
- Cause: the buttons share a line of 480 dp and need about 530. Next to it more than half the screen is empty.
- The fix gives the buttons the full width and lets them go on to a second line. The text above keeps its width.
- By reading: a longer version name takes more room, so Trailer would lose its words too. Not shown: the version I picked
  was back to Auto after the app was opened again.
- Not shown either: the second line, since five buttons fit on one with the full width.
- Full unit tests, both flavors: 0 failures (1442 and 1439). No new test, it is layout only.
- **Chromecast HD, 2026-12-25** (TV test 4, by the laptop session; `tv-test-4` on the `ledger-evidence` branch; build with all fixes
  together): the fifth button is empty 4 of 4 times on parent main, 0 of 4 with the fixes. Text to post on the issue: `comment-247.md`.
- Not tried: a real server, larger text.
- Apple TV: not affected. Its button text is never squeezed (`fixedSize`), so a long row runs past the 960 pt text column
  into the empty half of the page (read 2026-12-25, not measured). Roku has none of these buttons (read).
