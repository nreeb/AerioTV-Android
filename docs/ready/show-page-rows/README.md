# TV show page: Up and Down go to the season being shown

Patch `fix.patch`, one commit on parent main 75b8ca52 (branch `ready/show-page-rows` on the fork). Logged 2026-12-25: [issue 249](https://github.com/jonzey231/AerioTV-Android/issues/249). Backlog bug 5.

TV emulator on the self-hosted runner, Android 14 (API 34), 2026-12-25. A made-up show with 3 seasons of 10
episodes, Season 1 being shown. One press of Up or Down on the remote, 3 rounds, the page opened afresh each time.
Full output: `before.txt`, `after.txt`.

| Press | From | Parent main lands on | With the fix |
|---|---|---|---|
| Up | Episode 1 | **Play, past the seasons**, 3 of 3 | Season 1, 3 of 3 |
| Up | Episodes 2 to 5 | **Season 3**, 12 of 12 | Season 1, 12 of 12 |
| Down | Play | Season 1, 3 of 3 | Season 1, 3 of 3 |
| Down | Trailer | **Season 2**, 3 of 3 | Season 1, 3 of 3 |
| Down | TMDB | **Season 3**, 3 of 3 | Season 1, 3 of 3 |

In all the season being shown was reached 3 of 24 times on parent main, and 24 of 24 with the fix.

- On screen: `before-up-from-episode-1.png`, `before-up-from-episode-3.png`, `after-up-from-episode-3.png`.
- Cause: the page leaves Up and Down to the system, which goes to whatever is nearest on screen. The fix names the
  row above and below, and the pill of the season being shown.
- Landing on another season does not switch to it, OK does.
- The two builds ran in separate runs (51686379918 and 51705317763). The second run signs in with the remote instead
  of by touch; the presses that are counted are the same.
- Full unit tests, both flavors: 0 failures (1442 and 1439). No new test: focus needs a screen and the parent has no
  test library for that.
- **Chromecast HD, 2026-12-25** (TV test 4, by the laptop session; `tv-test-4` on the `ledger-evidence` branch; build with all fixes
  together): the season being shown is reached 0 of 12 times on parent main, 12 of 12 with the fixes. Text to post on the issue: `comment-249.md`.
- Not tried: a show with more seasons than fit on the screen, the cast row below.
- **Apple TV simulator, 2026-12-27** (fork `nreeb/AerioTV`, run 52138300297, tvOS 26.5, Xcode 26.6): the season being shown is reached 9 of 33 times on
  the Apple parent 0b82d855, 33 of 33 with `ready/show-page-rows` (c13d0bf). Season 3 shown was tried as well. The run is marked failed because 3 of 36 starts of
  each build stayed on the Home Screen, cause not looked into. Text to post: `comment-249-apple.md`.
- Roku has the same kind of fix on its fork (12), not checked on parent code.
- Up straight to Play from any column, and landing on the next episode to watch, are feature 8 and not part of this.
