<!-- Logged by the fork owner, 2026-12-25: https://github.com/jonzey231/AerioTV-Android/issues/245 -->
**Title:** [Bug]: The app sometimes crashes while starting

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Phone emulator, Android 14 (API 34), M3U and Dispatcharr playlists

**Detailed Description**

The app sometimes closes with a crash right after it is opened. Opening it again works.

**Steps to reproduce:**
1. Add a playlist.
2. Close the app fully and open it again.
3. Repeat. It takes many starts.

**Expected behavior:** The app starts every time.

**Actual behavior:** 3 of 60 starts crashed, all with the same error.

**Logs / screenshots:**
```
java.lang.NullPointerException: Attempt to invoke interface method 'java.lang.Object java.util.concurrent.ConcurrentMap.get(java.lang.Object)' on a null object reference
    at PlaylistViewModel.trackPlaylistTask(PlaylistViewModel.kt:3896)
    at PlaylistViewModel$bootstrap$1.invokeSuspend(PlaylistViewModel.kt:841)
    at PlaylistViewModel.bootstrap(PlaylistViewModel.kt:828)
    at PlaylistViewModel.<init>(PlaylistViewModel.kt:513)
```

**Cause:** `bootstrap()` starts inside the constructor and can reach a field that is not set yet.

**Testing:** Reproduced on a phone emulator. On a real TV (Chromecast HD) none of 10 starts crashed so far. More starts
are being counted there, and I will add the result here.

**Apple app:** Not affected. The fault is in Android code only.

Pull request 217 is already open for this. With it, none of 60 starts crashed.
