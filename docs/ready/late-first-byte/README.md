# A channel that starts late has its player rebuilt, and the wait starts again

Bug 23. Branch `ready/late-first-byte` on the fork, cut from parent main 75b8ca52, one commit with tests. Found by the fork owner on 2026-12-26.

**Seen once on a real TV** (Sony, Android 9, the owner's own build, not parent code): the server spent about 20 s on a dead source. First byte after 20.5 s,
player rebuilt 0.3 s later, connection dropped, the server searched again, picture after 43.5 s. Without the rebuild it would have been about 21 s.

**Cause.** `LiveNoProgressPolicy` gives a feed 15 s to show something decoded, counted from the opening of the channel. A channel whose first bytes come after
that is over its time as soon as it starts to flow. The rule is there for a decoder that died (2026-11-01, see its comment).

**The fix.** The 15 s count from when the feed flows: 64 KB in, the policy's own line for that. For a normal stream that is the first moment after its first
byte. The silence ceiling still counts from the opening. After its rebuilds are spent, a feed also gets these 15 s before the unavailable card.

A silence of more than 12 s before the first picture starts the 15 s again, once per opening (`FeedStartClock`): a first source that sent a little and died,
or a last burst of the channel before. A review asked for that on 2026-12-27. Only once, so that a dead decoder on a feed with such silences is still found.

**The price:** when nothing can be decoded and the server is slow each time, the new player and the unavailable card come later by the server's wait.

**Checks:** the parent's full unit tests pass, both flavors: 1450 and 1447, 0 failed, 20 skipped in each (run 52039857709). Queued 2026-12-27: TV emulator with a
made-up server that sends nothing for 20 s on every connection (item `late`).

**The other apps, by reading.** Apple (0b82d855): its watchdog starts with the player item, which is made once the first video has been stored, so the server's
wait is not in it. Roku (17b05bf): opens a direct channel again after 25 s without playing, a Dispatcharr channel after 60 s, on purpose. Not the same fault.
**Noticed, not part of this, by reading:** multiview tiles have the same fault (bug 24). And the 50 s limit for a silent channel looks at the time only, so a
channel whose first few bytes come in the last moment is still called unavailable.
