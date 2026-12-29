# A stream search switches the stream of the channel that was left (Apple only)

Bug 18. Branch `ready/stream-walk-old-channel` on the Apple fork, cut from the parent's main 0b82d855, one commit in one file. From P166 (closed).
Logged 2026-12-29 on the Apple app's own list: https://github.com/jonzey231/AerioTV/issues/172. The text was `issue-draft.md`.

**Cause.** When a channel sends nothing, `stepFailover` reads the channel's status (up to 3 s) and then sends `change_stream`. After the status read it did
not look whether the viewer was still on that channel.

**Seen on the Apple TV simulator, 2026-12-28, run 52358707452** (Intel Mac, Xcode 26.6), 3 times on each version, `apple-tv.txt`:

| Stream of channel 1 switched on the server | Parent's main | With the fix |
|---|---|---|
| Viewer stays (it should) | 3 of 3 | 3 of 3 |
| Viewer goes to channel 2 during the status read (it should not) | 3 of 3 | 0 of 3 |

Channel 2 played in every run. The made-up server answers the status read after 2 s, and the change of channel was timed to fall in it. How often that
happens to people is not known. The harm to another viewer follows from what the server is told; no second viewer was in the test.

**EnhancedMain** of the Apple fork has the same checks already, in its own form (compared piece by piece, 2026-12-28), so nothing was merged.
The branch has no unit test: the code sits in a view and needs a server.
