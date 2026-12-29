# Top Shelf shows several cards for one series (Apple TV only)

Bug 37 (bug 30 until 2026-12-29). Branch `ready/top-shelf-one-card` on the Apple fork, cut from the parent's main 0b82d855, with its test. From P142 (closed).
Logged 2026-12-29 on the Apple app's own list: https://github.com/jonzey231/AerioTV/issues/173. The text was `issue-draft.md`.

It came out of bug 14 (issue 182, a series that leaves Continue Watching), but it is another fault: Apple does offer the next episode, 3 of 3 times on the
parent's code. So nothing about Apple goes on 182.

**Cause.** `TopShelfDataManager` lists every unfinished row, newest first, up to ten.

**Seen on the Apple TV simulator, 2026-12-28, run 52370148978**, 3 times on each version, all the same (`apple-tv.txt`):

| | Parent's main | With the fix |
|---|---|---|
| More than one card for the series with three started episodes | 3 of 3 | 0 of 3 |
| A card for a series where nothing was watched | 3 of 3 | 0 of 3 |
| The next episode after a finished one is offered | 3 of 3 | 3 of 3 |
| The movie is offered | 3 of 3 | 3 of 3 |

Progress was saved with the app's own code, and the list was read where the app hands it over. **Not seen:** the Apple TV home screen itself, or a real
Apple TV.

**EnhancedMain** of the Apple fork has the same rule file and the same call already.
