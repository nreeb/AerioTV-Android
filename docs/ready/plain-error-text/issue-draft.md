<!-- Draft for the parent's bug form. Not logged. -->
**Title:** [Bug]: A failed playlist shows a technical error instead of what to do

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android phone emulator, Android 14, M3U playlist from a made-up server

**Detailed Description**

**Steps to reproduce:**
1. Add an M3U playlist with a server name that does not exist, and press Test Connection.
2. Do the same with a server that answers 503.
3. Refresh a saved playlist while its server answers 503.

**Expected behavior:** A sentence that says what is wrong and what to do.

**Actual behavior:** The error's own text, with the server's address in it.

| | `main` | With my change |
|---|---|---|
| No such server | Failed to load: Unable to resolve host "tv.example.test": No address associated with hostname | Failed to load: AerioTV can't reach your server right now. Check that the server is online. |
| Server answers 503 | Failed to load: HTTP 503 Service Unavailable from http://localhost:8092/list.m3u | Failed to load: The server reported a problem. (Error 503) Try again in a moment. |
| Refresh fails | Refresh failed: HTTP 503 Service Unavailable from http://127.0.0.1:8092/list.m3u | Refresh failed: The server reported a problem. (Error 503) Try again in a moment. |

The address also ends up in screenshots that people post. Sign-ins are already taken out. The full text stays in the log.

**Logs / screenshots:**

![Refresh failed on main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/5cabde10/docs/ready/plain-error-text/before-refresh.png)

![The same with my change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/5cabde10/docs/ready/plain-error-text/after-refresh.png)

**Testing:** Each once on each version. Not tried: a TV, or a real server.

**Apple app:** From reading the code, it has the same. I have not run it there.

I know that keeping the server's name in these messages was a choice, so tell me if you want to keep it. I have a change ready with tests if you want it.
