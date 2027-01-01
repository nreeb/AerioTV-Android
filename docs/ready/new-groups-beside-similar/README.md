# New groups next to similar ones, in Manual group order (feature 12)

Logged 2026-12-29: https://github.com/jonzey231/AerioTV-Android/issues/281. The text was `issue-draft.md`.

Branch `ready/new-groups-beside-similar` on the fork, on top of `ready/group-keeps-place` (bug 40), both cut from parent main 75b8ca52.
An option in Manage Groups, off unless chosen. The rule is `groupFamily`: the start of the name up to the first "|" or ":".

**Tried 2026-12-28**, TV emulator (Android 14), `drive.py similar`,
[run 52427683762](https://github.com/nreeb/AerioTV-Android/actions/runs/52427683762). There is nothing to compare with on the parent's code.
"Hockey | WHL" is new in the playlist:

| Option | Place of the new group, after a restart |
|---|---|
| Off | Bottom, 2 of 2 |
| On | Behind "Hockey \| AHL", the last Hockey group, 2 of 2 |

`after.txt` is the script's output, `off.png` the Groups panel with the option off, `after.png` Manage Groups with it on.

The parent's full unit tests pass on the branch in both flavors, with `NewGroupPlaceTest`
([run 52427683770](https://github.com/nreeb/AerioTV-Android/actions/runs/52427683770)).

**Chromecast HD, 2026-12-31** (TV test 7, `similar`): the same, 2 of 2 each (https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-7/similar).

**Not tried:** sync between two devices. **Other apps:** Apple, below. Roku: not built.

**Apple TV, 2027-01-01: works.** `ready/new-groups-beside-similar` on the Apple fork (`45722688`, on top of `ready/group-keeps-place`), Apple TV
simulator, tvOS 26.5, two rounds ([run 53054848739](https://github.com/nreeb/AerioTV/actions/runs/53054848739)): on, off, on again and after a restart
the new group was in the right place each time; the parent's code has it at the bottom. The first version failed 2 of 2
([run 53024413299](https://github.com/nreeb/AerioTV/actions/runs/53024413299)): opening Manage Groups sets the saved sort mode, which counted as a change and saved the order as
shown. Text for the issue: `comment-281-apple.md`. Not tried: a real Apple TV, an iPhone, sync between two devices.
