# errors (issue 267): what a failed playlist says

Real Chromecast HD, Android 14, 2026-12-29. Builds from run 52180945414, scripts of `aa783c30` with the changes in
`../season/script-change.patch`. **It ran over Tailscale**. No video in this item. Made-up addresses only.
Two runs: the parent's build 12:31 to 13:17, the changed build 14:11 to 14:43 (US Mountain). Each case once on each build.

| Case | Parent | With the change |
|---|---|---|
| Test Connection, no such server | Failed to load: Unable to resolve host "tv.example.test": No address associated with hostname | Failed to load: AerioTV can't reach your server right now. Check that the server is online. |
| Test Connection, the server answers 503 | Failed to load: HTTP 503 Service Unavailable from http://localhost:8092/list.m3u | Failed to load: The server reported a problem. (Error 503) Try again in a moment. |
| Refresh, the server answers 503 | Refresh failed: HTTP 503 Service Unavailable from http://127.0.0.1:8092/list.m3u | Refresh failed: The server reported a problem. (Error 503) Try again in a moment. |

- The parent names the server in 3 of 3, the change in 0 of 3. The words are the same as on the phone and TV emulators.
- `before-errors.txt` has "no line about it" for the first case. The script read the screen too early; `before-errors-1-no-such-server.png` shows it.
- **Two runs, because the changed build did not install in the first**: three tries failed. No message was kept; the slow link is the
  likely cause. In the second run it installed. The screen and log saved at that stop were of the owner's own screen and are not here.
- Not tried: a real server.
- No crash while starting. The owner's app was the same before and after both runs, and the test app was removed.
