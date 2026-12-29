# The artwork search reads the whole library for every 1,000 titles (bug 44)

Branch `ready/artwork-page-search` on the fork, cut from parent main 75b8ca52: `VodCatalogDao.artPage`.
In EnhancedMain with [fork PR 163](https://github.com/nreeb/AerioTV-Android/pull/163).

**Made to happen on the parent's code, 2026-12-29**, phone emulator (Android 14), `drive.py art`,
[run 52539982175](https://github.com/nreeb/AerioTV-Android/actions/runs/52539982175): 133,200 movies, a made-up TMDB key and no network, five starts
of the app. The time of the first page of 1,000 titles, from Android's own database timing:

| | Five starts | Middle |
|---|---|---|
| Parent's code | 542, 356, 310, 346, 548 ms | 356 ms |
| With the fix | 78, 159, 150, 192, 414 ms | 159 ms |

The times spread a lot, because the app does other work during a start. `before.txt` and `after.txt` are the script's own output. The one crash in
`before.txt` is the known one at the start of the app (parent issue 245), not this bug.

On the same made-up rows in SQLite on a computer, with nothing else running, a page went from 130 to 13 ms.

The parent's full unit tests pass on the branch in both flavors
([run 52533235163](https://github.com/nreeb/AerioTV-Android/actions/runs/52533235163)). They have no test for this change: it needs Robolectric, which
the parent's project does not use. The paging test, in `VodCatalogListIndexTest`, is in EnhancedMain only.

**Not measured:** a real TV with the fix. The fork owner's Sony took 6.9 to 60.5 s for single pages before it (0.5.15-156, 2026-12-29).
**Fork only:** the search does not start when the artwork store is full. The parent has no such stop. **Other apps:** not checked.
