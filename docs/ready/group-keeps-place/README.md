# A group without channels loses its place in Manual order (bug 40)

Logged 2026-12-29: https://github.com/jonzey231/AerioTV-Android/issues/280. The text was `issue-draft.md`.

Branch `ready/group-keeps-place` on the fork, cut from parent main 75b8ca52: `keepAbsentGroups` and its call in `setGroupOrder`.

**Made to happen on the parent's code, 2026-12-28**, TV emulator (Android 14), `drive.py gone`,
[run 52427683762](https://github.com/nreeb/AerioTV-Android/actions/runs/52427683762). A group has no channels in the playlist for one refresh,
another group is moved up one place, then the channels come back. Three rounds, a different group each time:

| | Parent's code | With the fix |
|---|---|---|
| Came back at the bottom | 3 of 3 | 0 of 3 |
| Came back where it was | 0 of 3 | 3 of 3 |

`before.txt` and `after.txt` are the script's own output, `before.png` and `after.png` the Groups panel after round 1. In both builds a moved group
was sometimes Off after it was put down. That is issue 270, and the script turned it On again.

The parent's full unit tests pass on the branch in both flavors, with `GroupOrderTest` for the new function
([run 52427683770](https://github.com/nreeb/AerioTV-Android/actions/runs/52427683770)).

**Apple TV, 2026-12-29** ([run 52601648911](https://github.com/nreeb/AerioTV/actions/runs/52601648911)). Apple branch `ready/group-keeps-place`, Apple TV
4K simulator, tvOS 26.5, a made-up M3U with six groups, three rounds with a new install each. The group came back at the bottom 3 of 3 times on the
parent's code (0b82d855) and at its place 3 of 3 with the fix. Numbers: `apple-tv.txt`. Text to post: `comment-280-apple.md`.

**Chromecast HD, 2026-12-31** (TV test 7, `gone`): the same, at the bottom 3 of 3 times on the parent, 0 of 3 with the fix (https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-7/gone).

**Not tried:** a real Android phone, an iPhone, a Dispatcharr server on Apple. **Other apps:** Roku seems to have the same fault (read, 2026-12-28), not built there.
