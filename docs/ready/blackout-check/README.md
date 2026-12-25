# Blackout check (feature request)

Built for the parent, not asked for yet: the fork owner chose "build it, ask later" on 2026-12-25. The parent answered
A208 and P143 "ask first", with two objections: a text recognition library, and a stream address the app does not use.

**What it does.** The player menu gets "Blackout detected" on Dispatcharr channels with two or more streams. One press
plays the other streams in turn, compares each picture with the notice on screen, and stops at the first that differs.
If all show the notice, it goes back and says so. It works without administrator rights and does not switch other viewers.

**Branch.** `ready/blackout-check`, one commit on parent main 75b8ca52, about 1,160 lines with 27 tests. Local, not pushed.

**Left out, compared with the fork (PRs 32 and 50):**

| | Why |
|---|---|
| Text recognition library | The parent objected. Without it the app cannot tell a notice from any other still picture |
| The automatic check and its setting | Needs that library |
| The test with real broadcaster pictures | Not ours to hand over |

**What stays open.** It still needs `/proxy/ts/stream/<stream hash>`, the second objection. There is no other way without
administrator rights: `change_stream` and `next_stream` are administrator only (read in Dispatcharr 0.35.1).

**Limits, by reading**

- A second notice that looks different counts as a program. Pressing again goes on from there.
- Each stream tried is a new connection to the provider. With only one allowed, a stream can be refused and is skipped.
- The stream list is read each time a Dispatcharr channel starts: two small requests more per channel change.

**Different from the fork.** The fork assumes a channel plays its first stream. If the server had already moved to
another one, the first was ruled out without being tried. Here it is tried last. EnhancedMain needs the same.

**Checked so far.** The 27 tests of the rules pass in the cloud session, on a small stand-in for JUnit. The app has not
been built with it yet. The build, the parent's full tests and the emulator steps (`run.sh blackout`) are next.

**Apple.** P143 has the same two objections. Not looked at for this pack.
