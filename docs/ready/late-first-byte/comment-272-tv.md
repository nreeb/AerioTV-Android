As promised, I tried it on the Chromecast HD again, with the HD channel that is joined while it runs and with the fix. The TV has the same fault, and the fix works.

Chromecast HD, Android 14, `main` at 75b8ca52 and the same with only this change, a made-up server on the same network. The server sends nothing for the first 20 s on every connection:

| | `main` | With my fix |
|---|---|---|
| HD channel joined while it runs, 3 openings: connections | **3 each time** | 1 each time |
| Time to the picture | 70.4 to 74.6 s | 22.8 to 22.9 s |
| The first test channel, 5 openings: connection dropped | 3 of 5 | 0 of 5 |
| Time to the picture | 44.1 to 44.8 s when dropped, 23.1 and 25.6 s when kept | 21.1 to 21.4 s |

Channels without the wait start as before: 1.4 to 3.8 s on `main`, 1.5 to 3.0 s with the fix.

A channel that cannot be decoded still gets its new player, after 15.4 and 16.2 s on `main`, and 17.0 and 15.9 s with the fix. If the server is slow as well, that comes later than today: after 36.3 s and not 21.9 s, 1 opening each.

Screenshots of this TV don't show its video, so these numbers come from the app's log and the test server.

Not tried: a real server that is slow like this, with the fix.
