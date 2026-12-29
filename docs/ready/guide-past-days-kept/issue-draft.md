On Dispatcharr with catch-up, the app downloads every past day of the guide at its first start but stores only the last two or three. After the next start the older days are missing from the guide, so I can't pick an older program there, even though the server still has it.

**Steps to reproduce:**

1. Use a Dispatcharr server (0.30 or newer) with 14 past days of guide, and channels with 14 days of catch-up.
2. Add it to a fresh install and wait until the guide has finished loading.
3. Close the app and open it again.
4. In the guide, go back more than three days.

**Expected behavior:** The past days that were downloaded are still there.

**Actual behavior:** Only the last two or three days are there. The older ones are noted as downloaded, so nothing asks for them again until that note runs out after 12 hours.

**What I saw:** 100 channels, a fresh install, two starts, three times on each version. The result was the same every time:

| | `main` | With my fix |
|---|---|---|
| Past days asked for at the first start (14 have programs) | 16 | 16 |
| Past days stored after it | 2.7 to 2.8 | 14 |
| Past programs stored | about 4,500 | 18,000 |
| Days older than 3 asked for at the second start | 0 | 0 |
| Past days stored after the second start | 2.7 to 2.8 | 14 |

I counted the programs in the app's stored guide and the days the test server was asked for. I did not scroll back in the guide itself. By reading the code, going back there only reads the stored guide.

**Cause:** `fetchUpcoming` saves the guide before the walk through the past days is done, and the background sweep after it saves only the last two past days. All days are noted as cached all the same.

**The fix:** The guide is saved once more when the walk is done. The stored guide is bigger with it: about 14.5 MB instead of 7.5 MB after the first start, and about 9 MB instead of 7.5 MB after the second.

**Android app:** Not needed. It stored all the past days in my test there.

Not tried: an iPhone, or a real Apple TV.

I have the fix ready if you want it. It has no unit test, because it is one more save in the loading code.
