**Title:** [Bug]: A live channel that needs more than 15 seconds to start is dropped as it starts, and the wait begins again

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Google TV emulator, Android 14, M3U playlist from a made-up server. First noticed on a Sony TV with Android 9 and Dispatcharr

**Detailed Description**

**Steps to reproduce:**
1. Use a server that needs about 20 seconds before it sends any video, for example because the first source of the channel is dead. I used a made-up server that sends nothing for 20 s on every connection, then a good stream.
2. Open the channel and wait.

**Expected behavior:** The picture comes as soon as the video arrives, after about 21 s.

**Actual behavior:** The video arrives, and most times the app drops the connection within 1.2 s and opens the channel again. The server starts over, so the wait is served twice, or three times.

**What I saw:**

| Server silent for 20 s, 5 openings each | `main` | With my fix |
|---|---|---|
| Connection dropped when the video came | **4 of 5** | 0 of 5 |
| Time to the picture | 43.3, 43.5, 43.7 and 65.6 s, and 22.0 s the one time it was kept | 21.5 to 22.4 s |

A channel without the wait starts as before: 4.0 to 4.3 s on `main`, 4.2 to 5.0 s with the fix, 3 openings each.

On the Sony TV I saw it once, on my own build and not on `main`: first video after 20.5 s, dropped 0.3 s later, picture after 43.5 s.

**Cause:** `LiveNoProgressPolicy` gives a channel 15 s to show something decoded, so that a decoder that died gets a new player. Those 15 s count from the opening of the channel, not from the first video. A channel that starts later has used them up before anything could be decoded.

```
20.9 [TUNE] firstByte +20126ms
21.6 [NO-DATA] bytes flowing (131 KB in budget) but no decoded progress; rebuilding player
21.6 [CODEC] media decoder died: no decoded progress; rebuilding player
42.7 [TUNE] firstByte +20235ms
42.9 [NO-DATA] bytes flowing (115 KB in budget) but no decoded progress; rebuilding player
65.6 [TUNE] ready +20591ms
```

**What the fix does:** The 15 s count from when the video starts to flow. A decoder that died is still found: a channel that cannot be decoded gets its new player after 16.5 to 17.1 s on both, 2 openings each. If the server is slow as well, that new player comes later than today, after 37 s and not 22 s, 1 opening each.

**Not tried:** a real TV with the fix, a phone, HLS channels. Multiview tiles have a check of their own, which this does not change.

I have a fix ready with tests if you want it.
