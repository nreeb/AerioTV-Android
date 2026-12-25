# The app keeps asking for channel status the account cannot read

Patch `fix.patch`, one commit on parent main 75b8ca52 (branch `ready/channel-status-refused`, on the fork). Logged 2026-12-25: [issue 254](https://github.com/jonzey231/AerioTV-Android/issues/254). Backlog bug 6.

Phone emulator on the self-hosted runner, Android 14 (API 34), 2026-12-25, run 51718110212. A made-up Dispatcharr that
allows channel status to administrators only, as the real one does. One channel played for 150 s, once per case.

| In 150 s | Parent main | With this fix |
|---|---|---|
| Standard account: status requests, all refused | **11** | **3** |
| Standard account: key checks (`/api/core/version/`) | 11 | 3 |
| Standard account: log warnings to enter a new key | 11 | 3 |
| Administrator: status requests, all answered | 28 | 29 |

- On the parent build a refused request went out every 10 to 15 s for as long as the channel played. With the fix they
  stopped after 36 s.
- The log warning is wrong: the key check right before it says the key is accepted (`before-log.txt`).
- Nothing shows on screen, and the picture played on in all four cases. The cost is needless requests and a log that
  sends you looking for a bad key.
- An administrator loses nothing: the fix counts refusals only, and an answer sets the count back to zero.
- The fix asks again for a new key and after the app is restarted.
- `before.txt` and `after.txt` say "key checks 0", because the script counted the wrong address. The numbers above are
  from the server's own request list.
- Full unit tests, both flavors: 0 failures (1445 and 1442). Three are new.
- **Chromecast HD, 2026-12-25** (TV test 4, by the laptop session; `tv-test-4` on the `ledger-evidence` branch; build with all fixes
  together): 13 refused requests in 150 s on parent main, 3 with the fixes, one run per build. Text to post on the issue: `comment-254.md`.
- Not tried: a physical phone, a real server, several channels in Multiview.
- Apple and Roku: not affected, by reading the parents' code. Apple asks for a channel's status only while switching
  streams or after a failure, and Roku only for administrators. Neither asks on a timer while a channel plays.
