<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/272 -->
My first test channel was too easy: it began with a whole picture and had a low bitrate. A real channel is joined while it runs. So I ran it again on a TV emulator with Android 14, and added an HD channel at 4 Mbit/s that starts 1.5 s before its next whole picture. The server sends nothing for the first 20 s on every connection.

| | `main` | With my fix |
|---|---|---|
| HD channel joined while it runs, 3 openings: connections | **3 each time** | 1 each time |
| Time to the picture | 67.0 to 67.1 s | 23.3 to 23.8 s |
| The first test channel again, 5 openings: connection dropped | 2 of 5 | 0 of 5 |
| Time to the picture | 42.7 and 43.6 s when dropped, 21.6 to 22.9 s when kept | 21.2 to 23.3 s |

A channel without the wait starts as before: the HD channel after 2.9 and 3.3 s on `main`, and 3.1 and 3.6 s with the fix.

A channel that cannot be decoded still gets its new player: after 15.9 and 16.4 s on `main`, and 16.7 s both times with the fix.

On a Chromecast HD I have only tried `main` with the easy channel so far, over a slow link. It kept the connection in 5 of 5 openings, so I have not seen the fault on that TV yet. I will try it there again with the HD channel and with the fix.
