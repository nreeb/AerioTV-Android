# Channel numbers above 9999 can be typed on the remote

Patch `fix.patch`, one commit on parent main 75b8ca52 (branch `ready/channel-number-digits` on the fork). Logged 2026-12-25: [issue 246](https://github.com/jonzey231/AerioTV-Android/issues/246). Backlog bug 10.

TV emulator on the self-hosted runner, Android 14 (API 34), 2026-12-24. A made-up M3U playlist with a channel 1241
and a channel 12417. The number is typed with the digit keys, then OK. "Plays" is the channel the app asked the
server for. Full output: `before.txt`, `after.txt`.

| Typed | Where | Parent main | With the fix |
|---|---|---|---|
| 12417 | Guide | **channel 1241**, 3 of 3 | channel 12417, 3 of 3 |
| 12417 | Player | **channel 1241**, 2 of 2 | channel 12417, 2 of 2 |
| 1241 | Guide | channel 1241, 3 of 3 | channel 1241, 3 of 3 |
| 1241 | Player | channel 1241, 2 of 2 | channel 1241, 2 of 2 |

- On screen: the number stops at 1241 (`before-typed-12417.png`, and `after-typed-12417.png` with the fix).
- Cause: `MAX_DIGITS = 4` in `ChannelNumberEntry.kt`. Further digits are dropped without a word. The fix allows 6.
- The first round in the player is left out for both builds. The channel did not change there, for either number.
  The app clears a typed number after 6 s, and the check most likely spent them on a screenshot before it pressed OK.
- Not reproduced: "No channel 1241", which should show when no channel has the first four digits. Read only.
- Full unit tests, both flavors: 0 failures (1445 and 1442). Three are new.
- **Chromecast HD, 2026-12-25** (TV test 4, by the laptop session; `tv-test-4` on the `ledger-evidence` branch; build with all fixes
  together): 12417 plays 1241 6 of 6 times on parent main, and 12417 6 of 6 with the fixes. Text to post on the issue: `comment-246.md`.
- Not tried: a real server, numbers with a decimal point.
- **Apple TV, 2026-12-27** (Apple TV 4K simulator, Xcode 26.6, run 52106576797 on the Apple fork, parent 0b82d855): keeps the last 4 digits,
  so 12417 went to 2417 and 13562 to 3562, 3 of 3 each; with the fix right, 3 of 3 each. 2417 and 7 are right on both. Typed by test code.
  Fix on the Apple fork, branch `ready/channel-number-digits`. Text to post: `comment-246-apple.md`. Roku has no typed channel numbers.
