<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/267 -->
The Apple TV app does the same for three kinds of failure. I tried seven, on an Apple TV 4K simulator with tvOS 26.5 and Xcode 26.6, `main` of the Apple app at 0b82d855, twice on each version. The words were the same both times:

| When the playlist loads | `main` | With my change |
|---|---|---|
| No such server | Couldn't find tv.example.invalid:9191. Check the URL in Settings → Server. | AerioTV can't reach your server right now. Check that the server is online. |
| Server switched off | Can't reach 127.0.0.1:8098: Connection timed out | AerioTV can't reach your server right now. Check that the server is online. |
| Server answers too late | 127.0.0.1:8099 isn't responding. Check your server and network connection. | The server took too long to answer. Try again in a moment. |
| Error 403 | Server error (403) | The server refused the sign-in. (Error 403) Check the playlist in Edit Playlist. |
| Error 404 | Endpoint not found (404), verify your server URL | The server has no playlist at this address. (Error 404) Check the playlist in Edit Playlist. |
| Error 500 | Internal server error (500), check your server logs | The server reported a problem. (Error 500) Try again in a moment. |
| Error 503 | Server temporarily unavailable (503), your server may be starting up or restarting. Tap Try Again in a moment. | The server reported a problem. (Error 503) Try again in a moment. |

The sentences are the same as in my Android change. Some of the lines on `main` say more than mine, such as the ones for no such server and for 503. If you would rather keep those and only drop the server's name, that is a small change.

`main`, server switched off:

![main](https://raw.githubusercontent.com/nreeb/AerioTV/f2d7640877ff92d5e9b103be58eb1753444eabee/evidence-plain_errors/52429858887/tvOS-parent-round1-server-is-off.png)

With my change:

![with my change](https://raw.githubusercontent.com/nreeb/AerioTV/f2d7640877ff92d5e9b103be58eb1753444eabee/evidence-plain_errors/52429858887/tvOS-fix-round1-server-is-off.png)

Not tried: a real Apple TV, a real server, an iPhone.

I have the Apple change ready with tests if you want it.
