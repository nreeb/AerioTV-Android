<!-- Draft for the parent's bug form of the APPLE app. Not logged. -->
**Title:** [Bug]: An M3U playlist can download the whole guide again and again, once for each channel the guide does not know

**App Version:** 1.8.45 (main at 0b82d855)

**Device / Environment:** Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, a made-up playlist of 30 channels

**Detailed Description**

**Steps to reproduce:**
1. Add an M3U playlist with an XMLTV guide, where the guide ids (tvg-id) of the first 20 channels are not in the guide file.
2. Open Live TV and leave it alone.
3. Count the requests for the guide file on the server.

**Expected behavior:** The guide file is downloaded once or twice at a start. A channel it does not know simply has no programs.

**Actual behavior:** The whole file is downloaded again for each of the first 20 channels, one after another, for about a minute. It happens at every start, and nothing on the screen shows it. With a real guide of many megabytes that is a lot of data, and a lot of work for the TV and the server.

I ran it 2 times on each version, with the same counts each time. The first start is a new install watched for 100 seconds, the second start is the same app opened again for 60 seconds:

| Guide downloads | `main` | With my change |
|---|---|---|
| Ids not in the guide, first start | **22** (20.7 MB) | 2 (1.9 MB) |
| Ids not in the guide, second start | **17** (16.0 MB) | 2 (1.9 MB) |
| Ids differ only in upper and lower case, first start | 3 | 2 |
| Ids match, both starts | 2 | 2 |

The test guide is small, 0.9 MB. The screen looks the same on both versions.

**Cause, from the code:** `prefetchEPGForVisibleChannels` prepares the schedule of the first 20 channels. A schedule that is not in the cache is looked up by downloading the whole file, and a channel that is not in the file is still missing afterwards. My change remembers that the file was read, for a little less than the 30 minutes its schedules are kept. A failed download is not remembered, and a refresh still downloads again.

**Not tried:** a real provider, a real Apple TV, or an iPhone.

**Android app:** It loads the guide once for each refresh, from reading its code, so it does not have this fault.

I have this ready with tests if you want it.
