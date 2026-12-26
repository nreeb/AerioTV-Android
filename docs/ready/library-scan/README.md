# Picking a group waits for the library read it replaced

Patch `fix.patch`, one commit on parent main 75b8ca52 (branch `ready/library-scan-stop`). Logged 2026-12-25: [issue 253](https://github.com/jonzey231/AerioTV-Android/issues/253). Backlog bug 3.

Phone emulator on the self-hosted runner, Android 14 (API 34), 2026-12-24. 133,200 movies, 11,100 in each of 12
groups. Time from the tap on Group 03 until the app shows it, 10 taps per case in two rounds, the builds taking
turns. Full output: `timings.txt`.

| | Group 03 alone | Group 03 one second after All |
|---|---|---|
| Parent main | 2.2 s (1.7 to 11.0) | **6.2 s** (5.2 to 8.5) |
| With the check between rows that EnhancedMain has | 2.6 s (1.9 to 3.1) | 3.7 s (3.2 to 4.2) |
| With this fix | 2.4 s (2.0 to 3.2) | **2.5 s** (1.9 to 3.0) |

Middle value, then lowest and highest.

- On screen: while it waits, Group 03 is marked as picked but the grid still holds the movies of the group before
  (`before-waiting.png`: titles that start with 02 are from Group 02).
- Cause: a new pick cancels the old read, but the database call does not notice and runs to its end, and the new
  read starts only then. The fix cancels the database call itself.
- The other order hardly shows it: small groups first, then All, was 6.0 s against 6.5 s on parent main
  (`first-order.txt`, 8 taps per case, one build).
- The 11.0 s on parent main was the first tap after the app was opened.
- The movies are 36 copies of 3,600 loaded ones, put straight into the app's database. The app read them as usual.
- Size matters. A library of a few thousand movies would not show this.
- Full unit tests, both flavors: 0 failures (1445 and 1442). Three are new, for the stop itself.
- **Chromecast HD, 2026-12-25** (TV test 3, by the laptop session; `tv-timings.txt`, `tv-before-waiting.png`), 5 tries per
  case, both builds freshly opened: Group 03 one second after All took **14.4 s** on parent main and **2.4 s** with the fix.
  By itself 3.0 and 3.1 s. In an earlier block, with the parent's app still open from loading the library, it was 3.8 s
  after All and 0.5 s alone; why is not known, so the two blocks are not mixed.
- Text to post on the issue: `comment-253.md`.
- Not tried: a physical phone, a real server, TV Shows (same code), or changing the sort (same path).
- Related: issue 239, the slow large library. A fix for 239 would shorten this wait too.
- EnhancedMain had the weaker check between rows (from `f96d9c4c`). It has this fix too since 2026-12-25, on the
  connection it keeps for library reads. Not timed there.
- Apple: same kind of wait by reading the code, since all reads share one queue. `fd5a138b` on the fork looks for the
  stop after every 256 results and was never offered. On a made-up table of 133,200 rows (SQLite on Linux, 2026-12-26, not the app) about two thirds of
  a read sorted by year or by date added pass before the first result, and a group under 256 titles never reaches the check. So the Apple branch
  `ready/library-scan-stop` has a second commit that stops the read inside SQLite, with a test. **Shown on the iPhone simulator, 2026-12-26,
  run 51997561949** (`apple-numbers.txt`), 10 tries per case: with 345,600 movies Group 03 just after All took 1.66 s on parent main and 0.96 s with the fix, by
  itself 1.02 and 0.96 s; sorted by newest year 0.92 and 0.43 s. Text to post: `comment-253-apple.md`. Apple TV was not run. The Apple fork's EnhancedMain still has the weaker check. Roku: none, it loads a page at a time.
- Merges clean with the other ready branches tried, except `ready/library-last-order` (239): both change the same query
  lines in `buildLibrary`. Whichever goes second needs a small rebase.
