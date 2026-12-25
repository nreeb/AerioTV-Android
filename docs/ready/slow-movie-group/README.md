# One silent movie group holds up the whole movie library

Branch `ready/slow-movie-group`, one commit on parent main 75b8ca52. Logged 2026-12-25: [issue 251](https://github.com/jonzey231/AerioTV-Android/issues/251).

Phone emulator on the self-hosted runner, Android 14 (API 34), 2026-12-24, one run per build. A made-up
Dispatcharr with 12 movie groups of 300 titles: groups 1 and 2 take the request and never answer, the other 10
answer at once. The server is added, then the app is closed and opened three times. Full output: `before.txt`,
`after.txt`.

| | Parent main | With the fix |
|---|---|---|
| First load: first movie stored after | 364 s | 125 s |
| First load: finished after | 404 s | 160 s |
| Next launch: refresh ran for | 404 s | not needed |
| Launch after that | 405 s | not needed |
| Third launch | not needed | not needed |
| Requests to the silent groups, in all | 18 | 2 |

- On screen: two minutes into the next launch the Movies tab still shows the refresh spinner on parent main
  (`before-launch1-120s.png`), and not with the fix (`after-launch1-120s.png`).
- The delay has an end: after three failed refreshes parent main gives the groups up by itself.
- This is the worst case. The silent groups come first in the list, and away from the Movies tab groups load one
  at a time, so everything waits behind them. Later in the list they would delay the end, not the first movie.
- With the fix a silent group still costs one 60 s wait each.
- The price of the fix: a group that times out is tried again at the next scheduled refresh, not at the next
  launch. Titles already stored are kept.
- If no group gives any title, the fix shows "Couldn't load movies from Dispatcharr." and not an empty page. That
  case was not run. EnhancedMain has the older version of this fix without that message, and it also gives a group
  up on a connect timeout; both should be carried over.
- Full unit tests, both flavors: 0 failures with the fix, 0 without.
- **Chromecast HD, 2026-12-25** (TV test 4, by the laptop session; `tv-test-4` on the `ledger-evidence` branch; build with all fixes
  together): first movies after 391 s on parent main and 143 s with the fixes; at the next launch the refresh ran 369 s
  more, with the fixes not at all. One run per build. Text to post on the issue: `comment-251.md`.
- Not tried: a real Dispatcharr, a physical phone, or TV shows (same code, no slow series group made).
- Apple: no counterpart by reading the code, a failed group is set aside after one try and its titles kept.
  Roku: none, it loads a page at a time with a 15 to 30 s limit.
