# Every channel refresh writes the whole saved list again (bug 39)

Logged 2026-12-29: https://github.com/jonzey231/AerioTV-Android/issues/283. The text was `issue-draft.md`.

Branch `ready/channel-list-changed-only` on the fork, cut from parent main 75b8ca52: `ChannelSnapshotDiff` and its use in `saveChannelsToCache`.
In EnhancedMain with [fork PR 158](https://github.com/nreeb/AerioTV-Android/pull/158).

**Made to happen on the parent's code, 2026-12-29**, TV emulator on the fork owner's computer (Android 16), `drive.py save`: 7,800 channels, Refresh
Playlist four times. A row written from scratch gets a new number, so the numbers in `channel_snapshot` tell. Channels written again:

| | Parent's code | With the fix |
|---|---|---|
| First refresh, nothing changed | 7,800 | 0 |
| Again, nothing changed | 7,800 | 0 |
| One channel added in the middle | 7,801 | 1 |
| That channel gone again | 7,800 | 0 |

`before.txt` and `after.txt` are the script's own output. Nobody else moves when a channel is added in the middle: positions have free room between them.

The parent's full unit tests pass on the branch in both flavors, with `ChannelSnapshotDiffTest`
([run 52451306440](https://github.com/nreeb/AerioTV-Android/actions/runs/52451306440)).

**Chromecast HD, Android 14, 2026-12-31** (TV test 7, `save`): the same numbers as in the table above on both builds.
Evidence: https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-7/save. Text to post: `comment-283-tv.md`.

**Not measured:** the time saved on a real TV. The fork owner's Sony took 4.7 s to write 7,799 channels before the fix (0.5.15-153, 2026-12-28).
**Other apps:** not checked.
