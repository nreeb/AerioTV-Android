# Guide filler is stored for channels that have no guide

Patch `fix.patch`, one commit on parent main 75b8ca52 (branch `ready/guide-filler`, on the fork), without the limits and
estimates that are also in A226. Logged 2026-12-25: [issue 252](https://github.com/jonzey231/AerioTV-Android/issues/252). Backlog bug 4.

For a channel without a guide, Dispatcharr makes up six four-hour programs a day, named after the channel. The app
stores them like real ones.

Phone emulator on the self-hosted runner, Android 14 (API 34), 2026-12-25, run 51718110212, once per case. Made-up
Dispatcharr with 3,000 channels, 2,000 of them without a guide.

| Filler programs stored | |
|---|---|
| Parent main, new install | 252,000 and still growing, then **264,000** after the second start |
| This fix installed over that | **0**. All 264,000 removed, in 245 s in the background |
| This fix, new install | **0** |

- **Space:** the database file went from 331 to 232 MB while the filler was removed, so 264,000 of them took about
  100 MB, or 0.4 KB each. On the fork owner's TV with 7,891 channels it was 862 MB in all (2026-12-14, a fork build).
- **Do not compare the totals or file sizes in the text files between builds.** Real programs were still loading when
  the 15 minutes ran out, and each case got a different distance.
- While removing, the database's log file grew to 57 MB at most, and removing stops below 300 MB of free space.
- Full unit tests, both flavors: 0 failures (1446 and 1443).
- **What it looks like** (TV emulator, run 51764270088, 20 channels, the first 4 with a guide): `before-guide.png` shows
  four-hour blocks with the made-up text on channel 5 and below. `after-guide.png` shows an empty row with the channel's
  name, which the app draws itself. Holding OK on such a row was not tried.
- **Chromecast HD, 2026-12-25** (TV test 4, by the laptop session; `tv-test-4` on the `ledger-evidence` branch; build with all fixes
  together): four-hour blocks named after the channel on parent main, an empty row with its name with the fixes. The screen
  only, stored programs were not counted. Text to post on the issue: `comment-252.md`.
- Not tried: a physical phone, a real server, start-up time with and without the filler.
- **Apple, 2026-12-26: the same fault, and the fix works** (Apple fork, branch `ready/guide-filler`, cut from Apple parent main 0b82d855; Apple evidence
  run 51957143935, Xcode 27.3, simulators). 1,000 made-up channels, 750 without a guide, counted in the app's database (`apple-numbers.txt`): iPhone
  5,250 and 20,250 made-up programs stored on the parent's code in two rounds, Apple TV 20,250 in one; 0 with the fix installed over it and 0 on a new
  install, every time. The pictures of the new installs show the app's sync question, not the guide. Not tried: a real Apple device, a real server.
  Posted on the issue by the fork owner, 2026-12-26: `comment-252-apple.md`.
- Roku: not checked.
