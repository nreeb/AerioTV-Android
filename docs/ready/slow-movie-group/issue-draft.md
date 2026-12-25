<!-- Logged by the fork owner, 2026-12-25: https://github.com/jonzey231/AerioTV-Android/issues/251 -->
**Title:** [Bug]: One movie group the server does not answer holds up the whole movie library for minutes

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Phone emulator, Android 14 (API 34), with a test server that answers like Dispatcharr.

**Detailed Description**

When the server takes the request for a movie group and does not answer, the app waits 60 s, three times, for
that group. Other groups wait behind it. The next two launches do the same again.

**Steps to reproduce:**
1. Use a server with 12 movie groups where the first two never answer and the rest answer at once.
2. Add it to the app and wait for the movies.
3. Close the app and open it again on Movies.

**Expected behavior:** Movies from the groups that answer appear soon, and one bad group does not keep the
library refreshing on every launch.

**Actual behavior:** The first movie was stored after 364 s and the load finished after 404 s. The next two
launches each refreshed for about 400 s with the spinner showing, and stored nothing new. After the third failed
refresh the app gives the groups up, so it does end. This is the worst case, with the silent groups first.

**Logs / screenshots:**
```
VOD movies lane='Group 01' page failed (attempt 1 of 3): HttpRequestTimeoutException
VOD movies lane='Group 01' page failed (attempt 2 of 3): HttpRequestTimeoutException
VOD movies lane='Group 01' page failed (attempt 3 of 3): HttpRequestTimeoutException
[VOD] movies sweep: generation 1 left open (2 lanes unfinished, aborted=false); the next sweep resumes them
```

**A possible fix:** try a group that timed out once per refresh, then set it aside and keep its stored titles. With
that the first movie came after 125 s, the load finished after 160 s, and the next launches did not refresh at
all. The price is that such a group is tried again at the next scheduled refresh, not the next launch.

**Testing:** Reproduced on a phone emulator, with a made-up server. It is now being tested on a real TV (Chromecast HD) as well. I will add the result here.

**Apple app:** Not affected. It already sets a failed group aside, from reading its code.

I have a fix with a test ready if you want it.
