# An unchanged M3U playlist is downloaded again (issue 242)

Android: `ready/m3u-unchanged-skip`, logged as issue 242; its numbers are in the issue and in the ledger. This folder holds the Apple part.

Apple: `ready/m3u-unchanged-skip` on the Apple fork, two commits (`21aef2d8`, `7835ae30`), cut from the parent's main 0b82d855, with its test.
Not posted yet: `comment-242-apple.md`.

**Seen on the Apple TV simulator, 2026-12-29 (UTC), run 52408615590**, 2 rounds on each version (`apple-tv.txt`). Three returns with the same list and one
with a changed list in each round:

| | Parent's main | With the fix |
|---|---|---|
| Same list downloaded again | 6 of 6, 11.0 MB | 0 of 6 |
| Changed list shown | 2 of 2 | 2 of 2 |

The first form of the fix was not enough (run 52358836794, 6 of 6 all the same): a guide older than 30 minutes, or none, starts a refresh of its own that
downloaded the list again. The second commit closes that.

**Not tried:** a real provider, a real Apple TV, an iPhone, a playlist with a guide.

**EnhancedMain** of the Apple fork has the first form (its PR 60). The second commit applies there unchanged and goes in with the next Apple pull request.
