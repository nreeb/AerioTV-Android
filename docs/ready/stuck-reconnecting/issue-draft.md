**Title:** [Bug]: A live channel whose picture can't be decoded stays on "Reconnecting..." forever

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, M3U playlist from a made-up server

**Detailed Description**

**Steps to reproduce:**
1. Open a live MPEG-TS channel that has good sound but no picture the device can decode. I used a made-up feed with every video frame damaged.
2. Wait.

**Expected behavior:** The app tries again, or says that the channel can't be played and offers Retry.

**Actual behavior:** After 6 to 11 seconds it shows "Reconnecting..." over a black screen and stays there. It never opens the channel again, and there is no message and no Retry.

**What I saw:**

| | `main` | With my fix |
|---|---|---|
| Stuck on "Reconnecting...", never tried again | **13 of 13** | 0 of 3 |
| "Channel Unavailable" with Retry | 0 of 13 | 3 of 3, after 30 to 36 s |
| OK on Retry opens the channel again | no Retry | 3 of 3 |

I watched `main` for 90 to 180 s in 12 of the 13 runs and 100 s in the other. The fix was watched for 150 s each time. The same feed with a good picture played as before.

**Cause:** From the log and the code: the player reports ready for 5 s without a first frame and then goes back to buffering, with about 5 s of media ahead. The check for a black picture also needs 5 s, and only counts while the player is playing, so it is always just too late. The reload only runs when the buffer is nearly empty.

```
[STALL] playback stalled: state=2 frozen=false buffered ahead 4529ms, ingest quiet 0ms; showing Reconnecting
```

**What the fix does:** After 12 s like this it opens the channel again once. If there is still no picture 12 s later, it shows the usual "Channel Unavailable" card with its countdown and Retry.

`main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/091be75857/docs/ready/stuck-reconnecting/before.png)

With my fix:

![with my fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/091be75857/docs/ready/stuck-reconnecting/after-card.png)

**Not known:** how often a real channel does this. Closed issue #157 looked much the same after a stream switch, but it got there another way.

**Not tried:** a real TV, a phone, a real channel, HLS channels, Multiview.

I have a fix ready with tests if you want it.
