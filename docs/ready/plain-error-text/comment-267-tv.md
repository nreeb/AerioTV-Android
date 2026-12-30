I tried this on a real Chromecast HD, Android 14, with `main` at 75b8ca52 and the same with only this change. The same three cases, once each:

| Case | `main` | With the change |
|---|---|---|
| Test Connection, no such server | Failed to load: Unable to resolve host "tv.example.test": No address associated with hostname | Failed to load: AerioTV can't reach your server right now. Check that the server is online. |
| Test Connection, the server answers 503 | Failed to load: HTTP 503 Service Unavailable from http://localhost:8092/list.m3u | Failed to load: The server reported a problem. (Error 503) Try again in a moment. |
| Refresh, the server answers 503 | Refresh failed: HTTP 503 Service Unavailable from http://127.0.0.1:8092/list.m3u | Refresh failed: The server reported a problem. (Error 503) Try again in a moment. |

`main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/d351963eeb86823345ab58b6ca8e66c3484f96fc/tv-test-6/errors/before-errors-2-server-answers-503.png)

With the change:

![with the change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/d351963eeb86823345ab58b6ca8e66c3484f96fc/tv-test-6/errors/after-errors-2-server-answers-503.png)

The addresses are made up. I have not tried it with a real server.
