I have now tried this on a real TV. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at da8ce45f and the same with only my fix, with a test playlist. One round on each, with a real wait of 40 minutes in the middle:

| Buffer the app waits for | `main` | With my fix |
|---|---|---|
| After the long silence | 6.4 s | 6.1 s |
| 40 minutes later | 1.2 s | 1.2 s |
| After the short silence | 6.4 s | 3.5 s |

On the start after the short silence the player was ready after 4.6 seconds on `main` and after 1.8 seconds with the fix.

Not tried: a real channel.
