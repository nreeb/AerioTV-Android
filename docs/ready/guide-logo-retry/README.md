# A channel logo that failed once stays blank (bug 36)

Logged 2026-12-29: https://github.com/jonzey231/AerioTV-Android/issues/284. The text was `issue-draft.md`.

Branch `ready/guide-logo-retry` on the fork, cut from parent main 75b8ca52: `GuideLogoRetries` and its use in the guide's logo cache.
In EnhancedMain with [fork PR 153](https://github.com/nreeb/AerioTV-Android/pull/153).

**Made to happen on the parent's code, 2026-12-29**, TV emulator on the fork owner's computer (Android 16), `drive.py logos`. The logo server
refuses while the guide opens and is good again 15 s later. Three rounds, the same result each time:

| Logos on screen | Parent's code | With the fix |
|---|---|---|
| Server good again for 100 s, guide left alone | no | yes |
| After Settings and back to Live TV | no | yes |
| After the app was started again | yes | yes |

In those 100 s the parent's app asked for no logo, the fix for all 7 on screen. `before.txt` and `after.txt` are the script's own output,
`before.png` and `after.png` the guide after the 100 s in round 1 (the test logo is a pink picture).

The parent's full unit tests pass on the branch in both flavors, with the test for the new class
([run 52427683770](https://github.com/nreeb/AerioTV-Android/actions/runs/52427683770)).

**Chromecast HD, Android 14, 2026-12-31** (TV test 7, `logos`): the same as in the table above, 3 of 3 rounds on each build.
Evidence: https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-7/logos. Text to post: `comment-284-tv.md`.

**Not tried:** a server that is slow and does not refuse. The parent's closed issue 56, "Missing Channel logos for teamarr
channels", may be about something else; the issue text only mentions it. **Other apps:** Roku not checked.

**Apple TV, 2026-12-29** ([run 52617632170](https://github.com/nreeb/AerioTV/actions/runs/52617632170)). Apple branch `ready/guide-logo-retry`, Apple TV 4K
simulator, tvOS 26.5, three rounds. The guide was left alone after the logo server was good again: no logo after 100 s in 3 of 3 rounds on the parent's
code (0b82d855, 0 logos asked for again), all of them after 25 s in 3 of 3 with the fix (6 asked for). The check also wanted to leave the tab and come
back, but the test runner stood waiting for the app to be idle, so that part was not seen. The Apple change has no unit test of its own.
Numbers: `apple-tv.txt`. Text to post: `comment-284-apple.md`. Not tried: an iPhone, a real Apple TV.
