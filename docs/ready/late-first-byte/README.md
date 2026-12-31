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

**Checks:** the parent's full unit tests pass, both flavors: 1450 and 1447, 0 failed, 20 skipped in each (run 52039857709).

**TV emulator, 2026-12-27** (run 52039857736, Android 14, item `late`; `before.txt`, `after.txt`). A made-up server sends nothing for 20 s on every connection:

| | Parent main | With the fix |
|---|---|---|
| 20 s of nothing, 5 openings: connection dropped when the video came | 4 of 5 (one of them twice) | 0 of 5 |
| Picture after | 43.7, 65.6, 43.3, 22.0, 43.5 s | 22.1, 22.4, 21.5, 22.2, 21.8 s |
| No wait, 3 openings: picture after | 4.0 to 4.3 s | 4.2 to 5.0 s |
| Cannot be decoded, 2 openings: first new player after | 16.6 and 16.5 s | 17.1 and 16.5 s |
| 20 s of nothing and cannot be decoded, 1 opening: first new player after | 22.0 s | 37.0 s |

The one opening the parent kept had its picture 0.7 s after the first byte, before the next look. The start without a wait is 0.5 s slower on average with the
fix; 3 openings each are too few to say that it is real. By reading, the change decides nothing for a channel that starts within 15 s. The parent's build crashed
once while starting (issue 245). Not tried: a real TV with the fix, a phone, HLS. No pictures kept: the end of every run looks the same.

**Chromecast HD, 2026-12-30, on the TV's own network** (https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-6/late): the joined channel is dropped twice, 3 of 3 times, on the parent, with a picture after
70.4 to 74.6 s; never with the fix, 22.8 to 22.9 s. The simple channel: dropped 3 of 5 and 0 of 5. So the fault is there on this TV, and the paragraph below is history.

**Chromecast HD, 2026-12-27: begun and paused, not a result** ([folder](https://github.com/nreeb/AerioTV-Android/tree/ledger-evidence/tv-test-6/late)). Only the parent build was tried, and not all of its checks. With 20 s of
nothing it kept the connection in 5 of 5 openings, so **the fault has not been seen on this TV**. In 4 of the 5 the first picture was made 0.5 to 0.7 s after
the first byte. The parent only rebuilds when 64 KB have come and nothing is decoded at one of its looks, so a TV that is quick enough escapes, like the one
opening it kept on the emulator. The fifth had its picture 5.2 s after the first byte and was kept too; the link between the server and the TV was slow, so the
64 KB may not have come in time, but the log does not say. The 28 s budget in that log is for a silent server and is another rule. The TV has to be tried again
from the start on a good link, with both builds. If the parent keeps the channel there as well, issue 272 has to say so.

**Is it the test?** A longer wait or a learned budget would not help: 20 s is past the 15 s of the rule, and the budget is for silence. What decides is the time
between the first byte and the first picture, and the made-up channel made that as short as it can be: it began with a whole picture and sent 3 s at once, at
0.3 Mbit/s. A real channel is joined while it runs. So `late` has more cases since 2026-12-27: `joined-20s` (3 openings) and `joined-no-wait` (2), an HD channel
at 4 Mbit/s that starts 1.5 s before its next whole picture. The first cases stay as they are.

**TV emulator again, with a joined channel, 2026-12-27** (run 52156026920; `joined-before.txt`, `joined-after.txt`; text to post: `comment-272.md`):

| | Parent main | With the fix |
|---|---|---|
| `joined-20s`, 3 openings: connections / picture after | 3, 3, 3 / 67.1, 67.1, 67.0 s | 1, 1, 1 / 23.8, 23.3, 23.3 s |
| `waits-20s`, 5 openings: dropped / picture after | 2 of 5 / 43.6, 42.7, 21.6, 22.3, 22.9 s | 0 of 5 / 21.9, 21.6, 23.3, 21.6, 21.2 s |
| `joined-no-wait`, 2 openings: picture after | 2.9, 3.3 s | 3.6, 3.1 s |
| `no-wait`, 3 openings: picture after | 6.1, 5.1, 3.6 s | 3.6, 3.5, 3.2 s |
| `cannot-be-decoded`, 2 openings: first new player after | 15.9, 16.4 s | 16.7, 16.7 s |
| 20 s of nothing and cannot be decoded, 1 opening: first new player after | 21.4 s | 36.7 s |

So the joined channel shows the fault every time, and the first one by chance, as on the Chromecast. The TV has to run `late` with the new cases.

**The black blocks in the TV's pictures** are not in the emulator's, 16 of 16 with the same clip. Two player pictures of TV test 4 on the same Chromecast have
them too, so they are older than this test and not from its waits. The TV itself has to be looked at to tell a bad screenshot from a bad picture.

**The other apps, by reading.** Apple (0b82d855): its watchdog starts with the player item, which is made once the first video has been stored, so the server's
wait is not in it. Roku (17b05bf): opens a direct channel again after 25 s without playing, a Dispatcharr channel after 60 s, on purpose. Not the same fault.
**Noticed, not part of this, by reading:** multiview tiles have the same fault (bug 24). And the 50 s limit for a silent channel looks at the time only, so a
channel whose first few bytes come in the last moment is still called unavailable.
