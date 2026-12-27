# A TV show opens on the season being watched

Patch `fix.patch`, one commit on parent main 75b8ca52 (branch `ready/show-season-on-reopen` on the fork). Logged 2026-12-25: [issue 248](https://github.com/jonzey231/AerioTV-Android/issues/248). Backlog bug 11.

TV emulator on the self-hosted runner, Android 14 (API 34), 2026-12-25. A made-up Dispatcharr show with 3 seasons
of 10 episodes. Season 2 episode 1 is marked as watched with a long press, so episode 2 is next. Then the show is
opened after a restart of the app and twice more, 4 rounds. Full output: `before.txt`, `after.txt`.

| Opened | Play button | Season shown, parent main | Season shown, with the fix |
|---|---|---|---|
| First time after a restart | Play S2 E2 | **Season 1**, 4 of 4 | Season 2, 4 of 4 |
| Again in the same session | Play S2 E2 | **Season 1**, 8 of 8 | Season 2, 8 of 8 |

- On screen: `before-opened.png`, `after-opened.png`.
- Cause, by reading: the page picks its season once, from the first episode to watch it is told. The watch history
  starts out empty, so that is season 1, and it is not corrected when the history arrives. The fix lets the season
  follow the history until one is picked by hand.
- By reading, only the second opening looked certain to fail. It failed after a restart too. The made-up server
  answers at once, so on a slow server the first opening may come out right. Not tried.
- Full unit tests, both flavors: 0 failures (1445 and 1442). Three are new.
- **Chromecast HD, 2026-12-25** (TV test 4, by the laptop session; `tv-test-4` on the `ledger-evidence` branch; build with all fixes
  together): Season 1 shown 5 of 5 times on parent main, Season 2 5 of 5 with the fixes. Text to post on the issue: `comment-248.md`.
- Not tried: a phone (same page, same code), a real server, an episode that was really played.
- Goes together with bug 5 without conflict (`docs/ready/show-page-rows`). In EnhancedMain it came with feature 8.
- Apple, by reading the parent's code: the Apple TV app sets the season again when the episodes appear, so it should
  not have this. The iPhone app always starts on the first season. **Seen on an iPhone simulator,
  2026-12-27** (`apple-numbers.txt`, run 52009245649): season 1, 12 of 12 times; with the fix season 2, 12 of 12. Comment: `comment-248-apple.md`. Roku: no season picker found.
