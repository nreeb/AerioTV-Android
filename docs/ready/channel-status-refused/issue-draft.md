<!-- Logged by the fork owner, 2026-12-25: https://github.com/jonzey231/AerioTV-Android/issues/254 -->
**Title:** [Bug]: A standard Dispatcharr account asks for channel status over and over, and the log says to enter a new key

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Phone emulator, Android 14 (API 34), made-up Dispatcharr server, API key of a standard account.

**Detailed Description**

Dispatcharr gives `/proxy/ts/status` to administrators only. For any other account the app asks anyway, every 10 to
15 seconds while a channel plays. Each refusal is followed by a key check and a log warning that the key was rejected.

**Steps to reproduce:**
1. Add a Dispatcharr playlist with the API key of a standard account.
2. Play a channel for a few minutes.
3. Look at the server's requests or the app's log.

**Expected behavior:** The app stops asking once the server has said no, and the log does not blame the key.

**Actual behavior:** 11 refused requests, 11 key checks and 11 warnings in 150 seconds. The channel itself plays fine.

**Logs / screenshots:**
```
401 on apiKey call (key probe: Accepted); attempting silent rebootstrap
silent rebootstrap returned null: API-Key-mode playlist with a rejected key has nothing to re-mint from. The user must enter a new key in Edit Playlist.
```

**A possible fix:** Remember three refusals for that playlist and key, and stop asking until the key changes or the app
restarts. With that it was 3 of each, and an administrator's requests did not change.

**Testing:** Reproduced on a phone emulator, with a made-up server. It is now being tested on a real TV (Chromecast HD) as well. I will add the result here.

**Apple app:** Not affected. It does not ask for the status on a timer, from reading its code.

I have a fix with tests ready if you want it. It was one part of pull request 229 and can go in alone.
