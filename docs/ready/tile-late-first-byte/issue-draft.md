**Title:** [Bug]: In Multiview, a server that needs more than 15 seconds to start is asked again and again, and the tile says "Playback Problem"

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Google TV emulator, Android 14, M3U playlist from a made-up server

**Detailed Description**

**Steps to reproduce:**
1. Use a server that needs about 20 seconds before it sends any video, for example because the first source of the channel is dead. I used a made-up server that sends nothing for 20 s on every connection, then a good stream.
2. Open two channels in Multiview and wait.

**Expected behavior:** Each tile shows its picture as soon as the video arrives, after about 21 s.

**Actual behavior:** Each tile drops its connection after 15 s and opens the channel again, so the server starts over. After about 35 s the tile says "Playback Problem. The server isn't sending any video for this channel." Its own retries come 5, 10 and 20 s apart and cut the next connections off too.

**What I saw, two tiles:**

| | `main` | With my fix |
|---|---|---|
| 20 s of silence, 3 runs: "Playback Problem" | **6 of 6 tiles**, after 34 to 35 s | 0 of 6 |
| Connections for each tile | 2 to 5 | 1 |
| A picture that lasts | one tile after 40 s, the others after 76 to 95 s | 22 to 23 s |
| 35 s of silence, 1 run | no picture in 110 s | 37 to 38 s |
| No silence, 2 runs | 5.5 to 6.1 s | 5.5 to 6.7 s |

`main` after 60 s:

![Both tiles say Playback Problem](https://raw.githubusercontent.com/nreeb/AerioTV-Android/7abd1aaf2633bc665a6837136f88b0ac9608ae9b/docs/ready/tile-late-first-byte/before-60s.png)

With the fix after 30 s:

![Both tiles play](https://raw.githubusercontent.com/nreeb/AerioTV-Android/7abd1aaf2633bc665a6837136f88b0ac9608ae9b/docs/ready/tile-late-first-byte/after-30s.png)

**Cause:** The tile's check for a stalled stream opens the channel again after 15 s without buffer growth, whether or not any video has come. The full player gives a silent channel 50 s.

```
18.2 [RECOVER] tile Channel 1 no buffer growth for 15130ms (buffered=0ms); re-priming
34.2 [FAILURE] tile Channel 1 no data after two stall re-primes (15041ms) category=NO_DATA
39.4 [RECOVER] tile error-overlay retry ch=Channel 1
```

**What the fix does:** A tile that has received nothing waits 50 s, like the full player, and its connection may wait 55 s for data. The 15 s count from when the video flows, so a tile that stops while it plays is still opened again after 15 s. The price: a server that never answers is reported after 54 s and not 35 s.

**Not tried yet:** a real TV, a phone, a real server. A Dispatcharr account that may switch the channel's streams waits already, from reading the code.

I have a fix ready with tests if you want it.
