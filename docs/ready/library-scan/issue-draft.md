<!-- Draft for the parent's bug form. Not logged. The fork owner decides when. May fit better as a note on 239. -->
**Title:** [Bug]: Picking a movie group shows the previous group's movies until the old library read ends

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Phone emulator, Android 14 (API 34), 133,200 made-up movies in 12 groups.

**Detailed Description**

If you pick another group while the full list is still being read, the app finishes the old read before it starts
the new one. Until then the new group is marked as picked and the grid shows other movies.

**Steps to reproduce:**
1. Use a very large movie library.
2. Open Movies and pick a group.
3. Tap All, and a second later another group.

**Expected behavior:** The group appears as fast as when it is picked by itself.

**Actual behavior:** It took 6.2 s, against 2.2 s when picked by itself (middle of 10 each).

**Logs / screenshots:** screenshot `before-waiting.png`: Group 03 is picked, the movies are from Group 02.

**A possible fix:** `buildLibrary` can pass a `CancellationSignal` to the query and cancel it when the pick changes.
With that the same steps took 2.5 s.

I have it ready with a test if you want it. Not tried on a TV, a physical phone or a real server.
