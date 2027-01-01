# relearn (issue 279): does an expired start wait come back after a short stall

Real Chromecast HD, Android 14, 2027-01-01, 09:44 to 11:33 US Mountain. Builds from run 52963617431 (parent main da8ce45f, and the same with only this change), scripts of
`ledger/tv-test-7`. A made-up M3U playlist. One round on each build: the channel goes silent for 9 s and stalls; 40 minutes of waiting in the guide, by the clock on the wall;
then one silence of 3 s. In between the channel is opened with an even feed to see how it starts. "Wait" is the start buffer the app asks for, "ready" is `ready` in its `[TUNE]` line.

| | Wait, parent | Wait, with the fix | Ready, parent | Ready, with the fix |
|---|---|---|---|---|
| Next start after the 9 s silence | 6.4 s | 6.1 s | 4.6 s | 4.2 s |
| 40 minutes later | 1.2 s (expired) | 1.2 s (expired) | 1.0 s | 1.7 s |
| Next start after the 3 s silence | **6.4 s** | **3.5 s** | **4.6 s** | **1.8 s** |

- **The fault happens on a real TV, and the fix gives the wait that fits the short stall.** The same as on the emulator, here with one round for each build and a real wait.
- 1.0 and 1.7 s in the middle row are both starts without a learned wait, so that much is chance.
- The pictures show the test video with parts missing, on both builds: it is joined in the middle of the feed.
- A try an hour earlier stopped at once: the script looked for the channel's name, which a TV's guide does not tell. It now types the number.
- No crash while starting. The owner's app was the same before and after.
