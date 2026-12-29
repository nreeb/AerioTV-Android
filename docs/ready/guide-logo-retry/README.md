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

**Not tried:** a real device, or a server that is slow and does not refuse. The parent's closed issue 56, "Missing Channel logos for teamarr
channels", may be about something else; the issue text only mentions it. **Other apps:** not checked.
