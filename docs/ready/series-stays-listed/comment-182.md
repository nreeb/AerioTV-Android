<!-- For issue 182 on the parent. Not posted. The fork owner posts it. -->
I can make this happen on `main` (75b8ca52), on an Android TV emulator and a phone emulator, both with Android 14, and a made-up Dispatcharr server.

| After finishing an episode | `main` | With my fix |
|---|---|---|
| TV: series is gone from Continue Watching | 2 of 2 shows | 0 of 2 |
| TV: the next episode is offered | 0 of 2 | 2 of 2 |
| Phone: series is gone from Continue Watching | 2 of 2 shows | 0 of 2 |
| Phone: the next episode is offered | 0 of 2 | 2 of 2 |

**Cause:** The app does save the next episode, but at position 0. Continue Watching only shows what has been started, so it leaves that episode out.

**The fix:** An unstarted episode is shown when an episode of the same series has been finished. It gets a Play button instead of Resume.

`main` on the TV, after finishing S1 E1 of Show 1:

![Continue Watching is gone](https://raw.githubusercontent.com/nreeb/AerioTV-Android/eb493bb8/docs/ready/series-stays-listed/before-1-episode-finished.png)

The same with the fix:

![Show 1 offers S1 E2](https://raw.githubusercontent.com/nreeb/AerioTV-Android/eb493bb8/docs/ready/series-stays-listed/after-1-episode-finished.png)

**Not tried:** a real TV or phone. The Watch Next row on the TV's home screen has the same rule in the code, and the fix covers it, but the row stayed empty on the emulator with both versions, so I could not check it.

**Apple app:** its issue 104 looks related. I have not tried to make it happen there.

I have the fix ready with tests if you want it.
