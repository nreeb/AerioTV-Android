# Catch-up History, and what Guide Days needs

Issue 259. Two branches on the fork, the second on top of the first: `ready/catchup-history` (the setting) and
`ready/guide-days-size` (sizes beside Guide Days, and lowering it gives the space back). `change.patch` is both.

**Tested so far:** the parent's full unit tests on both branches, 0 failed.

**Emulator, phone, Android 14, 2026-12-25, run 51839615511, one run of this build** (the parent has no such setting). The made-up server has 200 channels,
24 programs a day each, 14 days back and ahead; every other channel has 14 days of catch-up. Counted in the app's own database:

| Step | Past programs | To come | Database |
|---|---|---|---|
| As it comes, All | 67400 | 72400 | 56 MB |
| Catch-up History 3 Days | 14600 | 72400 | 34 MB |
| The app opened again | 14600 | 72400 | 34 MB |
| Guide Days 3 Days, saved | 14600 | 72400 | 34 MB |
| Catch-up History 14 Days, the app opened again | 14600 | 19600 | 14 MB |

- Guide Days gives its space back at the next start, not when it is saved. That is how the branch does it: the removal runs once after the guide is drawn.
- The older days were not back about 90 s after going to 14 Days. By the code a later refresh fetches them, since their days are forgotten too. Not seen.
- The estimate for 3 Days was "about 20 MB" and the database then held 14 MB with 3 days of both.
- The app crashed 3 times while starting. That is issue 245, which the parent's build has too, and not this change.

All words: `phone.txt`. `comment-259.md` is for the issue, not posted.

**TV emulator, Android 14, 2026-12-26, run 51861349532, one run, no crash** (`tv-after.txt`, `tv-setting.png`):

| | Past programs | To come | Database |
|---|---|---|---|
| All, as it comes | 67400 | 72400 | 55 MB |
| Catch-up History 3 Days | 14600 | 72400 | 34 MB |
| The app opened again | 15000 | 72000 | 34 MB |
| Guide Days 3 Days, saved | 14800 | 72200 | 34 MB |
| Catch-up History 14 Days, the app opened again | 14800 | 23400 | 16 MB |

An earlier try stopped, because the emulator put its own "Set up Google TV" window over the app.

**Seen:** on a TV the choices are in the page and the line under the setting's name, "Past programs kept on this device. Older ones are
removed.", is not drawn there.

**Chromecast HD, Android 14, 2026-12-31** (TV test 7, `history`, one run, no crash): 58 MB as it comes, 34 with Catch-up History at 3 Days, 15 with Guide Days
at 3 Days as well. Evidence: https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-7/history. Text to post: `comment-259-tv.md`.

**Apple TV, 2026-12-29** ([run 52570077912](https://github.com/nreeb/AerioTV/actions/runs/52570077912), one round). Apple branches `ready/catchup-history` and
`ready/guide-days-size`, Apple TV 4K simulator, tvOS 26.5, a made-up Dispatcharr server with 100 channels. The settings were chosen with the remote. After the
next start:

| | Past programs | To come | Stored guide |
|---|---|---|---|
| All, as it comes | 18000 | 31700 | 11.6 MB |
| Catch-up History 3 Days | 4800 | 31700 | 12.8 MB |
| Guide Days 3 Days as well | 4800 | 7700 | 10.9 MB |

- The programs go, the file does not get smaller. Space given back was not seen on Apple.
- The older days were put into the store by the script, because the app does not keep them now (bug 42). Without that fix this setting has little to limit there.
- With 3 Days chosen, a new install asked for no day beyond the limit. The first Apple version asked for 12 of them and threw them away; `92ed3186` ends that.
- Numbers: `apple-tv.txt`. Text to post: `comment-259-apple.md`. Not tried: an iPhone, a real Apple TV, a real server.
