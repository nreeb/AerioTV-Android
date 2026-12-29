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

**Not tried:** a real device. **Other apps:** Apple has the same fault and Roku seems to (both read, 2026-12-28), not built there.
