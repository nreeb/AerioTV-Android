# Roku: the whole guide file is downloaded again and again

Bug 28. Branch `ready/guide-one-download` on the Roku fork, cut from the parent's `dev` a8a00f8, one commit with tests. Not logged. Test for a Roku: `roku-test.md`.

**Cause, from the parent's code.** The guide is loaded in blocks of three hours. A playlist of the M3U or Xtream kind offers its guide as one file, so
`XmltvGuideTask` downloads all of it for each block, and `metadataCachePolicy` and `guideCachePut` keep a block for 300 s. `GuideView.tick` looks every
30 s, while a channel plays too. The parent's `docs/DIRECT-FEED-FEASIBILITY.md` gives one real feed as 61,159,877 bytes, with 17 s to read it on a Roku.

**Same steps on both versions, 2026-12-28**, in the parent's test runtime: the real loading, splitting and cache code, a made-up file, a clock that is
moved by hand. A guide open for one hour, three blocks wanted.

| | Whole downloads in an hour |
|---|---|
| Parent's `dev` | 36 |
| With the fix | 1 |

**The fix.** One pass over the file reads up to four blocks (12 hours), and a block from such a file is used for an hour. "Refresh guide" still fetches at
once. When time, memory or the program limit runs short, the extra blocks go first. Dispatcharr's own guide, asked for block by block, is unchanged.

**The parent's checks pass on the branch, 2026-12-28:** all 188 test suites, the tool and package tests, the code check and the build.

**Not known yet:** how it behaves on a Roku, and whether the first picture of the guide comes later because one pass now reads more.
