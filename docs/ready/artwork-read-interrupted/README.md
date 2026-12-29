# An interrupted read of the saved artwork counts as finished (bug 34)

Logged 2026-12-29: https://github.com/jonzey231/AerioTV-Android/issues/285. The text was `issue-draft.md`.

Branch `ready/artwork-read-interrupted` on the fork, cut from parent main 75b8ca52. Two lines in `TmdbArtCache.loadIfNeeded`.

**Shown in a test of the parent's own class, 2026-12-28, not by steps in the app.** `ArtReadInterruptedTest.kt` here cancels a
read of the saved artwork, as `enrich` does with the pass before, and then asks for the artwork again:

| | Parent's code | With the fix |
|---|---|---|
| Times the saved artwork was read | 1 | 2 |
| The saved poster is there afterwards | no | yes |

The test is not in the branch: the parent's unit tests have no Android stubs, so it needs `returnDefaultValues` switched on.

**Seen for real** once, in the log of the fork owner's Sony on the fork's own build (0.5.15-145). What was on screen was not looked at.

**Not tried:** the app itself. It needs a TMDB key, saved artwork, and a library that is published again during the read.

**Other apps:** Apple reads the file in one go, so it cannot be interrupted (read, 2026-12-28). Roku: not checked.
