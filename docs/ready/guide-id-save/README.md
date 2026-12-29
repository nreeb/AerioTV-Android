# Moving through the guide reads the whole stored guide for each renumbered program (bug 43)

Branch `ready/guide-id-save` on the fork, cut from parent main 75b8ca52: `EpgProgrammeDao.remapProgramId` and its use in `ProgramDetailResolver`.
In EnhancedMain with [fork PR 165](https://github.com/nreeb/AerioTV-Android/pull/165).

**Made to happen on the parent's code, 2026-12-29**, TV emulator on the fork owner's computer (Android 16), `drive.py remap`: 1,000 channels, 699,000
stored programs, Live TV Layout on Channel Preview. The server gives every program a new number while the app runs, as Dispatcharr does when it reads
a guide again; then Down past 12 programs. Android's own database timing of the saves:

| | Parent's code | With the fix |
|---|---|---|
| Saves | 12 | 12 |
| All together | 6,664 ms | 1 ms |
| The longest | 571 ms | 1 ms |
| Stored rows changed | 24 | 24 |

`before.txt` and `after.txt` are the script's own output, from two runs, because the test server first kept the new numbers of the run before.

The parent's full unit tests pass on the branch in both flavors
([run 52528060289](https://github.com/nreeb/AerioTV-Android/actions/runs/52528060289)). They have no test for this change: it needs Robolectric, which
the parent's project does not use. The test, `RemapProgramIdTest`, is in EnhancedMain only.

**Not measured:** a real TV with the fix. On the fork owner's Sony (Android 9, 7,900 channels) 16 saves in a row took about 3 s each before it,
49 s in all (2026-12-29). **Other apps:** not checked.
