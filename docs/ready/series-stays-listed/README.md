# A series leaves Continue Watching after an episode

Bug 14. **The parent already has it: open issue 182**, from another person, 2026-11-26. So no new issue: `comment-182.md` is for there.
Branch `ready/series-stays-listed`, cut from parent main 75b8ca52, two commits. From A207 (closed).

| TV emulator, Android 14, made-up Dispatcharr, 2026-12-25, run 51839615511, one run of two shows | Parent's build | With the fix |
|---|---|---|
| Part of S1 E1 watched: show is in Continue Watching | 2 of 2 | 2 of 2 |
| S1 E1 finished: show is gone | 2 of 2 | 0 of 2 |
| S1 E1 finished: S1 E2 is offered | 0 of 2 | 2 of 2 |

| Phone emulator, Android 14, 2026-12-26, run 51861349532, one run of two shows | Parent's build | With the fix |
|---|---|---|
| S1 E1 finished: show is gone | 2 of 2 | 0 of 2 |
| S1 E1 finished: S1 E2 is offered | 0 of 2 | 2 of 2 |

The phone runs had the start-up crash of issue 245, once on the parent's build and twice with this fix; the app was opened again and went on.
Words and pictures: `phone-*`.

Both builds saved S1 E2 at position 0, so only the choice of what to show differs. No crash at start on the TV. Pictures and all words: `before-*`, `after-*`.

**The TV home screen part (second commit) is not shown.** The Watch Next row was empty on both builds, also with a half watched episode, so
the emulator says nothing about it. It needs a real TV.

**Chromecast HD, Android 14, 2026-12-31** (TV test 7, `watchnext`): the same numbers as in the TV table above.
Evidence: https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-7/watchnext. Text to post: `comment-182-tv.md`.

**Not tried:** the home screen row on a real TV, and a real phone.

**Other apps.** Apple issue 104, "VOD continue watching additional episodes", is open and looks related; not tried. The Top Shelf part is
`ready/top-shelf-one-card` there, a fault of its own (`../top-shelf-one-card`). Roku: offers the next episode already (read).
