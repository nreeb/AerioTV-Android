# watchnext (issue 182): does a series stay in Continue Watching after an episode

Real Chromecast HD, Android 14, 2026-12-31, 14:57 to 15:53 US Mountain. Debuggable builds from run 52963617431 (parent main da8ce45f, and the same with only the fix),
scripts of `ledger/tv-test-7`. A made-up Dispatcharr. Two shows on each build: about a minute of S1 E1, then the rest until it counted as finished.

| | Parent | With the fix |
|---|---|---|
| Part of S1 E1 watched: the show is in Continue Watching | 2 of 2 | 2 of 2 |
| S1 E1 finished: the show is gone | 2 of 2 | 0 of 2 |
| S1 E1 finished: S1 E2 is offered, with Play | 0 of 2 | 2 of 2 |

- **The fault of issue 182 happens on a real TV and is gone with the fix.** The same as on the emulator. Both builds saved S1 E2 at position 0.
- Not checked: the row on the TV's own home screen, which has the owner's shows in it (group C). The script's question to that list came back empty on both builds.
- `*-playing.png` is black or a test picture: pictures of this TV do not show its video. On the parent's build Show 2 had to be opened three times before its episode was finished; the cause was not looked into.
- No crash while starting. The owner's app was the same before and after, and the test app was removed.
