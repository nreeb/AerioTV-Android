# A channel without a usable picture stays on "Reconnecting..."

Bug 22. **No fix yet**, so no branch and no text for the parent.

| TV emulator, Android 14, parent main 75b8ca52, 2026-12-25 | Result |
|---|---|
| Run 51823345153, one round of 100 s | "Reconnecting..." from about 6 s to the end |
| Run 51839615511, three rounds of 180 s | "Reconnecting..." from about 8 s to the end, 3 of 3 |
| Channel opened again by the app | never, in all 4 rounds |
| Message or Retry button | never, in all 4 rounds |

The log says "playback stalled: state=2 ... buffered ahead 4529 to 5465 ms, ingest quiet 0ms; showing Reconnecting" and nothing after that.

**The feed is made up:** good sound, and every video frame damaged on purpose. How often a real channel does this is not known, and an issue must say so.

**A real case that looks alike:** closed issue 157 on the parent (Shield, 0.5.13). After a stream switch to another codec the app stayed on
"Reconnecting" for over 13 minutes while the server kept sending. That one is closed; its way in was different. It asked for the same thing: open the
channel again when nothing moves while bytes keep arriving. An issue for this bug should link to it.

**Cause, by reading `AerioExoPlayerHolder.kt`:** the black-picture check wants the player to be playing, and it is buffering. The reload wants the
buffer to be nearly empty, and it holds about 5 s. So neither ever acts.

**Idea for a fix:** after a set time without a first picture, while data keeps coming, open the channel again once, then show the normal
"Channel Unavailable" card with Retry. Neither `ready/no-picture-card` nor fork PR 92 covers it.

**Not tried:** a real TV, a phone, a real channel. Apple and Roku: not checked.
